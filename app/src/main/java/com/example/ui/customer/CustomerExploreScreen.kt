package com.example.ui.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.*
import com.example.ui.components.Location4LevelCard
import com.example.ui.components.categoryIcon
import com.example.ui.i18n.bi
import com.example.ui.i18n.formatInr
import com.example.ui.theme.*
import com.example.util.MarketplaceUtils
import com.example.viewmodel.MarketplaceUiState

@Composable
fun CustomerExploreScreen(
    state: MarketplaceUiState,
    filteredVendors: List<Vendor>,
    onStateChange: (String) -> Unit,
    onDistrictChange: (String) -> Unit,
    onBlockChange: (String) -> Unit,
    onVillageChange: (String) -> Unit,
    onScopeChange: (LocationFilterScope) -> Unit,
    onGpsDetected: (String, String, Boolean) -> Unit,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (String?) -> Unit,
    onEventDateChange: (String) -> Unit,
    onOpenVendor: (Vendor) -> Unit,
    onToggleCompare: (String) -> Unit,
    onOpenCompareDialog: () -> Unit,
    onOpenCartDialog: () -> Unit
) {
    val context = LocalContext.current
    var showAllCategoriesDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Royal Hero Banner with Generated Art + Active Promo Banner
            item {
                val activeBanner = state.banners.firstOrNull { it.isActive }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(22.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_wedding_1796482053755),
                        contentDescription = bi("शाही भारतीय शादी स्टेज", "Royal Indian Wedding Stage"),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        RoyalMaroonDark.copy(alpha = 0.25f),
                                        RoyalMaroonDark.copy(alpha = 0.88f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        if (activeBanner != null) {
                            Surface(
                                color = WeddingGoldBright,
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Text(
                                    text = bi(activeBanner.badgeHi, activeBanner.badgeEn),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = WeddingOnGoldContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = bi(activeBanner.titleHi, activeBanner.titleEn),
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                maxLines = 2
                            )
                            Text(
                                text = bi(activeBanner.subtitleHi, activeBanner.subtitleEn),
                                style = MaterialTheme.typography.bodySmall,
                                color = WeddingGoldSoft,
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            // 2. 4-Level All-India Location Selector + GPS Near Me
            item {
                Location4LevelCard(
                    selectedState = state.selectedState,
                    selectedDistrict = state.selectedDistrict,
                    selectedBlock = state.selectedBlock,
                    selectedVillage = state.selectedVillage,
                    scope = state.locationFilterScope,
                    onStateChange = onStateChange,
                    onDistrictChange = onDistrictChange,
                    onBlockChange = onBlockChange,
                    onVillageChange = onVillageChange,
                    onScopeChange = onScopeChange,
                    onGpsDetected = onGpsDetected
                )
            }

            // 3. Search Bar & Wedding Date Availability Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = onSearchChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vendor_search_input"),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (state.searchQuery.isNotBlank()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = bi("हटाएँ", "Clear"))
                                }
                            }
                        },
                        placeholder = {
                            Text(bi("जयमाल, हलवाई, पटना, मुजफ्फरपुर खोजें...", "Search Jaimala, Halwai, Patna, DJ..."))
                        }
                    )

                    // Quick Wedding Date Availability Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text(bi("तारीख उपलब्धता:", "Date Check:"), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        listOf("2026-12-14", "2027-01-24", "2027-02-05", "2027-02-18", "2027-02-22").forEach { dt ->
                            FilterChip(
                                selected = state.checkEventDate == dt,
                                onClick = { onEventDateChange(dt) },
                                label = { Text(dt, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }

            // 4. All 27+ Service Categories Strip + Full Grid Modal Trigger
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = bi("शादी सेवाएँ (${state.categories.size} कैटेगरी)", "Wedding Services (${state.categories.size})"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(
                            onClick = { showAllCategoriesDialog = true },
                            modifier = Modifier.testTag("view_all_categories_button")
                        ) {
                            Text(bi("सभी देखें ›", "View All ›"))
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        item {
                            CategoryCardChip(
                                label = bi("सभी सेवाएँ", "All"),
                                icon = Icons.Rounded.GridView,
                                selected = state.selectedCategoryId == null,
                                onClick = { onCategorySelect(null) }
                            )
                        }
                        items(state.categories, key = { it.id }) { cat ->
                            CategoryCardChip(
                                label = bi(cat.nameHi, cat.nameEn),
                                icon = categoryIcon(cat.iconKey),
                                selected = state.selectedCategoryId == cat.id,
                                onClick = {
                                    onCategorySelect(if (state.selectedCategoryId == cat.id) null else cat.id)
                                }
                            )
                        }
                    }
                }
            }

            // 5. Vendor Listing Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = bi("वेरिफ़ाइड वेंडर (${filteredVendors.size})", "Verified Vendors (${filteredVendors.size})"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (state.selectedCategoryId != null || state.selectedDistrict.isNotBlank()) {
                        TextButton(onClick = {
                            onCategorySelect(null)
                            onScopeChange(LocationFilterScope.ALL_INDIA)
                        }) {
                            Text(bi("फ़िल्टर हटाएँ", "Reset"))
                        }
                    }
                }
            }

            // 6. Vendors List or Friendly Empty State
            if (filteredVendors.isEmpty()) {
                item {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Rounded.SearchOff, contentDescription = null, modifier = Modifier.size(44.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                bi("इस लोकेशन/फ़िल्टर में अभी कोई वेंडर नहीं मिला", "No vendors found for this exact filter"),
                                style = MaterialTheme.typography.titleSmall
                            )
                            Spacer(Modifier.height(8.dp))
                            Button(onClick = {
                                onCategorySelect(null)
                                onScopeChange(LocationFilterScope.ALL_INDIA)
                            }) {
                                Text(bi("पूरे भारत के वेंडर देखें", "Browse All India Vendors"))
                            }
                        }
                    }
                }
            } else {
                items(filteredVendors, key = { it.id }) { vendor ->
                    val cat = state.categories.find { it.id == vendor.categoryId }
                    val isBusyOnSelectedDate = state.checkEventDate in vendor.busyDates
                    val isCompared = vendor.id in state.compareVendorIds
                    VendorListingCard(
                        vendor = vendor,
                        categoryLabel = cat?.let { bi(it.nameHi, it.nameEn) } ?: "",
                        selectedDate = state.checkEventDate,
                        isBusy = isBusyOnSelectedDate,
                        isCompared = isCompared,
                        onOpen = { onOpenVendor(vendor) },
                        onToggleCompare = { onToggleCompare(vendor.id) },
                        onWhatsApp = {
                            MarketplaceUtils.openWhatsApp(
                                context,
                                vendor.whatsapp,
                                "नमस्ते ${vendor.businessNameHi}, मैंने शुभविवाह ऐप पर आपकी सेवा देखी (${state.checkEventDate})।"
                            )
                        },
                        onCall = { MarketplaceUtils.dialPhone(context, vendor.phone) }
                    )
                }
            }
        }

        // Bottom Floating Bar for Compare & Multi-Service Combo Cart
        if (state.compareVendorIds.isNotEmpty() || state.packageCart.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (state.compareVendorIds.isNotEmpty()) {
                    Button(
                        onClick = onOpenCompareDialog,
                        colors = ButtonDefaults.buttonColors(containerColor = WeddingGold, contentColor = WeddingOnGoldContainer),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_compare_button")
                    ) {
                        Icon(Icons.Rounded.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(bi("तुलना (${state.compareVendorIds.size})", "Compare (${state.compareVendorIds.size})"))
                    }
                }
                if (state.packageCart.isNotEmpty()) {
                    val cartSum = state.packageCart.sumOf { it.selectedPackage.price }
                    Button(
                        onClick = onOpenCartDialog,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("open_combo_cart_button")
                    ) {
                        Icon(Icons.Rounded.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(bi("कॉम्बो (${state.packageCart.size}) • ${formatInr(cartSum)}", "Combo (${state.packageCart.size}) • ${formatInr(cartSum)}"))
                    }
                }
            }
        }
    }

    if (showAllCategoriesDialog) {
        AllCategoriesDialog(
            categories = state.categories,
            selectedId = state.selectedCategoryId,
            onSelect = {
                onCategorySelect(it)
                showAllCategoriesDialog = false
            },
            onDismiss = { showAllCategoriesDialog = false }
        )
    }
}

@Composable
private fun CategoryCardChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest
    val fg = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = if (selected) 4.dp else 1.dp,
        modifier = Modifier.width(104.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (selected) WeddingGoldBright.copy(alpha = 0.25f) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = if (selected) WeddingGoldBright else MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun VendorListingCard(
    vendor: Vendor,
    categoryLabel: String,
    selectedDate: String,
    isBusy: Boolean,
    isCompared: Boolean,
    onOpen: () -> Unit,
    onToggleCompare: () -> Unit,
    onWhatsApp: () -> Unit,
    onCall: () -> Unit
) {
    ElevatedCard(
        onClick = onOpen,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("vendor_card_${vendor.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp)
            ) {
                Image(
                    painter = painterResource(id = vendor.coverDrawable),
                    contentDescription = bi(vendor.businessNameHi, vendor.businessNameEn),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.12f), Color.Black.copy(alpha = 0.65f))
                            )
                        )
                )

                // Top Badges Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (vendor.isVerifiedBadge) {
                            Surface(color = FestiveGreen, shape = RoundedCornerShape(20.dp)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text(bi("वेरिफ़ाइड", "Verified"), style = MaterialTheme.typography.labelSmall, color = Color.White)
                                }
                            }
                        }
                        if (vendor.isTopRated) {
                            Surface(color = WeddingGoldBright, shape = RoundedCornerShape(20.dp)) {
                                Text(
                                    bi("टॉप-रेटेड", "Top Rated"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = WeddingOnGoldContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Surface(color = Color.Black.copy(alpha = 0.65f), shape = RoundedCornerShape(20.dp)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = WeddingGoldBright, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("${vendor.rating} (${vendor.reviewCount})", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Bottom Overlay Category + Price
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Surface(color = RoyalMaroon.copy(alpha = 0.9f), shape = RoundedCornerShape(10.dp)) {
                        Text(
                            text = categoryLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = WeddingGoldSoft,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(color = Color.White, shape = RoundedCornerShape(10.dp)) {
                        Text(
                            text = "${bi("शुरुआत", "From")} ${formatInr(vendor.basePrice)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = RoyalMaroon,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = bi(vendor.businessNameHi, vendor.businessNameEn),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${vendor.village}, ${vendor.block}, ${vendor.district} (${vendor.state})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = if (isBusy) MaterialTheme.colorScheme.errorContainer else FestiveGreenSoft,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isBusy)
                                bi("$selectedDate को व्यस्त", "Busy on $selectedDate")
                            else
                                bi("$selectedDate उपलब्ध ✓", "Available on $selectedDate ✓"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isBusy) MaterialTheme.colorScheme.error else FestiveGreen,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = bi("${vendor.experienceYears}+ वर्ष अनुभव", "${vendor.experienceYears}+ yrs exp"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onOpen,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Text(bi("पैकेज व बुक करें", "View & Book"))
                    }
                    OutlinedIconButton(onClick = onToggleCompare) {
                        Icon(
                            Icons.Rounded.CompareArrows,
                            contentDescription = bi("तुलना करें", "Compare"),
                            tint = if (isCompared) WeddingGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalIconButton(
                        onClick = onWhatsApp,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = FestiveGreenSoft, contentColor = WhatsAppGreen)
                    ) {
                        Icon(Icons.Rounded.Chat, contentDescription = "WhatsApp")
                    }
                    FilledTonalIconButton(onClick = onCall) {
                        Icon(Icons.Rounded.Call, contentDescription = bi("कॉल", "Call"))
                    }
                }
            }
        }
    }
}

@Composable
private fun AllCategoriesDialog(
    categories: List<ServiceCategory>,
    selectedId: String?,
    onSelect: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(bi("सभी ${categories.size} शादी सेवा कैटेगरी", "All ${categories.size} Wedding Categories")) },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 430.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(categories, key = { it.id }) { cat ->
                    val isSel = cat.id == selectedId
                    Surface(
                        onClick = { onSelect(cat.id) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(categoryIcon(cat.iconKey), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cat.nameHi, style = MaterialTheme.typography.titleSmall)
                                Text(cat.nameEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (isSel) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSelect(null) }) { Text(bi("सभी दिखाएँ", "Show All")) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(bi("बंद करें", "Close")) }
        }
    )
}
