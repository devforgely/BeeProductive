package com.devforgely.beeproductive.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.devforgely.beeproductive.R
import com.devforgely.beeproductive.domain.model.LifeArea
import com.devforgely.beeproductive.domain.model.LifeAreaIcons

data class AreaVisual(
    @param:DrawableRes val icon: Int,
    val color: Color,
)

fun areaVisual(area: LifeArea): AreaVisual = when (area) {
    LifeArea.HEALTH_ENERGY -> AreaVisual(areaIconRes(LifeAreaIcons.defaultKey(area)), Color(0xFFE36B6B))
    LifeArea.MIND_FOCUS -> AreaVisual(areaIconRes(LifeAreaIcons.defaultKey(area)), Color(0xFF8B7CDB))
    LifeArea.WORK_GOALS -> AreaVisual(areaIconRes(LifeAreaIcons.defaultKey(area)), Color(0xFF5B8DEF))
    LifeArea.CREATIVITY -> AreaVisual(areaIconRes(LifeAreaIcons.defaultKey(area)), Color(0xFF6FBF73))
    LifeArea.REST -> AreaVisual(areaIconRes(LifeAreaIcons.defaultKey(area)), Color(0xFF6C7BD6))
}

fun habitVisual(area: LifeArea, iconKey: String?): AreaVisual {
    val visual = areaVisual(area)
    return visual.copy(icon = areaIconRes(LifeAreaIcons.resolved(area, iconKey)))
}

fun areaIcons(area: LifeArea): List<Int> = LifeAreaIcons.keys(area).map(::areaIconRes)

@DrawableRes
fun areaIconRes(key: String): Int = IconRes.getValue(key)

private val IconRes = mapOf(
    "ic_health_energy_apple" to R.drawable.ic_health_energy_apple,
    "ic_health_energy_heart_pulse" to R.drawable.ic_health_energy_heart_pulse,
    "ic_health_energy_lightning" to R.drawable.ic_health_energy_lightning,
    "ic_mind_focus_brain" to R.drawable.ic_mind_focus_brain,
    "ic_mind_focus_magnifier" to R.drawable.ic_mind_focus_magnifier,
    "ic_mind_focus_target" to R.drawable.ic_mind_focus_target,
    "ic_work_goals_briefcase" to R.drawable.ic_work_goals_briefcase,
    "ic_work_goals_checklist" to R.drawable.ic_work_goals_checklist,
    "ic_work_goals_trophy" to R.drawable.ic_work_goals_trophy,
    "ic_creativity_lightbulb" to R.drawable.ic_creativity_lightbulb,
    "ic_creativity_palette" to R.drawable.ic_creativity_palette,
    "ic_creativity_pencil" to R.drawable.ic_creativity_pencil,
    "ic_rest_moon_star" to R.drawable.ic_rest_moon_star,
    "ic_rest_pillow" to R.drawable.ic_rest_pillow,
    "ic_rest_tea_mug" to R.drawable.ic_rest_tea_mug,
)
