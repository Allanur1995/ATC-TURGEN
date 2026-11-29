package com.example.domain

enum class WakeCategory(val code: String, val labelTk: String) {
    LIGHT("L", "Ýeňil (Light)"),
    MEDIUM("M", "Orta (Medium)"),
    HEAVY("H", "Agyr (Heavy)")
}

data class AircraftTarget(
    val id: String,
    val callsign: String,
    val aircraftType: String,
    val wakeCategory: WakeCategory,
    val xNm: Float,
    val yNm: Float,
    val headingDeg: Float,
    val targetHeadingDeg: Float,
    val altitudeFt: Int,
    val targetAltitudeFt: Int,
    val speedKt: Int,
    val targetSpeedKt: Int,
    val isEmergency: Boolean = false,
    val clearedApproach: Boolean = false,
    val isLanded: Boolean = false,
    val squawk: String = "4120",
    val trail: List<Pair<Float, Float>> = emptyList()
)

data class RadarWaypoint(
    val name: String,
    val xNm: Float,
    val yNm: Float
)

data class ConflictPair(
    val firstId: String,
    val secondId: String,
    val distanceNm: Float,
    val verticalSepFt: Int
)

data class RadioLogEntry(
    val id: String,
    val sender: String,
    val message: String,
    val isAlert: Boolean = false
)

data class RadarScenarioConfig(
    val id: String,
    val titleTk: String,
    val subtitleTk: String,
    val difficultyLabel: String,
    val airportIcao: String,
    val fieldElevationFt: Int,
    val runwayLabel: String,
    val secondaryRunwayLabel: String,
    val runwayHeadingDeg: Int,
    val windLabel: String,
    val towerFreq: String,
    val targetLandings: Int,
    val initialAircraft: List<AircraftTarget>
)

object RadarScenarios {
    // Mary International Airport (UTAM) regional navigation fixes
    val waypoints = listOf(
        RadarWaypoint("MURGAB", -12f, -15f),
        RadarWaypoint("BAIRAM", 15f, -9f),
        RadarWaypoint("YOLOTEN", 10f, 17f),
        RadarWaypoint("SARAGT", -17f, 14f),
        RadarWaypoint("TEJEN", -21f, -3f)
    )

    val all: List<RadarScenarioConfig> = listOf(
        RadarScenarioConfig(
            id = "utam_basic_17r",
            titleTk = "1. Başlangyç: Mary (UTAM) RWY 17R Gonuş",
            subtitleTk = "3 uçary Mary Howa Menziliniň RWY 17R (kurs 170°, 3800 m) zolagyna 3000 ft belentlikde gönükdiriň.",
            difficultyLabel = "Başlangyç",
            airportIcao = "UTAM",
            fieldElevationFt = 728,
            runwayLabel = "RWY 17R",
            secondaryRunwayLabel = "RWY 17L",
            runwayHeadingDeg = 170,
            windLabel = "170° / 09 KT",
            towerFreq = "122.200 MHz",
            targetLandings = 3,
            initialAircraft = listOf(
                AircraftTarget(
                    id = "ac_1",
                    callsign = "TKM201",
                    aircraftType = "B738",
                    wakeCategory = WakeCategory.MEDIUM,
                    xNm = -14f,
                    yNm = -16f,
                    headingDeg = 135f,
                    targetHeadingDeg = 135f,
                    altitudeFt = 6000,
                    targetAltitudeFt = 6000,
                    speedKt = 230,
                    targetSpeedKt = 230,
                    squawk = "4102"
                ),
                AircraftTarget(
                    id = "ac_2",
                    callsign = "THY462",
                    aircraftType = "A321",
                    wakeCategory = WakeCategory.MEDIUM,
                    xNm = 13f,
                    yNm = -12f,
                    headingDeg = 225f,
                    targetHeadingDeg = 225f,
                    altitudeFt = 8000,
                    targetAltitudeFt = 8000,
                    speedKt = 240,
                    targetSpeedKt = 240,
                    squawk = "4215"
                ),
                AircraftTarget(
                    id = "ac_3",
                    callsign = "UZB314",
                    aircraftType = "A320",
                    wakeCategory = WakeCategory.MEDIUM,
                    xNm = 11f,
                    yNm = 16f,
                    headingDeg = 325f,
                    targetHeadingDeg = 325f,
                    altitudeFt = 9000,
                    targetAltitudeFt = 9000,
                    speedKt = 250,
                    targetSpeedKt = 250,
                    squawk = "4331"
                )
            )
        ),
        RadarScenarioConfig(
            id = "utam_parallel_sep",
            titleTk = "2. Orta: Mary Parallel 17R/17L we Araçäk",
            subtitleTk = "MURGAB we BAIRAM nokatlaryndan gelýän uçarlary 5 NM / 1000 ft araçäk bilen aýryň.",
            difficultyLabel = "Orta",
            airportIcao = "UTAM",
            fieldElevationFt = 728,
            runwayLabel = "RWY 17R",
            secondaryRunwayLabel = "RWY 17L",
            runwayHeadingDeg = 170,
            windLabel = "150° / 16 KT",
            towerFreq = "124.000 MHz",
            targetLandings = 4,
            initialAircraft = listOf(
                AircraftTarget(
                    id = "ac_4",
                    callsign = "TKM705",
                    aircraftType = "B77W",
                    wakeCategory = WakeCategory.HEAVY,
                    xNm = -19f,
                    yNm = -6f,
                    headingDeg = 95f,
                    targetHeadingDeg = 95f,
                    altitudeFt = 7000,
                    targetAltitudeFt = 7000,
                    speedKt = 260,
                    targetSpeedKt = 260,
                    squawk = "5104"
                ),
                AircraftTarget(
                    id = "ac_5",
                    callsign = "UAE318",
                    aircraftType = "B77L",
                    wakeCategory = WakeCategory.HEAVY,
                    xNm = 15f,
                    yNm = -5f,
                    headingDeg = 270f,
                    targetHeadingDeg = 270f,
                    altitudeFt = 7000,
                    targetAltitudeFt = 7000,
                    speedKt = 260,
                    targetSpeedKt = 260,
                    squawk = "5118"
                ),
                AircraftTarget(
                    id = "ac_6",
                    callsign = "LH744",
                    aircraftType = "A359",
                    wakeCategory = WakeCategory.HEAVY,
                    xNm = -8f,
                    yNm = -20f,
                    headingDeg = 170f,
                    targetHeadingDeg = 170f,
                    altitudeFt = 8000,
                    targetAltitudeFt = 8000,
                    speedKt = 240,
                    targetSpeedKt = 240,
                    squawk = "5201"
                ),
                AircraftTarget(
                    id = "ac_7",
                    callsign = "AZQ88",
                    aircraftType = "E190",
                    wakeCategory = WakeCategory.MEDIUM,
                    xNm = -16f,
                    yNm = 15f,
                    headingDeg = 40f,
                    targetHeadingDeg = 40f,
                    altitudeFt = 5000,
                    targetAltitudeFt = 5000,
                    speedKt = 210,
                    targetSpeedKt = 210,
                    squawk = "5240"
                )
            )
        ),
        RadarScenarioConfig(
            id = "utam_emergency_17r",
            titleTk = "3. Çylşyrymly: UTAM MAYDAY (7700)",
            subtitleTk = "TKM509 (Squawk 7700) uçaryna Mary RWY 17R zolagyna ileri tutulýan gonuş beriň.",
            difficultyLabel = "Çylşyrymly",
            airportIcao = "UTAM",
            fieldElevationFt = 728,
            runwayLabel = "RWY 17R",
            secondaryRunwayLabel = "RWY 17L",
            runwayHeadingDeg = 170,
            windLabel = "160° / 19G29 KT",
            towerFreq = "122.200 MHz",
            targetLandings = 4,
            initialAircraft = listOf(
                AircraftTarget(
                    id = "ac_8",
                    callsign = "TKM509",
                    aircraftType = "B738",
                    wakeCategory = WakeCategory.MEDIUM,
                    xNm = -16f,
                    yNm = -14f,
                    headingDeg = 155f,
                    targetHeadingDeg = 155f,
                    altitudeFt = 5000,
                    targetAltitudeFt = 5000,
                    speedKt = 220,
                    targetSpeedKt = 220,
                    isEmergency = true,
                    squawk = "7700"
                ),
                AircraftTarget(
                    id = "ac_9",
                    callsign = "FDB814",
                    aircraftType = "B738",
                    wakeCategory = WakeCategory.MEDIUM,
                    xNm = -4f,
                    yNm = -12f,
                    headingDeg = 170f,
                    targetHeadingDeg = 170f,
                    altitudeFt = 4000,
                    targetAltitudeFt = 4000,
                    speedKt = 200,
                    targetSpeedKt = 200,
                    squawk = "4412"
                ),
                AircraftTarget(
                    id = "ac_10",
                    callsign = "KZR902",
                    aircraftType = "A321",
                    wakeCategory = WakeCategory.MEDIUM,
                    xNm = 14f,
                    yNm = -8f,
                    headingDeg = 250f,
                    targetHeadingDeg = 250f,
                    altitudeFt = 7000,
                    targetAltitudeFt = 7000,
                    speedKt = 240,
                    targetSpeedKt = 240,
                    squawk = "4438"
                ),
                AircraftTarget(
                    id = "ac_11",
                    callsign = "QTR402",
                    aircraftType = "B789",
                    wakeCategory = WakeCategory.HEAVY,
                    xNm = 12f,
                    yNm = 14f,
                    headingDeg = 315f,
                    targetHeadingDeg = 315f,
                    altitudeFt = 9000,
                    targetAltitudeFt = 9000,
                    speedKt = 250,
                    targetSpeedKt = 250,
                    squawk = "4490"
                )
            )
        )
    )
}
