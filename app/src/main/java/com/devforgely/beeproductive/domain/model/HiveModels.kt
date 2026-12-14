package com.devforgely.beeproductive.domain.model

enum class LifeArea(val label: String) {
    HEALTH_ENERGY("Health & Energy"),
    MIND_FOCUS("Mind & Focus"),
    WORK_GOALS("Work & Goals"),
    CREATIVITY("Creativity"),
    REST("Rest"),
}

enum class HabitTimeSlot(val label: String, val reminderHour: Int) {
    START_OF_DAY("Start of the day", 8),
    MIDDAY("Midday", 12),
    END_OF_DAY("End of the day", 20),
    ANYTIME("Any time", 9),
}

enum class HabitRepeat(val label: String) {
    NONE("Does not repeat"),
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    ;

    val homeLabel: String
        get() = when (this) {
            NONE -> "does not repeat"
            DAILY -> "daily"
            WEEKLY -> "weekly"
            MONTHLY -> "monthly"
        }
}

enum class BeePersonality(val label: String, val blurb: String) {
    DILIGENT("Diligent", "Steady wings, careful work."),
    PLAYFUL("Playful", "A bounce in every flight."),
    CALM("Calm", "Soft hover, unhurried heart."),
    CURIOUS("Curious", "Always sniffing the next blossom."),
    COMPASSIONATE("Compassionate", "A soft wing for a caring day."),
    CONFIDENT("Confident", "Bright flight, steady heart."),
}

enum class CycleStage(val label: String) {
    POLLINATING("Pollinating"),
    NECTAR_FLOW("Honey Flow"),
    CAPPING("Capping"),
}

enum class CycleStatus {
    ACTIVE,
    ARCHIVED,
    LOOPED,
    PIVOTED,
}

enum class HarvestChoice {
    ARCHIVE,
    LOOP,
    PIVOT,
}

enum class CosmeticKind {
    OUTFIT,
    FURNITURE,
    WALLPAPER,
    FLOORING,
    TRAVEL,
}

data class SupportTier(
    val id: String,
    val title: String,
    val blurb: String,
)

object SupportProducts {
    const val HONEY = "bee_support_honey"
    const val JAR = "bee_support_jar"
    const val COMB = "bee_support_comb"

    val catalog = listOf(
        SupportTier(HONEY, "Drops of honey", "A small thank-you for the developer."),
        SupportTier(JAR, "A jar of honey", "A bigger thank-you for the developer."),
        SupportTier(COMB, "A full comb", "A generous thank-you that helps the developer keep building."),
    )

    val ALL = catalog.map { it.id }.toSet()

    fun matching(productIds: List<String>): String? = productIds.firstOrNull { it in ALL }
}
