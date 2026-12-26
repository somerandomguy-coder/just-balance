package dev.nicholasnamle.just_balance

/** Something that happened: either a bank alert, or the user stating their real balance. */
data class Event(
    val id: Long,
    val at: Long,
    /** The real balance the user typed. Null for a bank alert. */
    val statedCents: Long? = null,
    /** The alert's text, or the user's note. */
    val text: String = "",
)

data class Entry(
    val id: Long,
    val at: Long,
    /** in, out, uncounted, start or correction. */
    val kind: String,
    /** Signed change to the balance. Null when the alert wasn't understood. */
    val cents: Long?,
    val text: String,
)

/**
 * The log is the truth and the balance is worked out from it every time, so teaching
 * [AlertParser] a new wording also fixes old alerts. Every balance the user types restarts the
 * count, so nothing before it can make the number wrong.
 */
data class Ledger(val balanceCents: Long?, val updatedAt: Long?, val newestFirst: List<Entry>) {
    companion object {
        fun from(events: List<Event>): Ledger {
            var balance: Long? = null
            val shown = events.filter { it.statedCents != null || !AlertParser.isAppUpdate(it.text) }
            val entries = shown.sortedWith(compareBy({ it.at }, { it.id })).map { event ->
                val before = balance
                if (event.statedCents != null) {
                    balance = event.statedCents
                    if (before == null) {
                        Entry(event.id, event.at, "start", event.statedCents, event.text)
                    } else {
                        Entry(event.id, event.at, "correction", event.statedCents - before, event.text)
                    }
                } else {
                    val cents = AlertParser.parse(event.text)
                    if (before != null && cents != null) balance = before + cents
                    val kind = if (cents == null) "uncounted" else if (cents < 0) "out" else "in"
                    Entry(event.id, event.at, kind, cents, event.text)
                }
            }
            return Ledger(balance, entries.lastOrNull()?.at, entries.asReversed())
        }
    }
}

fun formatCents(cents: Long): String {
    val abs = Math.abs(cents)
    return (if (cents < 0) "−$" else "$") + "%,d.%02d".format(java.util.Locale.US, abs / 100, abs % 100)
}
