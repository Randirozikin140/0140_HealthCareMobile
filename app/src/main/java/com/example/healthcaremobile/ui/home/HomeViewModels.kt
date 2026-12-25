package com.example.healthcaremobile.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthcaremobile.data.AdminDoctorDto
import com.example.healthcaremobile.data.AdminPatientDto
import com.example.healthcaremobile.data.AdminPolyclinicDto
import com.example.healthcaremobile.data.AdminRepository
import com.example.healthcaremobile.data.AppResult
import com.example.healthcaremobile.data.AppointmentDto
import com.example.healthcaremobile.data.AppointmentRepository
import com.example.healthcaremobile.data.CatalogRepository
import com.example.healthcaremobile.data.DoctorDto
import com.example.healthcaremobile.data.MedicalRecordDto
import com.example.healthcaremobile.data.MedicalRecordRepository
import com.example.healthcaremobile.data.PolyclinicDto
import com.example.healthcaremobile.data.SpecializationDto
import com.example.healthcaremobile.data.SummaryDto
import com.example.healthcaremobile.data.UserDto
import com.example.healthcaremobile.data.UserRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CatalogViewModel(private val repo: CatalogRepository) : ViewModel() {
    data class UiState(
        val loading: Boolean = true,
        val polyclinics: List<PolyclinicDto> = emptyList(),
        val specializations: List<SpecializationDto> = emptyList(),
        val doctors: List<DoctorDto> = emptyList(),
        val selectedPoliId: Int? = null,
        val selectedSpecId: Int? = null,
        val query: String = "",
        val error: String? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()
    private var searchJob: Job? = null

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val polis = repo.polyclinics()
            val specs = repo.specializations()
            val docs = repo.doctors(
                idPolyclinic = _state.value.selectedPoliId?.toLong(),
                idSpecialization = _state.value.selectedSpecId?.toLong(),
                q = _state.value.query,
            )
            _state.update {
                it.copy(
                    loading = false,
                    polyclinics = (polis as? AppResult.Ok)?.data ?: it.polyclinics,
                    specializations = (specs as? AppResult.Ok)?.data ?: it.specializations,
                    doctors = (docs as? AppResult.Ok)?.data ?: it.doctors,
                    error = (docs as? AppResult.Err)?.message
                        ?: (polis as? AppResult.Err)?.message,
                )
            }
        }
    }

    fun selectPolyclinic(id: Int?) {
        val next = if (_state.value.selectedPoliId == id) null else id
        _state.update { it.copy(selectedPoliId = next, selectedSpecId = null) }
        loadDoctors()
    }

    fun selectSpecialization(id: Int?) {
        val next = if (_state.value.selectedSpecId == id) null else id
        _state.update { it.copy(selectedSpecId = next, selectedPoliId = null) }
        loadDoctors()
    }

    fun onQueryChange(q: String) {
        _state.update { it.copy(query = q) }
        loadDoctors()
    }

    private fun loadDoctors() {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            val s = _state.value
            _state.update { it.copy(loading = true, error = null) }
            when (val r = repo.doctors(
                idPolyclinic = s.selectedPoliId?.toLong(),
                idSpecialization = s.selectedSpecId?.toLong(),
                q = s.query,
            )) {
                is AppResult.Ok -> _state.update { it.copy(loading = false, doctors = r.data) }
                is AppResult.Err -> _state.update { it.copy(loading = false, error = r.message) }
            }
        }
    }
}

class AppointmentListViewModel(private val repo: AppointmentRepository) : ViewModel() {
    data class UiState(
        val loading: Boolean = true,
        val items: List<AppointmentDto> = emptyList(),
        val error: String? = null,
        val busyId: Long? = null,
        val message: String? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val r = repo.list()) {
                is AppResult.Ok -> _state.update { it.copy(loading = false, items = r.data.items) }
                is AppResult.Err -> _state.update { it.copy(loading = false, error = r.message) }
            }
        }
    }

    fun cancel(id: Long, reason: String? = null) = perform(id) { repo.cancel(id, reason) }

    fun confirm(id: Long) = perform(id) { repo.setStatus(id, "Dikonfirmasi") }

    fun clearMessage() {
        _state.update { it.copy(message = null) }
    }

    private fun perform(id: Long, action: suspend () -> AppResult<AppointmentDto>) {
        viewModelScope.launch {
            _state.update { it.copy(busyId = id, message = null) }
            val text = when (val r = action()) {
                is AppResult.Ok -> "Status janji temu diperbarui"
                is AppResult.Err -> r.message
            }
            _state.update { it.copy(busyId = null, message = text) }
            refresh()
        }
    }
}

class RecordListViewModel(private val repo: MedicalRecordRepository) : ViewModel() {
    data class UiState(
        val loading: Boolean = true,
        val items: List<MedicalRecordDto> = emptyList(),
        val error: String? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val r = repo.list()) {
                is AppResult.Ok -> _state.update { it.copy(loading = false, items = r.data.items) }
                is AppResult.Err -> _state.update { it.copy(loading = false, error = r.message) }
            }
        }
    }
}

class ProfileViewModel(private val repo: UserRepository) : ViewModel() {
    data class UiState(
        val loading: Boolean = true,
        val user: UserDto? = null,
        val error: String? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            when (val r = repo.me()) {
                is AppResult.Ok -> _state.update { it.copy(loading = false, user = r.data) }
                is AppResult.Err -> _state.update { it.copy(loading = false, error = r.message) }
            }
        }
    }
}

class AdminSummaryViewModel(private val repo: AdminRepository) : ViewModel() {
    data class UiState(
        val loading: Boolean = true,
        val summary: SummaryDto? = null,
        val polyclinics: List<AdminPolyclinicDto> = emptyList(),
        val doctors: List<AdminDoctorDto> = emptyList(),
        val patients: List<AdminPatientDto> = emptyList(),
        val error: String? = null,
        val message: String? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val sum = repo.summary()
            val polis = repo.polyclinics()
            val docs = repo.doctors()
            val pats = repo.patients()
            _state.update {
                it.copy(
                    loading = false,
                    summary = (sum as? AppResult.Ok)?.data ?: it.summary,
                    polyclinics = (polis as? AppResult.Ok)?.data ?: it.polyclinics,
                    doctors = (docs as? AppResult.Ok)?.data ?: it.doctors,
                    patients = (pats as? AppResult.Ok)?.data ?: it.patients,
                    error = (sum as? AppResult.Err)?.message,
                )
            }
        }
    }

    fun addPolyclinic(nama: String, deskripsi: String) {
        viewModelScope.launch {
            when (val r = repo.createPolyclinic(nama, deskripsi)) {
                is AppResult.Ok -> {
                    _state.update { it.copy(message = "Poliklinik \"${r.data.nama}\" ditambahkan") }
                    refresh()
                }
                is AppResult.Err -> _state.update { it.copy(message = r.message) }
            }
        }
    }

    fun toggleDoctor(idDoctor: Long, active: Boolean) {
        viewModelScope.launch {
            when (val r = repo.setDoctorActive(idDoctor, active)) {
                is AppResult.Ok -> {
                    _state.update { it.copy(message = "Status dokter diperbarui") }
                    refresh()
                }
                is AppResult.Err -> _state.update { it.copy(message = r.message) }
            }
        }
    }
}
