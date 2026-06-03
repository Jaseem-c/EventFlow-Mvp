package com.example.data

import androidx.compose.ui.graphics.vector.ImageVector

enum class EventType(val displayName: String, val emoji: String) {
    WEDDING("💍 Wedding", "💍"),
    HOUSEWARMING("🏠 Griha Pravesh", "🏠"),
    BIRTHDAY("🎂 Birthday", "🎂"),
    BABY_SHOWER("👶 Baby Shower & Naming", "👶"),
    CORPORATE("🏢 Corporate Event", "🏢")
}

data class Event(
    val id: String,
    val type: EventType,
    val title: String,
    val date: String,
    val guestCount: Int,
    val budget: Double,
    val city: String,
    val collaborators: List<Collaborator> = emptyList(),
    val status: String = "Upcoming"
)

enum class UserRole(val displayName: String, val description: String) {
    CLIENT("Host/Client", "Plan events, hire premium vendors, budget costs"),
    VENDOR("Service Vendor", "Manage catalog, respond to leads, track analytics"),
    ADMIN("Platform Admin", "Moderate KYC verification, inspect global transactions")
}

data class KycRequest(
    val id: String,
    val vendorName: String,
    val category: String,
    val city: String,
    val basePrice: Double,
    val aadhaar: String,
    val gst: String,
    val fssai: String,
    val status: String = "Pending" // "Pending", "Approved", "Rejected"
)

enum class CollaboratorRole(val title: String) {
    OWNER("Owner (Full Control)"),
    CO_PLANNER("Co-planner (Book & Approve)"),
    VIEWER("Viewer (Read-Only)"),
    COORDINATOR("Coordinator (Day-of Tasks)")
}

data class Collaborator(
    val name: String,
    val role: CollaboratorRole,
    val email: String,
    val phone: String
)

data class Task(
    val id: String,
    val eventId: String,
    val title: String,
    val category: String,
    val daysRemaining: Int,
    val isCompleted: Boolean = false,
    val isAiGenerated: Boolean = false,
    val costEstimate: Double = 0.0
)

data class Vendor(
    val id: String,
    val name: String,
    val category: String,
    val city: String,
    val rating: Float,
    val reviewCount: Int,
    val startingPrice: Double,
    val kycVerified: Boolean,
    val imageResUrl: String, // Mocked online high-res images for beautiful visuals
    val about: String,
    val packages: List<VendorPackage> = emptyList(),
    val isBookable: Boolean = true, // bookable vs non-bookable (Clothing, Jewellery generate referral coupon)
    val referralBonus: String? = null
)

data class VendorPackage(
    val name: String,
    val price: Double,
    val description: String,
    val inclusions: List<String>
)

enum class EscrowStatus(val displayName: String) {
    PENDING("Payment Initiated"),
    HELD_IN_ESCROW("Held safely in Escrow"),
    RELEASED("Released to Vendor"),
    CANCELLED("Refunded to User")
}

data class Booking(
    val id: String,
    val eventId: String,
    val vendorId: String,
    val vendorName: String,
    val vendorCategory: String,
    val packageName: String,
    val amount: Double,
    val status: String, // "Pending", "Confirmed", "Completed", "Cancelled"
    val escrowStatus: EscrowStatus,
    val transactionId: String,
    val date: String
)

data class BudgetItem(
    val category: String,
    val allocated: Double,
    val spent: Double,
    val committed: Double
)

data class Expense(
    val id: String,
    val title: String,
    val vendorName: String,
    val category: String,
    val amount: Double,
    val date: String
)
