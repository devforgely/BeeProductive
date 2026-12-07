package com.devforgely.beeproductive.domain.model

data class Cosmetic(
    val id: String,
    val name: String,
    val kind: CosmeticKind,
    val honeyCost: Int,
    val assetPath: String? = null,
    val starter: Boolean = false,
)

object CosmeticCatalog {
    const val CreamWallpaper = "wallpaper/cream.svg"
    const val HoneyFlooring = "flooring/honey.svg"
    const val HiveWindow = "furniture/window/window.svg"
    const val HiveDoor = "furniture/door/door.svg"
    const val FlowerBed = "furniture/bed/flower_bed.svg"
    const val CeilingLight = "furniture/light/ceiling_light.svg"

    private const val LightHoney = 40
    private const val WindowHoney = 45
    private const val DoorHoney = 50
    private const val BedHoney = 55
    private const val FloorHoney = 65
    private const val WallpaperHoney = 75

    private val furniture = listOf(
        piece("furniture/bed/coral_reef_beach_bed.svg", "Coral reef bed", BedHoney),
        piece("furniture/bed/frosty_snowflake_winter_bed.svg", "Frosty snowflake bed", BedHoney),
        piece("furniture/bed/lucky_clover_st_patricks_bed.svg", "Lucky clover bed", BedHoney),
        piece("furniture/bed/lucky_lotus_lunar_new_year_bed.svg", "Lucky lotus bed", BedHoney),
        piece("furniture/bed/midnight_star_new_year_bed.svg", "Midnight star bed", BedHoney),
        piece("furniture/bed/pastel_tulip_easter_bed.svg", "Pastel tulip bed", BedHoney),
        piece("furniture/bed/poinsettia_christmas_bed.svg", "Poinsettia bed", BedHoney),
        piece("furniture/bed/pumpkin_patch_halloween_bed.svg", "Pumpkin patch bed", BedHoney),
        piece("furniture/bed/sunflower_harvest_bed.svg", "Sunflower harvest bed", BedHoney),
        piece("furniture/bed/sweetheart_rose_valentine_bed.svg", "Sweetheart rose bed", BedHoney),
        piece("furniture/door/festive_wreath_christmas_door.svg", "Festive wreath door", DoorHoney),
        piece("furniture/door/frosty_snowflake_winter_door.svg", "Frosty snowflake door", DoorHoney),
        piece("furniture/door/jack_o_lantern_halloween_door.svg", "Jack-o'-lantern door", DoorHoney),
        piece("furniture/door/lucky_red_lunar_new_year_door.svg", "Lucky red door", DoorHoney),
        piece("furniture/door/lucky_shamrock_st_patricks_door.svg", "Lucky shamrock door", DoorHoney),
        piece("furniture/door/maple_leaf_autumn_harvest_door.svg", "Maple leaf door", DoorHoney),
        piece("furniture/door/midnight_firework_new_year_door.svg", "Midnight firework door", DoorHoney),
        piece("furniture/door/painted_egg_easter_door.svg", "Painted egg door", DoorHoney),
        piece("furniture/door/seaside_starfish_beach_door.svg", "Seaside starfish door", DoorHoney),
        piece("furniture/door/sweetheart_valentine_door.svg", "Sweetheart door", DoorHoney),
        piece("furniture/light/acorn_cap_autumn_light.svg", "Acorn cap light", LightHoney),
        piece("furniture/light/clover_green_st_patricks_light.svg", "Clover green light", LightHoney),
        piece("furniture/light/coral_wave_beach_light.svg", "Coral wave light", LightHoney),
        piece("furniture/light/golden_confetti_new_year_light.svg", "Golden confetti light", LightHoney),
        piece("furniture/light/icicle_blue_winter_light.svg", "Icicle blue light", LightHoney),
        piece("furniture/light/love_heart_valentine_light.svg", "Love heart light", LightHoney),
        piece("furniture/light/polka_egg_easter_light.svg", "Polka egg light", LightHoney),
        piece("furniture/light/pumpkin_glow_halloween_light.svg", "Pumpkin glow light", LightHoney),
        piece("furniture/light/red_bauble_christmas_light.svg", "Red bauble light", LightHoney),
        piece("furniture/light/red_lantern_lunar_new_year_light.svg", "Red lantern light", LightHoney),
        piece("furniture/window/bat_wing_halloween_window.svg", "Bat wing window", WindowHoney),
        piece("furniture/window/falling_leaf_autumn_window.svg", "Falling leaf window", WindowHoney),
        piece("furniture/window/four_leaf_clover_st_patricks_window.svg", "Four-leaf clover window", WindowHoney),
        piece("furniture/window/frosted_snowflake_winter_window.svg", "Frosted snowflake window", WindowHoney),
        piece("furniture/window/golden_coin_lunar_new_year_window.svg", "Golden coin window", WindowHoney),
        piece("furniture/window/heart_frame_valentine_window.svg", "Heart frame window", WindowHoney),
        piece("furniture/window/holly_berry_christmas_window.svg", "Holly berry window", WindowHoney),
        piece("furniture/window/pastel_egg_easter_window.svg", "Pastel egg window", WindowHoney),
        piece("furniture/window/seashell_porthole_beach_window.svg", "Seashell porthole window", WindowHoney),
        piece("furniture/window/starry_midnight_new_year_window.svg", "Starry midnight window", WindowHoney),
    )

    private val wallpaper = listOf(
        piece("wallpaper/bat_and_moon_halloween_wallpaper.svg", "Bat and moon", WallpaperHoney, CosmeticKind.WALLPAPER),
        piece("wallpaper/candy_stripe_heart_valentine_wallpaper.svg", "Candy stripe heart", WallpaperHoney, CosmeticKind.WALLPAPER),
        piece("wallpaper/falling_leaves_autumn_wallpaper.svg", "Falling leaves", WallpaperHoney, CosmeticKind.WALLPAPER),
        piece("wallpaper/four_leaf_clover_st_patricks_wallpaper.svg", "Four-leaf clover", WallpaperHoney, CosmeticKind.WALLPAPER),
        piece("wallpaper/gentle_snowfall_winter_wallpaper.svg", "Gentle snowfall", WallpaperHoney, CosmeticKind.WALLPAPER),
        piece("wallpaper/holly_and_candy_cane_christmas_wallpaper.svg", "Holly and candy cane", WallpaperHoney, CosmeticKind.WALLPAPER),
        piece("wallpaper/midnight_firework_new_year_wallpaper.svg", "Midnight firework", WallpaperHoney, CosmeticKind.WALLPAPER),
        piece("wallpaper/red_lantern_lunar_new_year_wallpaper.svg", "Red lantern", WallpaperHoney, CosmeticKind.WALLPAPER),
        piece("wallpaper/seaside_wave_beach_wallpaper.svg", "Seaside wave", WallpaperHoney, CosmeticKind.WALLPAPER),
        piece("wallpaper/spring_egg_hunt_easter_wallpaper.svg", "Spring egg hunt", WallpaperHoney, CosmeticKind.WALLPAPER),
    )

    private val flooring = listOf(
        piece("flooring/gold_confetti_new_year_floor.svg", "Gold confetti", FloorHoney, CosmeticKind.FLOORING),
        piece("flooring/lucky_coin_lunar_new_year_floor.svg", "Lucky coin", FloorHoney, CosmeticKind.FLOORING),
        piece("flooring/maple_plank_autumn_harvest_floor.svg", "Maple plank", FloorHoney, CosmeticKind.FLOORING),
        piece("flooring/pastel_egg_hunt_easter_floor.svg", "Pastel egg hunt", FloorHoney, CosmeticKind.FLOORING),
        piece("flooring/pink_heart_valentine_floor.svg", "Pink heart", FloorHoney, CosmeticKind.FLOORING),
        piece("flooring/seashell_sand_beach_floor.svg", "Seashell sand", FloorHoney, CosmeticKind.FLOORING),
        piece("flooring/shamrock_meadow_st_patricks_floor.svg", "Shamrock meadow", FloorHoney, CosmeticKind.FLOORING),
        piece("flooring/snowflake_ice_winter_floor.svg", "Snowflake ice", FloorHoney, CosmeticKind.FLOORING),
        piece("flooring/spooky_purple_checker_halloween_floor.svg", "Spooky purple checker", FloorHoney, CosmeticKind.FLOORING),
        piece("flooring/tartan_plaid_christmas_floor.svg", "Tartan plaid", FloorHoney, CosmeticKind.FLOORING),
    )

    val starters: List<Cosmetic> = listOf(
        piece(FlowerBed, "Flower bed", 0, starter = true),
        piece(HiveDoor, "Hive door", 0, starter = true),
        piece(HiveWindow, "Hive window", 0, starter = true),
        piece(CeilingLight, "Ceiling light", 0, starter = true),
        piece(CreamWallpaper, "Cream", 0, CosmeticKind.WALLPAPER, starter = true),
        piece(HoneyFlooring, "Honey", 0, CosmeticKind.FLOORING, starter = true),
    )

    val all: List<Cosmetic> = furniture + wallpaper + flooring

    fun find(id: String?): Cosmetic? = (starters + all).firstOrNull { it.id == id }

    private fun piece(
        path: String,
        name: String,
        honeyCost: Int,
        kind: CosmeticKind = CosmeticKind.FURNITURE,
        starter: Boolean = false,
    ) = Cosmetic(path, name, kind, honeyCost, path, starter)
}
