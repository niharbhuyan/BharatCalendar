package com.example.data.panchang

import com.example.data.holidays.PanchangInfo

enum class VratDietType(
    val id: String,
    val title: String,
    val nativeSubtitle: String,
    val tithiBadge: String,
    val linkedCategory: VratCategory
) {
    EKADASHI(
        id = "ekadashi",
        title = "Ekadashi Vrat",
        nativeSubtitle = "एकादशी फलाहार व आयुर्वेदिक आहार",
        tithiBadge = "Tithi 11 · Grain & Pulse-Free",
        linkedCategory = VratCategory.EKADASHI
    ),
    NAVRATRI(
        id = "navratri",
        title = "Navratri Vrat",
        nativeSubtitle = "नवरात्रि व्रत एवं सात्त्विक आहार",
        tithiBadge = "9-Night Shakti · Millet & Root Phalahar",
        linkedCategory = VratCategory.NAVRATRI
    ),
    SANKASHTI_CHATURTHI(
        id = "sankashti",
        title = "Sankashti Chaturthi",
        nativeSubtitle = "संकष्टी चतुर्थी उपवास व चन्द्रोदय भोग",
        tithiBadge = "Krishna Chaturthi · Moonrise Vrat",
        linkedCategory = VratCategory.SANKASHTI_CHATURTHI
    )
}

enum class AyurvedicDosha(
    val id: String,
    val label: String,
    val sanskritTitle: String,
    val balancingNote: String
) {
    TRIDOSHIC(
        id = "tridoshic",
        label = "Tridoshic",
        sanskritTitle = "त्रिदोष संतुलन",
        balancingNote = "Gentle, easily digestible Sattvic recipes balanced for Vata, Pitta, and Kapha without straining Jatharagni (digestive fire)."
    ),
    VATA(
        id = "vata",
        label = "Vata-Calm",
        sanskritTitle = "वात शमन",
        balancingNote = "Warm, unctuous desi-ghee cooked sweet roots, soaked almonds, and warm spiced milk prevent fasting dryness, fatigue, and dizziness."
    ),
    PITTA(
        id = "pitta",
        label = "Pitta-Cool",
        sanskritTitle = "पित्त शमन",
        balancingNote = "Cooling bottle gourd (lauki), coconut, pomegranate, rosewater, and fennel prevent fasting acidity, heat, and headaches."
    ),
    KAPHA(
        id = "kapha",
        label = "Kapha-Light",
        sanskritTitle = "कफ शमन",
        balancingNote = "Light, warm spiced amaranth, buckwheat, roasted makhana, and ginger-black pepper infusions prevent sluggishness during fasting."
    )
}

enum class VratMealTiming(val label: String) {
    MORNING_PHALAHAR("Morning Sankalp & Fuel"),
    MIDDAY_MEAL("Midday Sattvic Plate"),
    EVENING_PARANA("Evening / Parana Bhog"),
    HERBAL_HYDRATION("Ayurvedic Hydration")
}

data class VratFastingRecipe(
    val id: String,
    val vratType: VratDietType,
    val title: String,
    val nativeTitle: String,
    val mealTiming: VratMealTiming,
    val prepTimeMinutes: Int,
    val servings: Int,
    val doshaBenefit: AyurvedicDosha,
    val ayurvedicGunas: String,
    val ayurvedicBenefit: String,
    val summary: String,
    val ingredients: List<RecipeIngredient>,
    val steps: List<String>,
    val paranaOrOfferingNote: String
)

data class VratAyurvedicProtocol(
    val vratType: VratDietType,
    val fastingPhilosophy: String,
    val recommendedFoods: List<String>,
    val strictlyAvoidFoods: List<String>,
    val hydrationPlan: List<String>,
    val paranaProtocol: String,
    val doshaGuidance: Map<AyurvedicDosha, String>
)

data class VratDietMatchSummary(
    val activeTodayVrat: VratDietType?,
    val recommendedVrat: VratDietType,
    val matchedWindow: TrackedVratWindow?,
    val statusHeadline: String,
    val statusDetail: String
)

/**
 * Specialized Ayurvedic Diet & Sattvic Fasting Recipe Engine covering
 * Ekadashi, Navratri, and Sankashti Chaturthi Vrat observances.
 */
object VratFastingDietGuideEngine {

    val PROTOCOLS: Map<VratDietType, VratAyurvedicProtocol> = mapOf(
        VratDietType.EKADASHI to VratAyurvedicProtocol(
            vratType = VratDietType.EKADASHI,
            fastingPhilosophy = "Upvas ('dwelling near the Divine') gives the digestive tract a complete rest from heavy grains and legumes while keeping Prana calm with Laghu (light) Sattvic Phalahar until Dwadashi sunrise Parana.",
            recommendedFoods = listOf(
                "Fresh sweet seasonal fruits (papaya, pomegranate, apple, banana)",
                "Makhana (fox nuts), sabudana, singhara (water chestnut) & rajgira",
                "Bottle gourd (lauki), sweet potato, pumpkin & raw banana cooked in A2 desi ghee",
                "Sendha Namak (pink rock salt), fresh ginger, cumin, black pepper & cardamom",
                "Soaked almonds, walnuts, raisins & warm saffron-tulsi milk"
            ),
            strictlyAvoidFoods = listOf(
                "All grains & cereals (rice, wheat, oats, poha, semolina, millet rice)",
                "All pulses & beans (toor, moong, chana, urad, rajma, soy)",
                "Common iodized/sea salt, onion, garlic, mustard oil & hing",
                "Deep-fried commercial chips, stale leftovers & caffeinated sodas",
                "Honey or heavy curd at night (per classical Ayurveda Ratri-Bhojana rules)"
            ),
            hydrationPlan = listOf(
                "Dawn: Warm water with soaked Tulsi leaf after Sankalp",
                "Mid-morning: Roasted cumin-coriander (Dhania-Jeera) infused water",
                "Afternoon: Fresh tender coconut water with a pinch of Sendha Namak",
                "Evening: Ginger-fennel-cardamom herbal infusion"
            ),
            paranaProtocol = "Break the fast during the Dwadashi Parana Muhurat after sunrise with Tulsi-infused water, followed by a warm, light cooked meal (such as spiced yellow moong dal water with Amla/ginger) before heavier grains.",
            doshaGuidance = mapOf(
                AyurvedicDosha.TRIDOSHIC to "Favor warm ghee-roasted makhana, steamed sweet potato, and spaced herbal sips over cold raw salads.",
                AyurvedicDosha.VATA to "Never attempt dry Nirjala if Vata-prone; take warm cardamom-almond milk, ghee-tossed sweet potato, and ripe banana.",
                AyurvedicDosha.PITTA to "Prevent fasting hyperacidity with sweet bottle gourd soup, tender coconut water, sweet pomegranate, and fennel.",
                AyurvedicDosha.KAPHA to "Ideal day for lighter single-meal or fruit-and-makhana Phalahar seasoned with black pepper and dry ginger."
            )
        ),
        VratDietType.NAVRATRI to VratAyurvedicProtocol(
            vratType = VratDietType.NAVRATRI,
            fastingPhilosophy = "Observed at the seasonal junctions (Ritu Sandhi of Chaitra and Sharad), the 9-day Navratri Vrat gently resets Kapha-Pitta accumulation using gluten-free pseudocereals, cooling dairy, and Sattvic spices.",
            recommendedFoods = listOf(
                "Pseudocereals & millets: Kuttu (buckwheat), Singhara, Rajgira (amaranth) & Samak rice",
                "Cooling roots & gourds: bottle gourd, pumpkin, taro (arbi) & boiled potato",
                "Probiotic dairy: fresh homemade curd, buttermilk (chaas) & fresh paneer",
                "Cumin, green cardamom, cinnamon, dry ginger (saunth), mint & coriander",
                "Dry fruits: soaked figs, dates, cashews & watermelon/pumpkin seeds"
            ),
            strictlyAvoidFoods = listOf(
                "Wheat, maida, white rice, cornflour & fermented yeast breads",
                "Onion, garlic, mushrooms, heavy masalas & table salt",
                "Excessive deep-fried Kuttu puris (aggravates Pitta across 9 days)",
                "Packaged sugar sweets, artificial colors & aerated drinks"
            ),
            hydrationPlan = listOf(
                "Morning: Warm lemon-ginger or soaked fennel seed water",
                "Midday: Cumin-mint spiced buttermilk (Takra) after Phalahar lunch",
                "Afternoon: Rosewater-soaked sabja (basil seeds) or fresh pomegranate juice",
                "Night: Warm turmeric-free nutmeg-cardamom milk"
            ),
            paranaProtocol = "Conclude on Ashtami or Navami after Kanya Pujan with light Devi Bhog (suji halwa, kala chana, coconut), transitioning back to regular grains gradually over 24 hours.",
            doshaGuidance = mapOf(
                AyurvedicDosha.TRIDOSHIC to "Rotate grains daily (Samak, Rajgira, Kuttu, Sabudana) and pair dry flours with homemade curd or ghee.",
                AyurvedicDosha.VATA to "Prefer warm Rajgira porridge, ghee-glazed pumpkin halwa, and warm spiced milk instead of cold smoothies.",
                AyurvedicDosha.PITTA to "Limit heating Kuttu flour; choose cooling Samak rice, bottle gourd raita, sabudana curd bowl, and rosewater.",
                AyurvedicDosha.KAPHA to "Favor dry-roasted Kuttu chillas, spiced Samak khichdi with ginger-pepper, and skip heavy sugar/cream."
            )
        ),
        VratDietType.SANKASHTI_CHATURTHI to VratAyurvedicProtocol(
            vratType = VratDietType.SANKASHTI_CHATURTHI,
            fastingPhilosophy = "Sankashti Chaturthi honors Lord Ganesha and Chandra (Moon) from sunrise until evening Moonrise (Chandrodaya), combining mental stillness during the day with lunar-cooling Sesame, Coconut & Modak Prasad at night.",
            recommendedFoods = listOf(
                "Daytime Phalahar: sweet potato, banana, soaked nuts, pomegranate & boiled peanuts",
                "Evening Chandrodaya Bhog: Ukadiche Modak, black/white sesame (Til-Gud) & coconut",
                "Cooling lunar spices: green cardamom, nutmeg (jaiphal), cumin & saffron",
                "Dairy offerings: warm milk for Moon Arghya, homemade kheer & ghee"
            ),
            strictlyAvoidFoods = listOf(
                "Cooked grains, rice, wheat & heavy dals prior to Moonrise Darshan",
                "Onion, garlic, red chillies, excess sour tamarind & common table salt",
                "Heavy late-night overeating immediately after breaking the fast"
            ),
            hydrationPlan = listOf(
                "Morning: Cardamom-infused warm water after Ganapati Atharvashirsha",
                "Midday: Fresh sugarcane or tender coconut water for steady energy",
                "Pre-Moonrise: Jeera-coriander digestive tea to prime Agni before Prasad",
                "Post-Arghya: Small sip of warm milk or water alongside Til-Modak Bhog"
            ),
            paranaProtocol = "Wait for Chandrodaya (Moonrise), offer milk-water Arghya facing the Moon with Durva grass and Sankalp, then break the fast with a small Ukadiche Modak or Til-Gud Prasad before eating a light warm Sattvic dinner.",
            doshaGuidance = mapOf(
                AyurvedicDosha.TRIDOSHIC to "Keep daytime intake simple (fruits + sweet potato) so digestive fire welcomes warm Modak Prasad cleanly at Moonrise.",
                AyurvedicDosha.VATA to "Since waiting until 8–9:30 PM Moonrise can elevate Vata, take warm banana-chironji milk or sweet potato at midday.",
                AyurvedicDosha.PITTA to "Avoid spicy peanut mixtures while fasting; sip coriander-cardamom infusion and eat cooling steamed Modak.",
                AyurvedicDosha.KAPHA to "Keep daytime light with herbal tea and fresh papaya/apple; take 1 small til-jaggery ball at Moonrise."
            )
        )
    )

    val RECIPES: List<VratFastingRecipe> = listOf(
        // ==================== EKADASHI ====================
        VratFastingRecipe(
            id = "ekadashi_kesar_makhana_milk",
            vratType = VratDietType.EKADASHI,
            title = "Kesar Makhana & Soaked Almond Elixir",
            nativeTitle = "केसर मखाना बादाम क्षीर",
            mealTiming = VratMealTiming.MORNING_PHALAHAR,
            prepTimeMinutes = 15,
            servings = 2,
            doshaBenefit = AyurvedicDosha.VATA,
            ayurvedicGunas = "Balya (Strengthening) · Snigdha · Vata-Calming",
            ayurvedicBenefit = "Provides steady Ojas and sustained brain energy without spiking blood sugar or aggravating Vata dryness.",
            summary = "Ghee-crisped lotus seeds simmered in saffron-cardamom milk with blanched almonds and dates.",
            ingredients = listOf(
                RecipeIngredient("eka_makhana_1", "1.5 cups lotus seeds (Makhana) lightly roasted in 1 tsp A2 ghee"),
                RecipeIngredient("eka_makhana_2", "2 cups warm A2 milk (or almond milk)"),
                RecipeIngredient("eka_makhana_3", "8 overnight-soaked blanched almonds + 2 chopped dates"),
                RecipeIngredient("eka_makhana_4", "6 saffron strands + 1/4 tsp freshly crushed green cardamom")
            ),
            steps = listOf(
                "Crisp the Makhana in pure desi ghee on low heat for 4–5 minutes until crunchy, then crush half coarsely.",
                "Simmer milk with soaked saffron strands and coarsely ground soaked almonds for 5 minutes.",
                "Fold in roasted Makhana, chopped dates, and cardamom; simmer 3 minutes until creamy and soothing.",
                "Offer mentally with a Tulsi leaf (placed beside the bowl) and consume warm."
            ),
            paranaOrOfferingNote = "Ideal morning Phalahar after Sankalp; keeps Vata grounded through afternoon."
        ),
        VratFastingRecipe(
            id = "ekadashi_lauki_samak_khichdi",
            vratType = VratDietType.EKADASHI,
            title = "Satvik Lauki & Samak Temple Khichdi",
            nativeTitle = "लौकी समा चावल खिचड़ी",
            mealTiming = VratMealTiming.MIDDAY_MEAL,
            prepTimeMinutes = 25,
            servings = 2,
            doshaBenefit = AyurvedicDosha.PITTA,
            ayurvedicGunas = "Laghu (Light) · Sheeta (Cooling) · Pitta-Soothing",
            ayurvedicBenefit = "Bottle gourd cools stomach heat while barnyard millet (Samak) digests smoothly without grain heaviness.",
            summary = "Comforting grain-free barnyard millet porridge cooked with tender bottle gourd, ghee, cumin, and Sendha Namak.",
            ingredients = listOf(
                RecipeIngredient("eka_lauki_1", "1/2 cup barnyard millet (Samak / Bhagar), washed & soaked 20 min"),
                RecipeIngredient("eka_lauki_2", "1.5 cups finely diced bottle gourd (Lauki / Dudhi)"),
                RecipeIngredient("eka_lauki_3", "1 tbsp desi ghee + 1 tsp cumin seeds + 1 tsp grated fresh ginger"),
                RecipeIngredient("eka_lauki_4", "Sendha Namak (rock salt), crushed black pepper & 2 cups warm water")
            ),
            steps = listOf(
                "Warm desi ghee in a heavy pot; crackle whole cumin seeds and fragrant grated ginger for 30 seconds.",
                "Sauté diced bottle gourd for 2 minutes, then add drained Samak millet, warm water, and Sendha Namak.",
                "Cover and simmer on gentle heat for 12–14 minutes until soft, soupy, and silky.",
                "Finish with cracked black pepper and fresh coriander leaves before serving warm."
            ),
            paranaOrOfferingNote = "Note: Some traditional Ekadashi lineages avoid Samak and eat only roots/fruits—verify your Sampradaya custom."
        ),
        VratFastingRecipe(
            id = "ekadashi_singhara_sweet_potato",
            vratType = VratDietType.EKADASHI,
            title = "Singhara & Sweet Potato Jeera Chaat",
            nativeTitle = "सिंघाड़ा शकरकंद चाट",
            mealTiming = VratMealTiming.EVENING_PARANA,
            prepTimeMinutes = 20,
            servings = 2,
            doshaBenefit = AyurvedicDosha.KAPHA,
            ayurvedicGunas = "Deepana (Agni-Gentle) · Mineral-Rich · Kapha-Light",
            ayurvedicBenefit = "Water chestnut and roasted cumin stimulate gentle digestion without bloating before sunset.",
            summary = "Warm pan-crisped sweet potato and boiled water chestnut cubes tossed with roasted cumin, lemon, and pomegranate.",
            ingredients = listOf(
                RecipeIngredient("eka_chaat_1", "1 medium sweet potato (Shakarkand) + 6 boiled fresh water chestnuts (Singhara)"),
                RecipeIngredient("eka_chaat_2", "1 tsp desi ghee + 1/2 tsp roasted cumin powder + pinch black pepper"),
                RecipeIngredient("eka_chaat_3", "Sendha Namak to taste + 1 tsp fresh lemon juice"),
                RecipeIngredient("eka_chaat_4", "2 tbsp pomegranate arils + chopped fresh coriander")
            ),
            steps = listOf(
                "Cube steamed sweet potato and boiled Singhara into bite-sized pieces.",
                "Lightly crisp them in a skillet with 1 tsp desi ghee for 3–4 minutes until golden edges form.",
                "Remove from heat and toss with roasted cumin, black pepper, Sendha Namak, lemon juice, and pomegranate."
            ),
            paranaOrOfferingNote = "Consume before sunset as an energizing, light evening Phalahar plate."
        ),
        VratFastingRecipe(
            id = "ekadashi_dwadashi_parana_broth",
            vratType = VratDietType.EKADASHI,
            title = "Dwadashi Parana Spiced Moong-Amla Broth",
            nativeTitle = "द्वादशी पारणा मूँग आँवला सूप",
            mealTiming = VratMealTiming.EVENING_PARANA,
            prepTimeMinutes = 20,
            servings = 2,
            doshaBenefit = AyurvedicDosha.TRIDOSHIC,
            ayurvedicGunas = "Agni-Deepana · Tridoshic · Parana Restorative",
            ayurvedicBenefit = "Ayurvedic golden standard for breaking a 24-hour fast—rekindles digestive enzymes gently on Dwadashi morning.",
            summary = "Clear spiced split yellow moong water enriched with fresh Amla (Indian gooseberry), ginger, and ghee-cumin tadka.",
            ingredients = listOf(
                RecipeIngredient("eka_parana_1", "1/3 cup split yellow moong dal, washed & soaked 30 min"),
                RecipeIngredient("eka_parana_2", "1 fresh deseeded Amla (or 1 tsp dried Amla) + 1/2 tsp grated ginger"),
                RecipeIngredient("eka_parana_3", "2.5 cups water + 1/4 tsp turmeric + Sendha Namak"),
                RecipeIngredient("eka_parana_4", "1 tsp desi ghee + 1/2 tsp cumin seeds + 2 Tulsi leaves (for Parana sip)")
            ),
            steps = listOf(
                "At Dwadashi Parana Muhurat, first break fast with warm water and Tulsi leaf.",
                "Simmer soaked yellow moong dal with water, chopped Amla, turmeric, and ginger for 15 minutes until completely soft.",
                "Strain or lightly whisk into a thin golden broth, season with Sendha Namak, and temper with ghee-crackled cumin."
            ),
            paranaOrOfferingNote = "Specifically for Dwadashi Parana morning (contains moong dal, so NOT eaten on Ekadashi day itself)."
        ),

        // ==================== NAVRATRI ====================
        VratFastingRecipe(
            id = "navratri_rajgira_pumpkin_halwa",
            vratType = VratDietType.NAVRATRI,
            title = "Rajgira & Red Pumpkin Saffron Halwa",
            nativeTitle = "राजगीरा कद्दू केसर हलवा",
            mealTiming = VratMealTiming.MORNING_PHALAHAR,
            prepTimeMinutes = 25,
            servings = 3,
            doshaBenefit = AyurvedicDosha.VATA,
            ayurvedicGunas = "Brumhana (Nourishing) · Sattvic · High-Calcium",
            ayurvedicBenefit = "Amaranth (Rajgira) is rich in bioavailable calcium and iron while sweet pumpkin grounds seasonal autumn/spring Vata.",
            summary = "Warm Devi Bhog pudding combining nutty toasted amaranth flour, sweet yellow pumpkin, jaggery, and cardamom.",
            ingredients = listOf(
                RecipeIngredient("nav_halwa_1", "1/2 cup Rajgira (amaranth) flour + 1 cup grated sweet yellow pumpkin"),
                RecipeIngredient("nav_halwa_2", "2 tbsp pure desi ghee + 1.5 cups warm milk or water"),
                RecipeIngredient("nav_halwa_3", "1/3 cup organic jaggery (or rock sugar/Mishri)"),
                RecipeIngredient("nav_halwa_4", "1/2 tsp cardamom + saffron strands + toasted cashews")
            ),
            steps = listOf(
                "Roast Rajgira flour in 1.5 tbsp desi ghee on low heat for 4 minutes until fragrant and golden.",
                "Add grated pumpkin and sauté 3 minutes until softened, then slowly pour in warm milk/water while stirring.",
                "Cover and cook 5 minutes; fold in melted jaggery, saffron, cardamom, and ghee-toasted cashews until glossy."
            ),
            paranaOrOfferingNote = "Excellent warm morning Bhog after Durga Chalisa or Kalash Aarti."
        ),
        VratFastingRecipe(
            id = "navratri_kuttu_chilla_chutney",
            vratType = VratDietType.NAVRATRI,
            title = "Crispy Kuttu-Lauki Chilla & Mint Chutney",
            nativeTitle = "कुट्टू लौकी चीला व पुदीना चटनी",
            mealTiming = VratMealTiming.MIDDAY_MEAL,
            prepTimeMinutes = 20,
            servings = 2,
            doshaBenefit = AyurvedicDosha.KAPHA,
            ayurvedicGunas = "Ushna-Balanced · High-Protein · Non-Fried",
            ayurvedicBenefit = "Pairing warming buckwheat (Kuttu) with cooling grated bottle gourd prevents overheating while delivering crisp texture without deep-frying.",
            summary = "Savory griddle pancakes of buckwheat flour, grated bottle gourd, ginger, and fresh coriander served with cooling mint-coconut dip.",
            ingredients = listOf(
                RecipeIngredient("nav_chilla_1", "1 cup Kuttu (buckwheat) flour + 3/4 cup finely grated Lauki (bottle gourd)"),
                RecipeIngredient("nav_chilla_2", "1 grated small boiled potato (binder) + ginger + green chilli + coriander"),
                RecipeIngredient("nav_chilla_3", "Sendha Namak + 1/2 tsp roasted cumin + 2 tsp desi ghee for pan cooking"),
                RecipeIngredient("nav_chilla_4", "Mint-coconut chutney: fresh mint, grated coconut, lemon juice & Sendha Namak")
            ),
            steps = listOf(
                "Whisk Kuttu flour, grated bottle gourd, mashed potato, ginger, cumin, Sendha Namak, and water into a pourable batter.",
                "Spread onto a warm ghee-brushed skillet and cook 3 minutes per side until crisp golden.",
                "Blend fresh mint leaves, coconut, lemon juice, and Sendha Namak with a splash of water for a Pitta-safe chutney."
            ),
            paranaOrOfferingNote = "Healthy pan-cooked alternative to heavy fried Kuttu puris during 9-day fasting."
        ),
        VratFastingRecipe(
            id = "navratri_sabudana_pomegranate_curd",
            vratType = VratDietType.NAVRATRI,
            title = "Cooling Sabudana & Pomegranate Curd Bowl",
            nativeTitle = "साबूदाना अनार दही बाउल",
            mealTiming = VratMealTiming.EVENING_PARANA,
            prepTimeMinutes = 15,
            servings = 2,
            doshaBenefit = AyurvedicDosha.PITTA,
            ayurvedicGunas = "Sheeta · Grahi · Probiotic Digestive Cool",
            ayurvedicBenefit = "Soothes gastric heat during Sharad (autumn) Navratri and restores healthy gut flora.",
            summary = "Lightly steamed fluffy tapioca pearls folded into whisked fresh curd with pomegranate arils, cucumber, and roasted cumin.",
            ingredients = listOf(
                RecipeIngredient("nav_curd_1", "3/4 cup soaked Sabudana pearls, steamed softly for 5 min & cooled"),
                RecipeIngredient("nav_curd_2", "1 cup fresh sweet homemade curd (Dahi), whisked smooth"),
                RecipeIngredient("nav_curd_3", "1/3 cup fresh pomegranate seeds + 1/4 cup finely diced cucumber"),
                RecipeIngredient("nav_curd_4", "1/2 tsp roasted jeera powder + Sendha Namak + fresh mint leaves")
            ),
            steps = listOf(
                "Steam soaked Sabudana pearls gently over boiling water for 5 minutes until translucent and cool to room temp.",
                "Whisk fresh curd with a pinch of Sendha Namak and roasted cumin powder.",
                "Fold in cooled Sabudana, pomegranate seeds, cucumber, and mint; serve immediately before dusk."
            ),
            paranaOrOfferingNote = "Per Ayurveda, enjoy curd bowls in daytime or late afternoon rather than late at night."
        ),
        VratFastingRecipe(
            id = "navratri_tulsi_rose_sherbet",
            vratType = VratDietType.NAVRATRI,
            title = "Rosewater, Sabja & Fennel Cooling Sherbet",
            nativeTitle = "गुलाब सब्जा व सौंफ शर्बत",
            mealTiming = VratMealTiming.HERBAL_HYDRATION,
            prepTimeMinutes = 10,
            servings = 2,
            doshaBenefit = AyurvedicDosha.PITTA,
            ayurvedicGunas = "Hridya (Heart-Soothing) · Sheeta · Hydrating",
            ayurvedicBenefit = "Prevents fasting dehydration, headache, and afternoon energy dips without refined sugar crashes.",
            summary = "Aromatic fennel-infused hydrating tonic with soaked basil seeds (Sabja), edible rosewater, and rock sugar (Mishri).",
            ingredients = listOf(
                RecipeIngredient("nav_drink_1", "1 tbsp sweet basil seeds (Sabja) soaked 15 min in water"),
                RecipeIngredient("nav_drink_2", "1 tbsp crushed fennel seeds (Saunf) steeped & strained"),
                RecipeIngredient("nav_drink_3", "2 tsp pure edible rosewater + 1 tbsp powdered Mishri (rock candy)"),
                RecipeIngredient("nav_drink_4", "2 cups cool earthen-pot water + 2 crushed Tulsi leaves")
            ),
            steps = listOf(
                "Steep lightly crushed fennel seeds in 1/2 cup warm water for 10 minutes, strain, and cool.",
                "Combine fennel infusion with cool water, dissolved Mishri, rosewater, and swollen Sabja seeds.",
                "Garnish with fresh Tulsi leaves and sip slowly mid-afternoon."
            ),
            paranaOrOfferingNote = "Caffeine-free electrolyte refresher suitable across all nine Navratri days."
        ),

        // ==================== SANKASHTI CHATURTHI ====================
        VratFastingRecipe(
            id = "sankashti_banana_chironji_shake",
            vratType = VratDietType.SANKASHTI_CHATURTHI,
            title = "Chironji, Banana & Cardamom Ojas Milk",
            nativeTitle = "चिरौंजी केला इलायची पेय",
            mealTiming = VratMealTiming.MORNING_PHALAHAR,
            prepTimeMinutes = 10,
            servings = 2,
            doshaBenefit = AyurvedicDosha.VATA,
            ayurvedicGunas = "Ojas-Vardhak · Sustaining · Vata-Grounding",
            ayurvedicBenefit = "Nourishing ripe banana and chironji nuts stabilize energy through the long daytime wait until Moonrise.",
            summary = "Velvety lukewarm milk blended with ripe banana, ghee-warmed chironji seeds, dates, and nutmeg.",
            ingredients = listOf(
                RecipeIngredient("sank_milk_1", "2 ripe cardamom bananas (Elaichi Kela) + 2 cups lukewarm A2 milk"),
                RecipeIngredient("sank_milk_2", "1 tbsp Chironji (charoli nuts) + 4 soaked dates"),
                RecipeIngredient("sank_milk_3", "1/4 tsp green cardamom + tiny pinch grated nutmeg (Jaiphal)"),
                RecipeIngredient("sank_milk_4", "1 tsp desi ghee for lightly toasting Chironji")
            ),
            steps = listOf(
                "Warm Chironji nuts in 1 tsp desi ghee for 60 seconds until aromatic.",
                "Blend lukewarm milk with ripe bananas, pitted dates, cardamom, and nutmeg until frothy.",
                "Top with warm toasted Chironji nuts and take after morning Ganapati Puja."
            ),
            paranaOrOfferingNote = "Sustains blood sugar cleanly when Moonrise falls late in the evening."
        ),
        VratFastingRecipe(
            id = "sankashti_shakarkand_thalipeeth",
            vratType = VratDietType.SANKASHTI_CHATURTHI,
            title = "Upvas Sweet Potato & Peanut Thalipeeth",
            nativeTitle = "उपवास रताळ्याचे थालीपीठ",
            mealTiming = VratMealTiming.MIDDAY_MEAL,
            prepTimeMinutes = 25,
            servings = 2,
            doshaBenefit = AyurvedicDosha.TRIDOSHIC,
            ayurvedicGunas = "Balya · Fiber-Rich · Slow-Release Energy",
            ayurvedicBenefit = "Complex carbohydrates from sweet potato and rajgira bind smoothly with roasted peanuts for lasting midday satiety.",
            summary = "Traditional Maharashtrian Sankashti fasting flatbread patted by hand from boiled sweet potato, Rajgira flour, peanuts, and cumin.",
            ingredients = listOf(
                RecipeIngredient("sank_thal_1", "1 cup mashed boiled sweet potato (Ratali / Shakarkand)"),
                RecipeIngredient("sank_thal_2", "1/2 cup Rajgira or Singhara flour + 3 tbsp coarsely crushed roasted peanuts"),
                RecipeIngredient("sank_thal_3", "1/2 tsp cumin seeds + 1 tsp grated ginger + green chilli + chopped coriander"),
                RecipeIngredient("sank_thal_4", "Sendha Namak + 2 tsp desi ghee for roasting")
            ),
            steps = listOf(
                "Knead mashed sweet potato, Rajgira flour, crushed peanuts, cumin, ginger, coriander, and Sendha Namak into a soft dough.",
                "Pat dough into thin discs on a wet cloth or parchment with a small hole in the center.",
                "Cook on a hot skillet with desi ghee for 3 minutes per side until crisp and golden."
            ),
            paranaOrOfferingNote = "Serve warm with homemade sweet curd as a sustaining midday Sankashti meal."
        ),
        VratFastingRecipe(
            id = "sankashti_chandrodaya_modak_til",
            vratType = VratDietType.SANKASHTI_CHATURTHI,
            title = "Chandrodaya Ukadiche Modak & Black-Til Bhog",
            nativeTitle = "चन्द्रोदय उकडीचे मोदक व तीळ प्रसाद",
            mealTiming = VratMealTiming.EVENING_PARANA,
            prepTimeMinutes = 35,
            servings = 4,
            doshaBenefit = AyurvedicDosha.VATA,
            ayurvedicGunas = "Sattvic · Steamed · Lunar Vata-Pacifying",
            ayurvedicBenefit = "Steamed rice-coconut dumplings with nutmeg and sesame soothe post-fasting Vata after evening Moonrise Arghya.",
            summary = "Lord Ganesha's sacred steamed coconut-jaggery Modaks paired with toasted sesame-jaggery energy bites for breaking the fast at Moonrise.",
            ingredients = listOf(
                RecipeIngredient("sank_modak_1", "1 cup fine fragrant rice flour + 1 cup boiling water + 1 tsp ghee"),
                RecipeIngredient("sank_modak_2", "1 cup fresh grated coconut + 3/4 cup organic jaggery"),
                RecipeIngredient("sank_modak_3", "2 tbsp toasted sesame seeds (Til) + 1/2 tsp cardamom & grated nutmeg")
            ),
            steps = listOf(
                "Slow-cook grated coconut, jaggery, toasted sesame, cardamom, and nutmeg for 6 minutes until glossy.",
                "Stir rice flour into boiling water with ghee, rest 5 minutes, and knead into a pliable warm dough.",
                "Shape fluted Modak cups, fill with sweet coconut-til Saran, pinch peaks, and steam 12 minutes; offer after Chandrodaya Arghya."
            ),
            paranaOrOfferingNote = "Offer 21 or 5 Modaks with Durva grass upon Chandra Darshan before breaking the fast."
        ),
        VratFastingRecipe(
            id = "sankashti_jeera_coriander_elixir",
            vratType = VratDietType.SANKASHTI_CHATURTHI,
            title = "Jeera-Dhania-Cardamom Pre-Moonrise Tea",
            nativeTitle = "जीरा धनिया इलायची काढ़ा",
            mealTiming = VratMealTiming.HERBAL_HYDRATION,
            prepTimeMinutes = 8,
            servings = 2,
            doshaBenefit = AyurvedicDosha.PITTA,
            ayurvedicGunas = "Ama-Pachana · Pitta-Safe · Agni Primer",
            ayurvedicBenefit = "Prevents evening acidity and primes digestive enzymes 30 minutes before Moonrise Bhog.",
            summary = "Gentle aromatic decoction of lightly crushed coriander seeds, cumin, and green cardamom pods.",
            ingredients = listOf(
                RecipeIngredient("sank_tea_1", "1 tsp whole coriander seeds (Dhania) + 1/2 tsp cumin seeds (Jeera)"),
                RecipeIngredient("sank_tea_2", "2 lightly crushed green cardamom pods + 2 thin slices fresh ginger"),
                RecipeIngredient("sank_tea_3", "2.5 cups water + optional 1/2 tsp Mishri or jaggery")
            ),
            steps = listOf(
                "Lightly crush coriander, cumin, and cardamom pods in a mortar.",
                "Simmer spices and ginger in water for 5–6 minutes until fragrant and golden.",
                "Strain into cups and sip warm 20–30 minutes before evening Moonrise Arghya."
            ),
            paranaOrOfferingNote = "Keeps stomach comfortable if Chandrodaya occurs late at night."
        )
    )

    fun filterRecipes(
        vratType: VratDietType,
        doshaFilter: AyurvedicDosha? = null
    ): List<VratFastingRecipe> {
        return RECIPES.filter { recipe ->
            val vratMatches = recipe.vratType == vratType
            val doshaMatches = doshaFilter == null ||
                doshaFilter == AyurvedicDosha.TRIDOSHIC ||
                recipe.doshaBenefit == doshaFilter ||
                recipe.doshaBenefit == AyurvedicDosha.TRIDOSHIC
            vratMatches && doshaMatches
        }
    }

    fun protocolFor(vratType: VratDietType): VratAyurvedicProtocol {
        return PROTOCOLS.getValue(vratType)
    }

    /**
     * Inspects today's Panchang Tithi & upcoming Vrat schedule to determine if today is
     * Ekadashi, Navratri, or Sankashti Chaturthi, or which of the three arrives next.
     */
    fun detectActiveOrNearestVrat(
        panchang: PanchangInfo,
        vratWindows: List<TrackedVratWindow>,
        selectedDateIso: String
    ): VratDietMatchSummary {
        val exactTodayWindow = vratWindows.firstOrNull { window ->
            window.dateIso == selectedDateIso && (
                window.category == VratCategory.EKADASHI ||
                    window.category == VratCategory.NAVRATRI ||
                    window.category == VratCategory.SANKASHTI_CHATURTHI
                )
        }

        val tithiName = panchang.tithiName
        val pakshaName = panchang.pakshaName
        val tithiNum = panchang.tithiNumber
        val tithiIdx = panchang.tithiIndex

        val activeFromTithi: VratDietType? = when {
            exactTodayWindow != null -> dietTypeForCategory(exactTodayWindow.category)
            tithiNum == 11 || tithiIdx == 10 || tithiIdx == 25 || tithiName.contains("Ekadashi", ignoreCase = true) ->
                VratDietType.EKADASHI
            tithiIdx == 18 || (
                (tithiNum == 4 || tithiName.contains("Chaturthi", ignoreCase = true)) &&
                    pakshaName.contains("Krishna", ignoreCase = true)
                ) ->
                VratDietType.SANKASHTI_CHATURTHI
            else -> null
        }

        if (activeFromTithi != null) {
            val paranaNote = exactTodayWindow?.paranaWindowLabel?.let { " · Window: $it" }.orEmpty()
            return VratDietMatchSummary(
                activeTodayVrat = activeFromTithi,
                recommendedVrat = activeFromTithi,
                matchedWindow = exactTodayWindow,
                statusHeadline = "Active Vrat Day: ${activeFromTithi.title}",
                statusDetail = "${panchang.pakshaName} ${panchang.tithiName}$paranaNote"
            )
        }

        val nextSpecialized = vratWindows.firstOrNull { window ->
            window.category == VratCategory.EKADASHI ||
                window.category == VratCategory.NAVRATRI ||
                window.category == VratCategory.SANKASHTI_CHATURTHI
        }

        if (nextSpecialized != null) {
            val mapped = dietTypeForCategory(nextSpecialized.category)
            val daysLabel = when (nextSpecialized.daysFromToday) {
                0 -> "today"
                1 -> "tomorrow"
                else -> "in ${nextSpecialized.daysFromToday} days"
            }
            return VratDietMatchSummary(
                activeTodayVrat = null,
                recommendedVrat = mapped,
                matchedWindow = nextSpecialized,
                statusHeadline = "Next Fast: ${nextSpecialized.title} ($daysLabel)",
                statusDetail = "${nextSpecialized.dateIso} · ${nextSpecialized.paranaWindowLabel}"
            )
        }

        return VratDietMatchSummary(
            activeTodayVrat = null,
            recommendedVrat = VratDietType.EKADASHI,
            matchedWindow = null,
            statusHeadline = "Vrat Phalahar & Ayurvedic Diet Planner",
            statusDetail = "Switch between Ekadashi, Navratri & Sankashti Chaturthi protocols"
        )
    }

    private fun dietTypeForCategory(category: VratCategory): VratDietType = when (category) {
        VratCategory.EKADASHI -> VratDietType.EKADASHI
        VratCategory.NAVRATRI -> VratDietType.NAVRATRI
        VratCategory.SANKASHTI_CHATURTHI -> VratDietType.SANKASHTI_CHATURTHI
        else -> VratDietType.EKADASHI
    }
}
