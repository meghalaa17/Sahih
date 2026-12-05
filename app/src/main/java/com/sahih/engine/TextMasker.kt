package com.sahih.engine

/**
 * SR09: before any text is sent to the LLM, replace phone numbers, bank account
 * numbers, IC numbers, links and names with placeholders.
 */
object TextMasker {
    private val url = Regex("""(?:https?://|www\.)[^\s<>()"']+""", RegexOption.IGNORE_CASE)
    private val ic = Regex("""(?<!\d)\d{6}-?\d{2}-?\d{4}(?!\d)""")
    private val phone = Regex("""(?<!\d)(?:\+?60|0)\d{1,2}[ -]?\d{3,4}[ -]?\d{4}(?!\d)""")
    private val longNumber = Regex("""(?<!\d)\d(?:[ -]?\d){7,18}(?!\d)""")
    private val email = Regex("""[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}""")
    // Names after common Malaysian honorifics or greetings, e.g. "Encik Ahmad", "Puan Siti", "Dear John".
    private val titledName = Regex(
        """\b(Encik|En\.|Puan|Pn\.|Cik|Tuan|Datuk|Dato'?|Datin|Dr\.?|Mr\.?|Mrs\.?|Ms\.?|Madam|Inspektor|Inspector|Sarjan|Sergeant|Dear|Kepada)\s+([A-Z][a-zA-Z'@-]+(?:\s+(?:bin|binti|bt|a/l|a/p|[A-Z][a-zA-Z'-]+))*)""",
    )

    fun mask(text: String, extraNames: List<String> = emptyList()): String {
        var out = text
        out = url.replace(out, "[LINK]")
        out = email.replace(out, "[EMAIL]")
        out = ic.replace(out, "[IC]")
        out = phone.replace(out, "[PHONE]")
        out = longNumber.replace(out, "[ACCOUNT]")
        out = titledName.replace(out) { "${it.groupValues[1]} [NAME]" }
        extraNames.filter { it.length >= 3 }.forEach { name ->
            out = out.replace(Regex(Regex.escape(name), RegexOption.IGNORE_CASE), "[NAME]")
        }
        return out
    }
}
