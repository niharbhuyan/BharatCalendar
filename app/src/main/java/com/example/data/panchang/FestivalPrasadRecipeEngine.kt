package com.example.data.panchang

enum class PrasadRecipeCategory(val label: String) {
    ALL("All Recipes"),
    ODIA_PITHA_BHOGA("Odia Pitha & Bhoga"),
    EKADASHI_VRAT("Ekadashi & Vrat"),
    PAN_INDIA_PRASAD("Pan-India Prasad")
}

data class RecipeIngredient(
    val id: String,
    val label: String
)

data class FestivalPrasadRecipe(
    val id: String,
    val title: String,
    val nativeTitle: String,
    val category: PrasadRecipeCategory,
    val linkedFestivals: String,
    val region: String,
    val prepTimeLabel: String,
    val isSatvikFastingFriendly: Boolean,
    val summary: String,
    val ingredients: List<RecipeIngredient>,
    val steps: List<String>
)

/**
 * Pure JVM guide of authentic Indian festive Prasad, Odia Pitha & Srimandira Bhoga,
 * and Satvik Ekadashi Phalahar recipes with persisted ingredient checklist support.
 */
object FestivalPrasadRecipeEngine {

    val RECIPES: List<FestivalPrasadRecipe> = listOf(
        FestivalPrasadRecipe(
            id = "odia_poda_pitha",
            title = "Traditional Odia Poda Pitha",
            nativeTitle = "ଓଡ଼ିଆ ପୋଡ଼ ପିଠା",
            category = PrasadRecipeCategory.ODIA_PITHA_BHOGA,
            linkedFestivals = "Raja Parba · Kartika Purnima · Pahili Raja",
            region = "Odisha",
            prepTimeLabel = "65 min",
            isSatvikFastingFriendly = false,
            summary = "Slow-caramelized fermented rice and black-gram cake studded with coconut, jaggery, cardamom, and black pepper.",
            ingredients = listOf(
                RecipeIngredient("poda_rice", "2 cups parboiled rice + 1 cup urad dal (soaked & ground)"),
                RecipeIngredient("poda_jaggery", "1.25 cups grated palm or sugarcane jaggery (Guda)"),
                RecipeIngredient("poda_coconut", "1 cup freshly grated & thinly sliced coconut"),
                RecipeIngredient("poda_spices", "1 tsp crushed green cardamom, ginger & cracked black pepper"),
                RecipeIngredient("poda_ghee", "3 tbsp pure desi ghee + banana leaf for lining")
            ),
            steps = listOf(
                "Soak rice and urad dal separately for 6 hours, grind to a thick fluffy batter, and ferment overnight.",
                "Fold melted jaggery, coconut slices, grated ginger, cardamom, cashews, and crushed black pepper into the batter.",
                "Line a heavy-bottomed pan with ghee-brushed banana leaves, pour in the batter, and cook covered on low heat for 45–50 minutes until the crust turns rich caramelized brown.",
                "Rest 15 minutes before slicing into warm wedges and offering as Naivedyam."
            )
        ),
        FestivalPrasadRecipe(
            id = "odia_enduri_pitha",
            title = "Haladi Patra Enduri Pitha",
            nativeTitle = "ହଳଦୀ ପତ୍ର ଏଣ୍ଡୁରି ପିଠା",
            category = PrasadRecipeCategory.ODIA_PITHA_BHOGA,
            linkedFestivals = "Prathamastami · Margashirsha Puja",
            region = "Odisha (Puri & Coastal Odisha)",
            prepTimeLabel = "35 min",
            isSatvikFastingFriendly = false,
            summary = "Aromatic steamed rice-lentil parcels wrapped inside fresh turmeric leaves with sweet coconut-chhena-jaggery filling.",
            ingredients = listOf(
                RecipeIngredient("enduri_leaves", "10–12 fresh washed turmeric leaves (Haladi Patra)"),
                RecipeIngredient("enduri_batter", "2 cups fermented rice & urad dal batter with a pinch of rock salt"),
                RecipeIngredient("enduri_stuffing", "1.5 cups grated coconut + 1/2 cup fresh Chhena + 3/4 cup jaggery"),
                RecipeIngredient("enduri_cardamom", "1/2 tsp cardamom & black pepper powder")
            ),
            steps = listOf(
                "Slow-cook grated coconut, jaggery, fresh chhena, and cardamom until the sweet stuffing (Pura) thickens.",
                "Spread a ladle of batter lengthwise over each turmeric leaf, place a strip of stuffing in the center, and fold lengthwise.",
                "Steam the turmeric leaf parcels for 12–15 minutes until fragrant and firm.",
                "Peel back the turmeric leaf to enjoy the delicate herbal aroma during Prathamastami blessings."
            )
        ),
        FestivalPrasadRecipe(
            id = "odia_manda_pitha",
            title = "Manabasa Manda Pitha",
            nativeTitle = "ମାଣବସା ମଣ୍ଡା ପିଠା",
            category = PrasadRecipeCategory.ODIA_PITHA_BHOGA,
            linkedFestivals = "Manabasa Gurubara · Kumar Purnima",
            region = "Odisha",
            prepTimeLabel = "30 min",
            isSatvikFastingFriendly = true,
            summary = "Soft steamed rice-flour dumplings filled with spiced jaggery coconut offered to Maa Mahalakshmi on Margashirsha Thursdays.",
            ingredients = listOf(
                RecipeIngredient("manda_flour", "2 cups fine rice flour + 2 cups boiling water + 1 tsp ghee"),
                RecipeIngredient("manda_coconut", "1.5 cups freshly grated coconut"),
                RecipeIngredient("manda_jaggery", "3/4 cup jaggery + 1/2 tsp crushed cardamom & camphor pinch")
            ),
            steps = listOf(
                "Stir rice flour into boiling water with ghee and a pinch of salt, cover 5 minutes, then knead into a smooth warm dough.",
                "Caramelize grated coconut with jaggery and cardamom until lightly dry.",
                "Shape dough into small cups, fill with sweet coconut Pura, seal smoothly into round dumplings, and steam for 12 minutes."
            )
        ),
        FestivalPrasadRecipe(
            id = "srimandira_khechedi_dalma",
            title = "Srimandira Satvik Khechedi & Dalma",
            nativeTitle = "ଶ୍ରୀମନ୍ଦିର ଖେଚୁଡ଼ି ଓ ଡାଲମା",
            category = PrasadRecipeCategory.ODIA_PITHA_BHOGA,
            linkedFestivals = "Rath Yatra · Snana Purnima · Daily Bhoga",
            region = "Puri, Odisha",
            prepTimeLabel = "40 min",
            isSatvikFastingFriendly = true,
            summary = "Pure no-onion, no-garlic Chhappan Bhoga style aromatic ghee rice-moong khichdi paired with temple vegetable Dalma.",
            ingredients = listOf(
                RecipeIngredient("bhoga_rice", "1 cup fragrant Gobindobhog / Arua rice + 1/2 cup roasted moong dal"),
                RecipeIngredient("bhoga_veggies", "Cubed pumpkin, raw banana, yam, sweet potato & toor dal (for Dalma)"),
                RecipeIngredient("bhoga_spices", "Desi ghee, cumin, cinnamon, bay leaf, grated ginger, hing & roasted jeera-chilli powder"),
                RecipeIngredient("bhoga_coconut", "3 tbsp freshly grated coconut + rock salt")
            ),
            steps = listOf(
                "Simmer soaked fragrant rice and lightly roasted moong dal with ghee, cinnamon, clove, ginger, and turmeric until fluffy.",
                "Cook toor dal with seasonal Satvik root vegetables (no onion/garlic), turmeric, and rock salt until tender.",
                "Temper Dalma with pure ghee, whole cumin, and hing; finish with grated coconut and roasted cumin powder before offering with Tulsi leaves."
            )
        ),
        FestivalPrasadRecipe(
            id = "ekadashi_sabudana_khichdi",
            title = "Ekadashi Satvik Sabudana Khichdi & Makhana Kheer",
            nativeTitle = "एकादशी साबूदाना खिचड़ी एवं मखाना खीर",
            category = PrasadRecipeCategory.EKADASHI_VRAT,
            linkedFestivals = "All 24 Ekadashis · Maha Shivaratri · Navratri Vrat",
            region = "Pan-India",
            prepTimeLabel = "25 min",
            isSatvikFastingFriendly = true,
            summary = "Grain-free Phalahar meal using pearl tapioca, roasted peanuts, rock salt (Sendha Namak), and saffron fox-nut kheer.",
            ingredients = listOf(
                RecipeIngredient("vrat_sabudana", "1 cup soaked drained Sabudana (4–5 hrs) + 1/2 cup crushed roasted peanuts"),
                RecipeIngredient("vrat_potato", "1 diced boiled potato + 1 tsp cumin + green chilli + curry leaves + Sendha Namak"),
                RecipeIngredient("vrat_makhana", "1 cup ghee-roasted Makhana (fox nuts) + 2 cups milk + saffron & cardamom")
            ),
            steps = listOf(
                "Toss well-drained Sabudana pearls with coarsely crushed roasted peanuts and Sendha Namak so pearls stay non-sticky.",
                "Sauté cumin, green chilli, and diced potato in pure ghee, fold in Sabudana, and cover 4 minutes until translucent; finish with lemon juice.",
                "Simmer ghee-roasted Makhana in milk with saffron strands, cardamom, and jaggery/sugar for a soothing Ekadashi Phalahar sweet."
            )
        ),
        FestivalPrasadRecipe(
            id = "ukadiche_modak",
            title = "Ukadiche Modak (Steamed Coconut Dumplings)",
            nativeTitle = "उकडीचे मोदक",
            category = PrasadRecipeCategory.PAN_INDIA_PRASAD,
            linkedFestivals = "Ganesh Chaturthi · Sankashti Chaturthi",
            region = "Maharashtra & Pan-India",
            prepTimeLabel = "40 min",
            isSatvikFastingFriendly = true,
            summary = "Lord Ganesha's beloved fluted rice-flour dumplings filled with cardamom-nutmeg coconut jaggery.",
            ingredients = listOf(
                RecipeIngredient("modak_flour", "1.5 cups fine Ambemohar / rice flour + 1.5 cups water + 1 tsp ghee"),
                RecipeIngredient("modak_coconut", "1.5 cups freshly grated coconut + 1 cup organic jaggery"),
                RecipeIngredient("modak_spice", "1/2 tsp cardamom + freshly grated nutmeg + 1 tbsp roasted poppy seeds")
            ),
            steps = listOf(
                "Cook coconut, jaggery, poppy seeds, cardamom, and nutmeg until glossy and moist.",
                "Prepare hot-water rice flour dough (Ukad) and knead smoothly while warm.",
                "Shape fluted petals by hand, spoon sweet stuffing inside, pinch into a peak, and steam 12 minutes; drizzle pure ghee before offering."
            )
        ),
        FestivalPrasadRecipe(
            id = "sakkarai_pongal",
            title = "Sakkarai Pongal (Sweet Harvest Rice)",
            nativeTitle = "சர்க்கரைப் பொங்கல்",
            category = PrasadRecipeCategory.PAN_INDIA_PRASAD,
            linkedFestivals = "Thai Pongal · Makar Sankranti · Navratri",
            region = "Tamil Nadu & South India",
            prepTimeLabel = "35 min",
            isSatvikFastingFriendly = true,
            summary = "Festive new-harvest rice and moong dal simmered with dark jaggery, edible camphor, ghee-fried cashews, and raisins.",
            ingredients = listOf(
                RecipeIngredient("pongal_rice", "1 cup raw rice + 1/3 cup yellow moong dal"),
                RecipeIngredient("pongal_jaggery", "1.25 cups dark jaggery melted and strained"),
                RecipeIngredient("pongal_ghee", "4 tbsp desi ghee + cashews + raisins + cardamom + tiny pinch edible camphor (Pachai Karpooram)")
            ),
            steps = listOf(
                "Dry-roast moong dal lightly, combine with washed rice, and cook softly with milk and water until creamy.",
                "Fold in strained warm jaggery syrup and simmer gently until glossy.",
                "Pour sizzling ghee-fried cashews, raisins, cardamom, and a whisper of edible camphor over the Pongal before Surya Naivedyam."
            )
        ),
        FestivalPrasadRecipe(
            id = "til_gud_ladoo",
            title = "Sankranti Til-Gud Ladoo",
            nativeTitle = "तिल गुड़ लड्डू / ରାଶି ଲଡୁ",
            category = PrasadRecipeCategory.PAN_INDIA_PRASAD,
            linkedFestivals = "Makar Sankranti · Lohri · Sakat Chauth",
            region = "Pan-India",
            prepTimeLabel = "25 min",
            isSatvikFastingFriendly = true,
            summary = "Warming winter harvest spheres of toasted white sesame seeds, peanuts, and fragrant jaggery.",
            ingredients = listOf(
                RecipeIngredient("til_sesame", "1.5 cups white sesame seeds (Til) + 1/4 cup crushed roasted peanuts"),
                RecipeIngredient("til_jaggery", "1.25 cups soft sticky jaggery (Chikki Gud)"),
                RecipeIngredient("til_ghee", "1 tbsp desi ghee + 1/2 tsp cardamom powder")
            ),
            steps = listOf(
                "Dry-roast white sesame seeds on low heat until puffed and nutty.",
                "Melt jaggery with 1 tbsp ghee until bubbly and soft-ball stage.",
                "Quickly fold in warm sesame, peanuts, and cardamom; grease palms lightly and shape round ladoos while warm."
            )
        )
    )

    fun filterRecipes(
        category: PrasadRecipeCategory,
        fastingOnly: Boolean = false
    ): List<FestivalPrasadRecipe> {
        return RECIPES.filter { recipe ->
            val catOk = category == PrasadRecipeCategory.ALL || recipe.category == category
            val fastOk = !fastingOnly || recipe.isSatvikFastingFriendly
            catOk && fastOk
        }
    }
}
