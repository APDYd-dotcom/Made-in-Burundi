package bi.vovota.mib.core.config

import kotlin.test.Test
import kotlin.test.assertEquals

class PriceFormatTest {

    @Test
    fun groupsThousandsWithSpaces() {
        assertEquals("45 000 BIF", AppConfig.formatPriceBif("45000"))
        assertEquals("1 250 000 BIF", AppConfig.formatPriceBif(1_250_000.0))
    }

    @Test
    fun smallAndDecimalAmounts() {
        assertEquals("500 BIF", AppConfig.formatPriceBif("500"))
        assertEquals("12 500 BIF", AppConfig.formatPriceBif("12500.00"))
    }

    @Test
    fun missingOrInvalidAmounts() {
        assertEquals("0 BIF", AppConfig.formatPriceBif(null as String?))
        assertEquals("0 BIF", AppConfig.formatPriceBif("  "))
        assertEquals("abc BIF", AppConfig.formatPriceBif("abc"))
    }
}
