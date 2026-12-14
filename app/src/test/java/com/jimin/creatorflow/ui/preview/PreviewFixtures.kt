package com.jimin.creatorflow.ui.preview

import java.time.LocalDate

/** UI-only examples. No database, disk, network, or production Repository access. */
object PreviewFixtures {
    fun examples(today: LocalDate): List<PreviewContent> {
        val tasks = listOf(
            PreviewTask(1, "아이디어와 핵심 메시지 정리", true),
            PreviewTask(2, "촬영 또는 초안 작성", true),
            PreviewTask(3, "편집과 최종 검토"),
            PreviewTask(4, "발행 전 제목과 태그 확인"),
        )
        val base = listOf(
            PreviewContent(1, PreviewChannel.INSTAGRAM, PreviewType.REELS,
                "작업실의 아침, 30초로 기록하기", today, PreviewStatus.PRODUCING,
                "창가로 들어오는 빛, 커피를 내리는 소리. 오늘의 작업을 시작하는 순간을 짧은 영상으로 담아봅니다.",
                "#작업실 #크리에이터일상 #릴스", tasks = tasks),
            PreviewContent(2, PreviewChannel.YOUTUBE, PreviewType.SHORTS,
                "편집 시간을 줄여주는 세 가지 습관", today.plusDays(2), PreviewStatus.PRODUCING,
                "반복 작업은 템플릿으로, 촬영 파일은 날짜별로, 자주 쓰는 기능은 단축키로 정리합니다.",
                "#영상편집 #쇼츠 #작업루틴", tasks = tasks.map { it.copy(completed = it.id == 1L) }),
            PreviewContent(3, PreviewChannel.BLOG, PreviewType.BLOG_POST,
                "한 달 동안 써본 콘텐츠 기획 노트", today.plusDays(5), PreviewStatus.PLANNING,
                "아이디어를 모으는 방식부터 발행 후 회고까지, 나에게 맞는 기획 과정을 정리합니다.",
                "#콘텐츠기획 #기록", tasks = tasks.map { it.copy(completed = false) }),
            PreviewContent(4, PreviewChannel.YOUTUBE, PreviewType.LONG_FORM,
                "작은 책상에서 시작하는 나만의 스튜디오", today.minusDays(3), PreviewStatus.PUBLISHED,
                "공간이 작아도 좋은 작업 환경을 만들 수 있습니다.",
                "#데스크셋업 #크리에이터", 12840, tasks.map { it.copy(completed = true) }),
            PreviewContent(5, PreviewChannel.INSTAGRAM, PreviewType.REELS,
                "촬영 전에 확인하는 빛과 구도", today.minusDays(1), PreviewStatus.PRODUCING,
                "같은 장소에서도 촬영 시간과 시점에 따라 다른 장면이 만들어집니다.",
                "#촬영팁 #릴스", tasks = tasks.take(3)),
        )
        return base.map { item ->
            item.copy(
                media = when (item.id) {
                    1L, 2L -> listOf(MediaExamples.video(), MediaExamples.photo(2, thumbnail = true))
                    4L -> listOf(MediaExamples.video().copy(width = 1920, height = 1080, durationMs = 385000), MediaExamples.photo(2, thumbnail = true))
                    3L -> listOf(MediaExamples.photo(), MediaExamples.photo(2), MediaExamples.photo(3))
                    else -> listOf(MediaExamples.video().copy(access = MediaAccess.UNAVAILABLE))
                },
                description = if (item.channel == PreviewChannel.BLOG) item.caption + "\n\n기획과 촬영, 발행까지의 경험을 기록한 예시 원고입니다." else item.caption,
                targetTime = java.time.LocalTime.of(if (item.id == 1L) 20 else 18, 30),
                publishedAt = if (item.status == PreviewStatus.PUBLISHED) item.targetDate.atTime(18, 30) else null,
            )
        } + listOf(
            PreviewContent(6, PreviewChannel.INSTAGRAM, PreviewType.REELS, "카메라 없이 시작하는 나만의 이야기",
                today.plusDays(1), PreviewStatus.READY_TO_PUBLISH, "한 장면씩 나만의 리듬을 만들어보세요.",
                "#콘텐츠제작", media = listOf(MediaExamples.video()), targetTime = java.time.LocalTime.of(12, 0)),
            PreviewContent(8, PreviewChannel.INSTAGRAM, PreviewType.REELS, "발행까지 이어지는 짧은 제작 기록",
                today.minusDays(1), PreviewStatus.PUBLISHED, "발행된 콘텐츠 예시입니다.", "#크리에이터",
                views = 3780, media = listOf(MediaExamples.video()), publishedAt = today.minusDays(1).atTime(14, 0)),
            PreviewContent(9, PreviewChannel.BLOG, PreviewType.BLOG_POST, "사진 없이 준비하는 글 중심 콘텐츠",
                today.plusDays(3), PreviewStatus.PLANNING, description = "미디어가 없는 블로그 원고 예시입니다.", scheduleSpecified = false),
            PreviewContent(7, PreviewChannel.BLOG, PreviewType.BLOG_POST, "발행 후 돌아보는 한 주의 기록",
                today.minusDays(2), PreviewStatus.PUBLISHED, "한 주의 제작 기록 예시입니다.", "#제작노트",
                views = 1980, description = "기획과 발행을 돌아보며 다음 콘텐츠를 준비합니다.",
                media = listOf(MediaExamples.photo()), publishedAt = today.minusDays(2).atTime(10, 0)),
        )
    }

    fun stress(today: LocalDate): List<PreviewContent> = (1..50).map { number ->
        val seed = examples(today)[(number - 1) % 5]
        seed.copy(
            id = number.toLong(),
            title = "긴 제목 미리보기 $number · " + "작업의 흐름을 정리하고 더 나은 콘텐츠를 만드는 과정 ".repeat(3),
            caption = "긴 원고 레이아웃 확인용 문단입니다. 내용을 읽고 다음 작업을 준비합니다.\n\n".repeat(30),
            hashtags = "#콘텐츠제작 #영상편집 #기획노트 ".repeat(20),
        )
    }
}
