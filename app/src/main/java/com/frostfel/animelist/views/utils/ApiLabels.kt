package com.frostfel.animelist.views.utils

import android.content.Context
import com.frostfel.animelist.R
import java.util.Locale

/**
 * Labels for the closed lists the API returns in English. The API value stays as it is wherever it
 * is stored or compared; only what is shown goes through here.
 */
object ApiLabels {
    val TYPES: Map<String, Int> = mapOf(
        "tv" to R.string.api_type_tv,
        "movie" to R.string.api_type_movie,
        "ova" to R.string.api_type_ova,
        "ona" to R.string.api_type_ona,
        "special" to R.string.api_type_special,
        "tv special" to R.string.api_type_tv_special,
        "music" to R.string.api_type_music,
        "cm" to R.string.api_type_cm,
        "pv" to R.string.api_type_pv,
        "manga" to R.string.api_type_manga,
        "light novel" to R.string.api_type_light_novel,
        "novel" to R.string.api_type_novel,
        "one-shot" to R.string.api_type_one_shot,
        "doujinshi" to R.string.api_type_doujinshi,
        "manhwa" to R.string.api_type_manhwa,
        "manhua" to R.string.api_type_manhua,
    )

    val STATUSES: Map<String, Int> = mapOf(
        "currently airing" to R.string.api_status_currently_airing,
        "finished airing" to R.string.api_status_finished_airing,
        "not yet aired" to R.string.api_status_not_yet_aired,
    )

    val SEASONS: Map<String, Int> = mapOf(
        "winter" to R.string.api_season_winter,
        "spring" to R.string.api_season_spring,
        "summer" to R.string.api_season_summer,
        "fall" to R.string.api_season_fall,
    )

    val SOURCES: Map<String, Int> = mapOf(
        "original" to R.string.api_source_original,
        "manga" to R.string.api_source_manga,
        "4-koma manga" to R.string.api_source_4_koma_manga,
        "web manga" to R.string.api_source_web_manga,
        "digital manga" to R.string.api_source_digital_manga,
        "novel" to R.string.api_source_novel,
        "light novel" to R.string.api_source_light_novel,
        "web novel" to R.string.api_source_web_novel,
        "visual novel" to R.string.api_source_visual_novel,
        "game" to R.string.api_source_game,
        "card game" to R.string.api_source_card_game,
        "book" to R.string.api_source_book,
        "picture book" to R.string.api_source_picture_book,
        "radio" to R.string.api_source_radio,
        "music" to R.string.api_source_music,
        "mixed media" to R.string.api_source_mixed_media,
        "other" to R.string.api_source_other,
        "unknown" to R.string.api_source_unknown,
    )

    val RATINGS: Map<String, Int> = mapOf(
        "g - all ages" to R.string.api_rating_g,
        "pg - children" to R.string.api_rating_pg,
        "pg-13 - teens 13 or older" to R.string.api_rating_pg_13,
        "r - 17+ (violence & profanity)" to R.string.api_rating_r,
        "r+ - mild nudity" to R.string.api_rating_r_plus,
        "rx - hentai" to R.string.api_rating_rx,
    )

    val RELATIONS: Map<String, Int> = mapOf(
        "prequel" to R.string.api_relation_prequel,
        "sequel" to R.string.api_relation_sequel,
        "parent story" to R.string.api_relation_parent_story,
        "full story" to R.string.api_relation_full_story,
        "side story" to R.string.api_relation_side_story,
        "summary" to R.string.api_relation_summary,
        "alternative version" to R.string.api_relation_alternative_version,
        "alternative setting" to R.string.api_relation_alternative_setting,
        "spin-off" to R.string.api_relation_spin_off,
        "character" to R.string.api_relation_character,
        "adaptation" to R.string.api_relation_adaptation,
        "other" to R.string.api_relation_other,
    )

    val TAGS: Map<String, Int> = mapOf(
        "action" to R.string.api_tag_action,
        "adventure" to R.string.api_tag_adventure,
        "avant garde" to R.string.api_tag_avant_garde,
        "award winning" to R.string.api_tag_award_winning,
        "boys love" to R.string.api_tag_boys_love,
        "comedy" to R.string.api_tag_comedy,
        "drama" to R.string.api_tag_drama,
        "fantasy" to R.string.api_tag_fantasy,
        "girls love" to R.string.api_tag_girls_love,
        "gourmet" to R.string.api_tag_gourmet,
        "horror" to R.string.api_tag_horror,
        "mystery" to R.string.api_tag_mystery,
        "romance" to R.string.api_tag_romance,
        "sci-fi" to R.string.api_tag_sci_fi,
        "slice of life" to R.string.api_tag_slice_of_life,
        "sports" to R.string.api_tag_sports,
        "supernatural" to R.string.api_tag_supernatural,
        "suspense" to R.string.api_tag_suspense,
        "ecchi" to R.string.api_tag_ecchi,
        "erotica" to R.string.api_tag_erotica,
        "hentai" to R.string.api_tag_hentai,
        "adult cast" to R.string.api_tag_adult_cast,
        "anthropomorphic" to R.string.api_tag_anthropomorphic,
        "cgdct" to R.string.api_tag_cgdct,
        "childcare" to R.string.api_tag_childcare,
        "combat sports" to R.string.api_tag_combat_sports,
        "crossdressing" to R.string.api_tag_crossdressing,
        "delinquents" to R.string.api_tag_delinquents,
        "detective" to R.string.api_tag_detective,
        "educational" to R.string.api_tag_educational,
        "gag humor" to R.string.api_tag_gag_humor,
        "gore" to R.string.api_tag_gore,
        "harem" to R.string.api_tag_harem,
        "high stakes game" to R.string.api_tag_high_stakes_game,
        "historical" to R.string.api_tag_historical,
        "idols (female)" to R.string.api_tag_idols_female,
        "idols (male)" to R.string.api_tag_idols_male,
        "isekai" to R.string.api_tag_isekai,
        "iyashikei" to R.string.api_tag_iyashikei,
        "love polygon" to R.string.api_tag_love_polygon,
        "love status quo" to R.string.api_tag_love_status_quo,
        "magical sex shift" to R.string.api_tag_magical_sex_shift,
        "mahou shoujo" to R.string.api_tag_mahou_shoujo,
        "martial arts" to R.string.api_tag_martial_arts,
        "mecha" to R.string.api_tag_mecha,
        "medical" to R.string.api_tag_medical,
        "military" to R.string.api_tag_military,
        "music" to R.string.api_tag_music,
        "mythology" to R.string.api_tag_mythology,
        "organized crime" to R.string.api_tag_organized_crime,
        "otaku culture" to R.string.api_tag_otaku_culture,
        "parody" to R.string.api_tag_parody,
        "performing arts" to R.string.api_tag_performing_arts,
        "pets" to R.string.api_tag_pets,
        "psychological" to R.string.api_tag_psychological,
        "racing" to R.string.api_tag_racing,
        "reincarnation" to R.string.api_tag_reincarnation,
        "reverse harem" to R.string.api_tag_reverse_harem,
        "samurai" to R.string.api_tag_samurai,
        "school" to R.string.api_tag_school,
        "showbiz" to R.string.api_tag_showbiz,
        "space" to R.string.api_tag_space,
        "strategy game" to R.string.api_tag_strategy_game,
        "super power" to R.string.api_tag_super_power,
        "survival" to R.string.api_tag_survival,
        "team sports" to R.string.api_tag_team_sports,
        "time travel" to R.string.api_tag_time_travel,
        "urban fantasy" to R.string.api_tag_urban_fantasy,
        "vampire" to R.string.api_tag_vampire,
        "video game" to R.string.api_tag_video_game,
        "villainess" to R.string.api_tag_villainess,
        "visual arts" to R.string.api_tag_visual_arts,
        "workplace" to R.string.api_tag_workplace,
        "josei" to R.string.api_tag_josei,
        "kids" to R.string.api_tag_kids,
        "seinen" to R.string.api_tag_seinen,
        "shoujo" to R.string.api_tag_shoujo,
        "shounen" to R.string.api_tag_shounen,
    )
}

/** The label for [value], or [value] itself when the API adds one we do not know. */
fun Context.apiLabel(labels: Map<String, Int>, value: String): String =
    labels[value.trim().lowercase(Locale.ROOT)]?.let(::getString) ?: value
