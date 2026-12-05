package com.example.ui.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.InviteCardDraft
import com.example.data.SampleMarketplaceData
import com.example.ui.i18n.bi
import com.example.ui.i18n.formatInr
import com.example.ui.theme.*
import com.example.util.MarketplaceUtils
import com.example.viewmodel.MarketplaceUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun WeddingToolsScreen(
    state: MarketplaceUiState,
    onToggleChecklist: (String) -> Unit,
    onAddChecklist: (String) -> Unit,
    onUpdateCountdownDate: (String) -> Unit,
    onSelectMuhuratDateForSearch: (String) -> Unit,
    onAddBudget: (String, Int, Int) -> Unit,
    onUpdateInvite: ((InviteCardDraft) -> InviteCardDraft) -> Unit,
    onSubmitComplaint: (String, String, String) -> Unit
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        bi("चेकलिस्ट", "Checklist"),
        bi("शुभ मुहूर्त", "Muhurat"),
        bi("बजट", "Budget"),
        bi("निमंत्रण कार्ड", "Invite Card"),
        bi("सपोर्ट व पॉलिसी", "Help & Offers")
    )

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedSubTab,
            edgePadding = 12.dp,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedSubTab == idx,
                    onClick = { selectedSubTab = idx },
                    text = { Text(title, fontWeight = if (selectedSubTab == idx) FontWeight.Bold else FontWeight.Medium) },
                    modifier = Modifier.testTag("tools_tab_$idx")
                )
            }
        }

        when (selectedSubTab) {
            0 -> ChecklistAndCountdownTab(state, onToggleChecklist, onAddChecklist, onUpdateCountdownDate)
            1 -> ShubhMuhuratTab(onSelectMuhuratDateForSearch)
            2 -> BudgetCalculatorTab(state, onAddBudget)
            3 -> DigitalInviteMakerTab(state, onUpdateInvite)
            4 -> ReferralPolicyAndSupportTab(state, onSubmitComplaint)
        }
    }
}

@Composable
private fun ChecklistAndCountdownTab(
    state: MarketplaceUiState,
    onToggle: (String) -> Unit,
    onAdd: (String) -> Unit,
    onUpdateDate: (String) -> Unit
) {
    var newTask by remember { mutableStateOf("") }
    val daysRemaining = remember(state.weddingCountdownDate) {
        runCatching {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val target = sdf.parse(state.weddingCountdownDate) ?: Date()
            val diff = target.time - System.currentTimeMillis()
            TimeUnit.MILLISECONDS.toDays(diff).coerceAtLeast(0)
        }.getOrDefault(78L)
    }
    val doneCount = state.checklist.count { it.isDone }
    val progress = if (state.checklist.isEmpty()) 0f else doneCount.toFloat() / state.checklist.size

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Countdown Royal Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.horizontalGradient(listOf(RoyalMaroonDark, RoyalCrimson)))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(bi("शादी का काउंटडाउन ✨", "Wedding Countdown ✨"), style = MaterialTheme.typography.titleMedium, color = WeddingGoldSoft)
                    Text(
                        text = bi("$daysRemaining दिन शेष", "$daysRemaining Days To Go"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text("${bi("शुभ विवाह तिथि:", "Wedding Date:")} ${state.weddingCountdownDate}", style = MaterialTheme.typography.bodySmall, color = WeddingGoldSoft)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("2027-01-24", "2027-02-18", "2027-02-22", "2027-04-19").forEach { dt ->
                            AssistChip(
                                onClick = { onUpdateDate(dt) },
                                label = { Text(dt, style = MaterialTheme.typography.labelSmall, color = Color.White) },
                                border = BorderStroke(1.dp, WeddingGoldBright)
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        color = WeddingGoldBright,
                        trackColor = Color.White.copy(alpha = 0.25f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                    Text(
                        bi("तैयारी पूरी: $doneCount / ${state.checklist.size} कार्य", "Completed: $doneCount / ${state.checklist.size} tasks"),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }
        }

        // Add Custom Task
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newTask,
                    onValueChange = { newTask = it },
                    placeholder = { Text(bi("नया कार्य जोड़ें (जैसे: मिठाई डिब्बे)", "Add new wedding task...")) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = {
                    if (newTask.isNotBlank()) {
                        onAdd(newTask)
                        newTask = ""
                    }
                }) { Text(bi("जोड़ें", "Add")) }
            }
        }

        items(state.checklist, key = { it.id }) { item ->
            ElevatedCard(
                onClick = { onToggle(item.id) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = item.isDone, onCheckedChange = { onToggle(item.id) })
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = bi(item.titleHi, item.titleEn),
                            style = MaterialTheme.typography.bodyLarge,
                            textDecoration = if (item.isDone) TextDecoration.LineThrough else TextDecoration.None
                        )
                        Text(bi(item.phaseHi, item.phaseEn), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(70.dp)) }
    }
}

@Composable
private fun ShubhMuhuratTab(onPickDate: (String) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                bi("शुभ विवाह मुहूर्त पंचांग (2026–2027)", "Shubh Vivah Muhurat Calendar (2026–2027)"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(SampleMarketplaceData.shubhMuhurats) { m ->
            ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Surface(color = WeddingGoldSoft, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                bi(m.ratingLabelHi, m.ratingLabelEn),
                                style = MaterialTheme.typography.labelSmall,
                                color = WeddingOnGoldContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text("${m.date} • ${bi(m.dayHi, m.dayEn)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(bi(m.tithiHi, m.tithiEn), style = MaterialTheme.typography.bodySmall)
                        Text("🕉️ ${bi(m.shubhTimeHi, m.shubhTimeEn)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    FilledTonalButton(onClick = { onPickDate(m.isoDate) }) {
                        Text(bi("वेंडर देखें", "Find Vendors"))
                    }
                }
            }
        }
        item { Spacer(Modifier.height(70.dp)) }
    }
}

@Composable
private fun BudgetCalculatorTab(
    state: MarketplaceUiState,
    onAddBudget: (String, Int, Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var estStr by remember { mutableStateOf("") }
    var spentStr by remember { mutableStateOf("") }

    val totalEst = state.budgetEntries.sumOf { it.estimatedAmount }
    val totalSpent = state.budgetEntries.sumOf { it.actualSpent }
    val remaining = totalEst - totalSpent

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            ElevatedCard(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(bi("शादी बजट कैलकुलेटर", "Wedding Budget Calculator"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(bi("कुल बजट", "Estimated"), style = MaterialTheme.typography.labelSmall)
                            Text(formatInr(totalEst), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text(bi("खर्च / बुक", "Booked"), style = MaterialTheme.typography.labelSmall)
                            Text(formatInr(totalSpent), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Column {
                            Text(bi("शेष बजट", "Remaining"), style = MaterialTheme.typography.labelSmall)
                            Text(formatInr(remaining), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = FestiveGreen)
                        }
                    }
                    val ratio = if (totalEst > 0) (totalSpent.toFloat() / totalEst).coerceIn(0f, 1f) else 0f
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                }
            }
        }

        item {
            ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(bi("नया खर्च जोड़ें", "Add Budget Item"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(bi("मद का नाम (जैसे: आतिशबाज़ी)", "Item Name")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = estStr, onValueChange = { estStr = it.filter(Char::isDigit) }, label = { Text(bi("अनुमानित (₹)", "Est (₹)")) }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = spentStr, onValueChange = { spentStr = it.filter(Char::isDigit) }, label = { Text(bi("खर्च (₹)", "Spent (₹)")) }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                onAddBudget(name, estStr.toIntOrNull() ?: 10000, spentStr.toIntOrNull() ?: 0)
                                name = ""; estStr = ""; spentStr = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(bi("बजट में जोड़ें", "Add to Budget")) }
                }
            }
        }

        items(state.budgetEntries, key = { it.id }) { entry ->
            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(bi(entry.categoryNameHi, entry.categoryNameEn), style = MaterialTheme.typography.titleSmall)
                        Text("${bi("अनुमान:", "Est:")} ${formatInr(entry.estimatedAmount)}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text(
                        "${bi("खर्च:", "Spent:")} ${formatInr(entry.actualSpent)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        item { Spacer(Modifier.height(70.dp)) }
    }
}

@Composable
private fun DigitalInviteMakerTab(
    state: MarketplaceUiState,
    onUpdateInvite: ((InviteCardDraft) -> InviteCardDraft) -> Unit
) {
    val context = LocalContext.current
    val draft = state.inviteDraft
    val themeGradients = listOf(
        listOf(RoyalMaroonDark, RoyalCrimson, RoyalMaroonDark),
        listOf(Color(0xFF0E3A46), Color(0xFF1A5B6B), Color(0xFF0A2A33)),
        listOf(Color(0xFF4A1942), Color(0xFF893168), Color(0xFF2E0F29))
    )

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Live Royal Wedding Card Preview
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(3.dp, WeddingGoldBright),
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(themeGradients[draft.themeIndex % themeGradients.size]))
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(draft.shlokHeader, color = WeddingGoldBright, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(bi("✨ शुभ विवाह निमंत्रण ✨", "✨ Royal Wedding Invitation ✨"), color = WeddingGoldSoft, style = MaterialTheme.typography.labelLarge)
                    HorizontalDivider(color = WeddingGoldBright.copy(alpha = 0.5f), modifier = Modifier.width(120.dp))
                    Text(
                        text = "${draft.groomName}\n${bi("संग", "&")}\n${draft.brideName}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(color = WeddingGoldBright.copy(alpha = 0.2f), shape = RoundedCornerShape(12.dp)) {
                        Text(
                            "📅 ${draft.weddingDate}",
                            color = WeddingGoldSoft,
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                    Text("📍 ${draft.venue}", color = Color.White, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                    Text("${bi("निवेदक:", "Hosts:")} ${draft.hostFamily}", color = WeddingGoldSoft, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Theme Picker + Editor
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(bi("शाही मरून", "Royal Maroon"), bi("मयूर नीला", "Peacock Teal"), bi("रानी पर्पल", "Rani Purple")).forEachIndexed { i, label ->
                    FilterChip(
                        selected = draft.themeIndex == i,
                        onClick = { onUpdateInvite { it.copy(themeIndex = i) } },
                        label = { Text(label) }
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = draft.groomName, onValueChange = { v -> onUpdateInvite { it.copy(groomName = v) } }, label = { Text(bi("वर (दूल्हा) का नाम", "Groom Name")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = draft.brideName, onValueChange = { v -> onUpdateInvite { it.copy(brideName = v) } }, label = { Text(bi("वधू (दुल्हन) का नाम", "Bride Name")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = draft.weddingDate, onValueChange = { v -> onUpdateInvite { it.copy(weddingDate = v) } }, label = { Text(bi("विवाह की तारीख", "Wedding Date")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = draft.venue, onValueChange = { v -> onUpdateInvite { it.copy(venue = v) } }, label = { Text(bi("विवाह स्थल / पता", "Venue Address")) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = draft.hostFamily, onValueChange = { v -> onUpdateInvite { it.copy(hostFamily = v) } }, label = { Text(bi("निवेदक परिवार", "Host Family")) }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Button(
                    onClick = {
                        val txt = MarketplaceUtils.buildInviteShareText(draft, state.language)
                        MarketplaceUtils.sharePlainText(context, "Wedding Invitation", txt)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_invite_card_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(bi("WhatsApp पर निमंत्रण कार्ड भेजें", "Share Invite Card on WhatsApp"))
                }
            }
        }
        item { Spacer(Modifier.height(70.dp)) }
    }
}

@Composable
private fun ReferralPolicyAndSupportTab(
    state: MarketplaceUiState,
    onSubmitComplaint: (String, String, String) -> Unit
) {
    val context = LocalContext.current
    var bookingId by remember { mutableStateOf(state.bookings.firstOrNull()?.id.orEmpty()) }
    var subject by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Referral & Coupons Card
        item {
            ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(bi("रेफ़रल प्रोग्राम व कूपन 🎁", "Referral Program & Coupons 🎁"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        bi("मित्र को रेफ़र करें और हर बुकिंग पर ₹500 रिवॉर्ड कमाएँ! वर्तमान बैलेंस: ${formatInr(state.referralPoints)}", "Refer a friend & earn ₹500 per booking! Wallet Balance: ${formatInr(state.referralPoints)}"),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Surface(color = WeddingGoldSoft, shape = RoundedCornerShape(10.dp)) {
                            Text("CODE: ${state.referralCode}", fontWeight = FontWeight.Bold, color = WeddingOnGoldContainer, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                        }
                        FilledTonalButton(onClick = {
                            MarketplaceUtils.sharePlainText(context, "ShubhVivah Referral", "शादी की सभी सेवाओं पर छूट पाएँ! मेरा कोड ${state.referralCode} इस्तेमाल करें — शुभविवाह ऐप।")
                        }) { Text(bi("शेयर करें", "Share Code")) }
                    }
                    HorizontalDivider()
                    state.coupons.filter { it.isActive }.forEach { c ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("🎟️ ${c.code} — ${bi(c.titleHi, c.titleEn)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            Text("Max ${formatInr(c.maxDiscount)}", style = MaterialTheme.typography.labelSmall, color = FestiveGreen)
                        }
                    }
                }
            }
        }

        // Refund & Cancellation Policy
        item {
            ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(bi("रिफ़ंड और कैंसिलेशन पॉलिसी", "Refund & Cancellation Policy"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(bi("• इवेंट से 15+ दिन पहले रद्द करने पर: 100% एडवांस रिफ़ंड।", "• Cancel 15+ days before event: 100% advance refund."), style = MaterialTheme.typography.bodySmall)
                    Text(bi("• 7–14 दिन पहले रद्द करने पर: 50% एडवांस रिफ़ंड।", "• Cancel 7–14 days before event: 50% advance refund."), style = MaterialTheme.typography.bodySmall)
                    Text(bi("• वेंडर द्वारा रद्द होने पर: 100% तुरंत रिफ़ंड + वैकल्पिक वेंडर की गारंटी।", "• Vendor cancellation: 100% instant refund + backup vendor guarantee."), style = MaterialTheme.typography.bodySmall)
                    Text(bi("• सेफ़ एस्क्रो सुरक्षा: आपका पैसा इवेंट पूरा होने तक सुरक्षित रहता है।", "• Safe Escrow: Advance stays protected until service completion."), style = MaterialTheme.typography.bodySmall, color = FestiveGreen)
                }
            }
        }

        // Support / Raise Complaint Form
        item {
            ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(bi("सपोर्ट / शिकायत दर्ज करें", "Support / Raise Complaint"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = bookingId, onValueChange = { bookingId = it }, label = { Text(bi("बुकिंग आईडी", "Booking ID")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text(bi("विषय", "Subject")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text(bi("विवरण लिखें", "Describe issue")) }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (subject.isNotBlank()) {
                                onSubmitComplaint(bookingId, subject, desc)
                                subject = ""; desc = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(bi("शिकायत भेजें", "Submit Ticket")) }
                }
            }
        }

        items(state.complaints, key = { it.id }) { c ->
            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${c.id} • ${c.bookingId}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text(
                            if (c.isResolved) bi("हल हुआ ✓", "Resolved ✓") else bi("प्रक्रिया में", "Open"),
                            color = if (c.isResolved) FestiveGreen else FestiveAmber,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(c.subject, style = MaterialTheme.typography.titleSmall)
                    if (c.adminReply.isNotBlank()) {
                        Text("${bi("एडमिन उत्तर:", "Admin Reply:")} ${c.adminReply}", style = MaterialTheme.typography.bodySmall, color = FestiveGreen)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(70.dp)) }
    }
}
