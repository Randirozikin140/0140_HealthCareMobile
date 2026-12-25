package com.example.healthcaremobile.data

import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming

interface AuthApi {
    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): ApiResponse<AuthResponse>

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): ApiResponse<AuthResponse>

    // Dipanggil secara sinkron oleh TokenAuthenticator (OkHttp), sehingga bukan suspend.
    @POST("api/auth/refresh")
    fun refresh(@Body body: RefreshRequest): Call<ApiResponse<RefreshResponse>>

    @POST("api/auth/logout")
    suspend fun logout(@Body body: RefreshRequest): Response<Unit>
}

interface UserApi {
    @GET("api/users/me")
    suspend fun me(): ApiResponse<UserDto>
}

interface CatalogApi {
    @GET("api/catalog/polyclinics")
    suspend fun polyclinics(): ApiResponse<List<PolyclinicDto>>

    @GET("api/catalog/specializations")
    suspend fun specializations(): ApiResponse<List<SpecializationDto>>

    @GET("api/catalog/doctors")
    suspend fun doctors(
        @Query("idPolyclinic") idPolyclinic: Long? = null,
        @Query("idSpecialization") idSpecialization: Long? = null,
        @Query("q") q: String? = null,
    ): ApiResponse<List<DoctorDto>>

    @GET("api/catalog/doctors/{id}/availability")
    suspend fun availability(
        @Path("id") idDoctor: Long,
        @Query("tanggal") tanggal: String,
    ): ApiResponse<AvailabilityDto>
}

interface AppointmentApi {
    @GET("api/appointments")
    suspend fun list(@Query("limit") limit: Int): ApiResponse<AppointmentListDto>

    @POST("api/appointments")
    suspend fun book(@Body body: BookAppointmentRequest): ApiResponse<AppointmentDto>

    @POST("api/appointments/{id}/batal")
    suspend fun cancel(@Path("id") id: Long, @Body body: CancelRequest): ApiResponse<AppointmentDto>

    @PATCH("api/appointments/{id}/status")
    suspend fun setStatus(@Path("id") id: Long, @Body body: StatusRequest): ApiResponse<AppointmentDto>
}

interface MedicalRecordApi {
    @GET("api/medical-records")
    suspend fun list(@Query("limit") limit: Int): ApiResponse<MedicalRecordListDto>

    @GET("api/medical-records/{id}")
    suspend fun detail(@Path("id") id: Long): ApiResponse<MedicalRecordDto>

    @POST("api/medical-records")
    suspend fun create(@Body body: MedicalRecordRequest): ApiResponse<MedicalRecordDto>

    @Multipart
    @POST("api/medical-records/{id}/files")
    suspend fun upload(@Path("id") id: Long, @Part berkas: MultipartBody.Part): ApiResponse<RecordFileDto>

    @Streaming
    @GET("api/medical-records/{id}/resep")
    suspend fun resepPdf(@Path("id") id: Long): Response<ResponseBody>

    @Streaming
    @GET("api/medical-records/files/{idFile}/download")
    suspend fun berkas(@Path("idFile") idFile: Long): Response<ResponseBody>
}

interface AdminApi {
    @GET("api/admin/ringkasan")
    suspend fun summary(): ApiResponse<SummaryDto>

    @GET("api/admin/polyclinics")
    suspend fun polyclinics(): ApiResponse<List<AdminPolyclinicDto>>

    @POST("api/admin/polyclinics")
    suspend fun createPolyclinic(@Body body: CreatePolyclinicRequest): ApiResponse<AdminPolyclinicDto>

    @GET("api/admin/doctors")
    suspend fun doctors(): ApiResponse<List<AdminDoctorDto>>

    @PATCH("api/admin/doctors/{id}")
    suspend fun setDoctorActive(@Path("id") id: Long, @Body body: ToggleActiveRequest): ApiResponse<Unit>

    @GET("api/admin/patients")
    suspend fun patients(@Query("q") q: String? = null): ApiResponse<List<AdminPatientDto>>
}
