package com.devforgely.beeproductive.domain.model

object LifeAreaIcons {
    fun keys(area: LifeArea): List<String> = Catalog.getValue(area)

    fun defaultKey(area: LifeArea): String = when (area) {
        LifeArea.HEALTH_ENERGY -> "ic_health_energy_lightning"
        LifeArea.MIND_FOCUS -> "ic_mind_focus_brain"
        LifeArea.WORK_GOALS -> "ic_work_goals_briefcase"
        LifeArea.CREATIVITY -> "ic_creativity_palette"
        LifeArea.REST -> "ic_rest_moon_star"
    }

    fun resolved(area: LifeArea, key: String?): String {
        val options = keys(area)
        return if (key != null && key in options) key else defaultKey(area)
    }

    fun random(area: LifeArea, except: String? = null): String {
        val options = keys(area)
        val pool = options.filter { it != except }.ifEmpty { options }
        return pool.random()
    }

    private val Catalog = mapOf(
        LifeArea.HEALTH_ENERGY to listOf(
            "ic_health_energy_apple",
            "ic_health_energy_heart_pulse",
            "ic_health_energy_lightning",
        ),
        LifeArea.MIND_FOCUS to listOf(
            "ic_mind_focus_brain",
            "ic_mind_focus_magnifier",
            "ic_mind_focus_target",
        ),
        LifeArea.WORK_GOALS to listOf(
            "ic_work_goals_briefcase",
            "ic_work_goals_checklist",
            "ic_work_goals_trophy",
        ),
        LifeArea.CREATIVITY to listOf(
            "ic_creativity_lightbulb",
            "ic_creativity_palette",
            "ic_creativity_pencil",
        ),
        LifeArea.REST to listOf(
            "ic_rest_moon_star",
            "ic_rest_pillow",
            "ic_rest_tea_mug",
        ),
    )
}
