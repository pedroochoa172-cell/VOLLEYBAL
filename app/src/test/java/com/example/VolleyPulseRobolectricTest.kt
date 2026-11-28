package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.export.BackupManager
import com.example.data.export.ExportManager
import com.example.data.export.ReportDocumentData
import com.example.data.export.ReportTable
import com.example.data.local.AppDatabase
import com.example.data.local.MatchEntity
import com.example.data.local.MatchEventEntity
import com.example.data.local.PlayerEntity
import com.example.data.local.TeamEntity
import com.example.data.repository.VolleyPulseRepository
import com.example.domain.logic.CourtState
import com.example.domain.model.ActionCategory
import com.example.domain.model.ActionOutcome
import com.example.domain.model.CourtZone
import com.example.domain.model.DominantHand
import com.example.domain.model.MatchStatus
import com.example.domain.model.NormalizedPoint
import com.example.domain.model.PlayerPosition
import com.example.domain.model.PlayerStatus
import com.example.domain.model.RotationNumber
import com.example.ui.components.VolleyballCourt
import com.example.ui.theme.VolleyPulseTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VolleyPulseRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private lateinit var context: Context
  private lateinit var db: AppDatabase
  private lateinit var repository: VolleyPulseRepository

  @Before
  fun setup() {
    context = ApplicationProvider.getApplicationContext()
    db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    repository = VolleyPulseRepository(db.volleyPulseDao())
  }

  @After
  fun teardown() {
    db.close()
  }

  @Test
  fun `room persistence and backup export roundtrip`() = runTest {
    val teamId = repository.createTeam(
      TeamEntity(
        name = "Pulse Club",
        category = "Mayor",
        branch = "Femenino",
        season = "2026",
        coachName = "Coach A",
      )
    )
    val playerId = repository.savePlayer(
      PlayerEntity(
        teamId = teamId,
        fullName = "Ana Gómez",
        jerseyNumber = 7,
        age = 21,
        heightCm = 179,
        weightKg = 68,
        primaryPosition = PlayerPosition.COLOCADOR.name,
        dominantHand = DominantHand.DERECHA.name,
        status = PlayerStatus.TITULAR.name,
        isCaptain = true,
      )
    )
    val matchId = repository.createMatch(
      MatchEntity(
        teamId = teamId,
        opponentName = "Tigres",
        status = MatchStatus.EN_VIVO.name,
      )
    )
    repository.insertMatchEvent(
      MatchEventEntity(
        matchId = matchId,
        setNumber = 1,
        teamId = teamId,
        playerId = playerId,
        rotationNumber = "R1",
        zone = "Z2",
        actionCategory = ActionCategory.ATAQUE.name,
        actionOutcome = ActionOutcome.ATAQUE_PUNTO.name,
        coordX = 0.8f,
        coordY = 0.25f,
        ourScoreAfter = 1,
        opponentScoreAfter = 0,
        isOurServeBefore = true,
      )
    )

    val teams = repository.allTeams.first()
    val players = repository.playersForTeam(teamId).first()
    val events = repository.eventsForMatch(matchId).first()
    assertEquals(1, teams.size)
    assertEquals("Pulse Club", teams.first().name)
    assertEquals(1, players.size)
    assertEquals(1, events.size)

    val backupJson = BackupManager.createFullBackupJson(db.volleyPulseDao())
    assertTrue(backupJson.contains("Pulse Club"))
    assertTrue(backupJson.contains("Ana Gómez"))
  }

  @Test
  fun `court state json encode decode preserves rotation and assignments`() {
    val state = CourtState(
      zoneAssignments = mapOf(CourtZone.Z1 to 10L, CourtZone.Z4 to 20L),
      rotation = RotationNumber.R3,
      setterId = 10L,
      captainId = 20L,
      subsUsedThisSet = 2,
    )
    val json = VolleyPulseRepository.encodeCourtState(state)
    val decoded = VolleyPulseRepository.decodeCourtState(json)
    assertEquals(RotationNumber.R3, decoded.rotation)
    assertEquals(10L, decoded.zoneAssignments[CourtZone.Z1])
    assertEquals(20L, decoded.zoneAssignments[CourtZone.Z4])
    assertEquals(10L, decoded.setterId)
    assertEquals(20L, decoded.captainId)
    assertEquals(2, decoded.subsUsedThisSet)
  }

  @Test
  fun `export manager generates valid pdf csv json and png files`() {
    val doc = ReportDocumentData(
      title = "Reporte de Prueba",
      subtitle = "Test",
      teamName = "Pulse Club",
      kpis = listOf("Puntos" to "25"),
      tables = listOf(ReportTable("Tabla", listOf("Col1", "Col2"), listOf(listOf("A", "1")))),
    )
    val pdf = ExportManager.exportPdf(context, "test_rep", doc)
    val csv = ExportManager.exportCsv(context, "test_rep", doc)
    val json = ExportManager.exportJson(context, "test_rep", "{\"ok\":true}")
    val png = ExportManager.exportHeatmapPng(
      context,
      "test_map",
      "Mapa",
      listOf(
        MatchEventEntity(1, 1, 1, 1, 1L, "R1", "Z4", ActionCategory.ATAQUE.name, ActionOutcome.ATAQUE_PUNTO.name, 0.3f, 0.3f, 1, 0, true)
      ),
    )

    assertTrue(pdf.exists() && pdf.length() > 100)
    assertTrue(csv.exists() && csv.readText().contains("Reporte de Prueba"))
    assertTrue(json.exists() && json.readText().contains("ok"))
    assertTrue(png.exists() && png.length() > 100)
  }

  @Test
  fun `volleyball court renders all six zones and player avatars`() {
    val player1 = PlayerEntity(
      id = 1L,
      teamId = 1L,
      fullName = "Lucía Vega",
      jerseyNumber = 12,
      age = 20,
      heightCm = 178,
      weightKg = 66,
      primaryPosition = PlayerPosition.COLOCADOR.name,
      dominantHand = DominantHand.DERECHA.name,
      status = PlayerStatus.TITULAR.name,
    )
    val state = CourtState(
      zoneAssignments = mapOf(CourtZone.Z1 to 1L),
      setterId = 1L,
    )
    composeTestRule.setContent {
      VolleyPulseTheme {
        VolleyballCourt(
          courtState = state,
          players = listOf(player1),
          customCoordinates = mapOf(CourtZone.Z1 to NormalizedPoint(0.75f, 0.70f)),
        )
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("volleyball_court_canvas").assertIsDisplayed()
    CourtZone.entries.forEach { z ->
      composeTestRule.onNodeWithTag("court_zone_${z.code}").assertIsDisplayed()
    }
    composeTestRule.onNodeWithText("#12 Lucía", substring = true).assertIsDisplayed()
  }
}
