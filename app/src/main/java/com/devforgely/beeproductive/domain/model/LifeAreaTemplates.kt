package com.devforgely.beeproductive.domain.model

data class LifeAreaTemplate(
    val area: LifeArea,
    val northStar: String,
    val starterHabits: List<String>,
)

object LifeAreaTemplates {
    fun forArea(area: LifeArea): LifeAreaTemplate = all.getValue(area)

    private val all: Map<LifeArea, LifeAreaTemplate> = listOf(
        LifeAreaTemplate(
            area = LifeArea.HEALTH_ENERGY,
            northStar = "Feel steady energy through small daily care",
            starterHabits = listOf(
                "Drink a glass of water after waking",
                "Step outside for five minutes",
                "Lights low thirty minutes before bed",
            ),
        ),
        LifeAreaTemplate(
            area = LifeArea.MIND_FOCUS,
            northStar = "Give my attention a quiet place to land",
            starterHabits = listOf(
                "Two minutes of still breathing",
                "One focused block before messages",
                "Write tomorrow's first step tonight",
            ),
        ),
        LifeAreaTemplate(
            area = LifeArea.WORK_GOALS,
            northStar = "Move one meaningful project forward each day",
            starterHabits = listOf(
                "Ten minutes on the real project",
                "Write the next tiny step",
                "Clear one open loop",
            ),
        ),
        LifeAreaTemplate(
            area = LifeArea.CREATIVITY,
            northStar = "Make something small and real, most days",
            starterHabits = listOf(
                "Make a five-minute mark",
                "Collect one spark in a note",
                "Stop while I still want more",
            ),
        ),
        LifeAreaTemplate(
            area = LifeArea.REST,
            northStar = "Let rest become part of how I live",
            starterHabits = listOf(
                "A ten-minute screen-free pause",
                "One slow cup of something warm",
                "Name one thing I can leave undone",
            ),
        ),
    ).associateBy { it.area }
}
