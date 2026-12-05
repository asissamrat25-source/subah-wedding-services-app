package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.admin.AdminDashboardScreen
import com.example.ui.components.RoyalTopHeader
import com.example.ui.customer.*
import com.example.ui.i18n.ProvideAppLanguage
import com.example.ui.i18n.bi
import com.example.ui.theme.FestiveGreen
import com.example.ui.theme.ShubhVivahTheme
import com.example.ui.vendor.VendorDashboardScreen
import com.example.viewmodel.MarketplaceViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: MarketplaceViewModel = viewModel()
            ShubhVivahApp(viewModel = vm)
        }
    }
}

@Composable
fun ShubhVivahApp(viewModel: MarketplaceViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var customerTab by remember { mutableIntStateOf(0) } // 0=Explore, 1=My Bookings, 2=Wedding Tools
    var openVendorDetailId by remember { mutableStateOf<String?>(null) }
    var showCompareDialog by remember { mutableStateOf(false) }
    var showCartDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showAdminPasswordDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.toastMessage) {
        state.toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
            viewModel.clearToast()
        }
    }

    val filteredVendors = remember(
        state.vendors,
        state.selectedState,
        state.selectedDistrict,
        state.selectedBlock,
        state.selectedVillage,
        state.selectedCategoryId,
        state.locationFilterScope,
        state.searchQuery
    ) {
        viewModel.getFilteredVendors(state)
    }

    val roleNotifications = remember(state.notifications, state.activeRole) {
        state.notifications.filter { it.targetRole == state.activeRole }
    }

    ShubhVivahTheme(darkTheme = state.isDarkMode) {
        ProvideAppLanguage(language = state.language) {
            val activeDetailVendor = openVendorDetailId?.let { id -> state.vendors.find { it.id == id } }

            if (activeDetailVendor != null && state.activeRole == UserRole.CUSTOMER) {
                VendorDetailScreen(
                    vendor = activeDetailVendor,
                    state = state,
                    onBack = { openVendorDetailId = null },
                    onAddToCombo = viewModel::addToPackageCart,
                    onBookNow = { pkg, dt, st, dist, blk, vil, coupon, adv, method, notes ->
                        viewModel.createBooking(
                            vendor = activeDetailVendor,
                            pkg = pkg,
                            eventDate = dt,
                            stateName = st,
                            districtName = dist,
                            blockName = blk,
                            villageName = vil,
                            couponCode = coupon,
                            advanceAmount = adv,
                            paymentMethod = method,
                            notes = notes
                        )
                        customerTab = 1
                    },
                    onSendChat = { vid, txt -> viewModel.sendChatMessage(vid, txt, fromCustomer = true) }
                )
            } else {
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        RoyalTopHeader(
                            activeRole = state.activeRole,
                            language = state.language,
                            isDarkMode = state.isDarkMode,
                            unreadCount = roleNotifications.size,
                            onToggleLanguage = viewModel::toggleLanguage,
                            onToggleDarkMode = viewModel::toggleDarkMode,
                            onSwitchRole = { role ->
                                if (role == UserRole.ADMIN && !state.isAdminAuthenticated) {
                                    showAdminPasswordDialog = true
                                } else {
                                    openVendorDetailId = null
                                    viewModel.switchRole(role)
                                }
                            },
                            onOpenNotifications = { showNotificationsDialog = true }
                        )
                    },
                    bottomBar = {
                        if (state.activeRole == UserRole.CUSTOMER) {
                            NavigationBar(
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                NavigationBarItem(
                                    selected = customerTab == 0,
                                    onClick = { customerTab = 0 },
                                    icon = { Icon(Icons.Rounded.Explore, contentDescription = null) },
                                    label = { Text(bi("खोजें", "Explore")) },
                                    modifier = Modifier.testTag("nav_explore")
                                )
                                NavigationBarItem(
                                    selected = customerTab == 1,
                                    onClick = { customerTab = 1 },
                                    icon = {
                                        BadgedBox(badge = {
                                            if (state.bookings.isNotEmpty()) {
                                                Badge { Text(state.bookings.size.toString()) }
                                            }
                                        }) {
                                            Icon(Icons.Rounded.EventAvailable, contentDescription = null)
                                        }
                                    },
                                    label = { Text(bi("मेरी बुकिंग", "Bookings")) },
                                    modifier = Modifier.testTag("nav_bookings")
                                )
                                NavigationBarItem(
                                    selected = customerTab == 2,
                                    onClick = { customerTab = 2 },
                                    icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null) },
                                    label = { Text(bi("शादी टूल्स", "Tools")) },
                                    modifier = Modifier.testTag("nav_tools")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (state.activeRole) {
                            UserRole.CUSTOMER -> when (customerTab) {
                                0 -> CustomerExploreScreen(
                                    state = state,
                                    filteredVendors = filteredVendors,
                                    onStateChange = viewModel::setStateFilter,
                                    onDistrictChange = viewModel::setDistrictFilter,
                                    onBlockChange = viewModel::setBlockFilter,
                                    onVillageChange = viewModel::setVillageFilter,
                                    onScopeChange = viewModel::setFilterScope,
                                    onGpsDetected = viewModel::applyDetectedLocation,
                                    onSearchChange = viewModel::setSearchQuery,
                                    onCategorySelect = viewModel::setCategoryFilter,
                                    onEventDateChange = viewModel::setCheckEventDate,
                                    onOpenVendor = { openVendorDetailId = it.id },
                                    onToggleCompare = viewModel::toggleCompareVendor,
                                    onOpenCompareDialog = { showCompareDialog = true },
                                    onOpenCartDialog = { showCartDialog = true }
                                )
                                1 -> CustomerBookingsScreen(
                                    state = state,
                                    onLoginOtp = viewModel::loginCustomerWithOtp,
                                    onPayAdvance = viewModel::payBookingAdvance,
                                    onCancelBooking = { id -> viewModel.updateBookingStatus(id, BookingStatus.CANCELLED) },
                                    onSubmitReview = viewModel::submitCustomerReview
                                )
                                2 -> WeddingToolsScreen(
                                    state = state,
                                    onToggleChecklist = viewModel::toggleChecklistItem,
                                    onAddChecklist = viewModel::addChecklistItem,
                                    onUpdateCountdownDate = viewModel::updateWeddingCountdownDate,
                                    onSelectMuhuratDateForSearch = { muhuratDate ->
                                        viewModel.setCheckEventDate(muhuratDate)
                                        customerTab = 0
                                    },
                                    onAddBudget = viewModel::addBudgetEntry,
                                    onUpdateInvite = viewModel::updateInviteDraft,
                                    onSubmitComplaint = viewModel::submitComplaint
                                )
                            }

                            UserRole.VENDOR -> VendorDashboardScreen(
                                state = state,
                                onSelectVendorAccount = viewModel::selectActiveVendorAccount,
                                onUpdateBookingStatus = { id, status -> viewModel.updateBookingStatus(id, status) },
                                onToggleBusyDate = viewModel::toggleVendorBusyDate,
                                onAddPackage = viewModel::addVendorPackage,
                                onAddPhotoUri = viewModel::addVendorPortfolioPhotoUri,
                                onRegisterVendor = viewModel::registerNewVendor
                            )

                            UserRole.ADMIN -> if (state.isAdminAuthenticated) {
                                AdminDashboardScreen(
                                    state = state,
                                    onLockAdmin = viewModel::lockAdminPanel,
                                    onUpdateBookingStatus = { id, status -> viewModel.updateBookingStatus(id, status) },
                                    onReleaseVendorPayout = viewModel::markVendorPayoutCompleted,
                                    onApproveVendorKyc = viewModel::approveVendorAndKyc,
                                    onToggleBlockVendor = viewModel::toggleBlockVendor,
                                    onUpdateCommission = viewModel::updateCategoryCommission,
                                    onAddCategory = viewModel::addCustomCategory,
                                    onAddCoupon = viewModel::addCoupon,
                                    onToggleCoupon = viewModel::toggleCouponActive,
                                    onAddBanner = viewModel::addPromoBanner,
                                    onToggleBanner = viewModel::toggleBannerActive,
                                    onToggleReviewApproval = viewModel::toggleReviewApproval,
                                    onResolveComplaint = viewModel::resolveComplaint
                                )
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(24.dp),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(54.dp), tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.height(12.dp))
                                    Text(bi("एडमिन पैनल लॉक है", "Admin Panel Locked"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(12.dp))
                                    Button(onClick = { showAdminPasswordDialog = true }) {
                                        Text(bi("पासवर्ड से अनलॉक करें", "Unlock with Password"))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Compare Dialog
            if (showCompareDialog) {
                val compared = state.compareVendorIds.mapNotNull { id -> state.vendors.find { it.id == id } }
                CompareVendorsDialog(
                    vendors = compared,
                    onRemove = viewModel::toggleCompareVendor,
                    onSelectVendor = { v ->
                        showCompareDialog = false
                        openVendorDetailId = v.id
                    },
                    onDismiss = { showCompareDialog = false }
                )
            }

            // Multi-Service Combo Package Cart Checkout Dialog
            if (showCartDialog) {
                ComboCartDialog(
                    cart = state.packageCart,
                    defaultState = state.selectedState.ifBlank { "Bihar" },
                    defaultDistrict = state.selectedDistrict.ifBlank { "Patna" },
                    defaultBlock = state.selectedBlock.ifBlank { "Patna Sadar" },
                    defaultVillage = state.selectedVillage.ifBlank { "Kankarbagh" },
                    onRemove = viewModel::removeFromPackageCart,
                    onCheckout = { st, dist, blk, vil, coupon, payNow, method ->
                        viewModel.checkoutPackageCart(st, dist, blk, vil, coupon, payNow, method)
                        customerTab = 1
                    },
                    onDismiss = { showCartDialog = false }
                )
            }

            // Notifications & WhatsApp Sync Log Dialog (hides Admin alerts unless unlocked)
            if (showNotificationsDialog) {
                val visibleNotifications = state.notifications.filter {
                    it.targetRole != UserRole.ADMIN || state.isAdminAuthenticated
                }
                AlertDialog(
                    onDismissRequest = { showNotificationsDialog = false },
                    title = { Text(bi("सूचनाएँ व WhatsApp अलर्ट", "Notifications & WhatsApp Alerts")) },
                    text = {
                        LazyColumn(
                            modifier = Modifier.heightIn(max = 380.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(visibleNotifications, key = { it.id }) { n ->
                                Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(bi(n.titleHi, n.titleEn), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                            Text(n.timeLabel, style = MaterialTheme.typography.labelSmall)
                                        }
                                        Text(bi(n.bodyHi, n.bodyEn), style = MaterialTheme.typography.bodySmall)
                                        if (n.whatsAppSynced) {
                                            Text("✓ WhatsApp Alert Triggered (${n.targetRole.name})", style = MaterialTheme.typography.labelSmall, color = FestiveGreen)
                                        }
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showNotificationsDialog = false }) { Text(bi("बंद करें", "Close")) }
                    }
                )
            }

            // Admin Password Protection Dialog
            if (showAdminPasswordDialog) {
                AdminPasswordLockDialog(
                    onVerify = { pass ->
                        val ok = viewModel.verifyAdminPassword(pass)
                        if (ok) {
                            openVendorDetailId = null
                            showAdminPasswordDialog = false
                        }
                        ok
                    },
                    onDismiss = { showAdminPasswordDialog = false }
                )
            }
        }
    }
}

@Composable
private fun AdminPasswordLockDialog(
    onVerify: (String) -> Boolean,
    onDismiss: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.Rounded.AdminPanelSettings,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(34.dp)
            )
        },
        title = {
            Text(
                bi("एडमिन पासवर्ड लॉक 🔒", "Admin Password Lock 🔒"),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    bi("यह पैनल केवल एडमिन के नियंत्रण के लिए सुरक्षित है। कृपया एडमिन पासवर्ड दर्ज करें।", "This panel is restricted to Admin control only. Please enter the Admin password."),
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        showError = false
                    },
                    label = { Text(bi("एडमिन पासवर्ड", "Admin Password")) },
                    singleLine = true,
                    isError = showError,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = bi("पासवर्ड दिखाएँ/छिपाएँ", "Toggle password visibility")
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_password_input")
                )
                if (showError) {
                    Text(
                        text = bi("गलत पासवर्ड! कृपया सही एडमिन पासवर्ड दर्ज करें।", "Incorrect password! Please try again."),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val unlocked = onVerify(password)
                    if (!unlocked) {
                        showError = true
                    }
                },
                modifier = Modifier.testTag("admin_unlock_confirm_button")
            ) {
                Text(bi("अनलॉक करें", "Unlock"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(bi("रद्द करें", "Cancel"))
            }
        }
    )
}
