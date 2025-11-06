package com.smartticket.app.models

import com.google.gson.annotations.SerializedName

data class Ticket(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("destination") val destination: String,
    @SerializedName("ticket_id") val ticketId: String,
    @SerializedName("otp") val otp: String,
    @SerializedName("image") val imageBase64: String,
    @SerializedName("verified") val verified: Boolean,
    @SerializedName("created_at") val createdAt: String
)
