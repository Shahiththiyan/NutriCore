package com.nutricore.app.domain.model

enum class NutrientCategory(val label: String) {
    MACROS("Macros"),
    VITAMINS("Vitamins"),
    MINERALS("Minerals"),
    HEART_SUGAR("Heart & Sugar")
}

data class NutrientLesson(
    val id: String,
    val name: String,
    val tamilContext: String,
    val category: NutrientCategory,
    val dailyTargetHint: String,
    val tagline: String,
    val whyItMatters: String,
    val lowSigns: List<String>,
    val tamilKitchenTip: String,
    val abroadTip: String,
    val mythBuster: String,
    val accentHex: Long,
    val imageAsset: String,
    val metricKey: String,
    val boostsAbsorption: String = "",
    val blocksAbsorption: String = ""
)

data class TamilNutritionFact(
    val title: String,
    val body: String,
    val tag: String
)

object EssentialNutrientsLibrary {

    val quickFacts: List<TamilNutritionFact> = listOf(
        TamilNutritionFact(
            title = "Soaking seeds & lentils unlocks Magnesium and Zinc",
            body = "Whole grains, pumpkin seeds, and legumes contain phytic acid that binds Magnesium and Zinc. Soaking overnight or fermenting boosts mineral absorption by up to 50%!",
            tag = "Magnesium & Zinc"
        ),
        TamilNutritionFact(
            title = "Don't drink tea or coffee right after lunch!",
            body = "Tannins in coffee and tea can block up to 60% of plant iron absorption from spinach, moringa, and lentils. Wait 45 minutes — and squeeze lemon or eat Amla/citrus with meals instead.",
            tag = "Iron Absorption"
        ),
        TamilNutritionFact(
            title = "Why fermented foods unlock hidden minerals",
            body = "Natural fermentation (curd, Greek yogurt, fermented batters) breaks down phytic acid in grains and legumes, unlocking hidden Iron, Zinc, and Calcium while feeding healthy gut bacteria.",
            tag = "Nutrition Science"
        ),
        TamilNutritionFact(
            title = "Choose cold-pressed natural oils over reused frying oils",
            body = "Reheated commercial frying oils and ultra-processed bakery shortening create harmful oxidized fats. Fresh home-cooked meals using measured cold-pressed oils (olive, sesame, coconut) and fiber-rich lentils support steady heart health.",
            tag = "Healthy Cooking"
        ),
        TamilNutritionFact(
            title = "Never pick Karuveppilai (curry leaves) off your plate",
            body = "Fresh curry leaves are packed with bioavailable calcium, iron, and carbazole antioxidants that help steady post-meal blood sugar. Grind them into Karuveppilai Podi so every bite counts.",
            tag = "Hidden Superfood"
        ),
        TamilNutritionFact(
            title = "Turmeric needs Black Pepper (Milagu) to work",
            body = "Piperine in freshly cracked black pepper increases your body's absorption of curcumin from turmeric by up to 20x — a classic spice synergy for everyday cooking!",
            tag = "Spice Synergy"
        )
    )

    val lessons: List<NutrientLesson> = listOf(
        NutrientLesson(
            id = "learn_magnesium",
            name = "Magnesium",
            tamilContext = "Master Mineral • 300+ Enzymes, Deep Sleep & Nerve Calm",
            category = NutrientCategory.MINERALS,
            dailyTargetHint = "310–420 mg / day",
            tagline = "Powers deep sleep, muscle relaxation, steady heartbeat, and healthy insulin sensitivity.",
            whyItMatters = "Over half of adults fall short on Magnesium because refined white rice and flour lose 75%+ of their natural magnesium during milling. Stress, intense workouts, and high sugar intake also burn through Magnesium rapidly — yet your body needs it for over 300 vital enzyme reactions, calm nerves, ATP energy, and Vitamin D activation.",
            lowSigns = listOf(
                "Restless sleep, waking up tired, or difficulty unwinding at night",
                "Calf cramps, eyelid twitches, or tense shoulders",
                "Afternoon energy crashes, chocolate cravings, or sluggish insulin response"
            ),
            tamilKitchenTip = "Add 2 tbsp Roasted Pumpkin Seeds (150mg Mg!), Soya (148mg), Dark Chocolate 85%, Spinach & Kale, Whole Lentils, or Black Sesame daily. Soak grains and legumes before cooking to maximize absorption.",
            abroadTip = "Keep unsalted pepitas (pumpkin seeds), raw almonds/walnuts, baby spinach, whole lentils, and 85% dark chocolate as everyday staples.",
            mythBuster = "Vitamin D cannot be activated in your liver and kidneys without Magnesium — fixing low Magnesium makes your Vitamin D work far better!",
            accentHex = 0xFF2563EB,
            imageAsset = "sf_pumpkin_seeds.webp",
            metricKey = "magnesium",
            boostsAbsorption = "Soaking seeds/legumes overnight, Vitamin B6 (banana, spinach), and Vitamin D",
            blocksAbsorption = "Heavy alcohol, excess refined sugar, and very high-dose single-pill zinc supplements"
        ),
        NutrientLesson(
            id = "learn_zinc",
            name = "Zinc",
            tamilContext = "Immunity Shield, Hormone Balance & Tissue Repair",
            category = NutrientCategory.MINERALS,
            dailyTargetHint = "8–12.5 mg / day",
            tagline = "Defends your immune system, balances hormones, heals skin, and builds lean muscle.",
            whyItMatters = "Unlike Iron, your body has no large storage vault for Zinc — you must replenish it through food every single day. Zinc drives immune white blood cell production, testosterone & thyroid hormone balance, sharp taste/smell, clear skin, and rapid muscle recovery after training.",
            lowSigns = listOf(
                "Catching frequent colds or slow recovery from minor cuts",
                "Hair shedding, brittle nails with white spots, or dull skin",
                "Low stamina, reduced appetite, or slower workout recovery"
            ),
            tamilKitchenTip = "Top bioavailable Zinc foods include Oysters, Beef/Goat/Chicken Liver, Whole Lentils & Chickpeas (2.5mg), Soya (2.0mg), Pumpkin Seeds (2.2mg), Sardines, Whole Eggs, and Whole Black Gram.",
            abroadTip = "Pair plant Zinc (lentils, chickpeas, pumpkin seeds) with protein and soak/sprout legumes so your body absorbs maximum Zinc.",
            mythBuster = "Eating Zinc alongside protein enhances absorption — enjoy pumpkin seeds over Greek yogurt or pair whole lentils with eggs/fish/tofu.",
            accentHex = 0xFFEC4899,
            imageAsset = "sf_lentils_chickpeas.webp",
            metricKey = "zinc",
            boostsAbsorption = "Eating alongside protein (eggs, yogurt, fish, lentils) and soaking/sprouting legumes & seeds",
            blocksAbsorption = "Unsoaked whole grains high in phytates and mega-dose iron pills taken at the same time"
        ),
        NutrientLesson(
            id = "learn_protein",
            name = "Protein",
            tamilContext = "Muscle, Metabolism & Satiety Builder",
            category = NutrientCategory.MACROS,
            dailyTargetHint = "0.9–1.8 g per kg body weight",
            tagline = "Repairs muscles, builds hormones & enzymes, and prevents carb-crash hunger.",
            whyItMatters = "Everyday grain-heavy plates often lean 70%+ toward rice or refined carbs. Getting enough protein at every meal protects lean muscle mass as you age, stabilizes blood sugar after meals, keeps you full longer, and supports hair, skin, and immunity.",
            lowSigns = listOf(
                "Feeling hungry 1–2 hours after a big rice or dosai meal",
                "Slow workout recovery, muscle loss, or afternoon energy dips",
                "Thinning hair, brittle nails, or frequent sugar cravings"
            ),
            tamilKitchenTip = "Build every plate around a protein anchor first: Soya, Whole Lentils & Chickpeas, Greek Yogurt, Curd, Paneer/Tofu, Eggs, Chicken, or Fish before plating rice.",
            abroadTip = "Keep plain 0–2% Greek Yogurt, extra-firm tofu, edamame, eggs, and wild canned sardines stocked for instant 15–25g protein additions.",
            mythBuster = "Dal water alone is mostly starch & water — eat the thick cooked lentils (kadayal/sundal/adai) to get real protein.",
            accentHex = 0xFF2563EB,
            imageAsset = "dish_sundal_protein.webp",
            metricKey = "protein"
        ),
        NutrientLesson(
            id = "learn_iron",
            name = "Iron",
            tamilContext = "Energy, Oxygen & Anemia Shield",
            category = NutrientCategory.MINERALS,
            dailyTargetHint = "11–18 mg / day",
            tagline = "Carries oxygen in your blood to power your brain, stamina, and red blood cells.",
            whyItMatters = "Iron deficiency is the #1 hidden micronutrient gap globally — especially among women. Without enough iron, cells cannot produce steady energy even when you sleep 8 hours.",
            lowSigns = listOf(
                "Persistent fatigue, brain fog, or shortness of breath on stairs",
                "Pale inner eyelids, cold hands/feet, or brittle spoon-shaped nails",
                "Dizziness when standing up quickly"
            ),
            tamilKitchenTip = "Heme iron (beef, chicken, and goat liver, sardines) absorbs best. Plant iron (soya, spinach, moringa, black sesame, lentils) absorbs up to 3x better when paired with Vitamin C (lemon, amla, guava, strawberries). Keep tea/coffee 45 mins away from meals!",
            abroadTip = "Cook spinach/kale in a cast-iron skillet, sprinkle toasted black sesame & pumpkin seeds on bowls, and add fresh lemon juice right before eating.",
            mythBuster = "Jaggery alone won't cure low iron — a full bowl of soya, lentils, or moringa leaves gives far more iron with zero sugar spike.",
            accentHex = 0xFFE11D48,
            imageAsset = "sf_spinach_kale.webp",
            metricKey = "iron",
            boostsAbsorption = "Fresh Vitamin C right with the meal: Lemon, Amla, Guava, Strawberries, Tomato, or Drumstick",
            blocksAbsorption = "Tea or coffee within 45 minutes of meals (tannins block up to 60% of plant iron!)"
        ),
        NutrientLesson(
            id = "learn_b12",
            name = "Vitamin B12",
            tamilContext = "Nerve Protection & Mental Clarity",
            category = NutrientCategory.VITAMINS,
            dailyTargetHint = "2.4 mcg / day",
            tagline = "Protects nerve sheaths, sharpens memory, and powers DNA & red blood cell formation.",
            whyItMatters = "Vitamin B12 is essential for your nervous system and focus, yet it is naturally absent in unprocessed plant foods. Pure Veg and predominantly plant-based eaters are at high risk of silent deficiency over months or years.",
            lowSigns = listOf(
                "Tingling or numbness ('pins and needles') in hands or feet",
                "Brain fog, forgetfulness, low mood, or unexplained tiredness",
                "Sore red tongue or mouth ulcers"
            ),
            tamilKitchenTip = "Include daily fortified milk, Greek yogurt, or plain curd. Whole eggs, sardines, mackerel, salmon, and beef/chicken/goat liver are the richest natural B12 powerhouses.",
            abroadTip = "Fortified milk, plain Greek yogurt, curd, eggs, and sardines make meeting daily Vitamin B12 effortless.",
            mythBuster = "Fermented batter (idli/dosai) provides great gut benefits, but modern hygienic kitchens rarely generate enough reliable B12 without dairy, seafood, eggs, or fortified foods.",
            accentHex = 0xFFEC4899,
            imageAsset = "superfood_diaspora_wellness.webp",
            metricKey = "b12"
        ),
        NutrientLesson(
            id = "learn_vit_d",
            name = "Vitamin D",
            tamilContext = "Sunshine Hormone for Bones & Immunity",
            category = NutrientCategory.VITAMINS,
            dailyTargetHint = "15 mcg (600 IU) / day",
            tagline = "Unlocks calcium absorption, strengthens immunity, and regulates mood & insulin sensitivity.",
            whyItMatters = "Indoor work schedules and darker skin melanin naturally slow Vitamin D synthesis from sunlight — making deficiency extremely common year-round.",
            lowSigns = listOf(
                "Lower back ache, bone/joint soreness, or muscle weakness",
                "Catching colds easily or slow recovery",
                "Low winter mood or fatigue despite adequate rest"
            ),
            tamilKitchenTip = "Pair 15–20 minutes of gentle morning sun with Vitamin D-rich foods: mackerel, sardines, salmon, whole egg yolks, or fortified milk.",
            abroadTip = "Include fortified milk, whole eggs, and oily fish like sardines or salmon weekly alongside morning sunlight.",
            mythBuster = "Sitting behind a sunny glass window does not make Vitamin D — glass blocks the UVB rays needed by skin.",
            accentHex = 0xFF3B82F6,
            imageAsset = "sf_salmon.webp",
            metricKey = "vitd",
            boostsAbsorption = "Eating with healthy fats (olive oil, avocado, eggs, fish) + having enough daily Magnesium!",
            blocksAbsorption = "Sitting indoors behind glass windows (blocks UVB) and very low fat intake"
        ),
        NutrientLesson(
            id = "learn_calcium",
            name = "Calcium",
            tamilContext = "Bone Density, Teeth & Nerve Signaling",
            category = NutrientCategory.MINERALS,
            dailyTargetHint = "1000–1100 mg / day",
            tagline = "Builds lifelong bone strength and controls every muscle contraction & heartbeat.",
            whyItMatters = "Peak bone density is built early and must be actively defended after age 30. Without enough daily calcium (paired with Vitamin D), your body quietly borrows calcium from your own bones.",
            lowSigns = listOf(
                "Muscle cramps or twitching, especially in calves at night",
                "Weak nails, dental sensitivity, or gradual bone thinning",
                "Joint stiffness over time"
            ),
            tamilKitchenTip = "Some of the richest non-dairy calcium sources include Finger Millet (Ragi), Black Sesame Seeds, Moringa (Drumstick) Leaves, Pirandai, Curry Leaves, bone-in Sardines, Milk, and Greek Yogurt.",
            abroadTip = "Calcium-set extra-firm tofu, Greek yogurt, canned bone-in sardines, and toasted black sesame seeds make hitting 1000mg effortless.",
            mythBuster = "100g of Kurakkan/Ragi contains ~344mg calcium — over 10x more than white rice and even higher per 100g than milk!",
            accentHex = 0xFF0EA5E9,
            imageAsset = "dish_kurakkan_pittu.webp",
            metricKey = "calcium"
        ),
        NutrientLesson(
            id = "learn_fiber",
            name = "Dietary & Soluble Fiber",
            tamilContext = "Gut Fuel, Glucose Brake & LDL Sponge",
            category = NutrientCategory.HEART_SUGAR,
            dailyTargetHint = "30–36 g / day",
            tagline = "Slows sugar spikes, sweeps excess LDL cholesterol out of your gut, and feeds good bacteria.",
            whyItMatters = "Refining brown/red rice into polished white rice strips away nearly 85% of its fiber. Soluble fiber (found in Fenugreek, Horse Gram, Whole Lentils, Flax & Chia) forms a gentle gel in digestion that directly lowers bad LDL cholesterol and flattens blood sugar surges.",
            lowSigns = listOf(
                "Post-lunch drowsiness or sharp sugar cravings",
                "Sluggish digestion, bloating, or constipation",
                "Rising LDL cholesterol or elevated HbA1c"
            ),
            tamilKitchenTip = "Swap white rice for Black Rice, Finger Millet (Ragi), Soya, or Whole Lentils, soak 1 tsp Fenugreek overnight, and add 1 tbsp ground flaxseeds or chia seeds to curd or buttermilk.",
            abroadTip = "Chia seeds in yogurt, flaxseeds, and whole lentils or chickpeas deliver 10–15g fiber in minutes.",
            mythBuster = "Drinking strained fruit juice throws away the protective fiber — always eat whole fruits like Guava (Koyyapazham) and Amla.",
            accentHex = 0xFF2563EB,
            imageAsset = "superfood_millets_grains.webp",
            metricKey = "fiber"
        ),
        NutrientLesson(
            id = "learn_omega3",
            name = "Omega-3 Fatty Acids",
            tamilContext = "Heart Rhythm, Brain Focus & Anti-Inflammation",
            category = NutrientCategory.HEART_SUGAR,
            dailyTargetHint = "1.1–1.6 g ALA / 250–500 mg EPA+DHA",
            tagline = "Calms chronic inflammation, lowers triglycerides, and nourishes brain & eye cells.",
            whyItMatters = "Modern cooking oils (sunflower, corn, refined seed oils) overload the body with pro-inflammatory Omega-6 fats. Restoring Omega-3 balance protects arteries, lowers triglycerides, and supports sharp cognition and joint comfort.",
            lowSigns = listOf(
                "Elevated blood triglycerides or stiff, achy joints",
                "Dry flaky skin, dry eyes, or mental fatigue",
                "Slow recovery from inflammation"
            ),
            tamilKitchenTip = "Enjoy coastal sardines or mackerel 2x/week for direct EPA/DHA. Pure Veg users should add 1 tbsp ground flaxseeds, chia seeds, or walnuts daily.",
            abroadTip = "Wild canned sardines in olive oil, Atlantic salmon, and refrigerated ground flaxseed meal are the highest-value Omega-3 sources.",
            mythBuster = "Whole flaxseeds pass through undigested — always lightly roast and grind flaxseeds into meal to unlock their Omega-3!",
            accentHex = 0xFFEC4899,
            imageAsset = "superfood_seeds_spices.webp",
            metricKey = "fat"
        ),
        NutrientLesson(
            id = "learn_gi_carbs",
            name = "Smart Carbs & Glycemic Index",
            tamilContext = "Steady Energy Without Sugar Spikes",
            category = NutrientCategory.HEART_SUGAR,
            dailyTargetHint = "Pair every carb with Fiber + Protein",
            tagline = "Low-GI heirloom grains release glucose gently over hours instead of spiking insulin.",
            whyItMatters = "South Asians have a higher genetic sensitivity to rapid glucose spikes (Type 2 diabetes risk). Eating high-GI white rice, maida parotta, or plain white idiyappam alone spikes blood sugar fast — while Low-GI millets and fiber-first plating protect your pancreas.",
            lowSigns = listOf(
                "Heavy sleepiness 30–60 minutes after eating lunch",
                "Shakiness, irritability, or intense cravings between meals",
                "Gradual stubborn belly fat gain"
            ),
            tamilKitchenTip = "Use the Balanced Plate Method: fill 1/2 your plate with leafy greens & vegetables, 1/4 with protein (Soya, Lentils, Eggs, Fish, Chicken, or Yogurt), and keep whole grains (Red Rice, Black Rice, or Finger Millet) to 1/4 plate!",
            abroadTip = "Eat your vegetable stir-fry or salad 5 minutes before rice — studies show 'veggies first' cuts post-meal glucose spikes by up to 30%.",
            mythBuster = "Carbs are NOT the enemy — refined, fiber-stripped carbs are. Whole Finger Millet, Sweet Potato, and Red Rice fuel active energy cleanly.",
            accentHex = 0xFF3B82F6,
            imageAsset = "dish_red_rice_sambar.webp",
            metricKey = "carbs"
        ),
        NutrientLesson(
            id = "learn_sat_fat",
            name = "Smart Fats & Oil Quality",
            tamilContext = "Natural Cold-Pressed Fats vs. Reused Frying Oils",
            category = NutrientCategory.HEART_SUGAR,
            dailyTargetHint = "Focus on whole-food & cold-pressed fats",
            tagline = "Choosing clean, unrefined fats while avoiding deep-fried and ultra-processed oils protects your heart.",
            whyItMatters = "The biggest threat to arteries isn't traditional whole foods — it's repeatedly reheated restaurant frying oils, industrial trans fats, ultra-processed pastries, and excess refined sugar paired with refined flour.",
            lowSigns = listOf(
                "Borderline or elevated LDL cholesterol or high triglycerides on blood tests",
                "Sluggishness after heavy deep-fried fast foods or packaged snacks",
                "Frequent dining on commercial fried or ultra-processed foods"
            ),
            tamilKitchenTip = "Cook fresh at home with measured cold-pressed oils (olive, sesame, or virgin coconut oil), roast or steam instead of deep-frying, and pair every meal with fiber-rich lentils, greens, nuts, and Omega-3 fish.",
            abroadTip = "Prioritize extra-virgin olive oil, avocado, nuts, seeds, oily fish, and natural unprocessed traditional fats while cutting out packaged fried snacks.",
            mythBuster = "Avoid industrial trans fats and oil reheated over and over in deep fryers — pairing clean home-cooked fats with 30g+ daily fiber is the real key to great cholesterol!",
            accentHex = 0xFF2563EB,
            imageAsset = "sf_olive_oil.webp",
            metricKey = "satfat"
        ),
        NutrientLesson(
            id = "learn_vit_c",
            name = "Vitamin C & Antioxidants",
            tamilContext = "Immunity, Collagen & Iron Multiplier",
            category = NutrientCategory.VITAMINS,
            dailyTargetHint = "75–90 mg / day (water-soluble — needed daily)",
            tagline = "Defends cells from oxidative stress, builds glowing collagen, and triples plant-iron uptake.",
            whyItMatters = "Your body cannot store Vitamin C, so you need fresh raw sources every day. Heat destroys Vitamin C during boiling, which is why squeezing fresh lemon or eating raw Amla (Indian Gooseberry) and berries works best.",
            lowSigns = listOf(
                "Slow wound healing, bleeding gums, or easy bruising",
                "Dry dull skin or frequent seasonal colds",
                "Low iron absorption even when eating leafy greens"
            ),
            tamilKitchenTip = "One fresh Amla (Nellikai), medium Guava, or cup of Strawberries delivers 100–250% of your daily Vitamin C! Always squeeze fresh lime over greens and lentil salads right before eating.",
            abroadTip = "Fresh strawberries, guava, kiwi, orange, papaya, broccoli, and fresh lemon juice give reliable year-round Vitamin C.",
            mythBuster = "Boiling lemon juice inside hot soups destroys most of its Vitamin C — always turn off the stove first, wait 2 minutes, then squeeze!",
            accentHex = 0xFFEF4444,
            imageAsset = "sf_guava.webp",
            metricKey = "vitc",
            boostsAbsorption = "Eating raw fresh fruits & crunchy vegetables (Guava, Amla, Strawberries, Papaya, Orange, Lemon)",
            blocksAbsorption = "Boiling or prolonged high heat — Vitamin C breaks down rapidly in boiling water!"
        ),
        NutrientLesson(
            id = "learn_potassium",
            name = "Potassium",
            tamilContext = "Blood Pressure, Heart Rhythm & Muscle Fluid Balance",
            category = NutrientCategory.MINERALS,
            dailyTargetHint = "3,400–4,700 mg / day",
            tagline = "Counters excess sodium to relax blood vessels, steady your heartbeat, and prevent muscle cramps.",
            whyItMatters = "Modern diets are flooded with sodium but starving for Potassium. Potassium is the primary electrolyte inside every muscle and nerve cell — getting enough from whole fruits, vegetables, and lentils naturally lowers blood pressure and keeps heart rhythm and energy rock-solid.",
            lowSigns = listOf(
                "Muscle cramps, weakness, or sluggish workout recovery",
                "Higher blood pressure readings or water retention after salty meals",
                "Heart palpitations or afternoon fatigue"
            ),
            tamilKitchenTip = "Load up daily on Soya (886mg), Jackfruit (739mg), Lentils (730mg), Potato (620mg), Wood Apple (600mg), Tomato (570mg), Spinach (558mg), Sweet Potato (475mg), Banana (422mg), and Guava (417mg).",
            abroadTip = "Keep bananas, baby spinach, avocados, sweet potatoes, and whole lentils stocked every week.",
            mythBuster = "Bananas get all the fame, yet 1 cup of cooked lentils, spinach, beetroot, tomato, or drumstick actually packs MORE Potassium than a banana!",
            accentHex = 0xFF2563EB,
            imageAsset = "sf_banana.webp",
            metricKey = "potassium",
            boostsAbsorption = "Adequate daily Magnesium (cells need Magnesium to hold onto Potassium!)",
            blocksAbsorption = "Excess salty packaged foods and boiling vegetables in large pots of discarded water"
        ),
        NutrientLesson(
            id = "learn_vit_a",
            name = "Vitamin A & Beta-Carotene",
            tamilContext = "Sharp Vision, Skin Renewal & Immune Barrier",
            category = NutrientCategory.VITAMINS,
            dailyTargetHint = "700–900 mcg RAE / day",
            tagline = "Protects night vision, defends lung & gut linings against infection, and keeps skin glowing.",
            whyItMatters = "Vitamin A comes in two forms: preformed Retinol (liver, eggs, milk) and colorful plant Beta-Carotene (carrots, sweet potato, mango, papaya, spinach, jackfruit). Your body converts Beta-Carotene into Vitamin A safely on demand, fueling crisp eyesight and cellular repair.",
            lowSigns = listOf(
                "Difficulty seeing clearly in dim light or dry, tired eyes from screens",
                "Dry, rough skin or slow recovery from respiratory colds",
                "Brittle hair or frequent minor skin breakouts"
            ),
            tamilKitchenTip = "Eat bright orange and dark green produce daily: Carrot, Sweet Potato, Mango, Papaya, Spinach, Moringa Leaves, Whole Eggs, and weekly Beef, Chicken, or Goat Liver.",
            abroadTip = "Roast carrots and sweet potatoes with olive oil and keep fresh mango, papaya, and spinach in rotation.",
            mythBuster = "Beta-Carotene is fat-soluble — eating raw dry carrots absorbs far less Vitamin A than lightly cooked carrots with 1 tsp olive oil or avocado!",
            accentHex = 0xFFE11D48,
            imageAsset = "sf_carrot.webp",
            metricKey = "none",
            boostsAbsorption = "Pairing with 1 tsp healthy fat (Olive Oil, Avocado, Eggs, Nuts) + gentle light cooking",
            blocksAbsorption = "Zero-fat diets and extreme zinc deficiency (Zinc is needed to transport Vitamin A!)"
        ),
        NutrientLesson(
            id = "learn_folate",
            name = "Folate (Vitamin B9)",
            tamilContext = "Red Blood Cells, DNA Repair & Clean Energy",
            category = NutrientCategory.VITAMINS,
            dailyTargetHint = "400 mcg DFE / day",
            tagline = "Builds healthy red blood cells, repairs DNA every day, and lowers artery-damaging homocysteine.",
            whyItMatters = "Folate (named after 'foliage' / leafy greens) works hand-in-hand with Vitamin B12 to build every new red blood cell and repair DNA. Low folate leads to fatigue, megaloblastic anemia, and elevated homocysteine — a hidden marker for heart risk.",
            lowSigns = listOf(
                "Persistent tiredness, pale skin, or low stamina similar to iron deficiency",
                "Irritability, trouble concentrating, or mouth tenderness",
                "Elevated homocysteine on preventive blood panels"
            ),
            tamilKitchenTip = "Top whole-food Folate powerhouses are Whole Lentils & Chickpeas (358mcg!), Spinach (194mcg), Beetroot (148mcg), Green Peas (101mcg), Broccoli (85mcg), Cauliflower, Mango, Papaya, and Okra.",
            abroadTip = "Eat a bowl of cooked lentils or a generous serving of steamed spinach, broccoli, or beetroot daily.",
            mythBuster = "Folate is heat-sensitive and water-soluble — lightly steam greens and broccoli instead of over-boiling and draining the cooking water!",
            accentHex = 0xFFEC4899,
            imageAsset = "sf_broccoli.webp",
            metricKey = "none",
            boostsAbsorption = "Light steaming (keeps 80%+ folate intact) and pairing with Vitamin B12 & Vitamin C",
            blocksAbsorption = "Prolonged boiling in excess water and heavy alcohol consumption"
        ),
        NutrientLesson(
            id = "learn_vit_e",
            name = "Vitamin E",
            tamilContext = "Cell Membrane Shield, Skin & Heart Antioxidant",
            category = NutrientCategory.VITAMINS,
            dailyTargetHint = "15 mg / day",
            tagline = "Protects delicate cell walls and Omega-3 fats from oxidative damage while nourishing skin.",
            whyItMatters = "Vitamin E is your body's primary fat-soluble antioxidant. It sits right inside cell membranes and LDL cholesterol particles to stop free-radical oxidation — supporting youthful skin, sharp immunity, and clean arteries.",
            lowSigns = listOf(
                "Dry, dull skin or slow tissue repair",
                "Muscle fatigue or lowered immune resilience",
                "Low antioxidant defense when eating mostly refined seed oils"
            ),
            tamilKitchenTip = "Get natural Vitamin E daily from soaked Almonds & Walnuts (7mg!), Pumpkin Seeds, Spinach, Avocado, Extra-Virgin Olive Oil, and Moringa Leaves.",
            abroadTip = "A small daily handful of raw almonds plus 1/2 avocado or 1 tbsp olive oil covers most of your daily Vitamin E.",
            mythBuster = "Vitamin C actually recycles used Vitamin E back into its active antioxidant form — pairing nuts/avocado with citrus or berries creates a double shield!",
            accentHex = 0xFF2563EB,
            imageAsset = "sf_walnuts.webp",
            metricKey = "none",
            boostsAbsorption = "Pairing with Vitamin C (citrus, berries, guava) and whole-food fats",
            blocksAbsorption = "Ultra-low-fat diets and frying oils repeatedly at smoking-high heat"
        ),
        NutrientLesson(
            id = "learn_vit_k",
            name = "Vitamin K",
            tamilContext = "Bone Calcium Director & Healthy Circulation",
            category = NutrientCategory.VITAMINS,
            dailyTargetHint = "90–120 mcg / day",
            tagline = "Guides Calcium into your bones and teeth instead of soft tissues, while supporting healthy clotting.",
            whyItMatters = "Taking Calcium and Vitamin D is only half the bone story — Vitamin K activates osteocalcin, the protein that locks calcium firmly into your skeleton while keeping blood vessels flexible and clean.",
            lowSigns = listOf(
                "Easy bruising or slow clotting from tiny kitchen cuts",
                "Gradual bone thinning despite adequate calcium intake",
                "Very low intake of dark leafy green vegetables"
            ),
            tamilKitchenTip = "Just 1 cup of Spinach & Kale (480mcg!) or Broccoli (137mcg) covers 100–400% of daily Vitamin K! Green Peas, Okra, Drumstick Leaves, Cucumber peel, and Grapes also add steady daily amounts.",
            abroadTip = "Include at least 1 dark green vegetable (spinach, kale, broccoli, okra, or green peas) on your plate every day.",
            mythBuster = "Like Vitamin A and D, Vitamin K is fat-soluble — sautéing spinach or broccoli in 1 tsp olive oil multiplies its absorption!",
            accentHex = 0xFF3B82F6,
            imageAsset = "sf_okra.webp",
            metricKey = "none",
            boostsAbsorption = "Healthy fats (olive oil, avocado, sesame) and gut-healthy fermented foods (produce Vitamin K2!)",
            blocksAbsorption = "Zero-fat salads without any oil, nuts, or seeds"
        ),
        NutrientLesson(
            id = "learn_probiotics",
            name = "Probiotics & Gut Microbiome",
            tamilContext = "Living Fermented Foods for Gut Health",
            category = NutrientCategory.HEART_SUGAR,
            dailyTargetHint = "1–2 fermented servings daily",
            tagline = "Beneficial live cultures strengthen 70% of your immune system and enhance nutrient uptake.",
            whyItMatters = "A thriving gut microbiome produces B-vitamins, calms inflammation, regulates blood sugar, and even influences mood via the gut-brain axis. Simple daily fermented foods nourish your gut naturally.",
            lowSigns = listOf(
                "Frequent bloating, acidity, or irregular digestion",
                "Food sensitivities or sluggish immunity after antibiotics",
                "Low afternoon vitality"
            ),
            tamilKitchenTip = "Enjoy chilled plain curd, spiced buttermilk (with ginger & curry leaves), or plain unsweetened Greek yogurt daily alongside prebiotic foods like wood apple, banana, onion, and garlic.",
            abroadTip = "Choose plain unsweetened Greek Yogurt, curd, or live-culture plant yogurts labeled 'Contains live & active cultures'.",
            mythBuster = "Cooking yogurt at boiling temperatures kills live probiotic bacteria — add curd off-heat or enjoy it chilled as pachadi or neer mor.",
            accentHex = 0xFF0EA5E9,
            imageAsset = "dish_curd_rasam.webp",
            metricKey = "none"
        )
    )
}
