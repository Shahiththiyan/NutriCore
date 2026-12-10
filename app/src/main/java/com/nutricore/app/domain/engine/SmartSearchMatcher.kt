package com.nutricore.app.domain.engine

import com.nutricore.app.domain.model.FoodItem
import com.nutricore.app.domain.model.Superfood

/**
 * Forgiving offline search across English, Tamil Nadu Tamil, Sri Lankan Tamil,
 * and common Tanglish spelling variations (e.g., pittu/puttu, dhal/paruppu/dal,
 * string hoppers/idiyappam, ragi/kurakkan/kezhvaragu, dosai/dosa, keerai/greens).
 */
object SmartSearchMatcher {

    private val synonymGroups: List<Set<String>> = listOf(
        setOf("pittu", "puttu", "steamed cake"),
        setOf("idiyappam", "idiappam", "string hoppers", "string hopper", "nool puttu"),
        setOf("paruppu", "parippu", "dhal", "dal", "lentil", "lentils", "toor", "masoor"),
        setOf("ragi", "kurakkan", "kezhvaragu", "kelvaragu", "finger millet"),
        setOf("kambu", "bajra", "pearl millet"),
        setOf("thinai", "tenai", "foxtail millet"),
        setOf("samai", "saamai", "little millet"),
        setOf("varagu", "kodo millet"),
        setOf("kollu", "horse gram", "horsegram"),
        setOf("ulundhu", "ulundu", "urad", "black gram"),
        setOf("dosa", "dosai", "thosai", "tosai"),
        setOf("vadai", "vada", "vadey", "medu"),
        setOf("idli", "idly"),
        setOf("sadam", "saatham", "chooru", "soru", "rice", "bath"),
        setOf("keerai", "kirai", "greens", "spinach", "kale", "moringa", "murungai"),
        setOf("murungai", "moringa", "drumstick"),
        setOf("vallarai", "gotukola", "gotu kola", "centella"),
        setOf("nellikai", "nellikkai", "amla", "gooseberry"),
        setOf("vendhayam", "venthayam", "methi", "fenugreek"),
        setOf("ellu", "sesame", "til"),
        setOf("mathi", "chaala", "sardine", "sardines"),
        setOf("meen", "fish", "seafood"),
        setOf("muttai", "mutta", "egg", "eggs"),
        setOf("kozhi", "koli", "chicken"),
        setOf("thayir", "curd", "yogurt", "yoghurt"),
        setOf("paneer", "panner", "cottage cheese"),
        setOf("sothi", "sodhi", "stew"),
        setOf("sambol", "sambal", "thogayal", "thuvaiyal", "chutney"),
        setOf("sambar", "sambhar", "kuzhambu", "kulambu"),
        setOf("kondakadalai", "kadalai", "chickpea", "chana", "sundal"),
        setOf("karamani", "thatta payaru", "cowpea", "black eyed"),
        setOf("pachai payaru", "moong", "mung", "green gram"),
        setOf("mappillai samba", "mapillai samba", "red rice", "sigappu arisi", "kekulu"),
        setOf("karuppu kavuni", "kavuni", "black rice"),
        setOf("flax", "flaxseed", "flaxseeds", "linseed"),
        setOf("karuveppilai", "curry leaves", "curry leaf"),
        setOf("manjal", "turmeric", "milagu", "pepper"),
        setOf("sundakkai", "turkey berry")
    )

    fun normalize(text: String): String = text
        .lowercase()
        .replace(Regex("[^a-z0-9\\s]"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()

    private fun expandQueryTerms(normalizedQuery: String): Set<String> {
        val expanded = mutableSetOf(normalizedQuery)
        for (group in synonymGroups) {
            if (group.any { term -> normalizedQuery.contains(term) || term.contains(normalizedQuery) && normalizedQuery.length >= 3 }) {
                expanded.addAll(group)
            }
        }
        // Phonetic Tanglish simplification (e.g., dh->d, th->t, bh->b, aa->a, ee->i, oo->u)
        expanded.add(phoneticKey(normalizedQuery))
        return expanded
    }

    private fun phoneticKey(input: String): String = input
        .replace("dh", "d")
        .replace("th", "t")
        .replace("bh", "b")
        .replace("kh", "k")
        .replace("zh", "l")
        .replace("aa", "a")
        .replace("ee", "i")
        .replace("oo", "u")
        .replace("ai", "a")
        .replace("pp", "p")
        .replace("tt", "t")
        .replace("kk", "k")
        .replace("ll", "l")

    fun scoreMatch(query: String, searchableTexts: List<String>): Int {
        val cleanQuery = normalize(query)
        if (cleanQuery.isBlank()) return 1

        val haystack = searchableTexts.joinToString(" | ") { normalize(it) }
        val phoneticHaystack = phoneticKey(haystack)
        val primaryName = normalize(searchableTexts.firstOrNull().orEmpty())

        // Direct exact or prefix match gets highest priority
        if (primaryName == cleanQuery) return 100
        if (primaryName.startsWith(cleanQuery)) return 90
        if (primaryName.contains(cleanQuery)) return 80
        if (haystack.contains(cleanQuery)) return 70

        // Multi-word AND match (every token matches directly or via synonym/phonetic)
        val queryTokens = cleanQuery.split(" ").filter { it.length >= 2 }
        if (queryTokens.isNotEmpty()) {
            val matchedTokens = queryTokens.count { token ->
                val variants = expandQueryTerms(token)
                variants.any { v -> haystack.contains(v) || phoneticHaystack.contains(v) }
            }
            if (matchedTokens == queryTokens.size) return 65
        }

        // Expanded synonym / Tanglish match on full query
        val expanded = expandQueryTerms(cleanQuery)
        if (expanded.any { term -> term.length >= 3 && (haystack.contains(term) || phoneticHaystack.contains(term)) }) {
            return 55
        }

        // Typo-tolerant subsequence/Levenshtein-1 on words of length >= 4
        if (cleanQuery.length >= 4) {
            val words = haystack.split(" ", "|").filter { it.length >= 4 }
            if (words.any { word -> editDistanceAtMostOne(cleanQuery, word) }) {
                return 40
            }
        }

        return 0
    }

    fun filterFoods(foods: List<FoodItem>, query: String): List<FoodItem> {
        if (query.isBlank()) return foods
        return foods.mapNotNull { food ->
            val score = scoreMatch(
                query,
                listOf(food.name, food.tamilName, food.englishName, food.category) +
                    food.searchAliases +
                    listOfNotNull(food.abroadSwap)
            )
            if (score > 0) food to score else null
        }.sortedByDescending { it.second }.map { it.first }
    }

    fun filterSuperfoods(superfoods: List<Superfood>, query: String): List<Superfood> {
        if (query.isBlank()) return superfoods
        return superfoods.mapNotNull { sf ->
            val score = scoreMatch(
                query,
                listOf(sf.name, sf.tamilName, sf.englishName, sf.tagline, sf.howToUseTamil, sf.abroadTip) +
                    sf.keyNutrients
            )
            if (score > 0) sf to score else null
        }.sortedByDescending { it.second }.map { it.first }
    }

    private fun editDistanceAtMostOne(a: String, b: String): Boolean {
        val lenDiff = kotlin.math.abs(a.length - b.length)
        if (lenDiff > 1) return false
        var i = 0
        var j = 0
        var edits = 0
        while (i < a.length && j < b.length) {
            if (a[i] == b[j]) {
                i++
                j++
            } else {
                edits++
                if (edits > 1) return false
                when {
                    a.length > b.length -> i++
                    b.length > a.length -> j++
                    else -> {
                        i++
                        j++
                    }
                }
            }
        }
        return edits + (a.length - i) + (b.length - j) <= 1
    }
}
