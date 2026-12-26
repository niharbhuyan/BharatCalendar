package com.example.data.features

import com.example.data.holidays.IndianState

object LifestyleFeatureCatalogs {

    val GUIDED_PUJAS: List<GuidedPujaProtocol> = listOf(
        GuidedPujaProtocol(
            id = "ganesh_puja",
            title = "Ganesh Puja",
            deity = "Lord Ganesha",
            occasion = "Daily Start · Ganesh Chaturthi · New Ventures",
            totalMinutes = 12,
            samagriItems = listOf(
                "Ghee diya & cotton wicks",
                "Incense sticks (Agarbatti)",
                "Fresh Durva grass (21 blades)",
                "Red hibiscus or marigold flowers",
                "Modak or jaggery prasad",
                "Kumkum, haldi & akshat (rice)",
                "Clean kalash with water"
            ),
            steps = listOf(
                PujaStep(
                    stepNumber = 1,
                    title = "Achaman & Purification",
                    durationSeconds = 90,
                    instruction = "Sit facing East or North. Sprinkle a drop of clean water around your seat and take three small sips calmly.",
                    mantra = "Om Apavitrah Pavitro Va Sarvavastham Gato'pi Va, Yah Smaret Pundarikaksham Sa Bahyabhyantarah Shuchih.",
                    meaning = "May remembrance of the Supreme purify both body and mind."
                ),
                PujaStep(
                    stepNumber = 2,
                    title = "Deep Prajwalan (Lamp Lighting)",
                    durationSeconds = 90,
                    instruction = "Light the ghee diya and incense. Offer a pinch of akshat gently at the base of the lamp.",
                    mantra = "Shubham Karoti Kalyanam Arogyam Dhana Sampadah, Shatru Buddhi Vinashaya Deepa Jyotir Namostute.",
                    meaning = "Salutations to the auspicious flame bringing health, clarity, and well-being."
                ),
                PujaStep(
                    stepNumber = 3,
                    title = "Sankalp (Intention)",
                    durationSeconds = 120,
                    instruction = "Hold water, flowers, and rice in your right palm. Speak your family's peace and gratitude intention silently.",
                    mantra = "Vakratunda Mahakaya Suryakoti Samaprabha, Nirvighnam Kuru Me Deva Sarvakaryeshu Sarvada.",
                    meaning = "O Lord Ganesha, remove obstacles from all righteous endeavors."
                ),
                PujaStep(
                    stepNumber = 4,
                    title = "Pushpa, Durva & Tilak Offering",
                    durationSeconds = 150,
                    instruction = "Apply kumkum-haldi tilak, offer flowers and Durva grass with devotion.",
                    mantra = "Om Gam Ganapataye Namah.",
                    meaning = "I bow to Lord Ganesha, remover of hindrances and giver of wisdom."
                ),
                PujaStep(
                    stepNumber = 5,
                    title = "Naivedya (Prasad Offering)",
                    durationSeconds = 120,
                    instruction = "Present modak, fruits, or jaggery before the deity and circle three drops of water with gratitude.",
                    mantra = "Naivedyam Gruhyatam Deva Bhakti Me Hyachalam Kuru.",
                    meaning = "Please accept this humble offering and bless us with steady devotion."
                ),
                PujaStep(
                    stepNumber = 6,
                    title = "Aarti & Shanti Path",
                    durationSeconds = 150,
                    instruction = "Wave the lit lamp clockwise in gentle circles, ring the bell, and conclude with a quiet bow.",
                    mantra = "Om Shanti Shanti Shantih.",
                    meaning = "May peace pervade the inner self, the home, and the world."
                )
            )
        ),
        GuidedPujaProtocol(
            id = "lakshmi_puja",
            title = "Lakshmi Puja",
            deity = "Maa Mahalakshmi",
            occasion = "Fridays · Diwali · Prosperity & Gratitude",
            totalMinutes = 10,
            samagriItems = listOf(
                "Lotus or pink/yellow flowers",
                "Ghee lamps (2 or 5)",
                "Kheer or white sweets",
                "Turmeric & vermilion (sindoor)",
                "Clean coin & sacred thread",
                "Sandalwood incense"
            ),
            steps = listOf(
                PujaStep(
                    stepNumber = 1,
                    title = "Clean Space & Light Lamps",
                    durationSeconds = 90,
                    instruction = "Place two ghee diyas on either side of Maa Lakshmi and sit calmly with joined palms.",
                    mantra = "Om Mahalakshmyai Cha Vidmahe Vishnu Patnyai Cha Dhimahi, Tanno Lakshmi Prachodayat.",
                    meaning = "We meditate on Goddess Lakshmi; may she illuminate our minds with abundance and grace."
                ),
                PujaStep(
                    stepNumber = 2,
                    title = "Tilak & Flower Archana",
                    durationSeconds = 150,
                    instruction = "Offer kumkum, turmeric, akshat, and petals while reciting the seed mantra 11 times.",
                    mantra = "Om Shreem Hreem Shreem Kamale Kamalalaye Praseed Praseed.",
                    meaning = "O Lotus-dwelling Mother, bestow serenity, harmony, and steady prosperity."
                ),
                PujaStep(
                    stepNumber = 3,
                    title = "Kanakadhara Gratitude Moment",
                    durationSeconds = 150,
                    instruction = "Reflect on three blessings received this month and offer white sweet prasad.",
                    mantra = "Ya Devi Sarva Bhuteshu Lakshmi Rupena Samsthita, Namastasyai Namastasyai Namastasyai Namo Namah.",
                    meaning = "Salutations to the Divine Mother who abides everywhere as grace and fortune."
                ),
                PujaStep(
                    stepNumber = 4,
                    title = "Sandhya Aarti & Blessing",
                    durationSeconds = 150,
                    instruction = "Perform circular aarti gently and share the prasad warmly with family members.",
                    mantra = "Om Jay Lakshmi Mata.",
                    meaning = "Victory and reverence to the nurturing Mother of auspiciousness."
                )
            )
        ),
        GuidedPujaProtocol(
            id = "satyanarayan_katha",
            title = "Satyanarayan Katha",
            deity = "Lord Vishnu (Satyanarayan)",
            occasion = "Purnima · Family Milestones · Thanksgiving",
            totalMinutes = 15,
            samagriItems = listOf(
                "Tulsi leaves (must-have)",
                "Panchamrit (milk, curd, ghee, honey, sugar)",
                "Sooji halwa (Sapaad Bhaksha)",
                "Yellow flowers & banana",
                "Kalash with mango leaves & coconut",
                "Incense & ghee diya"
            ),
            steps = listOf(
                PujaStep(
                    stepNumber = 1,
                    title = "Kalash Sthapana & Invocation",
                    durationSeconds = 150,
                    instruction = "Place mango leaves and coconut atop the water-filled kalash; invoke Lord Ganesha first.",
                    mantra = "Om Namo Bhagavate Vasudevaya.",
                    meaning = "Salutations to the all-pervading Supreme Lord."
                ),
                PujaStep(
                    stepNumber = 2,
                    title = "Panchamrit & Tulsi Offering",
                    durationSeconds = 150,
                    instruction = "Offer fresh Tulsi leaves and yellow flowers with Panchamrit.",
                    mantra = "Shantakaram Bhujagashayanam Padmanabham Suresham.",
                    meaning = "I bow to Lord Vishnu, embodiment of serene cosmic peace."
                ),
                PujaStep(
                    stepNumber = 3,
                    title = "Katha Reading & Truth Vow",
                    durationSeconds = 300,
                    instruction = "Read or reflect on the five chapters emphasizing honesty, humility, and keeping promises.",
                    mantra = "Satyameva Jayate — Om Shree Satyanarayanaya Namah.",
                    meaning = "Truth alone triumphs; honor devotion through truthfulness."
                ),
                PujaStep(
                    stepNumber = 4,
                    title = "Sooji Halwa Bhog & Aarti",
                    durationSeconds = 180,
                    instruction = "Present warm prasad and complete the puja with family aarti and distribution.",
                    mantra = "Om Jai Jagadish Hare.",
                    meaning = "Reverence to the compassionate Lord of the Universe."
                )
            )
        ),
        GuidedPujaProtocol(
            id = "griha_pravesh",
            title = "Griha Pravesh Shanti",
            deity = "Vastu Purusha & Ganesha",
            occasion = "New Home · Renovation · Auspicious Entry",
            totalMinutes = 12,
            samagriItems = listOf(
                "Mango leaf toran for main door",
                "Copper kalash & raw milk",
                "Haldi-kumkum for Swastik",
                "Camphor & incense",
                "Dry fruits & sweet rice",
                "Marigold garland"
            ),
            steps = listOf(
                PujaStep(
                    stepNumber = 1,
                    title = "Doorway Toran & Swastik",
                    durationSeconds = 150,
                    instruction = "Hang fresh mango leaves above the threshold and draw a neat kumkum Swastik on the doorframe.",
                    mantra = "Om Swasti Na Indro Vriddhashravah.",
                    meaning = "May divine harmony and protection guard this home."
                ),
                PujaStep(
                    stepNumber = 2,
                    title = "Right-Foot Entry with Kalash",
                    durationSeconds = 120,
                    instruction = "Enter peacefully stepping first with the right foot while holding the water kalash.",
                    mantra = "Om Vastu Purushaya Namah.",
                    meaning = "I honor the guardian energy of this dwelling."
                ),
                PujaStep(
                    stepNumber = 3,
                    title = "Boiling Milk & Camphor Blessing",
                    durationSeconds = 210,
                    instruction = "Warm fresh milk in the kitchen symbolizing abundance, then carry camphor flame gently through each room.",
                    mantra = "Om Bhur Bhuvah Svah, Tat Savitur Varenyam.",
                    meaning = "May pure radiance brighten every corner of this house."
                ),
                PujaStep(
                    stepNumber = 4,
                    title = "Gratitude & Family Feast",
                    durationSeconds = 120,
                    instruction = "Bow in the northeast corner and share sweets with family and neighbors.",
                    mantra = "Sarve Bhavantu Sukhinah, Sarve Santu Niramayah.",
                    meaning = "May all beings be happy, healthy, and blessed with peace."
                )
            )
        )
    )

    val FESTIVAL_STORIES: List<FestivalStoryPack> = listOf(
        FestivalStoryPack(
            id = "story_diwali",
            festivalTitle = "Diwali — Festival of Lights",
            monthHint = 10,
            regionLabel = "Pan-India",
            readingMinutes = 2,
            moralLesson = "Light, kindness, and courage always overcome darkness.",
            storyParagraphs = listOf(
                "Long ago, after fourteen years in the forest, Prince Rama returned to Ayodhya with Sita and Lakshmana on a moonless autumn night.",
                "Because there was no moonlight, families placed thousands of tiny clay oil lamps—diyas—along every doorstep, balcony, and lane to guide them warmly home.",
                "Even today, lighting a diya reminds us to brighten our homes, forgive small mistakes, and share sweets with neighbors."
            ),
            funFact = "In different regions, Diwali also honors Maa Lakshmi, Lord Krishna's victory over Narakasura, and Bandi Chhor Divas.",
            quiz = listOf(
                KidsQuizQuestion(
                    question = "Why did the people of Ayodhya light thousands of clay diyas?",
                    options = listOf("To dry wet streets", "To welcome Rama, Sita & Lakshmana on a moonless night", "To cook sweets outdoors"),
                    correctOptionIndex = 1,
                    explanation = "It was Amavasya (new moon night), so citizens lit rows of diyas to guide them home joyfully."
                ),
                KidsQuizQuestion(
                    question = "Which lunar night does Diwali always fall on?",
                    options = listOf("Purnima (Full Moon)", "Amavasya (New Moon)", "Ekadashi"),
                    correctOptionIndex = 1,
                    explanation = "Diwali falls on Kartik Amavasya, the darkest night of autumn."
                )
            )
        ),
        FestivalStoryPack(
            id = "story_rath_yatra",
            festivalTitle = "Rath Yatra — Chariot Journey",
            monthHint = 7,
            regionLabel = "Odisha & Eastern India",
            readingMinutes = 2,
            moralLesson = "True joy grows when everyone pulls together equally.",
            storyParagraphs = listOf(
                "Every monsoon in Puri, Lord Jagannath, his brother Balabhadra, and sister Subhadra ride three towering wooden chariots decorated in red, yellow, green, and black canopies.",
                "People from every village and country reach out to tug the thick coir ropes together, singing joyful chants as the chariots roll toward Gundicha Temple.",
                "The journey reminds us that the divine steps out beyond temple walls to greet every person warmly."
            ),
            funFact = "Brand-new wooden chariots are lovingly crafted by traditional carpenters every single year for Rath Yatra.",
            quiz = listOf(
                KidsQuizQuestion(
                    question = "Which three deities ride the grand chariots during Puri Rath Yatra?",
                    options = listOf("Rama, Lakshmana & Hanuman", "Jagannath, Balabhadra & Subhadra", "Brahma, Vishnu & Shiva"),
                    correctOptionIndex = 1,
                    explanation = "Lord Jagannath rides Nandighosha, Balabhadra rides Taladhwaja, and Subhadra rides Darpadalana."
                ),
                KidsQuizQuestion(
                    question = "What do pilgrims do together to move the chariots?",
                    options = listOf("Push with horses", "Pull the sacred ropes together", "Use solar motors"),
                    correctOptionIndex = 1,
                    explanation = "Thousands of devotees pull the thick ropes by hand in unity."
                )
            )
        ),
        FestivalStoryPack(
            id = "story_holi",
            festivalTitle = "Holi — Festival of Colors",
            monthHint = 3,
            regionLabel = "North, West & Central India",
            readingMinutes = 2,
            moralLesson = "Goodness, honesty, and forgiveness triumph over pride.",
            storyParagraphs = listOf(
                "As winter melts into spring, Holi welcomes blooming flowers and joyful friendships with bright natural gulal powders.",
                "The evening bonfire, Holika Dahan, remembers young Prahlada whose steady kindness and faith kept him safe through danger.",
                "The next morning, children and grandparents laugh together, sprinkle colored powder, and turn yesterday's disagreements into fresh smiles."
            ),
            funFact = "Traditional Holi colors were originally made from dried marigold, hibiscus, turmeric, and palash (tesu) flowers.",
            quiz = listOf(
                KidsQuizQuestion(
                    question = "What does the Holika Dahan bonfire symbolize?",
                    options = listOf("The victory of kindness and faith over cruelty", "The start of monsoon rains", "A harvest of wheat"),
                    correctOptionIndex = 0,
                    explanation = "Holika Dahan celebrates young Prahlada's goodness shining through."
                ),
                KidsQuizQuestion(
                    question = "Which season does Holi joyfully welcome?",
                    options = listOf("Winter", "Spring (Vasanta)", "Late Autumn"),
                    correctOptionIndex = 1,
                    explanation = "Holi arrives on Phalguna Purnima, ushering in the bright spring season."
                )
            )
        ),
        FestivalStoryPack(
            id = "story_pongal_sankranti",
            festivalTitle = "Makar Sankranti & Pongal",
            monthHint = 1,
            regionLabel = "Pan-India & Tamil Nadu",
            readingMinutes = 2,
            moralLesson = "Always thank farmers, nature, and the sun for our food.",
            storyParagraphs = listOf(
                "In mid-January, the sun begins its brighter northward journey (Uttarayana), bringing longer days and fresh winter harvests across India.",
                "In Tamil Nadu, families boil sweet rice and milk in clay pots until it bubbles over while shouting 'Pongalo Pongal!' In Gujarat and Rajasthan, kites fill the crisp blue sky.",
                "Everywhere, sharing sesame-jaggery sweets reminds us that sweet words keep friendships strong all year."
            ),
            funFact = "Sesame (til) and jaggery (gud) naturally warm the body during cool January mornings.",
            quiz = listOf(
                KidsQuizQuestion(
                    question = "What sweet message is shared with til-gud sweets on Makar Sankranti?",
                    options = listOf("Walk faster today", "Speak sweetly and stay friendly", "Save water for winter"),
                    correctOptionIndex = 1,
                    explanation = "'Til-gul ghya, god god bola' encourages sweet speech and kindness."
                ),
                KidsQuizQuestion(
                    question = "What happens to the rice pot during Pongal celebration?",
                    options = listOf("It stays sealed", "It joyfully boils over symbolizing abundance", "It is buried underground"),
                    correctOptionIndex = 1,
                    explanation = "Boiling over ('Pongal') represents overflowing prosperity and gratitude."
                )
            )
        ),
        FestivalStoryPack(
            id = "story_onam",
            festivalTitle = "Onam — Flower Carpets of Kerala",
            monthHint = 8,
            regionLabel = "Kerala",
            readingMinutes = 2,
            moralLesson = "Humility and caring for everyone make a leader truly loved.",
            storyParagraphs = listOf(
                "Every harvest season, families across Kerala craft glowing flower carpets called Pookkalam in their courtyards to welcome the generous King Mahabali.",
                "Grand snake-boat races glide down backwaters, and relatives sit shoulder-to-shoulder on bright banana leaves for the delicious Onam Sadya feast.",
                "The festival celebrates a golden memory of equality, laughter, and sharing."
            ),
            funFact = "A traditional Onam Sadya feast serves over 20 seasonal vegetarian dishes on a fresh plantain leaf.",
            quiz = listOf(
                KidsQuizQuestion(
                    question = "What is a colorful Onam flower carpet called?",
                    options = listOf("Alpana", "Pookkalam", "Kolam"),
                    correctOptionIndex = 1,
                    explanation = "Pookkalam is woven from fresh petals in concentric circles."
                ),
                KidsQuizQuestion(
                    question = "On what natural plate is the Onam Sadya feast served?",
                    options = listOf("Lotus bark", "Banana leaf", "Clay saucer"),
                    correctOptionIndex = 1,
                    explanation = "Fresh green banana leaves are traditionally used for Onam Sadya."
                )
            )
        ),
        FestivalStoryPack(
            id = "story_durga_puja",
            festivalTitle = "Durga Puja & Navratri",
            monthHint = 10,
            regionLabel = "West Bengal, Assam, Odisha & Gujarat",
            readingMinutes = 2,
            moralLesson = "Inner strength grows from teamwork, music, and courage.",
            storyParagraphs = listOf(
                "Autumn brings crisp skies, white kash flowers, and the joyful beat of dhak drums across Eastern India alongside energetic Garba circles in Gujarat.",
                "Maa Durga's homecoming celebrates strength paired with compassion—reminding families to stand up for fairness and rejoice together in art and music.",
                "Neighbors decorate pandals, exchange warm greetings on Bijoya Dashami, and look forward to next autumn."
            ),
            funFact = "Kumartuli artisans in Kolkata sculpt Durga idols using sacred river clay mixed with straw and patience.",
            quiz = listOf(
                KidsQuizQuestion(
                    question = "Which traditional drum echoes during Durga Puja celebrations?",
                    options = listOf("Dhak", "Banjo", "Accordion"),
                    correctOptionIndex = 0,
                    explanation = "The rhythmic beat of the Dhak drum signals the festive joy of Durga Puja."
                ),
                KidsQuizQuestion(
                    question = "Which lively circle dance fills evenings in Gujarat during Navratri?",
                    options = listOf("Ballet", "Garba", "Tap"),
                    correctOptionIndex = 1,
                    explanation = "Garba celebrates feminine energy in joyful circular steps around a glowing lamp."
                )
            )
        )
    )

    val TEMPLE_DIRECTORY: List<TempleDirectoryEntry> = listOf(
        TempleDirectoryEntry(
            id = "puri_jagannath",
            name = "Shree Jagannath Temple",
            city = "Puri",
            state = IndianState.ODISHA,
            deity = "Lord Jagannath, Balabhadra & Subhadra",
            dailyAartiTimings = "5:00 AM Mangala · 12:30 PM Madhyahna · 8:00 PM Sandhya · 11:00 PM Bada Singhara",
            darshanHours = "5:00 AM – 11:00 PM",
            majorFestivalHighlight = "Rath Yatra (June–July) & Snana Purnima",
            processionOrSpecialNote = "Mahaprasad available at Ananda Bazar every afternoon."
        ),
        TempleDirectoryEntry(
            id = "kashi_vishwanath",
            name = "Kashi Vishwanath Dham",
            city = "Varanasi",
            state = IndianState.UTTAR_PRADESH,
            deity = "Lord Shiva (Jyotirlinga)",
            dailyAartiTimings = "3:00 AM Mangala · 11:15 AM Bhog · 7:00 PM Sapta Rishi · 9:00 PM Shringar",
            darshanHours = "4:00 AM – 11:00 PM",
            majorFestivalHighlight = "Maha Shivratri & Dev Deepawali",
            processionOrSpecialNote = "Evening Ganga Aarti at Dashashwamedh Ghat begins near sunset."
        ),
        TempleDirectoryEntry(
            id = "tirupati_balaji",
            name = "Sri Venkateswara Swamy Temple",
            city = "Tirupati",
            state = IndianState.ANDHRA_PRADESH,
            deity = "Lord Venkateswara (Balaji)",
            dailyAartiTimings = "3:00 AM Suprabhatam · 4:30 AM Thomala · 6:00 PM Sahasra Deepalankara · 1:00 AM Ekantha",
            darshanHours = "3:00 AM – 12:00 AM (approx.)",
            majorFestivalHighlight = "Brahmotsavam & Vaikuntha Ekadashi",
            processionOrSpecialNote = "Advance Special Entry Darshan slots recommended for families."
        ),
        TempleDirectoryEntry(
            id = "meenakshi_amman",
            name = "Meenakshi Amman Temple",
            city = "Madurai",
            state = IndianState.TAMIL_NADU,
            deity = "Goddess Meenakshi & Lord Sundareswarar",
            dailyAartiTimings = "5:00 AM Thiruvanandal · 10:30 AM Uchikalam · 7:00 PM Sayarakshai · 9:30 PM Palliarai",
            darshanHours = "5:00 AM – 12:30 PM & 4:00 PM – 10:00 PM",
            majorFestivalHighlight = "Chithirai Festival (April–May)",
            processionOrSpecialNote = "Nightly Palliarai procession features traditional nadaswaram."
        ),
        TempleDirectoryEntry(
            id = "siddhivinayak",
            name = "Shree Siddhivinayak Ganpati Mandir",
            city = "Mumbai",
            state = IndianState.MAHARASHTRA,
            deity = "Lord Ganesha",
            dailyAartiTimings = "5:30 AM Kakad · 12:15 PM Naivedya · 7:30 PM Sandhya · 9:50 PM Shej Aarti",
            darshanHours = "5:30 AM – 10:00 PM",
            majorFestivalHighlight = "Ganesh Chaturthi & Angarki Sankashti",
            processionOrSpecialNote = "Tuesdays see extended evening queues; mornings are calmest."
        ),
        TempleDirectoryEntry(
            id = "golden_temple",
            name = "Sri Harmandir Sahib (Golden Temple)",
            city = "Amritsar",
            state = IndianState.PUNJAB,
            deity = "Sri Guru Granth Sahib",
            dailyAartiTimings = "Early Dawn Prakash · Continuous Gurbani Kirtan · Evening Rehras & Sukhasan",
            darshanHours = "Open 24 Hours",
            majorFestivalHighlight = "Baisakhi, Bandi Chhor Divas & Gurpurabs",
            processionOrSpecialNote = "Community Langar serves warm meals round the clock."
        ),
        TempleDirectoryEntry(
            id = "somnath",
            name = "Shree Somnath Jyotirlinga",
            city = "Veraval",
            state = IndianState.GUJARAT,
            deity = "Lord Shiva (First Jyotirlinga)",
            dailyAartiTimings = "7:00 AM Morning · 12:00 PM Noon · 7:00 PM Sandhya Aarti",
            darshanHours = "6:00 AM – 10:00 PM",
            majorFestivalHighlight = "Maha Shivratri & Kartik Purnima Mela",
            processionOrSpecialNote = "Sound-and-light heritage show runs after evening Aarti."
        ),
        TempleDirectoryEntry(
            id = "mahakaleshwar",
            name = "Shree Mahakaleshwar Jyotirlinga",
            city = "Ujjain",
            state = IndianState.MADHYA_PRADESH,
            deity = "Lord Shiva (Dakshinamukhi Jyotirlinga)",
            dailyAartiTimings = "4:00 AM Bhasma Aarti · 7:30 AM Dadyodak · 10:30 AM Bhog · 7:00 PM Sandhya · 10:30 PM Shayan",
            darshanHours = "4:00 AM – 11:00 PM",
            majorFestivalHighlight = "Shravan Somvar & Maha Shivratri",
            processionOrSpecialNote = "Traditional Shahi Sawari procession during Shravan Mondays."
        ),
        TempleDirectoryEntry(
            id = "padmanabhaswamy",
            name = "Sree Padmanabhaswamy Temple",
            city = "Thiruvananthapuram",
            state = IndianState.KERALA,
            deity = "Lord Vishnu (Anantha Shayana)",
            dailyAartiTimings = "3:30 AM Nirmalyam · 6:30 AM Usha Pooja · 11:00 AM Uchcha · 6:30 PM Deeparadhana",
            darshanHours = "3:30 AM – 12:00 PM & 5:00 PM – 8:30 PM",
            majorFestivalHighlight = "Alpashi & Panguni Utsavam",
            processionOrSpecialNote = "Traditional Kerala attire required inside sanctum corridors."
        ),
        TempleDirectoryEntry(
            id = "dakshineswar",
            name = "Dakshineswar Kali Temple",
            city = "Kolkata",
            state = IndianState.WEST_BENGAL,
            deity = "Maa Bhavatarini (Kali)",
            dailyAartiTimings = "6:00 AM Mangala · 12:30 PM Bhog · Sunset Sandhya Aarti",
            darshanHours = "6:00 AM – 12:30 PM & 3:00 PM – 8:30 PM",
            majorFestivalHighlight = "Kali Puja, Durga Puja & Kalpataru Day",
            processionOrSpecialNote = "Peaceful riverside views along the Hooghly ghats."
        ),
        TempleDirectoryEntry(
            id = "kamakhya",
            name = "Maa Kamakhya Temple",
            city = "Guwahati",
            state = IndianState.ASSAM,
            deity = "Maa Kamakhya (Shakti Peetha)",
            dailyAartiTimings = "5:30 AM Snan · 8:00 AM Morning Puja · Sunset Sandhya",
            darshanHours = "8:00 AM – 1:00 PM & 2:30 PM – 5:30 PM",
            majorFestivalHighlight = "Ambubachi Mela & Bihu",
            processionOrSpecialNote = "Nilachal Hill viewpoint offers sunrise vistas over Brahmaputra."
        ),
        TempleDirectoryEntry(
            id = "akshardham_delhi",
            name = "Swaminarayan Akshardham",
            city = "New Delhi",
            state = IndianState.DELHI,
            deity = "Bhagwan Swaminarayan",
            dailyAartiTimings = "9:30 AM Morning · 6:00 PM Evening Aarti & Musical Fountain",
            darshanHours = "9:30 AM – 6:30 PM (Closed Mondays)",
            majorFestivalHighlight = "Diwali Annakut & Janmashtami",
            processionOrSpecialNote = "Lush garden courtyard with cultural exhibition boat ride."
        ),
        TempleDirectoryEntry(
            id = "chamundeshwari",
            name = "Sri Chamundeshwari Temple",
            city = "Mysuru",
            state = IndianState.KARNATAKA,
            deity = "Goddess Chamundeshwari",
            dailyAartiTimings = "7:30 AM Abhisheka · 12:30 PM Maha Mangalarathi · 8:00 PM Evening",
            darshanHours = "7:30 AM – 2:00 PM & 3:30 PM – 9:00 PM",
            majorFestivalHighlight = "Mysuru Dasara & Ashada Fridays",
            processionOrSpecialNote = "Special hill illuminations illuminate the entire valley."
        ),
        TempleDirectoryEntry(
            id = "birla_jaipur",
            name = "Govind Dev Ji Temple",
            city = "Jaipur",
            state = IndianState.RAJASTHAN,
            deity = "Lord Krishna (Govind Dev Ji)",
            dailyAartiTimings = "4:30 AM Mangala · 7:30 AM Dhoop · 10:30 AM Rajbhog · 5:00 PM Sandhya · 8:00 PM Shayan",
            darshanHours = "4:30 AM – 12:00 PM & 5:00 PM – 9:30 PM",
            majorFestivalHighlight = "Janmashtami & Phagotsav Holi",
            processionOrSpecialNote = "Situated calmly inside Jaipur's historic City Palace gardens."
        )
    )

    val VRAT_PLANS: List<VratNutritionPlan> = listOf(
        VratNutritionPlan(
            id = "ekadashi_plan",
            fastName = "Ekadashi",
            targetHydrationGlasses = 9,
            rulesSummary = "Avoid grains, rice, beans, and onion-garlic. Focus on fresh fruits, dairy, nuts, rock salt (sendha namak), and warm hydration.",
            meals = listOf(
                VratMealSlot("Morning", "7:30 AM", "Soaked Almonds, Banana & Tulsi Water", "6 almonds, 1 ripe banana, warm water", "Gentle potassium and steady morning focus."),
                VratMealSlot("Midday", "12:30 PM", "Sabudana Khichdi & Fresh Curd", "Sago pearls, roasted peanuts, cumin, sendha namak, curd", "Balanced energy without heaviness."),
                VratMealSlot("Evening", "5:00 PM", "Roasted Makhana & Coconut Water", "Fox nuts, drop of ghee, tender coconut", "Prevents afternoon fatigue and keeps electrolytes balanced."),
                VratMealSlot("Parana Prep", "7:30 PM", "Kuttu/Singhara Porridge or Fruit Bowl", "Papaya, apple, warm milk with cardamom", "Light dinner supporting peaceful sleep before next-day Parana.")
            ),
            groceryItems = listOf(
                "Sabudana (Sago pearls)",
                "Makhana (Fox nuts)",
                "Raw peanuts",
                "Sendha Namak (Rock salt)",
                "Fresh curd / yogurt",
                "Ripe bananas & apples",
                "Tender coconut water",
                "Soaked almonds"
            )
        ),
        VratNutritionPlan(
            id = "navratri_plan",
            fastName = "Navratri (9 Days)",
            targetHydrationGlasses = 10,
            rulesSummary = "Sattvic meals with samak rice, buckwheat (kuttu), water chestnut (singhara), sweet potatoes, fresh fruit, and herbal infusions.",
            meals = listOf(
                VratMealSlot("Morning", "7:00 AM", "Apple-Date Milkshake & Walnuts", "Dates, milk, apple, cardamom, 3 walnuts", "Natural iron and slow-release energy."),
                VratMealSlot("Midday", "1:00 PM", "Samak Rice Pulao & Lauki Raita", "Barnyard millet, grated bottle gourd, mint, curd", "Cooling, hydrating, and easy to digest."),
                VratMealSlot("Evening", "4:30 PM", "Lemon-Honey Mint Cooler & Boiled Sweet Potato", "Sweet potato, lime, roasted jeera, mint", "Vitamin C boost with complex carbs."),
                VratMealSlot("Dinner", "7:30 PM", "Kuttu Cheela & Fresh Coriander Chutney", "Buckwheat flour, grated paneer, coriander", "Protein-rich evening comfort without grains.")
            ),
            groceryItems = listOf(
                "Samak (Barnyard millet)",
                "Kuttu (Buckwheat flour)",
                "Bottle gourd (Lauki)",
                "Fresh paneer",
                "Sweet potatoes",
                "Dates & walnuts",
                "Lemons & fresh mint"
            )
        ),
        VratNutritionPlan(
            id = "shravan_somvar",
            fastName = "Shravan Somvar / Shivratri",
            targetHydrationGlasses = 8,
            rulesSummary = "Light sattvic phalahar respecting monsoon digestion: warm milk, roasted nuts, fresh seasonal fruits, and sabudana kheer.",
            meals = listOf(
                VratMealSlot("Morning", "8:00 AM", "Warm Turmeric-Cardamom Milk & Fruit Plate", "Milk, pinch turmeric, pear/apple", "Soothing start for cool monsoon mornings."),
                VratMealSlot("Midday", "1:00 PM", "Aloo Jeera (Ghee) & Curd", "Boiled potatoes, ghee, cumin, black pepper, curd", "Simple comforting protein and fuel."),
                VratMealSlot("Evening", "6:30 PM", "Sabudana Kheer & Roasted Cashews", "Sago, milk, jaggery, cashews, cardamom", "Restores warmth right after evening Shiva puja.")
            ),
            groceryItems = listOf(
                "Fresh milk",
                "Potatoes",
                "Pure cow ghee",
                "Sabudana",
                "Jaggery",
                "Cashews & cardamom"
            )
        ),
        VratNutritionPlan(
            id = "karwa_chauth",
            fastName = "Karwa Chauth (Pre & Post Fast)",
            targetHydrationGlasses = 10,
            rulesSummary = "Hydrate thoroughly during pre-dawn Sargi and break the evening fast gently with warm water before rich festive dishes.",
            meals = listOf(
                VratMealSlot("Pre-Dawn Sargi", "4:30 AM", "Feni/Seviyan, Soaked Dry Fruits & Tender Coconut", "Sweet vermicelli, milk, almonds, coconut water", "Long-lasting hydration & slow energy."),
                VratMealSlot("Moonrise Break", "Evening", "Warm Water, Dates & Soft Fruit", "Plain water, 2 dates, ripe pear", "Gently wakes digestion after a dry fast."),
                VratMealSlot("Festive Dinner", "After Moonrise", "Balanced Dal, Roti, Paneer & Kheer", "Light oil, warm ghee, seasonal veggies", "Avoid fried extremes immediately after moonrise.")
            ),
            groceryItems = listOf(
                "Feni / Seviyan",
                "Coconut water",
                "Soft dates & raisins",
                "Almonds & pistachios",
                "Pears / apples"
            )
        )
    )

    val DIASPORA_HUBS: List<DiasporaCityHub> = listOf(
        DiasporaCityHub("india_delhi", "New Delhi", "India (IST)", "Asia/Kolkata", 28.6139, 77.2090, "🇮🇳"),
        DiasporaCityHub("india_mumbai", "Mumbai", "India (IST)", "Asia/Kolkata", 19.0760, 72.8777, "🇮🇳"),
        DiasporaCityHub("india_puri", "Puri / Bhubaneswar", "India (IST)", "Asia/Kolkata", 19.8135, 85.8312, "🇮🇳"),
        DiasporaCityHub("uk_london", "London", "United Kingdom", "Europe/London", 51.5072, -0.1276, "🇬🇧"),
        DiasporaCityHub("us_nyc", "New York", "United States (East)", "America/New_York", 40.7128, -74.0060, "🇺🇸"),
        DiasporaCityHub("us_sfo", "San Francisco Bay", "United States (West)", "America/Los_Angeles", 37.7749, -122.4194, "🇺🇸"),
        DiasporaCityHub("ca_toronto", "Toronto", "Canada", "America/Toronto", 43.6532, -79.3832, "🇨🇦"),
        DiasporaCityHub("ae_dubai", "Dubai", "United Arab Emirates", "Asia/Dubai", 25.2048, 55.2708, "🇦🇪"),
        DiasporaCityHub("sg_singapore", "Singapore", "Singapore", "Asia/Singapore", 1.3521, 103.8198, "🇸🇬"),
        DiasporaCityHub("au_sydney", "Sydney", "Australia", "Australia/Sydney", -33.8688, 151.2093, "🇦🇺"),
        DiasporaCityHub("nz_auckland", "Auckland", "New Zealand", "Pacific/Auckland", -36.8485, 174.7633, "🇳🇿")
    )

    fun storyForMonth(monthOneBased: Int): FestivalStoryPack =
        FESTIVAL_STORIES.minByOrNull { pack ->
            val diff = kotlin.math.abs(pack.monthHint - monthOneBased)
            minOf(diff, 12 - diff)
        } ?: FESTIVAL_STORIES.first()

    fun templesPrioritizedForState(state: IndianState): List<TempleDirectoryEntry> {
        val exact = TEMPLE_DIRECTORY.filter { it.state == state }
        val rest = TEMPLE_DIRECTORY.filter { it.state != state }
        return exact + rest
    }
}
