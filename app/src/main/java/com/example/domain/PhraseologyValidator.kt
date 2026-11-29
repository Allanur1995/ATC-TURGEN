package com.example.domain

data class PhraseProtocolElement(
    val labelTk: String,
    val acceptedAlternatives: List<List<String>>
)

data class VoicePhraseDrill(
    val id: String,
    val categoryTk: String,
    val situationTk: String,
    val expectedCommand: String,
    val requiredElements: List<PhraseProtocolElement>,
    val callsignTokens: List<String>,
    val forbiddenWords: List<String>,
    val tipTk: String
)

data class PhraseValidationResult(
    val normalizedTranscript: String,
    val scorePercent: Int,
    val isPassed: Boolean,
    val matchedLabels: List<String>,
    val missingLabels: List<String>,
    val forbiddenDetected: List<String>,
    val orderValid: Boolean,
    val feedbackTk: String
)

object PhraseologyValidator {

    val voiceDrills: List<VoicePhraseDrill> = listOf(
        VoicePhraseDrill(
            id = "vp_1",
            categoryTk = "Mary Tower • Gonuş Rugsady",
            situationTk = "TKM201 uçaryna Mary RWY 17R zolagyna gonmaga rugsat beriň (şemal 170° 10 kt).",
            expectedCommand = "TKM201 wind 170 degrees 10 knots Runway 17 Right cleared to land",
            callsignTokens = listOf("tkm201", "tkm 201", "turkmenistan 201"),
            requiredElements = listOf(
                PhraseProtocolElement(
                    labelTk = "Çagyryş nyşany (TKM201)",
                    acceptedAlternatives = listOf(listOf("tkm201"), listOf("tkm", "201"), listOf("turkmenistan", "201"))
                ),
                PhraseProtocolElement(
                    labelTk = "Şemal maglumaty (170° 10 kt)",
                    acceptedAlternatives = listOf(listOf("wind", "170", "10"), listOf("170", "degrees", "10"))
                ),
                PhraseProtocolElement(
                    labelTk = "Zolak (Runway 17 Right)",
                    acceptedAlternatives = listOf(listOf("runway", "17", "right"), listOf("runway", "17r"), listOf("17", "right"))
                ),
                PhraseProtocolElement(
                    labelTk = "Gonuş rugsady (Cleared to land)",
                    acceptedAlternatives = listOf(listOf("cleared", "land"), listOf("clear", "land"))
                )
            ),
            forbiddenWords = listOf("takeoff", "take off", "ok", "maybe", "please"),
            tipTk = "ICAO tertibi: Callsign -> Şemal -> Zolak (RWY 17 Right) -> «Cleared to land»."
        ),
        VoicePhraseDrill(
            id = "vp_2",
            categoryTk = "Mary Approach • Kurs we Belentlik",
            situationTk = "THY462 uçaryna çepe 170 kursa öwrülip, 4,000 fut belentlige düşmegi buýruň.",
            expectedCommand = "THY462 turn left heading 170 descend and maintain 4000 feet",
            callsignTokens = listOf("thy462", "thy 462", "turkish 462"),
            requiredElements = listOf(
                PhraseProtocolElement(
                    labelTk = "Çagyryş nyşany (THY462)",
                    acceptedAlternatives = listOf(listOf("thy462"), listOf("thy", "462"), listOf("turkish", "462"))
                ),
                PhraseProtocolElement(
                    labelTk = "Öwrüliş (Turn left heading 170)",
                    acceptedAlternatives = listOf(listOf("left", "heading", "170"), listOf("turn", "left", "170"))
                ),
                PhraseProtocolElement(
                    labelTk = "Belentlik (Descend 4000 feet)",
                    acceptedAlternatives = listOf(listOf("descend", "4000"), listOf("maintain", "4000", "feet"), listOf("descend", "4", "000"))
                )
            ),
            forbiddenWords = listOf("climb", "right", "ok", "probably"),
            tipTk = "Ilki çagyryş nyşanyny, soňra «turn left heading 170» we «descend and maintain 4000 feet» aýdyň."
        ),
        VoicePhraseDrill(
            id = "vp_3",
            categoryTk = "Mary Approach • ILS Rugsady",
            situationTk = "UAE318 uçaryna RWY 17R üçin ILS gonuş rugsadyny we QNH 1016 beriň.",
            expectedCommand = "UAE318 cleared ILS approach Runway 17 Right QNH 1016",
            callsignTokens = listOf("uae318", "uae 318", "emirates 318"),
            requiredElements = listOf(
                PhraseProtocolElement(
                    labelTk = "Çagyryş nyşany (UAE318)",
                    acceptedAlternatives = listOf(listOf("uae318"), listOf("uae", "318"), listOf("emirates", "318"))
                ),
                PhraseProtocolElement(
                    labelTk = "ILS rugsady (Cleared ILS approach)",
                    acceptedAlternatives = listOf(listOf("cleared", "ils"), listOf("ils", "approach"))
                ),
                PhraseProtocolElement(
                    labelTk = "Zolak (Runway 17 Right)",
                    acceptedAlternatives = listOf(listOf("runway", "17", "right"), listOf("runway", "17r"), listOf("17", "right"))
                ),
                PhraseProtocolElement(
                    labelTk = "Basyş (QNH 1016)",
                    acceptedAlternatives = listOf(listOf("qnh", "1016"), listOf("1016"))
                )
            ),
            forbiddenWords = listOf("takeoff", "line up", "maybe"),
            tipTk = "ILS gonuş rugsadynda «cleared ILS approach», zolak belgisi we QNH basyşy hökmanydyr."
        ),
        VoicePhraseDrill(
            id = "vp_4",
            categoryTk = "Mary Tower • Uçuşy Ýatyrmak",
            situationTk = "Zolakda päsgelçilik bar! UZB314 uçarynyň RWY 35L uçuşyny derrew duruzyň.",
            expectedCommand = "UZB314 hold position cancel takeoff I say again cancel takeoff",
            callsignTokens = listOf("uzb314", "uzb 314", "uzbekistan 314"),
            requiredElements = listOf(
                PhraseProtocolElement(
                    labelTk = "Çagyryş nyşany (UZB314)",
                    acceptedAlternatives = listOf(listOf("uzb314"), listOf("uzb", "314"), listOf("uzbekistan", "314"))
                ),
                PhraseProtocolElement(
                    labelTk = "Duruzmak (Hold position)",
                    acceptedAlternatives = listOf(listOf("hold", "position"), listOf("stop", "immediately"))
                ),
                PhraseProtocolElement(
                    labelTk = "Ýatyrmak (Cancel takeoff)",
                    acceptedAlternatives = listOf(listOf("cancel", "takeoff"), listOf("cancel", "take", "off"))
                )
            ),
            forbiddenWords = listOf("cleared", "line up"),
            tipTk = "Uçuşy ýatyrmak üçin «hold position, cancel takeoff» sözlemini anyk gaýtalaň."
        ),
        VoicePhraseDrill(
            id = "vp_5",
            categoryTk = "Mary Tower • Go-Around",
            situationTk = "LH744 uçaryna RWY 17R finaldan ikinji aýlawa (Go-Around) geçmegi we 3,000 fut galmagy buýruň.",
            expectedCommand = "LH744 go around climb straight ahead to 3000 feet",
            callsignTokens = listOf("lh744", "lh 744", "lufthansa 744"),
            requiredElements = listOf(
                PhraseProtocolElement(
                    labelTk = "Çagyryş nyşany (LH744)",
                    acceptedAlternatives = listOf(listOf("lh744"), listOf("lh", "744"), listOf("lufthansa", "744"))
                ),
                PhraseProtocolElement(
                    labelTk = "Ikinji aýlaw (Go around)",
                    acceptedAlternatives = listOf(listOf("go", "around"), listOf("missed", "approach"))
                ),
                PhraseProtocolElement(
                    labelTk = "Galmak (Climb 3000 feet)",
                    acceptedAlternatives = listOf(listOf("climb", "3000"), listOf("3000", "feet"), listOf("3", "000"))
                )
            ),
            forbiddenWords = listOf("land", "ok"),
            tipTk = "«LH744, go around, climb straight ahead to 3000 feet» buýrugy derrew berilmelidir."
        )
    )

    private val numberWordMap = mapOf(
        "zero" to "0",
        "one" to "1",
        "two" to "2",
        "three" to "3",
        "tree" to "3",
        "four" to "4",
        "fower" to "4",
        "five" to "5",
        "fife" to "5",
        "six" to "6",
        "seven" to "7",
        "eight" to "8",
        "nine" to "9",
        "niner" to "9"
    )

    fun normalizeSpokenIcao(raw: String): String {
        val cleaned = raw.lowercase()
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .replace("flight level", "fl")
            .replace("take off", "takeoff")
            .replace("17 are", "17 right")
            .replace("17 r", "17r")
            .replace("35 l", "35l")
            .replace("q n h", "qnh")
            .replace("i l s", "ils")

        val rawWords = cleaned.split(Regex("\\s+")).filter { it.isNotBlank() }
        val converted = mutableListOf<String>()
        var i = 0
        while (i < rawWords.size) {
            val w = rawWords[i]
            if (w == "thousand" && converted.isNotEmpty() && converted.last().all { it.isDigit() }) {
                val prev = converted.removeAt(converted.lastIndex)
                converted.add("${prev}000")
                i++
                continue
            }
            val mapped = numberWordMap[w]
            if (mapped != null) {
                // Merge consecutive single spoken digits like "1 7 0" -> "170" when adjacent
                val digitRun = StringBuilder(mapped)
                var j = i + 1
                while (j < rawWords.size && numberWordMap[rawWords[j]] != null) {
                    digitRun.append(numberWordMap[rawWords[j]])
                    j++
                }
                converted.add(digitRun.toString())
                i = j
            } else {
                converted.add(w)
                i++
            }
        }
        return converted.joinToString(" ")
    }

    fun validate(rawTranscript: String, drill: VoicePhraseDrill): PhraseValidationResult {
        val normalized = normalizeSpokenIcao(rawTranscript)
        if (normalized.isBlank()) {
            return PhraseValidationResult(
                normalizedTranscript = "",
                scorePercent = 0,
                isPassed = false,
                matchedLabels = emptyList(),
                missingLabels = drill.requiredElements.map { it.labelTk },
                forbiddenDetected = emptyList(),
                orderValid = false,
                feedbackTk = "Ses ýazgysy boş. Mikrofony basyp ICAO buýrugyny iňlis dilinde aýdyň."
            )
        }

        val padded = " $normalized "
        val words = normalized.split(" ")

        val matched = mutableListOf<String>()
        val missing = mutableListOf<String>()

        drill.requiredElements.forEach { elem ->
            val ok = elem.acceptedAlternatives.any { requiredTokens ->
                requiredTokens.all { token ->
                    padded.contains(" $token ") || normalized.contains(token)
                }
            }
            if (ok) matched.add(elem.labelTk) else missing.add(elem.labelTk)
        }

        val forbidden = drill.forbiddenWords.filter { bad ->
            padded.contains(" $bad ")
        }

        // Check ICAO callsign-first ordering (callsign appears within first 4 words)
        val firstWords = words.take(4).joinToString(" ")
        val orderValid = drill.callsignTokens.any { cs ->
            firstWords.contains(cs) || normalized.startsWith(cs)
        }

        val baseScore = if (drill.requiredElements.isNotEmpty()) {
            (matched.size * 100) / drill.requiredElements.size
        } else 0
        val orderPenalty = if (!orderValid && matched.isNotEmpty()) 10 else 0
        val forbiddenPenalty = forbidden.size * 15
        val finalScore = (baseScore - orderPenalty - forbiddenPenalty).coerceIn(0, 100)
        val passed = missing.isEmpty() && forbidden.isEmpty() && finalScore >= 75

        val feedback = buildString {
            when {
                passed && orderValid -> append("Ajaýyp! Buýrugyňyz ICAO Doc 4444 protokoluna doly laýyk geldi.")
                passed && !orderValid -> append("Ähli elementler bar, ýöne ICAO düzgünine görä ilki çagyryş nyşany (Callsign) aýdylmalydyr.")
                forbidden.isNotEmpty() -> append("Howply ýa-da nädogry söz tapyldy (${forbidden.joinToString()}). Standart ICAO sözlemini ulanyň.")
                else -> append("Käbir hökmany elementler kemçilik edýär: ${missing.joinToString(", ")}.")
            }
        }

        return PhraseValidationResult(
            normalizedTranscript = normalized,
            scorePercent = finalScore,
            isPassed = passed,
            matchedLabels = matched,
            missingLabels = missing,
            forbiddenDetected = forbidden,
            orderValid = orderValid,
            feedbackTk = feedback
        )
    }
}
