package com.jimin.creatorflow

import com.jimin.creatorflow.ocr.*
import org.junit.Assert.*
import org.junit.Test

class OcrNumberParserTest {
    @Test fun commaSeparatedCountIsExact() { assertEquals(1234L,NumberParser.parse("1,234")!!.value);assertFalse(NumberParser.parse("1,234")!!.estimated) }
    @Test fun koreanThousandsAreEstimated() { assertEquals(1200L,NumberParser.parse("1.2천")!!.value);assertTrue(NumberParser.parse("1.2천")!!.estimated) }
    @Test fun koreanTenThousandsAreEstimated() { assertEquals(15000L,NumberParser.parse("1.5만")!!.value) }
    @Test fun latinThousandsAndMillionsUseExactDecimalMath() { assertEquals(14800L,NumberParser.parse("14.8K")!!.value);assertEquals(1200000L,NumberParser.parse("1.2M")!!.value) }
    @Test fun malformedGroupingIsNotSilentlyNormalized() { assertNull(NumberParser.parse("1,23"));assertNull(NumberParser.parse("1.234,5")) }
    @Test fun fractionalCountIsNotTruncated() { assertNull(NumberParser.parse("1.2"));assertNull(NumberParser.parse("1.2345K")) }
    @Test fun percentNeverBecomesAbsoluteCount() { assertNull(NumberParser.parse("-2.5%"));assertNull(NumberParser.parse("2%")) }
    @Test fun countOverflowIsRejected() { assertNull(NumberParser.parse("10B"));assertNull(NumberParser.parse("9223372036854775808")) }
    @Test fun ambiguousOcrLettersAreNotInventedDigits() { assertNull(NumberParser.parse("1O0"));assertNull(NumberParser.parse("I,234")) }
    @Test fun signedDeltaIsRetained() { assertEquals(-123L,NumberParser.parse("−123")!!.value) }
    @Test fun explicitKoreanHoursConvertToMilliseconds() { assertEquals(5400000L,NumberParser.parse("1.5시간",true)!!.value) }
    @Test fun explicitEnglishHoursAndMinutesConvert() { assertEquals(5400000L,NumberParser.parse("1hour30min",true)!!.value) }
    @Test fun hmsRequiresValidMinutesAndSeconds() { assertEquals(3723000L,NumberParser.parse("01:02:03",true)!!.value);assertNull(NumberParser.parse("01:62:03",true)) }
    @Test fun ambiguousTwoPartTimeAndUnitlessDurationAreRejected() { assertNull(NumberParser.parse("01:02",true));assertNull(NumberParser.parse("1.5",true)) }
    @Test fun explicitMillisecondsCanBeEditedWithoutUnitLoss() { assertEquals(1234L,NumberParser.parse("1234ms",true)!!.value) }
    @Test fun emptyAndNonFiniteInputsAreRejected() { assertNull(NumberParser.parse(""));assertNull(NumberParser.parse("NaN"));assertNull(NumberParser.parse("∞")) }
}
