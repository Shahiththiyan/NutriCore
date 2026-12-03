package com.nutricore.app.domain.model

data class NutritionFoundationGuide(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val summary: String,
    val keyPoints: List<String>,
    val proMechanism: String = "",
    val practicalRule: String,
    val commonMistake: String,
    val accentHex: Long,
    val imageAsset: String
)

object NutritionFoundationsLibrary {

    val proScienceGuides: List<NutritionFoundationGuide> = listOf(
        // ==================== PRO-LEVEL FLAGSHIP DEEP DIVES ====================
        NutritionFoundationGuide(
            id = "found_fasting",
            title = "Fasting Science: Types, Benefits & Autophagy",
            subtitle = "Complete scientific guide to intermittent & circadian fasting",
            badge = "Pro Science",
            summary = "Fasting is not starvation — it is a structured eating-and-resting rhythm that lets insulin drop, shifts your body from burning stored sugar to burning body fat, and switches on deep cellular repair.",
            keyPoints = listOf(
                "12:12 Circadian Fast (Beginner): Fast 12 hours overnight (e.g., 7:30 PM – 7:30 AM). Syncs digestion with your body clock and gives your gut and pancreas nightly rest.",
                "14:10 Gentle Daily Fast: 14-hour overnight fast with a 10-hour eating window (e.g., 8 AM – 6 PM). Clinically shown to improve fasting glucose, sleep quality, and waist circumference with near-zero stress.",
                "16:8 Time-Restricted Eating (Most Popular): 16-hour fast + 8-hour window (e.g., 10 AM – 6 PM or 11 AM – 7 PM). Deepens fat oxidation, lowers fasting insulin, and reduces late-night snacking.",
                "5:2 Modified Fasting: Eat normally 5 days/week and limit 2 non-consecutive days to ~500–600 kcal of high-protein, high-fiber whole foods.",
                "24-Hour (Eat-Stop-Eat) & 36–72h Prolonged Fasts (Advanced): Trigger peak ketogenesis and deep autophagy — prolonged fasts beyond 24h should ONLY be attempted occasionally and with medical guidance.",
                "Core Health Benefits: Improved insulin sensitivity, visceral fat reduction, lower inflammatory cytokines (IL-6, hs-CRP), sharper mental focus via BDNF, and cleaner gut motility (Migrating Motor Complex).",
                "Who Should NOT Fast: Pregnant or breastfeeding women, growing children/teens, underweight individuals, anyone with an eating-disorder history, or people taking insulin/sulfonylureas without a doctor's supervision."
            ),
            proMechanism = "THE METABOLIC SWITCH (Hour by Hour): Hours 0–4 (Fed state: high insulin stores glucose). Hours 4–12 (Post-absorptive: liver breaks down glycogen). Hours 12–16 (Metabolic Switch: insulin falls sharply, adipose tissue releases free fatty acids, liver produces β-hydroxybutyrate ketones — clean brain fuel that also blocks the NLRP3 inflammasome!). Hours 16–24+ (AMPK rises & mTOR drops → activating AUTOPHAGY, the Nobel Prize-winning cellular recycling system that clears misfolded proteins & worn-out mitochondria while natural HGH pulses protect lean muscle).",
            practicalRule = "Stay hydrated with plain water, black coffee/tea, and a pinch of electrolytes during fasting hours. Break every fast gently with PROTEIN + FIBER first (e.g., eggs + greens, curd + seeds, or lentils + veggies) — never a massive refined-carb or sugary feast!",
            commonMistake = "Skipping breakfast, fasting all day, then binging on deep-fried snacks, white rice, and sweets at 10 PM — late-night overeating reverses circadian insulin benefits and hurts muscle mass.",
            accentHex = 0xFF15803D,
            imageAsset = "sf_lemon.webp"
        ),
        NutritionFoundationGuide(
            id = "found_inflammation",
            title = "Chronic Inflammation & Anti-Inflammatory Eating",
            subtitle = "The silent driver behind fatigue, joint pain & chronic disease",
            badge = "Pro Science",
            summary = "Acute inflammation heals a cut or fights a cold in days. Chronic low-grade inflammation ('inflammaging') quietly smolders for years — silently accelerating insulin resistance, heart plaque, joint stiffness, skin aging, and fatigue.",
            keyPoints = listOf(
                "Key Clinical Biomarkers: Elevated hs-CRP (high-sensitivity C-Reactive Protein), IL-6, TNF-α, fasting insulin, and high Triglyceride-to-HDL ratio signal active systemic inflammation.",
                "Top Dietary Triggers: Ultra-processed foods, refined sugar spikes, reused deep-frying oils, excess visceral belly fat (which secretes inflammatory cytokines), poor sleep, and very low fiber intake.",
                "Top Anti-Inflammatory Superfoods: Mackerel, Sardines & Salmon (marine EPA/DHA), Turmeric + Black Pepper (Curcumin), Fresh Ginger (Gingerols), Extra-Virgin Olive Oil (Oleocanthal), Strawberries & Blueberries (Anthocyanins), Pomegranate, Walnuts, Flaxseeds, Broccoli (Sulforaphane), Spinach & Garlic.",
                "Gut-Inflammation Link: Low-fiber diets thin your protective gut mucus layer, allowing bacterial endotoxins (LPS) to leak into blood and ignite body-wide immune alarms."
            ),
            proMechanism = "HOW FOOD TURNS OFF INFLAMMATION: Marine Omega-3 EPA & DHA are converted by your cells into Specialized Pro-Resolving Mediators (Resolvins & Protectins) that actively resolve immune flare-ups. Curcumin (enhanced 20x by black pepper's piperine) directly blocks NF-κB and COX-2 inflammatory switches. Broccoli sulforaphane & berry polyphenols activate Nrf2 — your master antioxidant gene switch that boosts internal Glutathione. Meanwhile, 30g+ fiber ferments into Butyrate, sealing gut tight junctions!",
            practicalRule = "Anchor every single day with 3 anti-inflammatory pillars: (1) Omega-3 (oily fish 2–3x/wk OR ground flax/chia/walnuts daily), (2) colorful polyphenols (berries, greens, turmeric + pepper, olive oil), and (3) 30g+ whole-food fiber.",
            commonMistake = "Taking an occasional turmeric capsule while still eating sugary drinks, refined flour snacks, and reheated restaurant fried foods every day — removing triggers matters just as much as adding anti-inflammatory foods!",
            accentHex = 0xFFE11D48,
            imageAsset = "sf_manjal_milagu.webp"
        ),
        NutritionFoundationGuide(
            id = "found_bioavailability",
            title = "Bioavailability & Anti-Nutrients Decoded",
            subtitle = "Why what you ABSORB matters more than what's on the label",
            badge = "Pro Science",
            summary = "A food can list 5mg of iron or 100mg of magnesium on paper, yet your intestine might absorb 60% or barely 8% depending on chemical form, plant anti-nutrients, and kitchen preparation.",
            keyPoints = listOf(
                "Phytic Acid (Grains, Lentils, Seeds, Nuts): Binds Zinc, Iron, Magnesium & Calcium. Soaking 6–12 hours, sprouting, or overnight fermentation activates natural phytase enzymes and boosts absorption by 30–60%!",
                "Oxalates (Raw Spinach, Beet Greens): Bind calcium and iron in the gut. Lightly steaming or blanching lowers soluble oxalates by 30–50% while preserving folate and magnesium.",
                "Tannins & Polyphenols (Tea, Coffee): Bind non-heme plant iron tightly, blocking up to 60% absorption if drunk right with meals. Keep tea/coffee 45–60 minutes away from iron-rich lunches.",
                "Heme vs. Non-Heme Iron: Animal heme iron (liver, meat, sardines) absorbs at ~15–35% automatically; plant non-heme iron (soya, lentils, moringa) absorbs at ~2–10% unless paired with Vitamin C (lemon, guava, strawberries, amla) which multiplies it up to 3x!"
            ),
            proMechanism = "INTESTINAL TRANSPORTER SCIENCE: Plant iron enters your gut in the oxidized ferric (Fe³⁺) state, which intestinal DMT1 channels cannot easily pull in. Fresh Vitamin C (ascorbic acid) donates an electron to reduce Fe³⁺ into soluble ferrous (Fe²⁺) iron and forms a chelate that stays absorbable even in the alkaline small intestine. Similarly, fat-soluble Vitamins A, D, E, K & carotenoids require dietary fat to form bile-salt micelles before crossing enterocyte membranes!",
            practicalRule = "Soak legumes & seeds overnight, steam greens lightly, always add 1 tsp healthy fat to colorful vegetables, squeeze fresh lemon off-heat onto plant meals, and delay tea/coffee by 45 minutes.",
            commonMistake = "Eating a giant bowl of dry oil-free raw spinach salad washed down with hot milk tea — oxalates + tannins + zero fat block most of the Iron, Calcium, Vitamin A, and Vitamin K!",
            accentHex = 0xFF2563EB,
            imageAsset = "sf_soya.webp"
        ),
        NutritionFoundationGuide(
            id = "found_circadian",
            title = "Circadian Nutrition & Chrono-Metabolism",
            subtitle = "Why the EXACT same meal hits your blood differently at 8 AM vs 10 PM",
            badge = "Pro Science",
            summary = "Every organ — your liver, pancreas, gut lining, and fat cells — runs on a 24-hour circadian clock synced to morning sunlight and meal timing. Eating in sync with daylight supercharges metabolic health.",
            keyPoints = listOf(
                "Morning Peak Insulin Sensitivity: Between 7 AM and 2 PM, your pancreas responds briskly and muscle cells clear glucose up to 30–40% more efficiently than late at night.",
                "Higher Morning Thermic Effect: Digesting the exact same calories at breakfast burns ~2x more diet-induced thermogenesis energy than eating that same meal at 9 PM.",
                "Melatonin vs. Insulin Clash: As evening darkness triggers melatonin secretion (~2 hours before sleep), melatonin binds pancreatic receptors and temporarily dials DOWN insulin release.",
                "Nightly Gut Repair: Finishing dinner 2.5–3 hours before bed lowers nighttime reflux, boosts deep slow-wave sleep, and lets gut stem cells repair the intestinal lining overnight."
            ),
            proMechanism = "CLOCK GENES & MT1/MT2 RECEPTORS: Peripheral circadian oscillators (CLOCK, BMAL1, PER, CRY genes) regulate digestive enzymes, bile acid synthesis, and GLUT4 glucose transporters. Late-night carbohydrates collide with rising evening melatonin binding MTNR1B receptors on pancreatic β-cells — causing higher, prolonged post-meal glucose spikes and fragmented REM/deep sleep!",
            practicalRule = "Front-load calories and protein earlier in the day (strong breakfast + hearty lunch), keep dinner lighter and protein/veggie-focused, and aim to finish eating 2.5–3 hours before sleep.",
            commonMistake = "Eating a tiny 150 kcal breakfast, skipping lunch, and consuming 60% of daily calories in a heavy carb-loaded dinner right before lying down.",
            accentHex = 0xFF0EA5E9,
            imageAsset = "sf_eggs.webp"
        ),
        NutritionFoundationGuide(
            id = "found_leucine_mps",
            title = "Muscle Protein Synthesis & Leucine Threshold",
            subtitle = "How muscles actually grow, repair & protect lifelong metabolism",
            badge = "Pro Science",
            summary = "Skeletal muscle is your largest metabolic organ — storing glucose, burning fat at rest, and protecting bone density as you age. Triggering real muscle repair depends on BOTH total daily protein and per-meal quality.",
            keyPoints = listOf(
                "The Leucine Trigger (~2.5–3.0g per meal): Among all 20 amino acids, Leucine acts as the ignition key that switches on muscle protein synthesis (MPS).",
                "Per-Meal Protein Target: Aim for 25–35g quality protein per meal (3–4x/day) rather than grazing on tiny 5–8g protein snacks that never cross the leucine threshold.",
                "Top Leucine-Rich Whole Foods: Chicken breast, fish/sardines/tuna, lean beef/goat, whole eggs, soya (soybeans/chunks — the #1 plant leucine champion!), Greek yogurt, cottage cheese/paneer, and lentils paired with grains.",
                "Age & Anabolic Resistance: After age 40, muscles become slightly less sensitive to small protein doses — making 30g+ per meal + resistance training even more valuable."
            ),
            proMechanism = "THE mTORC1 ANABOLIC SWITCH: When blood leucine rises rapidly after a protein-rich meal, leucine binds Sestrin2 inside muscle fibers, releasing the mTORC1 kinase complex to initiate ribosomal translation of new muscle proteins. MPS stays elevated for ~3–5 hours before entering a brief 'muscle-full' refractory period — which is why spacing 3–4 solid protein meals across the day outperforms cramming 90g into a single dinner!",
            practicalRule = "Anchor breakfast, lunch, and dinner with 25–35g protein (e.g., 3 eggs + curd, 100g chicken/fish, or 1 cup soya/lentils + yogurt) and lift weights or do bodyweight strength training 2–4x/week.",
            commonMistake = "Thinking 1 boiled egg (6.3g protein) or a thin ladle of watery dal (4g protein) is a 'high-protein meal' — combine protein anchors to hit 25g+ per meal!",
            accentHex = 0xFF2563EB,
            imageAsset = "sf_chicken.webp"
        ),
        NutritionFoundationGuide(
            id = "found_metabolic_flex",
            title = "Metabolic Flexibility & Visceral Fat Science",
            subtitle = "Training your mitochondria to burn both carbs AND fat smoothly",
            badge = "Pro Science",
            summary = "Metabolic flexibility is your body's ability to burn carbohydrates smoothly after meals and effortlessly switch to burning stored body fat between meals, during sleep, and on walks — without energy crashes or hanger.",
            keyPoints = listOf(
                "Signs of Metabolic Inflexibility: Feeling shaky or irritable 2 hours after eating, intense sugar cravings, afternoon brain fog, and accumulating firm belly (visceral) fat.",
                "Visceral vs. Subcutaneous Fat: Deep visceral fat wrapped around liver and organs acts like an inflammatory gland, driving fatty liver, high triglycerides, and prediabetes even in normal-weight people ('thin outside, fat inside').",
                "Muscle Movement Hack: Contracting leg muscles (a 10-minute brisk post-meal walk or 20 squats) pulls glucose directly out of blood WITHOUT needing extra insulin!",
                "Fiber + Protein + Sleep Synergy: Just 1 night of 5-hour sleep drops insulin sensitivity by ~20–25% the next day — protecting sleep is metabolic medicine."
            ),
            proMechanism = "MITOCHONDRIAL FUEL SWITCHING: High chronic insulin activates Acetyl-CoA Carboxylase, raising Malonyl-CoA which directly blocks CPT1 — the gateway that lets fatty acids enter mitochondria to be burned! Lowering baseline insulin via whole-food meals, 12–14h overnight fasts, and exercise unlocks CPT1, triggers AMPK-driven GLUT4 glucose uptake, and grows new mitochondria (mitochondrial biogenesis via PGC-1α).",
            practicalRule = "Eat structured whole-food meals without constant sugary grazing, take a 10-minute walk after your largest meal, prioritize 7.5+ hours of sleep, and keep added sugar under 25g/day.",
            commonMistake = "Snacking every 90 minutes on biscuits, sweet tea, or crackers — keeping insulin continuously elevated all day locks fat-burning doors shut!",
            accentHex = 0xFFEC4899,
            imageAsset = "sf_avocado.webp"
        ),
        NutritionFoundationGuide(
            id = "found_hormone_cofactors",
            title = "Thyroid, Hormones & Micronutrient Matrix",
            subtitle = "The exact vitamin & mineral chains powering hormones & mood",
            badge = "Pro Science",
            summary = "Hormones and brain neurotransmitters aren't made out of thin air — every single step from thyroid activation to testosterone, estrogen balance, serotonin, and melatonin requires specific micronutrient cofactors.",
            keyPoints = listOf(
                "Thyroid Axis (T4 → Active T3): Needs Iodine (seafood, dairy, iodized salt) to build T4, PLUS Selenium (tuna, sardines, eggs, chicken liver), Zinc (oysters, pumpkin seeds, meat), and Iron (liver, soya, spinach) to convert inactive T4 into active metabolism-driving T3!",
                "Reproductive & Vitality Hormones: Require healthy dietary fats (cholesterol backbone), Zinc (Leydig cell & ovarian function), Magnesium (frees bound testosterone & calms cortisol), and Vitamin D (acts as a steroid hormone receptor regulator).",
                "Mood & Sleep Neurotransmitters: Tryptophan (eggs, pumpkin seeds, chicken, milk) converts into Serotonin (daytime calm) and Melatonin (night sleep) ONLY when Iron, Vitamin B6, Folate, B12, and Magnesium are present!",
                "Stress & Cortisol Buffer: Chronic stress burns through Magnesium, Vitamin C (adrenal glands hold the highest Vitamin C concentration in the body!), and B-vitamins."
            ),
            proMechanism = "ENZYME COFACTOR DEPENDENCY: Thyroid deiodinase enzymes (DIO1/DIO2) are literally selenoproteins — without adequate Selenium, T4 stalls into inactive Reverse T3 even if blood TSH looks borderline. Similarly, Tyrosine Hydroxylase (dopamine) and Tryptophan Hydroxylase (serotonin) are iron- and tetrahydrobiopterin-dependent enzymes, while Catechol-O-Methyltransferase (COMT, which clears excess stress adrenaline & estrogen metabolites) strictly requires Magnesium + Methyl-B12 + Folate!",
            practicalRule = "Think in nutrient teams rather than single pills: weekly organ meats or seafood + daily seeds/nuts + dark leafy greens + whole eggs/soya naturally cover the entire endocrine cofactor matrix.",
            commonMistake = "Going ultra-low-fat and ultra-low-calorie for months while wondering why energy, mood, hair thickness, and thyroid vitality plummeted.",
            accentHex = 0xFF7C3AED,
            imageAsset = "sf_oyster.webp"
        )
    )

    val basicGuides: List<NutritionFoundationGuide> = listOf(
        // ==================== CORE NUTRITION FOUNDATIONS (UPGRADED WITH PRO MECHANISM) ====================
        NutritionFoundationGuide(
            id = "found_calories",
            title = "Calories & Energy Balance",
            subtitle = "How body weight, metabolism & daily energy really work",
            badge = "Core Basics",
            summary = "A calorie is simply a unit of energy your body burns to keep your heart beating, brain thinking, and muscles moving. Every gram of Carbohydrate or Protein has 4 kcal, while every gram of Fat has 9 kcal (more than double!).",
            keyPoints = listOf(
                "BMR (Basal Metabolic Rate) is the energy you burn at complete rest — usually 60–70% of your daily calories.",
                "TDEE (Total Daily Energy Expenditure) = BMR + NEAT (daily walking/movement) + Exercise + TEF (Thermic Effect of Food).",
                "Weight Loss: eating 300–500 kcal below TDEE loses fat steadily without crashing thyroid hormones or lean muscle.",
                "Hidden liquid & cooking calories matter: just 3 tbsp cooking oil (360 kcal) + 30g sugar in tea (120 kcal) silently add 480 kcal/day!"
            ),
            proMechanism = "THERMIC EFFECT OF FOOD (TEF) & SATIETY HORMONES: Not all calories behave identically inside your body! Digesting Protein burns 20–30% of its own calories (TEF) and strongly triggers satiety hormones PYY, CCK, and GLP-1 while suppressing hunger hormone Ghrelin. Carbs burn ~5–10% TEF, and Fats burn ~0–3%.",
            practicalRule = "Never crash-diet below BMR. Keep Protein high (1.2–1.6g/kg) and Fiber above 30g so satiety hormones work WITH you effortlessly.",
            commonMistake = "Focusing only on calories while ignoring protein and micronutrients — 500 kcal of sugary snacks leaves you hungry in 1 hour, while 500 kcal of eggs, soya, lentils, and vegetables keeps you energized for 5 hours.",
            accentHex = 0xFF2563EB,
            imageAsset = "sf_avocado.webp"
        ),
        NutritionFoundationGuide(
            id = "found_plate",
            title = "The Balanced Plate Method",
            subtitle = "The easiest visual formula — no food scale needed",
            badge = "Everyday Habit",
            summary = "Most everyday plates are 70% carbs (rice, noodles, pittu, bread) and only 10% protein or vegetables. Simply rebalancing plate proportions transforms blood sugar, energy, and weight effortlessly.",
            keyPoints = listOf(
                "1/2 Plate — Non-Starchy Vegetables & Greens: spinach, broccoli, carrot, okra, drumstick, tomato, cucumber, cauliflower.",
                "1/4 Plate — Quality Protein: eggs, fish, chicken, lean goat/beef, soya, lentils, chickpeas, Greek yogurt, paneer/tofu.",
                "1/4 Plate — Smart Whole Carbs: red rice, millets, sweet potato, chapati, or moderate portion of regular rice/pittu.",
                "Thumb-Sized Healthy Fat: 1 tsp olive oil, 1/2 avocado, or a small handful of nuts/seeds."
            ),
            proMechanism = "GASTRIC EMPTYING & NUTRIENT SEQUENCING: Eating high-fiber vegetables and protein first coats the upper small intestine with viscous fiber and triggers GLP-1 release, physically slowing gastric emptying so the starch eaten last enters blood as a gentle wave rather than a sharp spike.",
            practicalRule = "Plate your vegetables and protein FIRST, and fill only the remaining quarter of your plate with rice, noodles, or flatbread.",
            commonMistake = "Treating watery dal broth or potato curry as your main vegetable or protein — potatoes are starchy carbs, and you need thick cooked lentils/soya or real protein beside them.",
            accentHex = 0xFFEC4899,
            imageAsset = "sf_broccoli.webp"
        ),
        NutritionFoundationGuide(
            id = "found_macros_micros",
            title = "Macros vs. Micros Explained",
            subtitle = "Fuel & building blocks vs. cellular spark plugs",
            badge = "Core Basics",
            summary = "All food nutrition splits into two families: Macronutrients (needed in grams for fuel & structure) and Micronutrients (vitamins & minerals needed in milligrams/micrograms to run every enzyme in your body).",
            keyPoints = listOf(
                "Protein (4 kcal/g): repairs muscles, organs, hormones, enzymes, hair, skin, and immune antibodies.",
                "Carbohydrates (4 kcal/g): fast, clean energy for your brain and workouts — choose fiber-rich whole carbs over refined flour/sugar.",
                "Fats (9 kcal/g): essential for hormones, brain membranes, and absorbing Vitamins A, D, E, and K.",
                "Vitamins & Minerals (0 kcal): Magnesium, Zinc, Iron, B12, Vitamin D, Potassium, Vitamin C & Folate turn food into real ATP energy!"
            ),
            proMechanism = "MITOCHONDRIAL ATP ENGINE: Every molecule of ATP energy in your cells is bound to a Magnesium ion (Mg-ATP). Your Krebs cycle & Electron Transport Chain strictly require Iron-sulfur clusters, Copper, B1, B2, B3, B5, and CoQ10 — without micros, macronutrients sit like fuel in a car with no spark plugs!",
            practicalRule = "You can eat plenty of calories and STILL feel exhausted ('hidden hunger') if your meals lack Magnesium, Zinc, Iron, Vitamin D, Potassium, and B12.",
            commonMistake = "Cutting out all carbs or all fats completely — your brain needs smart fuel, and zero-fat diets block Vitamins A, D, E, and K.",
            accentHex = 0xFF2563EB,
            imageAsset = "sf_pumpkin_seeds.webp"
        ),
        NutritionFoundationGuide(
            id = "found_blood_sugar",
            title = "Blood Sugar & Glycemic Index",
            subtitle = "Why you feel sleepy after lunch — and how to stop it",
            badge = "Energy & Glucose",
            summary = "Glycemic Index (GI) measures how fast a carbohydrate food raises your blood sugar. Fast spikes trigger big insulin surges followed by energy crashes, cravings, and stubborn belly fat.",
            keyPoints = listOf(
                "High-GI foods (white rice, white bread, parotta, kottu, sugary tea, noodles) digest rapidly into glucose.",
                "Low-GI foods (soya, lentils, chickpeas, green peas, okra, millets, guava, strawberries, apple, nuts) release glucose slowly and steadily.",
                "Food Order Hack: Eating vegetables & protein 5 minutes BEFORE rice or noodles cuts the glucose spike by up to 30%!",
                "Resistant Starch Trick: Cooking and cooling potatoes or rice overnight converts part of the starch into gut-feeding resistant starch with a lower glycemic curve."
            ),
            proMechanism = "REACTIVE HYPOGLYCEMIA & GLYCATION: Rapid glucose surges (>140 mg/dL) force an overshoot of insulin, driving blood sugar down steeply 90 minutes later (causing brain fog and carb cravings) while excess glucose binds collagen & arterial proteins into damaging Advanced Glycation End-products (AGEs).",
            practicalRule = "Never eat 'naked carbs' alone — always pair rice, fruit, bread, or string hoppers with protein, fiber, or a handful of nuts.",
            commonMistake = "Drinking strained fruit juice thinking it's the same as whole fruit — removing fiber turns fruit into a fast sugar spike!",
            accentHex = 0xFFE11D48,
            imageAsset = "sf_guava.webp"
        ),
        NutritionFoundationGuide(
            id = "found_protein_timing",
            title = "Protein Quality & Daily Timing",
            subtitle = "How much you need & how to spread it across meals",
            badge = "Strength & Satiety",
            summary = "Your body cannot store excess protein the way it stores fat or carbs — you need steady protein at breakfast, lunch, and dinner to maintain muscle mass, metabolism, and strong immunity.",
            keyPoints = listOf(
                "Daily baseline: 0.9–1.2 g/kg for everyday health; 1.4–1.8 g/kg for muscle gain, fat loss, or active training.",
                "Complete proteins (all 9 essential amino acids): eggs, fish, seafood, chicken, meat, soya, milk, yogurt, paneer/tofu, pistachios.",
                "Plant Pairing: Combining pulses (lentils, chickpeas, black gram) + grains/seeds (millet, rice, pumpkin seeds) forms complete protein!",
                "Aim for 20–30g protein per meal — starting breakfast with eggs, yogurt, soya, or lentils kills mid-morning sugar cravings."
            ),
            proMechanism = "DIAAS PROTEIN QUALITY SCORE: Modern nutrition ranks protein using DIAAS (Digestible Indispensable Amino Acid Score), measuring true ileal amino-acid absorption. Eggs, dairy, meat, fish, and soya score ~0.95–1.15 (elite digestibility), while combining legumes + whole grains closes limiting amino-acid gaps cleanly.",
            practicalRule = "Check every meal before eating and ask one simple question: 'Where is my 25g protein anchor on this plate?'",
            commonMistake = "Eating almost zero protein at breakfast (just plain bread, pittu, or idiyappam) and trying to cram all protein into dinner.",
            accentHex = 0xFF2563EB,
            imageAsset = "sf_eggs.webp"
        ),
        NutritionFoundationGuide(
            id = "found_fats",
            title = "Good Fats vs. Bad Fats",
            subtitle = "Protecting your heart, brain & cholesterol numbers",
            badge = "Heart Health",
            summary = "Fat doesn't automatically make you unhealthy — the TYPE of fat is everything. Healthy unsaturated fats and clean natural traditional fats nourish cells, while industrial trans fats and repeatedly reused frying oils damage arteries.",
            keyPoints = listOf(
                "Omega-3 Fats (Best anti-inflammatory): mackerel, sardines, salmon, oysters, flaxseeds, chia seeds, walnuts.",
                "Monounsaturated Fats (Heart gold): extra-virgin olive oil, avocado, almonds, cashews, peanuts, hazelnuts.",
                "Natural Traditional Fats (Enjoy in sensible measured portions): cold-pressed virgin coconut oil, sesame oil, ghee, butter, and whole dairy.",
                "Trans & Reused Frying Oils (Avoid completely): deep-fried fast food, bakery shortening, packaged chips, and oil reheated repeatedly."
            ),
            proMechanism = "LIPID PEROXIDATION & LDL OXIDATION: It isn't normal cholesterol alone that forms arterial plaque — it's OXIDIZED small-dense LDL particles! Repeatedly reheated industrial seed oils generate toxic aldehydes (4-HNE), whereas polyphenol-rich extra-virgin olive oil, Omega-3 fish, and 30g+ fiber keep LDL large, buoyant, and protected.",
            practicalRule = "Measure cooking oil with a teaspoon/tablespoon instead of free-pouring from the bottle — 1 tbsp = 120 kcal — and avoid reused deep-frying oil!",
            commonMistake = "Fearing natural home-cooked fats while eating packaged biscuits, fried snacks, and sugary drinks — ultra-processed trans fats and refined sugar are the real culprits!",
            accentHex = 0xFFEC4899,
            imageAsset = "sf_salmon.webp"
        ),
        NutritionFoundationGuide(
            id = "found_cooking",
            title = "Cooking Methods & Nutrient Retention",
            subtitle = "Simple kitchen habits that double your food's nutrition",
            badge = "Kitchen Science",
            summary = "How you wash, soak, chop, and heat your food changes how many vitamins and minerals actually reach your cells — sometimes by 2x to 20x!",
            keyPoints = listOf(
                "Soaking Grains, Lentils & Nuts (6–8 hrs): breaks down phytic acid, unlocking up to 50% more Magnesium, Zinc, and Iron!",
                "Light Steaming beats Boiling: boiling vegetables in big pots of water leaches away 40–60% of Vitamin C, Folate, and Potassium.",
                "Rest Chopped Garlic & Broccoli 10 Minutes: resting lets enzymes create active Allicin (garlic) and Sulforaphane (broccoli) before heat.",
                "Heat-Sensitive vs. Heat-Boosted: Add Lemon OFF-HEAT (protects Vitamin C), but lightly cook Tomatoes & Carrots in olive oil (triples Lycopene & Beta-Carotene!)."
            ),
            proMechanism = "ENZYME ACTIVATION (MYROSINASE & ALLIINASE): Chopping broccoli releases myrosinase to convert glucoraphanin into cancer-fighting sulforaphane; crushing garlic lets alliinase convert alliin into heart-protecting allicin. High heat destroys both enzymes instantly — waiting 10 minutes before cooking lets the active compounds form first!",
            practicalRule = "Steam vegetables until bright and crisp-tender, soak pulses overnight, rest chopped garlic/broccoli 10 minutes, and always squeeze fresh lemon after turning off the stove.",
            commonMistake = "Overcooking leafy greens and broccoli into dull mush or pouring away the nutrient-rich water used to soak black rice and cook vegetables.",
            accentHex = 0xFF3B82F6,
            imageAsset = "sf_garlic.webp"
        ),
        NutritionFoundationGuide(
            id = "found_synergy",
            title = "Food Synergy & Smart Pairings",
            subtitle = "7 scientifically proven combos that multiply absorption",
            badge = "Pro Nutrition",
            summary = "Nutrients don't work alone — pairing the right two everyday foods together can boost absorption dramatically, while bad combinations quietly block it.",
            keyPoints = listOf(
                "Turmeric + Black Pepper + Fat: Piperine in black pepper boosts curcumin absorption by up to 2,000% (20x)!",
                "Plant Iron + Vitamin C: Squeezing lemon or eating guava/strawberries with spinach, moringa, soya, or lentils triples Iron uptake.",
                "Orange/Green Veggies + Healthy Fat: Carrots, sweet potato, spinach & tomatoes need olive oil, avocado, or eggs to absorb Vitamins A, E, K & Lycopene.",
                "Magnesium + Vitamin D: Your liver and kidneys literally require Magnesium to activate Vitamin D!",
                "Probiotics + Prebiotics: Pairing plain curd or Greek yogurt with banana, wood apple, onion, garlic, or flaxseeds feeds live gut bacteria.",
                "Tea / Coffee Timing: Keep tea and coffee at least 45 minutes away from iron-rich meals — tannins block up to 60% of plant iron."
            ),
            proMechanism = "HEPATIC GLUCURONIDATION INHIBITION: Normally your liver rapidly clears curcumin in minutes. Piperine from black pepper temporarily pauses intestinal & hepatic glucuronidation (UGT enzymes), keeping bioactive curcumin circulating 20x longer! Similarly, Vitamin C regenerates oxidized Vitamin E radicals back into active antioxidants.",
            practicalRule = "Build a daily habit of finishing iron-rich lunches with fresh lime juice or guava/strawberries instead of immediate hot tea or coffee.",
            commonMistake = "Taking Vitamin D or eating dry oil-free salads without any healthy fat — fat-soluble vitamins A, D, E, and K pass right through unabsorbed!",
            accentHex = 0xFF2563EB,
            imageAsset = "sf_manjal_milagu.webp"
        ),
        NutritionFoundationGuide(
            id = "found_hydration_gut",
            title = "Hydration, Electrolytes & Gut Microbiome",
            subtitle = "Cellular fluid balance + feeding your 38 trillion gut microbes",
            badge = "Daily Wellness",
            summary = "Even mild 1–2% dehydration causes headaches, brain fog, and false hunger cravings. Meanwhile, your gut microbiome produces vitamins, trains 70% of your immune system, and influences mood and metabolism.",
            keyPoints = listOf(
                "Hydration Target: ~30–35 ml water per kg body weight (roughly 2–3 liters/day, more in hot weather or workouts).",
                "True Hydration Needs Electrolytes: Potassium (soya, jackfruit, potatoes, wood apple, fruits), Magnesium (seeds/greens), and modest Sodium pull water INTO cells.",
                "Prebiotics (Food FOR good bacteria): garlic, red onion, banana, wood apple, apple peel, lentils, okra, flaxseeds, chia seeds.",
                "Probiotics (LIVE good bacteria): plain curd, Greek yogurt, buttermilk, and naturally fermented batters."
            ),
            proMechanism = "SHORT-CHAIN FATTY ACIDS (BUTYRATE) & GUT-BRAIN AXIS: Beneficial colon bacteria ferment prebiotic fiber into Butyrate, Propionate, and Acetate. Butyrate supplies 70% of the energy for colonocytes (gut wall cells), reinforces tight junctions, calms neuro-inflammation via the vagus nerve, and stimulates gut serotonin synthesis!",
            practicalRule = "Aim for 25–30 different plant foods per week (fruits, veggies, herbs, spices, nuts, seeds, pulses) — plant diversity builds the strongest gut microbiome!",
            commonMistake = "Confusing thirst with afternoon hunger or boiling curd/yogurt inside hot curries (boiling kills live probiotic bacteria).",
            accentHex = 0xFF0EA5E9,
            imageAsset = "sf_curd.webp"
        ),
        NutritionFoundationGuide(
            id = "found_labels",
            title = "Reading Food Labels & Hidden Sugars",
            subtitle = "How to spot ultra-processed traps in 10 seconds",
            badge = "Smart Shopping",
            summary = "Packaged foods often wear healthy front labels ('Natural', 'Multigrain', 'Low Fat') while hiding refined flour, industrial seed oils, and massive added sugar in the back panel.",
            keyPoints = listOf(
                "Ingredient Order Rule: Ingredients are listed from HEAVIEST to LIGHTEST. If sugar, maida/refined flour, or palm oil is in the top 3, put it back!",
                "4g Sugar = 1 Teaspoon: A bottled drink with 32g sugar packs 8 full teaspoons of sugar! Keep added sugar under 25g/day.",
                "Watch Sugar Disguises: corn syrup, dextrose, maltose, maltodextrin (GI higher than pure sugar!), invert sugar, fruit juice concentrate.",
                "5-Ingredient Rule: Single-ingredient whole foods (eggs, carrots, mango, strawberries, soya, lentils, fish, nuts) don't even need a nutrition label!"
            ),
            proMechanism = "ULTRA-PROCESSED FOOD MATRIX DESTRUCTION: Industrial processing strips intact plant cell walls and adds emulsifiers + refined fructose/starch combinations. Clinical metabolic-ward trials (NIH) prove people eating ultra-processed diets spontaneously consume ~500 extra kcal/day compared to whole-food diets matched for macros!",
            practicalRule = "Log your daily teaspoons of added sugar and tablespoons of cooking oil on the Home tab for 3 days — awareness alone cuts hidden calories fast!",
            commonMistake = "Checking only 'Fat' on a label — 'Low-Fat' yogurts and biscuits frequently dump in extra sugar and maltodextrin to replace the missing flavor.",
            accentHex = 0xFFE11D48,
            imageAsset = "sf_apple.webp"
        )
    )

    val foundationGuides: List<NutritionFoundationGuide> = basicGuides + proScienceGuides
}
