package com.example.data

object VendorRepository {
    val vendors = listOf(
        Vendor(
            id = "v_venue_1",
            name = "The Grand Palace Ballroom & Gardens",
            category = "Venue",
            city = "Bengaluru",
            rating = 4.8f,
            reviewCount = 312,
            startingPrice = 250000.0,
            kycVerified = true,
            imageResUrl = "https://images.unsplash.com/photo-1519167758481-83f550bb49b3?auto=format&fit=crop&q=80&w=400",
            about = "A premium luxury palace-style hotel and lawn setup located in Vasanth Nagar, perfect for massive traditional celebrations with up to 1,500 guests.",
            packages = listOf(
                VendorPackage("Imperial Day Hall Rental", 250000.0, "Access to main ballroom for 12 hours", listOf("Full air conditioning", "Stage setup & lighting base", "Valet parking for 200 cars", "Complimentary standard green rooms")),
                VendorPackage("Grand Garden + Royal Ballroom Bundle", 450000.0, "Access to outdoor garden lawn + main hall for 24 hours", listOf("Full venue exclusivity", "Advanced audio-visual package", "Stage setup + luxury seating", "Dedicated banquet supervisor"))
            )
        ),
        Vendor(
            id = "v_venue_2",
            name = "Vembanad Lake Side Heritage Resort",
            category = "Venue",
            city = "Kochi",
            rating = 4.9f,
            reviewCount = 148,
            startingPrice = 180000.0,
            kycVerified = true,
            imageResUrl = "https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&q=80&w=400",
            about = "A scenic lakefront backwater resort in Kochi. Offers beautiful traditional Kerala architecture style hall & outdoor lawns, ideal for memorable family weddings and corporate annual summits.",
            packages = listOf(
                VendorPackage("Traditional Backwater Lawn", 180000.0, "Beautiful lawn space beside Vembanad lake", listOf("Romantic pier entry", "Power backup generator included", "100 Guest visual chairs set", "Green room access")),
                VendorPackage("Vembanad Heritage Hall & Poolside", 300000.0, "AC Hall with high wooden pillars plus resort poolside access", listOf("Traditional wooden mandap support", "Complimentary overnight stay suite", "Valet parking option", "Dedicated catering kitchen area"))
            )
        ),
        Vendor(
            id = "v_cater_1",
            name = "Anantha Traditional Caterers & Sadhya Specialists",
            category = "Catering",
            city = "Kochi",
            rating = 4.9f,
            reviewCount = 280,
            startingPrice = 450.0, // price per plate
            kycVerified = true,
            imageResUrl = "https://images.unsplash.com/photo-1555244162-803834f70033?auto=format&fit=crop&q=80&w=400",
            about = "Bengaluru & Kochi's premier clean catering service specializing in authentic multivariant Sadhyas on plantain leaves and rich traditional South Indian feasts with no artificial additives.",
            packages = listOf(
                VendorPackage("Royal 24-item Sadhya", 450.0, "Traditional plantain leaf lunch including 3 varieties of payasam", listOf("Freshly sourced native ingredients", "Trained servers in traditional attire", "Mineral water bottles", "Post-meal organic digestives")),
                VendorPackage("Fusion Banquet Buffet", 750.0, "Includes live appam & stew counters, North Indian entrees, and contemporary desserts", listOf("Interactive live kitchen counters", "High-grade premium bone china cutlery", "Refreshment welcome drinks", "Tailor-made spice layouts"))
            )
        ),
        Vendor(
            id = "v_cater_2",
            name = "Kanakadasa Traditional Vegetarian Catering",
            category = "Catering",
            city = "Bengaluru",
            rating = 4.7f,
            reviewCount = 194,
            startingPrice = 350.0,
            kycVerified = true,
            imageResUrl = "https://images.unsplash.com/photo-1504674900247-0877df9cc836?auto=format&fit=crop&q=80&w=400",
            about = "A highly respected catering group in Bengaluru serving pure vegetarian Kannada, Tamil, and Telugu Brahmin traditional dishes.",
            packages = listOf(
                VendorPackage("Signature Kalyana Feast", 350.0, "A standard wedding feast highlighting traditional bisibelebath, payasa, and specialized obbattu", listOf("Fresh leaf arrangement", "Standard uniform service", "Biodegradable disposables option")),
                VendorPackage("Premium VIP Karnataka Spread", 550.0, "Extended menu featuring 4 seasonal sweets and live standard filter coffee counters", listOf("Filter coffee counter with expert brewers", "Special brass serving dishes", "Stainless steel layout set"))
            )
        ),
        Vendor(
            id = "v_photo_1",
            name = "Golden Hour Cinematic & Candid Weddings",
            category = "Photography",
            city = "Bengaluru",
            rating = 4.8f,
            reviewCount = 115,
            startingPrice = 85000.0,
            kycVerified = true,
            imageResUrl = "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?auto=format&fit=crop&q=80&w=400",
            about = "An award-winning photography collective specializing in warm-tone candid wedding frames, slow-motion reels, and gorgeous cinematic documentary films across India.",
            packages = listOf(
                VendorPackage("Candid Signature Set", 85000.0, "Coverage of main wedding day rituals by 2 principal photographers", listOf("150 fully processed UHD digital files", "Premium bound leather photo journal book", "Raw images shared via cloud drive")),
                VendorPackage("Ultimate Cinema Package", 150000.0, "2 Days capture with 2 photographers + 2 cinematographers including drone captures", listOf("4-minute UHD cinematic wedding movie", "Full ceremony traditional document edit", "Interactive customized online gallery", "Complimentary pre-wedding shoot session"))
            )
        ),
        Vendor(
            id = "v_decor_1",
            name = "Marigold & Temple Bells Designer Decor",
            category = "Decor",
            city = "Bengaluru",
            rating = 4.8f,
            reviewCount = 92,
            startingPrice = 60000.0,
            kycVerified = true,
            imageResUrl = "https://images.unsplash.com/photo-1511795409834-ef04bbd61622?auto=format&fit=crop&q=80&w=400",
            about = "Specializes in traditional floral setups, eco-friendly banana stem panels, strings of organic jasmine, and royal brass standard oil lamp structures.",
            packages = listOf(
                VendorPackage("Classic Marigold Canopy", 60000.0, "Subtle floral canopy decor with entrance elements", listOf("Genuine local fresh marigolds", "Brass lamps with tea lights", "Clean traditional fabric drapes")),
                VendorPackage("Royal Palace Durbar Stage", 130000.0, "Magnificent royal look stage setup inspired by Mysore Palace themes", listOf("Grand floral arch (roses, jasmine, lilies)", "Custom backlighting panels", "Exquisite sofa seating set"))
            )
        ),
        Vendor(
            id = "v_music_1",
            name = "Swaralayam Carnatic & Fusion Chamber Orchestra",
            category = "Music",
            city = "Kochi",
            rating = 4.9f,
            reviewCount = 67,
            startingPrice = 40000.0,
            kycVerified = true,
            imageResUrl = "https://images.unsplash.com/photo-1511192336575-5a79af67a629?auto=format&fit=crop&q=80&w=400",
            about = "A talented group of classical and fusion musicians playing instrumental violin, flute, and mridangam to provide beautiful background environments for elite traditional celebrations.",
            packages = listOf(
                VendorPackage("Traditional Nadaswaram Duo", 40000.0, "Classical Nadaswaram & Thavil playing for Muhurtham rituals", listOf("4 traditional veteran artists", "Standard sound amplification setup")),
                VendorPackage("Grand Fusion Instrumental Quartet", 75000.0, "Instrumental fusion performance covering light classical, Carnatic, and soft cinema hits", listOf("Premium sound setup including monitors", "Perfect for evening receptions", "3 hours continuous performance"))
            )
        ),
        Vendor(
            id = "v_makeup_1",
            name = "Shanti Bridal Hair & Airbrush Artistry",
            category = "Makeup",
            city = "Bengaluru",
            rating = 4.9f,
            reviewCount = 104,
            startingPrice = 25000.0,
            kycVerified = true,
            imageResUrl = "https://images.unsplash.com/photo-1487412720507-e7ab37603c6f?auto=format&fit=crop&q=80&w=400",
            about = "Professional celebrity makeup artist Shanti offers high-definition and flawless airbrush bridal styling, hair styling, and saree draping services.",
            packages = listOf(
                VendorPackage("Premium HD Saree & Makeup", 25000.0, "Comprehensive bridal package for the main ceremony", listOf("Airbrush makeup application", "Traditional South Indian hair floral set", "Perfect saree draping help")),
                VendorPackage("Royal Sangeet & Wedding Dual Package", 42000.0, "Styling for two separate functions: sangeet party and the core Muhurtham ceremony", listOf("Dual styling profiles", "Saree draping and dress styling help", "Touch-up assistant provided on stage"))
            )
        ),
        Vendor(
            id = "v_priest_1",
            name = "Acharya Narayana Shastri Gurukula Priests",
            category = "Priest",
            city = "Bengaluru",
            rating = 5.0f,
            reviewCount = 78,
            startingPrice = 12000.0,
            kycVerified = true,
            imageResUrl = "https://images.unsplash.com/photo-1609137144813-81b471ac5f73?auto=format&fit=crop&q=80&w=400",
            about = "Vedic scholars from traditional Bengaluru Gurukulas. Highly organized, punctual, and deep experience in conducting Weddings, Grahapravesham (Housewarming), and Ayushya homams with clear narrative translations.",
            packages = listOf(
                VendorPackage("Griha Pravesh Standard Pooja", 12000.0, "Pooja, Milk-boiling, Ganapathy homam, and Vastu pooja", listOf("2 trained Vedic priests", "Detailed listing of puja ingredients beforehand", "Clear explanation of mantra significance")),
                VendorPackage("Vedic Muhurtham Vivah", 25000.0, "Full wedding ceremony guidance including Kanyadaan and Saptapadi", listOf("3 priests lead the ceremony", "Traditional lagna patrika print checklist", "High-clarity portable sound mic set"))
            )
        ),
        Vendor(
            id = "v_trans_1",
            name = "Royal Chariots Luxury Transport",
            category = "Transport",
            city = "Kochi",
            rating = 4.6f,
            reviewCount = 42,
            startingPrice = 15000.0,
            kycVerified = true,
            imageResUrl = "https://images.unsplash.com/photo-1549399542-7e3f8b79c341?auto=format&fit=crop&q=80&w=400",
            about = "Elite transport fleet providing luxury cars (BMW, Audi, Jaguar, vintage Rolls Royce replicas) and spacious premium caravans for guests and bridal entry.",
            packages = listOf(
                VendorPackage("Vintage Bridal Entry Car", 15000.0, "Classic bridal entry car (vintage looks) with a dedicated chauffeur for 4 hours", listOf("Beautiful front grill decorations", "Punctual professional chauffeur in uniform", "Fuel and local toll entries inclusive")),
                VendorPackage("Luxury Convoy Bundle", 35000.0, "Premium SUV for 10 hours plus 2 spacious Traveler mini-buses for guest transport", listOf("Sanitizer & bottled mineral water inside", "Experienced long-route chauffeurs", "200 km allowance coverage"))
            )
        ),
        Vendor(
            id = "v_cloth_1",
            name = "Heritage Kancheepuram Silk House",
            category = "Clothing",
            city = "Bengaluru",
            rating = 4.8f,
            reviewCount = 1012,
            startingPrice = 12000.0,
            kycVerified = true,
            imageResUrl = "https://images.unsplash.com/photo-1610030469668-93535c17b6b3?auto=format&fit=crop&q=80&w=400",
            about = "Legendary silk saree weavers house located in Commercial Street. Authentic gold-zari silks directly from looms. (Non-bookable. Reserve a VIP referral code here for instant benefits).",
            packages = emptyList(),
            isBookable = false,
            referralBonus = "🎫 EventFlow EXCLUSIVE: Generates 15% discount coupon. Tap to redeem and instantly receive 250 loyalty points on showroom purchase verify."
        ),
        Vendor(
            id = "v_jewel_1",
            name = "Bhima Traditional Gold & Diamond Palace",
            category = "Jewellery",
            city = "Kochi",
            rating = 4.9f,
            reviewCount = 1845,
            startingPrice = 30000.0,
            kycVerified = true,
            imageResUrl = "https://images.unsplash.com/photo-1599643478518-a784e5dc4c8f?auto=format&fit=crop&q=80&w=400",
            about = "A brand synonym for purity. Beautiful traditional Kerala bridal neckpieces, Kasumalas, and Bengaluru antique choker temple sets. (Non-bookable. Select to generate a loyalty referral code).",
            packages = emptyList(),
            isBookable = false,
            referralBonus = "👑 VIP Referral Pass: Get a personalized code for zero making charges up to 50g of gold plus 500 loyalty points on verified store visits."
        )
    )

    fun getFilteredVendors(city: String, category: String): List<Vendor> {
        return vendors.filter { vendor ->
            val cityMatch = (city == "All" || vendor.city.equals(city, ignoreCase = true))
            val categoryMatch = (category == "All" || vendor.category.equals(category, ignoreCase = true))
            cityMatch && categoryMatch
        }
    }
}
