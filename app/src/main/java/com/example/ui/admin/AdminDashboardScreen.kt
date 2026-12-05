package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.BookingPipelineStepper
import com.example.ui.i18n.bi
import com.example.ui.i18n.formatInr
import com.example.ui.theme.*
import com.example.util.MarketplaceUtils
import com.example.viewmodel.MarketplaceUiState

@Composable
fun AdminDashboardScreen(
    state: MarketplaceUiState,
    onLockAdmin: () -> Unit,
    onUpdateBookingStatus: (String, BookingStatus) -> Unit,
    onReleaseVendorPayout: (String) -> Unit,
    onApproveVendorKyc: (String, Boolean) -> Unit,
    onToggleBlockVendor: (String) -> Unit,
    onUpdateCommission: (String, CommissionType, Int) -> Unit,
    onAddCategory: (String, String, CommissionType, Int) -> Unit,
    onAddCoupon: (String, String, Int, Int) -> Unit,
    onToggleCoupon: (String) -> Unit,
    onAddBanner: (String, String, String, String) -> Unit,
    onToggleBanner: (String) -> Unit,
    onToggleReviewApproval: (String) -> Unit,
    onResolveComplaint: (String, String) -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        bi("डैशबोर्ड व रिपोर्ट", "Overview & Report"),
        bi("बुकिंग व पेआउट", "Bookings & Payouts"),
        bi("वेंडर व KYC", "Vendors & KYC"),
        bi("कमीशन व कैटेगरी", "Commission & Cats"),
        bi("ऑफ़र, शिकायत व रिव्यू", "Offers & Support")
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Admin Security Bar with 1-Tap Lock
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = FestiveGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = bi("एडमिन सुरक्षित मोड सक्रिय", "Admin Protected Mode Active"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                FilledTonalButton(
                    onClick = onLockAdmin,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("admin_lock_button")
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(bi("लॉक करें", "Lock"), style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        ScrollableTabRow(
            selectedTabIndex = subTab,
            edgePadding = 10.dp,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = subTab == idx,
                    onClick = { subTab = idx },
                    text = { Text(label, fontWeight = if (subTab == idx) FontWeight.Bold else FontWeight.Medium) },
                    modifier = Modifier.testTag("admin_tab_$idx")
                )
            }
        }

        when (subTab) {
            0 -> AdminOverviewAndLocationReportTab(state)
            1 -> AdminBookingsControlTab(state.bookings, onUpdateBookingStatus, onReleaseVendorPayout)
            2 -> AdminVendorsKycTab(state.vendors, onApproveVendorKyc, onToggleBlockVendor)
            3 -> AdminCommissionAndCategoryTab(state.categories, onUpdateCommission, onAddCategory)
            4 -> AdminOffersComplaintsReviewsTab(
                state = state,
                onAddCoupon = onAddCoupon,
                onToggleCoupon = onToggleCoupon,
                onAddBanner = onAddBanner,
                onToggleBanner = onToggleBanner,
                onToggleReviewApproval = onToggleReviewApproval,
                onResolveComplaint = onResolveComplaint
            )
        }
    }
}

@Composable
private fun AdminOverviewAndLocationReportTab(state: MarketplaceUiState) {
    val context = LocalContext.current
    val activeBookings = state.bookings.filter { it.status != BookingStatus.CANCELLED && it.status != BookingStatus.VENDOR_REJECTED }
    val totalGmv = activeBookings.sumOf { it.finalAmount }
    val totalAdminCommission = activeBookings.sumOf { it.adminCommissionAmount }
    val totalVendorShare = activeBookings.sumOf { it.vendorPayoutAmount }
    val totalAdvanceHeld = activeBookings.sumOf { it.advancePaid }
    val pendingKycCount = state.vendors.count { it.kycStatus == KycStatus.PENDING }

    val districtBreakdown = remember(state.bookings) {
        state.bookings.groupBy { "${it.district} (${it.state})" }
            .mapValues { (_, list) -> Triple(list.size, list.sumOf { it.finalAmount }, list.sumOf { it.adminCommissionAmount }) }
    }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                AdminKpiCard(bi("मेरा कुल कमीशन 💰", "My Commission 💰"), formatInr(totalAdminCommission), FestiveGreen, Modifier.weight(1f))
                AdminKpiCard(bi("कुल बुकिंग (GMV)", "Total GMV"), formatInr(totalGmv), MaterialTheme.colorScheme.primary, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                AdminKpiCard(bi("वेंडर का हिस्सा", "Vendor Share"), formatInr(totalVendorShare), WeddingGold, Modifier.weight(1f))
                AdminKpiCard(bi("ग्राहक एडवांस", "Advance Held"), formatInr(totalAdvanceHeld), RoyalCrimson, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                AdminKpiCard(bi("कुल वेंडर / KYC लंबित", "Vendors / Pending KYC"), "${state.vendors.size} / $pendingKycCount", MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
                AdminKpiCard(bi("कुल बुकिंग / शिकायत", "Bookings / Open Issues"), "${state.bookings.size} / ${state.complaints.count { !it.isResolved }}", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
            }
        }

        // Export Excel/CSV & Summary Report
        item {
            ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(bi("रिपोर्ट डाउनलोड / एक्सपोर्ट (Excel CSV / PDF शेयर)", "Export Report (Excel CSV / Summary)"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                val csv = MarketplaceUtils.buildAdminCsvReport(state.bookings)
                                MarketplaceUtils.sharePlainText(context, "ShubhVivah_Bookings_Report.csv", csv)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_export_csv_button")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(bi("Excel CSV", "Excel CSV"))
                        }
                        OutlinedButton(
                            onClick = {
                                val summary = buildString {
                                    appendLine("SHUBHVIVAH ADMIN EXECUTIVE REPORT")
                                    appendLine("Total Bookings: ${state.bookings.size}")
                                    appendLine("Total GMV: ${formatInr(totalGmv)}")
                                    appendLine("Admin Commission Earned: ${formatInr(totalAdminCommission)}")
                                    appendLine("Vendor Payout Total: ${formatInr(totalVendorShare)}")
                                    appendLine("Customer Advance Collected: ${formatInr(totalAdvanceHeld)}")
                                    appendLine("\nDistrict-Wise Breakdown:")
                                    districtBreakdown.forEach { (dist, stats) ->
                                        appendLine("- $dist: ${stats.first} orders | GMV ${formatInr(stats.second)} | Comm ${formatInr(stats.third)}")
                                    }
                                }
                                MarketplaceUtils.sharePlainText(context, "ShubhVivah_Admin_Summary.txt", summary)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(bi("सारांश रिपोर्ट", "PDF Summary"))
                        }
                    }
                }
            }
        }

        // Location-Wise Report (District / Block Breakdown)
        item {
            Text(bi("लोकेशन-वाइज़ ऑर्डर रिपोर्ट (ज़िला स्तर)", "Location-Wise Order Report (By District)"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(districtBreakdown.entries.toList()) { (districtLabel, stats) ->
            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("📍 $districtLabel", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(bi("${stats.first} ऑर्डर • कुल व्यापार ${formatInr(stats.second)}", "${stats.first} orders • GMV ${formatInr(stats.second)}"), style = MaterialTheme.typography.bodySmall)
                    }
                    Surface(color = FestiveGreenSoft, shape = RoundedCornerShape(10.dp)) {
                        Text(
                            "${bi("कमीशन", "Comm")}: ${formatInr(stats.third)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = FestiveGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(60.dp)) }
    }
}

@Composable
private fun AdminKpiCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
private fun AdminBookingsControlTab(
    bookings: List<Booking>,
    onUpdateBookingStatus: (String, BookingStatus) -> Unit,
    onReleaseVendorPayout: (String) -> Unit
) {
    val context = LocalContext.current
    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(bookings, key = { it.id }) { b ->
            ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${b.id} • ${b.eventDate}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Text(bi(b.vendorNameHi, b.vendorNameEn), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${bi("ग्राहक:", "Cust:")} ${b.customerName} (${b.customerPhone})", style = MaterialTheme.typography.bodySmall)
                            Text("📍 ${b.village}, ${b.block}, ${b.district}, ${b.state}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    // Auto-Calculated Commission & Split Card
                    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${bi("कुल रकम:", "Total:")} ${formatInr(b.finalAmount)}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                Text("${bi("मेरा कमीशन:", "My Comm:")} ${formatInr(b.adminCommissionAmount)}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = FestiveGreen)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${bi("वेंडर हिस्सा:", "Vendor Share:")} ${formatInr(b.vendorPayoutAmount)}", style = MaterialTheme.typography.bodySmall)
                                Text("${bi("एडवांस/बाकी:", "Adv/Bal:")} ${formatInr(b.advancePaid)} / ${formatInr(b.remainingCustomerAmount)}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    BookingPipelineStepper(b.status)

                    // Middle-man Workflow Action Controls
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        when (b.status) {
                            BookingStatus.REQUESTED -> {
                                Button(
                                    onClick = { onUpdateBookingStatus(b.id, BookingStatus.SENT_TO_VENDOR) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("admin_assign_${b.id}")
                                ) { Text(bi("रिव्यू कर वेंडर को भेजें →", "Assign to Vendor →")) }
                            }
                            BookingStatus.ADMIN_REVIEWING -> {
                                Button(
                                    onClick = { onUpdateBookingStatus(b.id, BookingStatus.SENT_TO_VENDOR) },
                                    modifier = Modifier.weight(1f)
                                ) { Text(bi("वेंडर को असाइन करें", "Send to Vendor")) }
                            }
                            BookingStatus.VENDOR_ACCEPTED, BookingStatus.ADVANCE_PAID -> {
                                Button(
                                    onClick = { onUpdateBookingStatus(b.id, BookingStatus.CONFIRMED) },
                                    colors = ButtonDefaults.buttonColors(containerColor = FestiveGreen),
                                    modifier = Modifier.weight(1f)
                                ) { Text(bi("बुकिंग कन्फ़र्म करें ✓", "Confirm Booking ✓")) }
                            }
                            BookingStatus.CONFIRMED -> {
                                Button(
                                    onClick = { onUpdateBookingStatus(b.id, BookingStatus.EVENT_DAY) },
                                    modifier = Modifier.weight(1f)
                                ) { Text(bi("इवेंट डे लाइव", "Mark Event Day")) }
                            }
                            BookingStatus.EVENT_DAY -> {
                                Button(
                                    onClick = { onUpdateBookingStatus(b.id, BookingStatus.COMPLETED) },
                                    colors = ButtonDefaults.buttonColors(containerColor = FestiveGreen),
                                    modifier = Modifier.weight(1f)
                                ) { Text(bi("पूरा हुआ मार्क करें", "Mark Completed")) }
                            }
                            else -> {}
                        }

                        if (!b.vendorPayoutCompleted && b.status.stepIndex >= BookingStatus.CONFIRMED.stepIndex) {
                            FilledTonalButton(onClick = { onReleaseVendorPayout(b.id) }) {
                                Text(bi("वेंडर पेआउट दें", "Pay Vendor"))
                            }
                        }

                        IconButton(onClick = {
                            MarketplaceUtils.openWhatsApp(
                                context,
                                b.customerPhone,
                                "शुभविवाह एडमिन अपडेट: आपकी बुकिंग ${b.id} का स्टेटस अब '${b.status.labelHi}' है।"
                            )
                        }) {
                            Icon(Icons.Rounded.Chat, contentDescription = "WhatsApp Notify", tint = WhatsAppGreen)
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(60.dp)) }
    }
}

@Composable
private fun AdminVendorsKycTab(
    vendors: List<Vendor>,
    onApproveVendorKyc: (String, Boolean) -> Unit,
    onToggleBlockVendor: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(vendors, key = { it.id }) { v ->
            ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bi(v.businessNameHi, v.businessNameEn), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${v.ownerName} • 📱 ${v.phone}", style = MaterialTheme.typography.bodySmall)
                            Text("📍 ${v.block}, ${v.district}, ${v.state}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("🪪 Aadhaar KYC: XXXX-XXXX-${v.aadhaarLast4} (${v.kycStatus.name})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Surface(
                            color = when {
                                v.isBlocked -> MaterialTheme.colorScheme.errorContainer
                                v.isApproved -> FestiveGreenSoft
                                else -> FestiveAmberSoft
                            },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                when {
                                    v.isBlocked -> bi("ब्लॉक्ड", "Blocked")
                                    v.isApproved -> bi("अप्रूव्ड ✓", "Approved ✓")
                                    else -> bi("लंबित", "Pending")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    v.isBlocked -> MaterialTheme.colorScheme.error
                                    v.isApproved -> FestiveGreen
                                    else -> FestiveAmber
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        if (!v.isApproved) {
                            Button(
                                onClick = { onApproveVendorKyc(v.id, true) },
                                colors = ButtonDefaults.buttonColors(containerColor = FestiveGreen),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_approve_vendor_${v.id}")
                            ) { Text(bi("अप्रूव व KYC वेरिफ़ाई ✓", "Approve & Verify KYC")) }
                        }
                        OutlinedButton(
                            onClick = { onToggleBlockVendor(v.id) },
                            border = BorderStroke(1.dp, if (v.isBlocked) FestiveGreen else MaterialTheme.colorScheme.error),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = if (v.isBlocked) FestiveGreen else MaterialTheme.colorScheme.error),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (v.isBlocked) bi("अनब्लॉक करें", "Unblock") else bi("ब्लॉक करें", "Block"))
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(60.dp)) }
    }
}

@Composable
private fun AdminCommissionAndCategoryTab(
    categories: List<ServiceCategory>,
    onUpdateCommission: (String, CommissionType, Int) -> Unit,
    onAddCategory: (String, String, CommissionType, Int) -> Unit
) {
    var newHi by remember { mutableStateOf("") }
    var newEn by remember { mutableStateOf("") }
    var newType by remember { mutableStateOf(CommissionType.PERCENTAGE) }
    var newVal by remember { mutableStateOf("20") }
    var editingCat by remember { mutableStateOf<ServiceCategory?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Add New Service Category Card
        item {
            ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(bi("➕ नई सेवा कैटेगरी जोड़ें", "➕ Add New Service Category"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = newHi, onValueChange = { newHi = it }, label = { Text(bi("हिंदी नाम", "Hindi Name")) }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = newEn, onValueChange = { newEn = it }, label = { Text(bi("अंग्रेज़ी नाम", "English Name")) }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        FilterChip(selected = newType == CommissionType.PERCENTAGE, onClick = { newType = CommissionType.PERCENTAGE }, label = { Text("% प्रतिशत") })
                        FilterChip(selected = newType == CommissionType.FIXED, onClick = { newType = CommissionType.FIXED }, label = { Text("₹ फ़िक्स") })
                        OutlinedTextField(
                            value = newVal,
                            onValueChange = { newVal = it.filter(Char::isDigit) },
                            label = { Text(if (newType == CommissionType.PERCENTAGE) "%" else "₹") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = {
                            if (newHi.isNotBlank() || newEn.isNotBlank()) {
                                onAddCategory(newHi, newEn, newType, newVal.toIntOrNull() ?: 15)
                                newHi = ""; newEn = ""; newVal = "20"
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_add_category_button")
                    ) { Text(bi("कैटेगरी जोड़ें", "Add Category")) }
                }
            }
        }

        item {
            Text(bi("कैटेगरी-वाइज़ कमीशन सेटिंग (${categories.size})", "Category-Wise Commission Rules (${categories.size})"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(categories, key = { it.id }) { cat ->
            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${cat.nameHi} (${cat.nameEn})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        val ruleLabel = if (cat.commissionType == CommissionType.PERCENTAGE)
                            "${cat.commissionValue}% ${bi("कमीशन (उदा: ₹10,000 पर ₹${cat.commissionValue * 100})", "Commission")}"
                        else
                            "${formatInr(cat.commissionValue)} ${bi("फ़िक्स प्रति बुकिंग", "Fixed per booking")}"
                        Text(ruleLabel, style = MaterialTheme.typography.bodySmall, color = FestiveGreen)
                    }
                    FilledTonalButton(onClick = { editingCat = cat }) {
                        Text(bi("बदलें", "Edit"))
                    }
                }
            }
        }
        item { Spacer(Modifier.height(60.dp)) }
    }

    editingCat?.let { cat ->
        var type by remember { mutableStateOf(cat.commissionType) }
        var valStr by remember { mutableStateOf(cat.commissionValue.toString()) }
        AlertDialog(
            onDismissRequest = { editingCat = null },
            title = { Text("${bi("कमीशन बदलें:", "Edit Commission:")} ${cat.nameHi}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = type == CommissionType.PERCENTAGE, onClick = { type = CommissionType.PERCENTAGE }, label = { Text("% Percentage") })
                        FilterChip(selected = type == CommissionType.FIXED, onClick = { type = CommissionType.FIXED }, label = { Text("₹ Fixed") })
                    }
                    OutlinedTextField(
                        value = valStr,
                        onValueChange = { valStr = it.filter(Char::isDigit) },
                        label = { Text(if (type == CommissionType.PERCENTAGE) bi("प्रतिशत (%)", "Percentage (%)") else bi("फ़िक्स रकम (₹)", "Fixed Amount (₹)")) },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateCommission(cat.id, type, valStr.toIntOrNull() ?: cat.commissionValue)
                    editingCat = null
                }) { Text(bi("सेव करें", "Save")) }
            },
            dismissButton = { TextButton(onClick = { editingCat = null }) { Text(bi("रद्द", "Cancel")) } }
        )
    }
}

@Composable
private fun AdminOffersComplaintsReviewsTab(
    state: MarketplaceUiState,
    onAddCoupon: (String, String, Int, Int) -> Unit,
    onToggleCoupon: (String) -> Unit,
    onAddBanner: (String, String, String, String) -> Unit,
    onToggleBanner: (String) -> Unit,
    onToggleReviewApproval: (String) -> Unit,
    onResolveComplaint: (String, String) -> Unit
) {
    var couponCode by remember { mutableStateOf("") }
    var couponPct by remember { mutableStateOf("10") }
    var couponMax by remember { mutableStateOf("2000") }
    var bannerTitle by remember { mutableStateOf("") }
    var bannerSub by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Coupon Creator
        item {
            ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(bi("🎟️ कूपन / ऑफ़र बनाएँ", "🎟️ Create Coupon / Offer"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = couponCode, onValueChange = { couponCode = it }, label = { Text(bi("कोड", "Code")) }, singleLine = true, modifier = Modifier.weight(1.2f))
                        OutlinedTextField(value = couponPct, onValueChange = { couponPct = it.filter(Char::isDigit) }, label = { Text("%") }, singleLine = true, modifier = Modifier.weight(0.8f))
                        OutlinedTextField(value = couponMax, onValueChange = { couponMax = it.filter(Char::isDigit) }, label = { Text("Max ₹") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Button(
                        onClick = {
                            if (couponCode.isNotBlank()) {
                                onAddCoupon(couponCode, "$couponPct% स्पेशल छूट", couponPct.toIntOrNull() ?: 10, couponMax.toIntOrNull() ?: 2000)
                                couponCode = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(bi("कूपन लाइव करें", "Publish Coupon")) }
                    state.coupons.forEach { c ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${c.code} (${c.discountPercent}% • Max ${formatInr(c.maxDiscount)})", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Switch(checked = c.isActive, onCheckedChange = { onToggleCoupon(c.code) })
                        }
                    }
                }
            }
        }

        // Banner Manager
        item {
            ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(bi("📢 होम बैनर मैनेजर", "📢 Home Banner Manager"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = bannerTitle, onValueChange = { bannerTitle = it }, label = { Text(bi("बैनर शीर्षक", "Banner Headline")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = bannerSub, onValueChange = { bannerSub = it }, label = { Text(bi("विवरण", "Subtitle")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (bannerTitle.isNotBlank()) {
                                onAddBanner(bannerTitle, bannerTitle, bannerSub, "NEW OFFER")
                                bannerTitle = ""; bannerSub = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(bi("बैनर जोड़ें", "Add Banner")) }
                    state.banners.forEach { bn ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(bi(bn.titleHi, bn.titleEn), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            Switch(checked = bn.isActive, onCheckedChange = { onToggleBanner(bn.id) })
                        }
                    }
                }
            }
        }

        // Complaints Moderation
        item {
            Text(bi("शिकायत मैनेजमेंट (${state.complaints.size})", "Complaint Management (${state.complaints.size})"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(state.complaints, key = { it.id }) { cmp ->
            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${cmp.id} • ${cmp.raisedByName}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                        Text(if (cmp.isResolved) bi("हल हुआ ✓", "Resolved ✓") else bi("लंबित", "Open"), color = if (cmp.isResolved) FestiveGreen else FestiveAmber, style = MaterialTheme.typography.labelSmall)
                    }
                    Text(cmp.subject, style = MaterialTheme.typography.titleSmall)
                    Text(cmp.description, style = MaterialTheme.typography.bodySmall)
                    if (!cmp.isResolved) {
                        Button(onClick = { onResolveComplaint(cmp.id, "वेंडर को निर्देश दे दिए गए हैं, आपकी माँग पूरी होगी।") }) {
                            Text(bi("समाधान मार्क करें ✓", "Mark Resolved ✓"))
                        }
                    }
                }
            }
        }

        // Review Moderation
        item {
            Text(bi("रिव्यू मॉडरेशन (${state.reviews.size})", "Review Moderation (${state.reviews.size})"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(state.reviews, key = { it.id }) { rev ->
            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${rev.customerName} (${"★".repeat(rev.rating)})", style = MaterialTheme.typography.labelLarge)
                        Text(rev.comment, style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(checked = rev.isApproved, onCheckedChange = { onToggleReviewApproval(rev.id) })
                }
            }
        }
        item { Spacer(Modifier.height(60.dp)) }
    }
}
