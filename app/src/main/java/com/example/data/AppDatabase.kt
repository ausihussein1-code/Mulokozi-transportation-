package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Customer::class, Booking::class, Payment::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun customerDao(): CustomerDao
    abstract fun bookingDao(): BookingDao
    abstract fun paymentDao(): PaymentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mulokozi_transportation_db"
                )
                .fallbackToDestructiveMigration()
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database)
                }
            }
        }

        suspend fun populateDatabase(db: AppDatabase) {
            val customerDao = db.customerDao()
            val bookingDao = db.bookingDao()
            val paymentDao = db.paymentDao()

            // 1. Seed initial customers
            val c1Id = customerDao.insertCustomer(Customer(
                name = "Amandus Mulokozi",
                phone = "0754890123",
                email = "mulokozi@transport.co.tz",
                intelligentNotes = "Mkurugenzi na mteja mkuu wa VIP. Anasafiri sana kwa Ndege na Ferry.",
                totalBookings = 3
            ))

            val c2Id = customerDao.insertCustomer(Customer(
                name = "Neema Kisanga",
                phone = "0685123456",
                email = "neema.kisanga@outlook.com",
                intelligentNotes = "Mfanyabiashara mkubwa wa Bukoba. Anasafirisha mizigo mizito (Cargo) mara kwa mara na mabasi ya anasa.",
                totalBookings = 2
            ))

            val c3Id = customerDao.insertCustomer(Customer(
                name = "John Massawe",
                phone = "0712345678",
                email = "john.massawe@massawe.co",
                intelligentNotes = "Mteja wa kawaida wa mabasi ya asubuhi na kivuko cha Dar - Zanzibar.",
                totalBookings = 1
            ))

            // 2. Seed initial bookings
            // Booking 1 - Flight (Paid)
            val b1Id = bookingDao.insertBooking(Booking(
                customerId = c1Id.toInt(),
                customerName = "Amandus Mulokozi",
                serviceType = "Flight",
                route = "Dar es Salaam - Mwanza",
                travelDate = "2026-06-25",
                travelTime = "09:30 AM",
                seatNumber = "2C (Business)",
                price = 320000.0,
                paymentStatus = "Paid",
                ticketNumber = "MLK-F-8092"
            ))

            // Booking 2 - Ferry (Paid)
            val b2Id = bookingDao.insertBooking(Booking(
                customerId = c1Id.toInt(),
                customerName = "Amandus Mulokozi",
                serviceType = "Ferry",
                route = "Dar es Salaam - Zanzibar",
                travelDate = "2026-06-28",
                travelTime = "07:30 AM",
                seatNumber = "F-45",
                price = 45000.0,
                paymentStatus = "Paid",
                ticketNumber = "MLK-Y-1283"
            ))

            // Booking 3 - Bus (Paid)
            val b3Id = bookingDao.insertBooking(Booking(
                customerId = c3Id.toInt(),
                customerName = "John Massawe",
                serviceType = "Bus",
                route = "Dar es Salaam - Arusha",
                travelDate = "2026-06-24",
                travelTime = "06:00 AM",
                seatNumber = "12A",
                price = 45000.0,
                paymentStatus = "Paid",
                ticketNumber = "MLK-B-5534"
            ))

            // Booking 4 - Cargo (Pending)
            val b4Id = bookingDao.insertBooking(Booking(
                customerId = c2Id.toInt(),
                customerName = "Neema Kisanga",
                serviceType = "Cargo",
                route = "Dar es Salaam - Bukoba",
                travelDate = "2026-06-26",
                travelTime = "11:00 AM",
                cargoWeightKg = 450.0,
                price = 280000.0,
                paymentStatus = "Pending",
                ticketNumber = "MLK-C-9904"
            ))

            // Booking 5 - Flight (Paid) (For Neema Kisanga to travel alongside her cargo)
            val b5Id = bookingDao.insertBooking(Booking(
                customerId = c2Id.toInt(),
                customerName = "Neema Kisanga",
                serviceType = "Flight",
                route = "Dar es Salaam - Bukoba",
                travelDate = "2026-06-26",
                travelTime = "02:00 PM",
                seatNumber = "14A",
                price = 350000.0,
                paymentStatus = "Paid",
                ticketNumber = "MLK-F-2294"
            ))

            // 3. Seed payments corresponding with paid bookings
            paymentDao.insertPayment(Payment(
                bookingId = b1Id.toInt(),
                amount = 320000.0,
                paymentMethod = "M-Pesa",
                referenceNumber = "RF4823908KJ",
                invoiceNumber = "INV-2601"
            ))

            paymentDao.insertPayment(Payment(
                bookingId = b2Id.toInt(),
                amount = 45000.0,
                paymentMethod = "Cash",
                referenceNumber = "CASH-STAFF-01",
                invoiceNumber = "INV-2602"
            ))

            paymentDao.insertPayment(Payment(
                bookingId = b3Id.toInt(),
                amount = 45000.0,
                paymentMethod = "Tigo Pesa",
                referenceNumber = "TG9041289XC",
                invoiceNumber = "INV-2603"
            ))

            paymentDao.insertPayment(Payment(
                bookingId = b5Id.toInt(),
                amount = 350000.0,
                paymentMethod = "Bank",
                referenceNumber = "CRDB-9140284",
                invoiceNumber = "INV-2604"
            ))
        }
    }
}
