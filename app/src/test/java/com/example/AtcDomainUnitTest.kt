package com.example

import com.example.data.TraineeRank
import com.example.domain.MaryAirportCatalog
import com.example.domain.PhraseologyValidator
import com.example.domain.RadarScenarios
import com.example.domain.TrainingCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AtcDomainUnitTest {

    @Test
    fun traineeRank_progressesCorrectlyWithXp() {
        assertEquals(TraineeRank.TRAINEE, TraineeRank.forXp(0L))
        assertEquals(TraineeRank.JUNIOR, TraineeRank.forXp(300L))
        assertEquals(TraineeRank.SENIOR, TraineeRank.forXp(1250L))
        assertEquals(TraineeRank.CHIEF, TraineeRank.forXp(2600L))
    }

    @Test
    fun trainingCatalog_hasValidDrillsAndScenarios() {
        assertTrue(RadarScenarios.all.size >= 3)
        assertTrue(TrainingCatalog.readbackDrills.size >= 6)
        assertTrue(TrainingCatalog.phraseBuilderDrills.size >= 3)
        assertTrue(TrainingCatalog.tacticalScenarios.all { s -> s.choices.any { it.isOptimal } })
        assertTrue(TrainingCatalog.metarSamples.all { it.tokens.isNotEmpty() })
    }

    @Test
    fun phraseologyValidator_acceptsValidSpokenIcaoCommands() {
        val landingDrill = PhraseologyValidator.voiceDrills.first { it.id == "vp_1" }
        val result = PhraseologyValidator.validate(
            "TKM 201 wind one seven zero degrees one zero knots runway 17 right cleared to land",
            landingDrill
        )
        assertTrue(result.isPassed)
        assertTrue(result.orderValid)
        assertEquals(100, result.scorePercent)
    }

    @Test
    fun phraseologyValidator_flagsMissingElementsAndForbiddenWords() {
        val landingDrill = PhraseologyValidator.voiceDrills.first { it.id == "vp_1" }
        val badResult = PhraseologyValidator.validate(
            "OK maybe cleared for takeoff runway 17 right",
            landingDrill
        )
        assertFalse(badResult.isPassed)
        assertTrue(badResult.missingLabels.isNotEmpty())
        assertTrue(badResult.forbiddenDetected.isNotEmpty())
    }

    @Test
    fun maryAirportCatalog_hasRunwaysPatternsAndScenarios() {
        assertEquals(2, MaryAirportCatalog.runwaysSouthOps.size)
        assertEquals(2, MaryAirportCatalog.runwaysNorthOps.size)
        assertTrue(MaryAirportCatalog.trafficPatterns.size >= 3)
        assertTrue(MaryAirportCatalog.scenarios.size >= 5)
        assertTrue(MaryAirportCatalog.scenarios.all { s -> s.choices.any { it.isOptimal } })
    }

    @Test
    fun emergencyScenarioGenerator_generatesValidRandomizedIncidents() {
        val types = com.example.domain.EmergencyType.entries
        val generated = types.map { eType ->
            com.example.domain.EmergencyScenarioGenerator.generate(
                preferredType = eType,
                random = kotlin.random.Random(42)
            )
        }
        assertEquals(6, generated.size)
        assertTrue(generated.all { it.choices.size >= 3 })
        assertTrue(generated.all { g -> g.choices.count { it.isOptimal } == 1 })
        assertTrue(generated.all { it.criticalChecklistTk.isNotEmpty() })
        assertTrue(generated.all { it.briefingTk.contains(it.callsign) })
    }
}
