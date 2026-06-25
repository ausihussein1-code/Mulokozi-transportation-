package com.example.data

import kotlinx.coroutines.flow.Flow

class TransportRepository(
    private val customerDao: CustomerDao,
    private val bookingDao: BookingDao,
    private val paymentDao: PaymentDao
) {
    val allCustomers: Flow<List<Customer>> = customerDao.getAllCustomersFlow()
    val allBookings: Flow<List<Booking>> = bookingDao.getAllBookingsFlow()
    val allPayments: Flow<List<Payment>> = paymentDao.getAllPaymentsFlow()
    val totalRevenue: Flow<Double?> = paymentDao.getTotalRevenueFlow()

    fun searchCustomers(query: String): Flow<List<Customer>> {
        return customerDao.searchCustomersFlow("%$query%")
    }

    fun searchBookings(query: String): Flow<List<Booking>> {
        return bookingDao.searchBookingsFlow("%$query%")
    }

    suspend fun getCustomerById(id: Int): Customer? = customerDao.getCustomerById(id)

    suspend fun getCustomerByPhone(phone: String): Customer? = customerDao.getCustomerByPhone(phone)

    suspend fun insertCustomer(customer: Customer): Long = customerDao.insertCustomer(customer)

    suspend fun updateCustomer(customer: Customer) = customerDao.updateCustomer(customer)

    suspend fun deleteCustomer(customer: Customer) = customerDao.deleteCustomer(customer)

    suspend fun getBookingById(id: Int): Booking? = bookingDao.getBookingById(id)

    suspend fun insertBooking(booking: Booking): Long = bookingDao.insertBooking(booking)

    suspend fun updateBooking(booking: Booking) = bookingDao.updateBooking(booking)

    suspend fun deleteBooking(booking: Booking) = bookingDao.deleteBooking(booking)

    suspend fun insertPayment(payment: Payment): Long = paymentDao.insertPayment(payment)

    suspend fun deletePayment(payment: Payment) = paymentDao.deletePayment(payment)

    fun getPaymentsForBooking(bookingId: Int): Flow<List<Payment>> = paymentDao.getPaymentsForBookingFlow(bookingId)
}
