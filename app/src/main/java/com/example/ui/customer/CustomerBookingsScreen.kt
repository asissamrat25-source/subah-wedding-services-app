package com.example.ui.customer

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Booking
import com.example.data.BookingStatus
import com.example.ui.components.BookingPipelineStepper
import com.example.ui.components.EscrowProtectionBadge
import com.example.ui.i18n.bi
import com.example.ui.i18n.formatInr
import com.example.ui.theme.*
import com.example.util.MarketplaceUtils
import com.example.viewmodel.MarketplaceUiState

@Composable
fun CustomerBookingsScreen(
    state: MarketplaceUiState,
    onLoginOtp: (String, String) -> Unit,
    onPayAdvance: (String, Int, String) -> Unit,
    onCancelBooking: (String) -> Unit,
    onSubmitReview: (String, Int, String) -> Unit
) {
    val context = LocalContext.current
    var showOtpLoginDialog by remember { mutableStateOf(false) }
    var payBookingTarget by remember { mutableStateOf<Booking?>(null) }
    var reviewBookingTarget by remember { mutableStateOf<Booking?>(null) }
    var invoiceBookingTarget by remember { mutableStateOf<Booking?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Customer Profile & OTP Verification Card
        item {
            ElevatedCard(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.AccountCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(state.customerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("📱 +91 ${state.customerPhone} • ${bi("OTP सत्यापित", "OTP Verified")}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    OutlinedButton(
                        onClick = { showOtpLoginDialog = true },
                        modifier = Modifier.testTag("customer_otp_login_button")
                    ) {
                        Text(bi("OTP बदलें", "OTP Login"))
                    }
                }
            }
        }

        item {
            Text(
                bi("मेरी बुकिंग व लाइव स्टेटस (${state.bookings.size})", "My Bookings & Live Status (${state.bookings.size})"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(state.bookings, key = { it.id }) { booking ->
            ElevatedCard(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("customer_booking_${booking.id}")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(booking.id, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Text(bi(booking.vendorNameHi, booking.vendorNameEn), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(booking.packageName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        EscrowProtectionBadge(booking.escrowStatus)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("📅 ${booking.eventDate}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Text("📍 ${booking.village}, ${booking.block}, ${booking.district}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    // 9-Step Live Booking Lifecycle Stepper
                    BookingPipelineStepper(status = booking.status)

                    // Payment Summary Strip
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(bi("कुल राशि", "Total"), style = MaterialTheme.typography.labelSmall)
                                Text(formatInr(booking.finalAmount), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            Column {
                                Text(bi("एडवांस जमा", "Advance Paid"), style = MaterialTheme.typography.labelSmall)
                                Text(formatInr(booking.advancePaid), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = FestiveGreen)
                            }
                            Column {
                                Text(bi("बाकी राशि", "Balance"), style = MaterialTheme.typography.labelSmall)
                                Text(formatInr(booking.remainingCustomerAmount), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    // Action Buttons Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (booking.remainingCustomerAmount > 0 && booking.status != BookingStatus.CANCELLED && booking.status != BookingStatus.VENDOR_REJECTED) {
                            Button(
                                onClick = { payBookingTarget = booking },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(bi("एडवांस जमा करें", "Pay Advance"), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        if (booking.status == BookingStatus.COMPLETED && booking.reviewRating == null) {
                            Button(
                                onClick = { reviewBookingTarget = booking },
                                colors = ButtonDefaults.buttonColors(containerColor = WeddingGold, contentColor = WeddingOnGoldContainer),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(bi("रिव्यू दें ★", "Rate & Review ★"), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        OutlinedButton(
                            onClick = { invoiceBookingTarget = booking },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(bi("बिल", "Bill"), style = MaterialTheme.typography.labelMedium)
                        }
                        if (booking.status.stepIndex in 0..5) {
                            OutlinedButton(
                                onClick = { onCancelBooking(booking.id) },
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(bi("रद्द", "Cancel"), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }

    // OTP Login Modal
    if (showOtpLoginDialog) {
        var name by remember { mutableStateOf(state.customerName) }
        var phone by remember { mutableStateOf(state.customerPhone) }
        var otpSent by remember { mutableStateOf(false) }
        var otpCode by remember { mutableStateOf("1234") }
        AlertDialog(
            onDismissRequest = { showOtpLoginDialog = false },
            title = { Text(bi("मोबाइल नंबर + OTP लॉगिन", "Mobile Number + OTP Login")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(bi("पूरा नाम", "Full Name")) }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text(bi("मोबाइल नंबर (10 अंक)", "Mobile Number")) }, singleLine = true)
                    if (!otpSent) {
                        Button(onClick = { otpSent = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(bi("OTP भेजें (डेमो OTP: 1234)", "Send OTP (Demo OTP: 1234)"))
                        }
                    } else {
                        OutlinedTextField(value = otpCode, onValueChange = { otpCode = it }, label = { Text(bi("4 अंकों का OTP दर्ज करें", "Enter 4-digit OTP")) }, singleLine = true)
                        Text(bi("डेमो मोड: OTP 1234 स्वतः सत्यापित होगा।", "Demo mode: OTP 1234 verifies instantly."), style = MaterialTheme.typography.labelSmall, color = FestiveGreen)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onLoginOtp(name, phone)
                        showOtpLoginDialog = false
                    },
                    enabled = !otpSent || otpCode.length >= 4
                ) {
                    Text(bi("सत्यापित करें", "Verify & Login"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showOtpLoginDialog = false }) { Text(bi("बंद करें", "Close")) }
            }
        )
    }

    // Advance Payment (Escrow) Dialog
    payBookingTarget?.let { b ->
        var method by remember { mutableStateOf("UPI") }
        val suggested = ((b.finalAmount * 25) / 100).coerceAtMost(b.remainingCustomerAmount).coerceAtLeast(1000.coerceAtMost(b.remainingCustomerAmount))
        var payAmountStr by remember { mutableStateOf(suggested.toString()) }
        AlertDialog(
            onDismissRequest = { payBookingTarget = null },
            title = { Text(bi("सेफ़ एस्क्रो पेमेंट (${b.id})", "Safe Escrow Payment (${b.id})")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(bi("आपकी राशि शुभविवाह एस्क्रो में सुरक्षित रहती है और सेवा पूरी होने पर ही वेंडर को दी जाती है।", "Your advance is held safely in ShubhVivah Escrow and released to the vendor only upon service delivery."), style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = payAmountStr,
                        onValueChange = { payAmountStr = it.filter { ch -> ch.isDigit() } },
                        label = { Text(bi("राशि (₹) — बाकी: ${formatInr(b.remainingCustomerAmount)}", "Amount (₹) — Balance: ${formatInr(b.remainingCustomerAmount)}")) },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("UPI", "PhonePe/GPay", "Card").forEach { m ->
                            FilterChip(selected = method == m, onClick = { method = m }, label = { Text(m) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val amt = payAmountStr.toIntOrNull()?.coerceIn(1, b.remainingCustomerAmount) ?: suggested
                    onPayAdvance(b.id, amt, method)
                    payBookingTarget = null
                }) {
                    Text(bi("सुरक्षित भुगतान करें", "Pay Safely"))
                }
            },
            dismissButton = { TextButton(onClick = { payBookingTarget = null }) { Text(bi("रद्द", "Cancel")) } }
        )
    }

    // Post-Wedding Review Dialog
    reviewBookingTarget?.let { b ->
        var rating by remember { mutableStateOf(5) }
        var comment by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { reviewBookingTarget = null },
            title = { Text(bi("शादी के बाद रिव्यू दें", "Post-Wedding Review")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(bi(b.vendorNameHi, b.vendorNameEn), fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { rating = star }) {
                                Icon(
                                    if (star <= rating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    contentDescription = "$star Star",
                                    tint = WeddingGold,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        label = { Text(bi("अपना अनुभव लिखें", "Write your experience")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSubmitReview(b.id, rating, comment.ifBlank { "उत्कृष्ट और समय पर सेवा!" })
                    reviewBookingTarget = null
                }) { Text(bi("रिव्यू सबमिट करें", "Submit Review")) }
            },
            dismissButton = { TextButton(onClick = { reviewBookingTarget = null }) { Text(bi("बंद", "Close")) } }
        )
    }

    // Official Invoice / Bill Preview & Share Dialog
    invoiceBookingTarget?.let { b ->
        val invoiceText = remember(b, state.language) {
            MarketplaceUtils.buildBookingInvoiceText(b, state.language)
        }
        AlertDialog(
            onDismissRequest = { invoiceBookingTarget = null },
            title = { Text(bi("आधिकारिक इनवॉइस / बिल", "Official Invoice / Bill")) },
            text = {
                Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = RoundedCornerShape(12.dp)) {
                    Text(
                        text = invoiceText,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    MarketplaceUtils.sharePlainText(context, "ShubhVivah Invoice ${b.id}", invoiceText)
                }) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(bi("शेयर / डाउनलोड", "Share / Save"))
                }
            },
            dismissButton = {
                TextButton(onClick = { invoiceBookingTarget = null }) { Text(bi("बंद करें", "Close")) }
            }
        )
    }
}
