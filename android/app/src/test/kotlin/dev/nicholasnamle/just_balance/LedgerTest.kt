package dev.nicholasnamle.just_balance

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LedgerTest {
    private fun paid(id: Long, amount: String) =
        Event(id, at = id, text = "You've been paid $amount into your account ending xxxx.")

    private fun stated(id: Long, cents: Long, note: String = "") = Event(id, at = id, statedCents = cents, text = note)

    @Test fun `empty log has no balance`() {
        assertEquals(Ledger(null, null, emptyList()), Ledger.from(emptyList()))
    }

    @Test fun `alerts before the first balance are logged but not added`() {
        val ledger = Ledger.from(listOf(paid(1, "$10.00")))
        assertNull(ledger.balanceCents)
        assertEquals("in", ledger.newestFirst.single().kind)
    }

    @Test fun `alerts add to the starting balance`() {
        val ledger = Ledger.from(listOf(stated(1, 10000), paid(2, "$12.34")))
        assertEquals(11234L, ledger.balanceCents)
        assertEquals(listOf("in", "start"), ledger.newestFirst.map { it.kind })
        assertEquals(2L, ledger.updatedAt)
    }

    @Test fun `a correction logs the difference and restarts the count`() {
        val ledger = Ledger.from(listOf(stated(1, 100000), paid(2, "$50.00"), stated(3, 70000, "rent"), paid(4, "$1.00")))
        val correction = ledger.newestFirst.first { it.kind == "correction" }
        assertEquals(-35000L, correction.cents)
        assertEquals("rent", correction.text)
        assertEquals(70100L, ledger.balanceCents)
    }

    @Test fun `purchases lower the balance and app updates are left out`() {
        val ledger = Ledger.from(listOf(
            stated(1, 10000),
            Event(2, 2, text = "$30.00 spent at Some Shop. So far this month you've spent $90.00 on Shopping."),
            Event(3, 3, text = "Download in progress."),
        ))
        assertEquals(7000L, ledger.balanceCents)
        assertEquals(listOf("out", "start"), ledger.newestFirst.map { it.kind })
        assertEquals(2L, ledger.updatedAt)
    }

    @Test fun `an unknown alert is shown and changes nothing`() {
        val ledger = Ledger.from(listOf(stated(1, 10000), Event(2, 2, text = "Something new $9.00")))
        assertEquals(10000L, ledger.balanceCents)
        assertEquals("uncounted", ledger.newestFirst.first().kind)
        assertNull(ledger.newestFirst.first().cents)
    }

    @Test fun `an alert saved late is placed by its own time`() {
        val late = paid(5, "$20.00").copy(at = 1)
        assertEquals(10000L, Ledger.from(listOf(stated(2, 10000), late)).balanceCents)
    }

    @Test fun `cents are formatted`() {
        assertEquals("$1,234.05", formatCents(123405))
        assertEquals("−$0.50", formatCents(-50))
    }
}
