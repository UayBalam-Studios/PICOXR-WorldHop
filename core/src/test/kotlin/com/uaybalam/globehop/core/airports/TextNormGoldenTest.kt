package com.uaybalam.globehop.core.airports

import com.uaybalam.globehop.core.TestData
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File
import java.text.Normalizer
import java.util.Locale

/**
 * D59 changed FR-02's normalization so Han text survives. Every bundled airport's name, city and country normalize as
 * before D59 but for the reviewed changes in `textnorm_changes.tsv` (before, after, the text), so no Latin search moved
 * by accident. A failing run writes what it found to `build/textnorm_changes.tsv`.
 */
class TextNormGoldenTest {
    private fun legacy(raw: String): String {
        val bare = Regex("\\p{M}+").replace(Normalizer.normalize(raw, Normalizer.Form.NFD), "").lowercase(Locale.ROOT)
        return Regex("[^a-z0-9]+").replace(bare, " ").trim()
    }

    @Test
    fun onlyTheReviewedNamesNormalizeDifferently() {
        val texts = TestData.index.airports.flatMap { listOf(it.name, it.city, it.countryName) }.toSortedSet()
        val changes =
            texts.mapNotNull { text ->
                val before = legacy(text)
                val after = TextNorm.normalize(text)
                if (before == after) null else listOf(before, after, text).joinToString("\t")
            }
        val reviewed = javaClass.getResource("/textnorm_changes.tsv")?.readText()?.lines()?.filter { it.isNotEmpty() }.orEmpty()
        if (changes != reviewed) {
            File("build/textnorm_changes.tsv").writeText(changes.joinToString("\n", postfix = "\n"))
        }
        assertEquals(reviewed, changes)
    }
}
