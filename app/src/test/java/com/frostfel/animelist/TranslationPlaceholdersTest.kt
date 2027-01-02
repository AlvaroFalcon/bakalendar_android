package com.frostfel.animelist

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** Lint does not notice a placeholder missing from one form of a plural, so every text is compared here. */
class TranslationPlaceholdersTest {
    private val placeholder = Regex("""%(\d+\$)?[ds]""")

    private fun Element.children(tag: String) =
        getElementsByTagName(tag).let { nodes -> (0 until nodes.length).map { nodes.item(it) as Element } }

    private fun Element.placeholders() = placeholder.findAll(textContent).map { it.value }.toSet()

    /** Resource name to the placeholders of each of its forms. */
    private fun texts(folder: String): Map<String, List<Set<String>>> =
        listOf("strings.xml", "api_labels.xml").flatMap { file ->
            val root = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(File("src/main/res/$folder/$file")).documentElement
            root.children("string").map { it.getAttribute("name") to listOf(it.placeholders()) } +
                root.children("plurals").map { plural ->
                    plural.getAttribute("name") to plural.children("item").map { it.placeholders() }
                }
        }.toMap()

    @Test
    fun everyLanguageHasThePlaceholdersOfTheEnglishText() {
        val english = texts("values")
        assertTrue(english.size > 200)
        for (folder in listOf("values", "values-es", "values-pt")) {
            texts(folder).forEach { (name, forms) ->
                forms.forEach { assertEquals("$folder/$name", english.getValue(name).last(), it) }
            }
        }
    }
}
