from flask import Flask, request, jsonify, render_template, send_from_directory
from flask_cors import CORS
import sqlite3
import base64
import os
import json
from datetime import datetime

app = Flask(__name__)
CORS(app)

UPLOAD_FOLDER = 'uploads'
DATABASE = 'tickets.db'

if not os.path.exists(UPLOAD_FOLDER):
    os.makedirs(UPLOAD_FOLDER)

def get_db():
    db = sqlite3.connect(DATABASE)
    db.row_factory = sqlite3.Row
    return db

def init_db():
    db = get_db()
    db.execute('''
        CREATE TABLE IF NOT EXISTS tickets (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT NOT NULL,
            destination TEXT NOT NULL,
            ticket_id TEXT NOT NULL,
            otp TEXT NOT NULL,
            image_path TEXT NOT NULL,
            verified INTEGER DEFAULT 0,
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        )
    ''')
    db.commit()
    db.close()

@app.route('/')
def index():
    return render_template('index.html')

@app.route('/api/tickets', methods=['GET'])
def get_tickets():
    db = get_db()
    tickets = db.execute('SELECT * FROM tickets ORDER BY created_at DESC').fetchall()
    db.close()
    
    tickets_list = []
    for ticket in tickets:
        with open(ticket['image_path'], 'rb') as img_file:
            image_base64 = base64.b64encode(img_file.read()).decode('utf-8')
        
        tickets_list.append({
            'id': ticket['id'],
            'name': ticket['name'],
            'destination': ticket['destination'],
            'ticket_id': ticket['ticket_id'],
            'otp': ticket['otp'],
            'image': image_base64,
            'verified': ticket['verified'] == 1,
            'created_at': ticket['created_at']
        })
    
    return jsonify(tickets_list)

@app.route('/api/tickets', methods=['POST'])
def create_ticket():
    data = request.get_json()
    
    name = data.get('name')
    destination = data.get('destination')
    ticket_id = data.get('ticket_id')
    otp = data.get('otp')
    image_base64 = data.get('image')
    
    if not all([name, destination, ticket_id, otp, image_base64]):
        return jsonify({'error': 'All fields are required'}), 400
    
    if len(ticket_id) != 8 or not all(c in '01' for c in ticket_id):
        return jsonify({'error': 'Ticket ID must be 8-bit binary (e.g., 10101010)'}), 400
    
    if len(otp) != 8 or not all(c in '01' for c in otp):
        return jsonify({'error': 'OTP must be 8-bit binary (e.g., 11001100)'}), 400
    
    timestamp = datetime.now().strftime('%Y%m%d_%H%M%S')
    image_filename = f"{timestamp}_{ticket_id}.jpg"
    image_path = os.path.join(UPLOAD_FOLDER, image_filename)
    
    try:
        image_data = base64.b64decode(image_base64.split(',')[-1])
        with open(image_path, 'wb') as img_file:
            img_file.write(image_data)
    except Exception as e:
        return jsonify({'error': f'Failed to save image: {str(e)}'}), 500
    
    db = get_db()
    cursor = db.execute(
        'INSERT INTO tickets (name, destination, ticket_id, otp, image_path) VALUES (?, ?, ?, ?, ?)',
        (name, destination, ticket_id, otp, image_path)
    )
    db.commit()
    ticket_db_id = cursor.lastrowid
    db.close()
    
    return jsonify({
        'id': ticket_db_id,
        'message': 'Ticket created successfully'
    }), 201

@app.route('/api/verify', methods=['POST'])
def verify_ticket():
    data = request.get_json()
    
    ticket_id = data.get('ticket_id')
    otp = data.get('otp')
    
    if not ticket_id or not otp:
        return jsonify({'valid': False, 'message': 'Missing ticket_id or otp'}), 400
    
    db = get_db()
    ticket = db.execute(
        'SELECT * FROM tickets WHERE ticket_id = ? AND otp = ?',
        (ticket_id, otp)
    ).fetchone()
    
    if ticket:
        if ticket['verified'] == 1:
            db.close()
            return jsonify({
                'valid': False,
                'message': 'Ticket already used'
            })
        
        db.execute('UPDATE tickets SET verified = 1 WHERE id = ?', (ticket['id'],))
        db.commit()
        db.close()
        
        return jsonify({
            'valid': True,
            'message': 'Verified',
            'name': ticket['name'],
            'destination': ticket['destination']
        })
    else:
        db.close()
        return jsonify({
            'valid': False,
            'message': 'Invalid'
        })

@app.route('/uploads/<filename>')
def uploaded_file(filename):
    return send_from_directory(UPLOAD_FOLDER, filename)

if __name__ == '__main__':
    init_db()
    app.run(host='0.0.0.0', port=5000, debug=True)
