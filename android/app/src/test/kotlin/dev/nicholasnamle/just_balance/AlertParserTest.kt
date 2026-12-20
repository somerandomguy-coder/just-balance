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

    @Test fun `anything else is never guessed`() {
        listOf(
            "You've spent $500.00 this month on groceries.",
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
