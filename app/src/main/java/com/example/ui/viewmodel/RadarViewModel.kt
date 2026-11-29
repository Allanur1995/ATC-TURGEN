package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.AircraftTarget
import com.example.domain.ConflictPair
import com.example.domain.RadarScenarioConfig
import com.example.domain.RadarScenarios
import com.example.domain.RadioLogEntry
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

data class RadarUiState(
    val scenario: RadarScenarioConfig = RadarScenarios.all.first(),
    val aircraft: List<AircraftTarget> = RadarScenarios.all.first().initialAircraft,
    val selectedAircraftId: String? = RadarScenarios.all.first().initialAircraft.firstOrNull()?.id,
    val activeConflicts: List<ConflictPair> = emptyList(),
    val radioLogs: List<RadioLogEntry> = listOf(
        RadioLogEntry(
            id = "init_1",
            sender = "UTAM APP",
            message = "Mary (UTAM) Radar aktiw. 5 NM / 1000 ft araçäk bilen RWY 17R (170°) gonuşyna gönükdiriň."
        )
    ),
    val isRunning: Boolean = true,
    val speedMultiplier: Int = 1,
    val score: Long = 0L,
    val landedCount: Int = 0,
    val totalConflictsTriggered: Int = 0,
    val elapsedSeconds: Long = 0L,
    val isCompleted: Boolean = false,
    val resultSaved: Boolean = false
)

class RadarViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(RadarUiState())
    val uiState: StateFlow<RadarUiState> = _uiState.asStateFlow()

    private var activeConflictKeys = mutableSetOf<String>()
    private var logCounter = 2
    private var tickCounter = 0

    init {
        viewModelScope.launch {
            while (isActive) {
                delay(500L)
                val state = _uiState.value
                if (state.isRunning && !state.isCompleted) {
                    stepSimulation(dtSeconds = 0.5f * state.speedMultiplier)
                }
            }
        }
    }

    fun selectScenario(scenario: RadarScenarioConfig) {
        activeConflictKeys.clear()
        tickCounter = 0
        _uiState.value = RadarUiState(
            scenario = scenario,
            aircraft = scenario.initialAircraft,
            selectedAircraftId = scenario.initialAircraft.firstOrNull()?.id,
            activeConflicts = emptyList(),
            radioLogs = listOf(
                RadioLogEntry(
                    id = nextLogId(),
                    sender = "UTAM APP",
                    message = "${scenario.titleTk} — Şemal ${scenario.windLabel}. ${scenario.runwayLabel} (${scenario.towerFreq}) işjeň."
                )
            ),
            isRunning = true,
            speedMultiplier = 1
        )
    }

    fun resetScenario() {
        selectScenario(_uiState.value.scenario)
    }

    fun toggleRunning() {
        _uiState.update { it.copy(isRunning = !it.isRunning) }
    }

    fun toggleSpeedMultiplier() {
        _uiState.update { state ->
            state.copy(speedMultiplier = if (state.speedMultiplier == 1) 2 else 1)
        }
    }

    fun selectAircraft(aircraftId: String) {
        _uiState.update { it.copy(selectedAircraftId = aircraftId) }
    }

    fun markResultSaved() {
        _uiState.update { it.copy(resultSaved = true) }
    }

    fun commandHeading(aircraftId: String, newHeadingDeg: Int) {
        val normalized = ((newHeadingDeg % 360) + 360) % 360
        _uiState.update { state ->
            val target = state.aircraft.find { it.id == aircraftId } ?: return@update state
            val turnSide = shortestTurnDirection(target.headingDeg, normalized.toFloat())
            val updated = state.aircraft.map {
                if (it.id == aircraftId) {
                    it.copy(targetHeadingDeg = normalized.toFloat(), clearedApproach = false)
                } else it
            }
            val turnWord = if (turnSide >= 0) "right" else "left"
            val formattedHdg = normalized.toString().padStart(3, '0')
            val logs = prependLogs(
                state.radioLogs,
                RadioLogEntry(nextLogId(), "ATC", "${target.callsign}, turn $turnWord heading $formattedHdg."),
                RadioLogEntry(nextLogId(), target.callsign, "Turning $turnWord heading $formattedHdg, ${target.callsign}.")
            )
            state.copy(aircraft = updated, radioLogs = logs)
        }
    }

    fun commandAltitude(aircraftId: String, newAltitudeFt: Int) {
        val clamped = newAltitudeFt.coerceIn(2000, 14000)
        _uiState.update { state ->
            val target = state.aircraft.find { it.id == aircraftId } ?: return@update state
            val verb = when {
                clamped > target.altitudeFt -> "climb and maintain"
                clamped < target.altitudeFt -> "descend and maintain"
                else -> "maintain"
            }
            val updated = state.aircraft.map {
                if (it.id == aircraftId) it.copy(targetAltitudeFt = clamped) else it
            }
            val logs = prependLogs(
                state.radioLogs,
                RadioLogEntry(nextLogId(), "ATC", "${target.callsign}, $verb $clamped feet."),
                RadioLogEntry(nextLogId(), target.callsign, "$clamped feet, ${target.callsign}.")
            )
            state.copy(aircraft = updated, radioLogs = logs)
        }
    }

    fun commandSpeed(aircraftId: String, newSpeedKt: Int) {
        val clamped = newSpeedKt.coerceIn(160, 290)
        _uiState.update { state ->
            val target = state.aircraft.find { it.id == aircraftId } ?: return@update state
            val updated = state.aircraft.map {
                if (it.id == aircraftId) it.copy(targetSpeedKt = clamped) else it
            }
            val logs = prependLogs(
                state.radioLogs,
                RadioLogEntry(nextLogId(), "ATC", "${target.callsign}, maintain speed $clamped knots."),
                RadioLogEntry(nextLogId(), target.callsign, "Speed $clamped knots, ${target.callsign}.")
            )
            state.copy(aircraft = updated, radioLogs = logs)
        }
    }

    fun clearIlsApproach(aircraftId: String) {
        _uiState.update { state ->
            val target = state.aircraft.find { it.id == aircraftId } ?: return@update state
            val updated = state.aircraft.map {
                if (it.id == aircraftId) {
                    it.copy(
                        clearedApproach = true,
                        targetAltitudeFt = minOf(it.targetAltitudeFt, 3000),
                        targetSpeedKt = minOf(it.targetSpeedKt, 180)
                    )
                } else it
            }
            val logs = prependLogs(
                state.radioLogs,
                RadioLogEntry(
                    nextLogId(),
                    "ATC",
                    "${target.callsign}, cleared ILS approach ${state.scenario.runwayLabel}, contact Mary Tower ${state.scenario.towerFreq}."
                ),
                RadioLogEntry(
                    nextLogId(),
                    target.callsign,
                    "Cleared ILS ${state.scenario.runwayLabel}, ${target.callsign}."
                )
            )
            state.copy(aircraft = updated, radioLogs = logs)
        }
    }

    private fun stepSimulation(dtSeconds: Float) {
        tickCounter++
        _uiState.update { state ->
            val rwyHeading = state.scenario.runwayHeadingDeg.toFloat()
            var newlyLandedCount = 0
            var bonusScore = 0L
            val newLogs = state.radioLogs.toMutableList()

            val updatedAircraft = state.aircraft.map { ac ->
                if (ac.isLanded) return@map ac

                // 1. Heading change (guides toward RWY 17R center when cleared ILS and north/near centerline)
                val desiredHeading = if (ac.clearedApproach) {
                    val bearingToRwy = Math.toDegrees(
                        kotlin.math.atan2((0f - ac.xNm).toDouble(), (-(0f - ac.yNm)).toDouble())
                    ).toFloat().let { ((it % 360f) + 360f) % 360f }
                    val dist = hypot(ac.xNm, ac.yNm)
                    if (dist < 12f) bearingToRwy else ac.targetHeadingDeg
                } else {
                    ac.targetHeadingDeg
                }

                val turnDiff = shortestTurnDirection(ac.headingDeg, desiredHeading)
                val maxTurn = 4.5f * dtSeconds
                val nextHeading = if (abs(turnDiff) <= maxTurn) {
                    desiredHeading
                } else {
                    ((ac.headingDeg + maxTurn * if (turnDiff > 0) 1f else -1f) % 360f + 360f) % 360f
                }

                // 2. Speed change
                val spdDiff = ac.targetSpeedKt - ac.speedKt
                val maxSpdStep = (8f * dtSeconds).roundToInt().coerceAtLeast(1)
                val nextSpeed = when {
                    abs(spdDiff) <= maxSpdStep -> ac.targetSpeedKt
                    spdDiff > 0 -> ac.speedKt + maxSpdStep
                    else -> ac.speedKt - maxSpdStep
                }

                // 3. Altitude change
                val altDiff = ac.targetAltitudeFt - ac.altitudeFt
                val maxAltStep = (40f * dtSeconds).roundToInt().coerceAtLeast(10)
                val nextAlt = when {
                    abs(altDiff) <= maxAltStep -> ac.targetAltitudeFt
                    altDiff > 0 -> ac.altitudeFt + maxAltStep
                    else -> ac.altitudeFt - maxAltStep
                }

                // 4. Position move
                val nmPerSec = (nextSpeed / 3600f) * 2.2f
                val rad = Math.toRadians(nextHeading.toDouble())
                var nextX = ac.xNm + (sin(rad) * nmPerSec * dtSeconds).toFloat()
                var nextY = ac.yNm - (cos(rad) * nmPerSec * dtSeconds).toFloat()

                var adjustedTargetHeading = ac.targetHeadingDeg
                if (hypot(nextX, nextY) > 28.5f) {
                    val backToCenter = Math.toDegrees(
                        kotlin.math.atan2((-nextX).toDouble(), (nextY).toDouble())
                    ).toFloat().let { ((it % 360f) + 360f) % 360f }
                    adjustedTargetHeading = backToCenter
                    nextX = nextX.coerceIn(-27f, 27f)
                    nextY = nextY.coerceIn(-27f, 27f)
                }

                val nextTrail = if (tickCounter % 3 == 0) {
                    (ac.trail + (ac.xNm to ac.yNm)).takeLast(12)
                } else ac.trail

                // 5. Check landing on UTAM RWY 17R (170 deg)
                val distToAirport = hypot(nextX, nextY)
                val headingError = abs(shortestTurnDirection(nextHeading, rwyHeading))
                val hasLanded = ac.clearedApproach &&
                    distToAirport <= 3.2f &&
                    headingError <= 40f &&
                    nextAlt <= 3600 &&
                    nextSpeed <= 210

                if (hasLanded) {
                    newlyLandedCount++
                    val pts = if (ac.isEmergency) 400L else 250L
                    bonusScore += pts
                    newLogs.add(
                        0,
                        RadioLogEntry(
                            id = nextLogId(),
                            sender = ac.callsign,
                            message = "Landed safely at Mary (UTAM) ${state.scenario.runwayLabel}! (+$pts bal)"
                        )
                    )
                    ac.copy(
                        xNm = 0f,
                        yNm = 0f,
                        headingDeg = rwyHeading,
                        altitudeFt = state.scenario.fieldElevationFt,
                        speedKt = 0,
                        isLanded = true
                    )
                } else {
                    ac.copy(
                        xNm = nextX,
                        yNm = nextY,
                        headingDeg = nextHeading,
                        targetHeadingDeg = adjustedTargetHeading,
                        altitudeFt = nextAlt,
                        speedKt = nextSpeed,
                        trail = nextTrail
                    )
                }
            }

            // 6. Conflict detection (< 5.0 NM horizontal AND < 1000 ft vertical)
            val airborne = updatedAircraft.filter { !it.isLanded }
            val conflicts = mutableListOf<ConflictPair>()
            val currentKeys = mutableSetOf<String>()
            var conflictPenalty = 0L
            var newConflictsCount = 0

            for (i in airborne.indices) {
                for (j in i + 1 until airborne.size) {
                    val a = airborne[i]
                    val b = airborne[j]
                    val horiz = hypot(a.xNm - b.xNm, a.yNm - b.yNm)
                    val vert = abs(a.altitudeFt - b.altitudeFt)
                    if (horiz < 5.0f && vert < 1000) {
                        conflicts.add(ConflictPair(a.id, b.id, horiz, vert))
                        val pairKey = if (a.id < b.id) "${a.id}_${b.id}" else "${b.id}_${a.id}"
                        currentKeys.add(pairKey)
                        if (!activeConflictKeys.contains(pairKey)) {
                            newConflictsCount++
                            conflictPenalty += 100L
                            newLogs.add(
                                0,
                                RadioLogEntry(
                                    id = nextLogId(),
                                    sender = "CONFLICT ALERT",
                                    message = "TRAFFIC! ${a.callsign} we ${b.callsign}: ${"%.1f".format(horiz)} NM / $vert ft!",
                                    isAlert = true
                                )
                            )
                        }
                    }
                }
            }
            activeConflictKeys = currentKeys

            val totalLanded = state.landedCount + newlyLandedCount
            val scenarioDone = totalLanded >= state.scenario.targetLandings || airborne.isEmpty()

            val nextSelected = if (updatedAircraft.find { it.id == state.selectedAircraftId }?.isLanded == true) {
                airborne.firstOrNull()?.id
            } else {
                state.selectedAircraftId
            }

            val updatedScore = (state.score + bonusScore - conflictPenalty).coerceAtLeast(0L)
            val updatedElapsed = if (tickCounter % 2 == 0) state.elapsedSeconds + state.speedMultiplier else state.elapsedSeconds

            state.copy(
                aircraft = updatedAircraft,
                selectedAircraftId = nextSelected,
                activeConflicts = conflicts,
                radioLogs = newLogs.take(18),
                score = updatedScore,
                landedCount = totalLanded,
                totalConflictsTriggered = state.totalConflictsTriggered + newConflictsCount,
                elapsedSeconds = updatedElapsed,
                isCompleted = scenarioDone
            )
        }
    }

    private fun shortestTurnDirection(fromDeg: Float, toDeg: Float): Float {
        return ((toDeg - fromDeg + 540f) % 360f) - 180f
    }

    private fun prependLogs(
        existing: List<RadioLogEntry>,
        first: RadioLogEntry,
        second: RadioLogEntry
    ): List<RadioLogEntry> {
        return (listOf(second, first) + existing).take(18)
    }

    private fun nextLogId(): String {
        logCounter++
        return "log_$logCounter"
    }
}
