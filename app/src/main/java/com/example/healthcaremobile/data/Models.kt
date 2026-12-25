package com.example.healthcaremobile.data

import kotlinx.serialization.Serializable

// Wrapper standar REST API backend: { success, message, data }
@Serializable
data class ApiResponse<T>(
    val success: Boolean = true,
    val message: String = "",
    val data: T? = null,
)

@Serializable
data class UserDto(
    val id: Long,
    val nama: String,
    val email: String,
    val nomorTelepon: String? = null,
    val role: String,
    val idPatient: Long? = null,
    val idDoctor: Long? = null,
    val tanggalLahir: String? = null,
    val alamat: String? = null,
    val golonganDarah: String? = null,
)

@Serializable data class AuthResponse(val accessToken: String, val refreshToken: String, val user: UserDto)
@Serializable data class RefreshResponse(val accessToken: String, val refreshToken: String, val user: UserDto? = null)
@Serializable data class LoginRequest(val email: String, val password: String)
@Serializable data class RegisterRequest(val nama: String, val email: String, val password: String, val nomorTelepon: String)
@Serializable data class RefreshRequest(val refreshToken: String)
@Serializable data class CancelRequest(val alasan: String? = null)
@Serializable data class StatusRequest(val status: String)
@Serializable data class CreatePolyclinicRequest(val nama: String, val deskripsi: String? = null)
@Serializable data class ToggleActiveRequest(val statusAktif: Boolean)

@Serializable data class PolyclinicDto(val idPolyclinic: Int, val nama: String, val deskripsi: String? = null)
@Serializable data class SpecializationDto(val idSpecialization: Int, val nama: String, val deskripsi: String? = null)
@Serializable data class PolyclinicRef(val idPolyclinic: Int, val nama: String)
@Serializable data class SpecializationRef(val idSpecialization: Int, val nama: String)
@Serializable data class DoctorDto(
    val idDoctor: Long,
    val nama: String,
    val nomorLisensi: String? = null,
    val bio: String? = null,
    val pengalamanTahun: Int = 5,
    val poliklinik: PolyclinicRef,
    val spesialisasi: SpecializationRef,
)
@Serializable data class SlotDto(val jamMulai: String, val jamSelesai: String, val tersedia: Boolean)
@Serializable data class AvailabilityDto(val idDoctor: Long, val tanggal: String, val slots: List<SlotDto>)
@Serializable data class BookAppointmentRequest(val idDoctor: Long, val tanggal: String, val jamMulai: String, val keluhan: String)

@Serializable data class PatientRef(val idPatient: Long, val nama: String)
@Serializable data class DoctorRef(
    val idDoctor: Long,
    val nama: String,
    val namaPoliklinik: String,
    val namaSpesialisasi: String,
)
@Serializable data class AppointmentDto(
    val idAppointment: Long,
    val status: String,
    val tanggal: String,
    val jamMulai: String,
    val jamSelesai: String,
    val keluhan: String,
    val alasanBatal: String? = null,
    val pasien: PatientRef,
    val dokter: DoctorRef,
    val idRekamMedis: Long? = null,
)
@Serializable data class AppointmentListDto(val items: List<AppointmentDto>, val limit: Int, val nextCursor: Long? = null)

@Serializable data class RecordFileDto(
    val idFile: Long,
    val namaFile: String,
    val mimeType: String,
    val ukuranBytes: Long,
    val uploadedAt: String,
)
@Serializable data class RecordDoctorRef(val idDoctor: Long, val nama: String, val namaSpesialisasi: String)
@Serializable data class MedicalRecordDto(
    val idRecord: Long,
    val idAppointment: Long,
    val tanggalPemeriksaan: String,
    val diagnosis: String,
    val tindakan: String? = null,
    val resep: String? = null,
    val catatan: String? = null,
    val aksesPasien: Boolean = true,
    val pasien: PatientRef,
    val dokter: RecordDoctorRef,
    val berkas: List<RecordFileDto> = emptyList(),
)
@Serializable data class MedicalRecordListDto(val items: List<MedicalRecordDto>, val limit: Int, val nextCursor: Long? = null)
@Serializable data class MedicalRecordRequest(
    val idAppointment: Long,
    val tanggalPemeriksaan: String,
    val diagnosis: String,
    val tindakan: String? = null,
    val resep: String? = null,
    val catatan: String? = null,
)

@Serializable data class SummaryDto(
    val pasien: Int,
    val dokter: Int,
    val tanggal: String,
    val janjiPerStatus: Map<String, Int>,
)

@Serializable data class AdminPolyclinicDto(
    val idPolyclinic: Int,
    val nama: String,
    val deskripsi: String? = null,
    val statusAktif: Int = 1,
)

@Serializable data class AdminDoctorDto(
    val idDoctor: Long,
    val nama: String,
    val email: String,
    val nomorLisensi: String,
    val statusAktif: Int = 1,
    val pengalamanTahun: Int = 5,
    val namaPoliklinik: String,
    val namaSpesialisasi: String,
)

@Serializable data class AdminPatientDto(
    val idPatient: Long,
    val nama: String,
    val email: String,
    val nomorTelepon: String? = null,
    val statusAkun: String = "Aktif",
    val tanggalLahir: String? = null,
    val golonganDarah: String? = null,
)
