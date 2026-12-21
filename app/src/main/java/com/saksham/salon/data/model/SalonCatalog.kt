package com.saksham.salon.data.model

import com.saksham.salon.R
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object SalonBusiness {
    const val NAME = "Luxe Salon"
    const val TAGLINE = "Beauty Atelier"
    const val ADDRESS = "Karbala Rd, Nautanwa, Uttar Pradesh 273164"
    const val PHONE_DISPLAY = "+91 63930 19726"
    const val PHONE_E164 = "916393019726"
    const val EMAIL = "agraharisaksham0109@gmail.com"
    const val INSTAGRAM_URL = "https://www.instagram.com/facestoriesbyvaishnavi/"
    const val WHATSAPP_MESSAGE = "Hello Luxe Salon, I want to book an appointment."
    const val MAPS_QUERY = "Karbala Rd Nautanwa Uttar Pradesh 273164"
    const val HOURS_WEEKDAY = "Mon - Fri: 9:00 AM - 8:00 PM"
    const val HOURS_SATURDAY = "Saturday: 9:00 AM - 6:00 PM"
    const val HOURS_SUNDAY = "Sunday: 10:00 AM - 4:00 PM"

    val whatsappUrl: String
        get() = "https://wa.me/$PHONE_E164?text=${
            URLEncoder.encode(WHATSAPP_MESSAGE, StandardCharsets.UTF_8.name())
        }"

    val mapsBrowserUrl: String
        get() = "https://maps.google.com/?q=${
            URLEncoder.encode(MAPS_QUERY, StandardCharsets.UTF_8.name())
        }"
}

object SalonCatalog {

    val heroImages: List<Pair<Int, String>> = listOf(
        R.drawable.img_hero_atelier to "https://images.unsplash.com/photo-1562322140-8baeececf3df?auto=format&fit=crop&w=1400&q=80",
        R.drawable.img_service_hair to "https://images.unsplash.com/photo-1522337360788-8b13dee7a37e?auto=format&fit=crop&w=1400&q=80",
        R.drawable.img_service_ritual to "https://images.unsplash.com/photo-1632345031435-8727f6897d53?auto=format&fit=crop&w=1400&q=80",
        R.drawable.img_service_skin to "https://images.unsplash.com/photo-1570172619644-dfd03ed5d881?auto=format&fit=crop&w=1400&q=80"
    )

    val pillars: List<AtelierPillar> = listOf(
        AtelierPillar(
            indexLabel = "01",
            title = "Expert-led rituals",
            description = "Every appointment is shaped by consultation, craft, and an unhurried sense of polish."
        ),
        AtelierPillar(
            indexLabel = "02",
            title = "Clean luxury finish",
            description = "High-performance, bond-conscious formulations tailored to hair, scalp, and skin integrity."
        ),
        AtelierPillar(
            indexLabel = "03",
            title = "Consult-first care",
            description = "Honest guidance and practical aftercare so your finish lives gracefully beyond the chair."
        )
    )

    val services: List<ServiceItem> = listOf(
        ServiceItem(
            id = "signature-hair",
            title = "Signature Hair Design",
            price = "from $95",
            duration = "75 min",
            imageUrl = "https://images.unsplash.com/photo-1560066984-138dadb4c035?auto=format&fit=crop&w=1200&q=80",
            fallbackRes = R.drawable.img_hero_atelier,
            description = "Precision cuts, glossing, and bespoke finishing shaped around your texture, routine, and profile.",
            category = "Hair"
        ),
        ServiceItem(
            id = "dimensional-color",
            title = "Dimensional Color",
            price = "from $180",
            duration = "2.5 hr",
            imageUrl = "https://images.unsplash.com/photo-1522337360788-8b13dee7a37e?auto=format&fit=crop&w=1200&q=80",
            fallbackRes = R.drawable.img_service_hair,
            description = "Soft balayage, tonal corrections, and luminous color work using bond-conscious formulations.",
            category = "Color"
        ),
        ServiceItem(
            id = "skin-atelier-facial",
            title = "Skin Atelier Facial",
            price = "from $140",
            duration = "80 min",
            imageUrl = "https://images.unsplash.com/photo-1570172619644-dfd03ed5d881?auto=format&fit=crop&w=1200&q=80",
            fallbackRes = R.drawable.img_service_skin,
            description = "A sculpting facial with enzyme refinement, massage, hydration infusion, and tailored actives.",
            category = "Skin"
        ),
        ServiceItem(
            id = "bridal-event-styling",
            title = "Bridal & Event Styling",
            price = "from $250",
            duration = "custom",
            imageUrl = "https://images.unsplash.com/photo-1519699047748-de8e457a634e?auto=format&fit=crop&w=1200&q=80",
            fallbackRes = R.drawable.img_service_bridal,
            description = "Editorial updos, veil placement, makeup coordination, and calm timeline support for the day.",
            category = "Bridal"
        ),
        ServiceItem(
            id = "ritual-manicure",
            title = "Ritual Manicure",
            price = "from $70",
            duration = "60 min",
            imageUrl = "https://images.unsplash.com/photo-1604654894610-df63bc536371?auto=format&fit=crop&w=1200&q=80",
            fallbackRes = R.drawable.img_service_ritual,
            description = "Meticulous shaping, cuticle care, hand massage, and refined lacquer or gel finish.",
            category = "Nails"
        ),
        ServiceItem(
            id = "luxe-scalp-spa",
            title = "Luxe Scalp Spa",
            price = "from $120",
            duration = "70 min",
            imageUrl = "https://images.unsplash.com/photo-1521590832167-7bcbfaa6381f?auto=format&fit=crop&w=1200&q=80",
            fallbackRes = R.drawable.img_service_skin,
            description = "A restorative scalp cleanse, exfoliation, steam, treatment masque, and polished blowout.",
            category = "Spa"
        )
    )

    val stylists: List<Stylist> = listOf(
        Stylist(
            name = "Amara Voss",
            role = "Creative Color Director",
            specialty = "Dimensional balayage & tonal refinement"
        ),
        Stylist(
            name = "Mira Laurent",
            role = "Skin & Ritual Specialist",
            specialty = "Sculpting facials & scalp restoration"
        ),
        Stylist(
            name = "Elena Vale",
            role = "Bridal Styling Lead",
            specialty = "Editorial updos & milestone timelines"
        )
    )

    val gallery: List<GalleryItem> = listOf(
        GalleryItem(
            id = "g1",
            title = "The Main Atelier",
            caption = "Arched brass mirrors and golden morning light.",
            imageUrl = "https://images.unsplash.com/photo-1522337094846-8a818192de1f?auto=format&fit=crop&w=1000&q=80",
            fallbackRes = R.drawable.img_hero_atelier,
            isTall = true
        ),
        GalleryItem(
            id = "g2",
            title = "Luminous Balayage",
            caption = "Soft honey dimension finished with silk gloss.",
            imageUrl = "https://images.unsplash.com/photo-1562322140-8baeececf3df?auto=format&fit=crop&w=1000&q=80",
            fallbackRes = R.drawable.img_service_hair
        ),
        GalleryItem(
            id = "g3",
            title = "Botanical Apothecary",
            caption = "Sculpting tools, warm cotton, and tailored serums.",
            imageUrl = "https://images.unsplash.com/photo-1487412947147-5cebf100ffc2?auto=format&fit=crop&w=1000&q=80",
            fallbackRes = R.drawable.img_service_skin
        ),
        GalleryItem(
            id = "g4",
            title = "Bridal Chignon",
            caption = "Effortless low updos accented with fine gold.",
            imageUrl = "https://images.unsplash.com/photo-1595476108010-b4d1f102b1b1?auto=format&fit=crop&w=1000&q=80",
            fallbackRes = R.drawable.img_service_bridal
        ),
        GalleryItem(
            id = "g5",
            title = "Manicure & Scalp Ritual",
            caption = "Sheer neutral polish and restorative steam care.",
            imageUrl = "https://images.unsplash.com/photo-1560869713-7d0a29430803?auto=format&fit=crop&w=1000&q=80",
            fallbackRes = R.drawable.img_service_ritual,
            isTall = true
        ),
        GalleryItem(
            id = "g6",
            title = "Private Finish",
            caption = "Unhurried calm from welcome tea to final check.",
            imageUrl = "https://images.unsplash.com/photo-1633681926022-84c23e8cb2d6?auto=format&fit=crop&w=1000&q=80",
            fallbackRes = R.drawable.img_service_hair
        )
    )

    val testimonials: List<Testimonial> = listOf(
        Testimonial(
            quote = "The finish looked effortless, but the care behind it was exacting. It felt private, thoughtful, and genuinely luxurious.",
            author = "Priya M."
        ),
        Testimonial(
            quote = "My color finally has dimension without looking overworked. The consultation alone was worth the visit.",
            author = "Nadia R."
        ),
        Testimonial(
            quote = "A calm, beautiful appointment from the welcome tea to the final styling check.",
            author = "Sofia K."
        )
    )

    val timeSlots: List<TimeSlot> = listOf(
        TimeSlot("09:00", "09:00 AM"),
        TimeSlot("09:30", "09:30 AM"),
        TimeSlot("10:00", "10:00 AM"),
        TimeSlot("10:30", "10:30 AM"),
        TimeSlot("11:00", "11:00 AM"),
        TimeSlot("11:30", "11:30 AM"),
        TimeSlot("12:00", "12:00 PM"),
        TimeSlot("12:30", "12:30 PM"),
        TimeSlot("13:00", "01:00 PM"),
        TimeSlot("13:30", "01:30 PM"),
        TimeSlot("14:00", "02:00 PM"),
        TimeSlot("14:30", "02:30 PM"),
        TimeSlot("15:00", "03:00 PM"),
        TimeSlot("15:30", "03:30 PM"),
        TimeSlot("16:00", "04:00 PM"),
        TimeSlot("16:30", "04:30 PM"),
        TimeSlot("17:00", "05:00 PM"),
        TimeSlot("17:30", "05:30 PM"),
        TimeSlot("18:00", "06:00 PM"),
        TimeSlot("18:30", "06:30 PM"),
        TimeSlot("19:00", "07:00 PM"),
        TimeSlot("19:30", "07:30 PM"),
        TimeSlot("20:00", "08:00 PM")
    )
}
