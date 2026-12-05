package com.example.ui.customer

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.*
import com.example.ui.components.SimpleDropdownField
import com.example.ui.i18n.bi
import com.example.ui.i18n.formatInr
import com.example.ui.theme.*
import com.example.util.MarketplaceUtils
import com.example.viewmodel.MarketplaceUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendorDetailScreen(
    vendor: Vendor,
    state: MarketplaceUiState,
    onBack: () -> Unit,
    onAddToCombo: (Vendor, VendorPackage, String) -> Unit,
    onBookNow: (
        pkg: VendorPackage,
        date: String,
        st: String,
        dist: String,
        blk: String,
        vil: String,
        coupon: String,
        advance: Int,
        payMethod: String,
        notes: String
    ) -> Unit,
    onSendChat: (String, String) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var selectedPkg by remember(vendor.id) { mutableStateOf(vendor.packages.first()) }
    var eventDate by remember { mutableStateOf(state.checkEventDate) }
    var showBookingDialog by remember { mutableStateOf(false) }
    var showChatDialog by remember { mutableStateOf(false) }
    var showVideoPreview by remember { mutableStateOf(false) }

    val vendorReviews = remember(state.reviews, vendor.id) {
        state.reviews.filter { it.vendorId == vendor.id && it.isApproved }
    }
    val vendorChats = remember(state.chats, vendor.id) {
        state.chats.filter { it.vendorId == vendor.id }
    }
    val isBusy = eventDate in vendor.busyDates

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        bi(vendor.businessNameHi, vendor.businessNameEn),
                        maxLines = 1
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("vendor_detail_back")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = bi("वापस", "Back"))
                    }
                },
                actions = {
                    IconButton(onClick = { showChatDialog = true }, modifier = Modifier.testTag("vendor_chat_button")) {
                        Icon(Icons.Rounded.Forum, contentDescription = bi("चैट", "Chat"))
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 6.dp,
                shadowElevation = 8.dp,
                modifier = Modifier.navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { onAddToCombo(vendor, selectedPkg, eventDate) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_combo_button")
                    ) {
                        Icon(Icons.Rounded.AddShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(bi("कॉम्बो जोड़ें", "Add Combo"))
                    }
                    Button(
                        onClick = { showBookingDialog = true },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("book_vendor_now_button")
                    ) {
                        Text(
                            if (isBusy) bi("तारीख व्यस्त", "Date Busy")
                            else "${bi("बुक करें", "Book")} • ${formatInr(selectedPkg.price)}"
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Photo + Video Gallery
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    vendor.galleryDrawables.forEach { resId ->
                        Image(
                            painter = painterResource(id = resId),
                            contentDescription = "Portfolio Photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(250.dp)
                                .height(175.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )
                    }
                    vendor.customPhotoUris.forEach { uri ->
                        AsyncImage(
                            model = uri,
                            contentDescription = "Vendor Uploaded Photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(250.dp)
                                .height(175.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )
                    }
                    // Video Highlight Card
                    Box(
                        modifier = Modifier
                            .width(220.dp)
                            .height(175.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(RoyalMaroonDark)
                            .clickable { showVideoPreview = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(14.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(WeddingGoldBright),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Play Reel", tint = WeddingOnGoldContainer, modifier = Modifier.size(30.dp))
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                bi(vendor.videoReelTitleHi, vendor.videoReelTitleEn),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Profile Info + Direct Actions
            item {
                ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (vendor.isVerifiedBadge) {
                                Surface(color = FestiveGreenSoft, shape = RoundedCornerShape(12.dp)) {
                                    Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = FestiveGreen, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(bi("KYC वेरिफ़ाइड वेंडर", "KYC Verified Vendor"), style = MaterialTheme.typography.labelSmall, color = FestiveGreen, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Text("★ ${vendor.rating} (${vendor.reviewCount})", style = MaterialTheme.typography.labelLarge, color = WeddingGold)
                        }
                        Text(bi(vendor.bioHi, vendor.bioEn), style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "${bi("मालिक:", "Owner:")} ${vendor.ownerName} • ${bi("अनुभव:", "Exp:")} ${vendor.experienceYears} ${bi("वर्ष", "yrs")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${bi("कार्य-क्षेत्र:", "Service Areas:")} ${vendor.serviceAreas.joinToString(", ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            FilledTonalButton(
                                onClick = {
                                    MarketplaceUtils.openWhatsApp(context, vendor.whatsapp, "नमस्ते ${vendor.businessNameHi}, कृपया रेट और उपलब्धता बताएँ।")
                                },
                                colors = ButtonDefaults.filledTonalButtonColors(containerColor = FestiveGreenSoft, contentColor = WhatsAppGreen),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("WhatsApp")
                            }
                            FilledTonalButton(
                                onClick = { MarketplaceUtils.dialPhone(context, vendor.phone) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(bi("कॉल", "Call"))
                            }
                            OutlinedButton(
                                onClick = { showChatDialog = true },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Forum, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(bi("चैट", "Chat"))
                            }
                        }
                    }
                }
            }

            // Availability Date Checker
            item {
                ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(bi("शादी की तारीख उपलब्धता चेक करें", "Check Wedding Date Availability"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("2026-12-14", "2027-01-18", "2027-01-24", "2027-02-05", "2027-02-18", "2027-02-22", "2027-03-04").forEach { dt ->
                                val busy = dt in vendor.busyDates
                                FilterChip(
                                    selected = eventDate == dt,
                                    onClick = { eventDate = dt },
                                    label = {
                                        Text(
                                            if (busy) "$dt (${bi("व्यस्त", "Busy")})" else "$dt ✓",
                                            color = if (busy) MaterialTheme.colorScheme.error else Color.Unspecified
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Rate Card & Packages
            item {
                Text(bi("रेट कार्ड और पैकेज चुनें", "Select Rate Card & Package"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(vendor.packages, key = { it.id }) { pkg ->
                val isSelected = pkg.id == selectedPkg.id
                OutlinedCard(
                    onClick = { selectedPkg = pkg },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(bi(pkg.titleHi, pkg.titleEn), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(formatInr(pkg.price), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        val features = if (state.language == com.example.ui.i18n.AppLanguage.HINDI) pkg.featuresHi else pkg.featuresEn
                        features.forEach { feat ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = FestiveGreen, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(feat, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            // Customer Reviews
            item {
                Text(bi("ग्राहकों के रिव्यू (${vendorReviews.size})", "Customer Reviews (${vendorReviews.size})"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(vendorReviews, key = { it.id }) { rev ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(rev.customerName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text("★".repeat(rev.rating), color = WeddingGold)
                        }
                        Text(rev.comment, style = MaterialTheme.typography.bodyMedium)
                        Text(rev.date, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    if (showBookingDialog) {
        BookingRequestDialog(
            vendor = vendor,
            pkg = selectedPkg,
            initialDate = eventDate,
            state = state,
            onDismiss = { showBookingDialog = false },
            onConfirm = { dt, st, dist, blk, vil, coupon, adv, method, notes ->
                onBookNow(selectedPkg, dt, st, dist, blk, vil, coupon, adv, method, notes)
                showBookingDialog = false
                onBack()
            }
        )
    }

    if (showChatDialog) {
        VendorChatDialog(
            vendorName = bi(vendor.businessNameHi, vendor.businessNameEn),
            messages = vendorChats,
            onSend = { text -> onSendChat(vendor.id, text) },
            onDismiss = { showChatDialog = false }
        )
    }

    if (showVideoPreview) {
        AlertDialog(
            onDismissRequest = { showVideoPreview = false },
            title = { Text(bi(vendor.videoReelTitleHi, vendor.videoReelTitleEn)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Image(
                        painter = painterResource(id = vendor.coverDrawable),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Text(bi("HD पोर्टफ़ोलियो शोकेस • सत्यापित असली शादी क्लिप", "HD Portfolio Showcase • Verified Real Wedding Clip"), style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                TextButton(onClick = { showVideoPreview = false }) { Text(bi("बंद करें", "Close")) }
            }
        )
    }
}

@Composable
private fun BookingRequestDialog(
    vendor: Vendor,
    pkg: VendorPackage,
    initialDate: String,
    state: MarketplaceUiState,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String, String, Int, String, String) -> Unit
) {
    var date by remember { mutableStateOf(initialDate) }
    var stName by remember { mutableStateOf(state.selectedState.ifBlank { vendor.state }) }
    var distName by remember { mutableStateOf(state.selectedDistrict.ifBlank { vendor.district }) }
    var blkName by remember { mutableStateOf(state.selectedBlock.ifBlank { vendor.block }) }
    var vilName by remember { mutableStateOf(state.selectedVillage.ifBlank { vendor.village }) }
    var coupon by remember { mutableStateOf("SHADI10") }
    var payAdvanceNow by remember { mutableStateOf(true) }
    var paymentMethod by remember { mutableStateOf("UPI") }
    var notes by remember { mutableStateOf("") }

    val activeCoupon = state.coupons.find { it.code.equals(coupon.trim(), true) && it.isActive }
    val discount = activeCoupon?.let { ((pkg.price * it.discountPercent) / 100).coerceAtMost(it.maxDiscount) } ?: 0
    val finalPrice = (pkg.price - discount).coerceAtLeast(0)
    val suggestedAdvance = (finalPrice * 25) / 100

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(bi("बुकिंग रिक्वेस्ट भेजें", "Send Booking Request")) },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .heightIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "${bi(vendor.businessNameHi, vendor.businessNameEn)} • ${bi(pkg.titleHi, pkg.titleEn)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text(bi("शादी की तारीख (YYYY-MM-DD)", "Event Date (YYYY-MM-DD)")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                val districts = IndiaLocationData.districtsFor(stName)
                val blocks = IndiaLocationData.blocksFor(stName, distName)
                SimpleDropdownField(
                    label = bi("राज्य", "State"),
                    value = stName,
                    options = IndiaLocationData.states.map { it.nameEn },
                    onSelect = { stName = it; distName = IndiaLocationData.districtsFor(it).firstOrNull()?.nameEn.orEmpty(); blkName = "" }
                )
                SimpleDropdownField(
                    label = bi("ज़िला", "District"),
                    value = distName.ifBlank { "Select" },
                    options = districts.map { it.nameEn },
                    onSelect = { distName = it; blkName = IndiaLocationData.blocksFor(stName, it).firstOrNull()?.nameEn.orEmpty() }
                )
                SimpleDropdownField(
                    label = bi("प्रखंड/ब्लॉक", "Block"),
                    value = blkName.ifBlank { "Select" },
                    options = blocks.map { it.nameEn },
                    onSelect = { blkName = it }
                )
                OutlinedTextField(
                    value = vilName,
                    onValueChange = { vilName = it },
                    label = { Text(bi("गाँव / मोहल्ला / पता", "Village / Mohalla / Venue")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = coupon,
                    onValueChange = { coupon = it },
                    label = { Text(bi("कूपन कोड (SHADI10 / BIHAR500)", "Coupon Code (SHADI10 / BIHAR500)")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(bi("विशेष निर्देश (वैकल्पिक)", "Special Instructions (Optional)")) },
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(color = FestiveGreenSoft, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(bi("सेफ़ एस्क्रो पेमेंट विवरण", "Safe Escrow Payment Summary"), style = MaterialTheme.typography.labelLarge, color = FestiveGreen)
                        Text("${bi("पैकेज:", "Package:")} ${formatInr(pkg.price)}  |  ${bi("छूट:", "Discount:")} -${formatInr(discount)}", style = MaterialTheme.typography.bodySmall)
                        Text("${bi("कुल देय:", "Net Payable:")} ${formatInr(finalPrice)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = payAdvanceNow, onCheckedChange = { payAdvanceNow = it })
                            Text(bi("अभी 25% एडवांस (${formatInr(suggestedAdvance)}) एस्क्रो में जमा करें", "Pay 25% Advance (${formatInr(suggestedAdvance)}) into Escrow now"), style = MaterialTheme.typography.bodySmall)
                        }
                        if (payAdvanceNow) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("UPI", "Card").forEach { m ->
                                    FilterChip(selected = paymentMethod == m, onClick = { paymentMethod = m }, label = { Text(m) })
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(date, stName, distName, blkName, vilName, coupon, if (payAdvanceNow) suggestedAdvance else 0, paymentMethod, notes)
                },
                modifier = Modifier.testTag("confirm_booking_submit_button")
            ) {
                Text(bi("बुकिंग कन्फ़र्म करें", "Submit Request"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(bi("रद्द करें", "Cancel")) }
        }
    )
}

@Composable
fun VendorChatDialog(
    vendorName: String,
    messages: List<ChatMessage>,
    onSend: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${bi("चैट:", "Chat:")} $vendorName", maxLines = 1) },
        text = {
            Column(modifier = Modifier.height(320.dp)) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (messages.isEmpty()) {
                        item {
                            Text(bi("वेंडर से सीधी बातचीत शुरू करें...", "Start chatting with the vendor..."), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    items(messages, key = { it.id }) { m ->
                        val align = if (m.senderIsCustomer) Alignment.End else Alignment.Start
                        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = align) {
                            Surface(
                                color = if (m.senderIsCustomer) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                                    Text(
                                        m.text,
                                        color = if (m.senderIsCustomer) Color.White else MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        m.timeLabel,
                                        color = if (m.senderIsCustomer) WeddingGoldSoft else MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        placeholder = { Text(bi("संदेश लिखें...", "Type message...")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    FilledIconButton(onClick = {
                        if (input.isNotBlank()) {
                            onSend(input)
                            input = ""
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(bi("बंद करें", "Close")) }
        }
    )
}

@Composable
fun CompareVendorsDialog(
    vendors: List<Vendor>,
    onRemove: (String) -> Unit,
    onSelectVendor: (Vendor) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(bi("सेवाओं की तुलना (Compare)", "Compare Vendors")) },
        text = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                vendors.forEach { v ->
                    OutlinedCard(modifier = Modifier.width(175.dp), shape = RoundedCornerShape(14.dp)) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(bi(v.businessNameHi, v.businessNameEn), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2)
                            Text("★ ${v.rating} (${v.reviewCount})", color = WeddingGold, style = MaterialTheme.typography.labelMedium)
                            Text("${bi("शुरुआती रेट:", "Starts:")} ${formatInr(v.basePrice)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("${bi("स्थान:", "Area:")} ${v.district}", style = MaterialTheme.typography.bodySmall)
                            Text("${bi("अनुभव:", "Exp:")} ${v.experienceYears} ${bi("वर्ष", "yrs")}", style = MaterialTheme.typography.bodySmall)
                            Text("${bi("पैकेज:", "Packages:")} ${v.packages.size}", style = MaterialTheme.typography.bodySmall)
                            Button(onClick = { onSelectVendor(v) }, modifier = Modifier.fillMaxWidth()) {
                                Text(bi("चुनें", "View"))
                            }
                            TextButton(onClick = { onRemove(v.id) }, modifier = Modifier.fillMaxWidth()) {
                                Text(bi("हटाएँ", "Remove"))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(bi("बंद करें", "Close")) }
        }
    )
}

@Composable
fun ComboCartDialog(
    cart: List<PackageCartItem>,
    defaultState: String,
    defaultDistrict: String,
    defaultBlock: String,
    defaultVillage: String,
    onRemove: (String) -> Unit,
    onCheckout: (String, String, String, String, String, Boolean, String) -> Unit,
    onDismiss: () -> Unit
) {
    var coupon by remember { mutableStateOf("ROYAL15") }
    var payNow by remember { mutableStateOf(true) }
    val gross = cart.sumOf { it.selectedPackage.price }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(bi("मल्टी-सर्विस कॉम्बो पैकेज (${cart.size})", "Multi-Service Combo (${cart.size})")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                cart.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bi(item.vendor.businessNameHi, item.vendor.businessNameEn), style = MaterialTheme.typography.labelLarge)
                            Text("${bi(item.selectedPackage.titleHi, item.selectedPackage.titleEn)} • ${item.eventDate}", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(formatInr(item.selectedPackage.price), fontWeight = FontWeight.Bold)
                        IconButton(onClick = { onRemove(item.vendor.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove")
                        }
                    }
                }
                HorizontalDivider()
                Text("${bi("कुल कॉम्बो राशि:", "Total Combo:")} ${formatInr(gross)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                OutlinedTextField(
                    value = coupon,
                    onValueChange = { coupon = it },
                    label = { Text(bi("कूपन कोड (ROYAL15)", "Coupon Code (ROYAL15)")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = payNow, onCheckedChange = { payNow = it })
                    Text(bi("25% सेफ़ एस्क्रो एडवांस अभी जमा करें (UPI)", "Pay 25% Safe Escrow advance via UPI"), style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCheckout(defaultState, defaultDistrict, defaultBlock, defaultVillage, coupon, payNow, "UPI")
                    onDismiss()
                },
                enabled = cart.isNotEmpty()
            ) {
                Text(bi("सभी एक साथ बुक करें", "Book Combo Now"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(bi("बंद करें", "Close")) }
        }
    )
}
