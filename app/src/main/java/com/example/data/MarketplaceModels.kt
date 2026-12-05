package com.example.data

import androidx.annotation.DrawableRes

/**
 * Domain models for ShubhVivah Wedding Service Marketplace.
 * BACKEND_HOOK: Every data class here maps 1:1 to a Firestore collection or Supabase Postgres table.
 */

enum class UserRole {
    CUSTOMER,
    VENDOR,
    ADMIN
}

enum class CommissionType {
    PERCENTAGE,
    FIXED
}

enum class KycStatus {
    PENDING,
    VERIFIED,
    REJECTED
}

enum class LocationFilterScope {
    ALL_INDIA,
    STATE_LEVEL,
    DISTRICT_LEVEL,
    TOP_RATED
}

enum class BookingStatus(
    val stepIndex: Int,
    val labelHi: String,
    val labelEn: String
) {
    REQUESTED(0, "रिक्वेस्ट आई", "Request Sent"),
    ADMIN_REVIEWING(1, "एडमिन रिव्यू", "Admin Reviewing"),
    SENT_TO_VENDOR(2, "वेंडर को भेजा", "Sent to Vendor"),
    VENDOR_ACCEPTED(3, "वेंडर ने स्वीकारा", "Vendor Accepted"),
    ADVANCE_PAID(4, "एडवांस जमा (एस्क्रो)", "Advance Paid (Escrow)"),
    CONFIRMED(5, "बुकिंग कन्फ़र्म्ड", "Confirmed"),
    EVENT_DAY(6, "इवेंट वाला दिन", "Event Day"),
    COMPLETED(7, "सेवा पूरी हुई", "Completed"),
    REVIEWED(8, "रिव्यू पूरा", "Reviewed"),
    CANCELLED(-1, "रद्द की गई", "Cancelled"),
    VENDOR_REJECTED(-2, "वेंडर अस्वीकृत", "Vendor Rejected");

    companion object {
        val activePipeline = listOf(
            REQUESTED,
            ADMIN_REVIEWING,
            SENT_TO_VENDOR,
            VENDOR_ACCEPTED,
            ADVANCE_PAID,
            CONFIRMED,
            EVENT_DAY,
            COMPLETED,
            REVIEWED
        )
    }
}

enum class EscrowStatus(val labelHi: String, val labelEn: String) {
    UNPAID("एडवांस बाकी", "Advance Pending"),
    HELD_SAFE("सेफ़ एस्क्रो में सुरक्षित", "Held Safely in Escrow"),
    RELEASED_TO_VENDOR("वेंडर को भुगतान पूरा", "Released to Vendor"),
    REFUNDED("ग्राहक को रिफ़ंड", "Refunded to Customer")
}

data class ServiceCategory(
    val id: String,
    val nameHi: String,
    val nameEn: String,
    val iconKey: String,
    val commissionType: CommissionType = CommissionType.PERCENTAGE,
    val commissionValue: Int = 20 // e.g., 20% or ₹2000 fixed
)

data class VendorPackage(
    val id: String,
    val titleHi: String,
    val titleEn: String,
    val price: Int,
    val featuresHi: List<String>,
    val featuresEn: List<String>
)

data class VendorReview(
    val id: String,
    val vendorId: String,
    val customerName: String,
    val rating: Int,
    val comment: String,
    val date: String,
    val isApproved: Boolean = true
)

data class Vendor(
    val id: String,
    val businessNameHi: String,
    val businessNameEn: String,
    val ownerName: String,
    val categoryId: String,
    val phone: String,
    val whatsapp: String,
    val state: String,
    val district: String,
    val block: String,
    val village: String,
    val serviceAreas: List<String>,
    val experienceYears: Int,
    val aadhaarLast4: String,
    val kycStatus: KycStatus,
    val isApproved: Boolean,
    val isBlocked: Boolean = false,
    val isVerifiedBadge: Boolean = true,
    val isTopRated: Boolean = false,
    val rating: Double,
    val reviewCount: Int,
    val basePrice: Int,
    val packages: List<VendorPackage>,
    @DrawableRes val coverDrawable: Int,
    @DrawableRes val galleryDrawables: List<Int>,
    val customPhotoUris: List<String> = emptyList(),
    val videoReelTitleHi: String,
    val videoReelTitleEn: String,
    val busyDates: Set<String> = emptySet(),
    val bioHi: String,
    val bioEn: String
)

data class Booking(
    val id: String,
    val customerName: String,
    val customerPhone: String,
    val vendorId: String,
    val vendorNameHi: String,
    val vendorNameEn: String,
    val categoryId: String,
    val packageName: String,
    val eventDate: String,
    val state: String,
    val district: String,
    val block: String,
    val village: String,
    val totalAmount: Int,
    val couponCode: String? = null,
    val couponDiscount: Int = 0,
    val finalAmount: Int,
    val commissionType: CommissionType,
    val commissionValue: Int,
    val adminCommissionAmount: Int,
    val vendorPayoutAmount: Int,
    val advancePaid: Int = 0,
    val paymentMethod: String = "UPI",
    val escrowStatus: EscrowStatus = EscrowStatus.UNPAID,
    val vendorPayoutCompleted: Boolean = false,
    val status: BookingStatus = BookingStatus.REQUESTED,
    val createdAt: String,
    val notes: String = "",
    val reviewRating: Int? = null,
    val reviewComment: String? = null,
    val bundleId: String? = null
) {
    val remainingCustomerAmount: Int
        get() = (finalAmount - advancePaid).coerceAtLeast(0)
}

data class PackageCartItem(
    val vendor: Vendor,
    val selectedPackage: VendorPackage,
    val eventDate: String
)

data class Coupon(
    val code: String,
    val titleHi: String,
    val titleEn: String,
    val discountPercent: Int,
    val maxDiscount: Int,
    val isActive: Boolean = true
)

data class PromoBanner(
    val id: String,
    val titleHi: String,
    val titleEn: String,
    val subtitleHi: String,
    val subtitleEn: String,
    val badgeHi: String,
    val badgeEn: String,
    val isActive: Boolean = true
)

data class Complaint(
    val id: String,
    val raisedByName: String,
    val raisedByPhone: String,
    val bookingId: String,
    val subject: String,
    val description: String,
    val isResolved: Boolean = false,
    val adminReply: String = "",
    val createdAt: String
)

data class ChatMessage(
    val id: String,
    val vendorId: String,
    val senderIsCustomer: Boolean,
    val senderName: String,
    val text: String,
    val timeLabel: String
)

data class AppNotification(
    val id: String,
    val targetRole: UserRole,
    val titleHi: String,
    val titleEn: String,
    val bodyHi: String,
    val bodyEn: String,
    val timeLabel: String,
    val whatsAppSynced: Boolean = true
)

data class ChecklistItem(
    val id: String,
    val titleHi: String,
    val titleEn: String,
    val phaseHi: String,
    val phaseEn: String,
    val isDone: Boolean = false
)

data class MuhuratDate(
    val date: String,
    val isoDate: String,
    val dayHi: String,
    val dayEn: String,
    val tithiHi: String,
    val tithiEn: String,
    val shubhTimeHi: String,
    val shubhTimeEn: String,
    val ratingLabelHi: String,
    val ratingLabelEn: String
)

data class BudgetEntry(
    val id: String,
    val categoryNameHi: String,
    val categoryNameEn: String,
    val estimatedAmount: Int,
    val actualSpent: Int
)

data class InviteCardDraft(
    val brideName: String = "प्रिया शर्मा",
    val groomName: String = "राहुल वर्मा",
    val weddingDate: String = "22 फरवरी 2027",
    val venue: String = "रॉयल मैरिज गार्डन, कंकड़बाग, पटना",
    val hostFamily: String = "शर्मा एवं वर्मा परिवार",
    val shlokHeader: String = "॥ श्री गणेशाय नमः ॥",
    val themeIndex: Int = 0
)
