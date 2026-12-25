package com.example.healthcaremobile.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

// Hasil operasi: sukses dengan data, atau gagal dengan pesan yang bisa ditampilkan dan kode stabil.
sealed interface AppResult<out T> {
    data class Ok<out T>(val data: T) : AppResult<T>
    data class Err(val message: String, val code: String = "UNKNOWN", val status: Int = 0) : AppResult<Nothing>
}

// Semua pemanggilan API lewat sini: tidak ada exception yang bocor ke ViewModel.
suspend fun <T> safeCall(block: suspend () -> T): AppResult<T> = try {
    AppResult.Ok(block())
} catch (e: CancellationException) {
    throw e
} catch (e: HttpException) {
    httpError(e)
} catch (e: IOException) {
    AppResult.Err("Tidak dapat terhubung ke server. Periksa koneksi internet Anda.", "NETWORK")
} catch (e: Exception) {
    AppResult.Err("Terjadi kesalahan. Silakan coba lagi.", "UNKNOWN")
}

private suspend fun <T> safeApi(block: suspend () -> ApiResponse<T>): AppResult<T> = try {
    val resp = block()
    if (!resp.success || resp.data == null) {
        AppResult.Err(resp.message.ifBlank { "Respons server kosong." })
    } else {
        AppResult.Ok(resp.data)
    }
} catch (e: CancellationException) {
    throw e
} catch (e: HttpException) {
    httpError(e)
} catch (e: IOException) {
    AppResult.Err("Tidak dapat terhubung ke server. Periksa koneksi internet Anda.", "NETWORK")
} catch (e: Exception) {
    AppResult.Err("Terjadi kesalahan. Silakan coba lagi.", "UNKNOWN")
}

private fun httpError(e: HttpException): AppResult.Err {
    val raw = e.response()?.errorBody()?.string().orEmpty()
    val obj = runCatching { Json.parseToJsonElement(raw).jsonObject }.getOrNull()
    val nested = obj?.get("error")?.jsonObject
    val fallback = when (e.code()) {
        401 -> "Sesi Anda berakhir. Silakan masuk kembali."
        403 -> "Anda tidak memiliki izin untuk mengakses data ini."
        409 -> "Slot sudah dipesan atau terjadi konflik data."
        else -> "Permintaan gagal (${e.code()})"
    }
    val message = obj?.get("message")?.jsonPrimitive?.content
        ?: nested?.get("message")?.jsonPrimitive?.content
        ?: fallback
    val errorCode = obj?.get("code")?.jsonPrimitive?.content
        ?: nested?.get("code")?.jsonPrimitive?.content
        ?: if (e.code() == 409) "SLOT_TERISI" else "HTTP_${e.code()}"
    return AppResult.Err(message, errorCode, e.code())
}

class AuthRepository(private val api: AuthApi, private val session: SessionStore) {
    val currentSession: StateFlow<Session?> get() = session.session

    suspend fun login(email: String, password: String): AppResult<Unit> =
        store(safeApi { api.login(LoginRequest(email.trim(), password)) })

    suspend fun register(nama: String, email: String, password: String, nomorTelepon: String): AppResult<Unit> =
        store(safeApi { api.register(RegisterRequest(nama.trim(), email.trim(), password, nomorTelepon.trim())) })

    suspend fun logout() {
        session.refreshToken?.let { token -> runCatching { api.logout(RefreshRequest(token)) } }
        session.clear()
    }

    private fun store(result: AppResult<AuthResponse>): AppResult<Unit> = when (result) {
        is AppResult.Ok -> {
            val r = result.data
            session.save(Session(r.accessToken, r.refreshToken, r.user))
            AppResult.Ok(Unit)
        }
        is AppResult.Err -> result
    }
}

class UserRepository(private val api: UserApi) {
    suspend fun me(): AppResult<UserDto> = safeApi { api.me() }
}

class CatalogRepository(private val api: CatalogApi) {
    suspend fun polyclinics(): AppResult<List<PolyclinicDto>> = safeApi { api.polyclinics() }
    suspend fun specializations(): AppResult<List<SpecializationDto>> = safeApi { api.specializations() }
    suspend fun doctors(
        idPolyclinic: Long? = null,
        idSpecialization: Long? = null,
        q: String? = null,
    ): AppResult<List<DoctorDto>> = safeApi { api.doctors(idPolyclinic, idSpecialization, q?.ifBlank { null }) }
    suspend fun availability(idDoctor: Long, tanggal: String): AppResult<AvailabilityDto> =
        safeApi { api.availability(idDoctor, tanggal) }
}

class AppointmentRepository(private val api: AppointmentApi) {
    suspend fun list(): AppResult<AppointmentListDto> = safeApi { api.list(50) }
    suspend fun book(request: BookAppointmentRequest): AppResult<AppointmentDto> = safeApi { api.book(request) }
    suspend fun cancel(id: Long, reason: String?): AppResult<AppointmentDto> = safeApi { api.cancel(id, CancelRequest(reason)) }
    suspend fun setStatus(id: Long, status: String): AppResult<AppointmentDto> = safeApi { api.setStatus(id, StatusRequest(status)) }
}

class MedicalRecordRepository(private val api: MedicalRecordApi) {
    suspend fun list(): AppResult<MedicalRecordListDto> = safeApi { api.list(50) }
    suspend fun detail(id: Long): AppResult<MedicalRecordDto> = safeApi { api.detail(id) }
    suspend fun create(request: MedicalRecordRequest): AppResult<MedicalRecordDto> = safeApi { api.create(request) }
    suspend fun upload(id: Long, part: MultipartBody.Part): AppResult<RecordFileDto> = safeApi { api.upload(id, part) }
    suspend fun downloadResep(id: Long): AppResult<ResponseBody> = safeCall { api.resepPdf(id).orThrow() }
    suspend fun downloadBerkas(idFile: Long): AppResult<ResponseBody> = safeCall { api.berkas(idFile).orThrow() }

    private fun Response<ResponseBody>.orThrow(): ResponseBody {
        if (!isSuccessful) throw HttpException(this)
        return body() ?: throw IOException("Respons kosong dari server")
    }
}

class AdminRepository(private val api: AdminApi) {
    suspend fun summary(): AppResult<SummaryDto> = safeApi { api.summary() }
    suspend fun polyclinics(): AppResult<List<AdminPolyclinicDto>> = safeApi { api.polyclinics() }
    suspend fun createPolyclinic(nama: String, deskripsi: String?): AppResult<AdminPolyclinicDto> =
        safeApi { api.createPolyclinic(CreatePolyclinicRequest(nama.trim(), deskripsi?.ifBlank { null })) }
    suspend fun doctors(): AppResult<List<AdminDoctorDto>> = safeApi { api.doctors() }
    suspend fun setDoctorActive(id: Long, active: Boolean): AppResult<Unit> =
        safeCall {
            val r = api.setDoctorActive(id, ToggleActiveRequest(active))
            if (!r.success) throw IOException(r.message)
        }
    suspend fun patients(q: String? = null): AppResult<List<AdminPatientDto>> =
        safeApi { api.patients(q?.ifBlank { null }) }
}
