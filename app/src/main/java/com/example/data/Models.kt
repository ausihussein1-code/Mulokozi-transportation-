package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "customers")
data class Customer(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val email: String,
    val intelligentNotes: String = "", // AI generated or staff-appended notes
    val totalBookings: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookings")
data class Booking(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerId: Int,
    val customerName: String,
    val serviceType: String, // "Bus", "Flight", "Ferry", "Cargo", "Coastal"
    val route: String,       // e.g. "Dar es Salaam - Bukoba"
    val travelDate: String,  // e.g. "2026-06-25"
    val travelTime: String,  // e.g. "08:00 AM"
    val seatNumber: String = "",
    val cargoWeightKg: Double = 0.0,
    val price: Double,
    val paymentStatus: String, // "Paid", "Pending"
    val ticketNumber: String,  // e.g. "MLK-F-4389"
    val timestamp: Long = System.currentTimeMillis(),
    val cargoTransportType: String = "", // e.g. "Basi", "Malori ya Mzigo", "Ndege", "Meli"
    val cargoStatus: String = "Upo Safarini", // "Upo Safarini", "Umefika"
    val coastalHireDays: Int = 0,
    val coastalWithDriver: Boolean = true,
    val coastalDriverName: String = "",
    val coastalPurpose: String = "",
    val bookingCommission: Double = -1.0 // Calculated flat commission or -1.0 if not specified
)

@Entity(tableName = "payments")
data class Payment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bookingId: Int,
    val amount: Double,
    val paymentMethod: String, // "M-Pesa", "Tigo Pesa", "Airtel Money", "Cash", "Bank"
    val referenceNumber: String,
    val invoiceNumber: String, // e.g. "INV-1090"
    val timestamp: Long = System.currentTimeMillis()
)
