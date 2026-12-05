package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.R
import com.example.data.*
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class MarketplaceUiState(
    val language: AppLanguage = AppLanguage.HINDI,
    val isDarkMode: Boolean = false,
    val activeRole: UserRole = UserRole.CUSTOMER,
    val isAdminAuthenticated: Boolean = false,
    val isCustomerLoggedIn: Boolean = true,
    val customerName: String = "अमित कुमार",
    val customerPhone: String = "9835100200",
    val activeVendorId: String = "v_1",

    // Location & Discovery Filters
    val selectedState: String = "Bihar",
    val selectedDistrict: String = "",
    val selectedBlock: String = "",
    val selectedVillage: String = "",
    val selectedCategoryId: String? = null,
    val locationFilterScope: LocationFilterScope = LocationFilterScope.STATE_LEVEL,
    val searchQuery: String = "",
    val checkEventDate: String = "2027-02-22",
    val gpsStatusMessage: String? = null,

    // Core Marketplace Data
    val categories: List<ServiceCategory> = SampleMarketplaceData.initialCategories,
    val vendors: List<Vendor> = SampleMarketplaceData.initialVendors,
    val bookings: List<Booking> = SampleMarketplaceData.initialBookings,
    val reviews: List<VendorReview> = SampleMarketplaceData.initialReviews,
    val coupons: List<Coupon> = SampleMarketplaceData.initialCoupons,
    val banners: List<PromoBanner> = SampleMarketplaceData.initialBanners,
    val complaints: List<Complaint> = SampleMarketplaceData.initialComplaints,
    val chats: List<ChatMessage> = SampleMarketplaceData.initialChats,
    val notifications: List<AppNotification> = SampleMarketplaceData.initialNotifications,

    // Customer Tools & Cart
    val compareVendorIds: List<String> = emptyList(),
    val packageCart: List<PackageCartItem> = emptyList(),
    val checklist: List<ChecklistItem> = SampleMarketplaceData.initialChecklist,
    val budgetEntries: List<BudgetEntry> = SampleMarketplaceData.initialBudget,
    val weddingCountdownDate: String = "2027-02-22",
    val inviteDraft: InviteCardDraft = InviteCardDraft(),
    val referralCode: String = "SHUBH2026",
    val referralPoints: Int = 1500,

    // Transient UI Feedback
    val toastMessage: String? = null
)

/**
 * Central ViewModel controlling Customer, Vendor, and Admin marketplace flows.
 *
 * BACKEND_HOOK:
 * - Replace MutableStateFlow mutations with Firebase Firestore / Supabase repository calls.
 * - Attach SnapshotListener / Realtime Channels in init {} to sync bookings, notifications & chats live.
 * - Trigger Cloud Functions / Edge Functions on booking status change to dispatch WhatsApp Business API messages.
 */
class MarketplaceViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MarketplaceUiState())
    val uiState: StateFlow<MarketplaceUiState> = _uiState.asStateFlow()

    fun toggleLanguage() {
        _uiState.update {
            it.copy(language = if (it.language == AppLanguage.HINDI) AppLanguage.ENGLISH else AppLanguage.HINDI)
        }
    }

    fun toggleDarkMode() {
        _uiState.update { it.copy(isDarkMode = !it.isDarkMode) }
    }

    fun switchRole(role: UserRole) {
        _uiState.update { current ->
            if (role == UserRole.ADMIN && !current.isAdminAuthenticated) {
                current
            } else {
                current.copy(
                    activeRole = role,
                    // Auto-lock Admin panel when switching away so others cannot access it
                    isAdminAuthenticated = if (role == UserRole.ADMIN) current.isAdminAuthenticated else false
                )
            }
        }
    }

    /**
     * Verifies Admin panel passcode using constant-time SHA-256 digest comparison.
     * BACKEND_HOOK: In production with Firebase/Supabase, verify Admin role via server-side Auth custom claims.
     */
    fun verifyAdminPassword(input: String): Boolean {
        val digest = MessageDigest.getInstance("SHA-256")
        val inputHash = digest.digest(input.trim().toByteArray(Charsets.UTF_8))
        val expectedHash = digest.digest(ADMIN_PASSCODE.toByteArray(Charsets.UTF_8))
        val isMatch = MessageDigest.isEqual(inputHash, expectedHash)
        if (isMatch) {
            _uiState.update {
                it.copy(
                    isAdminAuthenticated = true,
                    activeRole = UserRole.ADMIN,
                    toastMessage = if (it.language == AppLanguage.HINDI)
                        "एडमिन पैनल अनलॉक हो गया!"
                    else
                        "Admin panel unlocked!"
                )
            }
        }
        return isMatch
    }

    fun lockAdminPanel() {
        _uiState.update {
            it.copy(
                isAdminAuthenticated = false,
                activeRole = UserRole.CUSTOMER,
                toastMessage = if (it.language == AppLanguage.HINDI)
                    "एडमिन पैनल सुरक्षित रूप से लॉक किया गया।"
                else
                    "Admin panel locked securely."
            )
        }
    }

    companion object {
        private const val ADMIN_PASSCODE = "11223344"
    }

    fun selectActiveVendorAccount(vendorId: String) {
        _uiState.update { it.copy(activeVendorId = vendorId) }
    }

    fun loginCustomerWithOtp(name: String, phone: String) {
        _uiState.update {
            it.copy(
                isCustomerLoggedIn = true,
                customerName = name.ifBlank { it.customerName },
                customerPhone = phone.ifBlank { it.customerPhone },
                toastMessage = if (it.language == AppLanguage.HINDI) "OTP सत्यापित! स्वागत है।" else "OTP Verified! Welcome."
            )
        }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    // ---------------- LOCATION & FILTERING ----------------

    fun setStateFilter(state: String) {
        _uiState.update {
            it.copy(
                selectedState = state,
                selectedDistrict = "",
                selectedBlock = "",
                selectedVillage = "",
                locationFilterScope = if (state.isBlank()) LocationFilterScope.ALL_INDIA else LocationFilterScope.STATE_LEVEL
            )
        }
    }

    fun setDistrictFilter(district: String) {
        _uiState.update {
            it.copy(
                selectedDistrict = district,
                selectedBlock = "",
                selectedVillage = "",
                locationFilterScope = if (district.isBlank()) LocationFilterScope.STATE_LEVEL else LocationFilterScope.DISTRICT_LEVEL
            )
        }
    }

    fun setBlockFilter(block: String) {
        _uiState.update { it.copy(selectedBlock = block, selectedVillage = "") }
    }

    fun setVillageFilter(village: String) {
        _uiState.update { it.copy(selectedVillage = village) }
    }

    fun setFilterScope(scope: LocationFilterScope) {
        _uiState.update {
            when (scope) {
                LocationFilterScope.ALL_INDIA -> it.copy(locationFilterScope = scope, selectedState = "", selectedDistrict = "", selectedBlock = "", selectedVillage = "")
                else -> it.copy(locationFilterScope = scope)
            }
        }
    }

    fun setCategoryFilter(categoryId: String?) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setCheckEventDate(date: String) {
        _uiState.update { it.copy(checkEventDate = date) }
    }

    fun applyDetectedLocation(state: String, district: String, viaGps: Boolean) {
        _uiState.update {
            it.copy(
                selectedState = state,
                selectedDistrict = district,
                selectedBlock = "",
                selectedVillage = "",
                locationFilterScope = if (district.isNotBlank()) LocationFilterScope.DISTRICT_LEVEL else LocationFilterScope.STATE_LEVEL,
                gpsStatusMessage = if (viaGps) "$district, $state" else null,
                toastMessage = if (it.language == AppLanguage.HINDI)
                    "लोकेशन सेट: ${district.ifBlank { state }}"
                else
                    "Location set: ${district.ifBlank { state }}"
            )
        }
    }

    fun getFilteredVendors(state: MarketplaceUiState = _uiState.value): List<Vendor> {
        return state.vendors.filter { v ->
            v.isApproved && !v.isBlocked &&
                (state.selectedCategoryId == null || v.categoryId == state.selectedCategoryId) &&
                when (state.locationFilterScope) {
                    LocationFilterScope.ALL_INDIA -> true
                    LocationFilterScope.TOP_RATED -> v.rating >= 4.8 || v.isTopRated
                    LocationFilterScope.STATE_LEVEL -> state.selectedState.isBlank() || v.state.equals(state.selectedState, true)
                    LocationFilterScope.DISTRICT_LEVEL -> {
                        (state.selectedState.isBlank() || v.state.equals(state.selectedState, true)) &&
                            (state.selectedDistrict.isBlank() || v.district.equals(state.selectedDistrict, true)) &&
                            (state.selectedBlock.isBlank() || v.block.equals(state.selectedBlock, true) || v.serviceAreas.any { it.equals(state.selectedBlock, true) }) &&
                            (state.selectedVillage.isBlank() || v.village.contains(state.selectedVillage, true))
                    }
                } &&
                (state.searchQuery.isBlank() ||
                    v.businessNameHi.contains(state.searchQuery, true) ||
                    v.businessNameEn.contains(state.searchQuery, true) ||
                    v.district.contains(state.searchQuery, true) ||
                    v.block.contains(state.searchQuery, true) ||
                    v.village.contains(state.searchQuery, true) ||
                    (state.categories.find { it.id == v.categoryId }?.let {
                        it.nameHi.contains(state.searchQuery, true) || it.nameEn.contains(state.searchQuery, true)
                    } ?: false))
        }.sortedByDescending { it.rating }
    }

    // ---------------- COMPARE & MULTI-SERVICE PACKAGE CART ----------------

    fun toggleCompareVendor(vendorId: String) {
        _uiState.update { st ->
            val current = st.compareVendorIds
            val updated = when {
                vendorId in current -> current - vendorId
                current.size >= 3 -> current.drop(1) + vendorId
                else -> current + vendorId
            }
            st.copy(compareVendorIds = updated)
        }
    }

    fun addToPackageCart(vendor: Vendor, pkg: VendorPackage, eventDate: String) {
        _uiState.update { st ->
            val filtered = st.packageCart.filterNot { it.vendor.id == vendor.id }
            st.copy(
                packageCart = filtered + PackageCartItem(vendor, pkg, eventDate),
                toastMessage = if (st.language == AppLanguage.HINDI)
                    "कॉम्बो पैकेज में जोड़ा गया (${filtered.size + 1} सेवाएँ)"
                else
                    "Added to combo package (${filtered.size + 1} services)"
            )
        }
    }

    fun removeFromPackageCart(vendorId: String) {
        _uiState.update { st ->
            st.copy(packageCart = st.packageCart.filterNot { it.vendor.id == vendorId })
        }
    }

    // ---------------- COMMISSION ENGINE & BOOKING FLOW ----------------

    fun calculateCommission(categoryId: String, finalAmount: Int): Triple<CommissionType, Int, Int> {
        val cat = _uiState.value.categories.find { it.id == categoryId }
        val type = cat?.commissionType ?: CommissionType.PERCENTAGE
        val value = cat?.commissionValue ?: 20
        val commission = when (type) {
            CommissionType.PERCENTAGE -> ((finalAmount * value) / 100.0).toInt()
            CommissionType.FIXED -> value.coerceAtMost(finalAmount)
        }
        return Triple(type, value, commission)
    }

    fun calculateCouponDiscount(couponCode: String, amount: Int): Int {
        val coupon = _uiState.value.coupons.find { it.code.equals(couponCode.trim(), true) && it.isActive } ?: return 0
        val pct = (amount * coupon.discountPercent) / 100
        return pct.coerceAtMost(coupon.maxDiscount).coerceAtMost(amount)
    }

    fun createBooking(
        vendor: Vendor,
        pkg: VendorPackage,
        eventDate: String,
        stateName: String,
        districtName: String,
        blockName: String,
        villageName: String,
        couponCode: String,
        advanceAmount: Int,
        paymentMethod: String,
        notes: String,
        bundleId: String? = null
    ): Booking {
        val st = _uiState.value
        val discount = calculateCouponDiscount(couponCode, pkg.price)
        val finalAmount = (pkg.price - discount).coerceAtLeast(0)
        val (commType, commVal, adminComm) = calculateCommission(vendor.categoryId, finalAmount)
        val vendorShare = (finalAmount - adminComm).coerceAtLeast(0)
        val bookingId = "SV-2026-${105 + st.bookings.size}"
        val today = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())

        val newBooking = Booking(
            id = bookingId,
            customerName = st.customerName,
            customerPhone = st.customerPhone,
            vendorId = vendor.id,
            vendorNameHi = vendor.businessNameHi,
            vendorNameEn = vendor.businessNameEn,
            categoryId = vendor.categoryId,
            packageName = "${pkg.titleHi} / ${pkg.titleEn}",
            eventDate = eventDate,
            state = stateName.ifBlank { vendor.state },
            district = districtName.ifBlank { vendor.district },
            block = blockName.ifBlank { vendor.block },
            village = villageName.ifBlank { vendor.village },
            totalAmount = pkg.price,
            couponCode = couponCode.trim().uppercase().ifBlank { null },
            couponDiscount = discount,
            finalAmount = finalAmount,
            commissionType = commType,
            commissionValue = commVal,
            adminCommissionAmount = adminComm,
            vendorPayoutAmount = vendorShare,
            advancePaid = advanceAmount,
            paymentMethod = if (advanceAmount > 0) paymentMethod else "Pending",
            escrowStatus = if (advanceAmount > 0) EscrowStatus.HELD_SAFE else EscrowStatus.UNPAID,
            status = BookingStatus.REQUESTED,
            createdAt = today,
            notes = notes,
            bundleId = bundleId
        )

        // BACKEND_HOOK: Push newBooking to Firestore `bookings/$bookingId` and trigger Admin notification.
        _uiState.update { current ->
            current.copy(
                bookings = listOf(newBooking) + current.bookings,
                notifications = listOf(
                    AppNotification(
                        id = "n_${System.currentTimeMillis()}",
                        targetRole = UserRole.ADMIN,
                        titleHi = "नई बुकिंग रिक्वेस्ट ($bookingId)",
                        titleEn = "New Booking Request ($bookingId)",
                        bodyHi = "${newBooking.customerName} ने ${newBooking.district}/${newBooking.block} के लिए ${vendor.businessNameHi} बुक किया।",
                        bodyEn = "${newBooking.customerName} requested ${vendor.businessNameEn} for ${newBooking.district}/${newBooking.block}.",
                        timeLabel = "Just now"
                    ),
                    AppNotification(
                        id = "n_${System.currentTimeMillis() + 1}",
                        targetRole = UserRole.CUSTOMER,
                        titleHi = "रिक्वेस्ट भेजी गई ($bookingId)",
                        titleEn = "Request Submitted ($bookingId)",
                        bodyHi = "आपकी बुकिंग एडमिन के पास रिव्यू के लिए पहुँच गई है।",
                        bodyEn = "Your booking request is now with Admin for review.",
                        timeLabel = "Just now"
                    )
                ) + current.notifications,
                toastMessage = if (current.language == AppLanguage.HINDI)
                    "बुकिंग रिक्वेस्ट ($bookingId) एडमिन को भेज दी गई!"
                else
                    "Booking request ($bookingId) sent to Admin!"
            )
        }
        return newBooking
    }

    fun checkoutPackageCart(
        stateName: String,
        districtName: String,
        blockName: String,
        villageName: String,
        couponCode: String,
        payAdvanceNow: Boolean,
        paymentMethod: String
    ) {
        val items = _uiState.value.packageCart
        if (items.isEmpty()) return
        val bundleId = "BUNDLE-${System.currentTimeMillis() % 10000}"
        items.forEach { item ->
            val adv = if (payAdvanceNow) (item.selectedPackage.price * 25) / 100 else 0
            createBooking(
                vendor = item.vendor,
                pkg = item.selectedPackage,
                eventDate = item.eventDate,
                stateName = stateName,
                districtName = districtName,
                blockName = blockName,
                villageName = villageName,
                couponCode = couponCode,
                advanceAmount = adv,
                paymentMethod = paymentMethod,
                notes = "Multi-Service Combo ($bundleId)",
                bundleId = bundleId
            )
        }
        _uiState.update { it.copy(packageCart = emptyList()) }
    }

    fun updateBookingStatus(bookingId: String, newStatus: BookingStatus, note: String? = null) {
        _uiState.update { st ->
            val updatedBookings = st.bookings.map { b ->
                if (b.id != bookingId) b else {
                    val updatedEscrow = when (newStatus) {
                        BookingStatus.CANCELLED -> if (b.advancePaid > 0) EscrowStatus.REFUNDED else EscrowStatus.UNPAID
                        BookingStatus.COMPLETED, BookingStatus.REVIEWED -> EscrowStatus.RELEASED_TO_VENDOR
                        else -> b.escrowStatus
                    }
                    b.copy(
                        status = newStatus,
                        escrowStatus = updatedEscrow,
                        notes = note ?: b.notes
                    )
                }
            }
            val targetBooking = updatedBookings.find { it.id == bookingId }
            val updatedVendors = if (targetBooking != null && (newStatus == BookingStatus.CONFIRMED || newStatus == BookingStatus.VENDOR_ACCEPTED)) {
                st.vendors.map { v ->
                    if (v.id == targetBooking.vendorId) v.copy(busyDates = v.busyDates + targetBooking.eventDate) else v
                }
            } else st.vendors

            val notif = AppNotification(
                id = "n_${System.currentTimeMillis()}",
                targetRole = if (newStatus == BookingStatus.SENT_TO_VENDOR) UserRole.VENDOR else UserRole.CUSTOMER,
                titleHi = "स्टेटस अपडेट: ${newStatus.labelHi} ($bookingId)",
                titleEn = "Status Update: ${newStatus.labelEn} ($bookingId)",
                bodyHi = "${targetBooking?.vendorNameHi ?: ""} • लोकेशन: ${targetBooking?.district}/${targetBooking?.block}",
                bodyEn = "${targetBooking?.vendorNameEn ?: ""} • Location: ${targetBooking?.district}/${targetBooking?.block}",
                timeLabel = "Just now"
            )
            st.copy(
                bookings = updatedBookings,
                vendors = updatedVendors,
                notifications = listOf(notif) + st.notifications,
                toastMessage = if (st.language == AppLanguage.HINDI)
                    "स्टेटस अपडेट: ${newStatus.labelHi}"
                else
                    "Status updated: ${newStatus.labelEn}"
            )
        }
    }

    fun payBookingAdvance(bookingId: String, amount: Int, method: String) {
        _uiState.update { st ->
            val updated = st.bookings.map { b ->
                if (b.id != bookingId) b else {
                    val newAdvance = (b.advancePaid + amount).coerceAtMost(b.finalAmount)
                    val nextStatus = if (b.status == BookingStatus.VENDOR_ACCEPTED) BookingStatus.ADVANCE_PAID else b.status
                    b.copy(
                        advancePaid = newAdvance,
                        paymentMethod = "$method (Escrow)",
                        escrowStatus = EscrowStatus.HELD_SAFE,
                        status = nextStatus
                    )
                }
            }
            st.copy(
                bookings = updated,
                toastMessage = if (st.language == AppLanguage.HINDI)
                    "एडवांस सुरक्षित एस्क्रो में जमा हुआ!"
                else
                    "Advance paid & locked safely in Escrow!"
            )
        }
    }

    fun submitCustomerReview(bookingId: String, rating: Int, comment: String) {
        val booking = _uiState.value.bookings.find { it.id == bookingId } ?: return
        val today = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        val review = VendorReview(
            id = "rev_${System.currentTimeMillis()}",
            vendorId = booking.vendorId,
            customerName = "${booking.customerName} (${booking.district})",
            rating = rating,
            comment = comment,
            date = today
        )
        _uiState.update { st ->
            val updatedBookings = st.bookings.map {
                if (it.id == bookingId) it.copy(
                    status = BookingStatus.REVIEWED,
                    reviewRating = rating,
                    reviewComment = comment
                ) else it
            }
            val updatedVendors = st.vendors.map { v ->
                if (v.id != booking.vendorId) v else {
                    val newCount = v.reviewCount + 1
                    val newAvg = ((v.rating * v.reviewCount) + rating) / newCount
                    v.copy(rating = (Math.round(newAvg * 10.0) / 10.0), reviewCount = newCount)
                }
            }
            st.copy(
                bookings = updatedBookings,
                vendors = updatedVendors,
                reviews = listOf(review) + st.reviews,
                toastMessage = if (st.language == AppLanguage.HINDI) "रिव्यू के लिए धन्यवाद!" else "Thank you for your review!"
            )
        }
    }

    // ---------------- VENDOR ACTIONS ----------------

    fun registerNewVendor(
        businessNameHi: String,
        businessNameEn: String,
        ownerName: String,
        categoryId: String,
        phone: String,
        stateName: String,
        districtName: String,
        blockName: String,
        villageName: String,
        serviceAreasCsv: String,
        experienceYears: Int,
        aadhaarLast4: String,
        basePrice: Int,
        bioHi: String
    ) {
        val id = "v_${System.currentTimeMillis() % 10000}"
        val areas = serviceAreasCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
            .ifEmpty { listOf(blockName.ifBlank { districtName }) }
        val newVendor = Vendor(
            id = id,
            businessNameHi = businessNameHi.ifBlank { businessNameEn },
            businessNameEn = businessNameEn.ifBlank { businessNameHi },
            ownerName = ownerName,
            categoryId = categoryId,
            phone = phone,
            whatsapp = "91${phone.filter { it.isDigit() }.takeLast(10)}",
            state = stateName,
            district = districtName,
            block = blockName,
            village = villageName,
            serviceAreas = areas,
            experienceYears = experienceYears,
            aadhaarLast4 = aadhaarLast4.takeLast(4).ifBlank { "1234" },
            kycStatus = KycStatus.PENDING,
            isApproved = false,
            isVerifiedBadge = false,
            rating = 4.8,
            reviewCount = 1,
            basePrice = basePrice,
            packages = listOf(
                VendorPackage(
                    "pkg_${id}_1",
                    "स्टैंडर्ड पैकेज",
                    "Standard Package",
                    basePrice,
                    listOf("क्वालिटी सेवा गारंटी", "समय पर सेटअप", "लोकल सपोर्ट टीम"),
                    listOf("Quality Service Guarantee", "On-time Setup", "Local Support Team")
                ),
                VendorPackage(
                    "pkg_${id}_2",
                    "रॉयल प्रीमियम पैकेज",
                    "Royal Premium Package",
                    (basePrice * 1.6).toInt(),
                    listOf("प्रीमियम डेकोर व फुल टीम", "VIP सेवा", "फ़्री बैकअप सपोर्ट"),
                    listOf("Premium Setup & Full Crew", "VIP Service", "Free Backup Support")
                )
            ),
            coverDrawable = R.drawable.img_vendor_stage_1796482050115,
            galleryDrawables = listOf(R.drawable.img_vendor_stage_1796482050115),
            videoReelTitleHi = "वेंडर पोर्टफ़ोलियो डेमो",
            videoReelTitleEn = "Vendor Portfolio Reel",
            bioHi = bioHi.ifBlank { "$districtName एवं आसपास के प्रखंडों में विश्वसनीय शादी सेवा।" },
            bioEn = "Trusted wedding service in $districtName & nearby blocks."
        )
        _uiState.update { st ->
            st.copy(
                vendors = listOf(newVendor) + st.vendors,
                activeVendorId = id,
                notifications = listOf(
                    AppNotification(
                        "n_${System.currentTimeMillis()}",
                        UserRole.ADMIN,
                        "नया वेंडर रजिस्ट्रेशन (KYC बाकी)",
                        "New Vendor Registration (KYC Pending)",
                        "${newVendor.businessNameHi} ($districtName) ने रजिस्ट्रेशन किया है।",
                        "${newVendor.businessNameEn} ($districtName) registered for approval.",
                        "Just now"
                    )
                ) + st.notifications,
                toastMessage = if (st.language == AppLanguage.HINDI)
                    "वेंडर रजिस्ट्रेशन सफल! एडमिन अप्रूवल के बाद लाइव होगा।"
                else
                    "Vendor registered! Goes live once Admin approves KYC."
            )
        }
    }

    fun toggleVendorBusyDate(vendorId: String, date: String) {
        _uiState.update { st ->
            st.copy(
                vendors = st.vendors.map { v ->
                    if (v.id != vendorId) v else {
                        val next = if (date in v.busyDates) v.busyDates - date else v.busyDates + date
                        v.copy(busyDates = next)
                    }
                }
            )
        }
    }

    fun addVendorPackage(vendorId: String, titleHi: String, titleEn: String, price: Int, featuresCsv: String) {
        val features = featuresCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
            .ifEmpty { listOf("फुल शादी सेवा / Full Wedding Service") }
        val pkg = VendorPackage(
            id = "pkg_${System.currentTimeMillis() % 10000}",
            titleHi = titleHi.ifBlank { titleEn },
            titleEn = titleEn.ifBlank { titleHi },
            price = price,
            featuresHi = features,
            featuresEn = features
        )
        _uiState.update { st ->
            st.copy(
                vendors = st.vendors.map { v ->
                    if (v.id == vendorId) v.copy(packages = v.packages + pkg) else v
                },
                toastMessage = if (st.language == AppLanguage.HINDI) "नया पैकेज जोड़ा गया!" else "New package added!"
            )
        }
    }

    fun addVendorPortfolioPhotoUri(vendorId: String, uriString: String) {
        _uiState.update { st ->
            st.copy(
                vendors = st.vendors.map { v ->
                    if (v.id == vendorId) v.copy(customPhotoUris = v.customPhotoUris + uriString) else v
                },
                toastMessage = if (st.language == AppLanguage.HINDI) "फ़ोटो पोर्टफ़ोलियो में जुड़ी!" else "Photo added to portfolio!"
            )
        }
    }

    // ---------------- ADMIN CONTROL PANEL ACTIONS ----------------

    fun approveVendorAndKyc(vendorId: String, approve: Boolean) {
        _uiState.update { st ->
            st.copy(
                vendors = st.vendors.map { v ->
                    if (v.id != vendorId) v else v.copy(
                        isApproved = approve,
                        isVerifiedBadge = approve,
                        kycStatus = if (approve) KycStatus.VERIFIED else KycStatus.REJECTED,
                        isBlocked = false
                    )
                },
                toastMessage = if (st.language == AppLanguage.HINDI)
                    if (approve) "वेंडर अप्रूव्ड व वेरिफ़ाइड बैज चालू!" else "वेंडर KYC अस्वीकृत।"
                else
                    if (approve) "Vendor Approved & Verified Badge Active!" else "Vendor KYC Rejected."
            )
        }
    }

    fun toggleBlockVendor(vendorId: String) {
        _uiState.update { st ->
            st.copy(
                vendors = st.vendors.map { v ->
                    if (v.id == vendorId) v.copy(isBlocked = !v.isBlocked) else v
                }
            )
        }
    }

    fun updateCategoryCommission(categoryId: String, type: CommissionType, value: Int) {
        _uiState.update { st ->
            st.copy(
                categories = st.categories.map { c ->
                    if (c.id == categoryId) c.copy(commissionType = type, commissionValue = value) else c
                },
                toastMessage = if (st.language == AppLanguage.HINDI) "कमीशन नियम अपडेट हुआ!" else "Commission rule updated!"
            )
        }
    }

    fun addCustomCategory(nameHi: String, nameEn: String, type: CommissionType, value: Int) {
        if (nameHi.isBlank() && nameEn.isBlank()) return
        val newCat = ServiceCategory(
            id = "cat_${System.currentTimeMillis() % 10000}",
            nameHi = nameHi.ifBlank { nameEn },
            nameEn = nameEn.ifBlank { nameHi },
            iconKey = "star",
            commissionType = type,
            commissionValue = value
        )
        _uiState.update { st ->
            st.copy(
                categories = st.categories + newCat,
                toastMessage = if (st.language == AppLanguage.HINDI) "नई कैटेगरी जोड़ी गई!" else "New category added!"
            )
        }
    }

    fun markVendorPayoutCompleted(bookingId: String) {
        _uiState.update { st ->
            st.copy(
                bookings = st.bookings.map { b ->
                    if (b.id == bookingId) b.copy(
                        vendorPayoutCompleted = true,
                        escrowStatus = EscrowStatus.RELEASED_TO_VENDOR
                    ) else b
                },
                toastMessage = if (st.language == AppLanguage.HINDI) "वेंडर पेआउट ट्रांसफर दर्ज!" else "Vendor payout marked released!"
            )
        }
    }

    fun addCoupon(code: String, titleHi: String, discountPercent: Int, maxDiscount: Int) {
        if (code.isBlank()) return
        val coupon = Coupon(code.trim().uppercase(), titleHi.ifBlank { "$discountPercent% छूट" }, "$discountPercent% Off", discountPercent, maxDiscount, true)
        _uiState.update { st ->
            st.copy(
                coupons = listOf(coupon) + st.coupons.filterNot { it.code == coupon.code },
                toastMessage = if (st.language == AppLanguage.HINDI) "कूपन ${coupon.code} बनाया गया!" else "Coupon ${coupon.code} created!"
            )
        }
    }

    fun toggleCouponActive(code: String) {
        _uiState.update { st ->
            st.copy(coupons = st.coupons.map { if (it.code == code) it.copy(isActive = !it.isActive) else it })
        }
    }

    fun addPromoBanner(titleHi: String, titleEn: String, subtitleHi: String, badge: String) {
        if (titleHi.isBlank() && titleEn.isBlank()) return
        val banner = PromoBanner(
            id = "b_${System.currentTimeMillis() % 10000}",
            titleHi = titleHi.ifBlank { titleEn },
            titleEn = titleEn.ifBlank { titleHi },
            subtitleHi = subtitleHi,
            subtitleEn = subtitleHi,
            badgeHi = badge.ifBlank { "ऑफर" },
            badgeEn = badge.ifBlank { "OFFER" },
            isActive = true
        )
        _uiState.update { it.copy(banners = listOf(banner) + it.banners) }
    }

    fun toggleBannerActive(bannerId: String) {
        _uiState.update { st ->
            st.copy(banners = st.banners.map { if (it.id == bannerId) it.copy(isActive = !it.isActive) else it })
        }
    }

    fun toggleReviewApproval(reviewId: String) {
        _uiState.update { st ->
            st.copy(reviews = st.reviews.map { if (it.id == reviewId) it.copy(isApproved = !it.isApproved) else it })
        }
    }

    fun resolveComplaint(complaintId: String, reply: String) {
        _uiState.update { st ->
            st.copy(
                complaints = st.complaints.map { c ->
                    if (c.id == complaintId) c.copy(isResolved = true, adminReply = reply.ifBlank { "समस्या का समाधान कर दिया गया है।" }) else c
                },
                toastMessage = if (st.language == AppLanguage.HINDI) "शिकायत का समाधान दर्ज!" else "Complaint resolved!"
            )
        }
    }

    // ---------------- CHAT, COMPLAINTS & WEDDING TOOLS ----------------

    fun sendChatMessage(vendorId: String, text: String, fromCustomer: Boolean) {
        if (text.isBlank()) return
        val time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        val vendor = _uiState.value.vendors.find { it.id == vendorId }
        val msg = ChatMessage(
            id = "c_${System.currentTimeMillis()}",
            vendorId = vendorId,
            senderIsCustomer = fromCustomer,
            senderName = if (fromCustomer) _uiState.value.customerName else (vendor?.businessNameHi ?: "Vendor"),
            text = text.trim(),
            timeLabel = time
        )
        _uiState.update { it.copy(chats = it.chats + msg) }
    }

    fun submitComplaint(bookingId: String, subject: String, description: String) {
        if (subject.isBlank()) return
        val today = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        val cmp = Complaint(
            id = "CMP-${402 + _uiState.value.complaints.size}",
            raisedByName = _uiState.value.customerName,
            raisedByPhone = _uiState.value.customerPhone,
            bookingId = bookingId.ifBlank { "GENERAL" },
            subject = subject.trim(),
            description = description.trim(),
            createdAt = today
        )
        _uiState.update { st ->
            st.copy(
                complaints = listOf(cmp) + st.complaints,
                toastMessage = if (st.language == AppLanguage.HINDI) "शिकायत दर्ज (${cmp.id})। सपोर्ट टीम संपर्क करेगी।" else "Complaint logged (${cmp.id}). Support will contact you."
            )
        }
    }

    fun toggleChecklistItem(itemId: String) {
        _uiState.update { st ->
            st.copy(checklist = st.checklist.map { if (it.id == itemId) it.copy(isDone = !it.isDone) else it })
        }
    }

    fun addChecklistItem(title: String) {
        if (title.isBlank()) return
        _uiState.update { st ->
            st.copy(
                checklist = st.checklist + ChecklistItem(
                    id = "ck_${System.currentTimeMillis() % 10000}",
                    titleHi = title.trim(),
                    titleEn = title.trim(),
                    phaseHi = "कस्टम कार्य",
                    phaseEn = "Custom Task",
                    isDone = false
                )
            )
        }
    }

    fun updateWeddingCountdownDate(dateStr: String) {
        _uiState.update { it.copy(weddingCountdownDate = dateStr) }
    }

    fun updateBudgetEntry(id: String, estimated: Int, spent: Int) {
        _uiState.update { st ->
            st.copy(
                budgetEntries = st.budgetEntries.map {
                    if (it.id == id) it.copy(estimatedAmount = estimated, actualSpent = spent) else it
                }
            )
        }
    }

    fun addBudgetEntry(name: String, estimated: Int, spent: Int) {
        if (name.isBlank()) return
        _uiState.update { st ->
            st.copy(
                budgetEntries = st.budgetEntries + BudgetEntry(
                    id = "bg_${System.currentTimeMillis() % 10000}",
                    categoryNameHi = name.trim(),
                    categoryNameEn = name.trim(),
                    estimatedAmount = estimated,
                    actualSpent = spent
                )
            )
        }
    }

    fun updateInviteDraft(updater: (InviteCardDraft) -> InviteCardDraft) {
        _uiState.update { it.copy(inviteDraft = updater(it.inviteDraft)) }
    }
}
