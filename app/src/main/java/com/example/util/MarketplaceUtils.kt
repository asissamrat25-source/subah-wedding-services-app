package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.location.Geocoder
import android.location.LocationManager
import android.net.Uri
import android.widget.Toast
import com.example.data.Booking
import com.example.data.IndiaLocationData
import com.example.data.InviteCardDraft
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.formatInr
import java.net.URLEncoder
import java.util.Locale

/**
 * Utility helpers for real Android integrations:
 * - WhatsApp booking & inquiry deep links
 * - Direct Phone Dialer
 * - Invoice / Bill & Admin CSV/Summary Report sharing
 * - Digital Wedding Invitation Card sharing
 * - Real device GPS lookup (with graceful fallback)
 */
object MarketplaceUtils {

    fun openWhatsApp(context: Context, phoneWithCountryCode: String, message: String) {
        val clean = phoneWithCountryCode.filter { it.isDigit() }.let {
            if (it.length == 10) "91$it" else it
        }
        val encoded = URLEncoder.encode(message, "UTF-8")
        val uri = Uri.parse("https://wa.me/$clean?text=$encoded")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }.onFailure {
            Toast.makeText(context, "WhatsApp / Browser not found", Toast.LENGTH_SHORT).show()
        }
    }

    fun dialPhone(context: Context, phone: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun sharePlainText(context: Context, subject: String, body: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        val chooser = Intent.createChooser(sendIntent, subject).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(chooser) }
    }

    fun buildBookingInvoiceText(booking: Booking, language: AppLanguage): String {
        return if (language == AppLanguage.HINDI) {
            """
            ══════════════════════════════
            शुभविवाह — आधिकारिक बुकिंग बिल / इनवॉइस
            ══════════════════════════════
            बुकिंग आईडी: ${booking.id}
            तारीख: ${booking.createdAt}
            स्टेटस: ${booking.status.labelHi}
            ------------------------------
            ग्राहक: ${booking.customerName} (${booking.customerPhone})
            वेंडर: ${booking.vendorNameHi}
            पैकेज: ${booking.packageName}
            शादी की तारीख: ${booking.eventDate}
            लोकेशन: ${booking.village}, ${booking.block}, ${booking.district}, ${booking.state}
            ------------------------------
            कुल पैकेज राशि: ${formatInr(booking.totalAmount)}
            कूपन छूट: -${formatInr(booking.couponDiscount)}
            देय कुल राशि: ${formatInr(booking.finalAmount)}
            एडवांस जमा (${booking.paymentMethod}): ${formatInr(booking.advancePaid)}
            बाकी राशि: ${formatInr(booking.remainingCustomerAmount)}
            सुरक्षा स्थिति: ${booking.escrowStatus.labelHi}
            ══════════════════════════════
            शुभविवाह के साथ सुरक्षित बुकिंग के लिए धन्यवाद!
            """.trimIndent()
        } else {
            """
            ══════════════════════════════
            SHUBHVIVAH — OFFICIAL BOOKING INVOICE
            ══════════════════════════════
            Booking ID: ${booking.id}
            Created On: ${booking.createdAt}
            Status: ${booking.status.labelEn}
            ------------------------------
            Customer: ${booking.customerName} (${booking.customerPhone})
            Vendor: ${booking.vendorNameEn}
            Package: ${booking.packageName}
            Event Date: ${booking.eventDate}
            Location: ${booking.village}, ${booking.block}, ${booking.district}, ${booking.state}
            ------------------------------
            Gross Amount: ${formatInr(booking.totalAmount)}
            Coupon Discount: -${formatInr(booking.couponDiscount)}
            Final Payable: ${formatInr(booking.finalAmount)}
            Advance Paid (${booking.paymentMethod}): ${formatInr(booking.advancePaid)}
            Remaining Balance: ${formatInr(booking.remainingCustomerAmount)}
            Escrow Protection: ${booking.escrowStatus.labelEn}
            ══════════════════════════════
            Thank you for booking safely with ShubhVivah!
            """.trimIndent()
        }
    }

    fun buildAdminCsvReport(bookings: List<Booking>): String {
        val header = "BookingID,Date,Customer,Phone,Vendor,State,District,Block,Village,FinalAmount,AdminCommission,VendorPayout,AdvancePaid,Status"
        val rows = bookings.joinToString("\n") { b ->
            listOf(
                b.id, b.eventDate, b.customerName, b.customerPhone,
                b.vendorNameEn.replace(",", " "), b.state, b.district, b.block, b.village,
                b.finalAmount, b.adminCommissionAmount, b.vendorPayoutAmount, b.advancePaid, b.status.name
            ).joinToString(",")
        }
        return "$header\n$rows"
    }

    fun buildInviteShareText(draft: InviteCardDraft, language: AppLanguage): String {
        return if (language == AppLanguage.HINDI) {
            """
            ${draft.shlokHeader}
            ✨ शुभ विवाह निमंत्रण ✨

            सपरिवार पधारने का स्नेहभरा आमंत्रण!
            💐 ${draft.groomName} संग ${draft.brideName} 💐

            📅 शुभ तिथि: ${draft.weddingDate}
            📍 विवाह स्थल: ${draft.venue}

            निवेदक: ${draft.hostFamily}
            (शुभविवाह डिजिटल निमंत्रण द्वारा निर्मित)
            """.trimIndent()
        } else {
            """
            ${draft.shlokHeader}
            ✨ Royal Wedding Invitation ✨

            We cordially invite you & your family to celebrate the wedding of
            💐 ${draft.groomName} & ${draft.brideName} 💐

            📅 Wedding Date: ${draft.weddingDate}
            📍 Venue: ${draft.venue}

            With warm regards,
            ${draft.hostFamily}
            """.trimIndent()
        }
    }

    /**
     * Attempts real GPS / Network lastKnownLocation lookup via Android LocationManager + Geocoder,
     * mapping to our IndiaLocationData state/district hierarchy.
     */
    @SuppressLint("MissingPermission")
    fun detectLocationFromGps(context: Context): Pair<String, String>? {
        return runCatching {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
            val providers = lm.getProviders(true)
            var bestLoc: android.location.Location? = null
            for (provider in providers) {
                val loc = lm.getLastKnownLocation(provider) ?: continue
                if (bestLoc == null || loc.accuracy < bestLoc.accuracy) {
                    bestLoc = loc
                }
            }
            val location = bestLoc ?: return null
            @Suppress("DEPRECATION")
            val addresses = Geocoder(context, Locale.getDefault()).getFromLocation(location.latitude, location.longitude, 1)
            val addr = addresses?.firstOrNull() ?: return null
            val adminArea = addr.adminArea.orEmpty()
            val subAdmin = addr.subAdminArea ?: addr.locality.orEmpty()

            val matchedState = IndiaLocationData.states.find {
                adminArea.contains(it.nameEn, ignoreCase = true)
            } ?: return null
            val matchedDistrict = matchedState.districts.find {
                subAdmin.contains(it.nameEn, ignoreCase = true)
            }
            Pair(matchedState.nameEn, matchedDistrict?.nameEn ?: matchedState.districts.firstOrNull()?.nameEn.orEmpty())
        }.getOrNull()
    }
}
