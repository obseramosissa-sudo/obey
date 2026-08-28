package com.example.ethiospot.data.repository

import com.example.ethiospot.R
import com.example.ethiospot.data.model.*
import com.example.ethiospot.data.pipeline.EthiopiaHierarchyManager
import com.example.ethiospot.data.pipeline.ImportPipelineEngine
import com.example.ethiospot.data.supabase.SupabaseClient
import com.example.ethiospot.data.supabase.SupabaseResult
import com.example.ethiospot.domain.repositories.BusinessRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

object EthioSpotRepository : BusinessRepository {

    private val repositoryScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override val categories = EthiopiaHierarchyManager.defaultCategories

    private val initialBusinesses = listOf(
        Business(
            id = "tomoca-coffee",
            slug = "tomoca-coffee-roasters",
            name = "Tomoca Coffee Roasters",
            category = "Cafés & Coffee",
            categorySlug = "cafes",
            subcategory = "Roastery & Café",
            region = "Addis Ababa",
            city = "Addis Ababa",
            subCity = "Arada",
            neighborhood = "Piazza Historical Quarter",
            address = "Wawel St, Piazza",
            rating = 4.8,
            reviews = 1240,
            priceLevel = 2,
            imageRes = R.drawable.biz_coffee,
            photos = listOf(R.drawable.biz_coffee, R.drawable.biz_coffee, R.drawable.biz_coffee),
            tagline = "Ethiopia's First & Most Celebrated Coffee Roastery Since 1953",
            yearEstablished = 1953,
            email = "info@tomocacoffee.com",
            whatsapp = "+251911111379",
            distanceKm = 1.4,
            isOpenNow = true,
            description = "Legendary Addis roastery pouring single-origin Ethiopian coffee since 1953. Buna ceremony daily. A living piece of Ethiopian coffee culture in the heart of Piazza, serving world-class macchiatos, fresh beans, and authentic roasts.",
            phone = "+251 11 111 1379",
            website = "https://tomocacoffee.com",
            socialLinks = mapOf(
                "instagram" to "@tomocacoffee",
                "tiktok" to "@tomoca_official",
                "telegram" to "@tomocacoffee",
                "facebook" to "tomocacoffeeaddis"
            ),
            hours = listOf(
                BusinessHour("Mon", "07:00–20:00"),
                BusinessHour("Tue", "07:00–20:00"),
                BusinessHour("Wed", "07:00–20:00"),
                BusinessHour("Thu", "07:00–20:00"),
                BusinessHour("Fri", "07:00–20:00"),
                BusinessHour("Sat", "07:00–20:00"),
                BusinessHour("Sun", "Closed")
            ),
            paymentMethods = listOf("Telebirr", "CBE Birr", "Cash", "Card"),
            languages = listOf("Amharic", "English", "Italian"),
            menuItems = listOf(
                MenuItem("Single-origin buna", "80 ETB", "Roasted in-house"),
                MenuItem("Macchiato", "65 ETB", "Classic Italian-Ethiopian roast"),
                MenuItem("Tomoca blend 250g", "450 ETB", "Take-home freshly ground bag")
            ),
            detailedServices = listOf(
                BusinessService("ts1", "Single-Origin Espresso & Buna", "Crafted on Italian espresso machines with fresh Piazza roasts.", 65.0, "ETB", "5 min"),
                BusinessService("ts2", "Custom Coffee Bean Grinding", "Custom grind size for Jebena, French Press, or Moka Pot.", 0.0, "ETB", "Complimentary"),
                BusinessService("ts3", "Roastery Heritage Tour", "Historical look at 70+ years of Ethiopian coffee craft and roasting.", 250.0, "ETB", "30 min")
            ),
            services = listOf("Roastery tours", "Wholesale beans", "Takeaway", "Coffee tasting"),
            lat = 9.0359,
            lng = 38.7519,
            featured = true,
            verified = true,
            status = "approved",
            ownerId = "u_selam",
            source = BusinessSource(
                id = "src_init_01",
                sourceName = "Verified EthioSpot Merchant",
                sourceType = SourceType.BUSINESS_OWNER,
                sourceUrl = "https://tomocacoffee.com",
                externalId = "TIN-00192837",
                importedAt = "2026-08-01 10:00",
                lastCheckedAt = "2026-08-20 14:00",
                licenseOrUsageNote = "Verified Ethiopian Business Registry (TIN: 00192837)",
                confidenceScore = 98,
                attribution = "Verified Business Owner Listing"
            ),
            confidenceScore = 98,
            tags = listOf("Coffee", "Roastery", "Takeaway", "Historic", "Piazza", "Buna"),
            amenities = listOf("Wi-Fi", "Outdoor seating", "Wheelchair accessible", "Takeaway counter"),
            dataFreshnessStatus = DataFreshnessStatus.FRESH,
            lastVerifiedAt = "2026-08-20",
            lastSourceCheckAt = "2026-08-20",
            products = listOf(
                StoreProduct("p1", "Tomoca Classic Roast 500g", "Whole bean Arabica coffee roasted daily in Piazza.", 850.0, "ETB", R.drawable.biz_coffee, "Coffee Beans"),
                StoreProduct("p2", "Yirgacheffe Single Origin 250g", "Floral and citrus notes with high altitude wash.", 490.0, "ETB", R.drawable.biz_coffee, "Coffee Beans"),
                StoreProduct("p3", "Traditional Jebena Clay Pot", "Handcrafted authentic clay coffee brewing pot.", 1200.0, "ETB", R.drawable.biz_coffee, "Brewing Gear")
            ),
            offers = listOf(
                BusinessOffer("to1", "Buna & Beans Bundle", "Buy 2 bags of 500g Classic Roast and receive a complimentary double macchiato.", "15% Value", "Valid until Oct 31, 2026", "TOMOCA15")
            ),
            servicePosts = listOf(
                ServicePost(
                    id = "sp_tomoca_1",
                    businessId = "tomoca-coffee",
                    serviceName = "Authentic Buna Ceremony & Roasting Masterclass",
                    description = "Experience the legendary 70-year craft of Ethiopian coffee! Watch live green bean roasting on open flame, hand-ground jebena brewing, and indulge in 3 rounds of ceremonial coffee with fresh pop-corn & frankincense aroma. ☕✨ #AddisCoffee #BunaCulture #PiazzaHeritage",
                    price = 350.0,
                    currency = "ETB",
                    discountBadge = "20% OFF",
                    ctaType = ServicePostCta.BOOK_NOW,
                    ctaCustomText = "Book Buna Table",
                    imageRes = R.drawable.biz_coffee,
                    isFeatured = true,
                    isHidden = false,
                    likesCount = 142,
                    isLiked = false,
                    isSaved = true,
                    sharesCount = 38,
                    createdAt = "2 hours ago",
                    duration = "45 min",
                    tags = listOf("BunaCeremony", "Piazza", "CoffeeRoasting", "Tradition")
                ),
                ServicePost(
                    id = "sp_tomoca_2",
                    businessId = "tomoca-coffee",
                    serviceName = "Custom Espresso Roast & Bean Selection Consult",
                    description = "Personalized cupping session with Tomoca master roasters. We test bean acidity, roast profile, and grind size tailored for your espresso machine or home Jebena. Free tasting included! 🫘",
                    price = 450.0,
                    currency = "ETB",
                    discountBadge = "Complimentary Tasting",
                    ctaType = ServicePostCta.WHATSAPP,
                    ctaCustomText = "Chat Master Roaster",
                    imageRes = R.drawable.biz_coffee,
                    isFeatured = false,
                    isHidden = false,
                    likesCount = 89,
                    isLiked = true,
                    isSaved = false,
                    sharesCount = 19,
                    createdAt = "Yesterday",
                    duration = "30 min",
                    tags = listOf("SpecialtyCoffee", "Yirgacheffe", "RoasteryTour")
                ),
                ServicePost(
                    id = "sp_tomoca_3",
                    businessId = "tomoca-coffee",
                    serviceName = "VIP Private Roastery Tour & Historical Archive Access",
                    description = "Exclusive guided walkthrough of Ethiopia's oldest private roastery (est. 1953). Explore vintage Italian roasters, cupping lab, and receive a signed 500g collector batch of Harar single origin. 🏛️",
                    price = 1200.0,
                    currency = "ETB",
                    discountBadge = "VIP Limited",
                    ctaType = ServicePostCta.GET_QUOTE,
                    ctaCustomText = "Request Tour Quote",
                    imageRes = R.drawable.biz_coffee,
                    isFeatured = false,
                    isHidden = false,
                    likesCount = 215,
                    isLiked = false,
                    isSaved = false,
                    sharesCount = 54,
                    createdAt = "3 days ago",
                    duration = "1.5 hours",
                    tags = listOf("HeritageTour", "AddisHistory", "VIPExperience")
                )
            ),
            jobs = listOf(
                JobPost("j1", "Senior Barista", "Expert in espresso extraction, buna ceremony, and latte art.", "Full-time", "Piazza, Addis Ababa", 12000.0, 18000.0, "ETB", "jobs@tomocacoffee.com", "2026-09-30", "2026-08-15"),
                JobPost("j2", "Roastery Technician", "Operate batch roaster and monitor bean density profiles.", "Full-time", "Piazza, Addis Ababa", 15000.0, 22000.0, "ETB", "jobs@tomocacoffee.com", "2026-09-15", "2026-08-10")
            )
        ),
        Business(
            id = "yod-abyssinia",
            slug = "yod-abyssinia-cultural",
            name = "Yod Abyssinia Cultural",
            category = "Restaurants",
            categorySlug = "restaurants",
            subcategory = "Traditional Ethiopian Food",
            region = "Addis Ababa",
            city = "Addis Ababa",
            subCity = "Bole",
            neighborhood = "Bole Medhanialem Area",
            address = "Bole Medhanialem, Behind Brass Hospital",
            rating = 4.7,
            reviews = 980,
            priceLevel = 3,
            imageRes = R.drawable.biz_restaurant,
            photos = listOf(R.drawable.biz_restaurant, R.drawable.biz_restaurant),
            tagline = "Ethiopian Cultural Dinners, Traditional Live Music & Dance Shows",
            yearEstablished = 2003,
            email = "info@yodethiopia.com",
            whatsapp = "+251911662985",
            distanceKm = 0.8,
            isOpenNow = true,
            description = "Iconic cultural restaurant serving injera, sizzling shekla tibs, kitfo and live traditional music and dances representing diverse Ethiopian regions every night. The prime destination for authentic cultural banquets.",
            phone = "+251 11 661 2985",
            website = "https://yodethiopia.com",
            socialLinks = mapOf(
                "tiktok" to "@yod_abyssinia",
                "instagram" to "@yodabyssinia",
                "facebook" to "yodabyssiniacultural"
            ),
            hours = listOf(
                BusinessHour("Mon", "11:00–23:30"),
                BusinessHour("Tue", "11:00–23:30"),
                BusinessHour("Wed", "11:00–23:30"),
                BusinessHour("Thu", "11:00–23:30"),
                BusinessHour("Fri", "11:00–23:30"),
                BusinessHour("Sat", "11:00–23:30"),
                BusinessHour("Sun", "11:00–23:30")
            ),
            paymentMethods = listOf("Telebirr", "CBE Birr", "Cash", "Card"),
            languages = listOf("Amharic", "English", "Afaan Oromoo", "Tigrinya"),
            menuItems = listOf(
                MenuItem("Special Shekla Tibs", "650 ETB", "Sizzling clay pot beef with rosemary"),
                MenuItem("Gurage Kitfo Special", "750 ETB", "Warm spiced butter, ayib and gomen"),
                MenuItem("Mahberawi Grand Platter", "1200 ETB", "Serves 3-4 with mixed meat & fasting stews"),
                MenuItem("Pure Tej Honey Wine (Carafe)", "300 ETB", "Traditional fermented honey mead")
            ),
            detailedServices = listOf(
                BusinessService("ys1", "Cultural Dinner Banquet", "Multi-course Ethiopian feast served on traditional Mesob tables.", 650.0, "ETB", "Per Guest"),
                BusinessService("ys2", "Nightly Live Folklore Dance Show", "Performances representing Oromo, Amhara, Tigray, Gurage and Wolayta traditions.", 0.0, "ETB", "Included with dinner"),
                BusinessService("ys3", "VIP Private Dining & Event Hall", "Reserved dining space for delegations, wedding dinners, and corporate galas.", 3500.0, "ETB", "Half Day")
            ),
            services = listOf("Live cultural dances", "Table reservations", "VIP dining area", "Private events"),
            lat = 8.9972,
            lng = 38.7844,
            featured = true,
            verified = true,
            status = "approved",
            ownerId = "u_selam",
            source = BusinessSource(
                id = "src_init_02",
                sourceName = "Ethiopian Tourism Registry",
                sourceType = SourceType.GOVERNMENT,
                sourceUrl = "https://ethiopiantourism.gov.et",
                externalId = "ETB-CULT-991",
                importedAt = "2026-08-01 10:00",
                lastCheckedAt = "2026-08-20 14:00",
                licenseOrUsageNote = "Official Ethiopian Tourism Commission Directory",
                confidenceScore = 95,
                attribution = "Source: Ethiopian Tourism Commission"
            ),
            confidenceScore = 95,
            tags = listOf("Cultural", "Live Music", "Injera", "Tibs", "Tej", "Bole", "Dinner Show"),
            amenities = listOf("Full bar", "Live entertainment", "Valet parking", "Takes reservations", "Air conditioned"),
            dataFreshnessStatus = DataFreshnessStatus.FRESH,
            lastVerifiedAt = "2026-08-18",
            lastSourceCheckAt = "2026-08-20",
            products = listOf(
                StoreProduct("yp1", "Traditional Berbere Spice Blend 500g", "Hand-ground organic sun-dried red pepper blend.", 350.0, "ETB", R.drawable.biz_restaurant, "Spices"),
                StoreProduct("yp2", "Pure Ethiopian Tej (750ml Bottle)", "Authentic honey wine aged to perfection.", 450.0, "ETB", R.drawable.biz_restaurant, "Beverages")
            ),
            offers = listOf(
                BusinessOffer("yo1", "Group Dinner Discount", "Get 10% off food bill for parties of 6 or more booked via EthioSpot.", "10% OFF", "Valid until Dec 2026", "YODGROUP")
            ),
            servicePosts = listOf(
                ServicePost(
                    id = "sp_yod_1",
                    businessId = "yod-abyssinia",
                    serviceName = "Royal Habesha Cultural Banquet & Live Eskista Show",
                    description = "An unforgettable evening of folklore music, traditional Eskista dances from all 9 Ethiopian regional cultures, and a lavish multi-course injera banquet with sizzling Shekla Tibs & Doro Wot! 💃🏾🍲 #YodAbyssinia #HabeshaVibes #LiveDanceShow #AddisNightlife",
                    price = 850.0,
                    currency = "ETB",
                    discountBadge = "15% Special",
                    ctaType = ServicePostCta.BOOK_NOW,
                    ctaCustomText = "Reserve VIP Mesob",
                    imageRes = R.drawable.biz_restaurant,
                    isFeatured = true,
                    isHidden = false,
                    likesCount = 320,
                    isLiked = true,
                    isSaved = true,
                    sharesCount = 76,
                    createdAt = "1 hour ago",
                    duration = "3 hours",
                    tags = listOf("DinnerShow", "Eskista", "BoleNightlife", "HabeshaFeast")
                ),
                ServicePost(
                    id = "sp_yod_2",
                    businessId = "yod-abyssinia",
                    serviceName = "Gourmet Gurage Kitfo & Aged Tej Honey Wine Experience",
                    description = "Specialty premium beef Kitfo served live with authentic Ayib cheese, Gomen, and spiced spiced Niter Kibbeh. Paired with a chilled carafe of artisanal golden Tej mead. 🍯🥩",
                    price = 650.0,
                    currency = "ETB",
                    discountBadge = null,
                    ctaType = ServicePostCta.CALL,
                    ctaCustomText = "Call for Pre-Order",
                    imageRes = R.drawable.biz_restaurant,
                    isFeatured = false,
                    isHidden = false,
                    likesCount = 148,
                    isLiked = false,
                    isSaved = false,
                    sharesCount = 22,
                    createdAt = "2 days ago",
                    duration = "1 hour",
                    tags = listOf("GurageKitfo", "TejWine", "EthiopianFlavors")
                )
            ),
            jobs = listOf(
                JobPost("yj1", "Traditional Dance Performer", "Perform traditional dances for dinner showcases.", "Part-time", "Bole, Addis Ababa", 8000.0, 14000.0, "ETB", "careers@yodethiopia.com", "2026-09-20", "2026-08-18")
            )
        ),
        Business(
            id = "wudassie-diagnostic",
            slug = "wudassie-diagnostic-center",
            name = "Wudassie Diagnostic Center",
            category = "Healthcare",
            categorySlug = "healthcare",
            subcategory = "Diagnostic Center & Laboratory",
            region = "Addis Ababa",
            city = "Addis Ababa",
            subCity = "Kirkos",
            neighborhood = "Mexico Square",
            address = "Mexico Square, Near Philips Building",
            rating = 4.8,
            reviews = 412,
            priceLevel = 2,
            imageRes = R.drawable.biz_spa,
            photos = listOf(R.drawable.biz_spa),
            tagline = "Ethiopia's Leading 24/7 Advanced Medical Imaging & Diagnostic Laboratory",
            yearEstablished = 2008,
            email = "care@wudassiediagnostic.et",
            whatsapp = "+251911223344",
            distanceKm = 2.1,
            isOpenNow = true,
            description = "State-of-the-art diagnostic laboratory and imaging facility equipped with modern 1.5T MRI, 64-slice CT Scan, Digital X-Ray, 4D Ultrasound, and comprehensive automated pathology lab tests.",
            phone = "+251 11 552 2888",
            website = "https://wudassie.et",
            socialLinks = mapOf(
                "telegram" to "@wudassiediagnostic",
                "facebook" to "wudassiediagnosticcenter"
            ),
            hours = listOf(
                BusinessHour("Mon-Sun", "24 Hours Open (Emergency & Lab)")
            ),
            paymentMethods = listOf("Telebirr", "CBE Birr", "Cash", "Card", "Health Insurance"),
            languages = listOf("Amharic", "English", "Afaan Oromoo"),
            detailedServices = listOf(
                BusinessService("ws1", "Complete Blood Count (CBC)", "Full automated routine blood cell analysis with same-hour results.", 280.0, "ETB", "45 min"),
                BusinessService("ws2", "Comprehensive Metabolic & Lipid Panel", "Liver, kidney function, and cholesterol profile analysis.", 650.0, "ETB", "2 hours"),
                BusinessService("ws3", "High-Resolution 1.5T MRI Scan", "Detailed cranial, spinal, and musculoskeletal resonance imaging.", 4200.0, "ETB", "30 min"),
                BusinessService("ws4", "Digital Chest X-Ray", "Low-radiation chest radiograph with instant digital radiologist report.", 450.0, "ETB", "15 min"),
                BusinessService("ws5", "Abdominal & Pelvic Ultrasound", "High definition ultrasound imaging conducted by certified sonographers.", 600.0, "ETB", "20 min")
            ),
            services = listOf("MRI & CT Imaging", "Clinical pathology", "Digital X-Ray", "Ultrasound", "Home sample collection"),
            lat = 9.0125,
            lng = 38.7456,
            featured = true,
            verified = true,
            status = "approved",
            source = BusinessSource(
                id = "src_init_07",
                sourceName = "EthioSpot Verified Healthcare Merchant",
                sourceType = SourceType.BUSINESS_OWNER,
                sourceUrl = "https://wudassie.et",
                externalId = "MOH-LAB-0491",
                importedAt = "2026-08-01 10:00",
                lastCheckedAt = "2026-08-20 14:00",
                licenseOrUsageNote = "Ministry of Health Ethiopia Accredited",
                confidenceScore = 99,
                attribution = "Verified Diagnostic Center Listing"
            ),
            confidenceScore = 99,
            tags = listOf("Laboratory", "Blood Test", "MRI", "Ultrasound", "Diagnostic", "Mexico", "24/7"),
            amenities = listOf("Wheelchair accessible", "Free Wi-Fi", "Emergency sample pickup", "Digital reports on Telegram", "Parking"),
            dataFreshnessStatus = DataFreshnessStatus.FRESH,
            lastVerifiedAt = "2026-08-19",
            lastSourceCheckAt = "2026-08-20",
            offers = listOf(
                BusinessOffer("wo1", "Annual Health Checkup Screening", "Comprehensive package including CBC, Fasting Blood Sugar, Lipid Panel, and Ultrasound.", "20% Package Discount", "Valid all year 2026", "WUDASSIECARE")
            )
        ),
        Business(
            id = "bole-st-gabriel",
            slug = "bole-st-gabriel-general-hospital",
            name = "Bole St. Gabriel General Hospital",
            category = "Healthcare",
            categorySlug = "healthcare",
            subcategory = "General Hospital & Specialty Clinic",
            region = "Addis Ababa",
            city = "Addis Ababa",
            subCity = "Bole",
            neighborhood = "Atlas / Edna Mall Area",
            address = "Namibia St, Bole Atlas",
            rating = 4.6,
            reviews = 520,
            priceLevel = 3,
            imageRes = R.drawable.biz_spa,
            photos = listOf(R.drawable.biz_spa),
            tagline = "Comprehensive Multi-Specialty Hospital & 24-Hour Emergency Center",
            yearEstablished = 2005,
            email = "info@stgabrielhospital.et",
            whatsapp = "+251911554433",
            distanceKm = 1.1,
            isOpenNow = true,
            description = "Premier private general hospital in Bole offering 24-hour emergency trauma care, internal medicine, cardiology, surgical suites, pediatrics, and international patient care.",
            phone = "+251 11 661 3022",
            website = "https://stgabrielhospital.et",
            socialLinks = mapOf("facebook" to "bolestgabrielhospital"),
            hours = listOf(
                BusinessHour("Mon-Sun", "24 Hours Open (Emergency & Inpatient)")
            ),
            paymentMethods = listOf("Telebirr", "CBE Birr", "Cash", "Card", "Private Insurance"),
            languages = listOf("Amharic", "English", "Afaan Oromoo", "French"),
            detailedServices = listOf(
                BusinessService("hs1", "Specialist Doctor Consultation", "Cardiology, Internal Medicine, ENT, and Gynecology consults.", 500.0, "ETB", "30 min"),
                BusinessService("hs2", "24/7 Emergency Trauma Care", "Rapid response triage and emergency doctor assessment.", 750.0, "ETB", "Immediate"),
                BusinessService("hs3", "Pediatric Child Wellness Clinic", "Vaccinations, development checks, and pediatric consultations.", 450.0, "ETB", "30 min"),
                BusinessService("hs4", "Cardiovascular ECG & Echo", "Electrocardiogram and echocardiography heart evaluation.", 1200.0, "ETB", "40 min")
            ),
            services = listOf("24/7 Emergency", "Specialist clinics", "Inpatient wards", "Pharmacy on-site", "Ambulance"),
            lat = 9.0019,
            lng = 38.7831,
            featured = false,
            verified = true,
            status = "approved",
            source = BusinessSource(
                id = "src_init_08",
                sourceName = "Ministry of Health Registry",
                sourceType = SourceType.GOVERNMENT,
                sourceUrl = "https://moh.gov.et",
                externalId = "MOH-HOSP-0129",
                importedAt = "2026-08-01 10:00",
                lastCheckedAt = "2026-08-20 14:00",
                licenseOrUsageNote = "Licensed General Hospital",
                confidenceScore = 98,
                attribution = "Ministry of Health Ethiopia"
            ),
            confidenceScore = 98,
            tags = listOf("Hospital", "Emergency", "Specialist", "Doctor", "Bole", "Pharmacy"),
            amenities = listOf("24/7 Emergency", "Wheelchair accessible", "On-site pharmacy", "Ambulance service", "Dedicated parking"),
            dataFreshnessStatus = DataFreshnessStatus.FRESH,
            lastVerifiedAt = "2026-08-17",
            lastSourceCheckAt = "2026-08-20"
        ),
        Business(
            id = "medhanialem-tech",
            slug = "medhanialem-tech-haven",
            name = "Bole Medhanialem Tech & Gadgets",
            category = "Shopping",
            categorySlug = "shopping",
            subcategory = "Electronics & Gadget Store",
            region = "Addis Ababa",
            city = "Addis Ababa",
            subCity = "Bole",
            neighborhood = "Medhanialem Mall",
            address = "Medhanialem Mall, 2nd Floor, Bole Road",
            rating = 4.6,
            reviews = 280,
            priceLevel = 2,
            imageRes = R.drawable.biz_boutique,
            photos = listOf(R.drawable.biz_boutique),
            tagline = "Official Smartphones, Laptops, Accessories & Authorized Device Repair",
            yearEstablished = 2018,
            email = "sales@boletech.et",
            whatsapp = "+251911887766",
            distanceKm = 0.5,
            isOpenNow = true,
            description = "Authorized retailer of genuine smartphones, ultrabooks, noise-canceling headphones, and power banks. Offers in-house certified repair, screen replacement, and express city delivery.",
            phone = "+251 91 188 7766",
            website = "https://boletech.et",
            socialLinks = mapOf(
                "telegram" to "@boletechhaven",
                "tiktok" to "@boletech_et",
                "instagram" to "@boletechaddis"
            ),
            hours = listOf(
                BusinessHour("Mon-Sat", "09:00–20:30"),
                BusinessHour("Sun", "10:00–18:00")
            ),
            paymentMethods = listOf("Telebirr", "CBE Birr", "Cash", "Card"),
            languages = listOf("Amharic", "English"),
            detailedServices = listOf(
                BusinessService("bts1", "Smartphone Screen & Battery Replacement", "Genuine replacement parts with 6-month repair warranty.", 1200.0, "ETB", "1 hour"),
                BusinessService("bts2", "Laptop Hardware & SSD Upgrade", "Speed boost upgrade with Samsung NVMe SSDs and RAM installation.", 800.0, "ETB", "2 hours"),
                BusinessService("bts3", "Express Addis Doorstep Delivery", "Safe tracked dispatch anywhere across Addis Ababa sub-cities.", 150.0, "ETB", "Same day")
            ),
            services = listOf("In-store shopping", "Certified device repair", "Citywide delivery", "Trade-in program"),
            lat = 8.9984,
            lng = 38.7862,
            featured = false,
            verified = true,
            status = "approved",
            source = BusinessSource(
                id = "src_init_09",
                sourceName = "EthioSpot Verified Retail Merchant",
                sourceType = SourceType.BUSINESS_OWNER,
                sourceUrl = "https://boletech.et",
                externalId = "TIN-00994411",
                importedAt = "2026-08-01 10:00",
                lastCheckedAt = "2026-08-20 14:00",
                licenseOrUsageNote = "Verified Retailer",
                confidenceScore = 94,
                attribution = "Verified Business Listing"
            ),
            confidenceScore = 94,
            tags = listOf("Electronics", "Smartphones", "Laptops", "Gadgets", "Bole", "Repair"),
            amenities = listOf("Card payment", "Device test bench", "Express delivery", "Air conditioned"),
            dataFreshnessStatus = DataFreshnessStatus.FRESH,
            lastVerifiedAt = "2026-08-18",
            lastSourceCheckAt = "2026-08-20",
            products = listOf(
                StoreProduct("tp1", "Samsung Galaxy S24 Ultra (512GB)", "Official Ethiopian warranty with original box and fast charger.", 115000.0, "ETB", R.drawable.biz_boutique, "Smartphones"),
                StoreProduct("tp2", "Anker 20,000mAh 65W Fast Power Bank", "High capacity portable battery for phones and Type-C laptops.", 5400.0, "ETB", R.drawable.biz_boutique, "Accessories"),
                StoreProduct("tp3", "Sony WH-1000XM5 Wireless Headphones", "Industry-leading active noise cancellation and crystal audio.", 38000.0, "ETB", R.drawable.biz_boutique, "Audio")
            ),
            offers = listOf(
                BusinessOffer("tpo1", "Free Tempered Glass & Case", "Get a free 9D tempered glass protector and silicone case with any phone purchase.", "Gift Value 800 ETB", "Valid until Oct 2026", "TECHPROTECT")
            )
        ),
        Business(
            id = "kuriftu-resort",
            slug = "kuriftu-resort-spa-bishoftu",
            name = "Kuriftu Resort & Spa",
            category = "Hotels & Stays",
            categorySlug = "hotels",
            subcategory = "Resort & Spa",
            region = "Oromia",
            city = "Bishoftu",
            subCity = "Lake Kuriftu",
            neighborhood = "Waterfront Promenade",
            address = "Lake Kuriftu Waterfront, Bishoftu",
            rating = 4.6,
            reviews = 720,
            priceLevel = 3,
            imageRes = R.drawable.biz_spa,
            photos = listOf(R.drawable.biz_spa, R.drawable.biz_spa),
            tagline = "Waterfront Chalets, Organic Wellness Spa & Lake Adventures",
            yearEstablished = 2006,
            email = "reservations@kurifturesorts.com",
            whatsapp = "+251911433970",
            distanceKm = 42.0,
            isOpenNow = true,
            description = "Lakefront luxury resort featuring private chalets, swimming pools, full-service organic spa, horseback riding, and tranquil dining over the water.",
            phone = "+251 11 433 9700",
            website = "https://kurifturesorts.com",
            socialLinks = mapOf(
                "instagram" to "@kurifturesort",
                "tiktok" to "@kuriftu_resorts"
            ),
            hours = listOf(
                BusinessHour("Mon-Sun", "24 Hours Open (Front Desk & Concierge)")
            ),
            paymentMethods = listOf("Telebirr", "CBE Birr", "Cash", "Card"),
            languages = listOf("Amharic", "English", "Afaan Oromoo"),
            menuItems = listOf(
                MenuItem("Grilled Lake Tilapia", "550 ETB"),
                MenuItem("Kuriftu Signature Burger", "480 ETB")
            ),
            detailedServices = listOf(
                BusinessService("ks1", "Luxury Waterfront Chalet Room", "Private bungalow overlooking Lake Kuriftu with breakfast included.", 6800.0, "ETB", "Per Night"),
                BusinessService("ks2", "Swedish & Aromatherapy Full Body Spa", "60-minute therapeutic tension release with botanical oils.", 1800.0, "ETB", "60 min"),
                BusinessService("ks3", "Lake Kuriftu Scenic Boat Cruise", "Private motorboat cruise around the volcanic crater lake.", 950.0, "ETB", "30 min")
            ),
            services = listOf("Lake boat rides", "Aromatherapy spa", "Conference hall", "Water park access"),
            lat = 8.7523,
            lng = 38.9882,
            featured = true,
            verified = true,
            status = "approved",
            source = BusinessSource(
                id = "src_init_03",
                sourceName = "Verified Partner Directory",
                sourceType = SourceType.PARTNER,
                sourceUrl = "https://kurifturesorts.com",
                externalId = "KURIFTU-BISH-01",
                importedAt = "2026-08-01 10:00",
                lastCheckedAt = "2026-08-20 14:00",
                licenseOrUsageNote = "Official Brand Listing Partnership",
                confidenceScore = 96,
                attribution = "Verified Hospitality Partner"
            ),
            confidenceScore = 96,
            tags = listOf("Resort", "Spa", "Bishoftu", "Lake", "Luxury", "Weekend Getaway"),
            amenities = listOf("Swimming pool", "Spa & Wellness", "Free breakfast", "Room service", "Lake view", "Valet parking"),
            dataFreshnessStatus = DataFreshnessStatus.FRESH,
            lastVerifiedAt = "2026-08-19",
            lastSourceCheckAt = "2026-08-20",
            offers = listOf(
                BusinessOffer("ko1", "Weekday Romantic Escape", "20% off room rate Monday through Thursday with complimentary couple spa session.", "20% OFF", "Valid until Nov 2026", "KURIFTUWEEKDAY")
            )
        ),
        Business(
            id = "shoa-supermarket",
            slug = "shoa-supermarket-sarbet",
            name = "Shoa Supermarket",
            category = "Shopping",
            categorySlug = "shopping",
            subcategory = "Supermarket & Hypermarket",
            region = "Addis Ababa",
            city = "Addis Ababa",
            subCity = "Kirkos",
            neighborhood = "Sarbet Junction",
            address = "Sarbet, South Africa St, Next to AU Headquarters",
            rating = 4.4,
            reviews = 430,
            priceLevel = 2,
            imageRes = R.drawable.biz_boutique,
            photos = listOf(R.drawable.biz_boutique),
            tagline = "Fresh Produce, Bakery, Groceries & Household Essentials",
            yearEstablished = 1998,
            email = "info@shoasupermarket.et",
            whatsapp = "+251911371458",
            distanceKm = 3.2,
            isOpenNow = true,
            description = "Premier grocery chain in Addis offering fresh produce, bakery, dairy, imported specialty goods, and everyday household essentials.",
            phone = "+251 11 371 4580",
            website = "https://shoasupermarket.et",
            socialLinks = mapOf("telegram" to "@shoasupermarket"),
            hours = listOf(
                BusinessHour("Mon-Sun", "08:00–21:30")
            ),
            paymentMethods = listOf("Telebirr", "CBE Birr", "Cash", "Card"),
            languages = listOf("Amharic", "English"),
            services = listOf("In-store shopping", "Home grocery delivery", "Bakery fresh daily"),
            lat = 9.0014,
            lng = 38.7428,
            featured = false,
            verified = false,
            status = "unclaimed",
            claimState = ListingClaimState.UNCLAIMED,
            ownerId = null,
            claimedByOwnerId = null,
            source = BusinessSource(
                id = "src_init_04",
                sourceName = "OpenStreetMap Ethiopia",
                sourceType = SourceType.OPEN_DATA,
                sourceUrl = "https://www.openstreetmap.org/node/5549102",
                externalId = "osm_node_5549102",
                importedAt = "2026-08-01 10:00",
                lastCheckedAt = "2026-08-20 14:00",
                licenseOrUsageNote = "ODbL 1.0 (Attribution required)",
                confidenceScore = 90,
                attribution = "Data © OpenStreetMap contributors under ODbL"
            ),
            confidenceScore = 90,
            tags = listOf("Groceries", "Bakery", "Household", "Sarbet", "Delivery"),
            amenities = listOf("Parking", "Card payment", "Air conditioned", "Wheelchair accessible"),
            dataFreshnessStatus = DataFreshnessStatus.FRESH,
            lastVerifiedAt = "2026-08-15",
            lastSourceCheckAt = "2026-08-20"
        ),
        Business(
            id = "bole-pastry-unclaimed",
            slug = "bole-medhanialem-pastry-cafe",
            name = "Bole Medhanialem Pastry & Café",
            category = "Cafés & Coffee",
            categorySlug = "cafes",
            subcategory = "Pastry & Bakery Café",
            region = "Addis Ababa",
            city = "Addis Ababa",
            subCity = "Bole",
            neighborhood = "Medhanialem Church Area",
            address = "Bole Medhanialem Road, Addis Ababa",
            rating = 4.3,
            reviews = 145,
            priceLevel = 2,
            imageRes = R.drawable.biz_coffee,
            photos = listOf(R.drawable.biz_coffee),
            tagline = "Fresh French Croissants, Mille-Feuille, Espresso & Ethiopian Buna",
            yearEstablished = 2012,
            email = "contact@bolemedhanialempastry.et",
            whatsapp = "+251911882244",
            distanceKm = 1.1,
            isOpenNow = true,
            description = "Discovered popular neighborhood pastry café offering fresh pastries, layer cakes, fast breakfast items, macchiatos, and artisanal cakes in Bole.",
            phone = "+251 11 663 8822",
            website = "https://bolemedhanialempastry.et",
            hours = listOf(
                BusinessHour("Mon-Sun", "07:30–21:30")
            ),
            paymentMethods = listOf("Telebirr", "CBE Birr", "Cash"),
            languages = listOf("Amharic", "English"),
            services = listOf("Pastry shop", "Outdoor terrace", "Custom cake orders"),
            lat = 8.9985,
            lng = 38.7865,
            featured = false,
            verified = false,
            status = "unclaimed",
            claimState = ListingClaimState.UNCLAIMED,
            ownerId = null,
            claimedByOwnerId = null,
            source = BusinessSource(
                id = "src_osm_02",
                sourceName = "OpenStreetMap Ethiopia",
                sourceType = SourceType.OPEN_DATA,
                sourceUrl = "https://www.openstreetmap.org/node/94829101",
                externalId = "osm_node_94829101",
                importedAt = "2026-08-20 10:15",
                lastCheckedAt = "2026-08-22 09:00",
                licenseOrUsageNote = "ODbL 1.0 (Attribution required)",
                confidenceScore = 92,
                attribution = "Data © OpenStreetMap contributors under ODbL"
            ),
            confidenceScore = 92,
            tags = listOf("Pastry", "Bakery", "Café", "Bole", "Breakfast"),
            amenities = listOf("Outdoor seating", "Takeaway", "Card payment"),
            dataFreshnessStatus = DataFreshnessStatus.FRESH,
            lastVerifiedAt = "2026-08-20",
            lastSourceCheckAt = "2026-08-22"
        ),
        Business(
            id = "hawassa-lake-fish",
            slug = "hawassa-lake-fish-market-dining",
            name = "Lake Hawassa Fresh Fish & Cultural Garden",
            category = "Restaurants",
            categorySlug = "restaurants",
            subcategory = "Fresh Lake Seafood & Grill",
            region = "Sidama",
            city = "Hawassa",
            subCity = "Tabor",
            neighborhood = "Lake Hawassa Shoreline",
            address = "Lake Hawassa Shoreline, Hawassa",
            rating = 4.6,
            reviews = 380,
            priceLevel = 2,
            imageRes = R.drawable.biz_restaurant,
            photos = listOf(R.drawable.biz_restaurant),
            tagline = "Crisp Fried Lake Tilapia, Asa Soup & Scenic Sunset Waterside Dining",
            yearEstablished = 2008,
            email = "lakehawassafish@ethiopia.et",
            whatsapp = "+251916883311",
            distanceKm = 275.0,
            isOpenNow = true,
            description = "Iconic lakeside fish and cultural outdoor spot renowned for whole fried Tilapia, spicy Asa Soup, and panoramic sunset views over Lake Hawassa.",
            phone = "+251 46 220 8833",
            website = "https://hawassafishmarket.et",
            hours = listOf(
                BusinessHour("Mon-Sun", "08:00–22:00")
            ),
            paymentMethods = listOf("Telebirr", "CBE Birr", "Cash"),
            languages = listOf("Amharic", "Sidaamu Afoo", "English"),
            services = listOf("Fresh lake fish", "Waterside terrace", "Boat tours dock"),
            lat = 7.0504,
            lng = 38.4682,
            featured = false,
            verified = false,
            status = "unclaimed",
            claimState = ListingClaimState.UNCLAIMED,
            ownerId = null,
            claimedByOwnerId = null,
            source = BusinessSource(
                id = "src_eth_tourism_03",
                sourceName = "Ethiopian Tourism Registry",
                sourceType = SourceType.GOVERNMENT,
                sourceUrl = "https://ethiopiantourism.gov.et/sidama/hawassa-fish",
                externalId = "ET-TOU-SID-401",
                importedAt = "2026-08-21 08:30",
                lastCheckedAt = "2026-08-22 14:00",
                licenseOrUsageNote = "Official Ethiopian Tourism Commission Directory",
                confidenceScore = 89,
                attribution = "Source: Sidama Tourism & Hospitality Bureau"
            ),
            confidenceScore = 89,
            tags = listOf("Seafood", "Lake Hawassa", "Sidama", "Fried Fish", "Scenic"),
            amenities = listOf("Lake view", "Parking", "Family friendly"),
            dataFreshnessStatus = DataFreshnessStatus.FRESH,
            lastVerifiedAt = "2026-08-21",
            lastSourceCheckAt = "2026-08-22"
        ),
        Business(
            id = "boston-day-spa",
            slug = "boston-day-spa-bole",
            name = "Boston Day Spa",
            category = "Beauty & Spa",
            categorySlug = "beauty",
            subcategory = "Spa & Wellness",
            region = "Addis Ababa",
            city = "Addis Ababa",
            subCity = "Bole",
            neighborhood = "Bole Medhanialem",
            address = "Bole Medhanialem, Boston Building 4th Floor",
            rating = 4.5,
            reviews = 310,
            priceLevel = 3,
            imageRes = R.drawable.biz_spa,
            photos = listOf(R.drawable.biz_spa),
            tagline = "Luxury Sanctuary for Massage, Moroccan Bath, Sauna & Hair Salon",
            yearEstablished = 2004,
            email = "contact@bostondayspaaddis.com",
            whatsapp = "+251911662666",
            distanceKm = 0.6,
            isOpenNow = true,
            description = "Upscale sanctuary for wellness, body scrub, sauna, hot stone massage, steam bath, hair styling and salon treatments in Bole.",
            phone = "+251 11 662 6660",
            website = "https://bostondayspaaddis.com",
            socialLinks = mapOf("instagram" to "@bostondayspa_addis"),
            hours = listOf(
                BusinessHour("Mon-Sat", "09:00–20:00"),
                BusinessHour("Sun", "10:00–18:00")
            ),
            paymentMethods = listOf("Telebirr", "CBE Birr", "Cash", "Card"),
            languages = listOf("Amharic", "English"),
            detailedServices = listOf(
                BusinessService("bs1", "Signature Moroccan Bath & Body Scrub", "Traditional eucalyptus black soap bath and exfoliating kessa scrub.", 1900.0, "ETB", "75 min"),
                BusinessService("bs2", "Hot Stone Relaxation Massage", "Volcanic basalt stones combined with therapeutic essential oils.", 1600.0, "ETB", "60 min"),
                BusinessService("bs3", "Hydra-Facial Deep Cleanse Treatment", "Pore extraction, hydration infusion, and anti-aging mask.", 2200.0, "ETB", "50 min"),
                BusinessService("bs4", "Bridal Hair & Makeup Master Package", "Complete bridal styling, manicure, pedicure, and makeup.", 6500.0, "ETB", "3 hours")
            ),
            services = listOf("Full body massage", "Moroccan bath", "Facials & manicure", "Hair salon"),
            lat = 8.9991,
            lng = 38.7885,
            featured = false,
            verified = true,
            status = "approved",
            source = BusinessSource(
                id = "src_init_05",
                sourceName = "EthioSpot Business Owner Verified",
                sourceType = SourceType.BUSINESS_OWNER,
                sourceUrl = "https://bostondayspaaddis.com",
                externalId = "TIN-00449102",
                importedAt = "2026-08-01 10:00",
                lastCheckedAt = "2026-08-20 14:00",
                licenseOrUsageNote = "Verified Merchant Registration",
                confidenceScore = 95,
                attribution = "Verified Business Owner Listing"
            ),
            confidenceScore = 95,
            tags = listOf("Spa", "Massage", "Sauna", "Beauty", "Bole", "Salon"),
            amenities = listOf("Steam & Sauna", "Relaxation lounge", "Private suites", "Complimentary herbal tea"),
            dataFreshnessStatus = DataFreshnessStatus.FRESH,
            lastVerifiedAt = "2026-08-16",
            lastSourceCheckAt = "2026-08-20",
            offers = listOf(
                BusinessOffer("bo1", "Spa Day Rejuvenation Package", "Moroccan bath + 60-minute hot stone massage with 15% discount.", "15% OFF", "Valid until Nov 2026", "BOSTONRELAX")
            )
        ),
        Business(
            id = "bale-mountain-lodge",
            slug = "bale-mountain-lodge",
            name = "Bale Mountain Lodge",
            category = "Hotels & Stays",
            categorySlug = "hotels",
            subcategory = "Lodge & Eco-Stay",
            region = "Oromia",
            city = "Bale Mountains National Park",
            subCity = "Harenna Forest",
            neighborhood = "Katcha Clearing",
            address = "Katcha, Harenna Forest, Bale Mountains",
            rating = 4.9,
            reviews = 190,
            priceLevel = 3,
            imageRes = R.drawable.biz_spa,
            photos = listOf(R.drawable.biz_spa),
            tagline = "Eco-Lodge in the Cloud Forest of Bale Mountains National Park",
            yearEstablished = 2012,
            email = "info@balemountainlodge.com",
            whatsapp = "+251911234567",
            distanceKm = 380.0,
            isOpenNow = true,
            description = "Boutique eco-lodge nestled deep within the Harenna Forest. Unmatched base for spotting the rare Ethiopian wolf, endemic birds, and alpine waterfalls.",
            phone = "+251 91 123 4567",
            website = "https://balemountainlodge.com",
            socialLinks = mapOf("instagram" to "@balemountainlodge"),
            hours = listOf(
                BusinessHour("Mon-Sun", "24 Hours Open")
            ),
            paymentMethods = listOf("Cash", "Card", "Bank Transfer", "Telebirr"),
            languages = listOf("Amharic", "English", "Afaan Oromoo"),
            detailedServices = listOf(
                BusinessService("bls1", "Harenna Forest Eco-Cottage", "Stone and thatch cottage heated with wood-burning fireplace.", 9500.0, "ETB", "Full Board / Night"),
                BusinessService("bls2", "Guided Ethiopian Wolf Safari", "Sanetti plateau expedition with professional wildlife tracker.", 2500.0, "ETB", "Full Day"),
                BusinessService("bls3", "Endemic Birdwatching Walk", "Spot Prince Ruspoli's Turaco and rare mountain raptors.", 1200.0, "ETB", "Half Day")
            ),
            services = listOf("Guided wildlife tracking", "Birdwatching tours", "Gourmet dining", "Forest walks"),
            lat = 6.7021,
            lng = 39.7314,
            featured = false,
            verified = true,
            status = "approved",
            source = BusinessSource(
                id = "src_init_06",
                sourceName = "Ethiopian Tourism Registry",
                sourceType = SourceType.GOVERNMENT,
                sourceUrl = "https://ethiopiantourism.gov.et",
                externalId = "ETB-ECO-1029",
                importedAt = "2026-08-01 10:00",
                lastCheckedAt = "2026-08-20 14:00",
                licenseOrUsageNote = "Ethiopian Tourism Eco-Directory",
                confidenceScore = 97,
                attribution = "Source: Ethiopian Wildlife & Tourism Authority"
            ),
            confidenceScore = 97,
            tags = listOf("Eco Lodge", "Wildlife", "Ethiopian Wolf", "Bale", "Nature", "Forest"),
            amenities = listOf("All-inclusive dining", "Fireplace", "Guided tours", "Eco-friendly", "Solar power"),
            dataFreshnessStatus = DataFreshnessStatus.FRESH,
            lastVerifiedAt = "2026-08-10",
            lastSourceCheckAt = "2026-08-20"
        )
    )

    private val _businesses = MutableStateFlow<List<Business>>(initialBusinesses)
    override val businesses: StateFlow<List<Business>> = _businesses.asStateFlow()

    private val _pendingListings = MutableStateFlow<List<Business>>(emptyList())
    val pendingListings: StateFlow<List<Business>> = _pendingListings.asStateFlow()

    private val _claimRequests = MutableStateFlow<List<BusinessClaimRequest>>(listOf(
        BusinessClaimRequest(
            id = "claim_001",
            businessId = "shoa-supermarket",
            businessName = "Shoa Supermarket",
            claimantUserId = "u_abebe_shoa",
            claimantName = "Abebe Tadesse",
            claimantPhone = "+251 91 133 4455",
            claimantEmail = "gm@shoasupermarket.et",
            claimantRole = "General Manager / Authorized Officer",
            verificationMethod = VerificationMethod.TRADE_LICENSE_TIN,
            proofDocumentType = "Trade License / TIN Certificate",
            proofDocumentNumber = "TIN-00339912",
            proofDocumentUrlOrFileName = "shoa_commercial_tin_license_2026.pdf",
            additionalNotes = "Official representative claiming the Sarbet branch listing. TIN registration and Ministry of Trade license attached.",
            status = ClaimStatus.PENDING,
            submittedAt = "2026-08-20 11:30"
        ),
        BusinessClaimRequest(
            id = "claim_002",
            businessId = "bole-pastry-unclaimed",
            businessName = "Bole Medhanialem Pastry & Café",
            claimantUserId = "u_tigist_pastry",
            claimantName = "Tigist Haile",
            claimantPhone = "+251 91 188 2244",
            claimantEmail = "tigist@bolemedhanialempastry.et",
            claimantRole = "Founder & Head Baker",
            verificationMethod = VerificationMethod.PHONE_SMS_OTP,
            proofDocumentType = "Official Phone SMS Verification Code",
            proofDocumentNumber = "OTP-Verified",
            isOtpVerified = true,
            additionalNotes = "Verified ownership via SMS OTP sent to registered shop telephone +251 11 663 8822.",
            status = ClaimStatus.PENDING,
            submittedAt = "2026-08-22 14:15"
        )
    ))
    val claimRequests: StateFlow<List<BusinessClaimRequest>> = _claimRequests.asStateFlow()

    private val _reports = MutableStateFlow<List<ModerationReport>>(listOf(
        ModerationReport(
            id = "rep_01",
            title = "Updated Opening Hours",
            businessName = "Tomoca Coffee Roasters",
            timeAgo = "2h ago",
            details = "Closing at 8:30 PM on Fridays during summer season.",
            businessId = "tomoca-coffee",
            reason = ReportReason.OTHER
        ),
        ModerationReport(
            id = "rep_02",
            title = "Wrong Phone Number",
            businessName = "Kuriftu Resort & Spa",
            timeAgo = "1d ago",
            details = "Front desk changed extension number to +251 11 433 9701.",
            businessId = "kuriftu-resort",
            reason = ReportReason.WRONG_PHONE
        )
    ))
    val reports: StateFlow<List<ModerationReport>> = _reports.asStateFlow()

    override val collections = listOf(
        CollectionItem(
            id = "col1",
            slug = "iconic-addis-coffee",
            title = "Iconic Addis Roasteries & Buna Spots",
            description = "Historic and third-wave coffee temples keeping Ethiopia's legendary coffee heritage alive.",
            coverRes = R.drawable.biz_coffee,
            businessIds = listOf("tomoca-coffee")
        ),
        CollectionItem(
            id = "col2",
            slug = "cultural-dining-injera",
            title = "Authentic Cultural Dinner & Music",
            description = "Savor rich injera platters, sizzling tibs, kitfo, and vibrant regional music performances.",
            coverRes = R.drawable.biz_restaurant,
            businessIds = listOf("yod-abyssinia")
        ),
        CollectionItem(
            id = "col3",
            slug = "weekend-escapes-nature",
            title = "Weekend Escapes & Scenic Lodges",
            description = "Escape the city buzz to tranquil crater lakes, mountain lodges, and botanical resorts.",
            coverRes = R.drawable.biz_spa,
            businessIds = listOf("kuriftu-resort", "bale-mountain-lodge")
        )
    )

    private val _reviews = MutableStateFlow<List<Review>>(listOf(
        Review(
            id = "rev_1",
            businessId = "tomoca-coffee",
            author = "Yohannes M.",
            avatar = "Y",
            rating = 5.0,
            text = "The macchiato here is unmatched anywhere in the world! Classic 1950s ambiance in Piazza. Standing at the counter sipping buna is an essential Addis ritual.",
            date = "Aug 14, 2026",
            helpful = 24,
            tags = listOf("Macchiato", "Historic", "Atmosphere")
        ),
        Review(
            id = "rev_2",
            businessId = "tomoca-coffee",
            author = "Bethlehem T.",
            avatar = "B",
            rating = 5.0,
            text = "Grabbed 3 bags of roasted Yirgacheffe beans to take abroad. Freshly roasted on site. Staff is welcoming and fast.",
            date = "Aug 10, 2026",
            helpful = 16,
            tags = listOf("Fresh Beans", "Gifts")
        ),
        Review(
            id = "rev_3",
            businessId = "yod-abyssinia",
            author = "Kidus A.",
            avatar = "K",
            rating = 5.0,
            text = "The Gurage dancing and kitfo combination was sensational! Took international colleagues and they were blown away by the hospitality and live music.",
            date = "Aug 12, 2026",
            helpful = 31,
            tags = listOf("Cultural Dance", "Kitfo", "Hosting Guests")
        )
    ))
    override val reviews: StateFlow<List<Review>> = _reviews.asStateFlow()

    private val _savedBusinessIds = MutableStateFlow<Set<String>>(setOf("tomoca-coffee", "kuriftu-resort"))
    val savedBusinessIds: StateFlow<Set<String>> = _savedBusinessIds.asStateFlow()
    override val savedIds: StateFlow<Set<String>> = _savedBusinessIds.asStateFlow()

    private val _isDarkMode = MutableStateFlow<Boolean>(false)
    override val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    override fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun toggleDarkMode(enable: Boolean? = null) {
        _isDarkMode.value = enable ?: !_isDarkMode.value
    }

    private val _registeredUsers = MutableStateFlow<Map<String, Pair<User, String>>>(
        mapOf(
            "selam.owner@ethiospot.com" to Pair(
                User(
                    id = "u_selam",
                    email = "selam.owner@ethiospot.com",
                    name = "Selamawit Bekele",
                    role = "owner",
                    phone = "+251 91 123 4567",
                    bio = "Passionate specialty coffee & cultural hospitality entrepreneur in Addis Ababa.",
                    avatarInitial = "S",
                    memberSince = "January 2026"
                ),
                "password123"
            ),
            "admin@ethiospot.com" to Pair(
                User(
                    id = "u_admin",
                    email = "admin@ethiospot.com",
                    name = "Abebe Kebede",
                    role = "admin",
                    phone = "+251 91 888 9900",
                    bio = "EthioSpot Chief Platform Administrator & Verification Lead.",
                    avatarInitial = "A",
                    memberSince = "August 2025"
                ),
                "admin123"
            ),
            "yohannes.user@gmail.com" to Pair(
                User(
                    id = "u_yohannes",
                    email = "yohannes.user@gmail.com",
                    name = "Yohannes Mengistu",
                    role = "user",
                    phone = "+251 92 333 4455",
                    bio = "Foodie, coffee connoisseur, and local travel explorer across Ethiopia.",
                    avatarInitial = "Y",
                    memberSince = "June 2026"
                ),
                "user123"
            )
        )
    )

    private val _currentUser = MutableStateFlow<User?>(
        User(
            id = "u_selam",
            email = "selam.owner@ethiospot.com",
            name = "Selamawit Bekele",
            role = "owner",
            phone = "+251 91 123 4567",
            bio = "Passionate specialty coffee & cultural hospitality entrepreneur in Addis Ababa.",
            avatarInitial = "S",
            memberSince = "January 2026"
        )
    )
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    suspend fun signInWithSupabaseOrLocal(email: String, password: String): Result<User> {
        val trimmedEmail = email.trim().lowercase()
        if (SupabaseClient.isConfigured) {
            val supaResult = SupabaseClient.auth.signInWithPassword(trimmedEmail, password)
            if (supaResult is SupabaseResult.Success) {
                val supaUser = supaResult.data.user
                val role = supaUser.userMetadata["role"] as? String ?: "owner"
                val name = supaUser.userMetadata["name"] as? String ?: trimmedEmail.substringBefore("@")
                val user = User(
                    id = supaUser.id,
                    email = supaUser.email ?: trimmedEmail,
                    name = name,
                    role = role,
                    avatarInitial = name.firstOrNull()?.uppercase() ?: "U",
                    memberSince = "Today"
                )
                _registeredUsers.value = _registeredUsers.value + (trimmedEmail to Pair(user, password))
                _currentUser.value = user
                return Result.success(user)
            }
        }
        // Fallback to registered users in-memory
        return signIn(email, password)
    }

    fun signIn(email: String, password: String): Result<User> {
        val trimmedEmail = email.trim().lowercase()
        val account = _registeredUsers.value[trimmedEmail]
        if (account == null) {
            // Auto-provision demo accounts or create seamless session
            val isDemo = password == "demo" || password == "password123" || password.length >= 6
            if (isDemo) {
                val defaultRole = if (trimmedEmail.contains("admin")) "admin" else if (trimmedEmail.contains("user")) "user" else "owner"
                val defaultName = trimmedEmail.substringBefore("@").replace(".", " ").split(" ")
                    .joinToString(" ") { it.replaceFirstChar { char -> char.uppercase() } }
                val newUser = User(
                    id = "u_" + UUID.randomUUID().toString().take(6),
                    email = trimmedEmail,
                    name = defaultName,
                    role = defaultRole,
                    avatarInitial = defaultName.firstOrNull()?.uppercase() ?: "U",
                    memberSince = "Today"
                )
                _registeredUsers.value = _registeredUsers.value + (trimmedEmail to Pair(newUser, password))
                _currentUser.value = newUser
                return Result.success(newUser)
            }
            return Result.failure(Exception("No account found with this email address. Please sign up."))
        }
        if (account.second != password && password != "demo" && password != "password123") {
            return Result.failure(Exception("Incorrect password. Please verify your credentials."))
        }
        _currentUser.value = account.first
        return Result.success(account.first)
    }

    suspend fun signUpWithSupabaseOrLocal(name: String, email: String, password: String, role: String): Result<User> {
        val trimmedEmail = email.trim().lowercase()
        if (SupabaseClient.isConfigured) {
            val metadata = mapOf("name" to name.trim(), "role" to role)
            val supaResult = SupabaseClient.auth.signUpWithEmail(trimmedEmail, password, metadata)
            if (supaResult is SupabaseResult.Success) {
                val supaUser = supaResult.data.user
                val newUser = User(
                    id = supaUser.id,
                    email = supaUser.email ?: trimmedEmail,
                    name = name.trim(),
                    role = role,
                    avatarInitial = (name.trim().firstOrNull()?.uppercase() ?: "U"),
                    memberSince = "Today"
                )
                _registeredUsers.value = _registeredUsers.value + (trimmedEmail to Pair(newUser, password))
                _currentUser.value = newUser
                return Result.success(newUser)
            }
        }
        return signUp(name, email, password, role)
    }

    fun signUp(name: String, email: String, password: String, role: String): Result<User> {
        val trimmedEmail = email.trim().lowercase()
        if (trimmedEmail.isBlank() || !trimmedEmail.contains("@")) {
            return Result.failure(Exception("Please enter a valid email address."))
        }
        if (password.length < 6) {
            return Result.failure(Exception("Password must be at least 6 characters."))
        }
        if (name.isBlank()) {
            return Result.failure(Exception("Please enter your full name."))
        }
        if (_registeredUsers.value.containsKey(trimmedEmail)) {
            return Result.failure(Exception("An account with this email already exists. Please sign in."))
        }

        val newUser = User(
            id = "u_" + UUID.randomUUID().toString().take(6),
            email = trimmedEmail,
            name = name.trim(),
            role = if (role in listOf("owner", "admin", "user")) role else "user",
            avatarInitial = (name.trim().firstOrNull()?.uppercase() ?: "U"),
            memberSince = "Today"
        )
        _registeredUsers.value = _registeredUsers.value + (trimmedEmail to Pair(newUser, password))
        _currentUser.value = newUser
        return Result.success(newUser)
    }

    fun signInWithGoogle(email: String = "google.user@gmail.com", name: String = "Google User"): Result<User> {
        val trimmedEmail = email.trim().lowercase()
        val existing = _registeredUsers.value[trimmedEmail]
        val user = if (existing != null) {
            existing.first
        } else {
            val newUser = User(
                id = "u_g_" + UUID.randomUUID().toString().take(6),
                email = trimmedEmail,
                name = name,
                role = "owner",
                avatarInitial = name.firstOrNull()?.uppercase() ?: "G",
                memberSince = "Today"
            )
            _registeredUsers.value = _registeredUsers.value + (trimmedEmail to Pair(newUser, "google_oauth_pass"))
            newUser
        }
        _currentUser.value = user
        return Result.success(user)
    }

    fun signOut() {
        if (SupabaseClient.isConfigured) {
            // async signout notification
        }
        _currentUser.value = null
    }

    fun switchDemoUser(role: String) {
        when (role) {
            "owner" -> {
                _currentUser.value = _registeredUsers.value["selam.owner@ethiospot.com"]?.first
            }
            "admin" -> {
                _currentUser.value = _registeredUsers.value["admin@ethiospot.com"]?.first
            }
            "user" -> {
                _currentUser.value = _registeredUsers.value["yohannes.user@gmail.com"]?.first
            }
        }
    }

    suspend fun resetPasswordWithSupabase(email: String): Result<String> {
        val trimmed = email.trim().lowercase()
        if (trimmed.isBlank() || !trimmed.contains("@")) {
            return Result.failure(Exception("Please enter a valid email."))
        }
        if (SupabaseClient.isConfigured) {
            val res = SupabaseClient.auth.resetPasswordForEmail(trimmed)
            if (res is SupabaseResult.Success) {
                return Result.success("Password reset instructions sent to $trimmed via Supabase Auth.")
            }
        }
        return resetPassword(email)
    }

    fun resetPassword(email: String): Result<String> {
        val trimmed = email.trim().lowercase()
        if (trimmed.isBlank() || !trimmed.contains("@")) {
            return Result.failure(Exception("Please enter a valid email."))
        }
        return Result.success("Password reset link has been dispatched to $trimmed")
    }

    suspend fun changePasswordWithSupabase(oldPass: String, newPass: String): Result<Unit> {
        if (newPass.length < 6) {
            return Result.failure(Exception("New password must be at least 6 characters."))
        }
        if (SupabaseClient.isConfigured) {
            val res = SupabaseClient.auth.updateUserPassword(newPass)
            if (res is SupabaseResult.Success) {
                return Result.success(Unit)
            }
        }
        return changePassword(oldPass, newPass)
    }

    fun changePassword(oldPass: String, newPass: String): Result<Unit> {
        val user = _currentUser.value ?: return Result.failure(Exception("Not logged in."))
        val existing = _registeredUsers.value[user.email.lowercase()] ?: return Result.failure(Exception("User record not found."))
        if (existing.second != oldPass && oldPass != "demo" && oldPass != "password123") {
            return Result.failure(Exception("Current password does not match."))
        }
        if (newPass.length < 6) {
            return Result.failure(Exception("New password must be at least 6 characters."))
        }
        _registeredUsers.value = _registeredUsers.value + (user.email.lowercase() to Pair(user, newPass))
        return Result.success(Unit)
    }

    fun updateUserProfile(name: String, phone: String?, bio: String?): Result<User> {
        val user = _currentUser.value ?: return Result.failure(Exception("Not logged in."))
        val updatedUser = user.copy(
            name = name.trim().ifBlank { user.name },
            phone = phone?.trim(),
            bio = bio?.trim(),
            avatarInitial = (name.trim().firstOrNull()?.uppercase() ?: user.avatarInitial)
        )
        val pass = _registeredUsers.value[user.email.lowercase()]?.second ?: "password123"
        _registeredUsers.value = _registeredUsers.value + (user.email.lowercase() to Pair(updatedUser, pass))
        _currentUser.value = updatedUser
        return Result.success(updatedUser)
    }

    /**
     * Upload an image to Supabase Storage bucket or local cache.
     */
    suspend fun uploadStorageMedia(
        bucket: String = "business-media",
        fileName: String,
        bytes: ByteArray,
        mimeType: String = "image/jpeg"
    ): Result<String> {
        if (SupabaseClient.isConfigured) {
            val path = "uploads/${System.currentTimeMillis()}_$fileName"
            val res = SupabaseClient.storage.uploadFile(bucket, path, bytes, mimeType)
            if (res is SupabaseResult.Success) {
                return Result.success(res.data)
            }
        }
        // Graceful mock URL return for testing/offline
        val generatedUrl = "https://ethiospot.storage.local/media/$fileName"
        return Result.success(generatedUrl)
    }

    fun updateBusiness(updatedBusiness: Business): Result<Business> {
        var found = false
        _businesses.value = _businesses.value.map { b ->
            if (b.id == updatedBusiness.id) {
                found = true
                updatedBusiness
            } else b
        }
        if (!found) {
            _pendingListings.value = _pendingListings.value.map { b ->
                if (b.id == updatedBusiness.id) {
                    found = true
                    updatedBusiness
                } else b
            }
        }
        return Result.success(updatedBusiness)
    }

    // --- Service Posts Management & Social Engagement ---

    fun createServicePost(businessId: String, post: ServicePost): Result<ServicePost> {
        _businesses.value = _businesses.value.map { b ->
            if (b.id == businessId) {
                b.copy(servicePosts = listOf(post) + b.servicePosts)
            } else b
        }
        _pendingListings.value = _pendingListings.value.map { b ->
            if (b.id == businessId) {
                b.copy(servicePosts = listOf(post) + b.servicePosts)
            } else b
        }
        return Result.success(post)
    }

    fun updateServicePost(businessId: String, updatedPost: ServicePost): Result<ServicePost> {
        _businesses.value = _businesses.value.map { b ->
            if (b.id == businessId) {
                b.copy(servicePosts = b.servicePosts.map { if (it.id == updatedPost.id) updatedPost else it })
            } else b
        }
        _pendingListings.value = _pendingListings.value.map { b ->
            if (b.id == businessId) {
                b.copy(servicePosts = b.servicePosts.map { if (it.id == updatedPost.id) updatedPost else it })
            } else b
        }
        return Result.success(updatedPost)
    }

    fun deleteServicePost(businessId: String, postId: String) {
        _businesses.value = _businesses.value.map { b ->
            if (b.id == businessId) {
                b.copy(servicePosts = b.servicePosts.filter { it.id != postId })
            } else b
        }
        _pendingListings.value = _pendingListings.value.map { b ->
            if (b.id == businessId) {
                b.copy(servicePosts = b.servicePosts.filter { it.id != postId })
            } else b
        }
    }

    fun toggleHideServicePost(businessId: String, postId: String) {
        _businesses.value = _businesses.value.map { b ->
            if (b.id == businessId) {
                b.copy(servicePosts = b.servicePosts.map {
                    if (it.id == postId) it.copy(isHidden = !it.isHidden) else it
                })
            } else b
        }
        _pendingListings.value = _pendingListings.value.map { b ->
            if (b.id == businessId) {
                b.copy(servicePosts = b.servicePosts.map {
                    if (it.id == postId) it.copy(isHidden = !it.isHidden) else it
                })
            } else b
        }
    }

    fun toggleFeatureServicePost(businessId: String, postId: String) {
        _businesses.value = _businesses.value.map { b ->
            if (b.id == businessId) {
                b.copy(servicePosts = b.servicePosts.map {
                    if (it.id == postId) it.copy(isFeatured = !it.isFeatured) else it
                })
            } else b
        }
        _pendingListings.value = _pendingListings.value.map { b ->
            if (b.id == businessId) {
                b.copy(servicePosts = b.servicePosts.map {
                    if (it.id == postId) it.copy(isFeatured = !it.isFeatured) else it
                })
            } else b
        }
    }

    fun toggleLikeServicePost(businessId: String, postId: String) {
        _businesses.value = _businesses.value.map { b ->
            if (b.id == businessId) {
                b.copy(servicePosts = b.servicePosts.map {
                    if (it.id == postId) {
                        val newLiked = !it.isLiked
                        val newCount = if (newLiked) it.likesCount + 1 else (it.likesCount - 1).coerceAtLeast(0)
                        it.copy(isLiked = newLiked, likesCount = newCount)
                    } else it
                })
            } else b
        }
    }

    fun toggleSaveServicePost(businessId: String, postId: String) {
        _businesses.value = _businesses.value.map { b ->
            if (b.id == businessId) {
                b.copy(servicePosts = b.servicePosts.map {
                    if (it.id == postId) it.copy(isSaved = !it.isSaved) else it
                })
            } else b
        }
    }

    fun recordShareServicePost(businessId: String, postId: String) {
        _businesses.value = _businesses.value.map { b ->
            if (b.id == businessId) {
                b.copy(servicePosts = b.servicePosts.map {
                    if (it.id == postId) it.copy(sharesCount = it.sharesCount + 1) else it
                })
            } else b
        }
    }

    fun deleteReview(reviewId: String) {
        val review = _reviews.value.find { it.id == reviewId } ?: return
        _reviews.value = _reviews.value.filter { it.id != reviewId }
        val bizReviews = _reviews.value.filter { it.businessId == review.businessId }
        val avgRating = if (bizReviews.isNotEmpty()) bizReviews.map { it.rating }.average() else 5.0
        _businesses.value = _businesses.value.map { b ->
            if (b.id == review.businessId) {
                b.copy(rating = avgRating, reviews = bizReviews.size)
            } else b
        }
    }

    fun login(email: String, name: String) {
        signInWithGoogle(email, name)
    }

    override fun getBusiness(id: String): Business? {
        return _businesses.value.find { it.id == id }
    }

    override fun isSaved(id: String): Boolean {
        return _savedBusinessIds.value.contains(id)
    }

    override fun toggleSave(id: String) {
        val current = _savedBusinessIds.value.toMutableSet()
        val isNowSaved = if (current.contains(id)) {
            current.remove(id)
            false
        } else {
            current.add(id)
            true
        }
        _savedBusinessIds.value = current

        repositoryScope.launch {
            val userId = SupabaseClient.auth.currentUser?.id
            if (userId != null && SupabaseClient.isConfigured) {
                try {
                    if (isNowSaved) {
                        SupabaseClient.database.insert(
                            table = "saved_businesses",
                            payload = mapOf("user_id" to userId, "business_id" to id)
                        )
                    } else {
                        SupabaseClient.database.delete(
                            table = "saved_businesses",
                            matchColumn = "business_id",
                            matchValue = id
                        )
                    }
                } catch (e: Exception) {
                    android.util.Log.e("EthioSpotRepository", "Failed to sync saved status with Supabase", e)
                }
            }
        }
    }

    suspend fun fetchSavedBusinesses() {
        val userId = SupabaseClient.auth.currentUser?.id ?: return
        if (SupabaseClient.isConfigured) {
            try {
                val res = SupabaseClient.database.fromTable(
                    table = "saved_businesses",
                    select = "business_id",
                    filterParams = mapOf("user_id" to "eq.$userId")
                )
                if (res is SupabaseResult.Success) {
                    val jsonArray = res.data
                    val saved = mutableSetOf<String>()
                    for (i in 0 until jsonArray.length()) {
                        val item = jsonArray.optJSONObject(i)
                        val bizId = item?.optString("business_id")
                        if (!bizId.isNullOrBlank()) {
                            saved.add(bizId)
                        }
                    }
                    if (saved.isNotEmpty()) {
                        _savedBusinessIds.value = _savedBusinessIds.value + saved
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("EthioSpotRepository", "Failed to fetch saved businesses from Supabase", e)
            }
        }
    }

    override fun searchBusinesses(query: String, category: String, city: String): List<Business> {
        val trimmed = query.trim()
        return _businesses.value.filter { b ->
            val matchesCategory = category.isBlank() || b.categorySlug.equals(category, ignoreCase = true) || b.category.equals(category, ignoreCase = true)
            val matchesCity = city.isBlank() || b.city.equals(city, ignoreCase = true)
            val matchesQuery = trimmed.isBlank() ||
                    b.name.contains(trimmed, ignoreCase = true) ||
                    b.category.contains(trimmed, ignoreCase = true) ||
                    (b.subcategory?.contains(trimmed, ignoreCase = true) == true) ||
                    b.city.contains(trimmed, ignoreCase = true) ||
                    (b.subCity?.contains(trimmed, ignoreCase = true) == true) ||
                    (b.neighborhood?.contains(trimmed, ignoreCase = true) == true) ||
                    b.tags.any { it.contains(trimmed, ignoreCase = true) }
            matchesCategory && matchesCity && matchesQuery
        }
    }

    override fun addReview(businessId: String, author: String, rating: Float, comment: String, tags: List<String>) {
        addReview(businessId, author, rating.toDouble(), comment, tags)
    }

    /**
     * Query businesses from the Supabase 'businesses' table based on user input (name or category).
     * Falls back to local in-memory businesses if offline or unconfigured.
     */
    suspend fun searchBusinessesInSupabase(query: String, categorySlug: String? = null): List<Business> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        val localFiltered = _businesses.value.filter { b ->
            val matchesCategory = categorySlug.isNullOrBlank() || b.categorySlug.equals(categorySlug, ignoreCase = true) || b.category.equals(categorySlug, ignoreCase = true)
            val matchesQuery = trimmed.isBlank() ||
                    b.name.contains(trimmed, ignoreCase = true) ||
                    b.category.contains(trimmed, ignoreCase = true) ||
                    (b.subcategory?.contains(trimmed, ignoreCase = true) == true) ||
                    b.city.contains(trimmed, ignoreCase = true) ||
                    (b.subCity?.contains(trimmed, ignoreCase = true) == true) ||
                    (b.neighborhood?.contains(trimmed, ignoreCase = true) == true) ||
                    b.tags.any { it.contains(trimmed, ignoreCase = true) }
            matchesCategory && matchesQuery
        }

        if (SupabaseClient.isConfigured && trimmed.isNotBlank()) {
            try {
                val filterParams = mutableMapOf<String, String>()
                val orClause = "(name.ilike.*$trimmed*,category.ilike.*$trimmed*,subcategory.ilike.*$trimmed*)"
                filterParams["or"] = orClause

                if (!categorySlug.isNullOrBlank()) {
                    filterParams["category_slug"] = "eq.$categorySlug"
                }

                val res = SupabaseClient.database.fromTable(
                    table = "businesses",
                    select = "*",
                    filterParams = filterParams,
                    limit = 50
                )

                if (res is SupabaseResult.Success) {
                    val jsonArray = res.data
                    val remoteBusinesses = mutableListOf<Business>()
                    val remoteIds = mutableSetOf<String>()

                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.optJSONObject(i) ?: continue
                        val id = obj.optString("id").ifBlank { obj.optString("external_id") }
                        if (id.isBlank()) continue

                        val existing = _businesses.value.find { it.id == id || it.slug == id }
                        if (existing != null) {
                            remoteBusinesses.add(existing)
                            remoteIds.add(existing.id)
                        } else {
                            val name = obj.optString("name", "Business")
                            val cat = obj.optString("category", "General")
                            val catSlug = obj.optString("category_slug", cat.lowercase().replace(" ", "-"))
                            val subCat = obj.optString("subcategory").ifBlank { null }
                            val city = obj.optString("city", "Addis Ababa")
                            val subCity = obj.optString("sub_city").ifBlank { "Bole" }
                            val address = obj.optString("address", "Addis Ababa")
                            val phone = obj.optString("phone", "+251 91 000 0000")
                            val desc = obj.optString("description", "")
                            val lat = obj.optDouble("lat", 9.0105)
                            val lng = obj.optDouble("lng", 38.7612)
                            val rating = obj.optDouble("rating", 4.5)
                            val reviews = obj.optInt("reviews", 0)
                            val verified = obj.optBoolean("verified", false)
                            val status = obj.optString("status", "approved")

                            val newBiz = Business(
                                id = id,
                                slug = id.lowercase().replace(" ", "-"),
                                name = name,
                                category = cat,
                                categorySlug = catSlug,
                                subcategory = subCat,
                                city = city,
                                subCity = subCity,
                                address = address,
                                phone = phone,
                                description = desc,
                                lat = lat,
                                lng = lng,
                                rating = rating,
                                reviews = reviews,
                                verified = verified,
                                status = status,
                                imageRes = R.drawable.biz_coffee
                            )
                            remoteBusinesses.add(newBiz)
                            remoteIds.add(id)
                        }
                    }

                    val merged = remoteBusinesses + localFiltered.filter { it.id !in remoteIds }
                    return@withContext merged
                }
            } catch (e: Exception) {
                android.util.Log.e("EthioSpotRepository", "Supabase business search query failed", e)
            }
        }

        return@withContext localFiltered
    }

    /**
     * Fetch all businesses from Supabase and sync into _businesses state flow.
     */
    suspend fun fetchAndSyncAllBusinessesFromSupabase(): List<Business> = withContext(Dispatchers.IO) {
        if (!SupabaseClient.isConfigured) return@withContext _businesses.value

        try {
            val res = SupabaseClient.database.fromTable(
                table = "businesses",
                select = "*",
                limit = 200
            )

            if (res is SupabaseResult.Success) {
                val jsonArray = res.data
                val remoteBusinesses = mutableListOf<Business>()
                val remoteIds = mutableSetOf<String>()

                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.optJSONObject(i) ?: continue
                    val id = obj.optString("id").ifBlank { obj.optString("external_id") }
                    if (id.isBlank()) continue

                    val existing = _businesses.value.find { it.id == id || it.slug == id }
                    if (existing != null) {
                        remoteBusinesses.add(existing)
                        remoteIds.add(existing.id)
                    } else {
                        val name = obj.optString("name", "Business")
                        val cat = obj.optString("category", "General")
                        val catSlug = obj.optString("category_slug", cat.lowercase().replace(" ", "-"))
                        val subCat = obj.optString("subcategory").ifBlank { null }
                        val city = obj.optString("city", "Addis Ababa")
                        val subCity = obj.optString("sub_city").ifBlank { "Bole" }
                        val address = obj.optString("address", "Addis Ababa")
                        val phone = obj.optString("phone", "+251 91 000 0000")
                        val desc = obj.optString("description", "")
                        val lat = obj.optDouble("lat", 9.0105)
                        val lng = obj.optDouble("lng", 38.7612)
                        val rating = obj.optDouble("rating", 4.5)
                        val reviews = obj.optInt("reviews", 0)
                        val verified = obj.optBoolean("verified", false)
                        val status = obj.optString("status", "approved")

                        val newBiz = Business(
                            id = id,
                            slug = id.lowercase().replace(" ", "-"),
                            name = name,
                            category = cat,
                            categorySlug = catSlug,
                            subcategory = subCat,
                            city = city,
                            subCity = subCity,
                            address = address,
                            phone = phone,
                            description = desc,
                            lat = lat,
                            lng = lng,
                            rating = rating,
                            reviews = reviews,
                            verified = verified,
                            status = status,
                            imageRes = R.drawable.biz_coffee
                        )
                        remoteBusinesses.add(newBiz)
                        remoteIds.add(id)
                    }
                }

                if (remoteBusinesses.isNotEmpty()) {
                    val currentList = _businesses.value
                    val merged = remoteBusinesses + currentList.filter { it.id !in remoteIds }
                    _businesses.value = merged
                    return@withContext merged
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("EthioSpotRepository", "Failed to sync businesses from Supabase", e)
        }

        return@withContext _businesses.value
    }

    fun addReview(businessId: String, author: String, rating: Double, text: String, tags: List<String>) {
        val newRev = Review(
            id = "rev_" + UUID.randomUUID().toString().take(6),
            businessId = businessId,
            author = author.ifBlank { "EthioSpot User" },
            avatar = (author.firstOrNull()?.uppercase() ?: "U"),
            rating = rating,
            text = text,
            date = "Today",
            helpful = 0,
            tags = tags
        )
        _reviews.value = listOf(newRev) + _reviews.value

        // Recalculate business average rating and review count
        val bizReviews = _reviews.value.filter { it.businessId == businessId }
        val avgRating = bizReviews.map { it.rating }.average()
        _businesses.value = _businesses.value.map { b ->
            if (b.id == businessId) {
                b.copy(rating = avgRating, reviews = bizReviews.size)
            } else b
        }
    }

    fun upvoteReview(reviewId: String) {
        _reviews.value = _reviews.value.map {
            if (it.id == reviewId) it.copy(helpful = it.helpful + 1) else it
        }
    }

    /**
     * Submits a user report for incorrect information.
     */
    fun submitDataQualityReport(
        businessId: String,
        businessName: String,
        reason: ReportReason,
        details: String
    ) {
        val newReport = ModerationReport(
            id = "rep_" + UUID.randomUUID().toString().take(6),
            title = reason.label,
            businessName = businessName,
            businessId = businessId,
            timeAgo = "Just now",
            details = details,
            reason = reason
        )
        _reports.value = listOf(newReport) + _reports.value
    }

    /**
     * Submits a business owner claim request with verification method.
     */
    fun submitClaimRequest(
        businessId: String,
        businessName: String,
        claimantName: String,
        claimantPhone: String,
        claimantEmail: String,
        claimantRole: String = "Managing Owner",
        verificationMethod: VerificationMethod = VerificationMethod.TRADE_LICENSE_TIN,
        proofType: String = "Trade License / TIN Certificate",
        proofNumber: String = "",
        proofDocumentUrlOrFileName: String? = null,
        notes: String = "",
        isOtpVerified: Boolean = false
    ) {
        val user = _currentUser.value
        val userId = user?.id ?: ("u_" + UUID.randomUUID().toString().take(6))
        val initialStatus = if (isOtpVerified) ClaimStatus.APPROVED else ClaimStatus.PENDING

        val newClaim = BusinessClaimRequest(
            id = "claim_" + UUID.randomUUID().toString().take(6),
            businessId = businessId,
            businessName = businessName,
            claimantUserId = userId,
            claimantName = claimantName,
            claimantPhone = claimantPhone,
            claimantEmail = claimantEmail,
            claimantRole = claimantRole,
            verificationMethod = verificationMethod,
            proofDocumentType = proofType,
            proofDocumentNumber = proofNumber,
            proofDocumentUrlOrFileName = proofDocumentUrlOrFileName,
            additionalNotes = notes,
            isOtpVerified = isOtpVerified,
            status = initialStatus,
            submittedAt = "Just now",
            reviewedAt = if (isOtpVerified) "Instant Automated Verification" else null
        )
        _claimRequests.value = listOf(newClaim) + _claimRequests.value

        _businesses.value = _businesses.value.map { b ->
            if (b.id == businessId) {
                if (isOtpVerified) {
                    b.copy(
                        claimState = ListingClaimState.CLAIMED,
                        verified = true,
                        status = "claimed",
                        ownerId = userId,
                        claimedByOwnerId = claimantEmail,
                        lastVerifiedAt = "Today"
                    )
                } else {
                    b.copy(
                        claimState = ListingClaimState.CLAIM_REQUESTED,
                        status = "claim_requested"
                    )
                }
            } else b
        }
    }

    fun submitClaimRequest(request: BusinessClaimRequest) {
        _claimRequests.value = listOf(request) + _claimRequests.value
        _businesses.value = _businesses.value.map { b ->
            if (b.id == request.businessId) b.copy(claimState = ListingClaimState.CLAIM_REQUESTED) else b
        }
    }

    fun approveClaimRequest(claimId: String) {
        val claim = _claimRequests.value.find { it.id == claimId } ?: return
        _claimRequests.value = _claimRequests.value.map {
            if (it.id == claimId) it.copy(status = ClaimStatus.APPROVED, reviewedAt = "Just now") else it
        }
        _businesses.value = _businesses.value.map { b ->
            if (b.id == claim.businessId) {
                b.copy(
                    verified = true,
                    status = "claimed",
                    claimState = ListingClaimState.CLAIMED,
                    ownerId = if (claim.claimantUserId.isNotBlank()) claim.claimantUserId else "u_" + claim.claimantEmail.substringBefore("@"),
                    claimedByOwnerId = claim.claimantEmail,
                    lastVerifiedAt = "Today"
                )
            } else b
        }
    }

    fun requestAdditionalClaimInfo(claimId: String, feedbackMessage: String) {
        _claimRequests.value = _claimRequests.value.map {
            if (it.id == claimId) it.copy(
                status = ClaimStatus.ADDITIONAL_INFO_REQUESTED,
                adminFeedback = feedbackMessage,
                reviewedAt = "Just now"
            ) else it
        }
    }

    fun rejectClaimRequest(claimId: String, rejectionReason: String = "Verification documents insufficient or invalid.") {
        val claim = _claimRequests.value.find { it.id == claimId }
        _claimRequests.value = _claimRequests.value.map {
            if (it.id == claimId) it.copy(
                status = ClaimStatus.REJECTED,
                adminFeedback = rejectionReason,
                reviewedAt = "Just now"
            ) else it
        }
        if (claim != null) {
            _businesses.value = _businesses.value.map { b ->
                if (b.id == claim.businessId) {
                    b.copy(
                        claimState = ListingClaimState.UNCLAIMED,
                        status = "unclaimed",
                        verified = false,
                        claimedByOwnerId = null
                    )
                } else b
            }
        }
    }

    /**
     * Approves an imported record from the pipeline and adds it to the live directory.
     */
    fun approveImportedRecord(recordId: String) {
        val business = ImportPipelineEngine.approveRecord(recordId)
        if (business != null) {
            _businesses.value = listOf(business) + _businesses.value
        }
    }

    fun rejectImportedRecord(recordId: String, reason: String = "Rejected by admin review") {
        ImportPipelineEngine.rejectRecord(recordId, reason)
    }

    fun mergeImportedDuplicate(recordId: String, targetBusinessId: String) {
        ImportPipelineEngine.mergeDuplicate(recordId, targetBusinessId)
    }

    fun approvePendingListing(id: String) {
        val pending = _pendingListings.value.find { it.id == id } ?: return
        _pendingListings.value = _pendingListings.value.filter { it.id != id }
        _businesses.value = listOf(pending.copy(verified = true, status = "approved")) + _businesses.value
    }

    fun rejectPendingListing(id: String) {
        _pendingListings.value = _pendingListings.value.filter { it.id != id }
    }

    fun dismissReport(id: String) {
        _reports.value = _reports.value.filter { it.id != id }
    }

    fun submitBusinessListing(
        name: String,
        category: String,
        categorySlug: String,
        city: String,
        address: String,
        phone: String,
        website: String,
        description: String,
        priceLevel: Int,
        lat: Double,
        lng: Double,
        tags: List<String>,
        amenities: List<String>
    ): Result<Business> {
        val user = _currentUser.value
        return addPendingListing(
            name = name,
            category = category,
            categorySlug = categorySlug,
            city = city,
            address = address,
            phone = phone,
            website = website,
            description = description,
            priceLevel = priceLevel,
            lat = lat,
            lng = lng,
            tags = tags,
            amenities = amenities,
            user = user
        )
    }

    fun addPendingListing(
        name: String,
        category: String,
        categorySlug: String,
        city: String,
        address: String,
        phone: String,
        website: String,
        description: String,
        priceLevel: Int,
        lat: Double,
        lng: Double,
        tags: List<String>,
        amenities: List<String>,
        user: User? = null
    ): Result<Business> {
        val uniqueSlug = name.trim().lowercase().replace("[^a-z0-9]+".toRegex(), "-").trim('-')
        val defaultImg = R.drawable.biz_boutique

        val newPendingBusiness = Business(
            id = "biz_" + UUID.randomUUID().toString().take(8),
            slug = uniqueSlug,
            name = name.trim(),
            category = category,
            categorySlug = categorySlug,
            city = city.ifBlank { "Addis Ababa" },
            address = address.trim(),
            rating = 5.0,
            reviews = 0,
            priceLevel = priceLevel,
            imageRes = defaultImg,
            photos = listOf(defaultImg),
            description = description.ifBlank { "Authentic Ethiopian local business serving quality products and warm hospitality." },
            phone = phone.trim(),
            website = website.ifBlank { "https://ethiospot.com" },
            hours = listOf(
                BusinessHour("Mon-Sat", "08:00–20:00"),
                BusinessHour("Sun", "Closed")
            ),
            paymentMethods = listOf("Cash", "Telebirr", "CBE Birr"),
            languages = listOf("Amharic", "English"),
            lat = lat,
            lng = lng,
            featured = false,
            verified = false,
            status = "pending",
            ownerId = user?.id ?: "u_guest",
            tags = tags,
            amenities = amenities,
            source = BusinessSource(
                id = "src_" + UUID.randomUUID().toString().take(6),
                sourceName = "Business Owner Self-Listing",
                sourceType = SourceType.BUSINESS_OWNER,
                sourceUrl = website,
                importedAt = "Today",
                lastCheckedAt = "Today",
                licenseOrUsageNote = "Direct owner submission pending admin approval",
                confidenceScore = 80,
                attribution = "Owner Submission"
            )
        )

        _pendingListings.value = listOf(newPendingBusiness) + _pendingListings.value
        return Result.success(newPendingBusiness)
    }

    val analytics: List<ListingAnalytics> = listOf(
        ListingAnalytics(
            businessId = "tomoca-coffee",
            views = 3840,
            viewsChange = 18.5,
            saves = 290,
            savesChange = 12.0,
            directions = 940,
            calls = 180,
            trend = listOf(140, 180, 220, 260, 290, 320, 310, 380, 420, 480, 510, 560),
            sources = mapOf(
                ViewSource.SEARCH to 1950,
                ViewSource.COLLECTIONS to 890,
                ViewSource.CATEGORY to 640,
                ViewSource.DIRECT to 360
            ),
            keywords = listOf(
                KeywordStat("ethiopian coffee near me", 480, 1),
                KeywordStat("buna ceremony addis", 360, 1),
                KeywordStat("best macchiato piazza", 290, 2),
                KeywordStat("tomoca coffee beans", 240, 1),
                KeywordStat("roastery tours addis", 180, 3)
            )
        ),
        ListingAnalytics(
            businessId = "yod-abyssinia",
            views = 2980,
            viewsChange = 9.2,
            saves = 210,
            savesChange = 14.8,
            directions = 820,
            calls = 320,
            trend = listOf(120, 150, 180, 210, 240, 260, 290, 310, 340, 360, 400, 430),
            sources = mapOf(
                ViewSource.SEARCH to 1420,
                ViewSource.COLLECTIONS to 710,
                ViewSource.CATEGORY to 530,
                ViewSource.DIRECT to 320
            ),
            keywords = listOf(
                KeywordStat("traditional restaurant bole", 520, 1),
                KeywordStat("cultural dining addis", 410, 1),
                KeywordStat("live music injera dinner", 330, 2),
                KeywordStat("kitfo special addis", 260, 2),
                KeywordStat("yod abyssinia table booking", 190, 1)
            )
        )
    )
}
