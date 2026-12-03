package com.nutricore.app.domain.model

/**
 * Evidence-based "Best Foods For..." clinical playbooks covering Gut, Glowing Skin, Hair,
 * Healthy Weight Gain, Cancer Prevention Support, Diabetes, Fatigue, Inflammation,
 * Heart Health, Brain Focus, Immunity, and Deep Sleep.
 */
data class HealthGoalFoodGuide(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val accentHex: Long,
    val imageAsset: String,
    val whyItWorks: String,
    val keyNutrients: List<String>,
    val dailyProtocol: List<String>,
    val whatToLimit: String,
    val recommendedFoodIds: List<String>,
    val safetyNote: String = ""
)

object HealthGoalFoodLibrary {

    val guides: List<HealthGoalFoodGuide> = listOf(
        HealthGoalFoodGuide(
            id = "goal_gut",
            title = "Best Foods for Gut Health",
            subtitle = "Microbiome diversity, smooth digestion & zero bloating",
            badge = "Gut & Microbiome",
            accentHex = 0xFF15803D,
            imageAsset = "sf_curd.webp",
            whyItWorks = "A resilient gut requires two partners working together: PROBIOTICS (live beneficial bacteria in plain curd and Greek yogurt) and PREBIOTICS (fermentable fibers & polyphenols in wood apple, garlic, onion, banana, lentils, and flax/chia). Beneficial microbes ferment prebiotics into Butyrate — the #1 fuel that heals gut-lining cells and calms bloating.",
            keyNutrients = listOf("Live Probiotics", "Prebiotic Fiber", "Butyrate Fuel", "Digestive Enzymes", "Polyphenols"),
            dailyProtocol = listOf(
                "Eat 1–2 servings of live fermented food daily (plain curd, buttermilk, or unsweetened Greek yogurt — never boiled!).",
                "Include prebiotic fibers every day: garlic, red onion, slightly firm banana, wood apple, lentils, or soaked chia/flaxseeds.",
                "Add natural digestive helpers like fresh ginger (accelerates gastric emptying) and papaya (papain enzyme).",
                "Aim for 25+ different plant foods weekly to build peak microbiome diversity."
            ),
            whatToLimit = "Artificial sweeteners, ultra-processed emulsifiers, excess refined sugar, late-night heavy fried meals, and unnecessary antibiotics.",
            recommendedFoodIds = listOf(
                "sf_curd", "sf_greek_yogurt", "sf_wood_apple", "sf_papaya",
                "sf_inji_ginger", "sf_garlic", "sf_onion", "sf_banana", "sf_chia_seeds",
                "sf_flaxseeds", "sf_lentils_chickpeas", "sf_okra", "sf_apple"
            )
        ),
        HealthGoalFoodGuide(
            id = "goal_skin",
            title = "Best Foods for Glowing Skin",
            subtitle = "Collagen synthesis, hydration & natural UV radiance",
            badge = "Skin Glow",
            accentHex = 0xFFEC4899,
            imageAsset = "sf_strawberry.webp",
            whyItWorks = "Radiant, elastic skin is built from the dermis outward. Vitamin C (strawberries, guava, amla) is a mandatory cofactor for prolyl/lysyl hydroxylase enzymes that weave strong collagen fibers. Marine Omega-3 & Vitamin E seal your skin's lipid barrier against dryness, while carotenoids (carrot, tomato lycopene, papaya, pomegranate) act as an internal UV & glow shield.",
            keyNutrients = listOf("Vitamin C (Collagen)", "Omega-3 EPA/DHA", "Beta-Carotene & Lycopene", "Vitamin E", "Zinc & Astaxanthin"),
            dailyProtocol = listOf(
                "Hit 100%+ daily Vitamin C from raw fruit every day (1 cup strawberries, 1 guava, or 1 fresh amla) to drive active collagen repair.",
                "Protect your lipid glow barrier with avocado, almonds, sunflower seeds (Vitamin E), and oily fish (salmon/mackerel) or flax/walnuts.",
                "Eat cooked tomatoes with 1 tsp extra-virgin olive oil + carrots/papaya for skin-brightening lycopene and beta-carotene.",
                "Get 1.2g/kg protein + Zinc (pumpkin seeds, oysters, eggs) so skin cells renew smoothly every 28 days."
            ),
            whatToLimit = "High-glycemic sugar spikes (sugar cross-links collagen into stiff AGEs causing premature wrinkles and breakouts) and deep-fried oxidized oils.",
            recommendedFoodIds = listOf(
                "sf_strawberry", "sf_guava", "sf_nellikai", "sf_atlantic_salmon", "sf_mackerel",
                "sf_avocado", "sf_pomegranate", "sf_papaya", "sf_tomato", "sf_carrot",
                "sf_almonds", "sf_sunflower_seeds", "sf_pumpkin_seeds", "sf_olive_oil"
            )
        ),
        HealthGoalFoodGuide(
            id = "goal_hair",
            title = "Best Foods for Strong, Thick Hair",
            subtitle = "Follicle protein, ferritin iron, zinc & scalp circulation",
            badge = "Hair Strength",
            accentHex = 0xFF7C3AED,
            imageAsset = "sf_eggs.webp",
            whyItWorks = "Hair strands are ~95% keratin protein, and hair follicles are among the fastest-dividing cells in the human body. The #1 hidden nutritional causes of hair shedding are low Ferritin (iron stores), low Protein, low Zinc, low Vitamin B12, and low Vitamin D — because your body redirects scarce nutrients to vital organs first and pauses hair growth!",
            keyNutrients = listOf("Complete Protein (Keratin)", "Iron (Ferritin)", "Zinc", "Biotin & B12", "Omega-3 & Vitamin D"),
            dailyProtocol = listOf(
                "Eat 1–2 whole eggs daily (complete keratin amino acids + Biotin + Vitamin D + Choline) or soya/lentils + seeds if plant-based.",
                "Rebuild Ferritin stores: beef, chicken, or goat liver 1x/week OR daily soya, moringa leaves, spinach & black sesame paired with lemon/guava!",
                "Include Zinc champions (oysters, pumpkin seeds, goat meat, lentils) to keep follicle oil glands and hair shafts strong.",
                "Add curry leaves, walnuts, and sardines/salmon 2–3x/week to nourish scalp blood flow and natural shine."
            ),
            whatToLimit = "Crash dieting (rapid calorie drops trigger telogen effluvium hair shedding 2–3 months later!) and drinking tea/coffee immediately with iron-rich meals.",
            recommendedFoodIds = listOf(
                "sf_whole_eggs", "sf_chicken_liver", "sf_beef_liver", "sf_oyster", "sf_atlantic_salmon",
                "sf_soya", "sf_spinach_kale", "sf_murungai_keerai", "sf_pumpkin_seeds",
                "sf_karuppu_ellu", "sf_walnuts_almonds", "sf_karuveppilai", "sf_greek_yogurt"
            )
        ),
        HealthGoalFoodGuide(
            id = "goal_weight_gain",
            title = "Best Foods for Healthy Weight Gain",
            subtitle = "Clean calorie surplus for lean muscle & curves — not junk fat",
            badge = "Weight Gain",
            accentHex = 0xFF2563EB,
            imageAsset = "sf_jackfruit.webp",
            whyItWorks = "Healthy weight gain requires a clean +300 to +500 kcal daily surplus built from nutrient-dense, calorie-rich whole foods paired with 1.5–1.8g/kg protein and strength training. This directs extra calories into lean muscle and healthy tissue rather than sugary belly fat.",
            keyNutrients = listOf("Calorie-Dense Whole Fats", "Leucine-Rich Protein", "Complex Carbs", "Potassium & Magnesium", "B-Vitamins"),
            dailyProtocol = listOf(
                "Add 2 easy calorie-dense whole-food boosters daily: a handful of peanuts/cashews/almonds (+170–200 kcal), 2–3 dates, or 1/2 avocado.",
                "Build a high-calorie recovery smoothie: milk + banana + ripe jackfruit or dates + peanuts/walnuts + curd/yogurt (+450–600 clean kcal!).",
                "Anchor every meal with 25–35g quality protein (whole eggs, chicken thigh, soya, salmon, goat meat, paneer/tofu, milk).",
                "Pair with progressive strength training 3x/week and never skip breakfast."
            ),
            whatToLimit = "Filling up on plain water or huge low-calorie salads right before meals (eat calorie-dense protein & smart carbs first!), and avoid empty sugary pastries.",
            recommendedFoodIds = listOf(
                "sf_peanuts", "sf_cashews", "sf_almonds", "sf_walnuts_almonds", "sf_dates",
                "sf_jackfruit", "sf_banana", "sf_avocado", "sf_soya", "sf_whole_eggs",
                "sf_chicken_thigh", "sf_sweet_potato", "sf_potato", "sf_fortified_milk", "sf_cottage_cheese_tofu"
            )
        ),
        HealthGoalFoodGuide(
            id = "goal_cancer",
            title = "Best Foods for Cancer Prevention Support",
            subtitle = "Evidence-based cellular defense, DNA repair & Nrf2 foods",
            badge = "Cellular Defense",
            accentHex = 0xFF0EA5E9,
            imageAsset = "sf_broccoli.webp",
            whyItWorks = "Major oncology nutrition guidelines (AICR / WCRF) emphasize a colorful plant-rich diet loaded with phytochemicals that support cellular DNA repair, liver Phase-II detoxification, healthy immune surveillance, and lower chronic inflammation. Cruciferous sulforaphane, berry ellagic acid, tomato lycopene, garlic organosulfurs, curcumin, and high dietary fiber all act synergistically.",
            keyNutrients = listOf("Sulforaphane (Nrf2)", "Ellagic Acid & Anthocyanins", "Allicin & Curcumin", "Lycopene", "Protective Fiber (30g+)"),
            dailyProtocol = listOf(
                "Eat cruciferous vegetables (broccoli, cauliflower) 4–5x/week — chop and rest 10 minutes before light steaming to maximize sulforaphane!",
                "Include daily deep-colored polyphenols: strawberries, blueberries, pomegranate, cooked tomatoes (lycopene), and dark leafy greens.",
                "Use garlic (crushed & rested 10 mins) and turmeric + freshly cracked black pepper daily in home cooking.",
                "Hit 30–38g whole-food fiber daily (lentils, soya, flaxseeds, whole grains) — every +10g daily fiber strongly supports colon & metabolic protection."
            ),
            whatToLimit = "Processed meats (bacon, sausages, hot dogs), charred/burnt grilled meats, alcohol, smoking, sugary beverages, and ultra-processed foods.",
            recommendedFoodIds = listOf(
                "sf_broccoli", "sf_cauliflower", "sf_garlic", "sf_manjal_milagu", "sf_strawberry",
                "sf_berries", "sf_pomegranate", "sf_tomato", "sf_soya", "sf_spinach_kale",
                "sf_flaxseeds", "sf_lentils_chickpeas", "sf_nellikai", "sf_mackerel"
            ),
            safetyNote = "Medical Note: Whole foods strongly support long-term cancer risk reduction and body resilience, but food is NOT a replacement for medical screening, diagnosis, or oncology treatment. During active treatment, follow your oncologist's & dietitian's individualized guidance."
        ),
        HealthGoalFoodGuide(
            id = "goal_diabetes",
            title = "Best Foods for Diabetes & Blood Sugar",
            subtitle = "Flat glucose curves, insulin sensitivity & HbA1c control",
            badge = "Blood Sugar",
            accentHex = 0xFFE11D48,
            imageAsset = "sf_bitter_gourd.webp",
            whyItWorks = "Controlling HbA1c isn't about starving — it's about slowing glucose entry into blood and improving insulin receptor sensitivity. Viscous soluble fibers (fenugreek galactomannan, okra mucilage, chia, flax, lentils) physically trap starch, Magnesium directly activates insulin-receptor tyrosine kinase, and low-GI berries/guava satisfy sweet cravings cleanly.",
            keyNutrients = listOf("Soluble Viscous Fiber", "Magnesium", "Low-GI Plant Protein", "Polyphenols & Charantin", "Omega-3"),
            dailyProtocol = listOf(
                "Soak 1 tsp Fenugreek seeds overnight and eat before breakfast, or include Bitter Gourd & Okra 3x/week.",
                "Always eat in 'Veggies + Protein FIRST, Carbs LAST' order to flatten post-meal glucose spikes by up to 30%!",
                "Swap polished white rice/maida for Finger Millet (Ragi), Black Rice, Soya, or Whole Lentils.",
                "Choose Low-GI whole fruits (guava, strawberries, apple, berries, avocado) paired with almonds or pumpkin seeds — plus a 10-minute walk after meals!"
            ),
            whatToLimit = "Strained fruit juices, sugary tea/coffee, soda, white bread, parotta, large mounds of plain white rice, and late-night carb snacks.",
            recommendedFoodIds = listOf(
                "sf_vendhayam", "sf_bitter_gourd", "sf_okra", "sf_guava", "sf_strawberry",
                "sf_soya", "sf_lentils_chickpeas", "sf_chia_seeds", "sf_flaxseeds",
                "sf_pumpkin_seeds", "sf_almonds", "sf_murungai_keerai", "sf_kurakkan_ragi"
            ),
            safetyNote = "If you take insulin or blood-sugar-lowering medication, monitor blood glucose closely as dietary improvements can lower medication needs — adjust doses only with your doctor."
        ),
        HealthGoalFoodGuide(
            id = "goal_fatigue",
            title = "Best Foods for Fatigue & All-Day Energy",
            subtitle = "Mitochondrial ATP fuel, oxygen delivery & zero afternoon crash",
            badge = "Energy & Stamina",
            accentHex = 0xFFF59E0B,
            imageAsset = "sf_beef_liver.webp",
            whyItWorks = "Persistent tiredness despite sleeping 7–8 hours is frequently a cellular energy bottleneck: low Iron reduces oxygen delivery to your brain and muscles; low Vitamin B12 & Folate stall red blood cell renewal; low Magnesium starves ATP activation; and low Potassium causes heavy-limb sluggishness. Fixing these restores real, steady vitality.",
            keyNutrients = listOf("Heme & Plant Iron", "Vitamin B12 & Folate", "Magnesium (Mg-ATP)", "Potassium & Nitrates", "Steady Complex Carbs"),
            dailyProtocol = listOf(
                "Replenish Iron + B12 + Folate rapidly: enjoy beef, chicken, or goat liver once a week, OR daily sardines/eggs/soya/spinach + fresh lemon!",
                "Fuel ATP mitochondria daily with 2 tbsp pumpkin seeds (150mg Magnesium) and 1 cup lentils or soya.",
                "Boost oxygen flow naturally with beetroot (dietary nitrates widen blood vessels!) and potassium-rich sweet potato or banana.",
                "Eat 25g+ protein at breakfast instead of plain refined carbs so blood sugar stays rock-steady until lunch."
            ),
            whatToLimit = "Sugary energy drinks, excess late-day caffeine (wrecks deep sleep!), skipping breakfast, and giant high-GI white-rice lunches.",
            recommendedFoodIds = listOf(
                "sf_beef_liver", "sf_chicken_liver", "sf_goat_liver", "sf_mathi_sardines",
                "sf_mackerel", "sf_whole_eggs", "sf_soya", "sf_spinach_kale", "sf_pumpkin_seeds",
                "sf_beetroot", "sf_lentils_chickpeas", "sf_sweet_potato", "sf_banana"
            )
        ),
        HealthGoalFoodGuide(
            id = "goal_inflammation",
            title = "Best Foods for Fighting Inflammation",
            subtitle = "Calm joint stiffness, protect arteries & soothe immune flares",
            badge = "Anti-Inflammatory",
            accentHex = 0xFFDC2626,
            imageAsset = "sf_mackerel.webp",
            whyItWorks = "Anti-inflammatory foods work through distinct biochemical channels: oily fish supply EPA/DHA that convert into inflammation-resolving Resolvins; turmeric curcumin + black pepper piperine block NF-κB pain/swelling pathways; gingerols soothe joints; extra-virgin olive oil's oleocanthal acts gently on COX pathways; and berry anthocyanins neutralize free radicals.",
            keyNutrients = listOf("Omega-3 EPA & DHA", "Curcumin + Piperine", "Oleocanthal", "Anthocyanins", "Sulforaphane & Gingerols"),
            dailyProtocol = listOf(
                "Eat oily fish (mackerel, sardines, or salmon) 2–3x/week — or 1.5 tbsp freshly ground flaxseeds + walnuts/chia every single day.",
                "Cook daily with 1/2 tsp turmeric + freshly cracked black pepper + fresh ginger and garlic.",
                "Drizzle 1–2 tsp cold-pressed extra-virgin olive oil onto vegetables or salads and eat 1 cup berries/strawberries or pomegranate.",
                "Include dark green vegetables (broccoli, spinach, moringa) at lunch and dinner."
            ),
            whatToLimit = "Reused restaurant frying oils, deep-fried snacks, sugary sodas, refined flour pastries, and processed meats.",
            recommendedFoodIds = listOf(
                "sf_mackerel", "sf_mathi_sardines", "sf_atlantic_salmon", "sf_manjal_milagu",
                "sf_inji_ginger", "sf_olive_oil", "sf_strawberry", "sf_berries",
                "sf_pomegranate", "sf_walnuts_almonds", "sf_flaxseeds", "sf_chia_seeds",
                "sf_broccoli", "sf_spinach_kale", "sf_garlic"
            )
        ),
        HealthGoalFoodGuide(
            id = "goal_heart",
            title = "Best Foods for Heart & Cholesterol",
            subtitle = "Clean arteries, healthy LDL/HDL & natural blood pressure balance",
            badge = "Heart Health",
            accentHex = 0xFFE11D48,
            imageAsset = "sf_mathi.webp",
            whyItWorks = "A strong cardiovascular system relies on three food levers: (1) Soluble fiber & plant phytosterols (lentils, soya, flax, chia, okra, apple, sunflower seeds) bind cholesterol in the gut and sweep LDL out; (2) Potassium + Magnesium + beetroot nitrates relax arterial walls to support healthy blood pressure; (3) Marine Omega-3 lowers blood triglycerides.",
            keyNutrients = listOf("Soluble LDL-Binding Fiber", "Omega-3 EPA/DHA", "Potassium & Magnesium", "Nitric Oxide Nitrates", "Oleic Acid & Phytosterols"),
            dailyProtocol = listOf(
                "Eat 1 cup whole lentils or soya + 1 tbsp ground flaxseeds or chia daily to sweep excess LDL cholesterol naturally.",
                "Include oily fish (sardines, mackerel, salmon) 2x/week and drizzle extra-virgin olive oil on veggies.",
                "Load up on natural Potassium (boiled potato, spinach, tomato, banana, avocado, jackfruit) + beetroot for smooth blood pressure.",
                "Enjoy a small unsalted handful of almonds, walnuts, or pistachios daily."
            ),
            whatToLimit = "Industrial trans fats, bakery shortening, deep-fried street/fast foods, very salty packaged snacks, and excess added sugar (drives triglycerides!).",
            recommendedFoodIds = listOf(
                "sf_mathi_sardines", "sf_mackerel", "sf_atlantic_salmon", "sf_lentils_chickpeas",
                "sf_soya", "sf_flaxseeds", "sf_chia_seeds", "sf_olive_oil", "sf_avocado",
                "sf_beetroot", "sf_pomegranate", "sf_apple", "sf_okra", "sf_walnuts_almonds", "sf_almonds"
            )
        ),
        HealthGoalFoodGuide(
            id = "goal_brain",
            title = "Best Foods for Brain Focus & Memory",
            subtitle = "Sharp cognition, neuroplasticity (BDNF) & calm mood",
            badge = "Brain & Focus",
            accentHex = 0xFF2563EB,
            imageAsset = "sf_walnuts.webp",
            whyItWorks = "Your brain is ~60% fat by dry weight and consumes ~20% of your daily energy. Marine DHA builds flexible neuronal membranes, Choline (egg yolks & liver) builds acetylcholine (your memory neurotransmitter), B12 protects nerve myelin insulation, and berry/cocoa flavanols boost cerebral blood flow and BDNF.",
            keyNutrients = listOf("Omega-3 DHA", "Choline (Acetylcholine)", "Vitamin B12", "Anthocyanins & Flavanols", "Magnesium & Iron"),
            dailyProtocol = listOf(
                "Eat whole eggs (yolk = top Choline source!) and oily fish (salmon, mackerel, sardines) 2–3x/week.",
                "Snack on walnuts, blueberries, strawberries, or 2 squares of 85% dark chocolate for afternoon mental clarity without a sugar crash.",
                "Include Gotukola greens (vallarai), pumpkin seeds, and fermented curd/yogurt to support the gut-brain axis.",
                "Avoid heavy refined-carb lunches that trigger post-meal brain fog."
            ),
            whatToLimit = "Sugary sodas, heavy alcohol, ultra-processed fried snacks, and chronic sleep deprivation (deep sleep clears brain metabolic waste!).",
            recommendedFoodIds = listOf(
                "sf_atlantic_salmon", "sf_mackerel", "sf_mathi_sardines", "sf_whole_eggs",
                "sf_beef_liver", "sf_walnuts_almonds", "sf_berries", "sf_strawberry",
                "sf_dark_chocolate", "sf_vallarai", "sf_pumpkin_seeds", "sf_curd"
            )
        ),
        HealthGoalFoodGuide(
            id = "goal_immunity",
            title = "Best Foods for Strong Immunity",
            subtitle = "White blood cell defense, mucosal barriers & fast recovery",
            badge = "Immune Shield",
            accentHex = 0xFF15803D,
            imageAsset = "sf_guava.webp",
            whyItWorks = "Your immune system runs on high-turnover defense cells. Zinc drives T-cell and NK-cell maturation, Vitamin C concentrates 50x inside white blood cells to fuel pathogen defense, Vitamin D switches on antimicrobial peptides (cathelicidin), Vitamin A seals respiratory & gut barriers, and 70% of your immune tissue lives in your gut microbiome!",
            keyNutrients = listOf("Vitamin C", "Bioavailable Zinc", "Vitamin D", "Vitamin A & Selenium", "Probiotics & Allicin"),
            dailyProtocol = listOf(
                "Hit daily Vitamin C effortlessly with fresh Amla, Guava, Strawberries, Papaya, Orange, or fresh Lemon.",
                "Cover daily Zinc & Selenium via oysters, pumpkin seeds, beef, chicken, or goat liver, eggs, or lentils.",
                "Use fresh crushed garlic, ginger, and turmeric + black pepper regularly in warm soups and meals.",
                "Pair 15 minutes of morning sunlight with Vitamin D foods (mackerel, sardines, eggs, fortified milk) + daily probiotic curd/yogurt."
            ),
            whatToLimit = "Excess refined sugar (high blood sugar temporarily slows white blood cell response for hours), smoking, heavy alcohol, and chronic sleep loss.",
            recommendedFoodIds = listOf(
                "sf_nellikai", "sf_guava", "sf_strawberry", "sf_oyster", "sf_garlic",
                "sf_inji_ginger", "sf_manjal_milagu", "sf_papaya", "sf_orange",
                "sf_pumpkin_seeds", "sf_mackerel", "sf_curd", "sf_greek_yogurt", "sf_chicken_liver"
            )
        ),
        HealthGoalFoodGuide(
            id = "goal_sleep",
            title = "Best Foods for Deep Sleep & Calm",
            subtitle = "Magnesium GABA relaxation, natural melatonin & steady nerves",
            badge = "Sleep & Stress",
            accentHex = 0xFF4F46E5,
            imageAsset = "sf_pumpkin_seeds.webp",
            whyItWorks = "Restorative sleep depends on calming your nervous system's GABA receptors and synthesizing Melatonin smoothly after sunset. Magnesium lowers evening cortisol and activates GABA; pistachios and walnuts supply bioavailable natural melatonin; and tryptophan + Vitamin B6 (banana, milk, pumpkin seeds, eggs) fuel nighttime serotonin-to-melatonin conversion.",
            keyNutrients = listOf("Magnesium (GABA Calm)", "Natural Melatonin", "Tryptophan", "Vitamin B6", "Potassium & Calcium"),
            dailyProtocol = listOf(
                "Eat 2 tbsp roasted pumpkin seeds (150mg Magnesium + tryptophan) or a small handful of pistachios (natural melatonin!) in the afternoon/early evening.",
                "Enjoy a light, warm evening cup of milk with a pinch of turmeric + black pepper, or curd + banana if hungry before bed.",
                "Load lunch and dinner with Magnesium-rich greens (spinach, okra) and Potassium (sweet potato, lentils) to stop nighttime calf cramps.",
                "Finish dinner 2.5–3 hours before bed and cut off caffeine at least 8–10 hours before sleep."
            ),
            whatToLimit = "Afternoon/evening coffee or strong tea, dark chocolate late at night, heavy spicy/fatty late dinners, and alcohol (fragments REM sleep).",
            recommendedFoodIds = listOf(
                "sf_pumpkin_seeds", "sf_pistachios", "sf_walnuts_almonds", "sf_banana",
                "sf_fortified_milk", "sf_curd", "sf_spinach_kale", "sf_atlantic_salmon",
                "sf_sweet_potato", "sf_almonds", "sf_lentils_chickpeas"
            )
        )
    )
}
