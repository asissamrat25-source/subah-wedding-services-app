package com.example.ui.vendor

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.*
import com.example.ui.components.BookingPipelineStepper
import com.example.ui.components.SimpleDropdownField
import com.example.ui.i18n.bi
import com.example.ui.i18n.formatInr
import com.example.ui.theme.*
import com.example.util.MarketplaceUtils
import com.example.viewmodel.MarketplaceUiState

@Composable
fun VendorDashboardScreen(
    state: MarketplaceUiState,
    onSelectVendorAccount: (String) -> Unit,
    onUpdateBookingStatus: (String, BookingStatus) -> Unit,
    onToggleBusyDate: (String, String) -> Unit,
    onAddPackage: (String, String, String, Int, String) -> Unit,
    onAddPhotoUri: (String, String) -> Unit,
    onRegisterVendor: (
        nameHi: String,
        nameEn: String,
        owner: String,
        catId: String,
        phone: String,
        st: String,
        dist: String,
        blk: String,
        vil: String,
        areas: String,
        exp: Int,
        aadhaar: String,
        basePrice: Int,
        bio: String
    ) -> Unit
) {
    val activeVendor = state.vendors.find { it.id == state.activeVendorId } ?: state.vendors.first()
    val vendorBookings = remember(state.bookings, activeVendor.id) {
        state.bookings.filter { it.vendorId == activeVendor.id }
    }
    var subTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        bi("ऑर्डर (${vendorBookings.size})", "Orders (${vendorBookings.size})"),
        bi("कमाई", "Earnings"),
        bi("कैलेंडर व पैकेज", "Calendar & Rates"),
        bi("पोर्टफ़ोलियो / रजिस्टर", "Portfolio & Register")
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Active Vendor Switcher & KYC Status Header
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(bi("वेंडर डैशबोर्ड", "Vendor Dashboard"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(bi(activeVendor.businessNameHi, activeVendor.businessNameEn), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Surface(
                        color = when (activeVendor.kycStatus) {
                            KycStatus.VERIFIED -> FestiveGreenSoft
                            KycStatus.PENDING -> FestiveAmberSoft
                            KycStatus.REJECTED -> MaterialTheme.colorScheme.errorContainer
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = when (activeVendor.kycStatus) {
                                KycStatus.VERIFIED -> bi("वेरिफ़ाइड बैज ✓", "Verified ✓")
                                KycStatus.PENDING -> bi("KYC लंबित", "KYC Pending")
                                KycStatus.REJECTED -> bi("अस्वीकृत", "Rejected")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = when (activeVendor.kycStatus) {
                                KycStatus.VERIFIED -> FestiveGreen
                                KycStatus.PENDING -> FestiveAmber
                                KycStatus.REJECTED -> MaterialTheme.colorScheme.error
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                SimpleDropdownField(
                    label = bi("डेमो वेंडर अकाउंट चुनें", "Switch Vendor Account"),
                    value = bi(activeVendor.businessNameHi, activeVendor.businessNameEn),
                    options = state.vendors.map { it.id },
                    displayTransform = { id ->
                        val v = state.vendors.find { it.id == id }
                        v?.let { "${it.businessNameHi} (${it.district})" } ?: id
                    },
                    onSelect = onSelectVendorAccount
                )
            }
        }

        ScrollableTabRow(selectedTabIndex = subTab, edgePadding = 10.dp) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = subTab == idx,
                    onClick = { subTab = idx },
                    text = { Text(title, fontWeight = if (subTab == idx) FontWeight.Bold else FontWeight.Medium) },
                    modifier = Modifier.testTag("vendor_tab_$idx")
                )
            }
        }

        when (subTab) {
            0 -> VendorOrdersTab(vendorBookings, onUpdateBookingStatus)
            1 -> VendorEarningsTab(vendorBookings)
            2 -> VendorCalendarAndPackagesTab(activeVendor, onToggleBusyDate, onAddPackage)
            3 -> VendorPortfolioAndRegisterTab(activeVendor, state.categories, onAddPhotoUri, onRegisterVendor)
        }
    }
}

@Composable
private fun VendorOrdersTab(
    bookings: List<Booking>,
    onUpdateStatus: (String, BookingStatus) -> Unit
) {
    val context = LocalContext.current
    var filterMode by remember { mutableIntStateOf(0) } // 0=All, 1=New, 2=Active, 3=Completed
    val displayed = remember(bookings, filterMode) {
        when (filterMode) {
            1 -> bookings.filter { it.status == BookingStatus.SENT_TO_VENDOR || it.status == BookingStatus.REQUESTED }
            2 -> bookings.filter { it.status in listOf(BookingStatus.VENDOR_ACCEPTED, BookingStatus.ADVANCE_PAID, BookingStatus.CONFIRMED, BookingStatus.EVENT_DAY) }
            3 -> bookings.filter { it.status == BookingStatus.COMPLETED || it.status == BookingStatus.REVIEWED }
            else -> bookings
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    bi("सभी (${bookings.size})", "All (${bookings.size})"),
                    bi("नए ऑर्डर", "New"),
                    bi("एक्टिव ऑर्डर", "Active"),
                    bi("पूरे हुए", "Completed")
                ).forEachIndexed { i, label ->
                    FilterChip(selected = filterMode == i, onClick = { filterMode = i }, label = { Text(label) })
                }
            }
        }

        if (displayed.isEmpty()) {
            item {
                ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.Inbox, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(6.dp))
                        Text(bi("इस सेक्शन में अभी कोई ऑर्डर नहीं है", "No orders in this filter yet"))
                    }
                }
            }
        } else {
            items(displayed, key = { it.id }) { b ->
                ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${b.id} • ${b.eventDate}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Surface(color = WeddingGoldSoft, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    bi(b.status.labelHi, b.status.labelEn),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WeddingOnGoldContainer,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        // Highlighted Location of Order (District / Block / Village)
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "${bi("ऑर्डर लोकेशन:", "Order From:")} ${b.village}, ${b.block}, ${b.district} (${b.state})",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Text("${bi("ग्राहक:", "Customer:")} ${b.customerName} (${b.customerPhone})", style = MaterialTheme.typography.bodyMedium)
                        Text("${bi("पैकेज:", "Package:")} ${b.packageName}", style = MaterialTheme.typography.bodySmall)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${bi("कुल बुकिंग:", "Booking:")} ${formatInr(b.finalAmount)}", style = MaterialTheme.typography.bodySmall)
                            Text(
                                "${bi("आपकी शुद्ध कमाई:", "Your Net Payout:")} ${formatInr(b.vendorPayoutAmount)}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = FestiveGreen
                            )
                        }

                        BookingPipelineStepper(b.status)

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            if (b.status == BookingStatus.SENT_TO_VENDOR || b.status == BookingStatus.REQUESTED) {
                                Button(
                                    onClick = { onUpdateStatus(b.id, BookingStatus.VENDOR_ACCEPTED) },
                                    colors = ButtonDefaults.buttonColors(containerColor = FestiveGreen),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("vendor_accept_${b.id}")
                                ) {
                                    Text(bi("एक्सेप्ट करें ✓", "Accept ✓"))
                                }
                                OutlinedButton(
                                    onClick = { onUpdateStatus(b.id, BookingStatus.VENDOR_REJECTED) },
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(bi("रिजेक्ट", "Reject"))
                                }
                            } else if (b.status == BookingStatus.CONFIRMED) {
                                Button(
                                    onClick = { onUpdateStatus(b.id, BookingStatus.EVENT_DAY) },
                                    modifier = Modifier.weight(1f)
                                ) { Text(bi("इवेंट शुरू करें", "Start Event Day")) }
                            } else if (b.status == BookingStatus.EVENT_DAY) {
                                Button(
                                    onClick = { onUpdateStatus(b.id, BookingStatus.COMPLETED) },
                                    colors = ButtonDefaults.buttonColors(containerColor = FestiveGreen),
                                    modifier = Modifier.weight(1f)
                                ) { Text(bi("सेवा पूरी मार्क करें", "Mark Completed")) }
                            }

                            FilledTonalIconButton(onClick = {
                                MarketplaceUtils.openWhatsApp(context, b.customerPhone, "नमस्ते ${b.customerName}, शुभविवाह बुकिंग ${b.id} के बारे में संपर्क कर रहे हैं।")
                            }) {
                                Icon(Icons.Rounded.Chat, contentDescription = "WhatsApp Customer", tint = WhatsAppGreen)
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(60.dp)) }
    }
}

@Composable
private fun VendorEarningsTab(bookings: List<Booking>) {
    val validBookings = bookings.filter { it.status != BookingStatus.CANCELLED && it.status != BookingStatus.VENDOR_REJECTED }
    val totalEarned = validBookings.sumOf { it.vendorPayoutAmount }
    val paidOut = validBookings.filter { it.vendorPayoutCompleted }.sumOf { it.vendorPayoutAmount }
    val pendingPayout = (totalEarned - paidOut).coerceAtLeast(0)

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                EarningsStatCard(bi("कुल कमाई", "Total Earnings"), formatInr(totalEarned), FestiveGreen, Modifier.weight(1f))
                EarningsStatCard(bi("मिलने वाली राशि", "Pending Payout"), formatInr(pendingPayout), WeddingGold, Modifier.weight(1f))
            }
        }
        item {
            EarningsStatCard(bi("बैंक/UPI में प्राप्त (Paid)", "Received in Bank/UPI"), formatInr(paidOut), MaterialTheme.colorScheme.primary, Modifier.fillMaxWidth())
        }
        item {
            Text(bi("पेमेंट हिस्ट्री", "Payment History"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(validBookings, key = { it.id }) { b ->
            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${b.id} • ${b.district}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${bi("कुल:", "Gross:")} ${formatInr(b.finalAmount)}  |  ${bi("प्लेटफ़ॉर्म शुल्क:", "Commission:")} -${formatInr(b.adminCommissionAmount)}", style = MaterialTheme.typography.bodySmall)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(formatInr(b.vendorPayoutAmount), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = FestiveGreen)
                        Text(
                            if (b.vendorPayoutCompleted) bi("भुगतान पूरा ✓", "Paid ✓") else bi("एस्क्रो में", "In Escrow"),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (b.vendorPayoutCompleted) FestiveGreen else FestiveAmber
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EarningsStatCard(title: String, value: String, accent: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = accent)
        }
    }
}

@Composable
private fun VendorCalendarAndPackagesTab(
    vendor: Vendor,
    onToggleBusyDate: (String, String) -> Unit,
    onAddPackage: (String, String, String, Int, String) -> Unit
) {
    val seasonDates = listOf("2026-12-14", "2026-12-18", "2026-12-20", "2027-01-18", "2027-01-24", "2027-01-29", "2027-02-05", "2027-02-18", "2027-02-22", "2027-03-04")
    var titleHi by remember { mutableStateOf("") }
    var priceStr by remember { mutableStateOf("") }
    var featuresStr by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(bi("उपलब्ध / व्यस्त तारीखें सेट करें", "Set Available / Busy Calendar Dates"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(bi("किसी भी तारीख पर टैप करके व्यस्त (लाल) या उपलब्ध (हरा) बदलें:", "Tap any wedding date to toggle Busy (Red) or Available (Green):"), style = MaterialTheme.typography.bodySmall)
                    seasonDates.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            pair.forEach { dt ->
                                val isBusy = dt in vendor.busyDates
                                FilterChip(
                                    selected = isBusy,
                                    onClick = { onToggleBusyDate(vendor.id, dt) },
                                    label = {
                                        Text(
                                            if (isBusy) "$dt (${bi("व्यस्त", "Busy")})" else "$dt (${bi("खाली", "Free")})",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(bi("आपके रेट कार्ड और पैकेज (${vendor.packages.size})", "Your Rate Cards & Packages (${vendor.packages.size})"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(vendor.packages, key = { it.id }) { pkg ->
            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(bi(pkg.titleHi, pkg.titleEn), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(formatInr(pkg.price), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Text(pkg.featuresHi.joinToString(" • "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item {
            ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(bi("नया पैकेज जोड़ें (जैसे ₹25,000 VIP स्टेज)", "Add New Package"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = titleHi, onValueChange = { titleHi = it }, label = { Text(bi("पैकेज का नाम", "Package Title")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = priceStr, onValueChange = { priceStr = it.filter(Char::isDigit) }, label = { Text(bi("कीमत (₹)", "Price (₹)")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = featuresStr, onValueChange = { featuresStr = it }, label = { Text(bi("सुविधाएँ (कॉमा से अलग करें)", "Features (comma separated)")) }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            val p = priceStr.toIntOrNull() ?: 15000
                            if (titleHi.isNotBlank()) {
                                onAddPackage(vendor.id, titleHi, titleHi, p, featuresStr)
                                titleHi = ""; priceStr = ""; featuresStr = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(bi("पैकेज जोड़ें", "Save Package")) }
                }
            }
        }
        item { Spacer(Modifier.height(60.dp)) }
    }
}

@Composable
private fun VendorPortfolioAndRegisterTab(
    vendor: Vendor,
    categories: List<ServiceCategory>,
    onAddPhotoUri: (String, String) -> Unit,
    onRegisterVendor: (String, String, String, String, String, String, String, String, String, String, Int, String, Int, String) -> Unit
) {
    // Zero-permission Android Photo Picker (Google Play Policy Compliant)
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { onAddPhotoUri(vendor.id, it.toString()) }
    }

    var bizHi by remember { mutableStateOf("") }
    var owner by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var catId by remember { mutableStateOf(categories.first().id) }
    var stName by remember { mutableStateOf("Bihar") }
    var distName by remember { mutableStateOf("Patna") }
    var blkName by remember { mutableStateOf("Patna Sadar") }
    var vilName by remember { mutableStateOf("") }
    var areas by remember { mutableStateOf("Patna Sadar, Danapur, Hajipur") }
    var expStr by remember { mutableStateOf("5") }
    var aadhaar by remember { mutableStateOf("") }
    var basePrice by remember { mutableStateOf("12000") }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Portfolio Gallery Upload Section
        item {
            ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(bi("फ़ोटो-वीडियो पोर्टफ़ोलियो", "Photo & Video Portfolio"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        FilledTonalButton(
                            onClick = {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.testTag("vendor_upload_photo_button")
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(bi("फ़ोटो अपलोड", "Upload Photo"))
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        vendor.galleryDrawables.forEach { res ->
                            Image(
                                painter = painterResource(id = res),
                                contentDescription = "Portfolio",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(110.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                        vendor.customPhotoUris.forEach { uri ->
                            AsyncImage(
                                model = uri,
                                contentDescription = "Uploaded Photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(110.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                    }
                }
            }
        }

        // New Vendor Registration Form
        item {
            ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(bi("नया वेंडर रजिस्ट्रेशन (KYC के साथ)", "New Vendor Registration (with KYC)"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = bizHi, onValueChange = { bizHi = it }, label = { Text(bi("दुकान / सेवा का नाम", "Business / Service Name")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = owner, onValueChange = { owner = it }, label = { Text(bi("मालिक का नाम", "Owner Full Name")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    SimpleDropdownField(
                        label = bi("सेवा कैटेगरी चुनें", "Service Category"),
                        value = categories.find { it.id == catId }?.let { "${it.nameHi} (${it.nameEn})" } ?: "",
                        options = categories.map { it.id },
                        displayTransform = { id -> categories.find { it.id == id }?.let { "${it.nameHi} (${it.nameEn})" } ?: id },
                        onSelect = { catId = it }
                    )
                    OutlinedTextField(value = phone, onValueChange = { phone = it.filter(Char::isDigit).take(10) }, label = { Text(bi("मोबाइल / WhatsApp नंबर", "Mobile / WhatsApp")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SimpleDropdownField(
                            label = bi("राज्य", "State"),
                            value = stName,
                            options = IndiaLocationData.states.map { it.nameEn },
                            onSelect = { stName = it; distName = IndiaLocationData.districtsFor(it).firstOrNull()?.nameEn.orEmpty() },
                            modifier = Modifier.weight(1f)
                        )
                        SimpleDropdownField(
                            label = bi("ज़िला", "District"),
                            value = distName,
                            options = IndiaLocationData.districtsFor(stName).map { it.nameEn },
                            onSelect = { distName = it; blkName = IndiaLocationData.blocksFor(stName, it).firstOrNull()?.nameEn.orEmpty() },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SimpleDropdownField(
                            label = bi("प्रखंड", "Block"),
                            value = blkName,
                            options = IndiaLocationData.blocksFor(stName, distName).map { it.nameEn },
                            onSelect = { blkName = it },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(value = vilName, onValueChange = { vilName = it }, label = { Text(bi("गाँव/मोहल्ला", "Village")) }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = areas, onValueChange = { areas = it }, label = { Text(bi("कार्य-क्षेत्र (ज़िले/प्रखंड)", "Service Areas (comma separated)")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = expStr, onValueChange = { expStr = it.filter(Char::isDigit) }, label = { Text(bi("अनुभव (वर्ष)", "Exp (Yrs)")) }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = aadhaar, onValueChange = { aadhaar = it.filter(Char::isDigit).take(4) }, label = { Text(bi("आधार अंतिम 4 अंक", "Aadhaar Last 4")) }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = basePrice, onValueChange = { basePrice = it.filter(Char::isDigit) }, label = { Text(bi("शुरुआती रेट ₹", "Base ₹")) }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Button(
                        onClick = {
                            if (bizHi.isNotBlank() && phone.length >= 10) {
                                onRegisterVendor(
                                    bizHi, bizHi, owner.ifBlank { bizHi }, catId, phone,
                                    stName, distName, blkName, vilName.ifBlank { blkName }, areas,
                                    expStr.toIntOrNull() ?: 3, aadhaar, basePrice.toIntOrNull() ?: 10000, ""
                                )
                                bizHi = ""; owner = ""; phone = ""; aadhaar = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vendor_register_submit_button")
                    ) {
                        Text(bi("वेंडर रजिस्टर करें (एडमिन वेरिफ़िकेशन के लिए)", "Register Vendor for KYC Approval"))
                    }
                }
            }
        }
        item { Spacer(Modifier.height(60.dp)) }
    }
}
