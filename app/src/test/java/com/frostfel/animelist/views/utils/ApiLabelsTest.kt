package com.frostfel.animelist.views.utils

import com.frostfel.animelist.testing.TestLocale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ApiLabelsTest {
    private val lists = mapOf(
        "types" to ApiLabels.TYPES, "statuses" to ApiLabels.STATUSES, "seasons" to ApiLabels.SEASONS,
        "sources" to ApiLabels.SOURCES, "ratings" to ApiLabels.RATINGS, "relations" to ApiLabels.RELATIONS,
        "tags" to ApiLabels.TAGS,
    )

    private val apiValues: List<Pair<String, String>> =
        javaClass.classLoader!!.getResourceAsStream("api_closed_lists.txt").reader().readLines()
            .filterNot { it.startsWith("#") }
            .map { it.substringBefore('|') to it.substringAfter('|') }

    /** That each label exists in every language is checked by Lint (MissingTranslation). */
    @Test
    fun everyKnownValueHasALabel() {
        assertEquals(137, apiValues.size)
        val missing = apiValues.filter { (list, value) -> value.lowercase() !in lists.getValue(list) }
        assertTrue("without a label: $missing", missing.isEmpty())
    }

    /** As the API sends it, but types, statuses and relations only capitalise the first word. */
    @Test
    fun englishShowsTheApiValue() {
        val context = TestLocale.set("en-rUS")
        apiValues.forEach { (list, value) ->
            val capitalised = value.replaceFirstChar { it.uppercase() }
            val expected = if (list in setOf("types", "statuses", "relations")) {
                val firstWord = capitalised.takeWhile { it != ' ' && it != '-' }
                firstWord + capitalised.drop(firstWord.length).lowercase()
            } else capitalised
            assertEquals(expected, context.apiLabel(lists.getValue(list), value))
        }
    }

    @Test
    fun translatesInContextAndKeepsUnknownValues() {
        val spanish = TestLocale.set("es-rMX")
        assertEquals("Fantasía", spanish.apiLabel(ApiLabels.TAGS, "Fantasy"))
        // The same API word means different things in different lists.
        assertEquals("Videoclip", spanish.apiLabel(ApiLabels.TYPES, "Music"))
        assertEquals("Música", spanish.apiLabel(ApiLabels.TAGS, "Music"))
        assertEquals("Brand New Genre", spanish.apiLabel(ApiLabels.TAGS, "Brand New Genre"))
        val portuguese = TestLocale.set("pt-rBR")
        assertEquals("Fantasia", portuguese.apiLabel(ApiLabels.TAGS, "Fantasy"))
    }
}
