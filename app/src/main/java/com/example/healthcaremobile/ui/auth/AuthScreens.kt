package com.example.healthcaremobile.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.healthcaremobile.LocalAppContainer
import com.example.healthcaremobile.data.AppResult
import com.example.healthcaremobile.data.AuthRepository
import com.example.healthcaremobile.ui.components.AppTextField
import com.example.healthcaremobile.ui.components.AppTopBar
import com.example.healthcaremobile.ui.components.ErrorBanner
import com.example.healthcaremobile.ui.components.PrimaryButton
import com.example.healthcaremobile.ui.components.SafetyNote
import com.example.healthcaremobile.ui.components.SoftCard
import com.example.healthcaremobile.ui.theme.EmeraldBright
import com.example.healthcaremobile.ui.theme.EmeraldPrimary
import com.example.healthcaremobile.ui.theme.InkPrimary
import com.example.healthcaremobile.ui.theme.InkSecondary
import com.example.healthcaremobile.ui.theme.ScreenBackground
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repo: AuthRepository) : ViewModel() {
    data class UiState(
        val loading: Boolean = false,
        val error: String? = null,
        val fieldErrors: Map<String, String> = emptyMap(),
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun login(email: String, password: String) {
        val errors = buildMap {
            if (!EMAIL.matches(email.trim())) put("email", "Format email belum benar")
            if (password.isEmpty()) put("password", "Password wajib diisi")
        }
        if (errors.isNotEmpty()) {
            _state.value = UiState(fieldErrors = errors)
            return
        }
        viewModelScope.launch {
            _state.value = UiState(loading = true)
            _state.value = when (val r = repo.login(email, password)) {
                is AppResult.Ok -> UiState()
                is AppResult.Err -> UiState(error = r.message)
            }
        }
    }

    fun register(nama: String, email: String, nomor: String, password: String, konfirmasi: String) {
        val errors = buildMap {
            if (nama.trim().length < 3) put("nama", "Nama minimal 3 karakter")
            if (!EMAIL.matches(email.trim())) put("email", "Format email belum benar")
            if (!TELEPON.matches(nomor.trim())) put("nomor", "Nomor telepon 8 sampai 15 digit angka")
            if (password.length < 8) {
                put("password", "Password minimal 8 karakter")
            } else if (password.none { it.isLetter() } || password.none { it.isDigit() }) {
                put("password", "Gunakan kombinasi huruf dan angka")
            }
            if (konfirmasi != password) put("konfirmasi", "Konfirmasi password tidak sama")
        }
        if (errors.isNotEmpty()) {
            _state.value = UiState(fieldErrors = errors)
            return
        }
        viewModelScope.launch {
            _state.value = UiState(loading = true)
            _state.value = when (val r = repo.register(nama, email, password, nomor)) {
                is AppResult.Ok -> UiState()
                is AppResult.Err -> UiState(error = r.message)
            }
        }
    }

    private companion object {
        val EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
        val TELEPON = Regex("^\\+?\\d{8,15}$")
    }
}

@Composable
fun LoginScreen(onRegister: () -> Unit) {
    val container = LocalAppContainer.current
    val vm: AuthViewModel = viewModel(factory = viewModelFactory { initializer { AuthViewModel(container.auth) } })
    val state by vm.state.collectAsStateWithLifecycle()
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .verticalScroll(rememberScrollState())
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Curved emerald header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                .background(Brush.linearGradient(listOf(EmeraldPrimary, EmeraldBright)))
                .padding(top = 56.dp, bottom = 44.dp, start = 24.dp, end = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.LocalHospital,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(38.dp),
                    )
                }
                Text(
                    "HealthCare Mobile",
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                )
                Text(
                    "Layanan konsultasi klinik & rekam medis dalam genggaman",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center,
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SoftCard(contentPadding = 20.dp) {
                Text("Masuk ke Akun", style = MaterialTheme.typography.headlineSmall, color = InkPrimary)
                Text(
                    "Gunakan email dan password terdaftar untuk melanjutkan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                )
                Spacer(Modifier.height(4.dp))
                state.error?.let { ErrorBanner(it) }
                AppTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email",
                    error = state.fieldErrors["email"],
                    leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null, tint = EmeraldPrimary) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                )
                AppTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = "Password",
                    error = state.fieldErrors["password"],
                    leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = EmeraldPrimary) },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    trailing = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Tampilkan atau sembunyikan password",
                                tint = InkSecondary,
                            )
                        }
                    },
                )
                Spacer(Modifier.height(4.dp))
                PrimaryButton(
                    text = "Masuk",
                    onClick = { vm.login(email, password) },
                    loading = state.loading,
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Belum punya akun pasien?", style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                TextButton(onClick = onRegister) {
                    Text("Daftar sekarang", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                }
            }
            SafetyNote()
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun RegisterScreen(onBack: () -> Unit) {
    val container = LocalAppContainer.current
    val vm: AuthViewModel = viewModel(factory = viewModelFactory { initializer { AuthViewModel(container.auth) } })
    val state by vm.state.collectAsStateWithLifecycle()
    var nama by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var nomor by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var konfirmasi by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        containerColor = ScreenBackground,
        topBar = { AppTopBar("Daftar Akun Pasien", onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = EmeraldPrimary.copy(alpha = 0.08f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Registrasi Pasien Baru", style = MaterialTheme.typography.titleMedium, color = EmeraldPrimary)
                    Text(
                        "Data akun digunakan klinik untuk konfirmasi jadwal dan keamanan rekam medis Anda.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                    )
                }
            }
            state.error?.let { ErrorBanner(it) }
            SoftCard(contentPadding = 18.dp) {
                AppTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = "Nama lengkap",
                    error = state.fieldErrors["nama"],
                    leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null, tint = EmeraldPrimary) },
                )
                AppTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email",
                    error = state.fieldErrors["email"],
                    leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null, tint = EmeraldPrimary) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                )
                AppTextField(
                    value = nomor,
                    onValueChange = { nomor = it },
                    label = "Nomor telepon",
                    error = state.fieldErrors["nomor"],
                    hint = "Contoh: 081234567890",
                    leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null, tint = EmeraldPrimary) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                )
                AppTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = "Password",
                    error = state.fieldErrors["password"],
                    hint = "Minimal 8 karakter, kombinasi huruf dan angka",
                    leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = EmeraldPrimary) },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailing = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = null,
                                tint = InkSecondary,
                            )
                        }
                    },
                )
                AppTextField(
                    value = konfirmasi,
                    onValueChange = { konfirmasi = it },
                    label = "Ulangi password",
                    error = state.fieldErrors["konfirmasi"],
                    leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = EmeraldPrimary) },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                )
                Spacer(Modifier.height(4.dp))
                PrimaryButton(
                    text = "Daftar & Masuk",
                    onClick = { vm.register(nama, email, nomor, password, konfirmasi) },
                    loading = state.loading,
                )
            }
            SafetyNote()
            Spacer(Modifier.height(20.dp))
        }
    }
}
