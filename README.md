# Ethio Spot Finder — Android Application

A native Android application written in **Kotlin** and **Jetpack Compose** (Material Design 3) providing a curated business directory and interactive map for Ethiopia (Addis Ababa roasteries, traditional dining, boutiques, spas, and services).

## Features

- **Home Experience**: Hero Ethiopian city banner, quick keyword search, category browser with listing counts, "Featured This Week" business cards, curated editorial collections ("Best buna in Addis", "Cultural dining", "Ethical gifts", etc.), and verified owner CTA.
- **Full Business Directory**: Live search filtering by name, category, city/subcity, price level ($ to $$$), and verified owner status with instant results and tag badges.
- **Interactive Addis Ababa Map**: Custom canvas map with district markers (Piazza, Bole, Kazanchis, Old Airport, Mekanissa), pinch-to-zoom, pan gesture controls, category filters, and bottom card preview.
- **Comprehensive Business Detail View**:
  - Immersive photo headers with bookmark toggle and quick actions (Call, Directions, Share).
  - Tabbed interface: Overview (About, Opening Hours table, Payment methods, Languages spoken, Amenities), Store & Services (product items with ETB pricing and direct order action), Job Vacancies (salary ranges & contact info), and Customer Reviews.
  - Interactive "Write a Review" dialog with 5-star rating, author input, tag assignments, and helpful upvote counters.
  - Category-based "Similar Spots" suggestions.
- **Curated Collections Screen**: Dedicated view for handpicked lists with hero photography and curated business listings.
- **Business Owner Analytics Dashboard**: 30-day performance tracking with KPIs (Profile Views, Times Saved, Directions taps, Calls), 12-week trend sparklines, acquisition channel breakdown (Search, Collections, Category, Direct), and top customer search terms.
- **Admin Moderation Portal**: Platform statistics, Pending Listing review queue with 1-tap Approve/Reject actions, and community report resolution.
- **Add Business Flow**: Quick submission form for owners to publish new listings with subcity location, operating hours, amenities, and contact details.
- **Saved Places**: Offline-accessible favorites list with 1-tap management.

## Tech Stack & Architecture

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose with Material Design 3
- **Navigation**: Jetpack Navigation Compose
- **State Management**: Kotlin Coroutines & `StateFlow`
- **Design System**: Ethiopian Green and Gold palette with full Light/Dark theme support
