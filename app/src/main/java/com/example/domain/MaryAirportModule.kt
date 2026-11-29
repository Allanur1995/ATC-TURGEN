package com.example.domain

data class MaryRunwaySpec(
    val designator: String,
    val lengthMeters: Int,
    val widthMeters: Int,
    val surfaceTk: String,
    val approachTypeTk: String,
    val ilsFreqMhz: String?,
    val trueHeadingDeg: Int,
    val patternDirectionTk: String,
    val patternAltitudeFt: Int
)

data class MaryTrafficPatternInfo(
    val id: String,
    val titleTk: String,
    val runwayPair: String,
    val circuitSideTk: String,
    val patternAltitudeMslFt: Int,
    val patternAltitudeAglFt: Int,
    val maxSpeedKt: Int,
    val entryFix: String,
    val notesTk: String
)

data class MaryAirportScenario(
    val id: String,
    val titleTk: String,
    val runwayConfigLabel: String,
    val trafficPatternLabel: String,
    val difficultyTk: String,
    val briefingTk: String,
    val choices: List<ScenarioChoice>
)

object MaryAirportCatalog {
    const val AIRPORT_TITLE = "Mary Halkara Howa Menzili (UTAM / UMAM)"
    const val ELEVATION_FT = 728
    const val ELEVATION_M = 222
    const val TOWER_FREQ = "122.200 MHz"
    const val APPROACH_FREQ = "124.000 MHz"
    const val METEO_FREQ = "128.300 MHz"

    val runwaysSouthOps = listOf(
        MaryRunwaySpec(
            designator = "RWY 17R",
            lengthMeters = 3800,
            widthMeters = 45,
            surfaceTk = "Asfalt-beton (PCN 65)",
            approachTypeTk = "ILS CAT I / VOR-DME",
            ilsFreqMhz = "109.70 MHz",
            trueHeadingDeg = 170,
            patternDirectionTk = "Çep aýlaw (Left-Hand Circuit — Günbatar tarap)",
            patternAltitudeFt = 2400
        ),
        MaryRunwaySpec(
            designator = "RWY 17L",
            lengthMeters = 2800,
            widthMeters = 45,
            surfaceTk = "Beton",
            approachTypeTk = "Visual / NDB",
            ilsFreqMhz = null,
            trueHeadingDeg = 170,
            patternDirectionTk = "Sag aýlaw (Right-Hand Circuit — Gündogar tarap)",
            patternAltitudeFt = 2400
        )
    )

    val runwaysNorthOps = listOf(
        MaryRunwaySpec(
            designator = "RWY 35L",
            lengthMeters = 3800,
            widthMeters = 45,
            surfaceTk = "Asfalt-beton (PCN 65)",
            approachTypeTk = "VOR-DME / RNAV",
            ilsFreqMhz = null,
            trueHeadingDeg = 350,
            patternDirectionTk = "Çep aýlaw (Left-Hand Circuit — Günbatar tarap)",
            patternAltitudeFt = 2400
        ),
        MaryRunwaySpec(
            designator = "RWY 35R",
            lengthMeters = 2800,
            widthMeters = 45,
            surfaceTk = "Beton",
            approachTypeTk = "Visual / Circuit",
            ilsFreqMhz = null,
            trueHeadingDeg = 350,
            patternDirectionTk = "Sag aýlaw (Right-Hand Circuit — Gündogar tarap)",
            patternAltitudeFt = 2400
        )
    )

    val trafficPatterns = listOf(
        MaryTrafficPatternInfo(
            id = "pat_17r_left",
            titleTk = "RWY 17R Esasy Çep Aýlaw (Left Circuit)",
            runwayPair = "RWY 17R / 35L",
            circuitSideTk = "Günbatar tarapda (Left-hand 17R / Right-hand 35L)",
            patternAltitudeMslFt = 2400,
            patternAltitudeAglFt = 1672,
            maxSpeedKt = 180,
            entryFix = "MURGAB -> Downwind 17R",
            notesTk = "Agyr (Heavy) we Orta (Medium) ýolagçy uçarlary üçin niýetlenen. Parallel 17L akymy bilen kesişmezlik üçin diňe günbatar tarapdan aýlanýar."
        ),
        MaryTrafficPatternInfo(
            id = "pat_17l_right",
            titleTk = "RWY 17L Gündogar Okuw Aýlawy (Right Circuit)",
            runwayPair = "RWY 17L / 35R",
            circuitSideTk = "Gündogar tarapda (Right-hand 17L / Left-hand 35R)",
            patternAltitudeMslFt = 1900,
            patternAltitudeAglFt = 1172,
            maxSpeedKt = 150,
            entryFix = "BAIRAM -> Base 17L",
            notesTk = "Ýeňil we okuw uçarlary (Touch-and-Go) üçin ulanylýar. 17R IFR akymyndan 500 ft pesde we gündogar tarapda aýrylýar."
        ),
        MaryTrafficPatternInfo(
            id = "pat_star_murgab",
            titleTk = "MURGAB1A / TEJEN2A STAR Gonuş Koridory",
            runwayPair = "RWY 17R ILS",
            circuitSideTk = "Demirgazyk-Günbatar giriş (IAF MURGAB 4000 ft)",
            patternAltitudeMslFt = 3000,
            patternAltitudeAglFt = 2272,
            maxSpeedKt = 220,
            entryFix = "TEJEN -> MURGAB -> OM 17R",
            notesTk = "Aşgabat (UTAA) tarapyndan gelýän reýsler MURGAB nokadyndan 3,000 ft QNH belentlikde 17R ILS lokalaýzerine geçirilýär."
        )
    )

    val scenarios: List<MaryAirportScenario> = listOf(
        MaryAirportScenario(
            id = "mary_rwy_shift",
            titleTk = "1. Zolak Konfigurasiýasyny Çalyşmak (17R/17L → 35L/35R)",
            runwayConfigLabel = "RWY 17R/17L -> 35L/35R",
            trafficPatternLabel = "Şemal 350° / 22 KT",
            difficultyTk = "Orta",
            briefingTk = "Mary howa menzilinde (UTAM/UMAM) şemal 160° 8 kt-dan birden 350° 22 kt öwüsgünli (G30KT) ugra öwrüldi. TKM201 MURGAB nokadyndan 17R üçin gelýär, UZB314 bolsa TWY A-da 17R-e rulirleýär. Dispetçer näme etmeli?",
            choices = listOf(
                ScenarioChoice(
                    labelTk = "Işjeň zolaklary RWY 35L/35R görnüşine geçirip, UZB314-i TWY C arkaly 35L-e ugrukdyrmaly we TKM201-e YOLOTEN üstünden 35L aýlawyny bermeli",
                    phraseologyExample = "All stations UTAM, runway in use changed to 35 Left and 35 Right, wind 350 degrees 22 knots. TKM201 expect VOR approach 35 Left via YOLOTEN.",
                    isOptimal = true,
                    feedbackTk = "Dogry! 22 kt arka şemalda (tailwind) 17R-e gonmak gadagandyr. Şemal 350° bolanda derrew RWY 35L/35R konfigurasiýasyna geçilýär."
                ),
                ScenarioChoice(
                    labelTk = "TKM201-e 22 kt arka şemal bilen hem RWY 17R gonuşy dowam etdirmeli",
                    phraseologyExample = "TKM201 continue ILS 17R, wind 350 degrees 22 knots.",
                    isOptimal = false,
                    feedbackTk = "Howply! Köp uçarlaryň rugsat berilýän iň ýokary arka şemal çägi 10-15 kt bolýar; 22 kt arka şemal zolakdan çykmak howpuny döredýär."
                ),
                ScenarioChoice(
                    labelTk = "Diňe ATIS ýazgysyny üýtgedip, uçaryň özünden zolak saýlamagyny soramaly",
                    phraseologyExample = "TKM201 report runway preference.",
                    isOptimal = false,
                    feedbackTk = "Nädogry! Aktiv zolagy kesgitlemek we ähli ýer/howa akymyny sazlamak Mary Tower dispetçeriniň jogapkärçiligidir."
                )
            )
        ),
        MaryAirportScenario(
            id = "mary_parallel_circuit",
            titleTk = "2. Parallel Aýlaw: RWY 17R ILS we RWY 17L Okuw Uçary",
            runwayConfigLabel = "RWY 17R + RWY 17L",
            trafficPatternLabel = "Left 17R (2400 ft) / Right 17L (1900 ft)",
            difficultyTk = "Çylşyrymly",
            briefingTk = "THY462 (A321) RWY 17R ILS finalda 4 NM aralykda gelýär. Şol wagt okuw uçary TRN04 RWY 17L sag aýlawynyň (Right-hand Downwind, 1900 ft) ahyrynda we ýalňyşlyk bilen 17R finalyna tarap öwrülip başlady!",
            choices = listOf(
                ScenarioChoice(
                    labelTk = "TRN04-e derrew gündogara (çep tarapa) 17L ugruna gaýtmagy we 1,900 ft-den ýokary çykmazlygy, THY462-ä bolsa Go-Around taýýarlygyny bermeli",
                    phraseologyExample = "TRN04 turn left heading 120 immediately, stay east of Runway 17 Left, maintain 1900 feet! THY462 caution traffic diverging east, standby go around.",
                    isOptimal = true,
                    feedbackTk = "Ajaýyp! Parallel zolaklaryň arasynda kesişme (breakout) bolanda, howa gämisini merkez çyzygyndan daşlaşdyryp (17L gündogar tarapa), zerur bolsa Go-Around berilýär."
                ),
                ScenarioChoice(
                    labelTk = "TRN04-e 2,500 ft çykyp THY462-niň üstünden geçmegi buýurmaly",
                    phraseologyExample = "TRN04 climb 2500 feet cross final.",
                    isOptimal = false,
                    feedbackTk = "Howply! Finaldaky uçaryň öňünden kesip geçmek TCAS RA we çaknyşma howpuny döredýär."
                )
            )
        ),
        MaryAirportScenario(
            id = "mary_taxi_crossing",
            titleTk = "3. Perrondan RWY 17R Çykyşda RWY 17L Zolak Kesmesi",
            runwayConfigLabel = "TWY B -> Cross 17L -> Hold 17R",
            trafficPatternLabel = "Ýer (Ground) we Diň (Tower)",
            difficultyTk = "Başlangyç",
            briefingTk = "Mary esasy perronyndan uçuşa çykýan B77W (TKM705) RWY 17R başyna barmak üçin TWY B boýunça parallel RWY 17L zolagyny kesip geçmeli. Şol wagt AN24 RWY 17L-de gonuşa gelýär (2 NM final).",
            choices = listOf(
                ScenarioChoice(
                    labelTk = "TKM705-e RWY 17L-iň öňünde saklanmagy (Hold short of Runway 17 Left) buýrup, AN24 gonandan soň kesip geçmäge rugsat bermeli",
                    phraseologyExample = "TKM705 taxi via Bravo, hold short of Runway 17 Left, landing traffic on 17 Left.",
                    isOptimal = true,
                    feedbackTk = "Dogry! Işjeň zolagy (RWY 17L) hiç haçan rugsatsyz we finalda uçar barka kesip geçmek bolmaz."
                ),
                ScenarioChoice(
                    labelTk = "B77W uly bolany üçin derrew 17L-i kesip geçmegi buýurmaly",
                    phraseologyExample = "TKM705 expedite crossing 17 Left.",
                    isOptimal = false,
                    feedbackTk = "Nädogry! B77W agyr uçaryň zolagy kesip geçmegi wagt alýar we AN24 bilen runway incursion döredýär."
                )
            )
        ),
        MaryAirportScenario(
            id = "mary_murgab_star",
            titleTk = "4. MURGAB STAR: Aşgabatdan Gelýän Iki Reýsiň Yzygiderliligi",
            runwayConfigLabel = "RWY 17R ILS",
            trafficPatternLabel = "MURGAB -> OM 17R (5 NM Araçäk)",
            difficultyTk = "Orta",
            briefingTk = "UTAA tarapyndan MURGAB nokadyna iki uçar bir wagtda ýakynlaşýar: öňde TKM201 (B738, 6,000 ft, 240 kt), yzda 4 NM aralykda UAE318 (B77L Heavy, 6,000 ft, 270 kt). Iki uçar hem 17R-e gonmaly.",
            choices = listOf(
                ScenarioChoice(
                    labelTk = "UAE318-i 7,000 ft-da saklap tizligini 210 kt-a düşürmeli we B738 öňde bolany üçin azyndan 5-6 NM araçäk döretmeli",
                    phraseologyExample = "UAE318 maintain 7000 feet, reduce speed 210 knots for sequence, number 2 following B738.",
                    isOptimal = true,
                    feedbackTk = "Dogry! Tizligi deňeşdirip, vertikal 1,000 ft we horizontal ≥5 NM araçäk bilen ikisi hem howpsuz 17R ILS-e girizilýär."
                ),
                ScenarioChoice(
                    labelTk = "Iki uçary hem şol bir 4,000 ft-a düşürip, kim çalt bolsa şony öňe goýmaly",
                    phraseologyExample = "Both traffic descend 4000 feet, best speed.",
                    isOptimal = false,
                    feedbackTk = "Howply! Şol bir belentlikde yzdaky çalt uçar öňdäki uçara ýetip araçägi bozýar."
                )
            )
        ),
        MaryAirportScenario(
            id = "mary_dust_cat1",
            titleTk = "5. Garagum Tozanly Howada RVR 850m (Diňe RWY 17R ILS)",
            runwayConfigLabel = "RWY 17R CAT I (17L Ýapyk)",
            trafficPatternLabel = "MURGAB Hold / ILS 17R",
            difficultyTk = "Ýokary",
            briefingTk = "Garagumdan güýçli tozanly şemal (BLDU) gelip, Mary howa menzilinde RVR 850 metr boldy. RWY 17L diňe Visual/NDB zolakdyr, RWY 17R bolsa ILS CAT I (min RVR 550m) enjamlydyr. TKM108 RWY 17L üçin gelýär.",
            choices = listOf(
                ScenarioChoice(
                    labelTk = "RWY 17L-iň wagtlaýyn ýapykdygyny habar berip, TKM108-i RWY 17R ILS gonuşuna geçirmeli we RVR maglumatyny bermeli",
                    phraseologyExample = "TKM108, Runway 17 Left closed due to low visibility, expect ILS approach Runway 17 Right, RVR 850 meters.",
                    isOptimal = true,
                    feedbackTk = "Dogry! Tozanly pes görünüş şertlerinde Visual zolak ýapylýar we ähli uçarlar ILS CAT I enjamly RWY 17R-e gönükdirilýär."
                ),
                ScenarioChoice(
                    labelTk = "Pilotdan 17L zolagyny göz bilen tapmaga synanyşmagyny soramaly",
                    phraseologyExample = "TKM108 report runway 17 Left in sight.",
                    isOptimal = false,
                    feedbackTk = "Nädogry! RVR 850m şertlerinde visual gonuş howpsuzlyk kadalaryna garşydyr."
                )
            )
        )
    )
}
