package com.smartticket.app

import android.app.PendingIntent
import android.content.Intent
import android.graphics.BitmapFactory
import android.nfc.NfcAdapter
import android.os.Bundle
import android.util.Base64
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.smartticket.app.databinding.ActivityTicketDetailBinding
import com.smartticket.app.utils.VerificationManager
import kotlinx.coroutines.launch

class TicketDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTicketDetailBinding
    private var nfcAdapter: NfcAdapter? = null
    private lateinit var verificationManager: VerificationManager
    private var ticketId: String = ""
    private var otp: String = ""
    private var isVerified: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTicketDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        verificationManager = VerificationManager(this)

        ticketId = intent.getStringExtra("TICKET_ID") ?: ""
        otp = intent.getStringExtra("OTP") ?: ""
        val name = intent.getStringExtra("NAME") ?: ""
        val destination = intent.getStringExtra("DESTINATION") ?: ""
        val imageBase64 = intent.getStringExtra("IMAGE") ?: ""
        isVerified = intent.getBooleanExtra("VERIFIED", false)

        displayTicketInfo(name, destination, imageBase64)

        binding.btnVerify.setOnClickListener {
            handleVerifyClick()
        }

        nfcAdapter = NfcAdapter.getDefaultAdapter(this)
    }

    private fun displayTicketInfo(name: String, destination: String, imageBase64: String) {
        binding.tvName.text = name
        binding.tvDestination.text = "To: $destination"
        binding.tvTicketId.text = "Ticket ID: $ticketId"
        binding.tvOtp.text = "OTP: $otp"

        if (isVerified) {
            binding.tvStatus.text = "Status: VERIFIED ✓"
            binding.btnVerify.isEnabled = false
        } else {
            binding.tvStatus.text = "Status: ACTIVE"
        }

        try {
            val imageBytes = Base64.decode(imageBase64, Base64.DEFAULT)
            val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
            binding.ivProfile.setImageBitmap(bitmap)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun handleVerifyClick() {
        Toast.makeText(this, "Starting vibration pattern...", Toast.LENGTH_SHORT).show()
        
        verificationManager.performVibrationPattern(ticketId, otp)
        
        Toast.makeText(
            this,
            "Tap NFC card to complete verification",
            Toast.LENGTH_LONG
        ).show()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        
        if (NfcAdapter.ACTION_TAG_DISCOVERED == intent.action ||
            NfcAdapter.ACTION_NDEF_DISCOVERED == intent.action) {
            
            Toast.makeText(this, "NFC Detected! Sending data...", Toast.LENGTH_SHORT).show()
            
            lifecycleScope.launch {
                val success = verificationManager.sendVerificationToESP(ticketId, otp)
                
                if (success) {
                    Toast.makeText(
                        this@TicketDetailActivity,
                        "Verification sent to ESP8266!",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        this@TicketDetailActivity,
                        "Failed to connect to ESP8266",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        nfcAdapter?.let { adapter ->
            val intent = Intent(this, javaClass).apply {
                addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            val pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_MUTABLE
            )
            adapter.enableForegroundDispatch(this, pendingIntent, null, null)
        }
    }

    override fun onPause() {
        super.onPause()
        nfcAdapter?.disableForegroundDispatch(this)
    }
}
