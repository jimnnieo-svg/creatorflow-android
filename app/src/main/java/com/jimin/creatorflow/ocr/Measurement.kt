package com.jimin.creatorflow.ocr

import com.jimin.creatorflow.ui.preview.*
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class MeasurementKind { CUMULATIVE_SNAPSHOT, POINT_IN_TIME, PERIOD_TOTAL, PERIOD_DELTA, UNKNOWN }
enum class MetricUnit { COUNT, DURATION_MS }
object Measurement {
    fun defaultKind(metric: GrowthMetric) = if (metric in setOf(GrowthMetric.SUBSCRIBERS, GrowthMetric.FOLLOWERS, GrowthMetric.NEIGHBORS)) MeasurementKind.POINT_IN_TIME else MeasurementKind.CUMULATIVE_SNAPSHOT
    fun key(kind: MeasurementKind, date: String, start: String? = null, end: String? = null): String = when (kind) {
        MeasurementKind.CUMULATIVE_SNAPSHOT -> "SNAPSHOT:$date"
        MeasurementKind.POINT_IN_TIME -> "POINT:$date"
        MeasurementKind.PERIOD_TOTAL -> "PERIOD:$start:$end"
        MeasurementKind.PERIOD_DELTA -> "DELTA:$start:$end"
        MeasurementKind.UNKNOWN -> throw IllegalArgumentException("통계의 측정 기준을 확인해 주세요.")
    }
    fun days(start: String?, end: String?): Int? = runCatching { Math.toIntExact(ChronoUnit.DAYS.between(LocalDate.parse(start), LocalDate.parse(end)) + 1) }.getOrNull()
    fun validate(channel: PreviewChannel, metric: GrowthMetric, value: Long, kind: MeasurementKind, unit: MetricUnit, date: String, start: String?, end: String?) {
        require(metric.supports(channel)) { "선택한 채널에서 지원하지 않는 지표입니다." }
        require(LocalDate.parse(date) <= LocalDate.now()) { "기록 날짜를 확인해 주세요." }
        require(kind != MeasurementKind.UNKNOWN) { "누적·보유 수·기간 기준을 확인해 주세요." }
        require(unit == if (metric == GrowthMetric.WATCH_TIME) MetricUnit.DURATION_MS else MetricUnit.COUNT) { "수치 단위를 확인해 주세요." }
        require(value in -9_999_999_999L..9_999_999_999L || unit == MetricUnit.DURATION_MS && value >= 0) { "수치가 지원 범위를 벗어났습니다." }
        require(value >= 0 || kind == MeasurementKind.PERIOD_DELTA) { "음수는 기간 순증감에만 사용할 수 있습니다." }
        val audience = metric in setOf(GrowthMetric.SUBSCRIBERS,GrowthMetric.FOLLOWERS,GrowthMetric.NEIGHBORS)
        require(if (audience) kind in setOf(MeasurementKind.POINT_IN_TIME,MeasurementKind.PERIOD_DELTA) else kind in setOf(MeasurementKind.CUMULATIVE_SNAPSHOT,MeasurementKind.PERIOD_TOTAL)) { "지표와 통계 기준이 맞지 않습니다." }
        if (kind in setOf(MeasurementKind.PERIOD_TOTAL,MeasurementKind.PERIOD_DELTA)) {
            require(start != null && end != null && days(start,end) in 1..3660 && LocalDate.parse(end) <= LocalDate.parse(date)) { "측정 시작일·종료일과 기록일을 확인해 주세요." }
        } else require(start == null && end == null) { "누적·보유 수에는 측정 구간을 함께 저장할 수 없습니다." }
    }
}

data class ParsedNumber(val value: Long, val unit: MetricUnit, val estimated: Boolean, val raw: String)
data class OcrBox(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    val centerY get() = (top + bottom) / 2
    val height get() = (bottom-top).coerceAtLeast(1)
}
data class OcrLine(val text: String, val box: OcrBox)
data class OcrDocument(val lines: List<OcrLine>, val width: Int, val height: Int)
data class OcrCandidate(
    val id: String, val imageHash: String, val channel: PreviewChannel?, val metric: GrowthMetric,
    val number: ParsedNumber?, val rawLabel: String, val box: OcrBox,
    val kind: MeasurementKind = MeasurementKind.UNKNOWN, val recordedDate: String? = null,
    val periodStart: String? = null, val periodEnd: String? = null, val periodDays: Int? = null,
    val channelName: String? = null, val issues: List<String> = emptyList(),
    val correctedFields: Set<String> = emptySet(), val selected: Boolean = true, val channelConfirmed: Boolean = false, val imageWidth: Int = 0, val imageHeight: Int = 0, val imageTransform: String = "", val annotations: List<String> = emptyList(),
) {
    fun validated() {
        require(selected && channel != null && number != null && recordedDate != null) { "채널·수치·기록일을 확인해 주세요." }
        require(channelConfirmed) { "저장할 채널을 확인해 주세요." }
        Measurement.validate(channel,metric,number.value,kind,number.unit,recordedDate,periodStart,periodEnd)
    }
    val key get() = channel.toString()+":"+metric+":"+Measurement.key(kind,recordedDate.orEmpty(),periodStart,periodEnd)
}
