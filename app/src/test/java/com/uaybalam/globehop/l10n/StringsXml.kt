package com.uaybalam.globehop.l10n

import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * A strings.xml as the tests read it (D59): each `<string>` by name, and each `<plurals>` item as `name#quantity`, with
 * the raw text between the tags ([raw], what `tools/l10n/build_l10n.py` hashes) and the text Android shows ([value]:
 * outer quotes dropped, `\'`, `\"`, `\n`, `\@` and `\?` unescaped).
 */
class StringsXml(val entries: Map<String, Entry>) {
    class Entry(val name: String, val raw: String, val translatable: Boolean) {
        val value: String get() = decode(raw)
    }

    operator fun get(name: String): String? = entries[name]?.value

    fun value(name: String): String = checkNotNull(get(name)) { "$name isn't in the strings" }

    companion object {
        fun read(file: File): StringsXml {
            val text = file.readText()
            val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
            val out = LinkedHashMap<String, Entry>()
            val root = document.documentElement
            val children = root.childNodes
            for (i in 0 until children.length) {
                val element = children.item(i) as? Element ?: continue
                val name = element.getAttribute("name")
                val translatable = element.getAttribute("translatable") != "false"
                when (element.tagName) {
                    "string" -> out[name] = Entry(name, rawText(text, "string", name), translatable)
                    "plurals" -> {
                        val items = element.getElementsByTagName("item")
                        for (j in 0 until items.length) {
                            val quantity = (items.item(j) as Element).getAttribute("quantity")
                            out["$name#$quantity"] = Entry("$name#$quantity", rawItem(text, name, quantity), translatable)
                        }
                    }
                }
            }
            return StringsXml(out)
        }

        /** The text between `<string name="…" …>` and `</string>`, exactly as written, entities included. */
        private fun rawText(text: String, tag: String, name: String): String {
            val match = Regex("<$tag name=\"${Regex.escape(name)}\"[^>]*>(.*?)</$tag>", RegexOption.DOT_MATCHES_ALL).find(text)
            return checkNotNull(match) { "no <$tag name=\"$name\">" }.groupValues[1]
        }

        private fun rawItem(text: String, name: String, quantity: String): String {
            val block = Regex("<plurals name=\"${Regex.escape(name)}\"[^>]*>(.*?)</plurals>", RegexOption.DOT_MATCHES_ALL).find(text)
            val body = checkNotNull(block) { "no <plurals name=\"$name\">" }.groupValues[1]
            val item = Regex("<item quantity=\"$quantity\">(.*?)</item>", RegexOption.DOT_MATCHES_ALL).find(body)
            return checkNotNull(item) { "no $quantity item in $name" }.groupValues[1]
        }

        /**
         * What Android shows for a raw value: XML entities, then its quotes (an all-quoted value keeps its spaces; else
         * ASCII whitespace runs are one space, trimmed) and its backslash escapes in one pass. tools/l10n/build_l10n.py's
         * unescape_android is the same, so both hash the same English.
         */
        fun decode(raw: String): String {
            val xml = raw.replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&apos;", "'").replace("&amp;", "&")
            val quoted = xml.length >= 2 && xml.startsWith("\"") && xml.endsWith("\"") && !xml.endsWith("\\\"")
            val body = if (quoted) xml.substring(1, xml.length - 1) else xml.replace(Regex("[ \t\n\r\u000c\u000b]+"), " ").trim(' ', '\t', '\n', '\r', '\u000c', '\u000b')
            val out = StringBuilder(body.length)
            var i = 0
            while (i < body.length) {
                val c = body[i]
                if (c == '\\' && i + 1 < body.length) {
                    val next = body[i + 1]
                    out.append(
                        when (next) {
                            'n' -> '\n'
                            't' -> '\t'
                            else -> next
                        },
                    )
                    i += 2
                } else {
                    out.append(c)
                    i++
                }
            }
            return out.toString()
        }
    }
}
