package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.data.remote.GeminiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UserProfile(
    val name: String = "",
    val email: String = "",
    val city: String = "Bengaluru",
    val preferredLanguage: String = "English",
    val isLoggedIn: Boolean = false,
    val role: UserRole = UserRole.CLIENT
)

data class UiState(
    val user: UserProfile = UserProfile(),
    val events: List<Event> = emptyList(),
    val currentEvent: Event? = null,
    val tasks: List<Task> = emptyList(),
    val bookings: List<Booking> = emptyList(),
    val budgetAllocation: List<BudgetItem> = emptyList(),
    val savingsTips: List<String> = emptyList(),
    val isLoadingAiPlan: Boolean = false,
    val loyaltyPoints: Int = 100,
    val corporateBookings: List<CorporateBooking> = emptyList(),
    val selfVendors: List<Vendor> = emptyList(), // User's own registered vendor profiles
    val kycRequests: List<KycRequest> = emptyList(),
    val expenses: List<Expense> = emptyList()
)

data class CorporateBooking(
    val id: String,
    val companyName: String,
    val gstNumber: String,
    val eventType: String,
    val date: String,
    val techParkTarget: String,
    val budget: Double,
    val selectedCatererPackage: String? = null
)

class EventFlowViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(UiState())
    val uiState = _uiState.asStateFlow()

    init {
        // Pre-seed some initial high-fidelity data to avoid empty launch screens
        val defaultProfile = UserProfile(
            name = "Siddharth Nair",
            email = "siddharth.nair@gmail.com",
            city = "Bengaluru",
            preferredLanguage = "English",
            isLoggedIn = true,
            role = UserRole.CLIENT
        )

        val defaultEvent = Event(
            id = "e_wedding_default",
            type = EventType.WEDDING,
            title = "Siddharth & Anjali's Traditional Muhurtham",
            date = "2026-11-20",
            guestCount = 350,
            budget = 1200000.0,
            city = "Bengaluru",
            collaborators = listOf(
                Collaborator("Anjali Menon", CollaboratorRole.OWNER, "anjali@gmail.com", "+91 9945122104"),
                Collaborator("Siddharth Nair", CollaboratorRole.CO_PLANNER, "siddharth@gmail.com", "+91 7034566378"),
                Collaborator("Nair Uncle (Coordinator)", CollaboratorRole.COORDINATOR, "nair@gmail.com", "+91 9832103433")
            ),
            status = "Planning"
        )

        // Seed default budget items matching 12L budget
        val defaultBudget = listOf(
            BudgetItem("Venue", 450000.0, 250000.0, 450000.0),
            BudgetItem("Catering", 300000.0, 0.0, 150000.0),
            BudgetItem("Photography", 150000.0, 0.0, 0.0),
            BudgetItem("Decor", 100000.0, 200000.0, 200000.0), // Mock excessive spending trigger
            BudgetItem("Makeup", 50000.0, 0.0, 0.0),
            BudgetItem("Priest", 30000.0, 15000.0, 15000.0)
        )

        // Seed some preselected tasks
        val defaultTasks = listOf(
            Task("t_1", "e_wedding_default", "Finalize the Grand Palace Ballroom menu options", "Catering", 140, true, false, 300000.0),
            Task("t_2", "e_wedding_default", "Coordinate Muhurtham dates with Shastri Gurukulam priest", "Priest", 120, true, false, 15000.0),
            Task("t_3", "e_wedding_default", "Confirm photobook size options with photography team", "Photography", 90, false, false, 85000.0),
            Task("t_4", "e_wedding_default", "Review traditional marigold entrance flowers style sheet", "Decor", 45, false, false, 50000.0),
            Task("t_5", "e_wedding_default", "Confirm delivery timing of designer bridal lehenga", "Clothing", 60, false, false, 0.0)
        )

        // Seed some active bookings
        val defaultBookings = listOf(
            Booking(
                id = "b_palace_hall",
                eventId = "e_wedding_default",
                vendorId = "v_venue_1",
                vendorName = "The Grand Palace Ballroom & Gardens",
                vendorCategory = "Venue",
                packageName = "Imperial Day Hall Rental",
                amount = 250000.0,
                status = "Confirmed",
                escrowStatus = EscrowStatus.HELD_IN_ESCROW,
                transactionId = "TXN_RZP_TEST_67232",
                date = "2026-05-24"
            )
        )

        val defaultTips = listOf(
            "🍛 Plate Reduction Tip: Opt for high-quality vegetarian plantain leaf service. Savings can add up to ₹250 per guest!",
            "📷 Off-season Shoot Benefit: Booking photographers for weekday sessions often shaves 15% from core bills.",
            "🎈 Hybrid Decoration strategy: Use premium cloth layouts and local marigolds instead of exotic flowers to trim decorations by 40%."
        )

        val defaultKycRequests = listOf(
            KycRequest("kyc_1", "Grand Malabar Catering", "Catering", "Kochi", 650.0, "348291038492", "32AAAFG1234F1ZN", "10021003444211", "Pending"),
            KycRequest("kyc_2", "LensCraft Weddings", "Photography", "Bengaluru", 95000.0, "982347102934", "29AXCPW2234D1Z2", "", "Pending"),
            KycRequest("kyc_3", "Varnam Decorators", "Decor", "Bengaluru", 45000.0, "564319082345", "", "", "Pending")
        )

        val defaultExpenses = listOf(
            Expense(
                id = "exp_1",
                title = "Initial Advance Payment for Palace Ballroom",
                vendorName = "The Grand Palace Ballroom & Gardens",
                category = "Venue",
                amount = 250000.0,
                date = "2026-05-15"
            ),
            Expense(
                id = "exp_2",
                title = "Traditional Entrance Mandap Advance",
                vendorName = "Varnam Decorators",
                category = "Decor",
                amount = 200000.0,
                date = "2026-05-18"
            ),
            Expense(
                id = "exp_3",
                title = "Acharya Priest Dakshina Booking Token",
                vendorName = "Acharya Narayana Shastri Gurukula Priests",
                category = "Priest",
                amount = 15000.0,
                date = "2026-05-20"
            )
        )

        _uiState.value = UiState(
            user = defaultProfile,
            events = listOf(defaultEvent),
            currentEvent = defaultEvent,
            tasks = defaultTasks,
            bookings = defaultBookings,
            budgetAllocation = defaultBudget,
            savingsTips = defaultTips,
            loyaltyPoints = 150,
            kycRequests = defaultKycRequests,
            expenses = defaultExpenses
        )
    }

    fun submitOnboarding(name: String, email: String, city: String, lang: String, role: UserRole = UserRole.CLIENT) {
        _uiState.value = _uiState.value.copy(
            user = UserProfile(
                name = name,
                email = email,
                city = city,
                preferredLanguage = lang,
                isLoggedIn = true,
                role = role
            )
        )
    }

    fun approveKycRequest(requestId: String) {
        val request = _uiState.value.kycRequests.find { it.id == requestId } ?: return
        val updatedRequests = _uiState.value.kycRequests.map {
            if (it.id == requestId) it.copy(status = "Approved") else it
        }
        
        // Also add this approved vendor to the global list or mock registration listings
        val newVendorId = "v_approved_${System.currentTimeMillis()}"
        val newVendor = Vendor(
            id = newVendorId,
            name = request.vendorName,
            category = request.category,
            city = request.city,
            rating = 4.8f,
            reviewCount = 5,
            startingPrice = request.basePrice,
            kycVerified = true,
            imageResUrl = "https://images.unsplash.com/photo-1511795409834-ef04bbd61622?auto=format&fit=crop&q=80&w=400",
            about = "Elite certified ${request.category} services. Handled by verified platform professionals with verified documents: Aadhaar(${request.aadhaar}), GST(${request.gst.ifEmpty { "N/A" }}), FSSAI(${request.fssai.ifEmpty { "N/A" }}).",
            packages = listOf(VendorPackage("Standard Approved Package", request.basePrice, "Full comprehensive professional solution", listOf("Initial venue coordination", "Full setup & delivery included", "Dedicated on-site coordinator")))
        )
        
        _uiState.value = _uiState.value.copy(
            kycRequests = updatedRequests,
            selfVendors = _uiState.value.selfVendors + newVendor
        )
    }

    fun rejectKycRequest(requestId: String) {
        val updatedRequests = _uiState.value.kycRequests.map {
            if (it.id == requestId) it.copy(status = "Rejected") else it
        }
        _uiState.value = _uiState.value.copy(kycRequests = updatedRequests)
    }

    fun logout() {
        _uiState.value = _uiState.value.copy(
            user = UserProfile(isLoggedIn = false)
        )
    }

    fun selectActiveEvent(event: Event) {
        _uiState.value = _uiState.value.copy(
            currentEvent = event
        )
        // Refresh tasks and budget allocations based on chosen event (filter or generate)
        // In this showcase app, switching changes tasks and budget references accordingly
    }

    fun createNewEvent(
        type: EventType,
        date: String,
        guestCount: Int,
        budget: Double,
        city: String
    ) {
        _uiState.value = _uiState.value.copy(isLoadingAiPlan = true)

        viewModelScope.launch {
            try {
                // Call Gemini Service
                val response = GeminiService.generateEventPlan(type, date, guestCount, budget, city)
                
                val newEventId = "e_custom_${System.currentTimeMillis()}"
                val title = when(type) {
                    EventType.WEDDING -> "Traditional Marriage at $city"
                    EventType.HOUSEWARMING -> "New Home Griha Pravesh - $city"
                    EventType.BIRTHDAY -> "Grand Birthday Celebration"
                    EventType.BABY_SHOWER -> "Baby Shower Rituals"
                    EventType.CORPORATE -> "Annual Business Assembly"
                }

                val newEvent = Event(
                    id = newEventId,
                    type = type,
                    title = title,
                    date = date,
                    guestCount = guestCount,
                    budget = budget,
                    city = city,
                    collaborators = listOf(
                        Collaborator(_uiState.value.user.name, CollaboratorRole.OWNER, _uiState.value.user.email, "+91 9999999999"),
                        Collaborator("Family Member", CollaboratorRole.CO_PLANNER, "family@eventflow.app", "+91 9888888888")
                    ),
                    status = "AI Planned"
                )

                // Assign eventId to generated tasks
                val updatedTasks = response.tasks.map { it.copy(eventId = newEventId, id = "task_${System.currentTimeMillis()}_${it.title.hashCode()}") }
                
                // Map generated BudgetItem allocations
                val updatedBudgetLedger = response.budgetAllocation.map { 
                    BudgetItem(it.category, it.allocatedAmount, 0.0, 0.0) 
                }

                val updatedEvents = _uiState.value.events + newEvent

                _uiState.value = _uiState.value.copy(
                    events = updatedEvents,
                    currentEvent = newEvent,
                    tasks = updatedTasks,
                    budgetAllocation = updatedBudgetLedger,
                    savingsTips = response.savingsTips,
                    isLoadingAiPlan = false
                )
            } catch (e: Exception) {
                Log.e("EventFlowViewModel", "Error planning event with AI: ${e.message}", e)
                _uiState.value = _uiState.value.copy(isLoadingAiPlan = false)
            }
        }
    }

    fun toggleTaskCompleted(taskId: String) {
        val updatedTasks = _uiState.value.tasks.map { task ->
            if (task.id == taskId) {
                task.copy(isCompleted = !task.isCompleted)
            } else {
                task
            }
        }
        _uiState.value = _uiState.value.copy(tasks = updatedTasks)
    }

    fun addCustomTask(title: String, category: String, days: Int, estimate: Double) {
        val activeEvent = _uiState.value.currentEvent ?: return
        val newTask = Task(
            id = "custom_${System.currentTimeMillis()}",
            eventId = activeEvent.id,
            title = title,
            category = category,
            daysRemaining = days,
            isCompleted = false,
            isAiGenerated = false,
            costEstimate = estimate
        )
        _uiState.value = _uiState.value.copy(tasks = _uiState.value.tasks + newTask)
    }

    fun bookVendorPackage(vendor: Vendor, pkg: VendorPackage) {
        val activeEvent = _uiState.value.currentEvent ?: return
        val newBookingId = "b_${System.currentTimeMillis()}"
        
        val newBooking = Booking(
            id = newBookingId,
            eventId = activeEvent.id,
            vendorId = vendor.id,
            vendorName = vendor.name,
            vendorCategory = vendor.category,
            packageName = pkg.name,
            amount = pkg.price,
            status = "Confirmed",
            escrowStatus = EscrowStatus.HELD_IN_ESCROW,
            transactionId = "TXN_RZP_MOCK_${System.currentTimeMillis().toString().takeLast(6)}",
            date = "2026-05-24" // Matches workspace metadata
        )

        // Add booking, and also update the committed budget item for that category
        val updatedBudgets = _uiState.value.budgetAllocation.map { item ->
            if (item.category == vendor.category) {
                item.copy(committed = item.committed + pkg.price)
            } else {
                item
            }
        }

        // Also Auto-complete task corresponding to this booking category if it exists
        val updatedTasks = _uiState.value.tasks.map { t ->
            if (t.category == vendor.category && !t.isCompleted) {
                t.copy(isCompleted = true)
            } else {
                t
            }
        }

        _uiState.value = _uiState.value.copy(
            bookings = _uiState.value.bookings + newBooking,
            budgetAllocation = updatedBudgets,
            tasks = updatedTasks,
            loyaltyPoints = _uiState.value.loyaltyPoints + 150 // award booking loyalty credit
        )
    }

    fun releaseEscrow(bookingId: String) {
        val updatedBookings = _uiState.value.bookings.map { b ->
            if (b.id == bookingId) {
                // Modify booking status as completed and escrow as released
                b.copy(status = "Completed", escrowStatus = EscrowStatus.RELEASED)
            } else {
                b
            }
        }

        // Move items from committed to spent
        val targetBooking = _uiState.value.bookings.find { it.id == bookingId }
        val updatedBudgets = if (targetBooking != null) {
            _uiState.value.budgetAllocation.map { item ->
                if (item.category == targetBooking.vendorCategory) {
                    item.copy(
                        committed = (item.committed - targetBooking.amount).coerceAtLeast(0.0),
                        spent = item.spent + targetBooking.amount
                    )
                } else {
                    item
                }
            }
        } else {
            _uiState.value.budgetAllocation
        }

        _uiState.value = _uiState.value.copy(
            bookings = updatedBookings,
            budgetAllocation = updatedBudgets
        )
    }

    fun claimReferralPoint(vendorName: String, category: String, points: Int) {
        _uiState.value = _uiState.value.copy(
            loyaltyPoints = _uiState.value.loyaltyPoints + points
        )
    }

    fun registerCorporateEvent(
        companyName: String,
        gst: String,
        eventType: String,
        targetTechPark: String,
        guestCount: Int,
        budget: Double,
        date: String
    ) {
        val id = "corp_${System.currentTimeMillis()}"
        val newCorp = CorporateBooking(
            id = id,
            companyName = companyName,
            gstNumber = gst,
            eventType = eventType,
            date = date,
            techParkTarget = targetTechPark,
            budget = budget
        )

        _uiState.value = _uiState.value.copy(
            corporateBookings = _uiState.value.corporateBookings + newCorp
        )
    }

    fun selfRegisterVendor(
        name: String,
        category: String,
        city: String,
        basePrice: Double,
        about: String,
        packageDesc: String,
        aadhaar: String,
        gst: String,
        fssai: String,
        tier: String
    ) {
        val newVendorId = "self_v_${System.currentTimeMillis()}"
        val newVendor = Vendor(
            id = newVendorId,
            name = name,
            category = category,
            city = city,
            rating = 5.0f,
            reviewCount = 1,
            startingPrice = basePrice,
            kycVerified = true, // instantly auto-verified for prototype
            imageResUrl = "https://images.unsplash.com/photo-1511795409834-ef04bbd61622?auto=format&fit=crop&q=80&w=400", // Generic celebration
            about = "$about. Tier: $tier. Govt KYC: UIDAI($aadhaar), GST($gst), FSSAI($fssai)",
            packages = listOf(VendorPackage("Standard Celebration Package", basePrice, packageDesc, listOf("Services as listed", "Dedicated coordinator team", "KYC documents supplied")))
        )

        _uiState.value = _uiState.value.copy(
            selfVendors = _uiState.value.selfVendors + newVendor
        )
    }

    fun addExpense(title: String, category: String, vendorName: String, amount: Double, date: String) {
        val newExpense = Expense(
            id = "exp_${System.currentTimeMillis()}",
            title = title,
            vendorName = vendorName,
            category = category,
            amount = amount,
            date = date
        )
        
        // Also update spent on the corresponding BudgetItem in budgetAllocation
        val updatedBudgets = _uiState.value.budgetAllocation.map { item ->
            if (item.category.equals(category, ignoreCase = true)) {
                item.copy(spent = item.spent + amount)
            } else {
                item
            }
        }
        
        _uiState.value = _uiState.value.copy(
            expenses = _uiState.value.expenses + newExpense,
            budgetAllocation = updatedBudgets
        )
    }
    
    fun deleteExpense(expenseId: String) {
        val expense = _uiState.value.expenses.find { it.id == expenseId } ?: return
        val updatedExpenses = _uiState.value.expenses.filter { it.id != expenseId }
        
        // Subtract from budget spent
        val updatedBudgets = _uiState.value.budgetAllocation.map { item ->
            if (item.category.equals(expense.category, ignoreCase = true)) {
                item.copy(spent = (item.spent - expense.amount).coerceAtLeast(0.0))
            } else {
                item
            }
        }
        
        _uiState.value = _uiState.value.copy(
            expenses = updatedExpenses,
            budgetAllocation = updatedBudgets
        )
    }
}
