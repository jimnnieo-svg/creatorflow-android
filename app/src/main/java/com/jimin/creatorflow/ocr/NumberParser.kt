package com.jimin.creatorflow.ocr

import java.math.BigDecimal
import java.math.RoundingMode

object NumberParser {
    private val count = Regex("^([+-]?(?:\\d{1,3}(?:,\\d{3})+|\\d+)(?:\\.\\d+)?)(천|만|억|[KkMmBb])?(?:회|명|개)?$")
    fun parse(raw: String, duration: Boolean = false): ParsedNumber? = runCatching {
        if(raw.length>80)return null
        val value = raw.trim().replace(" ", "").replace("−", "-")
        if (duration) return@runCatching time(value, raw)
        val m = count.matchEntire(value) ?: return null
        val base = m.groupValues[1].replace(",", "").toBigDecimal()
        val suffix = m.groupValues[2]
        if (suffix.isEmpty() && base.stripTrailingZeros().scale() > 0) return null
        val multiplier = when (suffix.lowercase()) { "천","k" -> "1000"; "만" -> "10000"; "억" -> "100000000"; "m" -> "1000000"; "b" -> "1000000000"; else -> "1" }.toBigDecimal()
        val number = base.multiply(multiplier).setScale(0, RoundingMode.UNNECESSARY).longValueExact()
        if (number !in -9_999_999_999L..9_999_999_999L) return null
        ParsedNumber(number,MetricUnit.COUNT,suffix.isNotEmpty(),raw)
    }.getOrNull()
    private fun time(text: String, raw: String): ParsedNumber? {
        val clock = Regex("^(\\d+):(\\d{2}):(\\d{2})$").matchEntire(text)
        if (clock != null) {
            val (h,m,s) = clock.destructured
            if (m.toInt() >= 60 || s.toInt() >= 60) return null
            val milliseconds = (h.toBigDecimal()*BigDecimal(3600000)+m.toBigDecimal()*BigDecimal(60000)+s.toBigDecimal()*BigDecimal(1000)).longValueExact()
            return ParsedNumber(milliseconds,MetricUnit.DURATION_MS,false,raw).takeIf { milliseconds >= 0 }
        }
        val token = Regex("(\\d+(?:\\.\\d+)?)(밀리초|ms|시간|hours?|hrs?|분|minutes?|mins?|초|seconds?|secs?)",RegexOption.IGNORE_CASE)
        val matches=token.findAll(text).toList()
        if (matches.isEmpty() || matches.joinToString("") { it.value } != text) return null
        val sum=matches.fold(BigDecimal.ZERO) { total,m -> total+m.groupValues[1].toBigDecimal()*when(m.groupValues[2].lowercase()) {
            "밀리초","ms" -> BigDecimal.ONE; "시간","hour","hours","hr","hrs" -> BigDecimal(3600000); "분","minute","minutes","min","mins" -> BigDecimal(60000); else -> BigDecimal(1000)
        } }
        return ParsedNumber(sum.longValueExact(),MetricUnit.DURATION_MS,false,raw).takeIf { it.value >= 0 }
    }
}
