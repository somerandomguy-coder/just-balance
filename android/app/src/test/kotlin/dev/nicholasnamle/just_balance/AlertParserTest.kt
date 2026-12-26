package dev.nicholasnamle.just_balance

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AlertParserTest {
    @Test fun `money in is counted`() {
        assertEquals(1234L, AlertParser.parse("You've been paid $12.34 into your account ending xxxx."))
        assertEquals(123456L, AlertParser.parse("You’ve been paid $1,234.56 into your account ending ••••"))
        assertEquals(500L, AlertParser.parse("  You've been paid $5 into your  account ending xx12. "))
    }

    @Test fun `purchases are subtracted, not the monthly total`() {
        assertEquals(-1234L, AlertParser.parse("$12.34 spent at Some Shop (Some Place). So far this month you've spent $1,056.78 on Eating Out."))
        assertEquals(-995L, AlertParser.parse("$9.95 spent at Bikes - Red. So far this month you’ve spent $20.00 on Utilities."))
        assertEquals(-3210L, AlertParser.parse("$32.10 spent at ABC on Health."))
    }

    @Test fun `only the bank app's own update messages are skipped`() {
        assertEquals(true, AlertParser.isAppUpdate("Download in progress."))
        assertEquals(true, AlertParser.isAppUpdate("Update 100% complete."))
        assertEquals(false, AlertParser.isAppUpdate("$5.00 refunded. Update 100% complete."))
    }

    @Test fun `anything else is never guessed`() {
        listOf(
            "You've spent $500.00 this month on groceries.",
            "So far this month you've spent $500.00 on Eating Out.",
            "$12.34 spent at Some Shop on Health. $5.00 was refunded.",
            "Your bill of $80.00 is due in 3 days.",
            "You've been paid $12.34 into your account ending xxxx. You've spent $10.00 today.",
            "You've been paid $1,23.45 into your account ending xxxx.",
            "Your code is 123456",
            "",
        ).forEach { assertNull(it, AlertParser.parse(it)) }
    }

    @Test fun `codes are hidden and amounts are kept`() {
        assertEquals("Your code is ••••", AlertParser.hideCodes("Your code is 123456"))
        assertEquals("account ending xx••••.", AlertParser.hideCodes("account ending xx1234."))
        assertEquals("$1,234.56 and $12345 and USD 1234.50", AlertParser.hideCodes("$1,234.56 and $12345 and USD 1234.50"))
    }

    @Test fun `an alert can still be read after codes are hidden`() {
        val saved = AlertParser.hideCodes("You've been paid $1200.00 into your account ending 1234.")
        assertEquals(120000L, AlertParser.parse(saved))
    }
}
