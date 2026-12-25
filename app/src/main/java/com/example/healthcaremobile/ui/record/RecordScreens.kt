package com.example.healthcaremobile.ui.record

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.example.healthcaremobile.ui.components.OnResume
import com.example.healthcaremobile.ui.home.RecordListViewModel
import com.example.healthcaremobile.ui.home.RecordsList
import com.example.healthcaremobile.ui.theme.EmeraldPrimary
import com.example.healthcaremobile.ui.theme.ScreenBackground
import com.example.healthcaremobile.ui.theme.SoftMint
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
import com.example.healthcaremobile.data.FileSaver
import com.example.healthcaremobile.data.MedicalRecordDto
import com.example.healthcaremobile.data.MedicalRecordRepository
import com.example.healthcaremobile.data.MedicalRecordRequest
import com.example.healthcaremobile.data.RecordFileDto
import com.example.healthcaremobile.data.SavedFile
import com.example.healthcaremobile.ui.components.AppTextField
import com.example.healthcaremobile.ui.components.AppTopBar
import com.example.healthcaremobile.ui.components.ErrorBanner
import com.example.healthcaremobile.ui.components.LabeledText
import com.example.healthcaremobile.ui.components.PrimaryButton
import com.example.healthcaremobile.ui.components.SafetyNote
import com.example.healthcaremobile.ui.components.SoftCard
import com.example.healthcaremobile.ui.components.formatTanggal
import com.example.healthcaremobile.ui.components.formatUkuran
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody

private const val MAX_UPLOAD_BYTES = 5 * 1024 * 1024
private val TANGGAL_FORMAT = Regex("^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}(:\\d{2})?$")

// Dokter menulis rekam medis dari janji yang sudah Dikonfirmasi (FR-MED-01, FR-MED-02).
class RecordFormViewModel(
    private val records: MedicalRecordRepository,
    private val appointments: AppointmentRepository,
    private val appointmentId: Long,
) : ViewModel() {
    data class UiState(
        val loading: Boolean = true,
        val patientName: String = "",
        val tanggal: String = "",
        val diagnosis: String = "",
        val tindakan: String = "",
        val resep: String = "",
        val catatan: String = "",
        val saving: Boolean = false,
        val error: String? = null,
        val fieldErrors: Map<String, String> = emptyMap(),
        val savedRecordId: Long? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            when (val r = appointments.list()) {
                is AppResult.Ok -> {
                    val appt = r.data.items.firstOrNull { it.idAppointment == appointmentId }
                    _state.update {
                        it.copy(
                            loading = false,
                            patientName = appt?.pasien?.nama ?: "",
                            tanggal = if (appt != null) "${appt.tanggal} ${appt.jamMulai}" else "",
                            error = if (appt == null) "Janji temu tidak ditemukan dalam daftar Anda." else null,
                        )
                    }
                }
                is AppResult.Err -> _state.update { it.copy(loading = false, error = r.message) }
            }
        }
    }

    fun setTanggal(v: String) {
        _state.update { it.copy(tanggal = v, fieldErrors = it.fieldErrors - "tanggal") }
    }

    fun setDiagnosis(v: String) {
        _state.update { it.copy(diagnosis = v, fieldErrors = it.fieldErrors - "diagnosis") }
    }

    fun setTindakan(v: String) {
        _state.update { it.copy(tindakan = v) }
    }

    fun setResep(v: String) {
        _state.update { it.copy(resep = v) }
    }

    fun setCatatan(v: String) {
        _state.update { it.copy(catatan = v) }
    }

    fun submit() {
        val s = _state.value
        val errors = buildMap {
            if (!TANGGAL_FORMAT.matches(s.tanggal.trim())) put("tanggal", "Gunakan format 2026-12-10 08:30")
            if (s.diagnosis.trim().length < 3) put("diagnosis", "Diagnosis wajib diisi")
        }
        if (errors.isNotEmpty()) {
            _state.update { it.copy(fieldErrors = errors) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(saving = true, error = null, fieldErrors = emptyMap()) }
            val request = MedicalRecordRequest(
                idAppointment = appointmentId,
                tanggalPemeriksaan = s.tanggal.trim(),
                diagnosis = s.diagnosis.trim(),
                tindakan = s.tindakan.trim().ifBlank { null },
                resep = s.resep.trim().ifBlank { null },
                catatan = s.catatan.trim().ifBlank { null },
            )
            when (val r = records.create(request)) {
                is AppResult.Ok -> _state.update { it.copy(saving = false, savedRecordId = r.data.idRecord) }
                is AppResult.Err -> _state.update { it.copy(saving = false, error = r.message) }
            }
        }
    }
}

@Composable
fun RecordFormScreen(appointmentId: Long, onSaved: (Long) -> Unit, onBack: () -> Unit) {
    val container = LocalAppContainer.current
    val vm: RecordFormViewModel = viewModel(
        key = "record-form-$appointmentId",
        factory = viewModelFactory {
            initializer { RecordFormViewModel(container.records, container.appointments, appointmentId) }
        },
    )
    val state by vm.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.savedRecordId) {
        state.savedRecordId?.let(onSaved)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AppTopBar("Isi rekam medis", onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SoftCard {
                Text(
                    state.patientName.ifBlank { if (state.loading) "Memuat data pasien…" else "Pasien" },
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    "Setelah disimpan, janji temu ini ditandai Selesai.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            state.error?.let { ErrorBanner(it) }
            AppTextField(
                value = state.tanggal,
                onValueChange = vm::setTanggal,
                label = "Tanggal & jam pemeriksaan",
                error = state.fieldErrors["tanggal"],
                hint = "Format: 2026-12-10 08:30",
            )
            AppTextField(
                value = state.diagnosis,
                onValueChange = vm::setDiagnosis,
                label = "Diagnosis",
                error = state.fieldErrors["diagnosis"],
                singleLine = false,
                minLines = 2,
            )
            AppTextField(
                value = state.tindakan,
                onValueChange = vm::setTindakan,
                label = "Tindakan",
                singleLine = false,
                minLines = 2,
            )
            AppTextField(
                value = state.resep,
                onValueChange = vm::setResep,
                label = "Resep obat",
                hint = "Tulis satu obat per baris, beserta dosis dan aturan pakai",
                singleLine = false,
                minLines = 4,
            )
            AppTextField(
                value = state.catatan,
                onValueChange = vm::setCatatan,
                label = "Catatan dokter",
                singleLine = false,
                minLines = 2,
            )
            Spacer(Modifier.height(4.dp))
            PrimaryButton(text = "Simpan rekam medis", onClick = vm::submit, loading = state.saving)
            Spacer(Modifier.height(24.dp))
        }
    }
}

class RecordDetailViewModel(
    private val records: MedicalRecordRepository,
    private val recordId: Long,
) : ViewModel() {
    data class UiState(
        val loading: Boolean = true,
        val record: MedicalRecordDto? = null,
        val error: String? = null,
        val busy: Boolean = false,
        val message: String? = null,
        val saved: SavedFile? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val r = records.detail(recordId)) {
                is AppResult.Ok -> _state.update { it.copy(loading = false, record = r.data) }
                is AppResult.Err -> _state.update { it.copy(loading = false, error = r.message) }
            }
        }
    }

    fun downloadResep(context: Context) {
        download(context, "resep-$recordId.pdf", "application/pdf") { records.downloadResep(recordId) }
    }

    fun downloadBerkas(context: Context, file: RecordFileDto) {
        download(context, file.namaFile, file.mimeType) { records.downloadBerkas(file.idFile) }
    }

    fun uploadBerkas(context: Context, uri: Uri) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, message = null) }
            val part = withContext(Dispatchers.IO) { buildPart(context, uri) }
            if (part == null) {
                _state.update { it.copy(busy = false, message = "Berkas tidak dapat dibaca atau ukurannya melebihi 5 MB.") }
                return@launch
            }
            when (val r = records.upload(recordId, part)) {
                is AppResult.Ok -> {
                    _state.update { it.copy(busy = false, message = "Berkas \"${r.data.namaFile}\" berhasil diunggah.") }
                    load()
                }
                is AppResult.Err -> _state.update { it.copy(busy = false, message = r.message) }
            }
        }
    }

    fun consumeSaved() {
        _state.update { it.copy(saved = null) }
    }

    private fun download(context: Context, name: String, mime: String, fetch: suspend () -> AppResult<ResponseBody>) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, message = null) }
            val result: AppResult<SavedFile> = when (val r = fetch()) {
                is AppResult.Err -> r
                is AppResult.Ok -> try {
                    AppResult.Ok(withContext(Dispatchers.IO) { FileSaver.save(context, r.data, name, mime) })
                } catch (e: Exception) {
                    AppResult.Err("Gagal menyimpan berkas ke perangkat.")
                }
            }
            _state.update {
                when (result) {
                    is AppResult.Ok -> it.copy(busy = false, saved = result.data)
                    is AppResult.Err -> it.copy(busy = false, message = result.message)
                }
            }
        }
    }
}

@Composable
fun RecordDetailScreen(recordId: Long, onBack: () -> Unit) {
    val container = LocalAppContainer.current
    val session by container.session.session.collectAsStateWithLifecycle()
    val vm: RecordDetailViewModel = viewModel(
        key = "record-detail-$recordId",
        factory = viewModelFactory { initializer { RecordDetailViewModel(container.records, recordId) } },
    )
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val isDoctor = session?.user?.role == "Dokter"
    val pickFile = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) vm.uploadBerkas(context, uri)
    }

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbar.showSnackbar(message)
    }
    LaunchedEffect(state.saved) {
        val saved = state.saved ?: return@LaunchedEffect
        val result = snackbar.showSnackbar("Tersimpan di ${saved.location}: ${saved.displayName}", actionLabel = "Buka")
        if (result == SnackbarResult.ActionPerformed) FileSaver.open(context, saved)
        vm.consumeSaved()
    }

    val record = state.record
    Scaffold(
        containerColor = ScreenBackground,
        topBar = { AppTopBar("Detail Rekam Medis", onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        when {
            state.loading -> Box(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
            record == null -> Column(modifier = Modifier.padding(padding).padding(20.dp)) {
                ErrorBanner(state.error ?: "Rekam medis tidak dapat dimuat", onRetry = vm::load)
            }
            else -> RecordBody(
                padding = padding,
                record = record,
                busy = state.busy,
                isDoctor = isDoctor,
                onDownloadResep = { vm.downloadResep(context) },
                onDownloadBerkas = { file -> vm.downloadBerkas(context, file) },
                onPickFile = { pickFile.launch("*/*") },
            )
        }
    }
}

@Composable
private fun RecordBody(
    padding: PaddingValues,
    record: MedicalRecordDto,
    busy: Boolean,
    isDoctor: Boolean,
    onDownloadResep: () -> Unit,
    onDownloadBerkas: (RecordFileDto) -> Unit,
    onPickFile: () -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(padding)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SoftCard {
            Text(formatTanggal(record.tanggalPemeriksaan), style = MaterialTheme.typography.titleMedium)
            LabeledText("Pasien", record.pasien.nama)
            LabeledText("Dokter", "${record.dokter.nama} · ${record.dokter.namaSpesialisasi}")
        }
        SoftCard {
            LabeledText("Diagnosis", record.diagnosis)
            record.tindakan?.let { LabeledText("Tindakan", it) }
            record.catatan?.let { LabeledText("Catatan dokter", it) }
        }
        record.resep?.let { resep ->
            SoftCard {
                LabeledText("Resep obat", resep)
                FilledTonalButton(
                    onClick = onDownloadResep,
                    enabled = !busy,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = SoftMint,
                        contentColor = EmeraldPrimary,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Unduh Resep Digital (PDF)", fontWeight = FontWeight.SemiBold)
                }
            }
        }
        SoftCard {
            Text("Berkas pemeriksaan", style = MaterialTheme.typography.titleMedium)
            if (record.berkas.isEmpty()) {
                Text(
                    "Belum ada berkas.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            record.berkas.forEach { file ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            file.namaFile,
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            formatUkuran(file.ukuranBytes),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TextButton(onClick = { onDownloadBerkas(file) }, enabled = !busy) {
                        Text("Unduh", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (isDoctor) {
                OutlinedButton(
                    onClick = onPickFile,
                    enabled = !busy,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Lampirkan Berkas (PDF, JPG, PNG)", color = EmeraldPrimary, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        if (busy) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        SafetyNote()
    }
}

private fun buildPart(context: Context, uri: Uri): MultipartBody.Part? {
    val mime = context.contentResolver.getType(uri) ?: "application/octet-stream"
    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
    if (bytes.size > MAX_UPLOAD_BYTES) return null
    return MultipartBody.Part.createFormData(
        "berkas",
        displayName(context, uri),
        bytes.toRequestBody(mime.toMediaType()),
    )
}

private fun displayName(context: Context, uri: Uri): String {
    val fromProvider = context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (cursor.moveToFirst() && index >= 0) cursor.getString(index) else null
    }
    return fromProvider ?: uri.lastPathSegment ?: "berkas"
}

@Composable
fun RecordsInboxScreen(
    onOpenRecord: (Long) -> Unit,
    onBack: () -> Unit,
) {
    val container = LocalAppContainer.current
    val vm: RecordListViewModel = viewModel(
        factory = viewModelFactory { initializer { RecordListViewModel(container.records) } },
    )
    val state by vm.state.collectAsStateWithLifecycle()
    OnResume { vm.refresh() }

    Scaffold(
        containerColor = ScreenBackground,
        topBar = { AppTopBar("Rekam Medis & Resep", onBack = onBack) },
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            RecordsList(
                title = "Riwayat Pemeriksaan",
                subtitle = "Rekam medis dan resep digital yang diizinkan klinik untuk Anda akses.",
                state = state,
                onOpen = onOpenRecord,
                onRetry = vm::refresh,
                emptyMessage = "Rekam medis akan tampil setelah dokter menyimpan hasil pemeriksaan Anda.",
            )
        }
    }
}
