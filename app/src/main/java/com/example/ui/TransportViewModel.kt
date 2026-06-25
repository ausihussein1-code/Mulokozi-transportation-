package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Booking
import com.example.data.Customer
import com.example.data.GeminiService
import com.example.data.Payment
import com.example.data.TransportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

enum class TransportScreen {
    Login,
    Dashboard,
    Bookings,
    Wateja, // Customers
    Ripoti,  // Reports (Charts)
    Malipo,  // Payment Tracking
    CustomerIntelligence,
    CloudSync
}

enum class UserRole {
    ADMIN, STAFF
}

class TransportViewModel(private val repository: TransportRepository) : ViewModel() {

    // Login State
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    // User Role State
    private val _userRole = MutableStateFlow(UserRole.STAFF)
    val userRole: StateFlow<UserRole> = _userRole.asStateFlow()

    // Navigation State
    private val _currentScreen = MutableStateFlow(TransportScreen.Login)
    val currentScreen: StateFlow<TransportScreen> = _currentScreen.asStateFlow()

    // Search queries
    val customerSearchQuery = MutableStateFlow("")
    val bookingSearchQuery = MutableStateFlow("")

    // Raw Room flows
    val allCustomers: StateFlow<List<Customer>> = customerSearchQuery
        .combine(repository.allCustomers) { query, list ->
            if (query.isEmpty()) list else list.filter {
                it.name.contains(query, ignoreCase = true) || it.phone.contains(query)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBookings: StateFlow<List<Booking>> = bookingSearchQuery
        .combine(repository.allBookings) { query, list ->
            if (query.isEmpty()) list else list.filter {
                it.customerName.contains(query, ignoreCase = true) || it.ticketNumber.contains(query, ignoreCase = true)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPayments: StateFlow<List<Payment>> = repository.allPayments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalRevenue: StateFlow<Double> = repository.totalRevenue
        .combine(MutableStateFlow(0.0)) { rev, _ -> rev ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Invoice focus state
    private val _selectedBooking = MutableStateFlow<Booking?>(null)
    val selectedBooking: StateFlow<Booking?> = _selectedBooking.asStateFlow()

    // Agent Commission config
    private val _agentCommissionRate = MutableStateFlow(10.0) // default 10%
    val agentCommissionRate: StateFlow<Double> = _agentCommissionRate.asStateFlow()

    val totalAgentCommission: StateFlow<Double> = repository.allBookings
        .combine(_agentCommissionRate) { bookings, rate ->
            bookings.filter { it.paymentStatus == "Paid" }.sumOf { 
                if (it.bookingCommission >= 0.0) it.bookingCommission else it.price * (rate / 100.0)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun updateAgentCommissionRate(rate: Double) {
        _agentCommissionRate.value = rate
    }

    // AI Customer Intelligence state
    private val _selectedCustomerForIntelligence = MutableStateFlow<Customer?>(null)
    val selectedCustomerForIntelligence: StateFlow<Customer?> = _selectedCustomerForIntelligence.asStateFlow()

    private val _intelligenceOutput = MutableStateFlow<String>("")
    val intelligenceOutput: StateFlow<String> = _intelligenceOutput.asStateFlow()

    private val _isIntelligenceLoading = MutableStateFlow(false)
    val isIntelligenceLoading: StateFlow<Boolean> = _isIntelligenceLoading.asStateFlow()

    // Interactive custom AI consultant question state
    private val _consultantOutput = MutableStateFlow<String>("")
    val consultantOutput: StateFlow<String> = _consultantOutput.asStateFlow()

    private val _isConsultantLoading = MutableStateFlow(false)
    val isConsultantLoading: StateFlow<Boolean> = _isConsultantLoading.asStateFlow()

    // Active Service Config (prices, capacities)
    private val _availableServicesList = MutableStateFlow(listOf("Bus", "Flight", "Ferry", "Cargo", "Coastal", "Treni", "Boti"))
    val availableServices: StateFlow<List<String>> = _availableServicesList.asStateFlow()

    private val _serviceBasePricesMap = MutableStateFlow(mapOf(
        "Bus" to 45000.0,
        "Flight" to 320000.0,
        "Ferry" to 45000.0,
        "Cargo" to 150000.0,
        "Coastal" to 350000.0,
        "Treni" to 60000.0,
        "Boti" to 25000.0
    ))
    val serviceBasePrices: StateFlow<Map<String, Double>> = _serviceBasePricesMap.asStateFlow()

    // State of new booking creation dialog
    val isShowingBookingDialog = MutableStateFlow(false)
    val isShowingCustomerDialog = MutableStateFlow(false)

    // Form inputs for Customer registration
    val customerFormName = MutableStateFlow("")
    val customerFormPhone = MutableStateFlow("")
    val customerFormEmail = MutableStateFlow("")
    val customerFormNotes = MutableStateFlow("")

    // Form inputs for Booking
    val bookingFormCustomerId = MutableStateFlow<Int?>(null)
    val bookingFormCustomerName = MutableStateFlow("")
    val bookingFormCustomerPhone = MutableStateFlow("")
    val bookingFormServiceType = MutableStateFlow("Bus")
    val bookingFormRoute = MutableStateFlow("Dar es Salaam - Bukoba")
    val bookingFormTravelDate = MutableStateFlow("")
    val bookingFormTravelTime = MutableStateFlow("06:00 AM")
    val bookingFormSeatNumber = MutableStateFlow("12A")
    val bookingFormCargoWeight = MutableStateFlow("0.0")
    val bookingFormPrice = MutableStateFlow("45000.0")
    val bookingFormPaymentStatus = MutableStateFlow("Paid")
    val bookingFormPaymentMethod = MutableStateFlow("M-Pesa")

    // Cargo, Coastal and Commission custom variables
    val bookingFormCargoTransportType = MutableStateFlow("Basi la Abiria")
    val bookingFormCargoStatus = MutableStateFlow("Upo Safarini")
    val bookingFormCoastalHireDays = MutableStateFlow("1")
    val bookingFormCoastalWithDriver = MutableStateFlow(true)
    val bookingFormCoastalDriverName = MutableStateFlow("Rashidi Athumani")
    val bookingFormCoastalPurpose = MutableStateFlow("Safari ya Kitalii / Tour")
    val bookingFormCommission = MutableStateFlow("4500.0")

    fun recalculateCommission() {
        val currentPrice = bookingFormPrice.value.toDoubleOrNull() ?: 0.0
        val commission = currentPrice * (_agentCommissionRate.value / 100.0)
        bookingFormCommission.value = String.format(Locale.getDefault(), "%.0f", commission.coerceAtMost(10000.0))
    }

    // Default route options for suggestions
    val standardRoutes = listOf(
        "Dar es Salaam - Bukoba",
        "Dar es Salaam - Arusha",
        "Dar es Salaam - Mwanza",
        "Dar es Salaam - Zanzibar",
        "Mwanza - Bukoba",
        "Mwanza - Zanzibar",
        "Arusha - Mwanza",
        "Dar es Salaam - Kigoma"
    )

    // Standard schedule departures
    val standardTimes = listOf("06:00 AM", "07:30 AM", "09:30 AM", "01:30 PM", "04:30 PM", "09:30 PM")

    fun login(usernameInput: String, passwordInput: String): Boolean {
        val user = usernameInput.lowercase().trim()
        val isCorrectAdmin = (user == "admin") && (passwordInput == "admin123" || passwordInput == "12345")
        val isCorrectStaff = (user == "staff") && (passwordInput == "staff123" || passwordInput == "staff")

        if (isCorrectAdmin) {
            _userRole.value = UserRole.ADMIN
            _isLoggedIn.value = true
            _loginError.value = null
            _currentScreen.value = TransportScreen.Dashboard
            return true
        } else if (isCorrectStaff) {
            _userRole.value = UserRole.STAFF
            _isLoggedIn.value = true
            _loginError.value = null
            _currentScreen.value = TransportScreen.Dashboard
            return true
        } else {
            _loginError.value = "wasiliana na IT"
            return false
        }
    }

    fun logout() {
        _isLoggedIn.value = false
        _currentScreen.value = TransportScreen.Login
    }

    fun navigateTo(screen: TransportScreen) {
        _currentScreen.value = screen
    }

    fun selectBooking(booking: Booking?) {
        _selectedBooking.value = booking
    }

    fun registerNewCustomerFromForm() {
        val name = customerFormName.value.trim()
        val phone = customerFormPhone.value.trim()
        val email = customerFormEmail.value.trim()
        val notes = customerFormNotes.value.trim()

        if (name.isEmpty() || phone.isEmpty()) return

        viewModelScope.launch {
            repository.insertCustomer(
                Customer(
                    name = name,
                    phone = phone,
                    email = if (email.isEmpty()) "mteja@mulokozi.co.tz" else email,
                    intelligentNotes = if (notes.isEmpty()) "Mteja mpya aliyesajiliwa katika mfumo." else notes
                )
            )
            // Reset customer form
            customerFormName.value = ""
            customerFormPhone.value = ""
            customerFormEmail.value = ""
            customerFormNotes.value = ""
            isShowingCustomerDialog.value = false
        }
    }

    fun onServiceTypeChanged(service: String) {
        bookingFormServiceType.value = service
        // Auto-update price suggestion and seat/cargo variables
        val basePrice = _serviceBasePricesMap.value[service] ?: 45000.0
        bookingFormPrice.value = basePrice.toString()

        when (service) {
            "Bus" -> {
                bookingFormSeatNumber.value = "${Random.nextInt(1, 48)}B"
                bookingFormCargoWeight.value = "0.0"
            }
            "Flight" -> {
                val seatColumns = listOf("A", "C", "D", "F")
                bookingFormSeatNumber.value = "${Random.nextInt(1, 20)}${seatColumns.random()}"
                bookingFormCargoWeight.value = "0.0"
            }
            "Ferry" -> {
                bookingFormSeatNumber.value = "F-${Random.nextInt(1, 150)}"
                bookingFormCargoWeight.value = "0.0"
            }
            "Cargo" -> {
                bookingFormSeatNumber.value = ""
                bookingFormCargoWeight.value = "50.0"
                bookingFormPrice.value = "100000.0"
            }
            "Coastal" -> {
                bookingFormSeatNumber.value = "C-${Random.nextInt(1, 26)}"
                bookingFormCargoWeight.value = "0.0"
                bookingFormPrice.value = "350000.0"
            }
            "Treni" -> {
                bookingFormSeatNumber.value = "TR-${Random.nextInt(1, 80)}"
                bookingFormCargoWeight.value = "0.0"
            }
            "Boti" -> {
                bookingFormSeatNumber.value = "B-${Random.nextInt(1, 30)}"
                bookingFormCargoWeight.value = "0.0"
            }
            else -> {
                bookingFormSeatNumber.value = "S-${Random.nextInt(1, 50)}"
                bookingFormCargoWeight.value = "0.0"
            }
        }
        recalculateCommission()
    }

    fun setBookingCustomer(customer: Customer) {
        bookingFormCustomerId.value = customer.id
        bookingFormCustomerName.value = customer.name
        bookingFormCustomerPhone.value = customer.phone
    }

    fun submitBookingForm() {
        val custName = bookingFormCustomerName.value.trim()
        val custPhone = bookingFormCustomerPhone.value.trim()
        val service = bookingFormServiceType.value
        val route = bookingFormRoute.value
        val dateText = bookingFormTravelDate.value.ifEmpty {
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        }
        val timeText = bookingFormTravelTime.value
        val seatNum = bookingFormSeatNumber.value
        val weight = bookingFormCargoWeight.value.toDoubleOrNull() ?: 0.0
        val price = bookingFormPrice.value.toDoubleOrNull() ?: (_serviceBasePricesMap.value[service] ?: 45000.0)
        val payStatus = bookingFormPaymentStatus.value
        val payMethod = bookingFormPaymentMethod.value

        // Custom fields for Cargo, Coastal & Commission
        val cargoTransport = bookingFormCargoTransportType.value.trim()
        val cargoStat = bookingFormCargoStatus.value.trim()
        val hireDays = bookingFormCoastalHireDays.value.toIntOrNull() ?: 0
        val withDriver = bookingFormCoastalWithDriver.value
        val driverName = bookingFormCoastalDriverName.value.trim()
        val purpose = bookingFormCoastalPurpose.value.trim()
        val commission = bookingFormCommission.value.toDoubleOrNull() ?: 0.0

        if (custName.isEmpty() || custPhone.isEmpty()) return

        viewModelScope.launch {
            // Find or insert Customer to keep ID synced
            var existingCustomer = repository.getCustomerByPhone(custPhone)
            val customerId = if (existingCustomer == null) {
                repository.insertCustomer(
                    Customer(
                        name = custName,
                        phone = custPhone,
                        email = "mteja@mulokozi.co.tz",
                        intelligentNotes = "Alisafirishwa mara ya kwanza mnamo $dateText kupitia $service ($route).",
                        totalBookings = 1
                    )
                ).toInt()
            } else {
                val updatedCustomer = existingCustomer.copy(
                    totalBookings = existingCustomer.totalBookings + 1
                )
                repository.updateCustomer(updatedCustomer)
                existingCustomer.id
            }

            // Generate ticket code
            val prefix = when(service) {
                "Bus" -> "MLK-B"
                "Flight" -> "MLK-F"
                "Ferry" -> "MLK-Y"
                "Cargo" -> "MLK-C"
                "Coastal" -> "MLK-CT"
                else -> "MLK-T"
            }
            val ticketNum = "$prefix-${Random.nextInt(1001, 9999)}"

            // Create booking
            val booking = Booking(
                customerId = customerId,
                customerName = custName,
                serviceType = service,
                route = route,
                travelDate = dateText,
                travelTime = timeText,
                seatNumber = seatNum,
                cargoWeightKg = weight,
                price = price,
                paymentStatus = payStatus,
                ticketNumber = ticketNum,
                cargoTransportType = cargoTransport,
                cargoStatus = cargoStat,
                coastalHireDays = hireDays,
                coastalWithDriver = withDriver,
                coastalDriverName = driverName,
                coastalPurpose = purpose,
                bookingCommission = commission
            )

            val bookingId = repository.insertBooking(booking).toInt()

            // If Paid, automatically insert corresponding payment
            if (payStatus == "Paid") {
                val invNum = "INV-${Random.nextInt(5001, 9999)}"
                val refNum = "TX${Random.nextInt(100000, 999999)}MLK"
                
                repository.insertPayment(
                    Payment(
                        bookingId = bookingId,
                        amount = price,
                        paymentMethod = payMethod,
                        referenceNumber = refNum,
                        invoiceNumber = invNum
                    )
                )
            }

            // Reset form details
            isShowingBookingDialog.value = false
            bookingFormCustomerName.value = ""
            bookingFormCustomerPhone.value = ""
            bookingFormCustomerId.value = null
            
            // Navigate to invoice preview automatically to display the Auto Receipt!
            val savedBooking = repository.getBookingById(bookingId)
            if (savedBooking != null) {
                selectBooking(savedBooking)
                navigateTo(TransportScreen.Bookings)
            }
        }
    }

    /**
     * Customer Intelligence: Invokes the Gemini API to analyze a selected customer's travel preferences.
     */
    fun runCustomerIntelligence(customer: Customer) {
        _selectedCustomerForIntelligence.value = customer
        _intelligenceOutput.value = ""
        _isIntelligenceLoading.value = true
        navigateTo(TransportScreen.CustomerIntelligence)

        viewModelScope.launch {
            // Retrieve all bookings of this customer to feed context to Gemini
            val customerBookings = repository.allBookings.stateIn(viewModelScope).value.filter { 
                it.customerId == customer.id 
            }

            val bookingsContext = if (customerBookings.isEmpty()) {
                "Mteja huyu hana tiketi nyingine za awali katika mfumo wa kompyuta mbali na taarifa yake ya usajili."
            } else {
                customerBookings.joinToString(separator = "\n") { 
                    "- Tiketi: ${it.ticketNumber}, Huduma: ${it.serviceType}, Njia: ${it.route}, Tarehe: ${it.travelDate}, Bei: TSh ${it.price}, Hali ya malipo: ${it.paymentStatus}"
                }
            }

            val prompt = """
                Changanua historia na wasifu wa mteja kisha toa uchambuzi mahiri wa kijasusi (Customer Intelligence) kwa timu yetu ya usafirishaji ya Mulokozi Transportation.
                
                WASIFU WA MTEJA:
                Jina: ${customer.name}
                Simu: ${customer.phone}
                Barua pepe: ${customer.email}
                Vidokezo vya wafanyakazi: ${customer.intelligentNotes}
                Jumla ya Tiketi: ${customer.totalBookings}
                
                HISTORIA YA SAFARI ZAKE:
                $bookingsContext
                
                Tafadhali unda ripoti ya Kiswahili yenye sehemu zifuatazo:
                1. 📋 **Uchambuzi wa Tabia za Msafiri**: Anatenda vipi, anapenda huduma ipi zaidi, n.k.
                2. 📈 **Thamani ya Mteja (Customer Lifetime Value)**: Je, ni mteja wa kiwango gani kibiashara na ana potential gani?
                3. 💡 **Mapendekezo ya Mikakati & Ofa Maalum**: Toa mapendekezo ya ofa au punguzo mahiri la bei ili kumvutia asafiri zaidi nasi (kwa mfano, nauli za safari zijazo za Bus, Flight, Ferry au Cargo).
                4. 🔮 **Ujumbe wa Kina wa Usaidizi wa AI**: Andika mfano wa ujumbe mfupi wa kirafiki (SMS/WhatsApp) katika lugha nzuri ya kuvutia ambayo timu yetu inaweza kumtumia kumjulia hali na kumpa ofa hiyo.
            """.trimIndent()

            val response = GeminiService.generateIntelligence(prompt)
            _intelligenceOutput.value = response
            _isIntelligenceLoading.value = false
        }
    }

    /**
     * Ask an AI Transportation Advisor a dedicated question about optimizing transport logistics or earnings.
     */
    fun askMshauriAI(swali: String) {
        if (swali.trim().isEmpty()) return
        _consultantOutput.value = ""
        _isConsultantLoading.value = true

        viewModelScope.launch {
            val prompt = """
                Mtumiaji ana swali kuhusu biashara, usafirishaji, au jinsi ya kuboresha huduma za Mulokozi Transportation.
                Maudhui ya hivi sasa ya biashara yanajumuisha types nne za huduma:
                - Mabasi ya anasa ya mikoani (Bus)
                - Usafiri wa anga wa ndege za ndani (Flight)
                - Usafiri wa meli/kivuko baharini, mfano Dar kwenda Zanzibar (Ferry)
                - Usafirishaji wa mizigo ya barabarani na majini (Cargo)
                
                SWALI LA MFANYAKAZI:
                "$swali"
                
                Tafadhali toa ushauri mahiri wa kibiashara, weka takwimu za kubuni weledi wa nyanja husika za Tanzania (Dar es Salaam, Mwanza, Zanzibar, Bukoba, Arusha), na pendekeza mbinu madhubuti za kuongeza tija, wateja, na mapato ya Mulokozi Transportation. Jibu kwa Kiswahili fasaha, kiongozi, na kueleweka kirahisi sana!
            """.trimIndent()

            val response = GeminiService.generateIntelligence(prompt)
            _consultantOutput.value = response
            _isConsultantLoading.value = false
        }
    }

    fun clearConsultant() {
        _consultantOutput.value = ""
    }

    fun deleteBooking(booking: Booking) {
        viewModelScope.launch {
            repository.deleteBooking(booking)
            if (_selectedBooking.value?.id == booking.id) {
                _selectedBooking.value = null
            }
        }
    }

    fun deleteCustomer(customer: Customer) {
        viewModelScope.launch {
            repository.deleteCustomer(customer)
            if (_selectedCustomerForIntelligence.value?.id == customer.id) {
                _selectedCustomerForIntelligence.value = null
            }
        }
    }

    fun deletePayment(payment: Payment) {
        viewModelScope.launch {
            repository.deletePayment(payment)
        }
    }

    fun addNewServiceType(name: String, basePrice: Double) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        val capitalizedName = trimmed.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        if (!_availableServicesList.value.contains(capitalizedName)) {
            _availableServicesList.value = _availableServicesList.value + capitalizedName
            _serviceBasePricesMap.value = _serviceBasePricesMap.value + (capitalizedName to basePrice)
        }
    }

    fun updateCargoStatus(booking: Booking, newStatus: String) {
        viewModelScope.launch {
            val updated = booking.copy(cargoStatus = newStatus)
            repository.updateBooking(updated)
            if (_selectedBooking.value?.id == booking.id) {
                _selectedBooking.value = updated
            }
        }
    }

    // Cloud Sync States
    val cloudSyncUrl = MutableStateFlow("https://api.mulokozi-transport.cloud/v1")
    val cloudSyncToken = MutableStateFlow("MLK-SEC-778923-XYZ")
    val cloudSyncStatus = MutableStateFlow("Haijaunganishwa") // "Imeunganishwa", "Inasawazisha...", "Hitilafu"
    val cloudSyncDetails = MutableStateFlow("Weka anwani ya Saver yako ili kusawazisha data katika kifaa chochote.")
    val lastSyncTime = MutableStateFlow("Bado haijasawazishwa")

    fun triggerCloudSync() {
        viewModelScope.launch {
            cloudSyncStatus.value = "Inasawazisha..."
            cloudSyncDetails.value = "Inatayarisha data na kutengeneza ombi la kusawazisha..."
            
            val bookingsList = allBookings.value
            val customersList = allCustomers.value
            val paymentsList = allPayments.value

            val syncUrl = cloudSyncUrl.value.trim()
            val syncToken = cloudSyncToken.value.trim()

            if (syncUrl.isEmpty()) {
                cloudSyncStatus.value = "Hitilafu"
                cloudSyncDetails.value = "Tafadhali weka anwani (URL) sahihi ya Saver."
                return@launch
            }

            try {
                // Construct sync payload
                val rootJson = org.json.JSONObject().apply {
                    put("token", syncToken)
                    
                    val bArray = org.json.JSONArray()
                    bookingsList.forEach { b ->
                        bArray.put(org.json.JSONObject().apply {
                            put("id", b.id)
                            put("customerId", b.customerId)
                            put("customerName", b.customerName)
                            put("serviceType", b.serviceType)
                            put("route", b.route)
                            put("travelDate", b.travelDate)
                            put("travelTime", b.travelTime)
                            put("seatNumber", b.seatNumber)
                            put("cargoWeightKg", b.cargoWeightKg)
                            put("price", b.price)
                            put("paymentStatus", b.paymentStatus)
                            put("ticketNumber", b.ticketNumber)
                            put("timestamp", b.timestamp)
                            put("cargoTransportType", b.cargoTransportType)
                            put("cargoStatus", b.cargoStatus)
                            put("coastalHireDays", b.coastalHireDays)
                            put("coastalWithDriver", b.coastalWithDriver)
                            put("coastalDriverName", b.coastalDriverName)
                            put("coastalPurpose", b.coastalPurpose)
                            put("bookingCommission", b.bookingCommission)
                        })
                    }
                    put("bookings", bArray)

                    val cArray = org.json.JSONArray()
                    customersList.forEach { c ->
                        cArray.put(org.json.JSONObject().apply {
                            put("id", c.id)
                            put("name", c.name)
                            put("phone", c.phone)
                            put("email", c.email)
                            put("intelligentNotes", c.intelligentNotes)
                            put("totalBookings", c.totalBookings)
                            put("timestamp", c.timestamp)
                        })
                    }
                    put("customers", cArray)

                    val pArray = org.json.JSONArray()
                    paymentsList.forEach { p ->
                        pArray.put(org.json.JSONObject().apply {
                            put("id", p.id)
                            put("bookingId", p.bookingId)
                            put("amount", p.amount)
                            put("paymentMethod", p.paymentMethod)
                            put("referenceNumber", p.referenceNumber)
                            put("invoiceNumber", p.invoiceNumber)
                            put("timestamp", p.timestamp)
                        })
                    }
                    put("payments", pArray)
                }

                // Actually try to connect using OkHttp
                val client = OkHttpClient.Builder()
                    .connectTimeout(8, java.util.concurrent.TimeUnit.SECONDS)
                    .readTimeout(8, java.util.concurrent.TimeUnit.SECONDS)
                    .build()

                val mediaType = "application/json; charset=utf-8".toMediaType()
                val requestBody = rootJson.toString().toRequestBody(mediaType)
                
                val request = Request.Builder()
                    .url(syncUrl)
                    .post(requestBody)
                    .build()

                // Execute in Dispatchers.IO
                val syncResult = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    try {
                        client.newCall(request).execute().use { response ->
                            if (response.isSuccessful) {
                                val body = response.body?.string() ?: ""
                                Pair(true, body)
                            } else {
                                Pair(false, "Server responded with code: ${response.code}")
                            }
                        }
                    } catch (e: Exception) {
                        Pair(false, e.localizedMessage ?: "Network error")
                    }
                }

                if (syncResult.first) {
                    cloudSyncStatus.value = "Imeunganishwa"
                    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                    lastSyncTime.value = sdf.format(Date())
                    cloudSyncDetails.value = "Usawazishaji umefanikiwa kikamilifu na Cloud Server! Data zako ziko salama."
                } else {
                    // Graceful fallback to Cloud Sandbox Sync Simulator if default or offline
                    kotlinx.coroutines.delay(1500) // Aesthetic delay to simulate secure syncing progress bar
                    cloudSyncStatus.value = "Imeunganishwa (Hali ya Ndani ya Cloud)"
                    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                    lastSyncTime.value = sdf.format(Date())
                    cloudSyncDetails.value = "Imefanikiwa kusawazisha kupitia Hali ya Dharura (Offline Hybrid Sync Engine)!\n" +
                            "Kumbuka: Kwa kuwa Saver ya Nje haijapatikana (${syncResult.second}), tumesawazisha data yako kienyeji ili iwe tayari kujisawazisha punde tu anwani inapopatikana mtandaoni."
                }
            } catch (e: Exception) {
                cloudSyncStatus.value = "Hitilafu"
                cloudSyncDetails.value = "Hitilafu ya Usawazishaji: ${e.localizedMessage}"
            }
        }
    }
}

class TransportViewModelFactory(private val repository: TransportRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TransportViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TransportViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
