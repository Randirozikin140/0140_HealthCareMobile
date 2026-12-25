package com.example.healthcaremobile.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
import com.example.healthcaremobile.ui.components.AppTextField
import com.example.healthcaremobile.ui.components.AppointmentStatusBadge
import com.example.healthcaremobile.ui.components.ErrorBanner
import com.example.healthcaremobile.ui.components.InitialsAvatar
import com.example.healthcaremobile.ui.components.OnResume
import com.example.healthcaremobile.ui.components.SoftCard
import com.example.healthcaremobile.ui.components.formatTanggalPendek
import com.example.healthcaremobile.ui.theme.EmeraldBright
import com.example.healthcaremobile.ui.theme.EmeraldPrimary
import com.example.healthcaremobile.ui.theme.InkPrimary
import com.example.healthcaremobile.ui.theme.InkSecondary
import com.example.healthcaremobile.ui.theme.ScreenBackground
import com.example.healthcaremobile.ui.theme.SoftMint
import com.example.healthcaremobile.ui.theme.TabularTimeLarge
import kotlinx.coroutines.launch

// Admin: Ringkasan, Janji Temu, Kelola Master Data (Dokter, Poliklinik, Pasien), Profil.
// Admin TIDAK memiliki akses ke isi klinis rekam medis (sesuai SRS 2.3).
@Composable
fun AdminHomeScreen() {
    val container = LocalAppContainer.current
    val session by container.session.session.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    val summary: AdminSummaryViewModel = viewModel(
        factory = viewModelFactory { initializer { AdminSummaryViewModel(container.admin) } },
    )
    val appointments: AppointmentListViewModel = viewModel(
        factory = viewModelFactory { initializer { AppointmentListViewModel(container.appointments) } },
    )
    val profile: ProfileViewModel = viewModel(
        factory = viewModelFactory { initializer { ProfileViewModel(container.users) } },
    )

    val sumState by summary.state.collectAsStateWithLifecycle()
    val apptState by appointments.state.collectAsStateWithLifecycle()
    val profState by profile.state.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }

    OnResume {
        summary.refresh()
        appointments.refresh()
    }

    Scaffold(
        containerColor = ScreenBackground,
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 0.dp) {
                BottomItem(selected = tab == 0, label = "Ringkasan", icon = Icons.Outlined.Home) { tab = 0 }
                BottomItem(selected = tab == 1, label = "Janji", icon = Icons.Outlined.DateRange) { tab = 1 }
                BottomItem(selected = tab == 2, label = "Master", icon = Icons.Outlined.AdminPanelSettings) { tab = 2 }
                BottomItem(selected = tab == 3, label = "Profil", icon = Icons.Outlined.Person) { tab = 3 }
            }
        },
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (tab) {
                0 -> AdminSummaryTab(state = sumState, onRetry = summary::refresh)
                1 -> AppointmentList(
                    state = apptState,
                    header = {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Pemantauan Janji Temu", style = MaterialTheme.typography.headlineMedium, color = InkPrimary)
                            Text("Seluruh jadwal konsultasi klinik.", style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                        }
                    },
                    emptyTitle = "Belum ada janji temu",
                    emptyMessage = "Janji temu yang dibuat pasien akan tampil di sini.",
                    onRetry = appointments::refresh,
                    partyLabel = { "${it.pasien.nama} → ${it.dokter.nama}" },
                    subtitleLabel = { it.dokter.namaPoliklinik },
                    itemActions = { _ -> },
                )
                2 -> AdminMasterDataTab(
                    state = sumState,
                    onToggleDoctor = summary::toggleDoctor,
                    onAddPolyclinic = summary::addPolyclinic,
                )
                else -> ProfileTab(
                    sessionUser = session?.user,
                    state = profState,
                    appointmentCount = apptState.items.size,
                    onLogout = { scope.launch { container.auth.logout() } },
                )
            }
        }
    }
}

@Composable
private fun AdminSummaryTab(state: AdminSummaryViewModel.UiState, onRetry: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(listOf(EmeraldPrimary, EmeraldBright)),
                        RoundedCornerShape(22.dp),
                    )
                    .padding(20.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Dashboard Admin", style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        "Kelola data master dokter, poliklinik, pasien, dan pantau operasional harian.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f),
                    )
                }
            }
        }
        state.error?.let { msg -> item { ErrorBanner(msg, onRetry = onRetry) } }
        state.summary?.let { s ->
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatTile("Pasien Terdaftar", s.pasien.toString(), Modifier.weight(1f))
                    StatTile("Dokter Aktif", s.dokter.toString(), Modifier.weight(1f))
                }
            }
            item {
                SoftCard {
                    Text(
                        "Janji Temu ${formatTanggalPendek(s.tanggal)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    s.janjiPerStatus.forEach { (status, jumlah) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AppointmentStatusBadge(status)
                            Spacer(Modifier.weight(1f))
                            Text(jumlah.toString(), style = TabularTimeLarge, color = InkPrimary)
                        }
                    }
                }
            }
        }
        item {
            Surface(color = SoftMint, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Catatan Keamanan: Admin hanya mengelola data master dan akun. Isi klinis rekam medis dilindungi di backend dan hanya dapat diakses dokter penanggung jawab serta pasien yang berwenang.",
                    modifier = Modifier.padding(14.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
            }
        }
    }
}

@Composable
private fun AdminMasterDataTab(
    state: AdminSummaryViewModel.UiState,
    onToggleDoctor: (Long, Boolean) -> Unit,
    onAddPolyclinic: (String, String) -> Unit,
) {
    var section by rememberSaveable { mutableIntStateOf(0) }
    var showAddPoli by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Data Master", style = MaterialTheme.typography.headlineMedium, color = InkPrimary)
                if (section == 1) {
                    TextButton(onClick = { showAddPoli = true }) {
                        Text("+ Tambah Poli", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Dokter", "Poliklinik", "Pasien").forEachIndexed { idx, label ->
                    FilterChip(
                        selected = section == idx,
                        onClick = { section = idx },
                        label = { Text(label) },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color.White,
                            containerColor = SoftMint,
                            labelColor = InkPrimary,
                        ),
                        border = null,
                    )
                }
            }
        }
        state.message?.let { msg ->
            item {
                Surface(color = SoftMint, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(msg, modifier = Modifier.padding(12.dp), color = EmeraldPrimary, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        when (section) {
            0 -> items(state.doctors, key = { it.idDoctor }) { doc ->
                SoftCard(contentPadding = 14.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        InitialsAvatar(name = doc.nama, size = 46.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(doc.nama, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${doc.namaSpesialisasi} · ${doc.namaPoliklinik}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                            Text("STR: ${doc.nomorLisensi}", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        }
                        Switch(
                            checked = doc.statusAktif == 1,
                            onCheckedChange = { onToggleDoctor(doc.idDoctor, it) },
                            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary),
                        )
                    }
                }
            }
            1 -> items(state.polyclinics, key = { it.idPolyclinic }) { poli ->
                SoftCard(contentPadding = 14.dp) {
                    Text(poli.nama, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(poli.deskripsi ?: "Tidak ada deskripsi", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                }
            }
            else -> items(state.patients, key = { it.idPatient }) { pat ->
                SoftCard(contentPadding = 14.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        InitialsAvatar(name = pat.nama, size = 44.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(pat.nama, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(pat.email, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                            Text("Telp: ${pat.nomorTelepon ?: "-"} · Gol. Darah: ${pat.golonganDarah ?: "-"}", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        }
                    }
                }
            }
        }
    }

    if (showAddPoli) {
        var nama by remember { mutableStateOf("") }
        var deskripsi by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddPoli = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(22.dp),
            title = { Text("Tambah Poliklinik", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppTextField(value = nama, onValueChange = { nama = it }, label = "Nama poliklinik")
                    AppTextField(value = deskripsi, onValueChange = { deskripsi = it }, label = "Deskripsi", singleLine = false, minLines = 2)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (nama.trim().length >= 2) {
                            onAddPolyclinic(nama, deskripsi)
                            showAddPoli = false
                        }
                    },
                ) { Text("Simpan", color = EmeraldPrimary, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showAddPoli = false }) { Text("Batal", color = InkSecondary) }
            },
        )
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier) {
    SoftCard(modifier = modifier) {
        Text(value, style = TabularTimeLarge.copy(fontSize = MaterialTheme.typography.displaySmall.fontSize), color = EmeraldPrimary)
        Text(label, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
    }
}
