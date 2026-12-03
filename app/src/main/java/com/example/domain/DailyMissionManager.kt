package com.example.domain

data class DailyMission(
    val id: String,
    val titleTk: String,
    val descriptionTk: String,
    val targetCount: Int,
    val rewardXp: Int,
    val moduleType: String // "PHRASEOLOGY", "EMERGENCY", "RADAR"
)

object DailyMissionManager {
    val missions: List<DailyMission> = listOf(
        DailyMission(
            id = "mission_phrase_3",
            titleTk = "Radio Sapak Ussady",
            descriptionTk = "3 sany ICAO radigepleşik ýa-da sesli sapagyny tamamlaň.",
            targetCount = 3,
            rewardXp = 150,
            moduleType = "PHRASEOLOGY"
        ),
        DailyMission(
            id = "mission_emergency_2",
            titleTk = "Adatdan Daşary Ýagdaý Gözegçisi",
            descriptionTk = "2 sany tötänleýin gyssagly ýagdaý (Emergency) soragyny çözüň.",
            targetCount = 2,
            rewardXp = 200,
            moduleType = "EMERGENCY"
        ),
        DailyMission(
            id = "mission_radar_land",
            titleTk = "Mary Tower Gonuş Reýsi",
            descriptionTk = "Radar simulyatorynda 3 uçary howpsuz gonduryň.",
            targetCount = 3,
            rewardXp = 250,
            moduleType = "RADAR"
        )
    )
}
