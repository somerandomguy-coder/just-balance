package dev.nicholasnamle.just_balance

/**
 * Turns the text of a CommBank alert into a signed number of cents.
 *
 * A rule is only added once its exact wording has been seen on a real alert, and it must match
 * the whole sentence. Loose matching would be dangerous: "You've spent $500 this month" is a
 * summary, not a purchase. Anything unrecognised returns null and is shown as "not counted".
 */
object AlertParser {
    private const val AMOUNT = """\$(\d{1,3}(?:,\d{3})+|\d+)(?:\.(\d{2}))?"""

    private class Rule(pattern: String, val sign: Int) {
        val regex = Regex(pattern, RegexOption.IGNORE_CASE)
    }

    private val rules = listOf(
        // You've been paid $12.34 into your account ending xxxx.
        Rule("""You['’]ve been paid $AMOUNT into your account ending \S+""", +1),
        // $12.34 spent at Some Shop (Some Place). So far this month you've spent $56.78 on Eating Out.
        Rule("""$AMOUNT spent at [^$]+\. So far this month you['’]ve spent $AMOUNT on [^$]+""", -1),
        // $12.34 spent at Some Shop on Health.
        Rule("""$AMOUNT spent at [^$]+ on [^$]+""", -1),
    )

    fun parse(text: String): Long? {
        val clean = text.trim().replace(Regex("""\s+"""), " ")
        for (rule in rules) {
            val match = rule.regex.matchEntire(clean) ?: continue
            val dollars = match.groupValues[1].replace(",", "").toLongOrNull() ?: return null
            val cents = match.groupValues[2].ifEmpty { "0" }.toLong()
            return rule.sign * (dollars * 100 + cents)
        }
        return null
    }

    private val appUpdate = Regex("""(Download in progress|Update \d+% complete)\.?""")

    /** The bank app updating itself. These aren't about money, so they are left out of the log. */
    fun isAppUpdate(text: String): Boolean = appUpdate.matches(text.trim())

    private val moneyOrDigits = Regex("""\$[\d,]+(?:\.\d+)?|\d[\d,]*\.\d{2}\b|\d{4,}""")

    /** Hides account digits and one-time codes before an alert is saved. Amounts are kept. */
    fun hideCodes(text: String): String = moneyOrDigits.replace(text) {
        if (it.value.startsWith("$") || it.value.contains('.')) it.value else "••••"
    }
}
