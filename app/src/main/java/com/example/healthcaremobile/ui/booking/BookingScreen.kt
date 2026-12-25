package com.example.healthcaremobile.ui.booking

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.healthcaremobile.LocalAppContainer
import com.example.healthcaremobile.data.AppResult
import com.example.healthcaremobile.data.AppointmentRepository
import com.example.healthcaremobile.data.BookAppointmentRequest
import com.example.healthcaremobile.data.CatalogRepository
import com.example.healthcaremobile.data.DoctorDto
import com.example.healthcaremobile.data.PolyclinicDto
import com.example.healthcaremobile.data.SlotDto
import com.example.healthcaremobile.ui.components.AppTextField
import com.example.healthcaremobile.ui.components.AppTopBar
import com.example.healthcaremobile.ui.components.DateStripPicker
import com.example.healthcaremobile.ui.components.DoctorCard
import com.example.healthcaremobile.ui.components.EmptyState
import com.example.healthcaremobile.ui.components.ErrorBanner
import com.example.healthcaremobile.ui.components.InitialsAvatar
import com.example.healthcaremobile.ui.components.PrimaryButton
import com.example.healthcaremobile.ui.components.ShimmerBox
import com.example.healthcaremobile.ui.components.SoftCard
import com.example.healthcaremobile.ui.components.TimeOfDaySelector
import com.example.healthcaremobile.ui.components.TimePeriod
import com.example.healthcaremobile.ui.components.TimeSlotGrid
import com.example.healthcaremobile.ui.components.filterSlotsByPeriod
import com.example.healthcaremobile.ui.components.formatTanggalPendek
import com.example.healthcaremobile.ui.theme.CardBorder
import com.example.healthcaremobile.ui.theme.EmeraldPrimary
import com.example.healthcaremobile.ui.theme.InkPrimary
import com.example.healthcaremobile.ui.theme.InkSecondary
import com.example.healthcaremobile.ui.theme.RatingGold
import com.example.healthcaremobile.ui.theme.ScreenBackground
import com.example.healthcaremobile.ui.theme.SoftMint
import com.example.healthcaremobile.ui.theme.TabularTimeChip
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

fun upcomingDates(days: Int = 14): List<String> {
    val today = LocalDate.now(ZoneId.of("Asia/Jakarta"))
    return (0 until days).map { today.plusDays(it.toLong()).toString() }
}

class BookingViewModel(
    private val catalog: CatalogRepository,
    private val appointments: AppointmentRepository,
    private val initialDoctorId: Long? = null,
) : ViewModel() {
    data class UiState(
        val polyclinics: List<PolyclinicDto> = emptyList(),
        val selectedPoli: PolyclinicDto? = null,
        val doctors: List<DoctorDto> = emptyList(),
        val loadingDoctors: Boolean = false,
        val selectedDoctor: DoctorDto? = null,
        val dates: List<String> = upcomingDates(),
        val selectedDate: String = upcomingDates().first(),
        val slots: List<SlotDto> = emptyList(),
        val loadingSlots: Boolean = false,
        val selectedSlot: SlotDto? = null,
        val keluhan: String = "",
        val submitting: Boolean = false,
        val error: String? = null,
        val done: Boolean = false,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()
    private var slotJob: Job? = null

    init {
        viewModelScope.launch {
            _state.update { it.copy(loadingDoctors = true) }
            val polisRes = catalog.polyclinics()
            val docsRes = catalog.doctors()
            val polis = (polisRes as? AppResult.Ok)?.data.orEmpty()
            val allDocs = (docsRes as? AppResult.Ok)?.data.orEmpty()
            val preselected = initialDoctorId?.let { id -> allDocs.firstOrNull { it.idDoctor == id } }
            val matchedPoli = preselected?.let { doc -> polis.firstOrNull { it.idPolyclinic == doc.poliklinik.idPolyclinic } }
            _state.update {
                it.copy(
                    polyclinics = polis,
                    doctors = allDocs,
                    selectedPoli = matchedPoli,
                    selectedDoctor = preselected,
                    loadingDoctors = false,
                    error = (polisRes as? AppResult.Err)?.message ?: (docsRes as? AppResult.Err)?.message,
                )
            }
            if (preselected != null) loadSlots()
        }
    }

    fun pickPoli(poli: PolyclinicDto?) {
        _state.update {
            it.copy(
                selectedPoli = poli,
                selectedDoctor = null,
                slots = emptyList(),
                selectedSlot = null,
                loadingDoctors = true,
                error = null,
            )
        }
        viewModelScope.launch {
            when (val r = catalog.doctors(idPolyclinic = poli?.idPolyclinic?.toLong())) {
                is AppResult.Ok -> _state.update { it.copy(doctors = r.data, loadingDoctors = false) }
                is AppResult.Err -> _state.update { it.copy(loadingDoctors = false, error = r.message) }
            }
        }
    }

    fun pickDoctor(doctor: DoctorDto) {
        _state.update { it.copy(selectedDoctor = doctor, selectedSlot = null, error = null) }
        loadSlots()
    }

    fun clearDoctor() {
        _state.update { it.copy(selectedDoctor = null, slots = emptyList(), selectedSlot = null, error = null) }
    }

    fun pickDate(date: String) {
        _state.update { it.copy(selectedDate = date, selectedSlot = null, error = null) }
        loadSlots()
    }

    fun pickSlot(slot: SlotDto) {
        _state.update { it.copy(selectedSlot = slot, error = null) }
    }

    fun setKeluhan(text: String) {
        _state.update { it.copy(keluhan = text, error = null) }
    }

    fun submit() {
        val s = _state.value
        val doctor = s.selectedDoctor ?: return
        val slot = s.selectedSlot ?: return
        val text = s.keluhan.trim()
        if (text.length < 3) {
            _state.update { it.copy(error = "Mohon tuliskan keluhan minimal 3 karakter.") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(submitting = true, error = null) }
            val request = BookAppointmentRequest(doctor.idDoctor, s.selectedDate, slot.jamMulai, text)
            when (val r = appointments.book(request)) {
                is AppResult.Ok -> _state.update { it.copy(submitting = false, done = true) }
                is AppResult.Err -> {
                    _state.update { it.copy(submitting = false, error = r.message) }
                    if (r.status == 409 || r.code == "SLOT_TERISI" || r.code == "PASIEN_BENTROK") {
                        loadSlots()
                    }
                }
            }
        }
    }

    private fun loadSlots() {
        val doctor = _state.value.selectedDoctor ?: return
        val date = _state.value.selectedDate
        slotJob?.cancel()
        slotJob = viewModelScope.launch {
            _state.update { it.copy(loadingSlots = true, slots = emptyList(), selectedSlot = null) }
            when (val r = catalog.availability(doctor.idDoctor, date)) {
                is AppResult.Ok -> _state.update { it.copy(loadingSlots = false, slots = r.data.slots) }
                is AppResult.Err -> _state.update { it.copy(loadingSlots = false, error = r.message) }
            }
        }
    }
}

@Composable
fun BookingScreen(initialDoctorId: Long? = null, onDone: () -> Unit) {
    val container = LocalAppContainer.current
    val vm: BookingViewModel = viewModel(
        key = "booking-${initialDoctorId ?: 0}",
        factory = viewModelFactory {
            initializer { BookingViewModel(container.catalog, container.appointments, initialDoctorId) }
        },
    )
    val state by vm.state.collectAsStateWithLifecycle()
    var selectedPeriod by rememberSaveable { mutableStateOf(TimePeriod.PAGI) }

    LaunchedEffect(state.done) {
        if (state.done) onDone()
    }

    val doctor = state.selectedDoctor
    val slot = state.selectedSlot
    val ready = doctor != null && slot != null && state.keluhan.trim().length >= 3
    val filteredSlots = filterSlotsByPeriod(state.slots, selectedPeriod)

    Scaffold(
        containerColor = ScreenBackground,
        topBar = {
            AppTopBar(
                title = if (doctor != null) "Profil Dokter & Booking" else "Buat Janji Temu",
                onBack = onDone,
            )
        },
        bottomBar = {
            // Sticky bottom button sesuai gambar referensi
            if (doctor != null) {
                Surface(
                    color = Color.White,
                    shadowElevation = 12.dp,
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    modifier = Modifier.fillMaxWidth().imePadding(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (slot != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    "Jadwal dipilih",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary,
                                )
                                Text(
                                    "${formatTanggalPendek(state.selectedDate)} · ${slot.jamMulai.take(5)} WIB",
                                    style = TabularTimeChip,
                                    color = EmeraldPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                        PrimaryButton(
                            text = if (slot != null) "Konfirmasi Booking (${slot.jamMulai.take(5)})" else "Pilih Slot Waktu",
                            onClick = vm::submit,
                            enabled = ready,
                            loading = state.submitting,
                        )
                    }
                }
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            state.error?.let { msg -> item { ErrorBanner(msg) } }

            if (doctor == null) {
                // Step 1: Pilih poliklinik & dokter bila belum dipilih
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("1. Filter Poliklinik", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = state.selectedPoli == null,
                                    onClick = { vm.pickPoli(null) },
                                    label = { Text("Semua") },
                                    shape = RoundedCornerShape(50),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldPrimary,
                                        selectedLabelColor = Color.White,
                                        containerColor = SoftMint,
                                    ),
                                    border = null,
                                )
                            }
                            items(state.polyclinics, key = { it.idPolyclinic }) { poli ->
                                FilterChip(
                                    selected = state.selectedPoli?.idPolyclinic == poli.idPolyclinic,
                                    onClick = { vm.pickPoli(poli) },
                                    label = { Text(poli.nama.removePrefix("Poli ")) },
                                    shape = RoundedCornerShape(50),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldPrimary,
                                        selectedLabelColor = Color.White,
                                        containerColor = SoftMint,
                                    ),
                                    border = null,
                                )
                            }
                        }
                    }
                }
                item {
                    Text("2. Pilih Dokter", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                if (state.loadingDoctors) {
                    items(3) { ShimmerBox(Modifier.fillMaxWidth().height(84.dp), RoundedCornerShape(20.dp)) }
                } else if (state.doctors.isEmpty()) {
                    item {
                        EmptyState(
                            title = "Belum ada dokter aktif",
                            message = "Silakan pilih kategori poliklinik lain.",
                        )
                    }
                } else {
                    items(state.doctors, key = { it.idDoctor }) { d ->
                        DoctorCard(
                            name = d.nama,
                            specialization = d.spesialisasi.nama,
                            polyclinic = d.poliklinik.nama,
                            experienceYears = d.pengalamanTahun,
                            actionLabel = "Pilih",
                            onAction = { vm.pickDoctor(d) },
                        )
                    }
                }
            } else {
                // Doctor Profile Card (gaya gambar referensi kanan atas)
                item {
                    SoftCard(contentPadding = 16.dp) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            InitialsAvatar(name = doctor.nama, size = 68.dp, showVerifiedBadge = true)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    doctor.nama,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary,
                                )
                                Text(
                                    "${doctor.spesialisasi.nama} · ${doctor.poliklinik.nama}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = RatingGold, modifier = Modifier.size(16.dp))
                                    Text("4.8", style = TabularTimeChip, color = InkPrimary)
                                    Text("·", color = InkSecondary)
                                    Text("${doctor.pengalamanTahun} thn pengalaman", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(color = SoftMint, shape = RoundedCornerShape(50)) {
                                Text(
                                    doctor.poliklinik.nama,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            Surface(
                                onClick = vm::clearDoctor,
                                color = ScreenBackground,
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                    "Ganti Dokter",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }
                }

                // Biografi Singkat
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Tentang Dokter", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = InkPrimary)
                        Text(
                            doctor.bio?.takeIf { it.isNotBlank() }
                                ?: "${doctor.nama} adalah tenaga medis profesional di ${doctor.poliklinik.nama} dengan pengalaman ${doctor.pengalamanTahun} tahun menangani pasien dengan pendekatan ramah dan berbasis bukti.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                        )
                    }
                }

                // Horizontal Date Strip
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Pilih Tanggal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = InkPrimary)
                            Text(
                                formatTanggalPendek(state.selectedDate),
                                style = TabularTimeChip,
                                color = EmeraldPrimary,
                            )
                        }
                        DateStripPicker(
                            dates = state.dates,
                            selectedDate = state.selectedDate,
                            onDateSelected = vm::pickDate,
                        )
                    }
                }

                // Segmented Time-of-day selector + Slot Grid
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Pilih Waktu", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = InkPrimary)
                        TimeOfDaySelector(selected = selectedPeriod, onSelect = { selectedPeriod = it })
                        when {
                            state.loadingSlots -> Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                repeat(4) {
                                    ShimmerBox(Modifier.weight(1f).height(42.dp), RoundedCornerShape(14.dp))
                                }
                            }
                            state.slots.isEmpty() -> EmptyState(
                                title = "Tidak ada jadwal praktik",
                                message = "Dokter tidak berpraktik pada tanggal ini. Silakan pilih tanggal lain.",
                                icon = Icons.Outlined.Schedule,
                            )
                            filteredSlots.isEmpty() -> Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White, RoundedCornerShape(14.dp))
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "Tidak ada slot pada sesi ${selectedPeriod.label}. Coba sesi lain.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary,
                                )
                            }
                            else -> TimeSlotGrid(
                                slots = filteredSlots,
                                selectedSlot = state.selectedSlot,
                                onSlotSelected = vm::pickSlot,
                            )
                        }
                    }
                }

                // Complaint Box
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Keluhan Pasien", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = InkPrimary)
                        AppTextField(
                            value = state.keluhan,
                            onValueChange = vm::setKeluhan,
                            label = "Tuliskan keluhan Anda",
                            hint = "Contoh: demam ringan 2 hari, batuk kering, pusing",
                            singleLine = false,
                            minLines = 3,
                        )
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}
