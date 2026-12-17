package com.jimin.creatorflow.ocr

import com.jimin.creatorflow.ui.preview.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

/** Rule interpretation of actual engine lines. No synthetic values, dates or confidence percentages. */
object StatisticsParser {
    private val labels = linkedMapOf(
        GrowthMetric.WATCH_TIME to "시청\\s*시간|watch\\s*time",
        GrowthMetric.SUBSCRIBERS to "구독자(?:\\s*(?:수|순증감))?|subscribers?",
        GrowthMetric.FOLLOWERS to "팔로워(?:\\s*수)?|followers?",
        GrowthMetric.NEIGHBORS to "이웃(?:\\s*수)?|neighbors?",
        GrowthMetric.VISITORS to "방문자(?:\\s*수)?|visitors?",
        GrowthMetric.REACH to "도달(?:한\\s*계정)?|accounts?\\s*reached|reach",
        GrowthMetric.LIKES to "좋아요|likes?", GrowthMetric.COMMENTS to "댓글|comments?",
        GrowthMetric.SAVES to "저장|saves?", GrowthMetric.SHARES to "공유|shares?",
        GrowthMetric.VIEWS to "조회\\s*수|views?",
    ).mapValues { Regex("(?<![A-Za-z])(?:${it.value})(?![A-Za-z])",RegexOption.IGNORE_CASE) }
    private val numericToken = Regex("[+−-]?(?:\\d{1,3}(?:,\\d{3})+|\\d+)(?:\\.\\d+)?(?:\\s*(?:천|만|억|[KkMmBb]))?(?:\\s*(?:회|명|개))?%?")
    private val fullDate = Regex("(?<!\\d)(20\\d{2})\\s*(?:[./-]|년)\\s*(\\d{1,2})\\s*(?:[./-]|월)\\s*(\\d{1,2})(?:\\s*일)?(?!\\d)")
    data class Dates(val recorded: String?, val start: String?, val end: String?, val days: Int?, val issue: String? = null)
    fun platform(text: String): PreviewChannel? {
        val lower=text.lowercase(Locale.ROOT)
        val hints=linkedMapOf(
            PreviewChannel.YOUTUBE to Regex("youtube|유튜브|yt studio|구독자|subscribers?"),
            PreviewChannel.INSTAGRAM to Regex("instagram|인스타|팔로워|followers?|accounts reached"),
            PreviewChannel.BLOG to Regex("naver|네이버|블로그|이웃|neighbors?"),
        ).filterValues { it.containsMatchIn(lower) }.keys
        return hints.singleOrNull()
    }
    fun dates(text: String): Dates {
        val found=fullDate.findAll(text).mapNotNull { m -> runCatching { LocalDate.of(m.groupValues[1].toInt(),m.groupValues[2].toInt(),m.groupValues[3].toInt()) }.getOrNull() }.distinct().toList()
        val english=Regex("(?:Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)[a-z]* \\d{1,2},? 20\\d{2}",RegexOption.IGNORE_CASE)
            .findAll(text).mapNotNull { m -> runCatching { listOf("MMM d uuuu","MMMM d uuuu").firstNotNullOf { pattern -> runCatching { LocalDate.parse(m.value.replace(",", ""),DateTimeFormatter.ofPattern(pattern,Locale.ENGLISH)) }.getOrNull() } }.getOrNull() }.toList()
        val range=Regex("(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)[a-z]*\\s+(\\d{1,2})\\s*[–—-]\\s*(?:(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)[a-z]*\\s+)?(\\d{1,2}),?\\s+(20\\d{2})",RegexOption.IGNORE_CASE).find(text)
        val rangeDates=range?.let { m -> runCatching {
            val months=listOf("jan","feb","mar","apr","may","jun","jul","aug","sep","oct","nov","dec")
            val first=months.indexOf(m.groupValues[1].lowercase(Locale.ROOT))+1
            val last=if(m.groupValues[3].isBlank())first else months.indexOf(m.groupValues[3].lowercase(Locale.ROOT))+1
            val year=m.groupValues[5].toInt()
            listOf(LocalDate.of(if(first>last)year-1 else year,first,m.groupValues[2].toInt()),LocalDate.of(year,last,m.groupValues[4].toInt()))
        }.getOrNull() }.orEmpty()
        val all=if(rangeDates.isNotEmpty())rangeDates else (found+english).distinct()
        val days=Regex("(?:최근|지난|last|past)\\s*(7|28|30)\\s*(?:일|days?)",RegexOption.IGNORE_CASE).find(text)?.groupValues?.get(1)?.toInt()
        if (all.size>2) return Dates(null,null,null,days,"날짜가 여러 개입니다. 기록일과 측정 구간을 확인해 주세요.")
        if (all.size==2) {
            val start=all[0];val end=all[1];val span=Measurement.days(start.toString(),end.toString())
            if (span == null || span <= 0 || days != null && days != span) return Dates(null,null,null,days,"날짜 구간과 표시된 일수가 일치하지 않습니다.")
            return Dates(end.toString(),start.toString(),end.toString(),span)
        }
        val date=all.singleOrNull()
        return Dates(date?.toString(),if(days!=null) date?.minusDays(days-1L)?.toString() else null,if(days!=null) date?.toString() else null,days)
    }
    private fun numbers(text: String, metric: GrowthMetric, labelText: String): List<ParsedNumber> {
        if (metric==GrowthMetric.WATCH_TIME) {
            val stripped=text.trim().trim(':','(',')',' ')
            NumberParser.parse(stripped,true)?.let { return listOf(it) }
            if (Regex("\\(\\s*(?:단위\\s*[:：]\\s*)?(?:시간|hours?)\\s*\\)",RegexOption.IGNORE_CASE).containsMatchIn(labelText)) {
                val tokens=numericToken.findAll(stripped).filterNot { it.value.endsWith('%') }.toList()
                if(tokens.size==1) NumberParser.parse(tokens.single().value+"시간",true)?.let { return listOf(it) }
            }
            return emptyList()
        }
        return numericToken.findAll(text).filterNot { it.value.endsWith('%') }.mapNotNull { NumberParser.parse(it.value) }.toList()
    }
    fun parse(document: OcrDocument, hash: String): List<OcrCandidate> {
        val text=document.lines.joinToString("\n") { it.text }
        val channel=platform(text);val dates=dates(text)
        val account=Regex("(?:채널|계정|channel|account)\\s*[:：]\\s*(.{1,80})",RegexOption.IGNORE_CASE).find(text)?.groupValues?.get(1)?.trim()
        val periodContext=text.replace(Regex("전체\\s*기간|lifetime|all\\s*time",RegexOption.IGNORE_CASE),"")
        val globalPeriod=dates.days!=null || Regex("기간|last \\d+ days|past \\d+ days",RegexOption.IGNORE_CASE).containsMatchIn(periodContext)
        val lifetime=Regex("누적|전체\\s*기간|lifetime|all\\s*time",RegexOption.IGNORE_CASE).containsMatchIn(text)
        return document.lines.flatMapIndexed { index,line ->
            val matched=labels.entries.filter { it.value.containsMatchIn(line.text) }
            if (matched.size!=1) return@flatMapIndexed emptyList()
            val (metric,label)=matched.single()
            if(channel!=null && !metric.supports(channel)) return@flatMapIndexed emptyList()
            val match=label.find(line.text)!!
            val tail=line.text.substring(match.range.last+1).replace(Regex("\\(\\s*(?:단위\\s*[:：]\\s*)?(?:시간|hours?)\\s*\\)",RegexOption.IGNORE_CASE),"")
            val same=numbers(tail,metric,line.text)
            val options=if(same.isNotEmpty()) same else {
                val nearby=document.lines.filter { other -> other !== line && labels.values.none { it.containsMatchIn(other.text) } &&
                    !fullDate.containsMatchIn(other.text) && abs(other.box.centerY-line.box.centerY) <= maxOf(100,document.height/24) &&
                    abs((other.box.left+other.box.right)/2-(line.box.left+line.box.right)/2) <= document.width/5 }
                    .mapNotNull { other -> numbers(other.text,metric,line.text).singleOrNull()?.let { other to it } }
                    .sortedBy { abs(it.first.box.centerY-line.box.centerY) }
                if(nearby.size>1 && abs(nearby[1].first.box.centerY-line.box.centerY) < abs(nearby[0].first.box.centerY-line.box.centerY)*1.6) emptyList()
                else nearby.firstOrNull()?.let { listOf(it.second) }.orEmpty()
            }
            val audience=metric in setOf(GrowthMetric.SUBSCRIBERS,GrowthMetric.FOLLOWERS,GrowthMetric.NEIGHBORS)
            val explicitPoint=Regex("총|현재|보유|total|current",RegexOption.IGNORE_CASE).containsMatchIn(line.text)
            val net=Regex("순증|증감|늘어난|증가|gained|net|change",RegexOption.IGNORE_CASE).containsMatchIn(line.text)
            val localLifetime=Regex("누적|lifetime|all\\s*time",RegexOption.IGNORE_CASE).containsMatchIn(line.text)
            val kind=when {
                audience && net && globalPeriod -> MeasurementKind.PERIOD_DELTA
                audience && explicitPoint -> MeasurementKind.POINT_IN_TIME
                audience && !globalPeriod && Regex("기준|as of",RegexOption.IGNORE_CASE).containsMatchIn(text) -> MeasurementKind.POINT_IN_TIME
                audience -> MeasurementKind.UNKNOWN
                localLifetime -> MeasurementKind.CUMULATIVE_SNAPSHOT
                lifetime && globalPeriod -> MeasurementKind.UNKNOWN
                lifetime -> MeasurementKind.CUMULATIVE_SNAPSHOT
                globalPeriod -> MeasurementKind.PERIOD_TOTAL
                else -> MeasurementKind.UNKNOWN
            }
            val period=kind in setOf(MeasurementKind.PERIOD_TOTAL,MeasurementKind.PERIOD_DELTA)
            listOf(OcrCandidate("$hash:$index:${metric.name}",hash,channel,metric,options.singleOrNull(),match.value,line.box,kind,
                dates.recorded,if(period||kind==MeasurementKind.UNKNOWN) dates.start else null,if(period||kind==MeasurementKind.UNKNOWN) dates.end else null,if(period||kind==MeasurementKind.UNKNOWN) dates.days else null,
                account,listOfNotNull(if(channel==null) "플랫폼 확인 필요" else null,if(options.size!=1) "수치 확인 필요" else null,
                    if(kind==MeasurementKind.UNKNOWN) "통계 기준 확인 필요" else null,dates.issue),imageWidth=document.width,imageHeight=document.height,annotations=Regex("[+−-]?\\d+(?:\\.\\d+)?\\s*%").findAll(line.text).map { it.value }.toList()))
        }.distinctBy { listOf(it.metric,it.number,it.kind,it.periodStart,it.periodEnd) }
    }
}
