# Luxe Salon — Website to Native Android Feature Mapping

Source repository: `Saksham0013/salon` (React + Vite + Tailwind CSS frontend, Express + Mongoose backend on Render)
Target native Android app: `com.saksham.salon` (`Salon`)

## 1. Screen & Navigation Mapping

| Web Route | Web File | Android Screen | Navigation Route | Notes |
| --- | --- | --- | --- | --- |
| `/` | `client/src/pages/Home.jsx` | `HomeScreen.kt` | `SalonDestination.Home` | Rotating hero carousel, 3 pillars, featured 3 services, Atelier story collage, Client Notes band (`Moss`), footer |
| `/services` | `client/src/pages/Services.jsx` | `ServicesScreen.kt` | `SalonDestination.Services` | All 6 services with category filter chips (`All`, `Hair`, `Color`, `Skin`, `Bridal`, `Nails`, `Spa`) + one-tap booking preselection |
| `/about` | `client/src/pages/About.jsx` | `AboutScreen.kt` | `SalonDestination.About` | Philosophy hero, 3 atelier values, artist roster (Amara Voss, Mira Laurent, Elena Vale), live API health chip |
| `/gallery` | `client/src/pages/Gallery.jsx` | `GalleryScreen.kt` | `SalonDestination.Gallery` | Staggered 2-column gallery with full-screen lightbox viewer and previous/next controls |
| `/book` | `client/src/pages/Booking.jsx` + `AppointmentForm.jsx` | `BookingScreen.kt` | `SalonDestination.Booking(preselectedService)` | Full booking form, Material 3 `DatePickerDialog`, today past-slot filtering, local inspiration photo picker, notification toggle, Room-backed request history & offline retry |
| `/contact` | `client/src/pages/Contact.jsx` + `ContactForm.jsx` | `ContactScreen.kt` | `SalonDestination.Contact` | Address/Phone/Email native intents, WhatsApp & Instagram launchers, contact inquiry form, native Maps button, backend health check, GitHub Releases link |
| Floating FAB | `client/src/components/WhatsAppButton.jsx` | `WhatsAppFloatingButton` | Global overlay (except Gallery) | Opens `https://wa.me/916393019726` with prefilled booking message |

## 2. Backend API Integration

Live production base URL: `https://salon-5xgd.onrender.com/` (overrideable at build time via `SALON_API_BASE_URL` env var).

| Endpoint | Method | Android Retrofit Method | Request Schema | Response Schema | Status |
| --- | --- | --- | --- | --- | --- |
| `/api/health` | `GET` | `SalonApiService.checkHealth()` | — | `{ status, service }` | Connected |
| `/api/appointments` | `POST` | `SalonApiService.createAppointment()` | `{ name, email, phone, service, preferredDate, preferredTime, notes? }` | `201 { success, message, appointmentId, storage }` / `422 { message, details[] }` | Connected |
| `/api/contact` | `POST` | `SalonApiService.createContactMessage()` | `{ name, email, subject, message }` | `201 { success, message, messageId, storage }` / `422 { message, details[] }` | Connected |

No private backend credentials (`MONGODB_URI`, `BREVO_API_KEY`, `GOOGLE_SCRIPT_SECRET`, `WHATSAPP_ACCESS_TOKEN`) are bundled or referenced inside the Android client.

## 3. Existing Backend Gaps (Not Fabricated)

After inspecting `server/src/index.js`, `server/src/routes/`, and `server/src/models/`:

- **User Authentication / Login / Signup**: Not implemented in `Saksham0013/salon`. No `/api/auth/*` routes or User model exist.
- **Admin Dashboard / Management**: Not implemented in `Saksham0013/salon`. No `GET`, `PATCH`, or `DELETE` endpoints exist for appointments or contact messages.
- **Server-side File Uploads**: Not implemented in `Saksham0013/salon`. The Android Photo Picker attaches an inspiration photo **locally on device only** and explicitly labels this in the UI.
- **Remote Push Notifications (FCM)**: Not configured in the existing backend. Local device notifications (`BookingNotifier`) are triggered on submission/retry via `POST_NOTIFICATIONS`.

To avoid fake APIs or duplicated databases, the Android app strictly uses the real endpoints above and caches submitted requests locally in Room (`luxe_salon_cache.db`) for offline resilience and manual retry.

## 4. Branding & Typography

- Colors mirrored from `client/tailwind.config.js`: `Ink #11100E`, `Linen #F7F0E8`, `Pearl #FFFAF4`, `Champagne #D7B46A`, `Moss #59614A`, `Clay #9B6F5A`, `Blush #E4B7A7`, `WhatsAppGreen #25D366`.
- Fonts bundled locally via `res/font/`: `Cormorant Garamond` (display headings) and `Inter` (body & UI labels).
- Custom adaptive launcher icon with sampled background `#11100B` and champagne crossed-scissors emblem.
