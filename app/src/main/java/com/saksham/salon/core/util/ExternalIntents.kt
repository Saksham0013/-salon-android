package com.saksham.salon.core.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.saksham.salon.data.model.SalonBusiness
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object ExternalIntents {

    fun openWhatsApp(context: Context, customMessage: String? = null) {
        val message = customMessage ?: SalonBusiness.WHATSAPP_MESSAGE
        val encoded = URLEncoder.encode(message, StandardCharsets.UTF_8.name())
        val uri = Uri.parse("https://wa.me/${SalonBusiness.PHONE_E164}?text=$encoded")
        launchIntent(context, Intent(Intent.ACTION_VIEW, uri), "Unable to open WhatsApp.")
    }

    fun openInstagram(context: Context) {
        launchIntent(
            context,
            Intent(Intent.ACTION_VIEW, Uri.parse(SalonBusiness.INSTAGRAM_URL)),
            "Unable to open Instagram."
        )
    }

    fun dialSalon(context: Context) {
        launchIntent(
            context,
            Intent(Intent.ACTION_DIAL, Uri.parse("tel:+${SalonBusiness.PHONE_E164}")),
            "Unable to open phone dialer."
        )
    }

    fun emailSalon(context: Context, subject: String = "Luxe Salon Inquiry") {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:${SalonBusiness.EMAIL}")
            putExtra(Intent.EXTRA_SUBJECT, subject)
        }
        launchIntent(context, intent, "Unable to open email app.")
    }

    fun openMaps(context: Context) {
        val encoded = URLEncoder.encode(SalonBusiness.MAPS_QUERY, StandardCharsets.UTF_8.name())
        val geoIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$encoded"))
        try {
            context.startActivity(geoIntent)
        } catch (_: ActivityNotFoundException) {
            launchIntent(
                context,
                Intent(Intent.ACTION_VIEW, Uri.parse(SalonBusiness.mapsBrowserUrl)),
                "Unable to open maps."
            )
        }
    }

    fun openBrowser(context: Context, url: String) {
        launchIntent(
            context,
            Intent(Intent.ACTION_VIEW, Uri.parse(url)),
            "Unable to open link."
        )
    }

    private fun launchIntent(context: Context, intent: Intent, fallbackToast: String) {
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, fallbackToast, Toast.LENGTH_SHORT).show()
        }
    }
}
