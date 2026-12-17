package com.jimin.creatorflow.data

/** Snapshot shown to the user; a second writer invalidates its consent. */
data class MetricRevision(val id: Long, val updatedAt: Long, val value: Long)
sealed interface MetricWriteResult {
    data object Saved : MetricWriteResult
    data class Conflict(val current: MetricRevision) : MetricWriteResult
}
object MetricWritePolicy {
    fun mayReplace(current: MetricRevision?, expected: MetricRevision?): Boolean {
        require(current != null || expected == null) { "기록이 삭제되었습니다. 목록을 다시 확인해 주세요." }
        return current == null || current == expected
    }
}
