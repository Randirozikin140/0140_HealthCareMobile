package com.example.healthcaremobile.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.healthcaremobile.LocalAppContainer
import com.example.healthcaremobile.data.AppointmentDto
import com.example.healthcaremobile.ui.components.OnResume
import com.example.healthcaremobile.ui.theme.EmeraldBright
import com.example.healthcaremobile.ui.theme.EmeraldPrimary
import com.example.healthcaremobile.ui.theme.ScreenBackground
import com.example.healthcaremobile.ui.theme.SoftMint
import com.example.healthcaremobile.ui.theme.TabularTimeLarge
import kotlinx.coroutines.launch

@Composable
fun DoctorHomeScreen(onFillRecord: (Long) -> Unit, onOpenRecord: (Long) -> Unit) {
    val container = LocalAppContainer.current
    val session by container.session.session.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    val appointments: AppointmentListViewModel = viewModel(
        factory = viewModelFactory { initializer { AppointmentListViewModel(container.appointments) } },
    )
    val records: RecordListViewModel = viewModel(
        factory = viewModelFactory { initializer { RecordListViewModel(container.records) } },
    )
    val profile: ProfileViewModel = viewModel(
        factory = viewModelFactory { initializer { ProfileViewModel(container.users) } },
    )

    val apptState by appointments.state.collectAsStateWithLifecycle()
    val recState by records.state.collectAsStateWithLifecycle()
    val profState by profile.state.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }

    OnResume {
        appointments.refresh()
        records.refresh()
    }

    Scaffold(
        containerColor = ScreenBackground,
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 0.dp) {
                BottomItem(selected = tab == 0, label = "Jadwal", icon = Icons.Outlined.DateRange) { tab = 0 }
                BottomItem(selected = tab == 1, label = "Rekam Medis", icon = Icons.Outlined.Description) { tab = 1 }
                BottomItem(selected = tab == 2, label = "Profil", icon = Icons.Outlined.Person) { tab = 2 }
            }
        },
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (tab) {
                0 -> AppointmentList(
                    state = apptState,
                    header = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(listOf(EmeraldPrimary, EmeraldBright)),
                                        RoundedCornerShape(22.dp),
                                    )
                                    .padding(18.dp),
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        "Halo, ${session?.user?.nama ?: "Dokter"}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        "Konfirmasi janji baru lalu catat rekam medis pasien yang ditugaskan kepada Anda.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.9f),
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        DoctorStatChip(
                                            "Menunggu",
                                            apptState.items.count { it.status == "Menunggu" },
                                            Modifier.weight(1f),
                                        )
                                        DoctorStatChip(
                                            "Dikonfirmasi",
                                            apptState.items.count { it.status == "Dikonfirmasi" },
                                            Modifier.weight(1f),
                                        )
                                        DoctorStatChip(
                                            "Selesai",
                                            apptState.items.count { it.status == "Selesai" },
                                            Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        }
                    },
                    emptyTitle = "Belum ada janji temu",
                    emptyMessage = "Janji temu yang ditugaskan kepada Anda akan tampil di sini.",
                    onRetry = appointments::refresh,
                    partyLabel = { it.pasien.nama },
                    subtitleLabel = { "Poli ${it.dokter.namaPoliklinik}" },
                    itemActions = { item ->
                        DoctorActions(
                            item = item,
                            onConfirm = { appointments.confirm(item.idAppointment) },
                            onFillRecord = onFillRecord,
                            onOpenRecord = onOpenRecord,
                        )
                    },
                )
                1 -> RecordsList(
                    title = "Rekam Medis Pasien",
                    subtitle = "Catatan pemeriksaan dan resep digital yang Anda tulis.",
                    state = recState,
                    onOpen = onOpenRecord,
                    onRetry = records::refresh,
                    emptyMessage = "Rekam medis yang Anda simpan akan muncul di sini.",
                )
                else -> ProfileTab(
                    sessionUser = session?.user,
                    state = profState,
                    appointmentCount = apptState.items.size,
                    recordCount = recState.items.size,
                    onOpenRecords = { tab = 1 },
                    onLogout = { scope.launch { container.auth.logout() } },
                )
            }
        }
    }
}

@Composable
private fun DoctorStatChip(label: String, count: Int, modifier: Modifier = Modifier) {
    Surface(
        color = Color.White.copy(alpha = 0.2f),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp)) {
            Text(count.toString(), style = TabularTimeLarge, color = Color.White)
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.9f), maxLines = 1)
        }
    }
}

@Composable
private fun RowScope.DoctorActions(
    item: AppointmentDto,
    onConfirm: () -> Unit,
    onFillRecord: (Long) -> Unit,
    onOpenRecord: (Long) -> Unit,
) {
    val recordId = item.idRekamMedis
    when {
        item.status == "Menunggu" -> FilledTonalButton(
            onClick = onConfirm,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.filledTonalButtonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
        ) { Text("Konfirmasi") }
        item.status == "Dikonfirmasi" && recordId == null -> FilledTonalButton(
            onClick = { onFillRecord(item.idAppointment) },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.filledTonalButtonColors(containerColor = SoftMint, contentColor = EmeraldPrimary),
        ) { Text("Isi Rekam Medis", fontWeight = FontWeight.SemiBold) }
        recordId != null -> OutlinedButton(
            onClick = { onOpenRecord(recordId) },
            shape = RoundedCornerShape(12.dp),
        ) { Text("Lihat Rekam Medis", color = EmeraldPrimary) }
    }
}
