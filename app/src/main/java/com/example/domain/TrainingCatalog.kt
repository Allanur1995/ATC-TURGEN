package com.example.domain

data class ReadbackDrill(
    val id: String,
    val controllerCall: String,
    val pilotReadback: String,
    val isCorrect: Boolean,
    val errorCategoryTk: String,
    val explanationTk: String
)

data class PhraseBuilderDrill(
    val id: String,
    val situationTk: String,
    val expectedPhrase: String,
    val correctTokens: List<String>,
    val distractorTokens: List<String>,
    val explanationTk: String
)

data class ScenarioChoice(
    val labelTk: String,
    val phraseologyExample: String,
    val isOptimal: Boolean,
    val feedbackTk: String
)

data class TacticalScenario(
    val id: String,
    val titleTk: String,
    val categoryTk: String,
    val difficultyTk: String,
    val briefingTk: String,
    val diagramType: String,
    val choices: List<ScenarioChoice>
)

data class MetarTokenInfo(
    val token: String,
    val titleTk: String,
    val detailTk: String
)

data class MetarSample(
    val id: String,
    val stationTitle: String,
    val rawMetar: String,
    val tokens: List<MetarTokenInfo>
)

data class LightGunSignal(
    val id: String,
    val signalNameTk: String,
    val colorCodeHex: Long,
    val isFlashing: Boolean,
    val groundMeaningTk: String,
    val airMeaningTk: String
)

object TrainingCatalog {
    val readbackDrills: List<ReadbackDrill> = listOf(
        ReadbackDrill(
            id = "rb_1",
            controllerCall = "TKM201, climb and maintain Flight Level 180.",
            pilotReadback = "Climbing Flight Level 160, TKM201.",
            isCorrect = false,
            errorCategoryTk = "Belentlik ýalňyşy (Level Bust)",
            explanationTk = "Mary Approach FL180 berdi, ýöne pilot FL160 diýip gaýtalady. Belentlik gaýtalanmasy hökman düzedilmelidir!"
        ),
        ReadbackDrill(
            id = "rb_2",
            controllerCall = "THY462, hold short of Runway 17 Right.",
            pilotReadback = "Crossing Runway 17 Right, THY462.",
            isCorrect = false,
            errorCategoryTk = "Zolaga rugsatsyz giriş (Runway Incursion)",
            explanationTk = "«Hold short» (Zolagyň öňünde saklan) buýrugy «Cross» (Kesip geç) bilen çalşyryldy — derrew «NEGATIVE, HOLD SHORT» diýip saklaň!"
        ),
        ReadbackDrill(
            id = "rb_3",
            controllerCall = "UZB314, turn left heading 170, squawk 4215.",
            pilotReadback = "Left heading 170, squawk 4215, UZB314.",
            isCorrect = true,
            errorCategoryTk = "Dogry gaýtalama",
            explanationTk = "Kurs (170), öwrüliş tarapy (Left) we Squawk kody (4215) doly we takyk gaýtalandy."
        ),
        ReadbackDrill(
            id = "rb_4",
            controllerCall = "LH744, cleared ILS approach Runway 17 Right, QNH 1016.",
            pilotReadback = "Cleared ILS Runway 17 Right, QNH 1018, LH744.",
            isCorrect = false,
            errorCategoryTk = "QNH basyş ýalňyşy",
            explanationTk = "Mary QNH basyşy 1016 hPa ýerine 1018 hPa gaýtalandy. Nädogry QNH hakyky belentligiň ýalňyş görkezilmegine getirýär."
        ),
        ReadbackDrill(
            id = "rb_5",
            controllerCall = "AZQ88, line up and wait Runway 35 Left.",
            pilotReadback = "Cleared for takeoff Runway 35 Left, AZQ88.",
            isCorrect = false,
            errorCategoryTk = "Uçuş rugsady ýalňyşy",
            explanationTk = "«Line up and wait» diňe 35L zolagyna çykyp garaşmakdyr, uçuş rugsady däldir. Derrew «HOLD POSITION, CANCEL TAKEOFF» diýiň!"
        ),
        ReadbackDrill(
            id = "rb_6",
            controllerCall = "UAE318, descend to altitude 4,000 feet, QNH 1013.",
            pilotReadback = "Descending 4,000 feet, QNH 1013, UAE318.",
            isCorrect = true,
            errorCategoryTk = "Dogry gaýtalama",
            explanationTk = "Belentlik (4,000 ft), QNH (1013) we çagyryş nyşany ICAO kadalaryna laýyklykda takyk gaýtalandy."
        )
    )

    val phraseBuilderDrills: List<PhraseBuilderDrill> = listOf(
        PhraseBuilderDrill(
            id = "pb_1",
            situationTk = "TKM201 uçaryna çepe 170° kursa öwrülip, 4,000 fut belentlige düşmegi buýruň.",
            expectedPhrase = "TKM201 turn left heading 170 descend and maintain 4000 feet",
            correctTokens = listOf("TKM201", "turn left heading 170", "descend and maintain 4000 feet"),
            distractorTokens = listOf("go right now", "altitude maybe 4000", "cleared takeoff"),
            explanationTk = "ICAO tertibi: ilki çagyryş nyşany, soňra lateral (kurs) buýrugy we vertikal (belentlik) buýrugy berilýär."
        ),
        PhraseBuilderDrill(
            id = "pb_2",
            situationTk = "Mary Tower (122.200 MHz): THY462 uçaryna 17R zolagyna gonmaga rugsat beriň (şemal 170° 12 kt).",
            expectedPhrase = "THY462 wind 170 degrees 12 knots Runway 17 Right cleared to land",
            correctTokens = listOf("THY462", "wind 170 degrees 12 knots", "Runway 17 Right", "cleared to land"),
            distractorTokens = listOf("line up and wait", "please land fast", "squawk ident"),
            explanationTk = "Gonuş rugsadynda şemal maglumaty, zolak belgisi (RWY 17R) we «cleared to land» sözlemi hökmanydyr."
        ),
        PhraseBuilderDrill(
            id = "pb_3",
            situationTk = "UZB314 uçarynyň Mary RWY 35L uçuş rugsadyny howpsuzlyk sebäpli ýatyryň.",
            expectedPhrase = "UZB314 hold position cancel takeoff I say again cancel takeoff",
            correctTokens = listOf("UZB314", "hold position", "cancel takeoff", "I say again cancel takeoff"),
            distractorTokens = listOf("cleared for takeoff", "turn next taxiway", "climb FL100"),
            explanationTk = "Uçuş rugsadyny ýatyrmak üçin «hold position, cancel takeoff» gaýtalanýar."
        )
    )

    val tacticalScenarios: List<TacticalScenario> = listOf(
        TacticalScenario(
            id = "scen_wake_turb",
            titleTk = "Wake Turbulence: UTAM RWY 17R — Heavy yzyndan B738",
            categoryTk = "Araçäk (Separation)",
            difficultyTk = "Orta",
            briefingTk = "Mary (UTAM) RWY 17R finalda öňde barýan agyr B77W (Heavy) uçarynyň yzyndan 3.5 NM aralykda B738 (Medium) gonuşa gelýär. Dispetçer näme etmeli?",
            diagramType = "WAKE",
            choices = listOf(
                ScenarioChoice(
                    labelTk = "B738 tizligini 160 kt çenli peseldip, 5-6 NM araçäk döretmeli ýa-da RWY 17L/Go-Around bermeli",
                    phraseologyExample = "TKM204, reduce speed to 160 knots, wake turbulence spacing, or execute missed approach.",
                    isOptimal = true,
                    feedbackTk = "Dogry! ICAO düzgünine görä Heavy öňünde Medium uçar üçin azyndan 5 NM wake turbulence araçägi hökmanydyr."
                ),
                ScenarioChoice(
                    labelTk = "3.5 NM ýeterlik, RWY 17R gonuş rugsadyny bermeli",
                    phraseologyExample = "TKM204, Runway 17R cleared to land.",
                    isOptimal = false,
                    feedbackTk = "Howply! Agyr uçaryň ganat uçlaryndaky howa burulmasy (wake vortex) kiçi uçary agdaryp biler."
                ),
                ScenarioChoice(
                    labelTk = "B738 uçaryny tizligini 250 kt çenli artdyrmaga buýurmaly",
                    phraseologyExample = "TKM204, increase speed 250 knots.",
                    isOptimal = false,
                    feedbackTk = "Nädogry! Tizligi artdyrmak araçägi has-da gysgaldyp, çaknyşma we burulma howpuny ýokarlandyrýar."
                )
            )
        ),
        TacticalScenario(
            id = "scen_opposite_fl",
            titleTk = "MURGAB – BAIRAM koridory: FL340 çaknyşma howpy",
            categoryTk = "En-Route / Radar",
            difficultyTk = "Çylşyrymly",
            briefingTk = "THY462 (kurs 090°, FL340) we UAE318 (kurs 270°, FL340) Mary sektorynda biri-birine garşy 18 NM aralykda ýakynlaşýarlar. Derrew haýsy buýruk berilmeli?",
            diagramType = "HEADON",
            choices = listOf(
                ScenarioChoice(
                    labelTk = "Iki uçara hem sag tarapa 30° öwrüliş we biri üçin derrew FL320 düşüş buýrugy bermeli",
                    phraseologyExample = "THY462 turn right heading 120 immediately! UAE318 descend FL320 immediately, traffic 12 o'clock.",
                    isOptimal = true,
                    feedbackTk = "Ajaýyp! Kombinirlenen lateral (saga öwrüliş) we vertikal (1000-2000 ft) aýrylyş iň çalt howpsuzlyk berýär."
                ),
                ScenarioChoice(
                    labelTk = "Diňe bir uçara TCAS garaşmagy aýtmaly",
                    phraseologyExample = "THY462 standby, watch traffic.",
                    isOptimal = false,
                    feedbackTk = "Gijikdirmek howply! 920 kt tizlikde 18 NM bary-ýogy 70 sekuntda geçilýär."
                ),
                ScenarioChoice(
                    labelTk = "Iki uçary hem şol bir FL330 belentlige geçirmeli",
                    phraseologyExample = "Both traffic descend FL330.",
                    isOptimal = false,
                    feedbackTk = "Iki uçary hem şol bir belentlige geçirmek araçägi döretmeýär, çaknyşma howpy saklanýar!"
                )
            )
        ),
        TacticalScenario(
            id = "scen_runway_incursion",
            titleTk = "UTAM RWY 17R zolak päsgelçiligi (Runway Incursion)",
            categoryTk = "Mary Tower (122.200 MHz)",
            difficultyTk = "Ýokary",
            briefingTk = "LH744 1.5 NM finalda RWY 17R gonuşa gelýär, emma tehniki awtoulag rugsatsyz zolagy kesip geçmäge başlady.",
            diagramType = "RUNWAY",
            choices = listOf(
                ScenarioChoice(
                    labelTk = "Derrew LH744 üçin Go-Around (Ikinji aýlaw) buýrugyny bermeli",
                    phraseologyExample = "LH744, GO AROUND, I say again GO AROUND, vehicle on Runway 17 Right!",
                    isOptimal = true,
                    feedbackTk = "Dogry! Zolagyň boş däldigini gören badyňa gonuşy duruzmak Mary Tower dispetçeriniň baş borjudyr."
                ),
                ScenarioChoice(
                    labelTk = "Uçara tiz gonmagy we awtoulagyň öňünde durmagy buýurmaly",
                    phraseologyExample = "LH744 land short.",
                    isOptimal = false,
                    feedbackTk = "Düýbünden gadagan! Zolakda päsgelçilik barka gonuş rugsady hiç haçan berilmeýär."
                )
            )
        ),
        TacticalScenario(
            id = "scen_radio_failure",
            titleTk = "Aragatnaşyk kesilmesi (Squawk 7600)",
            categoryTk = "Gyssagly ýagdaý",
            difficultyTk = "Orta",
            briefingTk = "UTAM radarynda TKM305 uçarynyň Squawk kody 7600 boldy we 122.200 MHz ýygylykda jogap bermeýär, emma RWY 17R tarap gelýär.",
            diagramType = "NORDO",
            choices = listOf(
                ScenarioChoice(
                    labelTk = "Beýleki uçarlary sowaň, RWY 17R zolagyny boşadyň we Diňden Light Gun signallaryny taýýarlaň",
                    phraseologyExample = "All stations, standby. Mary Tower preparing steady green light signal for RWY 17R.",
                    isOptimal = true,
                    feedbackTk = "Dogry! 7600 — Radio Failure. Uçar meýilnama boýunça gonar; Mary Tower ýaşyl ýagtylyk bilen gonuş rugsadyny berýär."
                ),
                ScenarioChoice(
                    labelTk = "Uçary MURGAB nokadynda garaşdyrmaga sesli buýruk bermeli",
                    phraseologyExample = "TKM305 hold at MURGAB.",
                    isOptimal = false,
                    feedbackTk = "Pilot sizi eşidenok, şonuň üçin beýleki uçarlaryň ýoluny açyp, gözegçiligi üpjün etmeli."
                )
            )
        ),
        TacticalScenario(
            id = "scen_windshear",
            titleTk = "Garagum şemal kesmesi (Wind Shear — UTAM)",
            categoryTk = "Mary Meteo (128.300 MHz)",
            difficultyTk = "Çylşyrymly",
            briefingTk = "Öňdäki uçar RWY 17R finalda 400 ft belentlikde ±22 kt Wind Shear duýdurdy. Yzda 3 NM aralykda iki uçar gonuşa gelýär.",
            diagramType = "WEATHER",
            choices = listOf(
                ScenarioChoice(
                    labelTk = "Wind Shear duýduryşyny ýaýradyp, yzdaky uçarlara Go-Around ýa-da garaşma (Hold) hödürlemeli",
                    phraseologyExample = "All UTAM traffic, wind shear alert RWY 17R at 400 feet, +/- 22 knots. TKM112 go around or hold.",
                    isOptimal = true,
                    feedbackTk = "Dogry! Wind Shear duýduryşy derrew ähli uçuşlara ýetirilmeli we howpsuz alternatiwa berilmelidir."
                ),
                ScenarioChoice(
                    labelTk = "Diňe ATIS ýazgysyny täzeläp goýmaly",
                    phraseologyExample = "Check UTAM ATIS information Bravo.",
                    isOptimal = false,
                    feedbackTk = "Finaldaky uçarlar üçin ATIS diňlemäge wagt ýok, göni radio duýduryş hökmanydyr."
                )
            )
        )
    )

    val metarSamples: List<MetarSample> = listOf(
        MetarSample(
            id = "metar_utam_1",
            stationTitle = "UTAM — Mary Halkara Howa Menzili (Açyk Howa)",
            rawMetar = "UTAM 290800Z 17014G22KT 9999 FEW040 24/05 Q1016 NOSIG",
            tokens = listOf(
                MetarTokenInfo("UTAM", "ICAO Kody", "Mary Halkara Howa Menzili (MYP), belentligi 728 ft (222 m)."),
                MetarTokenInfo("290800Z", "Senesi we Wagty", "Aýyň 29-njy güni, sagat 08:00 UTC (Zulu)."),
                MetarTokenInfo("17014G22KT", "Şemal", "170° ugurdan (RWY 17R/17L ugruna gönümel) 14 kt, güýçlenmesi 22 kt."),
                MetarTokenInfo("9999", "Görünüş (Visibility)", "10 km ýa-da ondan köp — açyk we arassa görünüş."),
                MetarTokenInfo("FEW040", "Bulutlylyk", "Az bulutly (1-2 oktant), esasy beýikligi 4,000 fut."),
                MetarTokenInfo("24/05", "Temperatura / Çyglylyk", "Howa temperaturasy +24°C, çyglylyk nokady +05°C."),
                MetarTokenInfo("Q1016", "Altimeter (QNH)", "Deňiz derejesindäki basyş 1016 hPa (gPa)."),
                MetarTokenInfo("NOSIG", "Çaklama", "Ýakyn 2 sagatda düýpli üýtgeşme garaşylmaýar (No Significant Change).")
            )
        ),
        MetarSample(
            id = "metar_utam_2",
            stationTitle = "UTAM — Garagum Tozanly / Şemally Howa",
            rawMetar = "UTAM 291330Z 29024G36KT 3000 BLDU SCT025CB 29/04 Q1008",
            tokens = listOf(
                MetarTokenInfo("UTAM", "ICAO Kody", "Mary Halkara Howa Menzili (UTAM / MYP)."),
                MetarTokenInfo("291330Z", "Wagt", "Aýyň 29-sy, 13:30 UTC."),
                MetarTokenInfo("29024G36KT", "Güýçli Gapdal Şemal", "290° ugurdan 24 kt, öwüsgini 36 kt (RWY 17R üçin güýçli crosswind!)."),
                MetarTokenInfo("3000", "Görünüş", "3,000 metr (çäklendirilen görünüş, IFR şertleri)."),
                MetarTokenInfo("BLDU", "Howa hadysasy", "Ýerden göterilýän tozan (Blowing Dust)."),
                MetarTokenInfo("SCT025CB", "Bulutlar", "Scattered (3-4 oktant) 2,500 futda Cumulonimbus (CB) buludy."),
                MetarTokenInfo("29/04", "Temperatura", "+29°C / Çyglylyk +04°C."),
                MetarTokenInfo("Q1008", "Basyş (QNH)", "1008 hPa — pes basyş.")
            )
        )
    )

    val lightGunSignals: List<LightGunSignal> = listOf(
        LightGunSignal(
            id = "lg_steady_green",
            signalNameTk = "Durnukly Ýaşyl",
            colorCodeHex = 0xFF00E5A3,
            isFlashing = false,
            groundMeaningTk = "Uçuşa rugsat (Cleared for takeoff)",
            airMeaningTk = "Gonuşa rugsat (Cleared to land)"
        ),
        LightGunSignal(
            id = "lg_flashing_green",
            signalNameTk = "Ýalpyldaýan Ýaşyl",
            colorCodeHex = 0xFF00E5A3,
            isFlashing = true,
            groundMeaningTk = "Rulirläp sürmäge rugsat (Cleared to taxi)",
            airMeaningTk = "Gonuş üçin gaýdyp geliň (Return for landing)"
        ),
        LightGunSignal(
            id = "lg_steady_red",
            signalNameTk = "Durnukly Gyzyl",
            colorCodeHex = 0xFFEF4444,
            isFlashing = false,
            groundMeaningTk = "Saklan! (Stop)",
            airMeaningTk = "Beýleki uçara ýol beriň we aýlanyň (Give way & continue circling)"
        ),
        LightGunSignal(
            id = "lg_flashing_red",
            signalNameTk = "Ýalpyldaýan Gyzyl",
            colorCodeHex = 0xFFEF4444,
            isFlashing = true,
            groundMeaningTk = "Işleýän zolakdan derrew çykyň (Taxi clear of runway)",
            airMeaningTk = "Howa meýdany howply — GONMAŇ! (Do not land)"
        ),
        LightGunSignal(
            id = "lg_flashing_white",
            signalNameTk = "Ýalpyldaýan Ak",
            colorCodeHex = 0xFFE6F1F8,
            isFlashing = true,
            groundMeaningTk = "Başlangyç duralga gaýdyň (Return to starting point)",
            airMeaningTk = "Howa meýdanyna gonuň we perrona baryň"
        )
    )

    val natoAlphabet: List<Pair<String, String>> = listOf(
        "A" to "Alfa", "B" to "Bravo", "C" to "Charlie", "D" to "Delta",
        "E" to "Echo", "F" to "Foxtrot", "G" to "Golf", "H" to "Hotel",
        "I" to "India", "J" to "Juliett", "K" to "Kilo", "L" to "Lima",
        "M" to "Mike", "N" to "November", "O" to "Oscar", "P" to "Papa",
        "Q" to "Quebec", "R" to "Romeo", "S" to "Sierra", "T" to "Tango",
        "U" to "Uniform", "V" to "Victor", "W" to "Whiskey", "X" to "X-ray",
        "Y" to "Yankee", "Z" to "Zulu",
        "3" to "Tree", "4" to "Fower", "5" to "Fife", "9" to "Niner"
    )
}
