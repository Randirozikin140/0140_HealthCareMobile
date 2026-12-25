package com.example.healthcaremobile.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.healthcaremobile.LocalAppContainer
import com.example.healthcaremobile.data.AppointmentDto
import com.example.healthcaremobile.ui.components.AppointmentCardShimmer
import com.example.healthcaremobile.ui.components.ConfirmDialog
import com.example.healthcaremobile.ui.components.DoctorCard
import com.example.healthcaremobile.ui.components.DoctorCardShimmer
import com.example.healthcaremobile.ui.components.EmptyState
import com.example.healthcaremobile.ui.components.ErrorBanner
import com.example.healthcaremobile.ui.components.InitialsAvatar
import com.example.healthcaremobile.ui.components.NavTabItem
import com.example.healthcaremobile.ui.components.OnResume
import com.example.healthcaremobile.ui.components.PatientBottomNavBar
import com.example.healthcaremobile.ui.components.SafetyNote
import com.example.healthcaremobile.ui.components.SpecialtyIconTile
import com.example.healthcaremobile.ui.components.formatTanggal
import com.example.healthcaremobile.ui.components.formatTanggalPendek
import com.example.healthcaremobile.ui.components.isAktif
import com.example.healthcaremobile.ui.components.polyclinicIcon
import com.example.healthcaremobile.ui.theme.CardBorder
import com.example.healthcaremobile.ui.theme.DangerRed
import com.example.healthcaremobile.ui.theme.EmeraldBright
import com.example.healthcaremobile.ui.theme.EmeraldDark
import com.example.healthcaremobile.ui.theme.EmeraldPrimary
import com.example.healthcaremobile.ui.theme.InkPrimary
import com.example.healthcaremobile.ui.theme.InkSecondary
import com.example.healthcaremobile.ui.theme.ScreenBackground
import com.example.healthcaremobile.ui.theme.SoftMint
import com.example.healthcaremobile.ui.theme.TabularTimeChip
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.launch

@Composable
fun PatientHomeScreen(
    onBook: (Long?) -> Unit,
    onOpenRecord: (Long) -> Unit,
    onOpenRecordsList: () -> Unit,
) {
    val container = LocalAppContainer.current
    val session by container.session.session.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    val appointments: AppointmentListViewModel = viewModel(
        factory = viewModelFactory { initializer { AppointmentListViewModel(container.appointments) } },
    )
    val catalog: CatalogViewModel = viewModel(
        factory = viewModelFactory { initializer { CatalogViewModel(container.catalog) } },
    )
    val records: RecordListViewModel = viewModel(
        factory = viewModelFactory { initializer { RecordListViewModel(container.records) } },
    )
    val profile: ProfileViewModel = viewModel(
        factory = viewModelFactory { initializer { ProfileViewModel(container.users) } },
    )

    val apptState by appointments.state.collectAsStateWithLifecycle()
    val catalogState by catalog.state.collectAsStateWithLifecycle()
    val recState by records.state.collectAsStateWithLifecycle()
    val profState by profile.state.collectAsStateWithLifecycle()

    var tab by rememberSaveable { mutableIntStateOf(0) }
    var pendingCancel by remember { mutableStateOf<AppointmentDto?>(null) }

    OnResume {
        appointments.refresh()
        catalog.refresh()
        records.refresh()
    }

    val navItems = remember {
        listOf(
            NavTabItem("Beranda", Icons.Rounded.Home, Icons.Outlined.Home),
            NavTabItem("Dokter", Icons.Rounded.MedicalServices, Icons.Outlined.MedicalServices),
            NavTabItem("Janji", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
            NavTabItem("Profil", Icons.Rounded.Person, Icons.Outlined.Person),
        )
    }

    Scaffold(
        containerColor = ScreenBackground,
        bottomBar = {
            PatientBottomNavBar(
                selectedTab = tab,
                items = navItems,
                onTabSelected = { tab = it },
                onCenterAction = { onBook(null) },
            )
        },
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (tab) {
                0 -> PatientDashboardTab(
                    name = session?.user?.nama ?: "",
                    upcoming = apptState.items.filter { isAktif(it.status) },
                    catalogState = catalogState,
                    onSearchClick = { tab = 1 },
                    onOpenRecords = onOpenRecordsList,
                    onSelectPolyclinic = { poliId ->
                        catalog.selectPolyclinic(poliId)
                        tab = 1
                    },
                    onBook = onBook,
                    onSeeAllDoctors = { tab = 1 },
                    onSeeAllAppointments = { tab = 2 },
                )
                1 -> FindDoctorTab(
                    state = catalogState,
                    onQueryChange = catalog::onQueryChange,
                    onSelectPolyclinic = catalog::selectPolyclinic,
                    onRetry = catalog::refresh,
                    onBookDoctor = { doctorId -> onBook(doctorId) },
                )
                2 -> PatientAppointmentsTab(
                    state = apptState,
                    onRetry = appointments::refresh,
                    onCancelRequest = { pendingCancel = it },
                    onBookNew = { onBook(null) },
                )
                else -> ProfileTab(
                    sessionUser = session?.user,
                    state = profState,
                    appointmentCount = apptState.items.size,
                    recordCount = recState.items.size,
                    onOpenRecords = onOpenRecordsList,
                    onLogout = { scope.launch { container.auth.logout() } },
                )
            }
        }
    }

    pendingCancel?.let { target ->
        ConfirmDialog(
            title = "Batalkan janji temu?",
            message = "Janji dengan ${target.dokter.nama} pada ${formatTanggal(target.tanggal)} pukul ${target.jamMulai.take(5)} WIB akan dibatalkan.",
            confirmLabel = "Ya, batalkan",
            onConfirm = {
                appointments.cancel(target.idAppointment)
                pendingCancel = null
            },
            onDismiss = { pendingCancel = null },
        )
    }
}

@Composable
private fun PatientDashboardTab(
    name: String,
    upcoming: List<AppointmentDto>,
    catalogState: CatalogViewModel.UiState,
    onSearchClick: () -> Unit,
    onOpenRecords: () -> Unit,
    onSelectPolyclinic: (Int) -> Unit,
    onBook: (Long?) -> Unit,
    onSeeAllDoctors: () -> Unit,
    onSeeAllAppointments: () -> Unit,
) {
    val firstName = name.substringBefore(" ").ifBlank { "Pasien" }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Header sapaan personal + avatar + quick icons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                InitialsAvatar(name = name.ifBlank { "Pasien" }, size = 46.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Selamat datang,",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                    )
                    Text(
                        "Halo, $firstName",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, CardBorder, CircleShape)
                        .clickable(onClick = onSearchClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = "Cari dokter", tint = InkPrimary, modifier = Modifier.size(20.dp))
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, CardBorder, CircleShape)
                        .clickable(onClick = onOpenRecords),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.Description, contentDescription = "Rekam medis", tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
                }
            }
        }

        // Prominent Emerald Clinic Banner / Upcoming Appointment Card
        item {
            val next = upcoming.firstOrNull()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(EmeraldDark, EmeraldPrimary, EmeraldBright)))
                    .padding(20.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (next != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(color = Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(50)) {
                                Text(
                                    "Janji Temu Terdekat",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            Text(
                                next.status,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.9f),
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        Text(
                            next.dokter.nama,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "${next.dokter.namaSpesialisasi} · ${next.dokter.namaPoliklinik}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Text(
                                "${formatTanggalPendek(next.tanggal)} · ${next.jamMulai.take(5)}–${next.jamSelesai.take(5)} WIB",
                                style = TabularTimeChip,
                                color = Color.White,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(
                                onClick = onSeeAllAppointments,
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                            ) {
                                Text(
                                    "Lihat Jadwal",
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Surface(
                                onClick = { onBook(null) },
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.18f),
                            ) {
                                Text(
                                    "Booking Baru",
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    } else {
                        Text(
                            "Sedang mencari\ndokter yang tepat?",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "Pesan jadwal konsultasi klinik dengan mudah dan akses rekam medis digital Anda.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f),
                        )
                        Spacer(Modifier.height(2.dp))
                        Surface(
                            onClick = { onBook(null) },
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White,
                        ) {
                            Text(
                                "Buat Janji Sekarang",
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        // Pill Search Shortcut Bar
        item {
            Surface(
                onClick = onSearchClick,
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
                    Text(
                        "Cari dokter, spesialis, atau poliklinik…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                    )
                }
            }
        }

        // Polyclinic horizontal categories (gaya gambar referensi)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Cari Dokter & Poli", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = InkPrimary)
                    Text(
                        "Lihat Semua",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable(onClick = onSeeAllDoctors),
                    )
                }
                if (catalogState.polyclinics.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(catalogState.polyclinics, key = { it.idPolyclinic }) { poli ->
                            SpecialtyIconTile(
                                label = poli.nama,
                                icon = polyclinicIcon(poli.nama),
                                onClick = { onSelectPolyclinic(poli.idPolyclinic) },
                                modifier = Modifier.width(78.dp),
                            )
                        }
                    }
                }
            }
        }

        // Popular Doctors section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Dokter Populer", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = InkPrimary)
                Text(
                    "Lihat Semua",
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldPrimary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable(onClick = onSeeAllDoctors),
                )
            }
        }

        catalogState.error?.let { msg ->
            item { ErrorBanner(msg) }
        }

        if (catalogState.loading && catalogState.doctors.isEmpty()) {
            items(3) { DoctorCardShimmer() }
        } else {
            items(catalogState.doctors.take(4), key = { it.idDoctor }) { doctor ->
                DoctorCard(
                    name = doctor.nama,
                    specialization = doctor.spesialisasi.nama,
                    polyclinic = doctor.poliklinik.nama,
                    experienceYears = doctor.pengalamanTahun,
                    actionLabel = "Buat Janji",
                    onAction = { onBook(doctor.idDoctor) },
                )
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            SafetyNote()
        }
    }
}

@Composable
private fun PatientAppointmentsTab(
    state: AppointmentListViewModel.UiState,
    onRetry: () -> Unit,
    onCancelRequest: (AppointmentDto) -> Unit,
    onBookNew: () -> Unit,
) {
    // Pill Tabs sesuai gambar referensi: Riwayat / Mendatang / Dibatalkan
    val tabs = listOf("Riwayat", "Mendatang", "Dibatalkan")
    var selectedTab by rememberSaveable { mutableIntStateOf(1) }

    val filtered = remember(state.items, selectedTab) {
        when (selectedTab) {
            0 -> state.items.filter { it.status == "Selesai" }
            1 -> state.items.filter { isAktif(it.status) }
            else -> state.items.filter { it.status == "Dibatalkan" }
        }
    }

    val todayIso = remember { LocalDate.now(ZoneId.of("Asia/Jakarta")).toString() }
    val tomorrowIso = remember { LocalDate.now(ZoneId.of("Asia/Jakarta")).plusDays(1).toString() }
    val grouped = remember(filtered) {
        filtered.groupBy { item ->
            when (item.tanggal.take(10)) {
                todayIso -> "Hari Ini"
                tomorrowIso -> "Besok"
                else -> formatTanggal(item.tanggal)
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Janji Temu", style = MaterialTheme.typography.headlineMedium, color = InkPrimary)
                // Pill Segmented Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(SoftMint)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    tabs.forEachIndexed { index, title ->
                        val active = index == selectedTab
                        val bg by animateColorAsState(if (active) EmeraldPrimary else Color.Transparent, label = "apptTabBg")
                        val fg by animateColorAsState(if (active) Color.White else InkSecondary, label = "apptTabFg")
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(bg)
                                .clickable { selectedTab = index }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                title,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = fg,
                            )
                        }
                    }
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
        state.error?.let { msg -> item { ErrorBanner(msg, onRetry = onRetry) } }

        if (state.loading && state.items.isEmpty()) {
            items(3) { AppointmentCardShimmer() }
        } else if (filtered.isEmpty() && state.error == null) {
            item {
                EmptyState(
                    title = "Belum ada janji ${tabs[selectedTab].lowercase()}",
                    message = if (selectedTab == 1) "Pilih dokter dan jadwal konsultasi yang sesuai untuk Anda." else "Daftar janji temu pada kategori ini masih kosong.",
                    icon = Icons.Outlined.EventNote,
                    actionLabel = if (selectedTab == 1) "Buat Janji" else null,
                    onAction = if (selectedTab == 1) onBookNew else null,
                )
            }
        } else {
            grouped.forEach { (section, list) ->
                item(key = "header-$section") {
                    Text(
                        section,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkSecondary,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                items(list, key = { it.idAppointment }) { item ->
                    AppointmentCard(
                        item = item,
                        party = item.dokter.nama,
                        subtitle = "${item.dokter.namaSpesialisasi} · ${item.dokter.namaPoliklinik}",
                    ) {
                        if (isAktif(item.status)) {
                            TextButton(onClick = { onCancelRequest(item) }) {
                                Text("Batalkan", color = DangerRed, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
