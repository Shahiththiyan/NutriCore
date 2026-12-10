package com.nutricore.app.domain.model

enum class SuperfoodBrowseGroup(val label: String) {
    ALL("All"),
    FRUITS("Fruits"),
    VEGETABLES("Vegetables"),
    MEATS("Meats"),
    SEAFOOD("Seafood"),
    DAIRY_EGGS("Eggs & Dairy"),
    SEEDS_NUTS("Seeds & Nuts"),
    GRAINS_PULSES("Grains & Pulses"),
    GREENS_SPICES("Greens & Spices")
}

data class SuperfoodRichInfo(
    val group: SuperfoodBrowseGroup,
    val benefits: List<String>,
    val bestTimeToEat: String,
    val smartPairing: String,
    val portionTip: String,
    val extraMicronutrients: List<String>
)

object SuperfoodKnowledgeBank {

    fun infoFor(sf: Superfood): SuperfoodRichInfo {
        return byId[sf.id] ?: byFoodId[sf.foodId] ?: fallback(sf)
    }

    fun groupFor(sf: Superfood): SuperfoodBrowseGroup = infoFor(sf).group

    /**
     * Science-weighted Nutrient Density Score (1–100) so the highest nutritional-value
     * foods appear first in both "All" and every category tab.
     */
    fun nutrientDensityScore(sf: Superfood): Int {
        val magPts = ((sf.magnesiumMg / 350.0) * 100.0).coerceAtMost(35.0) * 0.75
        val zincPts = ((sf.zincMg / 10.0) * 100.0).coerceAtMost(35.0) * 0.75
        val proPts = ((sf.proteinG / 60.0) * 100.0).coerceAtMost(32.0) * 0.55
        val ironPts = ((sf.ironMg / 14.0) * 100.0).coerceAtMost(32.0) * 0.55
        val fibPts = ((sf.fiberG / 30.0) * 100.0).coerceAtMost(28.0) * 0.55
        val calcPts = ((sf.calciumMg / 1000.0) * 100.0).coerceAtMost(25.0) * 0.45
        val potPts = ((sf.potassiumMg / 3400.0) * 100.0).coerceAtMost(24.0) * 0.35
        val vitCPts = ((sf.vitaminCMg / 90.0) * 100.0).coerceAtMost(26.0) * 0.40
        val b12Pts = ((sf.vitaminB12Mcg / 2.4) * 100.0).coerceAtMost(25.0) * 0.50
        val vitDPts = ((sf.vitaminDMcg / 15.0) * 100.0).coerceAtMost(25.0) * 0.50
        // Credit vitamin-C / vitamin-A / folate / antioxidant / omega-3 / selenium champions
        val bonusPts = when (sf.id) {
            "super_beef_liver", "super_chicken_liver", "super_goat_liver", "super_oyster", "super_mackerel", "super_mathi",
            "super_pumpkin_seeds", "super_spinach_kale", "super_murungai", "super_lentils_chickpeas", "super_soya" -> 16.0
            "super_salmon", "super_eggs", "super_chia", "super_crab", "super_goat", "super_beef",
            "super_sunflower_seeds", "super_almonds", "super_cashews", "super_ellu",
            "super_green_peas", "super_broccoli", "super_okra", "super_guava", "super_nellikai", "super_strawberry" -> 12.0
            "super_drumstick", "super_beetroot", "super_carrot", "super_avocado", "super_berries",
            "super_walnuts", "super_flaxseeds", "super_pistachios", "super_greek_yogurt", "super_kefir",
            "super_papaya", "super_pomegranate", "super_mango", "super_jackfruit", "super_wood_apple", "super_garlic",
            "super_manjal_milagu", "super_kurakkan", "super_kambu", "super_ulundhu", "super_kollu" -> 9.0
            else -> 5.0
        }
        val satPenalty = if (sf.saturatedFatG > 5.0) (sf.saturatedFatG - 5.0) * 1.4 else 0.0
        val raw = 40.0 + magPts + zincPts + proPts + ironPts + fibPts + calcPts + potPts + vitCPts + b12Pts + vitDPts + bonusPts - satPenalty
        return raw.toInt().coerceIn(55, 99)
    }

    private val byId: Map<String, SuperfoodRichInfo> = mapOf(
        // ==================== FRUITS ====================
        "super_mango" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.FRUITS,
            benefits = listOf(
                "Delivers ~67% of your daily Vitamin C to strengthen immunity and collagen repair.",
                "Rich in beta-carotene (Vitamin A) and lutein for sharp vision and healthy skin.",
                "Contains natural amylase enzymes that help break down starch gently during digestion."
            ),
            bestTimeToEat = "Morning or mid-morning snack (before 3 PM) for clean daytime energy.",
            smartPairing = "Pair with plain Greek yogurt, almonds, or pumpkin seeds — protein and fat slow natural fruit sugar absorption.",
            portionTip = "Stick to 1 cup diced (165g) if watching blood sugar or calories; eat whole slices instead of mango juice.",
            extraMicronutrients = listOf("Vitamin C (60mg)", "Vitamin A", "Folate (71mcg)", "Potassium (277mg)", "Vitamin B6")
        ),
        "super_banana" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.FRUITS,
            benefits = listOf(
                "Packed with 422mg Potassium and 32mg Magnesium to prevent muscle cramps and support healthy blood pressure.",
                "Provides 20% of daily Vitamin B6 for neurotransmitter synthesis and red blood cell energy.",
                "Slightly green bananas supply resistant starch that feeds beneficial gut bacteria."
            ),
            bestTimeToEat = "30 minutes before exercise, or at breakfast alongside protein.",
            smartPairing = "Combine with walnuts, roasted peanuts, or curd so natural carbs release smoothly over 2–3 hours.",
            portionTip = "Choose small-to-medium slightly firm bananas for a lower glycemic response.",
            extraMicronutrients = listOf("Potassium (422mg)", "Magnesium (32mg)", "Vitamin B6 (0.4mg)", "Vitamin C (10mg)", "Manganese")
        ),
        "super_pomegranate" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.FRUITS,
            benefits = listOf(
                "Punicalagin polyphenols offer up to 3x the antioxidant capacity of green tea, protecting artery linings.",
                "Supports healthy nitric oxide production, blood flow, and exercise recovery.",
                "Whole arils provide 3.5g gut-friendly fiber at a low glycemic index."
            ),
            bestTimeToEat = "Mid-morning snack or sprinkled over lunch salads and yogurt.",
            smartPairing = "Add arils to spinach salad or lentil sundal — Vitamin C enhances plant iron uptake.",
            portionTip = "Always chew the whole juicy arils instead of straining into juice so you keep all fiber and polyphenols.",
            extraMicronutrients = listOf("Punicalagins", "Vitamin C (9mg)", "Vitamin K (14mcg)", "Potassium (205mg)", "Folate (33mcg)")
        ),
        "super_papaya" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.FRUITS,
            benefits = listOf(
                "Contains papain, a natural proteolytic enzyme that eases protein digestion and reduces bloating.",
                "Provides nearly 100% of daily Vitamin C (88mg) plus 30mg Magnesium in just 62 calories.",
                "Rich in lycopene and beta-carotene for skin radiance and eye health."
            ),
            bestTimeToEat = "Breakfast or mid-afternoon — gentle on the stomach and low in calories.",
            smartPairing = "Squeeze fresh lime over ripe papaya cubes and sprinkle 1 tbsp chia seeds for extra Omega-3 and fiber.",
            portionTip = "1 to 1.5 cups daily fits effortlessly into weight-loss and diabetes-friendly eating plans.",
            extraMicronutrients = listOf("Vitamin C (88mg)", "Vitamin A", "Folate (54mcg)", "Potassium (264mg)", "Lycopene")
        ),
        "super_guava" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.FRUITS,
            benefits = listOf(
                "One medium guava delivers 228mg Vitamin C — over 4x more than an orange!",
                "Exceptionally high soluble & insoluble fiber (5.4g) with a very Low GI (~24), ideal for blood sugar control.",
                "Rich in 417mg Potassium and lycopene (especially pink guava) for blood pressure and heart health."
            ),
            bestTimeToEat = "Mid-morning or 4 PM snack — keeps hunger away for hours.",
            smartPairing = "Eat right after a lentil, spinach, or moringa meal to triple plant iron absorption.",
            portionTip = "Wash well and eat with the skin on — most Vitamin C and fiber sit right beneath the peel.",
            extraMicronutrients = listOf("Vitamin C (228mg)", "Potassium (417mg)", "Folate (49mcg)", "Lycopene", "Vitamin A")
        ),
        "super_apple" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.FRUITS,
            benefits = listOf(
                "Pectin soluble fiber acts like a gentle sponge in the gut, binding excess LDL cholesterol.",
                "Quercetin flavonoids in the peel calm inflammation and support lung and heart health.",
                "High water + crisp fiber volume promotes fullness on just 95 calories."
            ),
            bestTimeToEat = "Mid-morning or afternoon snack between meals.",
            smartPairing = "Pair apple slices with 6–8 almonds or walnuts for steady energy and zero sugar crash.",
            portionTip = "Never peel apples — the skin holds most of the quercetin and half the total dietary fiber.",
            extraMicronutrients = listOf("Pectin Fiber (4.4g)", "Quercetin", "Potassium (195mg)", "Vitamin C (8mg)", "Polyphenols")
        ),
        "super_orange" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.FRUITS,
            benefits = listOf(
                "Provides 70mg Vitamin C and hesperidin flavonoids that strengthen blood vessels and immunity.",
                "Offers 52mg bioavailable plant calcium plus 40mcg folate per medium fruit.",
                "Low glycemic index when eaten whole thanks to intact citrus segment membranes."
            ),
            bestTimeToEat = "With breakfast or as a post-lunch Vitamin C refresher.",
            smartPairing = "Eat alongside iron-rich plant meals (spinach, lentils, black sesame) to multiply iron absorption.",
            portionTip = "Eat whole segments instead of packaged orange juice, which strips fiber and spikes blood sugar.",
            extraMicronutrients = listOf("Vitamin C (70mg)", "Hesperidin", "Folate (40mcg)", "Potassium (237mg)", "Calcium (52mg)")
        ),
        "super_watermelon" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.FRUITS,
            benefits = listOf(
                "92% natural structured water with electrolytes to rehydrate rapidly in warm weather.",
                "Contains L-citrulline, an amino acid that supports blood vessel relaxation and reduces muscle soreness.",
                "Higher in antioxidant lycopene per cup than raw tomatoes."
            ),
            bestTimeToEat = "Hot afternoons or right after sweaty outdoor exercise.",
            smartPairing = "Pair with a handful of roasted pumpkin seeds or cottage cheese to slow glucose entry.",
            portionTip = "Stick to 1–1.5 cups at a time if managing diabetes, and always eat whole cubes rather than juice.",
            extraMicronutrients = listOf("Lycopene", "L-Citrulline", "Vitamin A", "Vitamin C (18mg)", "Potassium (252mg)")
        ),
        "super_grapes" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.FRUITS,
            benefits = listOf(
                "Dark grape skins contain resveratrol and anthocyanins linked to heart and brain longevity.",
                "Supplies 288mg Potassium and 22mcg Vitamin K per cup for bone and vascular health.",
                "Natural polyphenols help protect LDL cholesterol particles from oxidation."
            ),
            bestTimeToEat = "Afternoon snack or chilled dessert replacement.",
            smartPairing = "Enjoy with walnuts or Greek yogurt for a satisfying antioxidant-and-protein combo.",
            portionTip = "Choose deep purple or black grapes over green ones for far higher anthocyanin antioxidants; keep to 1 cup.",
            extraMicronutrients = listOf("Resveratrol", "Anthocyanins", "Potassium (288mg)", "Vitamin K (22mcg)", "Copper")
        ),
        "super_pineapple" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.FRUITS,
            benefits = listOf(
                "Rich in bromelain, a rare enzyme complex that helps digest protein and calm joint inflammation.",
                "Delivers 79mg Vitamin C and over 75% of daily Manganese for bone and connective tissue.",
                "Supports gentle post-meal digestion and immune defense."
            ),
            bestTimeToEat = "After a high-protein lunch or as a refreshing mid-morning snack.",
            smartPairing = "Lightly dust with cracked black pepper or pair with cottage cheese for balanced satiety.",
            portionTip = "Fresh raw pineapple preserves live bromelain enzymes (canned heated pineapple destroys bromelain).",
            extraMicronutrients = listOf("Bromelain", "Vitamin C (79mg)", "Manganese (1.5mg)", "Vitamin B6", "Potassium (180mg)")
        ),
        "super_dates" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.FRUITS,
            benefits = listOf(
                "Natural whole-food energy rich in Potassium (334mg), Magnesium (26mg), and trace Iron.",
                "Contains 3.2g fiber in just 2 dates, giving a much gentler glucose rise than refined sugar.",
                "Packed with phenolic antioxidants and copper to support red blood cell formation."
            ),
            bestTimeToEat = "Pre-workout (20 mins before) or as a single sweet bite after lunch.",
            smartPairing = "Stuff each date with 1 almond or walnut half — healthy fat flattens the sugar curve dramatically.",
            portionTip = "Enjoy 1–2 dates per day (avoid large handfuls if managing weight or HbA1c).",
            extraMicronutrients = listOf("Potassium (334mg)", "Magnesium (26mg)", "Copper (0.2mg)", "Vitamin B6", "Polyphenols")
        ),
        "super_coconut" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.FRUITS,
            benefits = listOf(
                "Supplies rich trace minerals — Manganese, Copper, and Selenium — vital for antioxidant enzymes.",
                "Provides 2.7g gut-friendly fiber per 2 tbsp plus quick-burning medium-chain fatty acids (MCTs).",
                "Very low glycemic index and adds wholesome traditional richness to vegetable dishes and chutneys."
            ),
            bestTimeToEat = "Breakfast chutneys or freshly grated over lunch vegetable stir-fries and curries.",
            smartPairing = "Combine fresh grated coconut with roasted lentils, curry leaves, and green chili or vegetables.",
            portionTip = "Freshly grated coconut and cold-pressed virgin coconut oil are natural traditional whole foods — enjoy as part of balanced meals.",
            extraMicronutrients = listOf("Manganese", "Copper", "Selenium", "Medium-Chain Fats (MCTs)", "Fiber (2.7g)")
        ),
        "super_lemon" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.FRUITS,
            benefits = listOf(
                "Vitamin C + citric acid convert plant non-heme iron into an easily absorbed form — up to 3x higher uptake!",
                "Natural urinary citrate helps prevent calcium-oxalate kidney stones.",
                "Adds bright restaurant-grade flavor with virtually zero calories or sodium."
            ),
            bestTimeToEat = "Squeezed fresh over lunch and dinner plates right before serving.",
            smartPairing = "Always squeeze fresh lemon onto spinach, moringa, lentils, and black sesame dishes.",
            portionTip = "Turn off the stove and wait 2 minutes before adding lemon juice — boiling heat destroys Vitamin C!",
            extraMicronutrients = listOf("Vitamin C (25mg)", "Citric Acid", "Citrus Flavonoids", "Potassium (50mg)")
        ),
        "super_avocado" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.FRUITS,
            benefits = listOf(
                "Heart-healthy monounsaturated oleic acid lowers LDL cholesterol while raising protective HDL.",
                "Packed with 5g fiber and 365mg Potassium per half — more potassium per gram than bananas!",
                "Fat-soluble booster that dramatically multiplies absorption of Vitamins A, D, E, and K from vegetables."
            ),
            bestTimeToEat = "Breakfast with eggs/toast or sliced beside lunch salads and lentil bowls.",
            smartPairing = "Pair with carrots, tomatoes, or spinach to absorb 4–6x more beta-carotene and lycopene.",
            portionTip = "1/2 medium avocado per day gives maximum heart and satiety benefits without excess calories.",
            extraMicronutrients = listOf("Potassium (365mg)", "Vitamin E (1.6mg)", "Vitamin K (16mcg)", "Folate (61mcg)", "Lutein")
        ),
        "super_berries" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.FRUITS,
            benefits = listOf(
                "Anthocyanins cross the blood-brain barrier to sharpen memory, focus, and healthy brain aging.",
                "Low-GI antioxidant fruit that improves post-meal insulin sensitivity.",
                "Delivers Vitamin C, Vitamin K, and prebiotic polyphenols for gut microbiome diversity."
            ),
            bestTimeToEat = "Breakfast bowl or afternoon brain-focus snack.",
            smartPairing = "Swirl into Greek yogurt or kefir with chia seeds and walnuts for an elite longevity bowl.",
            portionTip = "Fresh or unsweetened frozen berries retain nearly identical anthocyanin potency.",
            extraMicronutrients = listOf("Anthocyanins", "Vitamin C (14mg)", "Vitamin K (28mcg)", "Manganese", "Polyphenols")
        ),
        "super_nellikai" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.FRUITS,
            benefits = listOf(
                "One of the richest natural Vitamin C fruits on Earth (~300mg+ per fruit) — fiercely resilient even when lightly cooked.",
                "Clinically shown to support healthy cholesterol ratios, liver detox, and steady blood glucose.",
                "Supercharges iron absorption and natural collagen synthesis for skin and hair."
            ),
            bestTimeToEat = "Morning or alongside lunch as raw slices, chutney, or grated into buttermilk.",
            smartPairing = "Eat alongside iron-rich greens or lentils to dramatically raise iron bioavailability.",
            portionTip = "1 fresh raw Amla (gooseberry) daily is enough to cover 200%+ of daily Vitamin C.",
            extraMicronutrients = listOf("Mega Vitamin C", "Ellagic Acid", "Emblicanin", "Polyphenols", "Chromium")
        ),
        "super_strawberry" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.FRUITS,
            benefits = listOf(
                "One cup delivers ~89mg Vitamin C (100% of your daily target!) in just 49 calories with a Low GI (~40).",
                "Loaded with ellagic acid, pelargonidin anthocyanins, and fisetin — polyphenols studied for heart, skin, and brain protection.",
                "Provides 233mg Potassium, 36mcg Folate, 3g prebiotic fiber, and 25% daily Manganese."
            ),
            bestTimeToEat = "Breakfast bowl, mid-morning snack, or naturally sweet after-lunch treat.",
            smartPairing = "Slice over plain Greek yogurt, curd, or chia pudding with walnuts — Vitamin C also unlocks iron from plant meals.",
            portionTip = "Wash gently right before eating (keep stems on while rinsing) so berries stay crisp and nutrient-rich.",
            extraMicronutrients = listOf("Vitamin C (89mg!)", "Ellagic Acid", "Anthocyanins", "Manganese", "Folate (36mcg)")
        ),
        "super_jackfruit" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.FRUITS,
            benefits = listOf(
                "Exceptional Potassium powerhouse (739mg per cup — nearly 2x a banana!) for blood pressure and muscle recovery.",
                "Delivers 48mg Magnesium, 23mg Vitamin C, 2.8g plant protein, and gut-soothing carotenoid antioxidants.",
                "Young green jackfruit has a remarkably low glycemic load and high resistant fiber; ripe golden bulbs provide clean workout energy."
            ),
            bestTimeToEat = "Morning or pre-workout for ripe bulbs; lunch or dinner curry for tender green jackfruit.",
            smartPairing = "Pair ripe jackfruit bulbs with roasted almonds, curd, or boiled jackfruit seeds (packed with extra protein & B-vitamins!).",
            portionTip = "Stick to 1 cup (5–6 ripe bulbs) if watching blood sugar; don't throw away the seeds — boil or roast them as a mineral-rich snack!",
            extraMicronutrients = listOf("Potassium (739mg!)", "Magnesium (48mg)", "Vitamin B6 (0.5mg)", "Vitamin C (23mg)", "Carotenoids")
        ),
        "super_wood_apple" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.FRUITS,
            benefits = listOf(
                "Rare tropical superfruit packing 130mg Calcium, 600mg Potassium, 41mg Magnesium, and 5g prebiotic pectin fiber per 100g!",
                "Rich in unique tannins, beta-carotene, and organic acids prized for soothing gut lining and supporting healthy digestion.",
                "Delivers 7.1g plant protein per 100g pulp — extraordinarily high protein for a fruit!"
            ),
            bestTimeToEat = "Mid-morning or afternoon cooling pulp bowl or lightly spiced smoothie.",
            smartPairing = "Mash fresh ripe pulp with a pinch of roasted cumin, ginger, or plain curd — enjoy naturally without heavy added sugar.",
            portionTip = "Choose fragrant ripe fruit (shakes slightly inside); eat the whole seed-and-fiber pulp rather than straining out the fiber.",
            extraMicronutrients = listOf("Potassium (600mg!)", "Calcium (130mg)", "Magnesium (41mg)", "Pectin Fiber (5g)", "Riboflavin (B2)")
        ),

        // ==================== VEGETABLES ====================
        "super_carrot" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.VEGETABLES,
            benefits = listOf(
                "Supplies over 180% of daily Vitamin A (beta-carotene) to protect night vision, eyes, and immune barriers.",
                "3.4g soluble & insoluble fiber supports steady blood sugar and gut regularity.",
                "Rich in 390mg Potassium and antioxidant falcarinol for cellular protection."
            ),
            bestTimeToEat = "Lunch or dinner stir-fry, soup, or raw crunchy afternoon sticks.",
            smartPairing = "Lightly cook carrots with 1 tsp olive oil or avocado — fat boosts beta-carotene absorption up to 6x!",
            portionTip = "Lightly steaming or sautéing breaks cell walls and makes more beta-carotene available than eating raw.",
            extraMicronutrients = listOf("Beta-Carotene (Vit A)", "Potassium (390mg)", "Vitamin K (16mcg)", "Biotin", "Vitamin B6")
        ),
        "super_beetroot" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.VEGETABLES,
            benefits = listOf(
                "Dietary nitrates convert into nitric oxide, gently relaxing blood vessels and lowering blood pressure.",
                "Improves oxygen efficiency and stamina during walks, cycling, or strength training.",
                "Delivers 148mcg Folate (37% daily need!), 31mg Magnesium, and liver-supporting betalain pigments."
            ),
            bestTimeToEat = "Lunch or 2 hours before workouts for natural nitric oxide stamina.",
            smartPairing = "Combine with curd/yogurt or squeeze lemon to enhance iron and folate absorption.",
            portionTip = "Steam or roast rather than boiling in lots of water so vibrant betalains and folate aren't lost.",
            extraMicronutrients = listOf("Dietary Nitrates", "Folate (148mcg)", "Potassium (442mg)", "Betalains", "Manganese")
        ),
        "super_broccoli" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.VEGETABLES,
            benefits = listOf(
                "Rich in sulforaphane, one of nutrition science's strongest compounds for liver detox and cellular defense.",
                "Packs 120mg Vitamin C, 137mcg Vitamin K (bone health), 85mcg Folate, and 3.8g plant protein in just 46 kcal.",
                "Low-GI cruciferous fiber feeds gut bacteria and supports healthy blood sugar."
            ),
            bestTimeToEat = "Lunch or dinner — fills half your plate with crisp, nutrient-dense volume.",
            smartPairing = "Chop broccoli and wait 10 minutes before light steaming, then add a pinch of mustard seeds to boost sulforaphane!",
            portionTip = "Steam lightly for 3–4 minutes until bright emerald green (over-boiling destroys Vitamin C and sulforaphane).",
            extraMicronutrients = listOf("Sulforaphane", "Vitamin C (120mg)", "Vitamin K (137mcg)", "Folate (85mcg)", "Potassium (426mg)")
        ),
        "super_tomato" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.VEGETABLES,
            benefits = listOf(
                "Top dietary source of lycopene, a red carotenoid linked to strong heart, prostate, and skin UV protection.",
                "Supplies 570mg Potassium and 33mg Vitamin C for blood pressure and immunity.",
                "Ultra-low calorie base that adds natural umami flavor to soups, curries, and salads."
            ),
            bestTimeToEat = "Daily in cooked lunch/dinner curries, rasam, or fresh salads.",
            smartPairing = "Cook tomatoes gently with 1 tsp extra-virgin olive oil — heat + healthy fat triple lycopene absorption!",
            portionTip = "Keep the red skins on when blending or simmering — skins contain the highest concentration of lycopene.",
            extraMicronutrients = listOf("Lycopene", "Potassium (570mg)", "Vitamin C (33mg)", "Vitamin A", "Vitamin K")
        ),
        "super_drumstick" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.VEGETABLES,
            benefits = listOf(
                "Exceptional 141mg Vitamin C per 100g — supercharging immunity, joint collagen, and iron uptake.",
                "Provides 45mg Magnesium and 461mg Potassium to support calm nerves, muscles, and blood pressure.",
                "Low-calorie, low-GI vegetable packed with bone-supporting calcium, phosphorus, and fiber."
            ),
            bestTimeToEat = "Lunch or dinner simmered in lentil sambar, soups, or light vegetable stew.",
            smartPairing = "Simmer drumstick pods together with whole lentils — Vitamin C unlocks the lentils' plant iron!",
            portionTip = "Scoop out the tender inner pulp and soft seeds where most Magnesium and Vitamin C live.",
            extraMicronutrients = listOf("Vitamin C (141mg)", "Potassium (461mg)", "Magnesium (45mg)", "Folate (40mcg)", "Vitamin B6")
        ),
        "super_okra" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.VEGETABLES,
            benefits = listOf(
                "Outstanding 57mg Magnesium and 82mg Calcium per cup — rare mineral power in a low-calorie vegetable!",
                "Natural viscous mucilage fiber binds bile acids (lowering LDL cholesterol) and slows sugar spikes.",
                "Rich in 60mcg Folate and 31mcg Vitamin K for red blood cells and bone strength."
            ),
            bestTimeToEat = "Lunch or dinner — especially helpful when eaten alongside rice or grains.",
            smartPairing = "Sauté with a splash of lemon or tomato and onions to keep pods crisp and maximize iron uptake.",
            portionTip = "Wash and pat dry completely before slicing, and cook on medium-high heat to keep pods tender, not slimy.",
            extraMicronutrients = listOf("Magnesium (57mg)", "Calcium (82mg)", "Folate (60mcg)", "Vitamin K (31mcg)", "Soluble Mucilage")
        ),
        "super_bitter_gourd" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.VEGETABLES,
            benefits = listOf(
                "Contains charantin, vicine, and polypeptide-p — natural compounds studied for improving insulin sensitivity.",
                "Delivers 84mg Vitamin C, 72mcg Folate, and 0.8mg Zinc on just 21 calories.",
                "Supports liver health, gut cleansing, and balanced blood lipids."
            ),
            bestTimeToEat = "Lunch or dinner 2–3 times per week (especially helpful for blood sugar management).",
            smartPairing = "Cook with shallots, garlic, turmeric, and a touch of tamarind to balance bitterness and boost antioxidants.",
            portionTip = "Roast or pan-sauté in 1 tsp oil rather than deep-frying so it stays heart- and liver-friendly.",
            extraMicronutrients = listOf("Charantin", "Vitamin C (84mg)", "Folate (72mcg)", "Potassium (296mg)", "Zinc (0.8mg)")
        ),
        "super_garlic" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.VEGETABLES,
            benefits = listOf(
                "Allicin sulfur compounds clinically support lower blood pressure, healthier LDL cholesterol, and stronger immunity.",
                "Rich in prebiotic fructans that selectively nourish beneficial gut bacteria.",
                "Natural antimicrobial and anti-inflammatory daily culinary medicine."
            ),
            bestTimeToEat = "Daily in lunch and dinner cooking (2–3 fresh cloves per day).",
            smartPairing = "Crush garlic and rest 10 minutes before adding to the pan — then pair with ginger and turmeric.",
            portionTip = "Never burn garlic in smoking-hot oil; add over gentle heat near the middle or end of sautéing to protect allicin.",
            extraMicronutrients = listOf("Allicin", "Manganese", "Vitamin B6", "Selenium", "Prebiotic Inulin")
        ),
        "super_onion" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.VEGETABLES,
            benefits = listOf(
                "Red onions and shallots are top sources of quercetin — a potent antioxidant for heart and allergy defense.",
                "High in prebiotic inulin & FOS fibers that feed healthy gut flora and improve mineral absorption.",
                "Organosulfur compounds support healthy blood flow and liver detoxification."
            ),
            bestTimeToEat = "Daily across breakfast, lunch, and dinner — raw in salads/curd or lightly sautéed.",
            smartPairing = "Mix finely sliced raw red onion with yogurt/curd (probiotic + prebiotic synbiotic combo!).",
            portionTip = "Peel away only the dry papery outer skin — the outermost purple fleshy layers hold the most quercetin.",
            extraMicronutrients = listOf("Quercetin", "Prebiotic Inulin", "Vitamin C", "Vitamin B6", "Potassium")
        ),
        "super_cauliflower" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.VEGETABLES,
            benefits = listOf(
                "Great plant source of Choline (66mg) — essential for memory, brain signaling, and liver fat metabolism.",
                "Provides 72mg Vitamin C, 85mcg Folate, and cancer-protective glucosinolate antioxidants.",
                "Ultra-low-carb vegetable that easily replaces half a serving of white rice for weight and glucose control."
            ),
            bestTimeToEat = "Lunch or dinner — roasted, steamed, or pulsed into low-carb cauliflower rice.",
            smartPairing = "Roast with turmeric, black pepper, and garlic for a powerful anti-inflammatory side dish.",
            portionTip = "Roast or steam lightly rather than deep-frying into batter-coated florets to preserve nutrients.",
            extraMicronutrients = listOf("Choline (66mg)", "Vitamin C (72mg)", "Folate (85mcg)", "Vitamin K (23mcg)", "Potassium (448mg)")
        ),
        "super_cucumber" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.VEGETABLES,
            benefits = listOf(
                "95% crisp electrolyte-rich water that cools the body and supports smooth kidney hydration.",
                "Eating crunchy vegetables first before rice reduces post-meal blood sugar spikes by up to 30%.",
                "Contains Vitamin K, Magnesium (16mg), and soothing cucurbitacin antioxidants on just 18 calories."
            ),
            bestTimeToEat = "5 minutes before lunch/dinner as a crisp starter, or as a hydrating afternoon snack.",
            smartPairing = "Toss with plain curd, roasted cumin, and mint, or squeeze fresh lemon with black pepper.",
            portionTip = "Wash well and eat with the dark green peel on — the peel holds most of the Vitamin K and fiber.",
            extraMicronutrients = listOf("95% Hydration", "Vitamin K (20mcg)", "Potassium (176mg)", "Magnesium (16mg)", "Silica")
        ),
        "super_green_peas" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.VEGETABLES,
            benefits = listOf(
                "Rare vegetable powerhouse with 8.6g plant protein and 8.8g gut-friendly fiber per cup!",
                "Simultaneously boosts Magnesium (62mg), Zinc (1.9mg), Iron (2.5mg), and Folate (101mcg).",
                "Low glycemic index (~22) makes green peas ideal for steady blood sugar and muscle recovery."
            ),
            bestTimeToEat = "Lunch, dinner, or breakfast upma/egg scramble for effortless plant protein.",
            smartPairing = "Pair with whole grains (millet or red rice) or eggs to form a complete amino acid profile.",
            portionTip = "Fresh or frozen green peas are picked at peak ripeness and keep almost all Vitamin C and folate.",
            extraMicronutrients = listOf("Magnesium (62mg)", "Zinc (1.9mg)", "Folate (101mcg)", "Vitamin K (41mcg)", "Vitamin C (23mg)")
        ),
        "super_sweet_potato" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.VEGETABLES,
            benefits = listOf(
                "Over 400% daily Vitamin A (beta-carotene) for eye health, skin glow, and respiratory immunity.",
                "Provides 475mg Potassium, 36mg Magnesium, and 4g slow-release Low-GI fiber.",
                "Clean, nutrient-dense complex carbohydrate that fuels energy without insulin crashes."
            ),
            bestTimeToEat = "Lunch carb anchor or pre-/post-workout meal.",
            smartPairing = "Enjoy with 1 tsp olive oil, avocado, or eggs so fat unlocks full beta-carotene absorption.",
            portionTip = "Boil or steam with the skin on (lower glycemic index than baking at high heat!).",
            extraMicronutrients = listOf("Mega Vitamin A", "Potassium (475mg)", "Vitamin C (22mg)", "Manganese", "Vitamin B6")
        ),
        "super_sundakkai" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.VEGETABLES,
            benefits = listOf(
                "Traditional bitter berry rich in plant iron, calcium, and gut-soothing polyphenols.",
                "Supports healthy blood sugar regulation and digestive comfort.",
                "Low calorie, fiber-rich addition to everyday lentil gravies and stir-fries."
            ),
            bestTimeToEat = "Lunch simmered in sambar, vatha kuzhambu, or light lentil stew.",
            smartPairing = "Cook with lentils, garlic, and tamarind for balanced iron and gut support.",
            portionTip = "Lightly crush fresh berries and soak in diluted buttermilk briefly to mellow bitterness.",
            extraMicronutrients = listOf("Plant Iron", "Polyphenols", "Calcium", "Dietary Fiber")
        ),

        // ==================== GREENS & SPICES ====================
        "super_spinach_kale" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.GREENS_SPICES,
            benefits = listOf(
                "Top leafy mineral powerhouse: 79mg Magnesium, 3.6mg Iron, 136mg Calcium, and 194mcg Folate per cup!",
                "Bursting with lutein and zeaxanthin to shield eyes from blue light and age-related macular decline.",
                "Over 400% daily Vitamin K to direct calcium firmly into bones instead of arteries."
            ),
            bestTimeToEat = "Daily at lunch or dinner — lightly wilted cooks down 3 cups raw into 1 nutrient-packed cup.",
            smartPairing = "ALWAYS squeeze fresh lemon or eat with tomatoes/guava — Vitamin C triples plant iron uptake!",
            portionTip = "Lightly steaming reduces oxalates while keeping folate and Magnesium intact. Keep tea/coffee 45 mins away!",
            extraMicronutrients = listOf("Vitamin K (480mcg)", "Folate (194mcg)", "Vitamin A", "Potassium (558mg)", "Lutein")
        ),
        "super_murungai" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.GREENS_SPICES,
            benefits = listOf(
                "True multivitamin leaf: 4.5mg Iron, 210mg Calcium, 75mg Magnesium, and 4.8g protein in a single cooked cup!",
                "Packed with Vitamin C, Vitamin A, and quercetin antioxidants that help stabilize blood sugar.",
                "Supports energy, bone density, and hemoglobin recovery naturally."
            ),
            bestTimeToEat = "Lunch (cooked greens are easiest to digest mid-day).",
            smartPairing = "Cook with cooked lentils, garlic, and finish off-heat with fresh lemon juice for peak iron absorption.",
            portionTip = "Strip tender leaves from stems and steam lightly for 4–5 minutes; avoid drinking tea right after.",
            extraMicronutrients = listOf("Vitamin A", "Vitamin C (52mg)", "Potassium (337mg)", "Quercetin", "Vitamin E")
        ),
        "super_vallarai" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.GREENS_SPICES,
            benefits = listOf(
                "Classic brain-and-memory green containing asiaticosides that support focus, calm mood, and micro-circulation.",
                "Supplies bioavailable calcium, iron, Vitamin C, and chlorophyll antioxidants.",
                "Supports skin collagen repair and gentle gut healing."
            ),
            bestTimeToEat = "Lunch as a fresh finely shredded salad (sambol) or light soup.",
            smartPairing = "Toss finely shredded raw leaves with red shallots, grated coconut, and fresh lime juice.",
            portionTip = "Enjoy 2–3 times per week freshly washed; raw or barely wilted preserves active triterpenes.",
            extraMicronutrients = listOf("Asiaticosides", "Vitamin C", "Calcium", "Iron", "Chlorophyll")
        ),
        "super_karuveppilai" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.GREENS_SPICES,
            benefits = listOf(
                "Exceptionally dense in bioavailable Calcium, Iron, Vitamin A, and carbazole alkaloids.",
                "Helps blunt post-meal blood sugar rises and supports healthy cholesterol and hair vitality.",
                "Turns everyday tempering into a real micronutrient boost when eaten rather than discarded!"
            ),
            bestTimeToEat = "Daily at breakfast, lunch, or dinner.",
            smartPairing = "Grind fresh curry leaves with black gram, garlic, and black pepper into a spoonable chutney or podi.",
            portionTip = "Don't pick leaves off your plate — chop finely or blend into buttermilk so every leaf counts!",
            extraMicronutrients = listOf("Carbazole Antioxidants", "Vitamin A", "Calcium", "Iron", "Folate")
        ),
        "super_pirandai" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.GREENS_SPICES,
            benefits = listOf(
                "Renowned bone-and-joint botanical rich in calcium, Vitamin C, and ketosteroids that support bone remodeling.",
                "Traditionally valued for easing sluggish digestion and supporting gut motility.",
                "Anti-inflammatory plant compounds help soothe joint stiffness."
            ),
            bestTimeToEat = "Lunch 1–2 times per week as roasted chutney (thogayal).",
            smartPairing = "Sauté thoroughly in sesame oil with black gram, tamarind, garlic, and pepper for smooth taste.",
            portionTip = "Always use only tender young stems, peel fibrous edges well, and roast fully before grinding.",
            extraMicronutrients = listOf("Calcium", "Vitamin C", "Ketosteroids", "Antioxidants")
        ),
        "super_manjal_milagu" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.GREENS_SPICES,
            benefits = listOf(
                "Curcumin in turmeric is one of nature's strongest anti-inflammatory compounds for joints, brain, and heart.",
                "Piperine in freshly cracked black pepper increases curcumin absorption by up to 2,000% (20x)!",
                "Supports liver antioxidant enzymes (glutathione) and healthy recovery after workouts."
            ),
            bestTimeToEat = "Daily in cooked curries, soups, eggs, or warm evening golden milk.",
            smartPairing = "Always combine 1/2 tsp turmeric + a pinch of freshly cracked black pepper + a little healthy fat (olive oil or milk).",
            portionTip = "Freshly cracked whole peppercorns beat stale pre-ground pepper for piperine potency.",
            extraMicronutrients = listOf("Curcumin", "Piperine", "Manganese", "Iron", "Antioxidants")
        ),
        "super_inji" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.GREENS_SPICES,
            benefits = listOf(
                "Gingerols accelerate gentle gastric emptying, calming bloating, nausea, and post-meal heaviness.",
                "Natural anti-inflammatory action eases muscle soreness and joint stiffness.",
                "Supports healthy circulation and immune resilience during weather changes."
            ),
            bestTimeToEat = "Morning warm ginger-lemon water or grated into lunch soups and buttermilk.",
            smartPairing = "Combine fresh grated ginger with lemon juice, garlic, and turmeric for maximum digestive synergy.",
            portionTip = "Use fresh crisp ginger root (1–2 tsp grated daily) rather than sugary ginger candies.",
            extraMicronutrients = listOf("Gingerols", "Shogaols", "Potassium", "Magnesium", "Vitamin B6")
        ),

        // ==================== SEEDS & NUTS ====================
        "super_pumpkin_seeds" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.SEEDS_NUTS,
            benefits = listOf(
                "Our #1 Magnesium champion (~150mg per 2 tbsp — nearly 40% of daily Magnesium!) for deep sleep and calm nerves.",
                "Rich in bioavailable plant Zinc (~2.2mg) for immunity, hormone balance, clear skin, and prostate health.",
                "Provides 8.5g plant protein, iron, and tryptophan (natural sleep precursor) in a tiny crunchy handful."
            ),
            bestTimeToEat = "Afternoon snack or evening over yogurt — Magnesium + tryptophan promote restful sleep!",
            smartPairing = "Sprinkle over Greek yogurt, fruit bowls, or salads — protein boosts Zinc absorption even higher.",
            portionTip = "Choose raw or lightly dry-roasted unsalted green pepitas (2 tbsp / 28g daily).",
            extraMicronutrients = listOf("Magnesium (150mg)", "Zinc (2.2mg)", "Tryptophan", "Iron (2.5mg)", "Vitamin E")
        ),
        "super_flaxseeds" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.SEEDS_NUTS,
            benefits = listOf(
                "Richest plant source of Omega-3 ALA fatty acids to calm chronic inflammation and support heart health.",
                "Packed with lignans (hormone-balancing antioxidants) and soluble fiber that actively lowers LDL cholesterol.",
                "Supplies 55mg Magnesium and 3.8g fiber in just 1.5 tablespoons."
            ),
            bestTimeToEat = "Morning stirred into yogurt, kefir, buttermilk, or sprinkled on fruit.",
            smartPairing = "Mix ground flaxseed meal into plain curd or smoothies — healthy fat protects delicate Omega-3s.",
            portionTip = "CRITICAL: Whole flaxseeds pass undigested! Always lightly dry-roast and grind into fresh meal, then refrigerate.",
            extraMicronutrients = listOf("Omega-3 ALA (3.2g)", "Lignans", "Magnesium (55mg)", "Thiamine (B1)", "Copper")
        ),
        "super_chia" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.SEEDS_NUTS,
            benefits = listOf(
                "Absorbs 10x its weight in water to form a soothing fiber gel (9.8g fiber!) that steadies blood sugar for hours.",
                "Delivers 95mg Magnesium, 179mg Calcium, 1.3mg Zinc, and ~5g plant Omega-3 ALA per 2 tbsp.",
                "Supports effortless hydration, gut regularity, and long-lasting fullness."
            ),
            bestTimeToEat = "Breakfast chia pudding, mid-morning lemon-chia water, or stirred into yogurt.",
            smartPairing = "Soak 1–2 tbsp in milk, kefir, or lemon water for 15 minutes and top with berries or mango.",
            portionTip = "Always soak chia seeds in liquid before eating (never swallow dry spoonfuls) and drink plenty of water.",
            extraMicronutrients = listOf("Omega-3 ALA (5g)", "Calcium (179mg)", "Magnesium (95mg)", "Zinc (1.3mg)", "Phosphorus")
        ),
        "super_ellu" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.SEEDS_NUTS,
            benefits = listOf(
                "Mineral giant: 195mg Calcium, 70mg Magnesium, 2.9mg Iron, and 1.6mg Zinc in just 2 tablespoons!",
                "Sesamin and sesamolin lignans help lower blood pressure, protect the liver, and lower oxidized LDL.",
                "Unhulled black sesame holds significantly more calcium and antioxidants than white hulled sesame."
            ),
            bestTimeToEat = "Morning or lunch sprinkled over rice, salads, or rolled into a small sesame-date bite.",
            smartPairing = "Lightly toast and crush before eating so your body unlocks the calcium, magnesium, and zinc inside.",
            portionTip = "1–2 tbsp daily (lightly roasted and coarsely ground) is ideal for bone, hair, and mineral density.",
            extraMicronutrients = listOf("Calcium (195mg)", "Sesamin Lignans", "Copper", "Magnesium (70mg)", "Vitamin E")
        ),
        "super_walnuts" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.SEEDS_NUTS,
            benefits = listOf(
                "#1 tree nut for brain-boosting plant Omega-3 ALA (2.5g per handful!) to calm inflammation and protect memory.",
                "Rich in polyphenol antioxidants (ellagitannins) that nourish healthy gut bacteria and guard heart arteries.",
                "Supplies 45mg Magnesium, 0.9mg Zinc, and natural melatonin for restorative sleep."
            ),
            bestTimeToEat = "Morning soaked walnut halves or 4 PM brain-focus snack.",
            smartPairing = "Pair with fresh apple slices, berries, or 2 dates for the ultimate smart snack.",
            portionTip = "Soak 4–5 walnut halves overnight for smooth digestion and store unused walnuts in the fridge to protect Omega-3s.",
            extraMicronutrients = listOf("Omega-3 ALA (2.5g)", "Ellagitannins", "Magnesium (45mg)", "Copper", "Manganese")
        ),
        "super_cashews" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.SEEDS_NUTS,
            benefits = listOf(
                "Mineral superstar: 83mg Magnesium (22% daily!), 1.6mg Zinc, and 1.9mg Iron in a single handful!",
                "Supplies nearly 70% of daily Copper — vital for iron transport, energy production, and strong blood vessels.",
                "Rich in heart-friendly monounsaturated oleic acid that helps keep LDL cholesterol balanced."
            ),
            bestTimeToEat = "Afternoon energy snack or blended into light curries and smoothies.",
            smartPairing = "Pair with Vitamin C fruit (mango, orange, or berries) so your body absorbs more of the cashews' iron!",
            portionTip = "Choose dry-roasted or raw unsalted cashews (avoid deep-fried heavily salted snack packs); stick to ~15–18 nuts.",
            extraMicronutrients = listOf("Magnesium (83mg)", "Copper (0.6mg)", "Zinc (1.6mg)", "Iron (1.9mg)", "Vitamin K (10mcg)")
        ),
        "super_pistachios" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.SEEDS_NUTS,
            benefits = listOf(
                "One of the rare plant foods that is a COMPLETE protein (all 9 essential amino acids!) with 5.7g protein & 3g fiber.",
                "Richest nut in eye-protecting Lutein & Zeaxanthin plus 28% daily Vitamin B6 for steady mood and metabolism.",
                "Contains natural bioavailable melatonin — a small evening handful supports calm, deep sleep!"
            ),
            bestTimeToEat = "Mid-afternoon snack or 1 hour before bed for natural sleep-supporting melatonin.",
            smartPairing = "Sprinkle chopped green pistachios over plain Greek yogurt, papaya, or pomegranate arils.",
            portionTip = "Buy unsalted in-shell pistachios — cracking shells naturally slows eating and boosts fullness!",
            extraMicronutrients = listOf("Vitamin B6 (0.5mg)", "Lutein & Zeaxanthin", "Potassium (291mg)", "Natural Melatonin", "Thiamine (B1)")
        ),
        "super_almonds" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.SEEDS_NUTS,
            benefits = listOf(
                "Top nut source of Vitamin E (7.3mg — 48% daily!) to protect skin cells, immunity, and LDL cholesterol from oxidation.",
                "Delivers 76mg Magnesium, 76mg Calcium, 6g protein, and 3.5g prebiotic fiber in just 23 almonds.",
                "Clinically shown to flatten post-meal blood sugar spikes when eaten before or with carbohydrate meals."
            ),
            bestTimeToEat = "First thing in the morning (soaked overnight) or 15 minutes before a carb-rich lunch.",
            smartPairing = "Eat alongside berries, orange, or guava — Vitamin C recycles almond Vitamin E into double antioxidant power!",
            portionTip = "Soak raw almonds overnight; keeping the thin brown skin provides extra flavonoid antioxidants.",
            extraMicronutrients = listOf("Vitamin E (7.3mg!)", "Magnesium (76mg)", "Calcium (76mg)", "Riboflavin (B2)", "Biotin")
        ),
        "super_peanuts" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.SEEDS_NUTS,
            benefits = listOf(
                "Highest protein content of any everyday nut (7.3g per handful!) at a fraction of the cost.",
                "Loaded with Niacin (Vitamin B3), Folate, 48mg Magnesium, Biotin, and heart-protecting Resveratrol.",
                "Very low glycemic index — stabilizes appetite and fuels muscle recovery."
            ),
            bestTimeToEat = "4 PM protein snack (boiled or dry-roasted) or breakfast chutney.",
            smartPairing = "Toss boiled peanuts with diced tomato, red onion, coriander, and fresh lemon juice for a super-clean protein bowl.",
            portionTip = "Choose boiled or dry-roasted unsalted peanuts (or 100% pure peanut butter with zero added palm oil or sugar).",
            extraMicronutrients = listOf("Niacin B3 (3.4mg)", "Folate (68mcg)", "Resveratrol", "Magnesium (48mg)", "Biotin")
        ),
        "super_sunflower_seeds" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.SEEDS_NUTS,
            benefits = listOf(
                "#1 seed for Vitamin E (10mg — 66% daily!) plus 91mg Magnesium, 1.4mg Zinc, and 22mcg Selenium!",
                "Rich in phytosterols that naturally block dietary cholesterol absorption in the gut.",
                "Supplies 5.8g plant protein, Vitamin B6, and 67mcg Folate in just 2 tablespoons."
            ),
            bestTimeToEat = "Morning over yogurt/fruit or sprinkled onto lunch salads and stir-fries.",
            smartPairing = "Mix 50/50 with green pumpkin seeds for an unstoppable daily Magnesium + Zinc + Vitamin E blend!",
            portionTip = "Choose raw or lightly dry-roasted unsalted hulled kernels (2 tbsp daily).",
            extraMicronutrients = listOf("Mega Vitamin E (10mg!)", "Magnesium (91mg)", "Phytosterols", "Selenium (22mcg)", "Folate (67mcg)")
        ),
        "super_hazelnuts" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.SEEDS_NUTS,
            benefits = listOf(
                "Exceptionally high in heart-protective oleic acid (same healthy fat as olive oil!) and proanthocyanidin antioxidants.",
                "Delivers 4.3mg Vitamin E, 46mg Magnesium, 32mcg Folate, and 85% daily Manganese for strong bones and metabolism.",
                "Supports lower oxidized LDL cholesterol and smooth arterial blood flow."
            ),
            bestTimeToEat = "Afternoon snack alongside dark chocolate or fresh fruit.",
            smartPairing = "Enjoy with 1 square of 85% dark chocolate — natural cocoa + hazelnut polyphenols boost brain blood flow!",
            portionTip = "Keep the thin papery brown skin on — it holds over 60% of the hazelnut's antioxidant polyphenols.",
            extraMicronutrients = listOf("Vitamin E (4.3mg)", "Manganese (1.7mg)", "Oleic Acid", "Proanthocyanidins", "Copper")
        ),
        "super_vendhayam" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.SEEDS_NUTS,
            benefits = listOf(
                "Galactomannan soluble fiber directly slows carbohydrate absorption and improves fasting blood sugar.",
                "Supports healthy cholesterol ratios, smooth digestion, and hormonal balance.",
                "Rich in plant iron, magnesium, and manganese in just 1 teaspoon."
            ),
            bestTimeToEat = "First thing in the morning (soaked overnight) or tempered into sambar and curries.",
            smartPairing = "Soak 1 tsp seeds overnight in water and chew gently in the morning, or sprout for salads.",
            portionTip = "Stick to 1–2 teaspoons daily; start small so your gut adjusts comfortably to the potent soluble fiber.",
            extraMicronutrients = listOf("Galactomannan Fiber", "Iron", "Magnesium", "Manganese", "Saponins")
        ),
        "super_karunjeeragam" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.SEEDS_NUTS,
            benefits = listOf(
                "Thymoquinone bioactive compound shows strong anti-inflammatory, immune, and metabolic benefits.",
                "Supports healthy fasting glucose, triglycerides, and respiratory comfort.",
                "Adds warm nutty aroma to vegetables, salads, and flatbreads."
            ),
            bestTimeToEat = "Morning or lunch (1/2 teaspoon lightly crushed).",
            smartPairing = "Sprinkle lightly toasted seeds over roasted carrots, yogurt, or lentil bowls.",
            portionTip = "A small pinch to 1/2 tsp daily is plenty — potent spice!",
            extraMicronutrients = listOf("Thymoquinone", "Antioxidants", "Iron", "Calcium")
        ),
        "super_dark_choc" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.SEEDS_NUTS,
            benefits = listOf(
                "Rich in Magnesium (64mg!), Iron (3.3mg), Zinc (0.9mg), and Copper in just 2 small squares (28g).",
                "Cocoa flavanols boost blood flow to the brain and heart and help lower blood pressure.",
                "Satisfies sweet cravings with minimal sugar (~3–4g) and zero guilt."
            ),
            bestTimeToEat = "Afternoon focus treat or 1–2 squares after lunch (avoid right before bed if caffeine-sensitive).",
            smartPairing = "Enjoy with walnuts, almonds, or fresh berries for a polyphenol synergy boost.",
            portionTip = "Always choose 80–85%+ cacao (first ingredient cocoa mass, not sugar) and stick to 1–2 squares.",
            extraMicronutrients = listOf("Cocoa Flavanols", "Magnesium (64mg)", "Iron (3.3mg)", "Copper (0.5mg)", "Manganese")
        ),
        "super_olive_oil" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.SEEDS_NUTS,
            benefits = listOf(
                "Cornerstone of heart-longevity diets: oleic acid + oleocanthal polyphenols calm arterial inflammation.",
                "Supplies natural Vitamin E and Vitamin K while keeping saturated fat very low.",
                "Unlocks fat-soluble Vitamins A, D, E, and K from every vegetable on your plate."
            ),
            bestTimeToEat = "Drizzled over salads, cooked vegetables, or used for gentle medium-heat sautéing.",
            smartPairing = "Pair 1 tsp with cooked tomatoes, carrots, or spinach to triple carotenoid absorption!",
            portionTip = "Choose dark-glass cold-pressed Extra-Virgin Olive Oil and measure by the teaspoon (1–2 tsp per meal).",
            extraMicronutrients = listOf("Oleic Acid", "Oleocanthal Polyphenols", "Vitamin E (2mg)", "Vitamin K (8mcg)")
        ),

        // ==================== MEATS & POULTRY ====================
        "super_chicken" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.MEATS,
            benefits = listOf(
                "Provides 31g ultra-lean complete protein per 100g with only 1g saturated fat — gold standard for lean muscle and weight loss.",
                "Rich in Niacin (Vitamin B3, 85% daily!) and Vitamin B6 to convert food cleanly into cellular energy.",
                "Supplies 29mg Magnesium and 27mcg Selenium for thyroid and immune defense."
            ),
            bestTimeToEat = "Lunch or post-workout dinner for rapid muscle repair and long-lasting fullness.",
            smartPairing = "Pair with leafy greens (spinach/broccoli), turmeric + black pepper, and a 1/4 plate of whole grains.",
            portionTip = "Grill, roast, or pan-sear skinless breast gently — avoid deep-frying in batter.",
            extraMicronutrients = listOf("Niacin B3 (13.7mg)", "Vitamin B6 (0.6mg)", "Selenium (27mcg)", "Phosphorus", "Magnesium (29mg)")
        ),
        "super_chicken_thigh" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.MEATS,
            benefits = listOf(
                "Dark poultry meat contains 2x more Zinc (2.1mg) and richer heme Iron than white chicken breast.",
                "Bone-in simmering releases natural glycine and collagen that support joints, tendons, and gut lining.",
                "Juicier and harder to overcook, delivering 24.5g complete protein per 100g."
            ),
            bestTimeToEat = "Lunch or dinner simmered in spice-rich curry or oven-roasted.",
            smartPairing = "Cook with garlic, ginger, shallots, curry leaves, and black pepper; serve with crunchy vegetables.",
            portionTip = "Remove outer skin before cooking if managing LDL cholesterol or calorie targets.",
            extraMicronutrients = listOf("Zinc (2.1mg)", "Collagen & Glycine", "Selenium (24mcg)", "Vitamin B6", "Riboflavin (B2)")
        ),
        "super_goat" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.MEATS,
            benefits = listOf(
                "One of the leanest red meats on Earth: 27g protein, under 1g saturated fat, and lower calories than chicken thigh!",
                "Supercharged with 4.0mg bioavailable Zinc and 3.7mg Heme Iron — directly fighting anemia and boosting immunity.",
                "Naturally rich in Vitamin B12 (1.2mcg), Potassium (405mg), and 26mg Magnesium."
            ),
            bestTimeToEat = "Lunch once or twice weekly for deep iron, zinc, and stamina replenishment.",
            smartPairing = "Slow-cook with shallots, garlic, turmeric, and black pepper alongside drumstick or spinach.",
            portionTip = "Choose lean shoulder or leg cuts and skim surface fat after simmering for a heart-friendly gravy.",
            extraMicronutrients = listOf("Zinc (4.0mg)", "Heme Iron (3.7mg)", "Potassium (405mg)", "Vitamin B12 (1.2mcg)", "Vitamin B6")
        ),
        "super_beef" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.MEATS,
            benefits = listOf(
                "Top red-meat powerhouse for Zinc (4.8mg — 45% daily!), Vitamin B12 (2.5mcg — 100% daily!), and highly absorbable Heme Iron.",
                "Natural dietary source of Creatine and Carnosine for physical strength, power, and brain energy.",
                "Supplies 26.5g complete protein, Selenium (30mcg), and Niacin (B3)."
            ),
            bestTimeToEat = "Lunch or post-strength-training dinner (1–2 times per week).",
            smartPairing = "Serve with Vitamin C-rich broccoli, tomatoes, or fresh lemon and leafy greens for balanced digestion.",
            portionTip = "Pick lean cuts (sirloin, tenderloin, eye of round), trim visible fat, and avoid charred/processed meats.",
            extraMicronutrients = listOf("Zinc (4.8mg)", "Vitamin B12 (2.5mcg)", "Natural Creatine", "Heme Iron (2.6mg)", "Selenium (30mcg)")
        ),
        "super_pork" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.MEATS,
            benefits = listOf(
                "Richest meat source of Thiamine (Vitamin B1 — 75% daily!), essential for nerve function and carbohydrate metabolism.",
                "Lean pork tenderloin has almost the exact same calories and fat as skinless chicken breast (26g protein, 1.2g sat. fat).",
                "Delivers 2.4mg Zinc, 28mg Magnesium, 42mcg Selenium, and Vitamin B6."
            ),
            bestTimeToEat = "Lunch or dinner — especially helpful for active recovery.",
            smartPairing = "Stir-fry lean strips with fresh ginger, garlic, green peas, and broccoli.",
            portionTip = "Choose fresh unprocessed lean tenderloin or trimmed loin (avoid fatty bacon, sausages, or cured meats).",
            extraMicronutrients = listOf("Thiamine B1 (0.9mg)", "Selenium (42mcg)", "Zinc (2.4mg)", "Vitamin B6 (0.7mg)", "Potassium (423mg)")
        ),
        "super_lamb" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.MEATS,
            benefits = listOf(
                "Pasture-raised lamb packs 4.5mg Zinc, 2.6mcg Vitamin B12 (108% daily!), and 1.9mg bioavailable Heme Iron.",
                "Naturally richer in anti-inflammatory Omega-3 fats and Conjugated Linoleic Acid (CLA) than grain-fed meats.",
                "Provides 25.5g complete protein, Selenium, and Niacin for muscle and hormone health."
            ),
            bestTimeToEat = "Lunch once weekly alongside high-fiber vegetables.",
            smartPairing = "Marinate with rosemary, garlic, turmeric, and lemon juice before grilling or braising — herbs cut cooking oxidation!",
            portionTip = "Trim outer fat cap and choose lean leg or loin chops to keep saturated fat modest.",
            extraMicronutrients = listOf("Zinc (4.5mg)", "Vitamin B12 (2.6mcg)", "CLA & Omega-3", "Selenium (26mcg)", "Niacin (B3)")
        ),
        "super_beef_liver" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.MEATS,
            benefits = listOf(
                "Undisputed #1 multivitamin food on Earth: 70mcg Vitamin B12 (~2,900% daily!), 5.3mg Zinc, 6.5mg Heme Iron & 29g lean protein!",
                "Packed with 426mg Choline (brain & liver health), 260mcg Folate, bioavailable Copper, and preformed Vitamin A.",
                "Rapidly lifts energy, red blood cell production, immunity, and stamina in just 1 serving per week."
            ),
            bestTimeToEat = "Lunch once per week (100g serving).",
            smartPairing = "Quickly pan-sear thinly sliced beef liver with red onions, garlic, turmeric, and cracked black pepper — soak in milk 20 mins first for extra mildness.",
            portionTip = "100g once a week gives huge micronutrient coverage without needing excess portions.",
            extraMicronutrients = listOf("Mega Vitamin B12 (70mcg!)", "Choline (426mg)", "Preformed Vitamin A", "Copper (14mg)", "Folate (260mcg)")
        ),
        "super_chicken_liver" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.MEATS,
            benefits = listOf(
                "Richest natural Folate powerhouse (560mcg — 140% daily!) plus 11.6mg Heme Iron and 16.9mcg Vitamin B12!",
                "Delivers 24.5g lean complete protein, 4.0mg Zinc, 290mg Choline, and 82mcg Selenium in just 167 calories.",
                "Mildest, softest organ meat — ideal for rapidly restoring iron stores, red blood cells, and daily energy."
            ),
            bestTimeToEat = "Lunch once or twice per week (100g serving).",
            smartPairing = "Pan-sear quickly with shallots, garlic, curry leaves, turmeric, and cracked black pepper — finish with fresh lemon.",
            portionTip = "Cook gently for 4–5 minutes until just cooked through (overcooking turns liver dry); enjoy 1–2x weekly.",
            extraMicronutrients = listOf("Mega Folate (560mcg!)", "Heme Iron (11.6mg!)", "Vitamin B12 (16.9mcg)", "Selenium (82mcg)", "Choline (290mg)")
        ),
        "super_goat_liver" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.MEATS,
            benefits = listOf(
                "Extraordinary Vitamin B12 giant (52mcg — 2,100%+ daily!) alongside 6.8mg Heme Iron, 4.6mg Zinc & 25.2g lean protein!",
                "Naturally lower in saturated fat (1.4g) than most red meats while supplying 315mg Potassium and 340mg Choline.",
                "Deeply nourishes hemoglobin, nerve clarity, immune resilience, and physical stamina."
            ),
            bestTimeToEat = "Lunch once per week (100g serving).",
            smartPairing = "Sauté with red shallots, ginger-garlic paste, fennel, turmeric, and freshly cracked black pepper.",
            portionTip = "100g once a week delivers massive preformed Vitamin A and B12 — moderate weekly portions are ideal.",
            extraMicronutrients = listOf("Mega Vitamin B12 (52mcg!)", "Zinc (4.6mg)", "Heme Iron (6.8mg)", "Choline (340mg)", "Preformed Vitamin A")
        ),

        // ==================== SEAFOOD & SHELLFISH ====================
        "super_oyster" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.SEAFOOD,
            benefits = listOf(
                "Undisputed #1 Zinc food on Earth (32mg per 6 oysters — nearly 300% daily!) for immunity, hormones, and skin repair.",
                "Packs 16mcg Vitamin B12 (660% daily!), 6.8mcg Vitamin D, 5.1mg Heme Iron, and 47mg Magnesium in just 69 kcal!",
                "Supplies marine Omega-3 EPA/DHA, Copper, and Selenium with almost zero saturated fat."
            ),
            bestTimeToEat = "Lunch or dinner once every 1–2 weeks as a micronutrient super-charge.",
            smartPairing = "Serve steamed or lightly baked with fresh lemon juice, minced garlic, and herbs.",
            portionTip = "Always buy fresh from trusted clean sources and cook thoroughly if pregnant or immunocompromised.",
            extraMicronutrients = listOf("Mega Zinc (32mg!)", "Vitamin B12 (16mcg)", "Vitamin D (6.8mcg)", "Copper (2.4mg)", "Selenium (65mcg)")
        ),
        "super_crab" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.SEAFOOD,
            benefits = listOf(
                "Delivers 9.0mcg Vitamin B12 (375% daily!), 3.8mg Zinc, and 19.4g lean protein with just 0.2g saturated fat!",
                "Provides 91mg Calcium, 34mg Magnesium, 44mcg Selenium, and heart-healthy marine Omega-3.",
                "Low mercury shellfish that supports immunity, nerve clarity, and lean recovery."
            ),
            bestTimeToEat = "Lunch or dinner 1–2 times per week (famous comforting pepper-garlic crab soup!).",
            smartPairing = "Simmer with cracked black pepper, garlic, shallots, turmeric, and fresh curry leaves.",
            portionTip = "Choose steamed, boiled, or light pepper-curry crab instead of buttery cream sauces.",
            extraMicronutrients = listOf("Vitamin B12 (9.0mcg)", "Zinc (3.8mg)", "Selenium (44mcg)", "Copper (0.7mg)", "Omega-3 EPA/DHA")
        ),
        "super_prawn" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.SEAFOOD,
            benefits = listOf(
                "Ultra-clean 24g complete protein in just 99 calories with near-zero saturated fat (0.1g)!",
                "Rich in Astaxanthin (pink marine antioxidant), Iodine (thyroid health), Selenium (40mcg), 37mg Magnesium, and 1.6mg Zinc.",
                "Provides 1.7mcg Vitamin B12 and Choline for brain and nerve energy."
            ),
            bestTimeToEat = "Quick 5-minute lunch or dinner protein anchor.",
            smartPairing = "Flash-sauté with garlic, turmeric, black pepper, and toss with steamed broccoli or green peas.",
            portionTip = "Prawns are very low in saturated fat; avoid deep-frying in batter so they stay ultra-light.",
            extraMicronutrients = listOf("Astaxanthin", "Iodine (40mcg)", "Selenium (40mcg)", "Magnesium (37mg)", "Vitamin B12 (1.7mcg)")
        ),
        "super_mackerel" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.SEAFOOD,
            benefits = listOf(
                "Extraordinary 97mg Magnesium + 16mcg Vitamin D (100%+ daily!) + 8.7mcg Vitamin B12 in a single fillet!",
                "One of the richest sources of heart- and brain-protecting Omega-3 EPA & DHA fatty acids (~2.6g per 100g).",
                "Supplies 19.3g protein, 1.6mg iron, and 44mcg Selenium for thyroid and cardiovascular resilience."
            ),
            bestTimeToEat = "Lunch or dinner 1–2 times per week.",
            smartPairing = "Grill with turmeric, lemon, and black pepper or cook in light tangy tamarind fish curry.",
            portionTip = "Choose smaller Indian or Atlantic mackerel (very low mercury compared to giant King Mackerel).",
            extraMicronutrients = listOf("Vitamin D (16mcg!)", "Magnesium (97mg!)", "Omega-3 EPA+DHA (2.6g)", "Vitamin B12 (8.7mcg)", "Selenium (44mcg)")
        ),
        "super_tuna" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.SEAFOOD,
            benefits = listOf(
                "29g lean complete protein in just 132 calories with 44mg Magnesium and near-zero saturated fat.",
                "Massive 90mcg Selenium (160% daily!) to power antioxidant glutathione enzymes and healthy thyroid hormones.",
                "Delivers 2.2mcg Vitamin B12, 2.0mcg Vitamin D, and Niacin (Vitamin B3)."
            ),
            bestTimeToEat = "Post-workout lunch or light high-protein dinner.",
            smartPairing = "Pan-sear with cracked black pepper and lemon, or toss flaked tuna with avocado, red onion, and cucumber.",
            portionTip = "Choose skipjack or light tuna (lowest mercury) 1–2 times per week.",
            extraMicronutrients = listOf("Selenium (90mcg!)", "Niacin B3 (18mg)", "Vitamin B12 (2.2mcg)", "Vitamin D (2.0mcg)", "Magnesium (44mg)")
        ),
        "super_anchovies" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.SEAFOOD,
            benefits = listOf(
                "Eating whole tiny anchovies (nethili) gives 147mg bioavailable Calcium, 2.8mg Heme Iron, and 35mg Magnesium!",
                "Rich in clean, ultra-low-mercury marine Omega-3 EPA/DHA, 1.5mg Zinc, and 36mcg Selenium.",
                "Zero carb, high-protein coastal superfood for strong bones and heart rhythm."
            ),
            bestTimeToEat = "Lunch or dinner 1–2 times per week.",
            smartPairing = "Cook in spiced garlic-tamarind curry or air-fry crisp with turmeric and curry leaves.",
            portionTip = "Choose fresh anchovies (far lower sodium than salt-cured canned anchovies).",
            extraMicronutrients = listOf("Calcium (147mg)", "Omega-3 EPA+DHA", "Heme Iron (2.8mg)", "Selenium (36mcg)", "Niacin (B3)")
        ),
        "super_mathi" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.SEAFOOD,
            benefits = listOf(
                "Elite EPA & DHA marine Omega-3 powerhouse for heart rhythm, lower triglycerides, and brain clarity.",
                "Delivers huge Vitamin B12 (8.9mcg!), Vitamin D (4.8mcg), Calcium (382mg with soft bones), and 24g protein!",
                "Small low-food-chain fish — among the cleanest, lowest-mercury seafood on Earth."
            ),
            bestTimeToEat = "Lunch or dinner 2–3 times per week.",
            smartPairing = "Cook in light tamarind-turmeric-garlic curry or grill with lemon and cracked black pepper.",
            portionTip = "Eating the soft cooked bones (fresh or canned) gives a massive 380mg+ Calcium bonus!",
            extraMicronutrients = listOf("Omega-3 EPA+DHA (1.5g)", "Vitamin B12 (8.9mcg)", "Vitamin D (4.8mcg)", "Selenium (52mcg)", "CoQ10")
        ),
        "super_salmon" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.SEAFOOD,
            benefits = listOf(
                "One of the richest natural food sources of Vitamin D (11mcg+) and anti-inflammatory Omega-3 EPA/DHA.",
                "Provides 22g lean complete protein, 3.2mcg Vitamin B12, Potassium (490mg), and Selenium.",
                "Natural pink astaxanthin antioxidant protects skin, joints, and heart cells."
            ),
            bestTimeToEat = "Lunch or dinner 1–2 times per week.",
            smartPairing = "Bake or pan-sear with lemon, garlic, and serve alongside steamed broccoli and sweet potato.",
            portionTip = "Cook gently on medium heat until just flaky — overcooking dries out delicate Omega-3 fats.",
            extraMicronutrients = listOf("Omega-3 EPA+DHA (2.2g)", "Vitamin D (11mcg)", "Vitamin B12 (3.2mcg)", "Astaxanthin", "Selenium (41mcg)")
        ),

        // ==================== EGGS & DAIRY ====================
        "super_eggs" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.DAIRY_EGGS,
            benefits = listOf(
                "Gold-standard complete protein (6.3g per whole egg) with all 9 essential amino acids for muscle and satiety.",
                "Top dietary source of Choline (~147mg per egg) for sharp memory, brain health, and liver support.",
                "Yolks supply bioavailable Vitamin D (1.1mcg), Vitamin B12 (0.55mcg), Zinc, Selenium, and eye-protecting Lutein!"
            ),
            bestTimeToEat = "Breakfast (keeps hunger flat for 4+ hours) or added to lunch/dinner.",
            smartPairing = "Cook with spinach, tomatoes, onions, and turmeric + pepper for a complete 10-minute meal.",
            portionTip = "Eat the whole egg including the yolk — almost all Choline, Vitamin D, B12, Zinc, and Lutein live in the yolk!",
            extraMicronutrients = listOf("Choline (147mg)", "Vitamin B12 (0.55mcg)", "Vitamin D (1.1mcg)", "Selenium (15mcg)", "Lutein")
        ),
        "super_milk" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.DAIRY_EGGS,
            benefits = listOf(
                "Easy daily Pure-Veg anchor for Calcium (300mg), Vitamin B12 (1.2mcg), Vitamin D (2.9mcg), and 8.2g complete protein.",
                "Supplies Riboflavin (Vitamin B2), Potassium (366mg), and Phosphorus for strong bones and teeth.",
                "Hydrates and supports muscle repair after exercise."
            ),
            bestTimeToEat = "Breakfast or warm in the evening with a pinch of turmeric & black pepper.",
            smartPairing = "Enjoy warm with turmeric + black pepper before bed, or blend with soaked chia seeds and berries.",
            portionTip = "Choose low-fat or toned fortified milk if watching saturated fat and LDL cholesterol.",
            extraMicronutrients = listOf("Calcium (300mg)", "Vitamin D (2.9mcg)", "Vitamin B12 (1.2mcg)", "Riboflavin (B2)", "Potassium (366mg)")
        ),
        "super_greek_yogurt" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.DAIRY_EGGS,
            benefits = listOf(
                "Thick strained probiotic powerhouse with 15g+ protein per cup — double regular curd!",
                "Live active cultures strengthen gut immunity, soothe digestion, and improve mineral uptake.",
                "Delivers Calcium (200mg), Vitamin B12 (1.2mcg), Zinc (1.0mg), and Phosphorus with very low carbs."
            ),
            bestTimeToEat = "Breakfast bowl, lunch side (pachadi/raita), or high-protein afternoon snack.",
            smartPairing = "Top with pumpkin seeds, chia seeds, berries, or finely diced cucumber & red onion.",
            portionTip = "Choose plain unsweetened yogurt (zero added sugar) and never boil it — heat kills live probiotics!",
            extraMicronutrients = listOf("Live Probiotics", "Calcium (200mg)", "Vitamin B12 (1.2mcg)", "Phosphorus", "Iodine")
        ),
        "super_kefir" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.DAIRY_EGGS,
            benefits = listOf(
                "Contains 30+ strains of beneficial probiotic bacteria and yeasts — far more diverse than regular yogurt!",
                "99% lactose-free thanks to fermentation, making it super gentle on sensitive stomachs.",
                "Provides 9g complete protein, 316mg Calcium, Vitamin B12, Vitamin D, and Magnesium."
            ),
            bestTimeToEat = "Morning drink, post-lunch digestive cooler, or evening smoothie base.",
            smartPairing = "Stir in 1 tbsp ground flaxseeds or chia seeds to pair live probiotics with prebiotic fiber.",
            portionTip = "Always buy plain unsweetened kefir and serve chilled (never heat) to keep cultures alive.",
            extraMicronutrients = listOf("30+ Probiotic Strains", "Calcium (316mg)", "Vitamin B12 (0.7mcg)", "Vitamin K2", "Riboflavin")
        ),
        "super_curd" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.DAIRY_EGGS,
            benefits = listOf(
                "Everyday living probiotic food that soothes digestion, cools the body, and strengthens gut immunity.",
                "Provides 240mg bioavailable Calcium, 7g complete protein, 1.2mg Zinc, and 0.8mcg Vitamin B12 per cup!",
                "Natural fermentation reduces lactose, making curd gentler than plain milk."
            ),
            bestTimeToEat = "Lunch side, whisked into spiced buttermilk, or afternoon cooling snack.",
            smartPairing = "Mix with diced cucumber, raw red onion, ginger, and roasted cumin for a probiotic + prebiotic synbiotic bowl.",
            portionTip = "Never boil curd — heat kills its live beneficial bacteria! Enjoy chilled or at room temperature.",
            extraMicronutrients = listOf("Live Probiotics", "Calcium (240mg)", "Vitamin B12 (0.8mcg)", "Zinc (1.2mg)", "Riboflavin (B2)")
        ),
        "super_potato" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.VEGETABLES,
            benefits = listOf(
                "One medium skin-on boiled potato packs 620mg Potassium — nearly 50% MORE Potassium than a banana!",
                "Ranks #1 on the Satiety Index (most filling whole food per calorie) when boiled or roasted without frying.",
                "Supplies 29mg Vitamin C, 34mg Magnesium, Vitamin B6, and gut-feeding resistant starch when cooled!"
            ),
            bestTimeToEat = "Lunch or post-workout meal paired with protein and leafy greens.",
            smartPairing = "Cool boiled potatoes before tossing into curry or salad — cooling creates resistant starch that lowers blood sugar spikes!",
            portionTip = "Always boil, steam, or roast with skin on instead of deep-frying into fries or chips.",
            extraMicronutrients = listOf("Potassium (620mg!)", "Vitamin C (29mg)", "Vitamin B6 (0.4mg)", "Magnesium (34mg)", "Resistant Starch")
        ),
        "super_paneer" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.DAIRY_EGGS,
            benefits = listOf(
                "Delivers 18.3g complete slow-digesting casein protein per 100g — ideal for vegetarian muscle repair and overnight fullness.",
                "Calcium powerhouse (480mg — nearly half your daily goal!) plus 2.7mg bioavailable Zinc and 0.8mcg Vitamin B12.",
                "Virtually zero carbohydrates (1.2g) with a very Low GI, keeping blood sugar flat after meals."
            ),
            bestTimeToEat = "Lunch or dinner protein anchor (slow-digesting casein also prevents late-night hunger!).",
            smartPairing = "Pan-sear cubes lightly with spinach, tomatoes, turmeric, and cracked black pepper — avoid deep-frying.",
            portionTip = "Choose fresh low-fat or toned-milk paneer if managing LDL cholesterol or calorie targets; stick to 75–100g per meal.",
            extraMicronutrients = listOf("Calcium (480mg!)", "Complete Casein Protein", "Zinc (2.7mg)", "Vitamin B12 (0.8mcg)", "Phosphorus")
        ),
        "super_cottage_tofu" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.DAIRY_EGGS,
            benefits = listOf(
                "Reliable 14–16g pure-vegetarian protein per 100g to hit daily muscle and satiety targets effortlessly.",
                "Calcium-set tofu also delivers 350mg Calcium, 2.7mg Iron, 58mg Magnesium, and heart-healthy isoflavones.",
                "Slow-digesting casein protein in cottage cheese/paneer prevents late-night hunger."
            ),
            bestTimeToEat = "Lunch or dinner protein anchor alongside leafy greens and vegetables.",
            smartPairing = "Pan-sear cubes with broccoli, tomatoes, turmeric, and black pepper — zero deep frying needed.",
            portionTip = "Choose firm tofu or low-fat paneer/cottage cheese if managing cholesterol.",
            extraMicronutrients = listOf("Complete Protein", "Calcium (200–350mg)", "Selenium", "Phosphorus", "Magnesium")
        ),

        // ==================== GRAINS & PULSES ====================
        "super_soya" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.GRAINS_PULSES,
            benefits = listOf(
                "Undisputed #1 complete plant protein powerhouse: 28.6g protein with all 9 essential amino acids + rich leucine per cooked cup!",
                "Delivers massive minerals in one bowl: 148mg Magnesium, 8.8mg Iron, 886mg Potassium, 175mg Calcium & 2.0mg Zinc!",
                "Isoflavones and 10.3g soluble fiber clinically support lower LDL cholesterol, bone strength, and steady blood sugar."
            ),
            bestTimeToEat = "Lunch or post-workout dinner as spiced soya curry, stir-fry, or boiled edamame/soybean salad.",
            smartPairing = "Squeeze fresh lemon or cook with tomatoes — Vitamin C multiplies absorption of soya's massive 8.8mg plant iron!",
            portionTip = "Soak whole soybeans 8 hours and pressure-cook well (or boil soya chunks 5 mins and squeeze clean) for smooth digestion.",
            extraMicronutrients = listOf("Complete Plant Protein (28.6g!)", "Potassium (886mg!)", "Magnesium (148mg!)", "Iron (8.8mg)", "Isoflavones")
        ),
        "super_lentils_chickpeas" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.GRAINS_PULSES,
            benefits = listOf(
                "Longevity staple eaten daily in all 5 Blue Zones: 14.5g protein, 12.2g fiber, 72mg Magnesium, 2.5mg Zinc & 5.2mg Iron!",
                "Low-GI resistant starch + soluble fiber simultaneously lower HbA1c and bad LDL cholesterol.",
                "Delivers ~90% of daily Folate (Vitamin B9) in a single cooked cup."
            ),
            bestTimeToEat = "Daily at lunch or dinner as thick cooked dhal, sundal, hummus, or sprouted salad.",
            smartPairing = "Soak 6–8 hours before cooking (unlocks Magnesium & Zinc) and squeeze fresh lemon before eating (triples Iron uptake!).",
            portionTip = "Eat the thick whole cooked lentils/chickpeas — watery dal broth alone misses most protein and fiber.",
            extraMicronutrients = listOf("Folate (358mcg)", "Potassium (730mg)", "Magnesium (72mg)", "Zinc (2.5mg)", "Iron (5.2mg)")
        ),
        "super_ulundhu" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.GRAINS_PULSES,
            benefits = listOf(
                "Whole black-skin urad dal is a muscle & bone builder with 12g protein, 110mg Magnesium, and 2.1mg Zinc!",
                "Rich in soluble mucilage fiber, potassium, and iron for steady energy and gut support.",
                "Fermenting black gram breaks down phytic acid so minerals absorb effortlessly."
            ),
            bestTimeToEat = "Breakfast (idli/dosai/kanji) or lunch as thick dal.",
            smartPairing = "Pair with millets (ragi/kambu) or ferment overnight for superior protein and mineral absorption.",
            portionTip = "Use whole black-skin urad dal whenever possible — the black hull holds extra fiber, magnesium, and antioxidants.",
            extraMicronutrients = listOf("Magnesium (110mg)", "Zinc (2.1mg)", "Potassium (480mg)", "Folate", "Iron (3.8mg)")
        ),
        "super_kollu" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.GRAINS_PULSES,
            benefits = listOf(
                "High-protein, high-polyphenol pulse prized for weight management, lower cholesterol, and glucose control.",
                "Supplies 11g protein, 6.5g fiber, 90mg Magnesium, 145mg Calcium, and 3.5mg Iron per serving.",
                "Exceptionally low glycemic index that suppresses cravings for hours."
            ),
            bestTimeToEat = "Lunch as spiced rasam, thick sundal, or savory protein pancakes.",
            smartPairing = "Sprout overnight and toss with fresh grated carrot, red onion, and lemon juice.",
            portionTip = "Soak 8–10 hours and pressure-cook well with ginger, cumin, and garlic for smooth digestion.",
            extraMicronutrients = listOf("Calcium (145mg)", "Magnesium (90mg)", "Iron (3.5mg)", "Polyphenols", "Molybdenum")
        ),
        "super_kurakkan" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.GRAINS_PULSES,
            benefits = listOf(
                "Richest grain source of Calcium on Earth (~344mg per 100g — over 10x white rice and higher than milk!).",
                "High in natural iron, 68mg Magnesium, amino acid methionine, and slow-release Low-GI fiber.",
                "Naturally gluten-free and keeps blood sugar remarkably steady for hours."
            ),
            bestTimeToEat = "Breakfast porridge/pittu/dosa or light lunch.",
            smartPairing = "Pair with curd/buttermilk or leafy greens + lemon for a bone-and-iron powerhouse meal.",
            portionTip = "Fermenting finger millet flour overnight boosts Calcium, Iron, and Zinc absorption even further.",
            extraMicronutrients = listOf("Calcium (172mg/serving)", "Magnesium (68mg)", "Methionine", "Polyphenols", "Tryptophan")
        ),
        "super_kambu" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.GRAINS_PULSES,
            benefits = listOf(
                "Mineral champion among millets: rich in Iron (4.0mg), Magnesium (68mg), Zinc (1.6mg), and Niacin (Vitamin B3).",
                "Low-GI complex grain that cools the body and sustains steady afternoon energy.",
                "Naturally gluten-free with gut-nourishing prebiotic fiber."
            ),
            bestTimeToEat = "Breakfast or midday lunch (fermented koozh, dosa, or millet rice).",
            smartPairing = "Enjoy with spiced buttermilk, raw red shallots, and green peas or lentils.",
            portionTip = "Buy whole grain or freshly milled pearl millet flour in small batches so natural oils stay fresh.",
            extraMicronutrients = listOf("Iron (4.0mg)", "Magnesium (68mg)", "Zinc (1.6mg)", "Niacin (B3)", "Phosphorus")
        ),
        "super_thinai" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.GRAINS_PULSES,
            benefits = listOf(
                "Gentle, light-digesting Low-GI millet packed with Vitamin B1 (Thiamine), Magnesium, and 4g+ fiber.",
                "Supports healthy nerve function, steady HbA1c, and lower blood triglycerides.",
                "Cooks fluffy like rice in 15 minutes — the easiest everyday white-rice upgrade."
            ),
            bestTimeToEat = "Breakfast upma/pongal or lunch grain anchor (1/4 plate).",
            smartPairing = "Serve with thick lentil sambar and a generous side of spinach or drumstick.",
            portionTip = "Rinse twice and soak 20 minutes before cooking for fluffy, separate grains.",
            extraMicronutrients = listOf("Thiamine (B1)", "Magnesium (48mg)", "Iron", "Zinc (1.2mg)", "Copper")
        ),
        "super_kavuni" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.GRAINS_PULSES,
            benefits = listOf(
                "Deep purple-black bran is loaded with anthocyanin antioxidants (comparable to blueberries!) for heart and artery protection.",
                "Retains intact whole-grain bran with Magnesium (44mg), Iron (1.5mg), Zinc (0.9mg), and Low-GI fiber.",
                "Far gentler on blood sugar than polished white rice."
            ),
            bestTimeToEat = "Breakfast savory porridge or lunch (1/2 cup cooked portion).",
            smartPairing = "Pair with lentils, roasted vegetables, or grilled fish for a balanced whole-food bowl.",
            portionTip = "Soak 6–8 hours before pressure-cooking and cook in the soaking water so you keep all purple anthocyanins!",
            extraMicronutrients = listOf("Anthocyanins", "Vitamin E", "Magnesium (44mg)", "Zinc (0.9mg)", "Iron (1.5mg)")
        ),
        "super_mappillai" to SuperfoodRichInfo(
            group = SuperfoodBrowseGroup.GRAINS_PULSES,
            benefits = listOf(
                "Heirloom whole red rice packed with proanthocyanidins, Magnesium (52mg), Zinc (1.1mg), and Iron.",
                "Low-to-medium GI fiber slows glucose release and fuels long-lasting physical stamina.",
                "Rich in B-vitamins lost during white-rice polishing."
            ),
            bestTimeToEat = "Lunch grain portion (keep to 1/4 of your plate alongside veggies and protein).",
            smartPairing = "Pair with thick lentil curry, okra/drumstick, and curd for an ideal steady-glucose meal.",
            portionTip = "Soak 30–60 minutes before cooking for soft, nutty red grains with intact bran.",
            extraMicronutrients = listOf("Proanthocyanidins", "Magnesium (52mg)", "Zinc (1.1mg)", "Vitamin B6", "Manganese")
        )
    )

    private val byFoodId: Map<String, SuperfoodRichInfo> = mapOf(
        "sf_mango" to byId["super_mango"]!!,
        "sf_banana" to byId["super_banana"]!!,
        "sf_pomegranate" to byId["super_pomegranate"]!!,
        "sf_papaya" to byId["super_papaya"]!!,
        "sf_guava" to byId["super_guava"]!!,
        "sf_apple" to byId["super_apple"]!!,
        "sf_orange" to byId["super_orange"]!!,
        "sf_watermelon" to byId["super_watermelon"]!!,
        "sf_grapes" to byId["super_grapes"]!!,
        "sf_pineapple" to byId["super_pineapple"]!!,
        "sf_dates" to byId["super_dates"]!!,
        "sf_coconut" to byId["super_coconut"]!!,
        "sf_lemon" to byId["super_lemon"]!!,
        "sf_carrot" to byId["super_carrot"]!!,
        "sf_beetroot" to byId["super_beetroot"]!!,
        "sf_broccoli" to byId["super_broccoli"]!!,
        "sf_tomato" to byId["super_tomato"]!!,
        "sf_drumstick" to byId["super_drumstick"]!!,
        "sf_okra" to byId["super_okra"]!!,
        "sf_bitter_gourd" to byId["super_bitter_gourd"]!!,
        "sf_garlic" to byId["super_garlic"]!!,
        "sf_onion" to byId["super_onion"]!!,
        "sf_cauliflower" to byId["super_cauliflower"]!!,
        "sf_cucumber" to byId["super_cucumber"]!!,
        "sf_green_peas" to byId["super_green_peas"]!!,
        "sf_chicken" to byId["super_chicken"]!!,
        "sf_chicken_thigh" to byId["super_chicken_thigh"]!!,
        "sf_goat" to byId["super_goat"]!!,
        "sf_beef" to byId["super_beef"]!!,
        "sf_pork" to byId["super_pork"]!!,
        "sf_lamb" to byId["super_lamb"]!!,
        "sf_oyster" to byId["super_oyster"]!!,
        "sf_crab" to byId["super_crab"]!!,
        "sf_prawn" to byId["super_prawn"]!!,
        "sf_mackerel" to byId["super_mackerel"]!!,
        "sf_tuna" to byId["super_tuna"]!!,
        "sf_anchovies" to byId["super_anchovies"]!!,
        "sf_cashews" to byId["super_cashews"]!!,
        "sf_pistachios" to byId["super_pistachios"]!!,
        "sf_almonds" to byId["super_almonds"]!!,
        "sf_peanuts" to byId["super_peanuts"]!!,
        "sf_sunflower_seeds" to byId["super_sunflower_seeds"]!!,
        "sf_hazelnuts" to byId["super_hazelnuts"]!!,
        "sf_curd" to byId["super_curd"]!!,
        "sf_potato" to byId["super_potato"]!!,
        "sf_beef_liver" to byId["super_beef_liver"]!!,
        "sf_chicken_liver" to byId["super_chicken_liver"]!!,
        "sf_goat_liver" to byId["super_goat_liver"]!!,
        "sf_soya" to byId["super_soya"]!!,
        "sf_strawberry" to byId["super_strawberry"]!!,
        "sf_jackfruit" to byId["super_jackfruit"]!!,
        "sf_wood_apple" to byId["super_wood_apple"]!!,
        "sf_paneer" to byId["super_paneer"]!!
    )

    private fun fallback(sf: Superfood): SuperfoodRichInfo {
        val grp = when (sf.groceryCategory) {
            GroceryCategory.FRESH_PRODUCE -> SuperfoodBrowseGroup.VEGETABLES
            GroceryCategory.PROTEINS -> when (sf.dietType) {
                DietaryMode.SEAFOOD -> SuperfoodBrowseGroup.SEAFOOD
                DietaryMode.NON_VEG -> SuperfoodBrowseGroup.MEATS
                else -> SuperfoodBrowseGroup.DAIRY_EGGS
            }
            GroceryCategory.GRAINS_MILLETS, GroceryCategory.PULSES_LENTILS -> SuperfoodBrowseGroup.GRAINS_PULSES
            GroceryCategory.SPICES_SUPERFOODS, GroceryCategory.PANTRY_OILS -> SuperfoodBrowseGroup.SEEDS_NUTS
        }
        return SuperfoodRichInfo(
            group = grp,
            benefits = listOf(
                sf.tagline.ifBlank { "Nutrient-dense whole food supporting everyday energy and micronutrient balance." },
                "Provides ${sf.proteinG}g protein, ${sf.fiberG}g fiber, and ${sf.magnesiumMg.toInt()}mg magnesium per serving."
            ),
            bestTimeToEat = "Enjoy daily as part of a balanced breakfast, lunch, or snack.",
            smartPairing = "Combine with leafy greens, fresh lemon, or healthy fats for maximum nutrient uptake.",
            portionTip = "Start with 1 standard serving (${sf.servingLabel}) daily.",
            extraMicronutrients = sf.keyNutrients
        )
    }
}
