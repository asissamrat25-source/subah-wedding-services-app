package com.example.data

import com.example.R

/**
 * Rich realistic Indian & Bihar-first sample data so the full Customer, Vendor, and Admin flows
 * work end-to-end immediately out of the box.
 *
 * BACKEND_HOOK: Replace these seed lists with Firestore `.snapshots()` or Supabase Realtime queries.
 */
object SampleMarketplaceData {

    // All 27 requested Indian wedding service categories + Admin can add more dynamically
    val initialCategories: List<ServiceCategory> = listOf(
        ServiceCategory("jaimala", "जयमाल स्टेज", "Jaimala Stage", "stage", CommissionType.PERCENTAGE, 20),
        ServiceCategory("tilak", "तिलक मंडप", "Tilak Mandap", "mandap", CommissionType.PERCENTAGE, 20),
        ServiceCategory("halwai", "हलवाई / खाना बनाने वाले", "Halwai / Chef", "food", CommissionType.PERCENTAGE, 15),
        ServiceCategory("catering", "कैटरिंग", "Catering", "catering", CommissionType.PERCENTAGE, 18),
        ServiceCategory("tent", "टेंट-शामियाना", "Tent & Shamiyana", "tent", CommissionType.PERCENTAGE, 20),
        ServiceCategory("decor", "डेकोरेशन / फूल सजावट", "Floral & Decor", "flower", CommissionType.PERCENTAGE, 22),
        ServiceCategory("lighting", "लाइटिंग", "Lighting", "light", CommissionType.PERCENTAGE, 20),
        ServiceCategory("dj", "DJ / साउंड सिस्टम", "DJ & Sound", "music", CommissionType.FIXED, 2000),
        ServiceCategory("band", "बैंड-बाजा", "Band Baja", "band", CommissionType.PERCENTAGE, 20),
        ServiceCategory("ghodi", "घोड़ी / बग्गी / हाथी", "Ghodi / Baggi / Elephant", "horse", CommissionType.FIXED, 1500),
        ServiceCategory("photo", "फोटोग्राफर", "Photographer", "camera", CommissionType.PERCENTAGE, 18),
        ServiceCategory("video", "वीडियोग्राफर / ड्रोन", "Videographer & Drone", "video", CommissionType.PERCENTAGE, 18),
        ServiceCategory("mehndi", "मेहंदी आर्टिस्ट", "Mehndi Artist", "mehndi", CommissionType.FIXED, 1000),
        ServiceCategory("makeup", "ब्यूटीशियन / मेकअप", "Bridal Makeup", "makeup", CommissionType.PERCENTAGE, 20),
        ServiceCategory("pandit", "पंडित जी / पुरोहित", "Pandit Ji / Purohit", "pandit", CommissionType.FIXED, 1100),
        ServiceCategory("hall", "मैरिज हॉल / लॉन / धर्मशाला", "Marriage Hall & Lawn", "hall", CommissionType.PERCENTAGE, 12),
        ServiceCategory("car", "कार / गाड़ी किराया", "Wedding Car Rental", "car", CommissionType.PERCENTAGE, 15),
        ServiceCategory("bus", "बारात ट्रांसपोर्ट (बस)", "Baraat Bus Transport", "bus", CommissionType.PERCENTAGE, 12),
        ServiceCategory("nai", "नाई-ठाकुर / कहार सेवा", "Nai-Thakur / Kahar", "service", CommissionType.FIXED, 500),
        ServiceCategory("utensils", "बर्तन-कुर्सी-टेबल किराया", "Utensils, Chair & Table", "chair", CommissionType.PERCENTAGE, 15),
        ServiceCategory("fireworks", "आतिशबाज़ी", "Fireworks / Atishbazi", "fireworks", CommissionType.PERCENTAGE, 20),
        ServiceCategory("cards", "कार्ड प्रिंटिंग", "Card Printing", "card", CommissionType.PERCENTAGE, 15),
        ServiceCategory("attire", "दूल्हा-दुल्हन कपड़े व ज्वेलरी", "Bridal/Groom Wear & Jewelry", "attire", CommissionType.PERCENTAGE, 18),
        ServiceCategory("orchestra", "नाच-गाना / आर्केस्ट्रा", "Orchestra & Dance", "orchestra", CommissionType.PERCENTAGE, 20),
        ServiceCategory("anchor", "एंकर / MC", "Anchor / MC", "mic", CommissionType.FIXED, 2000),
        ServiceCategory("security", "सिक्योरिटी गार्ड", "Security Guard", "security", CommissionType.PERCENTAGE, 15),
        ServiceCategory("waiters", "वेटर / स्टाफ", "Waiters & Staff", "staff", CommissionType.PERCENTAGE, 15)
    )

    val initialVendors: List<Vendor> = listOf(
        Vendor(
            id = "v_1",
            businessNameHi = "रॉयल पाटलिपुत्र जयमाल एवं मंडप",
            businessNameEn = "Royal Pataliputra Jaimala & Mandap",
            ownerName = "राजेश कुमार सिंह",
            categoryId = "jaimala",
            phone = "9835011223",
            whatsapp = "919835011223",
            state = "Bihar",
            district = "Patna",
            block = "Patna Sadar",
            village = "Kankarbagh",
            serviceAreas = listOf("Patna Sadar", "Danapur", "Phulwari Sharif", "Hajipur"),
            experienceYears = 12,
            aadhaarLast4 = "4821",
            kycStatus = KycStatus.VERIFIED,
            isApproved = true,
            isVerifiedBadge = true,
            isTopRated = true,
            rating = 4.9,
            reviewCount = 148,
            basePrice = 10000,
            packages = listOf(
                VendorPackage(
                    "pkg_1a", "सिल्वर जयमाल स्टेज", "Silver Jaimala Stage", 10000,
                    listOf("16x10 फीट स्टेज", "गेंदा व गुलाब सजावट", "LED वार्म लाइटिंग", "रॉयल सोफा सेट"),
                    listOf("16x10 ft Stage", "Marigold & Rose Decor", "LED Warm Lighting", "Royal Sofa Set")
                ),
                VendorPackage(
                    "pkg_1b", "गोल्ड रॉयल जयमाल", "Gold Royal Jaimala", 20000,
                    listOf("24x12 फीट 3D स्टेज", "ताज़ा ऑर्किड व गुलाब", "कोल्ड पायरो एंट्री (6 पीस)", "फॉग मशीन + झूमर"),
                    listOf("24x12 ft 3D Stage", "Fresh Orchid & Roses", "Cold Pyro Entry (6 pcs)", "Fog Machine + Chandelier")
                ),
                VendorPackage(
                    "pkg_1c", "महाराजा पैलेस थीम", "Maharaja Palace Theme", 35000,
                    listOf("32x16 फीट पैलेस सेटअप", "रिवॉल्विंग स्टेज", "ड्रोन फ्लावर शावर", "VIP रेड कार्पेट एंट्री"),
                    listOf("32x16 ft Palace Setup", "Revolving Stage", "Floral Shower", "VIP Red Carpet Entry")
                )
            ),
            coverDrawable = R.drawable.img_vendor_stage_1796482050115,
            galleryDrawables = listOf(
                R.drawable.img_vendor_stage_1796482050115,
                R.drawable.img_hero_wedding_1796482053755
            ),
            videoReelTitleHi = "कंकड़बाग शाही जयमाल हाइलाइट (01:45)",
            videoReelTitleEn = "Kankarbagh Royal Jaimala Reel (01:45)",
            busyDates = setOf("2026-12-14", "2027-01-24", "2027-02-18"),
            bioHi = "पटना और आसपास के ज़िलों में 12 वर्षों से भव्य जयमाल स्टेज, तिलक मंडप और राजसी फूल सजावट की विश्वसनीय सेवा।",
            bioEn = "12+ years crafting grand Jaimala stages, Tilak mandaps, and royal floral installations across Patna & nearby districts."
        ),
        Vendor(
            id = "v_2",
            businessNameHi = "माँ अन्नपूर्णा शाही हलवाई व कैटरर्स",
            businessNameEn = "Maa Annapurna Shahi Halwai & Caterers",
            ownerName = "सुनील प्रसाद साहू",
            categoryId = "halwai",
            phone = "9431022334",
            whatsapp = "919431022334",
            state = "Bihar",
            district = "Muzaffarpur",
            block = "Mushahari",
            village = "Mithanpura",
            serviceAreas = listOf("Mushahari", "Kanti", "Sakra", "Kurhani", "Hajipur"),
            experienceYears = 18,
            aadhaarLast4 = "7712",
            kycStatus = KycStatus.VERIFIED,
            isApproved = true,
            isVerifiedBadge = true,
            isTopRated = true,
            rating = 4.8,
            reviewCount = 215,
            basePrice = 18000,
            packages = listOf(
                VendorPackage(
                    "pkg_2a", "देसी घी हलवाई टीम (300 मेहमान)", "Desi Ghee Halwai Team (300 Guests)", 18000,
                    listOf("मुख्य हलवाई + 6 कारीगर", "पारंपरिक भोज व मिठाई", "कड़ाही, भट्ठी व बर्तन व्यवस्था", "स्वच्छता प्रमाणित टीम"),
                    listOf("Head Halwai + 6 Cooks", "Traditional Feast & Sweets", "Kadhai, Stoves & Vessels", "Hygiene Certified Team")
                ),
                VendorPackage(
                    "pkg_2b", "शाही बुफ़े कैटरिंग (500 मेहमान)", "Royal Buffet Catering (500 Guests)", 55000,
                    listOf("लाइव चाट, डोसा व जलेबी काउंटर", "पीतल के शाही बर्तन", "20 यूनिफ़ॉर्म वेटर", "12 प्रकार की मिठाइयाँ"),
                    listOf("Live Chaat, Dosa & Jalebi", "Brass Royal Chafing Dishes", "20 Uniformed Waiters", "12 Traditional Sweets")
                )
            ),
            coverDrawable = R.drawable.img_vendor_catering_1796482049832,
            galleryDrawables = listOf(
                R.drawable.img_vendor_catering_1796482049832,
                R.drawable.img_hero_wedding_1796482053755
            ),
            videoReelTitleHi = "लाइव मिठाई व शाही भोज सेटअप वीडियो",
            videoReelTitleEn = "Live Sweets & Royal Feast Setup Video",
            busyDates = setOf("2026-12-18", "2027-02-05"),
            bioHi = "शुद्ध देसी घी से बने पारंपरिक बिहारी व उत्तर भारतीय शादी भोज, लाइव मिठाई काउंटर और वेज/जैन कैटरिंग के विशेषज्ञ।",
            bioEn = "Specialists in pure desi ghee traditional wedding feasts, live sweet counters, and hygienic catering across North Bihar."
        ),
        Vendor(
            id = "v_3",
            businessNameHi = "मिथिला ब्राइडल मेहंदी एवं मेकअप स्टूडियो",
            businessNameEn = "Mithila Bridal Mehndi & Makeup Studio",
            ownerName = "नेहा झा",
            categoryId = "mehndi",
            phone = "9934055667",
            whatsapp = "919934055667",
            state = "Bihar",
            district = "Darbhanga",
            block = "Darbhanga Sadar",
            village = "Laheriasarai",
            serviceAreas = listOf("Darbhanga Sadar", "Bahadurpur", "Keoti", "Madhubani"),
            experienceYears = 8,
            aadhaarLast4 = "9034",
            kycStatus = KycStatus.VERIFIED,
            isApproved = true,
            isVerifiedBadge = true,
            isTopRated = true,
            rating = 4.9,
            reviewCount = 96,
            basePrice = 5100,
            packages = listOf(
                VendorPackage(
                    "pkg_3a", "दुल्हन राजस्थानी मेहंदी", "Bridal Rajasthani Mehndi", 5100,
                    listOf("फुल हैंड व पैर मेहंदी", "ऑर्गेनिक सोजत हिना", "दूल्हा-दुल्हन पोर्ट्रेट डिज़ाइन"),
                    listOf("Full Hands & Feet Mehndi", "Organic Sojat Henna", "Bride & Groom Portrait Art")
                ),
                VendorPackage(
                    "pkg_3b", "ब्राइडल मेहंदी + परिवार पैक", "Bridal Mehndi + Family Pack", 11000,
                    listOf("दुल्हन फुल ब्राइडल मेहंदी", "10 परिवार सदस्यों की मेहंदी", "डार्क स्टेन एसेंशियल ऑयल"),
                    listOf("Full Bridal Mehndi", "10 Family Members Mehndi", "Dark Stain Essential Oil")
                )
            ),
            coverDrawable = R.drawable.img_vendor_mehndi_1796482049579,
            galleryDrawables = listOf(
                R.drawable.img_vendor_mehndi_1796482049579,
                R.drawable.img_vendor_stage_1796482050115
            ),
            videoReelTitleHi = "दुल्हन ब्राइडल मेहंदी टाइम-लैप्स",
            videoReelTitleEn = "Bridal Mehndi Time-Lapse Reel",
            busyDates = setOf("2026-12-14", "2027-02-22"),
            bioHi = "दरभंगा और मधुबनी में ऑर्गेनिक सोजत हिना से बारीक मारवाड़ी, मधुबनी और पोर्ट्रेट ब्राइडल मेहंदी सेवा।",
            bioEn = "Intricate Marwari, Mithila, and portrait bridal mehndi using 100% organic Sojat henna across Darbhanga & Madhubani."
        ),
        Vendor(
            id = "v_4",
            businessNameHi = "मगध महाकाल टेंट, लाइटिंग व तिलक मंडप",
            businessNameEn = "Magadh Mahakal Tent, Lighting & Tilak Mandap",
            ownerName = "अमित यादव",
            categoryId = "tilak",
            phone = "9835299881",
            whatsapp = "919835299881",
            state = "Bihar",
            district = "Gaya",
            block = "Gaya Town",
            village = "AP Colony",
            serviceAreas = listOf("Gaya Town", "Bodh Gaya", "Tekari", "Sherghati"),
            experienceYears = 14,
            aadhaarLast4 = "3345",
            kycStatus = KycStatus.VERIFIED,
            isApproved = true,
            isVerifiedBadge = true,
            isTopRated = false,
            rating = 4.7,
            reviewCount = 82,
            basePrice = 15000,
            packages = listOf(
                VendorPackage(
                    "pkg_4a", "शुभ तिलक मंडप सेटअप", "Shubh Tilak Mandap Setup", 15000,
                    listOf("रॉयल लाल-सुनहरा मंडप", "50 VIP कुर्सियाँ व कालीन", "गेंदा तोरण व कलश सजावट"),
                    listOf("Royal Red-Gold Mandap", "50 VIP Chairs & Carpet", "Marigold Toran & Kalash Decor")
                ),
                VendorPackage(
                    "pkg_4b", "कम्प्लीट टेंट + मंडप + जनरेटर", "Complete Tent + Mandap + Generator", 42000,
                    listOf("वाटरप्रूफ जर्मन हैंगर शामियाना", "200 कुर्सियाँ + राउंड टेबल", "साइलेंट जनरेटर + घर लाइटिंग"),
                    listOf("Waterproof German Hanger", "200 Chairs + Round Tables", "Silent Generator + Home Lighting")
                )
            ),
            coverDrawable = R.drawable.img_hero_wedding_1796482053755,
            galleryDrawables = listOf(
                R.drawable.img_hero_wedding_1796482053755,
                R.drawable.img_vendor_stage_1796482050115
            ),
            videoReelTitleHi = "गया वाटरप्रूफ पंडाल व तिलक मंडप टूर",
            videoReelTitleEn = "Gaya Waterproof Pandal & Tilak Tour",
            busyDates = setOf("2027-01-29"),
            bioHi = "गया व बोधगया में तिलक मंडप, वाटरप्रूफ टेंट, शामियाना और पूरी शादी लाइटिंग के लिए भरोसेमंद नाम।",
            bioEn = "Trusted for Tilak mandaps, waterproof shamiyana tents, and complete wedding illumination in Gaya & Bodh Gaya."
        ),
        Vendor(
            id = "v_5",
            businessNameHi = "त्रिनेत्र ड्रोन सिनेमैटिक फ़ोटोग्राफ़ी",
            businessNameEn = "Trinetra Drone Cinematic Photography",
            ownerName = "विकास कुमार गुप्ता",
            categoryId = "photo",
            phone = "9709112244",
            whatsapp = "919709112244",
            state = "Bihar",
            district = "Bhagalpur",
            block = "Jagdishpur",
            village = "Tilkamanjhi",
            serviceAreas = listOf("Jagdishpur", "Nathnagar", "Kahalgaon", "Naugachhia", "Patna Sadar"),
            experienceYears = 9,
            aadhaarLast4 = "6190",
            kycStatus = KycStatus.VERIFIED,
            isApproved = true,
            isVerifiedBadge = true,
            isTopRated = true,
            rating = 4.9,
            reviewCount = 131,
            basePrice = 22000,
            packages = listOf(
                VendorPackage(
                    "pkg_5a", "शादी फ़ोटो + ट्रेडिशनल वीडियो", "Wedding Photo + Traditional Video", 22000,
                    listOf("40 शीट करिज़्मा एल्बम", "4K वीडियो कवरेज", "हल्दी, तिलक व शादी कवर"),
                    listOf("40-Sheet Karizma Album", "4K Video Coverage", "Haldi, Tilak & Wedding")
                ),
                VendorPackage(
                    "pkg_5b", "सिनेमैटिक + ड्रोन + प्री-वेडिंग", "Cinematic + Drone + Pre-Wedding", 48000,
                    listOf("2 कैंडिड फ़ोटोग्राफ़र + ड्रोन", "सिनेमैटिक वेडिंग टीज़र", "रॉयल 60 शीट एल्बम + LED वॉल"),
                    listOf("2 Candid Shooters + Drone", "Cinematic Wedding Teaser", "60-Sheet Royal Album + LED Wall")
                )
            ),
            coverDrawable = R.drawable.img_hero_wedding_1796482053755,
            galleryDrawables = listOf(
                R.drawable.img_hero_wedding_1796482053755,
                R.drawable.img_vendor_mehndi_1796482049579
            ),
            videoReelTitleHi = "4K ड्रोन बारात एवं जयमाल फिल्म",
            videoReelTitleEn = "4K Drone Baraat & Jaimala Film",
            busyDates = setOf("2027-02-18", "2027-02-22"),
            bioHi = "कैंडिड फ़ोटोग्राफ़ी, 4K ड्रोन शूट और यादगार वेडिंग एल्बम पूरे बिहार व झारखंड में।",
            bioEn = "Candid wedding photography, 4K drone coverage, and luxury wedding albums across Bihar & Jharkhand."
        ),
        Vendor(
            id = "v_6",
            businessNameHi = "शहनाई रॉयल बैंड, घोड़ी व DJ रथ",
            businessNameEn = "Shehnai Royal Band, Ghodi & DJ Rath",
            ownerName = "मोहम्मद इरफ़ान",
            categoryId = "dj",
            phone = "9334188990",
            whatsapp = "919334188990",
            state = "Bihar",
            district = "Vaishali",
            block = "Hajipur",
            village = "Gandhi Chowk",
            serviceAreas = listOf("Hajipur", "Mahua", "Lalganj", "Patna Sadar"),
            experienceYears = 15,
            aadhaarLast4 = "2049",
            kycStatus = KycStatus.VERIFIED,
            isApproved = true,
            isVerifiedBadge = true,
            isTopRated = false,
            rating = 4.6,
            reviewCount = 74,
            basePrice = 12000,
            packages = listOf(
                VendorPackage(
                    "pkg_6a", "रॉयल रोड शो DJ व लाइट ट्रस", "Royal Roadshow DJ & Light Truss", 12000,
                    listOf("JBL ड्यूल बेस साउंड", "LED रथ व स्मोक मशीन", "भोजपुरी + बॉलीवुड DJ ऑपरेटर"),
                    listOf("JBL Dual Bass Sound", "LED Rath & Smoke Machine", "Bhojpuri + Bollywood DJ")
                ),
                VendorPackage(
                    "pkg_6b", "फुल बारात कॉम्बो (बैंड + घोड़ी + DJ)", "Full Baraat Combo (Band + Ghodi + DJ)", 28000,
                    listOf("15 सदस्यीय शाही बैंड", "सजी हुई सफेद घोड़ी व बग्गी", "DJ रथ + 10 रोड लाइट छतरी"),
                    listOf("15-Member Royal Band", "Decorated White Ghodi & Baggi", "DJ Rath + 10 Road Lights")
                )
            ),
            coverDrawable = R.drawable.img_vendor_stage_1796482050115,
            galleryDrawables = listOf(R.drawable.img_vendor_stage_1796482050115),
            videoReelTitleHi = "हाजीपुर शाही बारात DJ रथ शो",
            videoReelTitleEn = "Hajipur Royal Baraat DJ Rath Show",
            busyDates = setOf("2026-12-20"),
            bioHi = "बारात को यादगार बनाने के लिए धमाकेदार DJ रथ, शाही बैंड-बाजा, सफ़ेद घोड़ी और विक्टोरिया बग्गी।",
            bioEn = "High-energy DJ Rath, royal brass band, decorated white ghodi, and Victoria baggi for grand baraats."
        ),
        Vendor(
            id = "v_7",
            businessNameHi = "आचार्य पं. रामेश्वर शास्त्री वैदिक विवाह",
            businessNameEn = "Acharya Pt. Rameshwar Shastri Vedic Vivah",
            ownerName = "पं. रामेश्वर शास्त्री",
            categoryId = "pandit",
            phone = "9415233445",
            whatsapp = "919415233445",
            state = "Uttar Pradesh",
            district = "Varanasi",
            block = "Kashi Vidyapeeth",
            village = "Lanka",
            serviceAreas = listOf("Kashi Vidyapeeth", "Pindra", "Chiraigaon", "Patna Sadar", "Sasaram"),
            experienceYears = 22,
            aadhaarLast4 = "8851",
            kycStatus = KycStatus.VERIFIED,
            isApproved = true,
            isVerifiedBadge = true,
            isTopRated = true,
            rating = 5.0,
            reviewCount = 164,
            basePrice = 5500,
            packages = listOf(
                VendorPackage(
                    "pkg_7a", "सम्पूर्ण वैदिक विवाह अनुष्ठान", "Complete Vedic Wedding Rituals", 5500,
                    listOf("शुभ मुहूर्त पंचांग मिलान", "तिलक, मटकोर व सप्तपदी", "सम्पूर्ण पूजन सामग्री सूची"),
                    listOf("Shubh Muhurat Matching", "Tilak, Matkor & Saptapadi", "Complete Puja Samagri List")
                ),
                VendorPackage(
                    "pkg_7b", "विवाह + सामग्री किट (2 पंडित जी)", "Wedding + Puja Kit (2 Pandits)", 11500,
                    listOf("मुख्य आचार्य + सहायक पंडित", "शुद्ध हवन व कलश सामग्री", "गृह प्रवेश व सत्यनारायण कथा"),
                    listOf("Chief Acharya + Assistant", "Pure Havan & Kalash Kit", "Griha Pravesh & Katha")
                )
            ),
            coverDrawable = R.drawable.img_vendor_stage_1796482050115,
            galleryDrawables = listOf(R.drawable.img_vendor_stage_1796482050115),
            videoReelTitleHi = "काशी वैदिक मंत्रोच्चार झलक",
            videoReelTitleEn = "Kashi Vedic Mantra Chanting Preview",
            busyDates = setOf("2027-01-24"),
            bioHi = "काशी विद्वत परंपरा के अनुसार शुद्ध वैदिक विवाह, तिलक, सगाई एवं शुभ मुहूर्त परामर्श।",
            bioEn = "Authentic Kashi Vedic wedding rituals, Tilak, engagement ceremonies, and Shubh Muhurat consultation."
        ),
        Vendor(
            id = "v_8",
            businessNameHi = "जयपुर हेरिटेज मैरिज लॉन एवं रिज़ॉर्ट",
            businessNameEn = "Jaipur Heritage Marriage Lawn & Resort",
            ownerName = "महेंद्र सिंह राठौड़",
            categoryId = "hall",
            phone = "9829077661",
            whatsapp = "919829077661",
            state = "Rajasthan",
            district = "Jaipur",
            block = "Sanganer",
            village = "Malviya Nagar",
            serviceAreas = listOf("Sanganer", "Amber", "Jaipur"),
            experienceYears = 11,
            aadhaarLast4 = "5520",
            kycStatus = KycStatus.PENDING,
            isApproved = false, // Pending admin approval so Admin can test Approve & Verify KYC!
            isVerifiedBadge = false,
            isTopRated = false,
            rating = 4.7,
            reviewCount = 42,
            basePrice = 65000,
            packages = listOf(
                VendorPackage(
                    "pkg_8a", "रॉयल गार्डन लॉन (1000 क्षमता)", "Royal Garden Lawn (1000 Capacity)", 65000,
                    listOf("25,000 वर्ग फुट लॉन", "8 AC गेस्ट रूम", "पार्किंग व बैकअप जनरेटर"),
                    listOf("25,000 sq.ft Lawn", "8 AC Guest Rooms", "Parking & Backup Generator")
                )
            ),
            coverDrawable = R.drawable.img_hero_wedding_1796482053755,
            galleryDrawables = listOf(R.drawable.img_hero_wedding_1796482053755),
            videoReelTitleHi = "हेरिटेज गार्डन नाइट व्यू",
            videoReelTitleEn = "Heritage Garden Night View",
            busyDates = emptySet(),
            bioHi = "जयपुर में शाही डेस्टिनेशन वेडिंग और ग्रैंड रिसेप्शन के लिए भव्य मैरिज गार्डन एवं AC बैंक्वेट।",
            bioEn = "Grand heritage marriage garden & AC banquet hall in Jaipur for royal weddings and receptions."
        )
    )

    val initialBookings: List<Booking> = listOf(
        Booking(
            id = "SV-2026-101",
            customerName = "अमित कुमार",
            customerPhone = "9835100200",
            vendorId = "v_1",
            vendorNameHi = "रॉयल पाटलिपुत्र जयमाल एवं मंडप",
            vendorNameEn = "Royal Pataliputra Jaimala & Mandap",
            categoryId = "jaimala",
            packageName = "गोल्ड रॉयल जयमाल / Gold Royal Jaimala",
            eventDate = "2027-02-18",
            state = "Bihar",
            district = "Patna",
            block = "Danapur",
            village = "Saguna More",
            totalAmount = 20000,
            couponCode = "BIHAR500",
            couponDiscount = 500,
            finalAmount = 19500,
            commissionType = CommissionType.PERCENTAGE,
            commissionValue = 20,
            adminCommissionAmount = 3900,
            vendorPayoutAmount = 15600,
            advancePaid = 5000,
            paymentMethod = "UPI (Escrow Safe)",
            escrowStatus = EscrowStatus.HELD_SAFE,
            vendorPayoutCompleted = false,
            status = BookingStatus.CONFIRMED,
            createdAt = "04 Dec 2026",
            notes = "शाम 6 बजे से पहले स्टेज तैयार चाहिए।"
        ),
        Booking(
            id = "SV-2026-102",
            customerName = "पूजा देवी",
            customerPhone = "9122334455",
            vendorId = "v_2",
            vendorNameHi = "माँ अन्नपूर्णा शाही हलवाई व कैटरर्स",
            vendorNameEn = "Maa Annapurna Shahi Halwai & Caterers",
            categoryId = "halwai",
            packageName = "देसी घी हलवाई टीम (300 मेहमान)",
            eventDate = "2027-02-22",
            state = "Bihar",
            district = "Muzaffarpur",
            block = "Kanti",
            village = "Kanti Bazar",
            totalAmount = 18000,
            couponDiscount = 0,
            finalAmount = 18000,
            commissionType = CommissionType.PERCENTAGE,
            commissionValue = 15,
            adminCommissionAmount = 2700,
            vendorPayoutAmount = 15300,
            advancePaid = 0,
            paymentMethod = "Pending",
            escrowStatus = EscrowStatus.UNPAID,
            status = BookingStatus.REQUESTED, // Ready for Admin to review & assign to vendor!
            createdAt = "05 Dec 2026",
            notes = "बिना लहसुन-प्याज का अलग काउंटर भी चाहिए।"
        ),
        Booking(
            id = "SV-2026-103",
            customerName = "संतोष झा",
            customerPhone = "9934111888",
            vendorId = "v_1",
            vendorNameHi = "रॉयल पाटलिपुत्र जयमाल एवं मंडप",
            vendorNameEn = "Royal Pataliputra Jaimala & Mandap",
            categoryId = "jaimala",
            packageName = "सिल्वर जयमाल स्टेज / Silver Jaimala Stage",
            eventDate = "2027-01-24",
            state = "Bihar",
            district = "Patna",
            block = "Phulwari Sharif",
            village = "Anisabad",
            totalAmount = 10000,
            couponDiscount = 0,
            finalAmount = 10000,
            commissionType = CommissionType.PERCENTAGE,
            commissionValue = 20,
            adminCommissionAmount = 2000,
            vendorPayoutAmount = 8000,
            advancePaid = 0,
            paymentMethod = "Pending",
            escrowStatus = EscrowStatus.UNPAID,
            status = BookingStatus.SENT_TO_VENDOR, // Ready for Vendor to Accept/Reject!
            createdAt = "05 Dec 2026",
            notes = "गेंदा और लाल गुलाब की ताज़ा सजावट।"
        ),
        Booking(
            id = "SV-2026-104",
            customerName = "रवि रंजन",
            customerPhone = "9431099776",
            vendorId = "v_3",
            vendorNameHi = "मिथिला ब्राइडल मेहंदी एवं मेकअप स्टूडियो",
            vendorNameEn = "Mithila Bridal Mehndi & Makeup Studio",
            categoryId = "mehndi",
            packageName = "ब्राइडल मेहंदी + परिवार पैक",
            eventDate = "2026-11-28",
            state = "Bihar",
            district = "Darbhanga",
            block = "Bahadurpur",
            village = "Ekmi Ghat",
            totalAmount = 11000,
            couponDiscount = 0,
            finalAmount = 11000,
            commissionType = CommissionType.FIXED,
            commissionValue = 1000,
            adminCommissionAmount = 1000,
            vendorPayoutAmount = 10000,
            advancePaid = 11000,
            paymentMethod = "UPI",
            escrowStatus = EscrowStatus.RELEASED_TO_VENDOR,
            vendorPayoutCompleted = true,
            status = BookingStatus.COMPLETED, // Ready for Customer to leave a review!
            createdAt = "20 Nov 2026",
            notes = "समय पर पहुँचने के लिए धन्यवाद।"
        )
    )

    val initialReviews: List<VendorReview> = listOf(
        VendorReview("r_1", "v_1", "मनीष सिन्हा (पटना)", 5, "जयमाल स्टेज बिल्कुल शाही महल जैसा लगा। मेहमान बहुत खुश हुए!", "28 Nov 2026"),
        VendorReview("r_2", "v_1", "अंकिता सिंह (दानापुर)", 5, "समय पर काम पूरा किया और फूल बिल्कुल ताज़ा थे।", "19 Nov 2026"),
        VendorReview("r_3", "v_2", "प्रमोद ठाकुर (मुजफ्फरपुर)", 5, "शुद्ध देसी घी का स्वाद! गुलाब जामुन और पनीर की सबने तारीफ की।", "22 Nov 2026"),
        VendorReview("r_4", "v_3", "स्वाति मिश्रा (दरभंगा)", 5, "मेहंदी का रंग बहुत गहरा चढ़ा और डिज़ाइन बेहद बारीक था।", "25 Nov 2026"),
        VendorReview("r_5", "v_5", "दीपक वर्मा (भागलपुर)", 5, "ड्रोन वीडियो और एल्बम क्वालिटी लाजवाब है।", "30 Nov 2026")
    )

    val initialCoupons: List<Coupon> = listOf(
        Coupon("SHADI10", "शादी सीज़न 10% छूट", "Wedding Season 10% Off", 10, 3000, true),
        Coupon("BIHAR500", "बिहार स्पेशल ₹500 छूट", "Bihar Special Flat ₹500 Off", 5, 500, true),
        Coupon("ROYAL15", "पैकेज बुकिंग पर 15% बचत", "15% Off on Combo Package", 15, 5000, true)
    )

    val initialBanners: List<PromoBanner> = listOf(
        PromoBanner(
            "b_1",
            "बिहार व पूरे भारत के वेरिफ़ाइड शादी वेंडर",
            "Verified Wedding Vendors Across Bihar & India",
            "जयमाल, हलवाई, टेंट, DJ व फोटोग्राफी — सेफ़ एस्क्रो पेमेंट के साथ",
            "Jaimala, Halwai, Tent, DJ & Photo — Protected by Safe Escrow",
            "शाही ऑफर: SHADI10",
            "ROYAL OFFER: SHADI10"
        ),
        PromoBanner(
            "b_2",
            "एक साथ कॉम्बो पैकेज बुक करें और 15% बचाएँ",
            "Book Multi-Service Combo & Save 15%",
            "स्टेज + हलवाई + फ़ोटोग्राफ़र एक ही बुकिंग में",
            "Stage + Halwai + Photographer in one checkout",
            "कोड: ROYAL15",
            "CODE: ROYAL15"
        )
    )

    val initialComplaints: List<Complaint> = listOf(
        Complaint(
            id = "CMP-401",
            raisedByName = "अमित कुमार",
            raisedByPhone = "9835100200",
            bookingId = "SV-2026-101",
            subject = "एक्स्ट्रा फ्लावर डेकोरेशन जोड़ना है",
            description = "कृपया स्टेज के साथ एंट्री गेट पर भी ताज़े गेंदे के फूल जुड़वा दें।",
            isResolved = false,
            adminReply = "",
            createdAt = "04 Dec 2026"
        )
    )

    val initialChats: List<ChatMessage> = listOf(
        ChatMessage("c_1", "v_1", true, "आप", "नमस्ते! क्या 22 फरवरी को गोल्ड जयमाल स्टेज उपलब्ध है?", "10:15 AM"),
        ChatMessage("c_2", "v_1", false, "रॉयल पाटलिपुत्र जयमाल", "जी नमस्ते! 22 फरवरी को स्लॉट खाली है। आप ऐप से बुकिंग रिक्वेस्ट भेज दें, एडमिन कन्फ़र्म करते ही हम लॉक कर देंगे।", "10:18 AM")
    )

    val initialNotifications: List<AppNotification> = listOf(
        AppNotification(
            "n_1", UserRole.CUSTOMER,
            "बुकिंग कन्फ़र्म्ड (SV-2026-101)", "Booking Confirmed (SV-2026-101)",
            "₹5,000 एडवांस सुरक्षित एस्क्रो में जमा। WhatsApp पर रसीद भेजी गई।",
            "₹5,000 advance held safely in Escrow. Receipt sent via WhatsApp.",
            "10m ago"
        ),
        AppNotification(
            "n_2", UserRole.VENDOR,
            "नया ऑर्डर आया (पटना / फुलवारी शरीफ)", "New Order Received (Patna / Phulwari Sharif)",
            "संतोष झा की ₹10,000 जयमाल बुकिंग एडमिन ने आपको भेजी है। कृपया स्वीकार करें।",
            "Admin assigned ₹10,000 Jaimala booking from Santosh Jha. Please accept.",
            "25m ago"
        ),
        AppNotification(
            "n_3", UserRole.ADMIN,
            "नई बुकिंग व वेंडर KYC लंबित", "New Booking & Vendor KYC Pending",
            "मुजफ्फरपुर (कांटी) से हलवाई की नई रिक्वेस्ट और जयपुर लॉन का KYC वेरिफ़िकेशन बाकी है।",
            "New Halwai request from Muzaffarpur (Kanti) & Jaipur Lawn KYC pending.",
            "1h ago"
        )
    )

    val initialChecklist: List<ChecklistItem> = listOf(
        ChecklistItem("ck_1", "शुभ विवाह मुहूर्त व तारीख पक्की करें", "Finalize Shubh Vivah Muhurat & Date", "3 महीने पहले", "3 Months Before", true),
        ChecklistItem("ck_2", "मैरिज हॉल / लॉन व टेंट बुक करें", "Book Marriage Hall / Lawn & Tent", "3 महीने पहले", "3 Months Before", true),
        ChecklistItem("ck_3", "हलवाई और कैटरिंग मेन्यू तय करें", "Confirm Halwai & Catering Menu", "2 महीने पहले", "2 Months Before", false),
        ChecklistItem("ck_4", "जयमाल स्टेज, तिलक मंडप और फूल सजावट", "Book Jaimala Stage, Tilak Mandap & Decor", "2 महीने पहले", "2 Months Before", false),
        ChecklistItem("ck_5", "फोटोग्राफर, ड्रोन व सिनेमैटिक वीडियो", "Book Photographer, Drone & Video", "2 महीने पहले", "2 Months Before", false),
        ChecklistItem("ck_6", "पंडित जी, नाई-ठाकुर व पूजन सामग्री", "Confirm Pandit Ji, Nai-Thakur & Puja Samagri", "1 महीना पहले", "1 Month Before", false),
        ChecklistItem("ck_7", "DJ, बैंड-बाजा, घोड़ी और बारात बस", "Book DJ, Band Baja, Ghodi & Baraat Bus", "1 महीना पहले", "1 Month Before", false),
        ChecklistItem("ck_8", "डिजिटल निमंत्रण कार्ड और प्रिंटिंग", "Create Digital Invite & Card Printing", "3 सप्ताह पहले", "3 Weeks Before", false),
        ChecklistItem("ck_9", "मेहंदी आर्टिस्ट व ब्राइडल मेकअप ट्रायल", "Book Mehndi Artist & Bridal Makeup", "2 सप्ताह पहले", "2 Weeks Before", false),
        ChecklistItem("ck_10", "वेंडर का एडवांस व फाइनल कन्फ़र्मेशन चेक", "Verify Vendor Advance & Final Arrival Time", "3 दिन पहले", "3 Days Before", false)
    )

    val shubhMuhurats: List<MuhuratDate> = listOf(
        MuhuratDate("14 Dec 2026", "2026-12-14", "सोमवार", "Monday", "मार्गशीर्ष शुक्ल पंचमी", "Margashirsha Shukla Panchami", "शाम 06:45 - रात 11:20", "06:45 PM - 11:20 PM", "अति उत्तम मुहूर्त", "Highly Auspicious"),
        MuhuratDate("18 Jan 2027", "2027-01-18", "सोमवार", "Monday", "पौष शुक्ल दशमी", "Pausha Shukla Dashami", "शाम 07:10 - रात 12:05", "07:10 PM - 12:05 AM", "सर्वार्थ सिद्धि योग", "Sarvartha Siddhi Yog"),
        MuhuratDate("24 Jan 2027", "2027-01-24", "रविवार", "Sunday", "माघ कृष्ण द्वितीया", "Magha Krishna Dwitiya", "रात 08:00 - प्रातः 02:15", "08:00 PM - 02:15 AM", "अति उत्तम मुहूर्त", "Highly Auspicious"),
        MuhuratDate("05 Feb 2027", "2027-02-05", "शुक्रवार", "Friday", "माघ कृष्ण चतुर्दशी", "Magha Krishna Chaturdashi", "शाम 06:30 - रात 11:45", "06:30 PM - 11:45 PM", "शुभ लग्न", "Auspicious Lagn"),
        MuhuratDate("18 Feb 2027", "2027-02-18", "गुरुवार", "Thursday", "माघ शुक्ल द्वादशी", "Magha Shukla Dwadashi", "शाम 07:25 - रात 01:30", "07:25 PM - 01:30 AM", "महाशुभ विवाह मुहूर्त", "Grand Vivah Muhurat"),
        MuhuratDate("22 Feb 2027", "2027-02-22", "सोमवार", "Monday", "फाल्गुन कृष्ण प्रतिपदा", "Phalguna Krishna Pratipada", "रात 07:45 - प्रातः 01:55", "07:45 PM - 01:55 AM", "अति उत्तम मुहूर्त", "Highly Auspicious"),
        MuhuratDate("04 Mar 2027", "2027-03-04", "गुरुवार", "Thursday", "फाल्गुन कृष्ण एकादशी", "Phalguna Krishna Ekadashi", "शाम 06:50 - रात 11:50", "06:50 PM - 11:50 PM", "शुभ अमृत योग", "Shubh Amrit Yog"),
        MuhuratDate("19 Apr 2027", "2027-04-19", "सोमवार", "Monday", "चैत्र शुक्ल त्रयोदशी", "Chaitra Shukla Trayodashi", "रात 08:15 - प्रातः 02:40", "08:15 PM - 02:40 AM", "अक्षय शुभ लग्न", "Akshaya Shubh Lagn")
    )

    val initialBudget: List<BudgetEntry> = listOf(
        BudgetEntry("bg_1", "जयमाल स्टेज व तिलक मंडप", "Jaimala Stage & Tilak Mandap", 35000, 19500),
        BudgetEntry("bg_2", "हलवाई व कैटरिंग भोज", "Halwai & Catering Feast", 85000, 18000),
        BudgetEntry("bg_3", "टेंट, लाइटिंग व मैरिज लॉन", "Tent, Lighting & Marriage Lawn", 75000, 0),
        BudgetEntry("bg_4", "फ़ोटोग्राफ़ी व ड्रोन वीडियो", "Photography & Drone Video", 45000, 0),
        BudgetEntry("bg_5", "DJ, बैंड-बाजा व घोड़ी", "DJ, Band Baja & Ghodi", 28000, 0),
        BudgetEntry("bg_6", "मेहंदी, मेकअप व कपड़े", "Mehndi, Makeup & Attire", 40000, 11000)
    )
}
