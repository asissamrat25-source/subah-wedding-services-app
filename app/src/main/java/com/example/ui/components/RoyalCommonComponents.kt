package com.example.ui.components

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.bi
import com.example.ui.theme.*
import com.example.util.MarketplaceUtils

fun categoryIcon(iconKey: String): ImageVector = when (iconKey) {
    "stage" -> Icons.Rounded.AutoAwesome
    "mandap" -> Icons.Rounded.TempleHindu
    "food" -> Icons.Rounded.Restaurant
    "catering" -> Icons.Rounded.RoomService
    "tent" -> Icons.Rounded.Festival
    "flower" -> Icons.Rounded.LocalFlorist
    "light" -> Icons.Rounded.Lightbulb
    "music" -> Icons.Rounded.GraphicEq
    "band" -> Icons.Rounded.MusicNote
    "horse" -> Icons.Rounded.DirectionsRun
    "camera" -> Icons.Rounded.PhotoCamera
    "video" -> Icons.Rounded.Videocam
    "mehndi" -> Icons.Rounded.Palette
    "makeup" -> Icons.Rounded.FaceRetouchingNatural
    "pandit" -> Icons.Rounded.SelfImprovement
    "hall" -> Icons.Rounded.LocationCity
    "car" -> Icons.Rounded.DirectionsCar
    "bus" -> Icons.Rounded.DirectionsBus
    "service" -> Icons.Rounded.ContentCut
    "chair" -> Icons.Rounded.Chair
    "fireworks" -> Icons.Rounded.Celebration
    "card" -> Icons.Rounded.Mail
    "attire" -> Icons.Rounded.Checkroom
    "orchestra" -> Icons.Rounded.Piano
    "mic" -> Icons.Rounded.Mic
    "security" -> Icons.Rounded.Shield
    "staff" -> Icons.Rounded.Groups
    else -> Icons.Rounded.Star
}

@Composable
fun RoyalTopHeader(
    activeRole: UserRole,
    language: AppLanguage,
    isDarkMode: Boolean,
    unreadCount: Int,
    onToggleLanguage: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onSwitchRole: (UserRole) -> Unit,
    onOpenNotifications: () -> Unit
) {
    val headerBrush = Brush.horizontalGradient(
        colors = listOf(RoyalMaroonDark, RoyalMaroon, RoyalCrimson)
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(headerBrush)
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(WeddingGoldBright.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TempleHindu,
                        contentDescription = "ShubhVivah Crest",
                        tint = WeddingGoldBright,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = bi("शुभविवाह", "ShubhVivah"),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = bi("भारत का शाही शादी मार्केटप्लेस", "India's Royal Wedding Marketplace"),
                        style = MaterialTheme.typography.labelSmall,
                        color = WeddingGoldSoft,
                        maxLines = 1
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    onClick = onToggleLanguage,
                    color = WeddingGoldBright,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.testTag("toggle_language_button")
                ) {
                    Text(
                        text = if (language == AppLanguage.HINDI) "EN" else "हिंदी",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = WeddingOnGoldContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                IconButton(
                    onClick = onToggleDarkMode,
                    modifier = Modifier.testTag("toggle_theme_button")
                ) {
                    Icon(
                        imageVector = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = bi("थीम बदलें", "Toggle Theme"),
                        tint = WeddingGoldSoft
                    )
                }
                Box {
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("notifications_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = bi("सूचनाएँ", "Notifications"),
                            tint = Color.White
                        )
                    }
                    if (unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 6.dp, end = 6.dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(WeddingGoldBright),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = unreadCount.coerceAtMost(9).toString(),
                                color = WeddingOnGoldContainer,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // 3-Role Instant Switcher Bar (Customer / Vendor / Admin)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black.copy(alpha = 0.24f))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            RoleTabPill(
                label = bi("ग्राहक (Customer)", "Customer"),
                icon = Icons.Rounded.Person,
                selected = activeRole == UserRole.CUSTOMER,
                tag = "role_customer_tab",
                modifier = Modifier.weight(1f),
                onClick = { onSwitchRole(UserRole.CUSTOMER) }
            )
            RoleTabPill(
                label = bi("वेंडर (Vendor)", "Vendor"),
                icon = Icons.Rounded.Storefront,
                selected = activeRole == UserRole.VENDOR,
                tag = "role_vendor_tab",
                modifier = Modifier.weight(1f),
                onClick = { onSwitchRole(UserRole.VENDOR) }
            )
            RoleTabPill(
                label = bi("एडमिन (Admin)", "Admin"),
                icon = Icons.Rounded.AdminPanelSettings,
                selected = activeRole == UserRole.ADMIN,
                tag = "role_admin_tab",
                modifier = Modifier.weight(1f),
                onClick = { onSwitchRole(UserRole.ADMIN) }
            )
        }
    }
}

@Composable
private fun RoleTabPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg = if (selected) WeddingGoldBright else Color.Transparent
    val fg = if (selected) WeddingOnGoldContainer else Color.White.copy(alpha = 0.9f)
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .testTag(tag)
            .padding(vertical = 7.dp, horizontal = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun Location4LevelCard(
    selectedState: String,
    selectedDistrict: String,
    selectedBlock: String,
    selectedVillage: String,
    scope: LocationFilterScope,
    onStateChange: (String) -> Unit,
    onDistrictChange: (String) -> Unit,
    onBlockChange: (String) -> Unit,
    onVillageChange: (String) -> Unit,
    onScopeChange: (LocationFilterScope) -> Unit,
    onGpsDetected: (String, String, Boolean) -> Unit
) {
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            val detected = MarketplaceUtils.detectLocationFromGps(context)
            if (detected != null) {
                onGpsDetected(detected.first, detected.second, true)
            } else {
                // Emulator fallback when GPS fix is unavailable
                onGpsDetected("Bihar", "Patna", true)
            }
        } else {
            onGpsDetected("Bihar", "Patna", false)
        }
    }

    val districts = remember(selectedState) { IndiaLocationData.districtsFor(selectedState) }
    val blocks = remember(selectedState, selectedDistrict) { IndiaLocationData.blocksFor(selectedState, selectedDistrict) }
    val villages = remember(selectedState, selectedDistrict, selectedBlock) {
        IndiaLocationData.villagesFor(selectedState, selectedDistrict, selectedBlock)
    }

    val locationSummary = listOf(selectedVillage, selectedBlock, selectedDistrict, selectedState)
        .filter { it.isNotBlank() }
        .joinToString(", ")
        .ifBlank { bi("पूरा भारत (सभी राज्य)", "All India (All States)") }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .testTag("location_selector_header"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = bi("आपकी लोकेशन (राज्य → ज़िला → प्रखंड → गाँव)", "Your Location (State → District → Block → Village)"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = locationSummary,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                FilledTonalButton(
                    onClick = {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            )
                        )
                    },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("gps_near_me_button")
                ) {
                    Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(bi("मेरे नज़दीक", "Near Me"), style = MaterialTheme.typography.labelMedium)
                }
            }

            Spacer(Modifier.height(10.dp))

            // Quick Scope Chips: District / State / Top Rated / All India
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = scope == LocationFilterScope.DISTRICT_LEVEL,
                    onClick = {
                        onScopeChange(LocationFilterScope.DISTRICT_LEVEL)
                        expanded = true
                    },
                    label = { Text(bi("ज़िला-स्तर", "District")) }
                )
                FilterChip(
                    selected = scope == LocationFilterScope.STATE_LEVEL,
                    onClick = { onScopeChange(LocationFilterScope.STATE_LEVEL) },
                    label = { Text(bi("राज्य-स्तर", "State")) }
                )
                FilterChip(
                    selected = scope == LocationFilterScope.TOP_RATED,
                    onClick = { onScopeChange(LocationFilterScope.TOP_RATED) },
                    label = { Text(bi("टॉप-रेटेड ★", "Top Rated ★")) }
                )
                FilterChip(
                    selected = scope == LocationFilterScope.ALL_INDIA,
                    onClick = { onScopeChange(LocationFilterScope.ALL_INDIA) },
                    label = { Text(bi("पूरा भारत", "All India")) }
                )
                AssistChip(
                    onClick = { expanded = !expanded },
                    label = { Text(if (expanded) bi("बंद करें", "Hide") else bi("बदलें ▼", "Change ▼")) }
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider()
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        SimpleDropdownField(
                            label = bi("1. राज्य (State)", "1. State"),
                            value = selectedState.ifBlank { bi("सभी राज्य", "All States") },
                            options = listOf("") + IndiaLocationData.states.map { it.nameEn },
                            displayTransform = { code ->
                                if (code.isBlank()) "All India / पूरा भारत"
                                else IndiaLocationData.states.find { it.nameEn == code }?.let { "${it.nameHi} ($code)" } ?: code
                            },
                            onSelect = onStateChange,
                            modifier = Modifier.weight(1f)
                        )
                        SimpleDropdownField(
                            label = bi("2. ज़िला (District)", "2. District"),
                            value = selectedDistrict.ifBlank { bi("सभी ज़िले", "All Districts") },
                            options = listOf("") + districts.map { it.nameEn },
                            displayTransform = { code ->
                                if (code.isBlank()) "All Districts / सभी ज़िले"
                                else districts.find { it.nameEn == code }?.let { "${it.nameHi} ($code)" } ?: code
                            },
                            onSelect = onDistrictChange,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        SimpleDropdownField(
                            label = bi("3. प्रखंड/ब्लॉक", "3. Block"),
                            value = selectedBlock.ifBlank { bi("सभी प्रखंड", "All Blocks") },
                            options = listOf("") + blocks.map { it.nameEn },
                            displayTransform = { code ->
                                if (code.isBlank()) "All Blocks / सभी प्रखंड"
                                else blocks.find { it.nameEn == code }?.let { "${it.nameHi} ($code)" } ?: code
                            },
                            onSelect = onBlockChange,
                            modifier = Modifier.weight(1f)
                        )
                        SimpleDropdownField(
                            label = bi("4. गाँव/मोहल्ला", "4. Village"),
                            value = selectedVillage.ifBlank { bi("सभी गाँव", "All Villages") },
                            options = listOf("") + villages,
                            displayTransform = { it.ifBlank { "All / सभी" } },
                            onSelect = onVillageChange,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SimpleDropdownField(
    label: String,
    value: String,
    options: List<String>,
    displayTransform: (String) -> String = { it },
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var open by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedCard(
            onClick = { open = true },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
            }
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            modifier = Modifier.heightIn(max = 320.dp)
        ) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(displayTransform(opt), style = MaterialTheme.typography.bodyMedium) },
                    onClick = {
                        open = false
                        onSelect(opt)
                    }
                )
            }
        }
    }
}

@Composable
fun BookingPipelineStepper(status: BookingStatus, modifier: Modifier = Modifier) {
    if (status == BookingStatus.CANCELLED || status == BookingStatus.VENDOR_REJECTED) {
        Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = RoundedCornerShape(10.dp),
            modifier = modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Cancel, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = bi(status.labelHi, status.labelEn),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
        return
    }

    val scroll = rememberScrollState()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scroll)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BookingStatus.activePipeline.forEachIndexed { idx, step ->
            val reached = status.stepIndex >= step.stepIndex
            val isCurrent = status == step
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(74.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(if (isCurrent) 28.dp else 22.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isCurrent -> WeddingGold
                                reached -> FestiveGreen
                                else -> MaterialTheme.colorScheme.surfaceContainerHigh
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (reached) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    } else {
                        Text("${idx + 1}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = bi(step.labelHi, step.labelEn),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                    color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    lineHeight = 13.sp
                )
            }
            if (idx < BookingStatus.activePipeline.lastIndex) {
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height(2.dp)
                        .background(if (status.stepIndex > step.stepIndex) FestiveGreen else MaterialTheme.colorScheme.outlineVariant)
                )
            }
        }
    }
}

@Composable
fun EscrowProtectionBadge(escrowStatus: EscrowStatus) {
    val bg = when (escrowStatus) {
        EscrowStatus.HELD_SAFE, EscrowStatus.RELEASED_TO_VENDOR -> FestiveGreenSoft
        EscrowStatus.REFUNDED -> FestiveAmberSoft
        EscrowStatus.UNPAID -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val fg = when (escrowStatus) {
        EscrowStatus.HELD_SAFE, EscrowStatus.RELEASED_TO_VENDOR -> FestiveGreen
        EscrowStatus.REFUNDED -> FestiveAmber
        EscrowStatus.UNPAID -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text(bi(escrowStatus.labelHi, escrowStatus.labelEn), style = MaterialTheme.typography.labelSmall, color = fg, fontWeight = FontWeight.SemiBold)
        }
    }
}
