package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.preferences.UserPreferences
import com.example.ui.components.PulseCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.VolleyTheme

@Composable
fun ProfileScreen(
  prefs: UserPreferences,
  onSaveProfile: (name: String, role: String, email: String, phone: String, bio: String, photoUri: String?) -> Unit,
) {
  var name by remember(prefs.coachName) { mutableStateOf(prefs.coachName) }
  var role by remember(prefs.coachRole) { mutableStateOf(prefs.coachRole) }
  var email by remember(prefs.coachEmail) { mutableStateOf(prefs.coachEmail) }
  var phone by remember(prefs.coachPhone) { mutableStateOf(prefs.coachPhone) }
  var bio by remember(prefs.coachBio) { mutableStateOf(prefs.coachBio) }
  var photoUri by remember(prefs.coachPhotoUri) { mutableStateOf(prefs.coachPhotoUri) }

  val photoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
    onResult = { uri -> if (uri != null) photoUri = uri.toString() },
  )

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      SectionHeader(title = "Mi Perfil de Entrenador")
    }
    item {
      PulseCard {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .fillMaxWidth()
            .clickable {
              photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
        ) {
          Box(
            modifier = Modifier
              .size(68.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
          ) {
            if (!photoUri.isNullOrBlank()) {
              AsyncImage(
                model = Uri.parse(photoUri),
                contentDescription = "Foto de perfil",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(CircleShape),
              )
            } else {
              Icon(Icons.Default.Person, contentDescription = "Perfil", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp))
            }
          }
          Spacer(Modifier.width(14.dp))
          Column {
            Text(name.ifBlank { "Entrenador" }, style = MaterialTheme.typography.titleMedium)
            Text("Tocar para cambiar fotografía", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
          }
        }

        Spacer(Modifier.height(14.dp))
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre completo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Cargo / Licencia") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Correo electrónico") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Teléfono") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Experiencia / Notas") }, maxLines = 4, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(14.dp))
        Button(
          onClick = { onSaveProfile(name.trim(), role.trim(), email.trim(), phone.trim(), bio.trim(), photoUri) },
          modifier = Modifier.fillMaxWidth().testTag("save_profile_button"),
        ) {
          Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Guardar Perfil")
        }
      }
    }
  }
}

@Composable
fun SettingsScreen(
  prefs: UserPreferences,
  onSaveSettings: (
    isDarkTheme: Boolean,
    notificationsEnabled: Boolean,
    defaultSetsToWin: Int,
    defaultPointsPerSet: Int,
    defaultDecidingSetPoints: Int,
    defaultMaxSubsPerSet: Int,
    defaultMaxLiberos: Int,
    useMetricUnits: Boolean,
    statsDecimals: Int,
    showZoneLabelsOnCourt: Boolean,
  ) -> Unit,
  onExportBackup: () -> Unit,
  onRestoreBackup: (Uri) -> Unit,
) {
  var isDark by remember(prefs.isDarkTheme) { mutableStateOf(prefs.isDarkTheme) }
  var notifications by remember(prefs.notificationsEnabled) { mutableStateOf(prefs.notificationsEnabled) }
  var setsToWin by remember(prefs.defaultSetsToWin) { mutableStateOf(prefs.defaultSetsToWin.toString()) }
  var pointsPerSet by remember(prefs.defaultPointsPerSet) { mutableStateOf(prefs.defaultPointsPerSet.toString()) }
  var decidingPoints by remember(prefs.defaultDecidingSetPoints) { mutableStateOf(prefs.defaultDecidingSetPoints.toString()) }
  var maxSubs by remember(prefs.defaultMaxSubsPerSet) { mutableStateOf(prefs.defaultMaxSubsPerSet.toString()) }
  var maxLiberos by remember(prefs.defaultMaxLiberos) { mutableStateOf(prefs.defaultMaxLiberos.toString()) }
  var useMetric by remember(prefs.useMetricUnits) { mutableStateOf(prefs.useMetricUnits) }
  var decimals by remember(prefs.statsDecimals) { mutableIntStateOf(prefs.statsDecimals) }
  var showZoneLabels by remember(prefs.showZoneLabelsOnCourt) { mutableStateOf(prefs.showZoneLabelsOnCourt) }

  val restoreLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
    onResult = { uri -> if (uri != null) onRestoreBackup(uri) },
  )

  fun commit() {
    onSaveSettings(
      isDark,
      notifications,
      (setsToWin.toIntOrNull() ?: 3).coerceIn(1, 5),
      (pointsPerSet.toIntOrNull() ?: 25).coerceIn(10, 50),
      (decidingPoints.toIntOrNull() ?: 15).coerceIn(5, 30),
      (maxSubs.toIntOrNull() ?: 6).coerceIn(1, 18),
      (maxLiberos.toIntOrNull() ?: 1).coerceIn(1, 2),
      useMetric,
      decimals.coerceIn(0, 2),
      showZoneLabels,
    )
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item { SectionHeader(title = "Configuración de VolleyPulse") }

    item {
      PulseCard {
        Text("Apariencia y Preferencias", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        SettingsToggleRow("Tema Oscuro (Arena)", isDark) { isDark = it }
        SettingsToggleRow("Mostrar etiquetas Z1–Z6 en cancha", showZoneLabels) { showZoneLabels = it }
        SettingsToggleRow("Alertas de partido y entrenamientos", notifications) { notifications = it }
        SettingsToggleRow("Unidades métricas (cm / kg)", useMetric) { useMetric = it }

        Spacer(Modifier.height(8.dp))
        Text("Decimales en porcentajes estadísticos", style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
          listOf(0, 1, 2).forEach { d ->
            FilterChip(selected = decimals == d, onClick = { decimals = d }, label = { Text("$d dec.") })
          }
        }
      }
    }

    item {
      PulseCard {
        Text("Reglas de Competición por Defecto", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = setsToWin,
            onValueChange = { setsToWin = it.filter(Char::isDigit) },
            label = { Text("Sets a ganar") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = pointsPerSet,
            onValueChange = { pointsPerSet = it.filter(Char::isDigit) },
            label = { Text("Puntos / Set") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = decidingPoints,
            onValueChange = { decidingPoints = it.filter(Char::isDigit) },
            label = { Text("Set decisivo") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = maxSubs,
            onValueChange = { maxSubs = it.filter(Char::isDigit) },
            label = { Text("Cambios / Set") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
          value = maxLiberos,
          onValueChange = { maxLiberos = it.filter(Char::isDigit) },
          label = { Text("Máx. Líberos simultáneos (1 o 2)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        Button(
          onClick = { commit() },
          modifier = Modifier.fillMaxWidth().testTag("save_settings_button"),
        ) {
          Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Guardar Configuración")
        }
      }
    }

    item {
      PulseCard {
        Text("Copia de Seguridad Local (Offline)", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(
          "Exporta todos tus equipos, jugadores, partidos, eventos, jugadas y entrenamientos en un archivo JSON local o restaura desde un respaldo previo.",
          style = MaterialTheme.typography.bodySmall,
          color = VolleyTheme.colors.textMuted,
        )
        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Button(onClick = onExportBackup, modifier = Modifier.weight(1f).testTag("export_backup_button")) {
            Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Exportar")
          }
          OutlinedButton(
            onClick = { restoreLauncher.launch(arrayOf("application/json", "*/*")) },
            modifier = Modifier.weight(1f).testTag("restore_backup_button"),
          ) {
            Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Restaurar")
          }
        }
      }
      Spacer(Modifier.height(24.dp))
    }
  }
}

@Composable
private fun SettingsToggleRow(
  label: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    Switch(checked = checked, onCheckedChange = onCheckedChange)
  }
}
