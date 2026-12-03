package com.example.domain

import com.example.data.TraineeProfile

data class AtcBadge(
    val id: String,
    val titleTk: String,
    val descriptionTk: String,
    val iconEmoji: String,
    val colorHex: Long,
    val isUnlocked: (TraineeProfile) -> Boolean
)

object BadgeManager {
    val allBadges: List<AtcBadge> = listOf(
        AtcBadge(
            id = "badge_master_controller",
            titleTk = "Baş Dispetçer (Master Controller)",
            descriptionTk = "Radar simulyatorynda 500 ýa-da ondan ýokary bal gazanyň.",
            iconEmoji = "🎯",
            colorHex = 0xFF00E5A3,
            isUnlocked = { profile -> profile.radarBestScore >= 500L }
        ),
        AtcBadge(
            id = "badge_emergency_pro",
            titleTk = "Gyssagly Ýagdaý Ussady (Emergency Pro)",
            descriptionTk = "Azyndan 3 sany gyssagly ýagdaý ýa-da taktiki ssenariýany üstünlikli tamamlaň.",
            iconEmoji = "🚨",
            colorHex = 0xFFEF4444,
            isUnlocked = { profile -> profile.scenariosCompleted.size >= 3 }
        ),
        AtcBadge(
            id = "badge_phrase_ace",
            titleTk = "Radio Hünärmeni (Phraseology Ace)",
            descriptionTk = "ICAO radigepleşik sapaklarynda 90% ýa-da ondan ýokary takyklyga ýetiň.",
            iconEmoji = "🎙️",
            colorHex = 0xFF38BDF8,
            isUnlocked = { profile ->
                profile.phraseologyAttempts >= 3L &&
                    (profile.phraseologyCorrect * 100L / profile.phraseologyAttempts) >= 90L
            }
        ),
        AtcBadge(
            id = "badge_night_watch",
            titleTk = "Gije Gözegçisi (Night Watch)",
            descriptionTk = "Simulýasiýa ulgamynda jemi 15 minuttan (900 sekunt) gowrak wagt geçiriň.",
            iconEmoji = "🌙",
            colorHex = 0xFFF59E0B,
            isUnlocked = { profile -> profile.totalSimulationSeconds >= 900L }
        ),
        AtcBadge(
            id = "badge_utam_pioneer",
            titleTk = "Mary Pioneri (UTAM Pioneer)",
            descriptionTk = "Mary Halkara Howa Menzili (UTAM/UMAM) modulyny we zolak barlaglaryny öwreniň.",
            iconEmoji = "✈️",
            colorHex = 0xFF10B981,
            isUnlocked = { profile -> profile.totalLandedAircraft >= 2L || profile.scenariosCompleted.size >= 2 }
        )
    )
}
