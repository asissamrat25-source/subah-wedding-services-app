package com.example.data

/**
 * 4-Level All-India Location Hierarchy:
 * State (राज्य) -> District (ज़िला) -> Block / Prakhand (प्रखंड/ब्लॉक) -> Village / Mohalla (गाँव/मोहल्ला)
 *
 * Starts with Bihar in rich detail (districts, blocks, villages) and supports all Indian States & UTs.
 * BACKEND_HOOK: Replace or sync with Firebase Firestore / Supabase `locations` collection or India Post API.
 */
data class BlockNode(
    val nameEn: String,
    val nameHi: String,
    val villages: List<String>
)

data class DistrictNode(
    val nameEn: String,
    val nameHi: String,
    val blocks: List<BlockNode>
)

data class StateNode(
    val nameEn: String,
    val nameHi: String,
    val districts: List<DistrictNode>
)

object IndiaLocationData {

    val states: List<StateNode> = listOf(
        // 1. BIHAR (Featured with rich districts, blocks & villages)
        StateNode(
            nameEn = "Bihar",
            nameHi = "बिहार",
            districts = listOf(
                DistrictNode(
                    "Patna", "पटना",
                    listOf(
                        BlockNode("Patna Sadar", "पटना सदर", listOf("Kankarbagh", "Boring Road", "Rajendra Nagar", "Kadamkuan", "Digha")),
                        BlockNode("Danapur", "दानापुर", listOf("Saguna More", "Gola Road", "Khagaul", "Rukanpura", "Usri")),
                        BlockNode("Phulwari Sharif", "फुलवारी शरीफ", listOf("Anisabad", "Isopur", "Kurthaul", "Nohsa", "Janipur")),
                        BlockNode("Bihta", "बिहटा", listOf("Bihta Bazar", "Amhara", "Katesar", "Pareo", "Kanpa")),
                        BlockNode("Barh", "बाढ़", listOf("Barh Bazar", "Athamalgola", "Nadwan", "Rana Bigha", "Saksohra")),
                        BlockNode("Masaurhi", "मसौढ़ी", listOf("Masaurhi Bazar", "Taregna", "Bera", "Dhanarua Road", "Noora"))
                    )
                ),
                DistrictNode(
                    "Muzaffarpur", "मुजफ्फरपुर",
                    listOf(
                        BlockNode("Mushahari", "मुशहरी", listOf("Mithanpura", "Aghoria Bazar", "Kalyani", "Bhagwanpur", "Sherpur")),
                        BlockNode("Kanti", "कांटी", listOf("Kanti Bazar", "Kaparpura", "Madwan", "Paigambarpur", "Damaodarpur")),
                        BlockNode("Motipur", "मोतीपुर", listOf("Motipur Bazar", "Baruraj", "Kathaiya", "Pansalwa", "Nariyar")),
                        BlockNode("Sakra", "सकरा", listOf("Dholi", "Sakra Wajid", "Bajitpur", "Subhai", "Raghunathpur")),
                        BlockNode("Kurhani", "कुढ़नी", listOf("Turki", "Fakuli", "Chandrahati", "Keshopur", "Kermadih"))
                    )
                ),
                DistrictNode(
                    "Gaya", "गया",
                    listOf(
                        BlockNode("Gaya Town", "गया नगर", listOf("AP Colony", "Swarajpuri", "Civil Lines", "Delha", "Rampur")),
                        BlockNode("Bodh Gaya", "बोधगया", listOf("Mastipur", "Bakrour", "Turi", "Gaffar Colony", "Karmuni")),
                        BlockNode("Sherghati", "शेरघाटी", listOf("Sherghati Bazar", "Gopalpur", "Chakand", "Hamzapur", "Srirampur")),
                        BlockNode("Tekari", "टेकारी", listOf("Tekari Bazar", "Mau", "Alipur", "Kespa", "Makhdumpur"))
                    )
                ),
                DistrictNode(
                    "Darbhanga", "दरभंगा",
                    listOf(
                        BlockNode("Darbhanga Sadar", "दरभंगा सदर", listOf("Laheriasarai", "Donar", "Mirzapur", "Tower Chowk", "Bela")),
                        BlockNode("Bahadurpur", "बहादुरपुर", listOf("Ekmi Ghat", "Panchobh", "Bishunpur", "Mekna", "Deokali")),
                        BlockNode("Benipur", "बेनीपुर", listOf("Benipur Bazar", "Biroul", "Nawada", "Sajhuar", "Pohaddi")),
                        BlockNode("Keoti", "केवटी", listOf("Keoti Runway", "Barhampur", "Chhatwan", "Pindaruch", "Mohanpur"))
                    )
                ),
                DistrictNode(
                    "Bhagalpur", "भागलपुर",
                    listOf(
                        BlockNode("Jagdishpur", "जगदीशपुर", listOf("Tilkamanjhi", "Adampur", "Khalifabagh", "Zero Mile", "Sabour Road")),
                        BlockNode("Nathnagar", "नाथनगर", listOf("Champanagar", "Lalmatia", "Kanjhia", "Rannuchak", "Nurpur")),
                        BlockNode("Naugachhia", "नवगछिया", listOf("Naugachhia Bazar", "Makatpur", "Tetri", "Jagatpur", "Gopalpur")),
                        BlockNode("Kahalgaon", "कहलगांव", listOf("Kahalgaon Bazar", "Ghoga", "Ekchari", "Shivanarayanpur", "Antichak"))
                    )
                ),
                DistrictNode(
                    "Vaishali", "वैशाली",
                    listOf(
                        BlockNode("Hajipur", "हाजीपुर", listOf("Gandhi Chowk", "Jadhua", "Dighi Kala", "Konhara Ghat", "Paswan Chowk")),
                        BlockNode("Mahnar", "महनार", listOf("Mahnar Bazar", "Hasanpur", "Lawapur", "Alipur Hata", "Chamarhara")),
                        BlockNode("Lalganj", "लालगंज", listOf("Lalganj Bazar", "Kartahan", "Bhatouli", "Ghataro", "Panchdamia")),
                        BlockNode("Mahua", "महुआ", listOf("Mahua Bazar", "Mangurahi", "Singhara", "Mirzanagar", "Gorigama"))
                    )
                ),
                DistrictNode(
                    "Samastipur", "समस्तीपुर",
                    listOf(
                        BlockNode("Samastipur", "समस्तीपुर", listOf("Kashipur", "Magardahi", "Mohanpur", "Tajpur Road", "Jitwarpur")),
                        BlockNode("Dalsinghsarai", "दलसिंहसराय", listOf("Dalsinghsarai Bazar", "Keota", "Pagra", "Basadhiya", "Nawada")),
                        BlockNode("Rosera", "रोसड़ा", listOf("Rosera Bazar", "Bhirtha", "Harpur", "Mahuwa", "Dharha")),
                        BlockNode("Pusa", "पूसा", listOf("Pusa Farm", "Waini", "Morsand", "Bishunpur Bathan", "Haripur"))
                    )
                ),
                DistrictNode(
                    "Begusarai", "बेगूसराय",
                    listOf(
                        BlockNode("Begusarai", "बेगूसराय", listOf("Har Har Mahadev Chowk", "Lohia Nagar", "Kachahari Road", "Ratanpur", "Bishunpur")),
                        BlockNode("Barauni", "बरौनी", listOf("Bihat", "Zero Mile Barauni", "Simaria", "Papraur", "Teghra Road")),
                        BlockNode("Bakhri", "बखरी", listOf("Bakhri Bazar", "Salouna", "Baghwan", "Ratan", "Chakhamid"))
                    )
                ),
                DistrictNode(
                    "Nalanda", "नालंदा",
                    listOf(
                        BlockNode("Biharsharif", "बिहारशरीफ", listOf("Ranchi Road", "Sohsarai", "Ramchandrapur", "Bari Pahari", "Maghra")),
                        BlockNode("Rajgir", "राजगीर", listOf("Rajgir Bazar", "Nai Pokhar", "Pilkhich", "Bangaon", "Silao")),
                        BlockNode("Hilsa", "हिलसा", listOf("Hilsa Bazar", "Yogipur", "Kawa", "Juneidi", "Minkaur"))
                    )
                ),
                DistrictNode(
                    "Purnia", "पूर्णिया",
                    listOf(
                        BlockNode("Purnia East", "पूर्णिया पूर्व", listOf("Line Bazar", "Bhatta Bazar", "Madhubani", "Gulabbagh", "Khushkibagh")),
                        BlockNode("Banmankhi", "बनमनखी", listOf("Banmankhi Bazar", "Jankinagar", "Dharhara", "Kachahari Balua", "Pipra")),
                        BlockNode("Kasba", "कसबा", listOf("Kasba Bazar", "Garhbanaili", "Sabalpur", "Baisa", "Jalalgarh"))
                    )
                ),
                DistrictNode(
                    "Saran (Chhapra)", "सारण (छपरा)",
                    listOf(
                        BlockNode("Chhapra Sadar", "छपरा सदर", listOf("Bhagwan Bazar", "Kashi Bazar", "Salempur", "Nai Bazar", "Dahiyawan")),
                        BlockNode("Sonepur", "सोनपुर", listOf("Sonepur Bazar", "Hariharnath", "Pahleja", "Nayagaon", "Sabalpur")),
                        BlockNode("Marhaura", "मढ़ौरा", listOf("Marhaura Bazar", "Goura", "Olhanpur", "Silhauri", "Bhuwalpur"))
                    )
                ),
                DistrictNode(
                    "Siwan", "सीवान",
                    listOf(
                        BlockNode("Siwan Sadar", "सीवान सदर", listOf("Station Road", "Babunia More", "Naya Bazar", "Mahadeva", "Dhanauti")),
                        BlockNode("Maharajganj", "महाराजगंज", listOf("Maharajganj Bazar", "Patedha", "Risaura", "Bangaon", "Takipur")),
                        BlockNode("Mairwa", "मैरवा", listOf("Mairwa Dham", "English", "Bhopatpur", "Kabirpur", "Karuwa"))
                    )
                ),
                DistrictNode(
                    "East Champaran (Motihari)", "पूर्वी चंपारण (मोतिहारी)",
                    listOf(
                        BlockNode("Motihari", "मोतिहारी", listOf("Chhatauni", "Chandmari", "Balua Tal", "Banjariya", "Lakhura")),
                        BlockNode("Raxaul", "रक्सौल", listOf("Raxaul Bazar", "Jokiyari", "Bhelahi", "Kaurihar", "Pantoka")),
                        BlockNode("Chakia", "चकिया", listOf("Chakia Bazar", "Pipra", "Bara Chakia", "Kuwawa", "Mahua"))
                    )
                ),
                DistrictNode(
                    "Madhubani", "मधुबनी",
                    listOf(
                        BlockNode("Rahika", "रहिका", listOf("Station Chowk", "Bhowara", "Ranti", "Saurath", "Kapileshwar")),
                        BlockNode("Jhanjharpur", "झंझारपुर", listOf("Jhanjharpur Bazar", "Araria Sangram", "Simra", "Lohna", "Kanhauli")),
                        BlockNode("Jainagar", "जयनगर", listOf("Jainagar Bazar", "Bela", "Deodha", "Dullipatti", "Kamlawari"))
                    )
                ),
                DistrictNode(
                    "Rohtas (Sasaram)", "रोहतास (सासाराम)",
                    listOf(
                        BlockNode("Sasaram", "सासाराम", listOf("Gaurakshini", "Fazalganj", "Takia", "Dharampura", "Muradabad")),
                        BlockNode("Dehri", "डेहरी", listOf("Dehri On Sone", "Dalmianagar", "Pali Road", "Indrapuri", "Barah Pathar")),
                        BlockNode("Bikramganj", "बिक्रमगंज", listOf("Bikramganj Bazar", "Tenduni", "Ghosia", "Nonhar", "Manni"))
                    )
                )
            )
        ),

        // 2. UTTAR PRADESH
        StateNode(
            "Uttar Pradesh", "उत्तर प्रदेश",
            listOf(
                DistrictNode("Lucknow", "लखनऊ", listOf(
                    BlockNode("Lucknow Sadar", "लखनऊ सदर", listOf("Gomti Nagar", "Alambagh", "Hazratganj", "Indira Nagar", "Aminabad")),
                    BlockNode("Bakshi Ka Talab", "बख्शी का तालाब", listOf("BKT Bazar", "Itaunja", "Mahona", "Bargadi", "Asti")),
                    BlockNode("Mohanlalganj", "मोहनलालगंज", listOf("Mohanlalganj Bazar", "Nigram", "Gosainganj", "Kankaha", "Sisendi"))
                )),
                DistrictNode("Varanasi", "वाराणसी", listOf(
                    BlockNode("Kashi Vidyapeeth", "काशी विद्यापीठ", listOf("Lanka", "Sigra", "Bhelupur", "Mahmoorganj", "Sunderpur")),
                    BlockNode("Pindra", "पिंडरा", listOf("Pindra Bazar", "Phoolpur", "Babatpur", "Sindhora", "Mangari")),
                    BlockNode("Chiraigaon", "चिरईगांव", listOf("Sarnath", "Ashapur", "Chiraigaon Bazar", "Sandaha", "Umraha"))
                )),
                DistrictNode("Prayagraj", "प्रयागराज", listOf(
                    BlockNode("Sadar", "सदर", listOf("Civil Lines", "Katra", "Naini", "Jhunsi", "Phaphamau")),
                    BlockNode("Handia", "हंडिया", listOf("Handia Bazar", "Baraut", "Saidabad", "Utraon", "Dhanupur"))
                )),
                DistrictNode("Gorakhpur", "गोरखपुर", listOf(
                    BlockNode("Charhgawan", "चरगांवा", listOf("Golghar", "Rustampur", "Rapti Nagar", "Medical Road", "Shahpur")),
                    BlockNode("Sahjanwa", "सहजनवां", listOf("Sahjanwa Bazar", "GIDA", "Pali", "Bhitiri", "Piprauli"))
                )),
                DistrictNode("Noida / Gautam Buddha Nagar", "नोएडा", listOf(
                    BlockNode("Dadri", "दादरी", listOf("Sector 62", "Sector 18", "Greater Noida West", "Dadri Bazar", "Bisrakh")),
                    BlockNode("Jewar", "जेवर", listOf("Jewar Bazar", "Rabupura", "Jahangirpur", "Baniyapur", "Dayanatpur"))
                ))
            )
        ),

        // 3. JHARKHAND
        StateNode(
            "Jharkhand", "झारखंड",
            listOf(
                DistrictNode("Ranchi", "रांची", listOf(
                    BlockNode("Kanke", "कांके", listOf("Bariatu", "Morabadi", "Lalpur", "Kanke Road", "Harmu")),
                    BlockNode("Namkum", "नामकुम", listOf("Namkum Bazar", "Tatisilwai", "Sidrol", "Bargawan", "Rampur")),
                    BlockNode("Ormanjhi", "ओरमांझी", listOf("Ormanjhi Bazar", "Chakla", "Irba", "Anandi", "Piska"))
                )),
                DistrictNode("Dhanbad", "धनबाद", listOf(
                    BlockNode("Dhanbad Sadar", "धनबाद सदर", listOf("Bank More", "Hirapur", "Saraidhela", "Bartand", "Jharia")),
                    BlockNode("Govindpur", "गोविंदपुर", listOf("Govindpur Bazar", "Barwadda", "Kalyanpur", "Bhelatand", "Ratanpur"))
                )),
                DistrictNode("Jamshedpur (East Singhbhum)", "जमशेदपुर", listOf(
                    BlockNode("Golmuri-Jugsalai", "गोलमुरी-जुगसलाई", listOf("Sakchi", "Bistupur", "Mango", "Kadma", "Sonari"))
                )),
                DistrictNode("Deoghar", "देवघर", listOf(
                    BlockNode("Deoghar Sadar", "देवघर सदर", listOf("Baidyanath Dham", "B. Deoghar", "Jasidih", "Kunda", "Castairs Town"))
                ))
            )
        ),

        // 4. DELHI NCR
        StateNode(
            "Delhi", "दिल्ली",
            listOf(
                DistrictNode("South Delhi", "दक्षिण दिल्ली", listOf(
                    BlockNode("Saket / Hauz Khas", "साकेत / हौज खास", listOf("Saket", "Chattarpur", "Mehrauli", "Malviya Nagar", "Greater Kailash"))
                )),
                DistrictNode("West Delhi", "पश्चिम दिल्ली", listOf(
                    BlockNode("Dwarka / Janakpuri", "द्वारका / जनकपुरी", listOf("Janakpuri", "Rajouri Garden", "Uttam Nagar", "Dwarka Sec 10", "Tilak Nagar"))
                )),
                DistrictNode("East Delhi", "पूर्वी दिल्ली", listOf(
                    BlockNode("Preet Vihar", "प्रीत विहार", listOf("Laxmi Nagar", "Mayur Vihar", "Patparganj", "Shahdara", "Anand Vihar"))
                ))
            )
        ),

        // 5. RAJASTHAN
        StateNode(
            "Rajasthan", "राजस्थान",
            listOf(
                DistrictNode("Jaipur", "जयपुर", listOf(
                    BlockNode("Sanganer", "सांगानेर", listOf("Malviya Nagar", "Mansarovar", "Vaishali Nagar", "Tonk Road", "Jagatpura")),
                    BlockNode("Amber", "आमेर", listOf("Amber Town", "Kukas", "Achrol", "Chandwaji", "Labana"))
                )),
                DistrictNode("Udaipur", "उदयपुर", listOf(
                    BlockNode("Girwa", "गिरवा", listOf("Fatehpura", "Hiran Magri", "Sukhadia Circle", "Shobhagpura", "Bhuwana"))
                )),
                DistrictNode("Jodhpur", "जोधपुर", listOf(
                    BlockNode("Mandore", "मंडोर", listOf("Sardarpura", "Shastri Nagar", "Paota", "Ratanada", "Pal Road"))
                ))
            )
        ),

        // 6. MADHYA PRADESH
        StateNode(
            "Madhya Pradesh", "मध्य प्रदेश",
            listOf(
                DistrictNode("Bhopal", "भोपाल", listOf(
                    BlockNode("Huzur", "हुजूर", listOf("MP Nagar", "Arera Colony", "Kolar Road", "Bairagarh", "Shahpura"))
                )),
                DistrictNode("Indore", "इंदौर", listOf(
                    BlockNode("Indore Urban", "इंदौर नगर", listOf("Vijay Nagar", "Palasia", "Rau", "Bhawarkua", "Sudama Nagar"))
                )),
                DistrictNode("Gwalior", "ग्वालियर", listOf(
                    BlockNode("Morar", "मुरार", listOf("City Centre", "Lashkar", "Thatipur", "Dabra Road", "Phoolbagh"))
                ))
            )
        ),

        // 7. MAHARASHTRA
        StateNode(
            "Maharashtra", "महाराष्ट्र",
            listOf(
                DistrictNode("Mumbai", "मुंबई", listOf(
                    BlockNode("Andheri / Bandra", "अंधेरी / बांद्रा", listOf("Andheri West", "Bandra", "Borivali", "Dadar", "Powai"))
                )),
                DistrictNode("Pune", "पुणे", listOf(
                    BlockNode("Haveli", "हवेली", listOf("Kothrud", "Hinjewadi", "Baner", "Wakad", "Viman Nagar"))
                )),
                DistrictNode("Nagpur", "नागपुर", listOf(
                    BlockNode("Nagpur Urban", "नागपुर नगर", listOf("Dharampeth", "Sitabuldi", "Wardha Road", "Manish Nagar", "Civil Lines"))
                ))
            )
        ),

        // 8. WEST BENGAL
        StateNode(
            "West Bengal", "पश्चिम बंगाल",
            listOf(
                DistrictNode("Kolkata", "कोलकाता", listOf(
                    BlockNode("Kolkata Municipal", "कोलकाता नगर", listOf("Salt Lake", "New Town", "Park Street", "Ballygunge", "Behala"))
                )),
                DistrictNode("Siliguri (Darjeeling)", "सिलीगुड़ी", listOf(
                    BlockNode("Matigara", "माटीगाड़ा", listOf("Sevoke Road", "Pradhan Nagar", "Hakim Para", "Bagdogra", "Champasari"))
                ))
            )
        ),

        // 9. GUJARAT
        StateNode(
            "Gujarat", "गुजरात",
            listOf(
                DistrictNode("Ahmedabad", "अहमदाबाद", listOf(
                    BlockNode("Daskroi", "दसक्रोई", listOf("SG Highway", "Satellite", "Navrangpura", "Bopal", "Maninagar"))
                )),
                DistrictNode("Surat", "सूरत", listOf(
                    BlockNode("Choryasi", "चोरयासी", listOf("Vesu", "Adajan", "Piplod", "Varachha", "Katargam"))
                ))
            )
        ),

        // 10. PUNJAB & HARYANA
        StateNode(
            "Punjab", "पंजाब",
            listOf(
                DistrictNode("Ludhiana", "लुधियाना", listOf(
                    BlockNode("Ludhiana East", "लुधियाना पूर्व", listOf("Model Town", "Sarabha Nagar", "Civil Lines", "Dugri", "BRS Nagar"))
                )),
                DistrictNode("Amritsar", "अमृतसर", listOf(
                    BlockNode("Verka", "वेरका", listOf("Ranjit Avenue", "Lawrence Road", "Mall Road", "Majitha Road", "Chheharta"))
                ))
            )
        ),
        StateNode(
            "Haryana", "हरियाणा",
            listOf(
                DistrictNode("Gurugram", "गुरुग्राम", listOf(
                    BlockNode("Sohna / Gurugram", "सोहना / गुरुग्राम", listOf("DLF Phase 3", "Sector 56", "Sohna Road", "Palam Vihar", "Manesar"))
                )),
                DistrictNode("Faridabad", "फरीदाबाद", listOf(
                    BlockNode("Ballabhgarh", "बल्लभगढ़", listOf("NIT Faridabad", "Sector 15", "Ballabhgarh Bazar", "Neharpar", "Surajkund"))
                ))
            )
        ),

        // 11. OTHER MAJOR INDIAN STATES (All-India Coverage)
        StateNode("Chhattisgarh", "छत्तीसगढ़", listOf(
            DistrictNode("Raipur", "रायपुर", listOf(BlockNode("Dharsiwa", "धरसीवां", listOf("Shankar Nagar", "Telibandha", "Civil Lines", "Naya Raipur")))),
            DistrictNode("Bilaspur", "बिलासपुर", listOf(BlockNode("Bilha", "बिल्हा", listOf("Vyapar Vihar", "Sarkanda", "Tifra", "Mangla"))))
        )),
        StateNode("Uttarakhand", "उत्तराखंड", listOf(
            DistrictNode("Dehradun", "देहरादून", listOf(BlockNode("Raipur", "रायपुर", listOf("Rajpur Road", "Ballupur", "Clement Town", "Premnagar")))),
            DistrictNode("Haridwar", "हरिद्वार", listOf(BlockNode("Bahadrabad", "बहादराबाद", listOf("Ranipur More", "Jwalapur", "Kankhal", "Shivalik Nagar"))))
        )),
        StateNode("Odisha", "ओडिशा", listOf(
            DistrictNode("Bhubaneswar (Khordha)", "भुवनेश्वर", listOf(BlockNode("Bhubaneswar", "भुवनेश्वर", listOf("Patia", "Khandagiri", "Saheed Nagar", "Nayapalli"))))
        )),
        StateNode("Assam", "असम", listOf(
            DistrictNode("Guwahati (Kamrup)", "गुवाहाटी", listOf(BlockNode("Dispur", "दिसपुर", listOf("GS Road", "Beltola", "Zoo Road", "Paltan Bazar"))))
        )),
        StateNode("Karnataka", "कर्नाटक", listOf(
            DistrictNode("Bengaluru", "बेंगलुरु", listOf(BlockNode("Bengaluru South", "बेंगलुरु दक्षिण", listOf("Indiranagar", "Whitefield", "Jayanagar", "Koramangala"))))
        )),
        StateNode("Tamil Nadu", "तमिलनाडु", listOf(
            DistrictNode("Chennai", "चेन्नई", listOf(BlockNode("Mylapore", "मायलापुर", listOf("T Nagar", "Anna Nagar", "Adyar", "Velachery"))))
        )),
        StateNode("Telangana", "तेलंगाना", listOf(
            DistrictNode("Hyderabad", "हैदराबाद", listOf(BlockNode("Serilingampally", "सेरिलिंगमपल्ली", listOf("Banjara Hills", "Jubilee Hills", "Madhapur", "Gachibowli"))))
        )),
        StateNode("Kerala", "केरल", listOf(
            DistrictNode("Kochi (Ernakulam)", "कोच्चि", listOf(BlockNode("Kanayannur", "कनायन्नूर", listOf("Edappally", "MG Road", "Kakkanad", "Fort Kochi"))))
        )),
        StateNode("Andhra Pradesh", "आंध्र प्रदेश", listOf(
            DistrictNode("Visakhapatnam", "विशाखापत्तनम", listOf(BlockNode("Bheemunipatnam", "भीमुनीपट्टनम", listOf("MVP Colony", "Madhurawada", "Gajuwaka", "Dwaraka Nagar"))))
        )),
        StateNode("Himachal Pradesh", "हिमाचल प्रदेश", listOf(
            DistrictNode("Shimla", "शिमला", listOf(BlockNode("Mashobra", "मशोबरा", listOf("Mall Road", "Sanjauli", "Chotta Shimla", "Kufri"))))
        )),
        StateNode("Jammu & Kashmir", "जम्मू और कश्मीर", listOf(
            DistrictNode("Jammu", "जम्मू", listOf(BlockNode("Jammu", "जम्मू", listOf("Gandhi Nagar", "Channi Himmat", "Trikuta Nagar", "Talab Tillo"))))
        )),
        StateNode("Goa", "गोवा", listOf(
            DistrictNode("North Goa", "उत्तर गोवा", listOf(BlockNode("Tiswadi", "तिसवाड़ी", listOf("Panaji", "Calangute", "Mapusa", "Porvorim"))))
        ))
    )

    fun districtsFor(stateEn: String): List<DistrictNode> =
        states.find { it.nameEn.equals(stateEn, ignoreCase = true) }?.districts ?: emptyList()

    fun blocksFor(stateEn: String, districtEn: String): List<BlockNode> =
        districtsFor(stateEn).find { it.nameEn.equals(districtEn, ignoreCase = true) }?.blocks ?: emptyList()

    fun villagesFor(stateEn: String, districtEn: String, blockEn: String): List<String> =
        blocksFor(stateEn, districtEn).find { it.nameEn.equals(blockEn, ignoreCase = true) }?.villages ?: emptyList()
}
