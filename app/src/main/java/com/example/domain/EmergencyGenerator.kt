package com.example.domain

import kotlin.random.Random

enum class EmergencyType(
    val titleTk: String,
    val badgeCode: String,
    val squawkCode: String
) {
    ENGINE_FAILURE("Hereketlendiriji Näsazlygy / Ýangyn", "ENG FAIL", "7700"),
    BIRD_STRIKE("Guş Çaknyşmasy (Bird Strike)", "BIRD STRIKE", "7700"),
    CABIN_DECOMPRESSION("Kabin Basyşynyň Gaçmagy", "DECOMP", "7700"),
    HYDRAULIC_FAILURE("Gidrawlika we Tormoz Näsazlygy", "HYD FAIL", "7700"),
    MEDICAL_DIVERSION("Lukmançylyk Gyssagly Ýagdaýy", "MEDEVAC", "PAN-PAN"),
    FUEL_EMERGENCY("Ýangyç Ýetmezçiligi (Minimum Fuel)", "MAYDAY FUEL", "7700")
}

data class GeneratedEmergencyScenario(
    val instanceId: String,
    val type: EmergencyType,
    val callsign: String,
    val aircraftType: String,
    val wakeCategory: String,
    val airportRunway: String,
    val windCondition: String,
    val altitudeLabel: String,
    val distanceLabel: String,
    val soulsOnBoard: Int,
    val fuelRemainingMin: Int,
    val titleTk: String,
    val briefingTk: String,
    val criticalChecklistTk: List<String>,
    val choices: List<ScenarioChoice>
)

object EmergencyScenarioGenerator {

    private val callsigns = listOf(
        "TKM201" to ("B738" to "Medium"),
        "TKM509" to ("B77W" to "Heavy"),
        "THY462" to ("A321" to "Medium"),
        "UAE318" to ("B77L" to "Heavy"),
        "UZB314" to ("A320" to "Medium"),
        "LH744" to ("A359" to "Heavy"),
        "AZQ88" to ("E190" to "Medium"),
        "QTR402" to ("B789" to "Heavy"),
        "FDB814" to ("B738" to "Medium")
    )

    private val winds = listOf(
        "170° / 12 KT",
        "180° / 16G24 KT",
        "350° / 14 KT",
        "280° / 19G28 KT",
        "150° / 09 KT"
    )

    fun generate(
        preferredType: EmergencyType? = null,
        random: Random = Random.Default
    ): GeneratedEmergencyScenario {
        val type = preferredType ?: EmergencyType.entries[random.nextInt(EmergencyType.entries.size)]
        val (callsign, typeInfo) = callsigns[random.nextInt(callsigns.size)]
        val (aircraftType, wake) = typeInfo
        val wind = winds[random.nextInt(winds.size)]
        val isNorthWind = wind.startsWith("350")
        val primaryRunway = if (isNorthWind) "RWY 35L (3800m)" else "RWY 17R (3800m)"
        val shortRunway = if (isNorthWind) "RWY 35R (2800m)" else "RWY 17L (2800m)"
        val pob = random.nextInt(78, 295)
        val fuelMin = random.nextInt(28, 95)
        val instanceId = "emg_${type.name.lowercase()}_${random.nextInt(1000, 9999)}"

        return when (type) {
            EmergencyType.ENGINE_FAILURE -> {
                val climbAlt = listOf("2,400 ft", "3,500 ft", "5,000 ft")[random.nextInt(3)]
                val dist = "${random.nextInt(5, 16)} NM"
                val rawChoices = listOf(
                    ScenarioChoice(
                        labelTk = "MAYDAY yglan edip, $primaryRunway zolagyny derrew boşatmaly, ARFF ýangyn söndürijileri çagyrmaly we ileri tutulýan gonuş bermeli",
                        phraseologyExample = "$callsign roger MAYDAY, cleared direct $primaryRunway, wind $wind, emergency services alerted, state POB and fuel.",
                        isOptimal = true,
                        feedbackTk = "Dogry! Hereketlendiriji näsazlygynda iň uzyn zolak ($primaryRunway) saýlanýar, ARFF toparlary taýýarlanýar we ýangyç/POB soralýar."
                    ),
                    ScenarioChoice(
                        labelTk = "Uçary MURGAB nokadynda 20 minut garaşma aýlawynda (Hold) saklap, nobata goýmaly",
                        phraseologyExample = "$callsign hold at MURGAB 5000 feet, expect 20 minutes delay.",
                        isOptimal = false,
                        feedbackTk = "Howply! Bir hereketlendirijisi işlemeýän ýa-da ýanýan uçar hiç haçan garaşdyrylmaýar."
                    ),
                    ScenarioChoice(
                        labelTk = "Gysga bolany üçin $shortRunway zolagyna beýleki uçarlardan soň gonmaga ugratmaly",
                        phraseologyExample = "$callsign number 3 for $shortRunway.",
                        isOptimal = false,
                        feedbackTk = "Nädogry! Näsazlyk wagtynda $primaryRunway (3800m) has ygtybarly we 1-nji derejeli ileri tutulma berilmelidir."
                    )
                )
                GeneratedEmergencyScenario(
                    instanceId = instanceId,
                    type = type,
                    callsign = callsign,
                    aircraftType = aircraftType,
                    wakeCategory = wake,
                    airportRunway = primaryRunway,
                    windCondition = wind,
                    altitudeLabel = climbAlt,
                    distanceLabel = dist,
                    soulsOnBoard = pob,
                    fuelRemainingMin = fuelMin,
                    titleTk = "$callsign ($aircraftType): ${type.titleTk}",
                    briefingTk = "Mary (UTAM) zolagynda $callsign ($aircraftType, $wake) uçary $climbAlt belentlikde, aerodromdan $dist daşlykda #2 hereketlendirijisiniň näsazlygyny we Squawk 7700 habar berdi. Şemal: $wind.",
                    criticalChecklistTk = listOf(
                        "ARFF (Ýangyn-halas ediş) toparyny $primaryRunway ugruna çykarma",
                        "Beýleki uçarlary sowaň we zolagy boşadyň",
                        "POB ($pob) we galyndy ýangyç ($fuelMin min) maglumatyny anyklaň"
                    ),
                    choices = rawChoices.shuffled(random)
                )
            }

            EmergencyType.BIRD_STRIKE -> {
                val phase = if (random.nextBoolean()) "uçuşa galyp barýarka (1,200 ft)" else "finalda (4 NM)"
                val rawChoices = listOf(
                    ScenarioChoice(
                        labelTk = "$callsign üçin $primaryRunway-de ileri tutulýan gonuş berip, gonandan soň zolagy FOD (guş galyndylary) üçin barlatmaly",
                        phraseologyExample = "$callsign roger bird strike, cleared immediate landing $primaryRunway. All UTAM traffic hold, runway inspection required after arrival.",
                        isOptimal = true,
                        feedbackTk = "Ajaýyp! Guş çaknyşmasyndan soň hem uçara kömek berilýär, hem-de zolakdaky FOD galyndylary indiki uçarlara zyýan bermez ýaly barlag geçirilýär."
                    ),
                    ScenarioChoice(
                        labelTk = "$callsign gonandan soň derrew indiki uçary uçuşa goýbermeli",
                        phraseologyExample = "Next traffic line up and wait immediately.",
                        isOptimal = false,
                        feedbackTk = "Howply! Zolakda guş galyndylary ýa-da uçar bölekleri (FOD) galan bolmagy mümkin, hökman barlag gerek."
                    ),
                    ScenarioChoice(
                        labelTk = "Guş çaknyşmasy ownuk hadysa, adaty tertipde 10,000 ft çykmagy dowam etdirmeli",
                        phraseologyExample = "$callsign continue normal SID.",
                        isOptimal = false,
                        feedbackTk = "Nädogry! Hereketlendiriji titremesi ýa-da aýna zeperi sebäpli pilot gaýdyp gonmak isleýär."
                    )
                )
                GeneratedEmergencyScenario(
                    instanceId = instanceId,
                    type = type,
                    callsign = callsign,
                    aircraftType = aircraftType,
                    wakeCategory = wake,
                    airportRunway = primaryRunway,
                    windCondition = wind,
                    altitudeLabel = "1,200 ft",
                    distanceLabel = "3 NM",
                    soulsOnBoard = pob,
                    fuelRemainingMin = fuelMin,
                    titleTk = "$callsign ($aircraftType): ${type.titleTk}",
                    briefingTk = "$callsign ($aircraftType) UTAM howa menzilinden $phase köp sanly guşlar bilen çaknyşandygyny we çep hereketlendirijide titreme bardygyny habar berdi. Şemal: $wind.",
                    criticalChecklistTk = listOf(
                        "Uçara derrew gaýdyp gonmaga (Turnback / Landing) ýol açyň",
                        "Gonuşdan soň aerodrom gullugy bilen FOD zolak barlagyny geçiriň",
                        "Täze uçuşlar üçin guş howpy (Bird activity) duýduryşyny ýaýradyň"
                    ),
                    choices = rawChoices.shuffled(random)
                )
            }

            EmergencyType.CABIN_DECOMPRESSION -> {
                val fl = "FL${random.nextInt(30, 36) * 10}"
                val rawChoices = listOf(
                    ScenarioChoice(
                        labelTk = "Aşakdaky ähli uçarlary sowaň, $callsign uçaryna derrew 10,000 ft (FL100) belentlige düşüş we $primaryRunway ugruna gönümel kurs beriň",
                        phraseologyExample = "$callsign roger MAYDAY, cleared immediate descent to 10,000 feet, turn direct UTAM, expect $primaryRunway.",
                        isOptimal = true,
                        feedbackTk = "Dogry! Kabin basyşy gaçanda pilotlar kislorod üçin derrew 10,000 ft-a düşmelidir; aşakdaky trafik derrew boşadylýar."
                    ),
                    ScenarioChoice(
                        labelTk = "Beýleki uçarlar sebäpli $callsign uçaryny $fl belentlikde 10 minut saklamaly",
                        phraseologyExample = "$callsign maintain $fl due to traffic below.",
                        isOptimal = false,
                        feedbackTk = "Örän howply! Kabin basyşy ýok barka $fl-da saklamak ýolagçylaryň gipoksiýasyna getirýär."
                    ),
                    ScenarioChoice(
                        labelTk = "Uçara 25,000 ft-a düşüp, şol ýerde garaşmagy buýurmaly",
                        phraseologyExample = "$callsign descend FL250 and hold.",
                        isOptimal = false,
                        feedbackTk = "Ýeterlik däl! Howpsuz dem alyş belentligi 10,000 ft (FL100) ýa-da MORA belentligidir."
                    )
                )
                GeneratedEmergencyScenario(
                    instanceId = instanceId,
                    type = type,
                    callsign = callsign,
                    aircraftType = aircraftType,
                    wakeCategory = wake,
                    airportRunway = primaryRunway,
                    windCondition = wind,
                    altitudeLabel = fl,
                    distanceLabel = "${random.nextInt(25, 55)} NM",
                    soulsOnBoard = pob,
                    fuelRemainingMin = fuelMin,
                    titleTk = "$callsign ($aircraftType): ${type.titleTk}",
                    briefingTk = "MURGAB – TEJEN koridorynda $fl belentlikde uçýan $callsign ($aircraftType) kabin basyşynyň duýdansyz gaçandygyny (Rapid Decompression) we Mary (UTAM) howa menziline gyssagly düşýändigini habar berdi.",
                    criticalChecklistTk = listOf(
                        "FL100 / 10,000 ft aralygyndaky ähli garşylykly trafiki derrew çete çekmek",
                        "MURGAB / TEJEN üstünden UTAM $primaryRunway ugruna gönümel rugsat bermek",
                        "Gerek bolsa lukmançylyk toparyny perronda taýýarlamak"
                    ),
                    choices = rawChoices.shuffled(random)
                )
            }

            EmergencyType.HYDRAULIC_FAILURE -> {
                val rawChoices = listOf(
                    ScenarioChoice(
                        labelTk = "3,800 metr uzynlykly $primaryRunway zolagyny saýlap, zolagyň ahyryna çenli ARFF taýýarlamaly we rulirlemek üçin tirkeg (Tug) sargyt etmeli",
                        phraseologyExample = "$callsign expect $primaryRunway (3800m) for full stop, rescue vehicles standing by, tow truck will meet you on runway.",
                        isOptimal = true,
                        feedbackTk = "Dogry! Gidrawlika/tormoz näsazlygynda iň uzyn zolak (3800m) gerek we uçar zolakda durup biljekdigi üçin tirkeg taýýarlanýar."
                    ),
                    ScenarioChoice(
                        labelTk = "Has ýakyn bolany üçin 2,800 metrlik $shortRunway zolagyna gonmagy buýurmaly",
                        phraseologyExample = "$callsign cleared to land $shortRunway.",
                        isOptimal = false,
                        feedbackTk = "Howply! Flaps we tormoz çäklendirmesi sebäpli 2,800m zolakda overshoot (zolakdan çykma) howpy ýokarydyr."
                    ),
                    ScenarioChoice(
                        labelTk = "Pilotdan gonandan soň ýokary tizlikli TWY B arkaly çalt çykmagy talap etmeli",
                        phraseologyExample = "$callsign vacate immediately via Bravo.",
                        isOptimal = false,
                        feedbackTk = "Nädogry! Tormoz we burun tigri dolandyryşy (nosewheel steering) näsaz bolup biler."
                    )
                )
                GeneratedEmergencyScenario(
                    instanceId = instanceId,
                    type = type,
                    callsign = callsign,
                    aircraftType = aircraftType,
                    wakeCategory = wake,
                    airportRunway = primaryRunway,
                    windCondition = wind,
                    altitudeLabel = "6,000 ft",
                    distanceLabel = "${random.nextInt(12, 24)} NM",
                    soulsOnBoard = pob,
                    fuelRemainingMin = fuelMin,
                    titleTk = "$callsign ($aircraftType): ${type.titleTk}",
                    briefingTk = "$callsign ($aircraftType, $wake) «Green Hydraulic System» basyşynyň nol bolandygyny we gonuş tormozlarynyň çäkli işleýändigini habar berdi. Şemal: $wind.",
                    criticalChecklistTk = listOf(
                        "Hökmany suratda 3,800 m uzynlykly $primaryRunway zolagyny bermek",
                        "Gonuşdan soň zolakda saklanmagyna garaşyp Tirkeg (Tow Tug) taýýarlamak",
                        "ARFF toparlaryny zolagyň gyrasynda ýerleşdirmek"
                    ),
                    choices = rawChoices.shuffled(random)
                )
            }

            EmergencyType.MEDICAL_DIVERSION -> {
                val rawChoices = listOf(
                    ScenarioChoice(
                        labelTk = "PAN-PAN MEDICO statusyny tassyklap, gönümel $primaryRunway ugruna geçirmeli we perronda tiz lukmançylyk kömegini (Ambulance) taýýarlamaly",
                        phraseologyExample = "$callsign roger PAN-PAN medical, cleared direct UTAM $primaryRunway, ambulance requested at Stand 2.",
                        isOptimal = true,
                        feedbackTk = "Dogry! Lukmançylyk ýagdaýynda wagt tygşytlamak üçin gönümel kurs, ileri tutulýan gonuş we perronda tiz kömek üpjün edilýär."
                    ),
                    ScenarioChoice(
                        labelTk = "Uçaryň tehniki näsazlygy ýok bolany üçin adaty nobata goýmaly",
                        phraseologyExample = "$callsign expect normal sequence behind 3 aircraft.",
                        isOptimal = false,
                        feedbackTk = "Nädogry! PAN-PAN Medical uçuşlaryna ileri tutulýan gonuş hukugy berilýär."
                    ),
                    ScenarioChoice(
                        labelTk = "Ilki aeroport müdirinden ýazmaça rugsat garaşmagy aýtmaly",
                        phraseologyExample = "$callsign standby 15 minutes for ground approval.",
                        isOptimal = false,
                        feedbackTk = "Howply! Ýolagçynyň jany howp astynda barka dispetçer derrew gonuş bermelidir."
                    )
                )
                GeneratedEmergencyScenario(
                    instanceId = instanceId,
                    type = type,
                    callsign = callsign,
                    aircraftType = aircraftType,
                    wakeCategory = wake,
                    airportRunway = primaryRunway,
                    windCondition = wind,
                    altitudeLabel = "FL220",
                    distanceLabel = "${random.nextInt(30, 60)} NM",
                    soulsOnBoard = pob,
                    fuelRemainingMin = fuelMin,
                    titleTk = "$callsign ($aircraftType): ${type.titleTk}",
                    briefingTk = "$callsign ($aircraftType) bortdaky ýolagçynyň ýagdaýynyň agyrlaşandygy sebäpli «PAN-PAN MEDICAL» yglan etdi we Mary (UTAM) howa menziline gyssagly gonmak isleýär.",
                    criticalChecklistTk = listOf(
                        "Tiz lukmançylyk toparyny (Ambulance) iň ýakyn duralga (Stand) çagyrmak",
                        "Beýleki reýslerden ileri tutup gönümel STAR/ILS rugsat bermek",
                        "Ýolagçynyň ýagdaýy boýunça ýer gulluklaryny habardar etmek"
                    ),
                    choices = rawChoices.shuffled(random)
                )
            }

            EmergencyType.FUEL_EMERGENCY -> {
                val lowFuel = random.nextInt(14, 24)
                val rawChoices = listOf(
                    ScenarioChoice(
                        labelTk = "MAYDAY FUEL statusyny kabul edip, öňdäki uçarlary sowaň we $callsign uçaryna hiç hili garaşmasyz $primaryRunway gönümel gonuş beriň",
                        phraseologyExample = "$callsign roger MAYDAY FUEL, turn direct final $primaryRunway, number 1, all traffic clearing ahead.",
                        isOptimal = true,
                        feedbackTk = "Ajaýyp! MAYDAY FUEL ýagdaýynda hiç hili vektor uzatmasy ýa-da holding berilmeýär; uçar göni zolaga çykarylýar."
                    ),
                    ScenarioChoice(
                        labelTk = "Öňdäki iki uçaryň gonmagyna garaşmak üçin 360° sag aýlaw (Orbit) buýurmaly",
                        phraseologyExample = "$callsign make one right 360 orbit for spacing.",
                        isOptimal = false,
                        feedbackTk = "Örän howply! Galyndy ýangyç diňe $lowFuel minut, goşmaça aýlaw hereketlendirijileriň durmagyna getirip biler."
                    ),
                    ScenarioChoice(
                        labelTk = "Goşmaça howa meýdanyna (Ashgabat UTAA) gitmegi teklip etmeli",
                        phraseologyExample = "$callsign divert to Ashgabat.",
                        isOptimal = false,
                        feedbackTk = "Mümkin däl! UTAA 300+ km daşlykda, uçar diňe UTAM-a ýetip bilýär."
                    )
                )
                GeneratedEmergencyScenario(
                    instanceId = instanceId,
                    type = type,
                    callsign = callsign,
                    aircraftType = aircraftType,
                    wakeCategory = wake,
                    airportRunway = primaryRunway,
                    windCondition = wind,
                    altitudeLabel = "5,000 ft",
                    distanceLabel = "${random.nextInt(8, 18)} NM",
                    soulsOnBoard = pob,
                    fuelRemainingMin = lowFuel,
                    titleTk = "$callsign ($aircraftType): ${type.titleTk}",
                    briefingTk = "$callsign ($aircraftType) «MAYDAY MAYDAY MAYDAY FUEL» yglan etdi! Galyndy ýangyç bary-ýogy $lowFuel minut galdy. Şemal: $wind.",
                    criticalChecklistTk = listOf(
                        "Hiç hili holding / 360° orbit bermezlik — göni finala ugrukdyrmak",
                        "Öňdäki ähli uçarlara Go-Around ýa-da sowlup geçmek buýrugyny bermek",
                        "ARFF gullugyny taýýarlamak"
                    ),
                    choices = rawChoices.shuffled(random)
                )
            }
        }
    }
}
