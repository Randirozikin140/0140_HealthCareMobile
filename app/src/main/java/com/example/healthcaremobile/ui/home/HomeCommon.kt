package com.example.healthcaremobile.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.FolderShared
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.healthcaremobile.data.AppointmentDto
import com.example.healthcaremobile.data.MedicalRecordDto
import com.example.healthcaremobile.data.UserDto
import com.example.healthcaremobile.ui.components.AppointmentCardShimmer
import com.example.healthcaremobile.ui.components.AppointmentStatusBadge
import com.example.healthcaremobile.ui.components.ConfirmDialog
import com.example.healthcaremobile.ui.components.EmptyState
import com.example.healthcaremobile.ui.components.ErrorBanner
import com.example.healthcaremobile.ui.components.InitialsAvatar
import com.example.healthcaremobile.ui.components.SoftCard
import com.example.healthcaremobile.ui.components.formatTanggal
import com.example.healthcaremobile.ui.components.formatTanggalPendek
import com.example.healthcaremobile.ui.theme.CardBorder
import com.example.healthcaremobile.ui.theme.DangerBg
import com.example.healthcaremobile.ui.theme.DangerRed
import com.example.healthcaremobile.ui.theme.EmeraldBright
import com.example.healthcaremobile.ui.theme.EmeraldPrimary
import com.example.healthcaremobile.ui.theme.InkPrimary
import com.example.healthcaremobile.ui.theme.InkSecondary
import com.example.healthcaremobile.ui.theme.InkTertiary
import com.example.healthcaremobile.ui.theme.MintHighlight
import com.example.healthcaremobile.ui.theme.ScreenBackground
import com.example.healthcaremobile.ui.theme.SoftMint
import com.example.healthcaremobile.ui.theme.TabularTimeChip
import com.example.healthcaremobile.ui.theme.TabularTimeLarge

@Composable
fun RowScope.BottomItem(selected: Boolean, label: String, icon: ImageVector, onClick: () -> Unit) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = { Icon(icon, contentDescription = label) },
        label = { Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = EmeraldPrimary,
            selectedTextColor = EmeraldPrimary,
            indicatorColor = SoftMint,
            unselectedIconColor = InkTertiary,
            unselectedTextColor = InkTertiary,
        ),
    )
}

@Composable
fun AppointmentCard(
    item: AppointmentDto,
    party: String,
    subtitle: String? = null,
    actions: @Composable RowScope.() -> Unit,
) {
    SoftCard(contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            InitialsAvatar(name = party.substringBefore(" ·").substringBefore(" →"), size = 50.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    party,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            AppointmentStatusBadge(item.status)
        }
        Surface(
            color = MintHighlight,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                Text(
                    "${formatTanggal(item.tanggal)}  ·  ${item.jamMulai.take(5)}–${item.jamSelesai.take(5)} WIB",
                    style = TabularTimeChip,
                    color = InkPrimary,
                )
            }
        }
        Text(
            "Keluhan: ${item.keluhan}",
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            actions()
        }
    }
}

@Composable
fun AppointmentList(
    state: AppointmentListViewModel.UiState,
    emptyTitle: String,
    emptyMessage: String,
    onRetry: () -> Unit,
    partyLabel: (AppointmentDto) -> String,
    subtitleLabel: (AppointmentDto) -> String? = { null },
    itemActions: @Composable RowScope.(AppointmentDto) -> Unit,
    header: @Composable () -> Unit = {},
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { header() }
        state.message?.let { msg ->
            item {
                Surface(color = SoftMint, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        msg,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
        state.error?.let { msg -> item { ErrorBanner(msg, onRetry = onRetry) } }
        if (state.loading && state.items.isEmpty()) {
            items(3) { AppointmentCardShimmer() }
        }
        if (!state.loading && state.error == null && state.items.isEmpty()) {
            item { EmptyState(emptyTitle, emptyMessage, icon = Icons.Outlined.EventNote) }
        }
        items(state.items, key = { it.idAppointment }) { item ->
            AppointmentCard(
                item = item,
                party = partyLabel(item),
                subtitle = subtitleLabel(item),
            ) { itemActions(item) }
        }
    }
}

@Composable
fun RecordsList(
    title: String,
    subtitle: String,
    state: RecordListViewModel.UiState,
    onOpen: (Long) -> Unit,
    onRetry: () -> Unit,
    emptyMessage: String,
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.headlineMedium, color = InkPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
            }
        }
        state.error?.let { msg -> item { ErrorBanner(msg, onRetry = onRetry) } }
        if (state.loading && state.items.isEmpty()) {
            items(3) { AppointmentCardShimmer() }
        }
        if (!state.loading && state.error == null && state.items.isEmpty()) {
            item {
                EmptyState(
                    title = "Belum ada rekam medis",
                    message = emptyMessage,
                    icon = Icons.Outlined.Description,
                )
            }
        }
        items(state.items, key = { it.idRecord }) { record ->
            RecordRow(record = record, onOpen = onOpen)
        }
    }
}

@Composable
private fun RecordRow(record: MedicalRecordDto, onOpen: (Long) -> Unit) {
    SoftCard(onClick = { onOpen(record.idRecord) }, contentPadding = 14.dp) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SoftMint),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Description, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    formatTanggal(record.tanggalPemeriksaan),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                )
                Text(
                    "${record.dokter.nama} · ${record.dokter.namaSpesialisasi}",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                Icons.AutoMirrored.Rounded.ArrowForwardIos,
                contentDescription = null,
                tint = InkTertiary,
                modifier = Modifier.size(14.dp),
            )
        }
        Text(
            record.diagnosis,
            style = MaterialTheme.typography.bodyMedium,
            color = InkPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (!record.resep.isNullOrBlank()) {
            Surface(color = SoftMint, shape = RoundedCornerShape(50)) {
                Text(
                    "Resep Digital Tersedia",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
fun ProfileTab(
    sessionUser: UserDto?,
    state: ProfileViewModel.UiState,
    appointmentCount: Int = 0,
    recordCount: Int = 0,
    onOpenRecords: (() -> Unit)? = null,
    onLogout: () -> Unit,
) {
    val user = state.user ?: sessionUser
    var confirmLogout by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ScreenBackground),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        // Curved green profile header (gaya persis gambar referensi)
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                        .background(Brush.linearGradient(listOf(EmeraldPrimary, EmeraldBright)))
                        .padding(top = 28.dp, bottom = 30.dp, start = 20.dp, end = 20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Spacer(Modifier.size(36.dp))
                            Text(
                                "Profil Saya",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            )
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.2f))
                                    .clickable { confirmLogout = true },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.Logout,
                                    contentDescription = "Keluar",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                                .border(3.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            InitialsAvatar(
                                name = user?.nama ?: "HC",
                                size = 86.dp,
                                backgroundColor = Color.White.copy(alpha = 0.9f),
                                contentColor = EmeraldPrimary,
                            )
                        }
                        Text(
                            user?.nama ?: "Pengguna",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Surface(color = Color.White.copy(alpha = 0.22f), shape = RoundedCornerShape(50)) {
                            Text(
                                text = user?.role ?: "-",
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }

        // 4 Metric cards strip
        item {
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricMiniCard(
                    icon = Icons.Rounded.Badge,
                    label = "ID",
                    value = user?.idPatient?.let { "#$it" } ?: user?.idDoctor?.let { "D-$it" } ?: "#${user?.id ?: "-"}",
                    modifier = Modifier.weight(1f),
                )
                MetricMiniCard(
                    icon = Icons.Rounded.CalendarMonth,
                    label = "Janji",
                    value = appointmentCount.toString(),
                    modifier = Modifier.weight(1f),
                )
                MetricMiniCard(
                    icon = Icons.Rounded.Description,
                    label = "Rekam",
                    value = if (user?.role == "Admin") "-" else recordCount.toString(),
                    modifier = Modifier.weight(1f),
                )
                MetricMiniCard(
                    icon = Icons.Rounded.Bloodtype,
                    label = "Gol. Drh",
                    value = user?.golonganDarah ?: "-",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        state.error?.let { msg ->
            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                    ErrorBanner(msg)
                }
            }
        }

        // Personal Information Card
        item {
            Spacer(Modifier.height(16.dp))
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Informasi Akun", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                SoftCard {
                    ProfileInfoRow("Email", user?.email ?: "-")
                    ProfileInfoRow("Nomor Telepon", user?.nomorTelepon ?: "-")
                    user?.tanggalLahir?.let { ProfileInfoRow("Tanggal Lahir", formatTanggalPendek(it)) }
                    user?.alamat?.let { ProfileInfoRow("Alamat", it) }
                }
            }
        }

        // Menu shortcuts
        item {
            Spacer(Modifier.height(16.dp))
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Layanan & Keamanan", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                if (onOpenRecords != null && user?.role != "Admin") {
                    ProfileMenuRow(
                        icon = Icons.Outlined.FolderShared,
                        title = "Rekam Medis & Unduh Dokumen",
                        subtitle = "Lihat hasil pemeriksaan dan resep digital",
                        onClick = onOpenRecords,
                    )
                }
                ProfileMenuRow(
                    icon = Icons.Outlined.Shield,
                    title = "Keamanan Sesi JWT",
                    subtitle = "Token terenkripsi AES-GCM di Android Keystore",
                    onClick = {},
                )
                ProfileMenuRow(
                    icon = Icons.Rounded.VerifiedUser,
                    title = "Kontrol Akses Berbasis Peran",
                    subtitle = "Peran aktif: ${user?.role ?: "-"} (divalidasi di backend)",
                    onClick = {},
                )
                Surface(
                    onClick = { confirmLogout = true },
                    shape = RoundedCornerShape(18.dp),
                    color = DangerBg,
                    border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = DangerRed, modifier = Modifier.size(20.dp))
                        Text(
                            "Keluar dari Akun",
                            style = MaterialTheme.typography.titleMedium,
                            color = DangerRed,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }

    if (confirmLogout) {
        ConfirmDialog(
            title = "Keluar dari akun?",
            message = "Sesi aktif pada perangkat ini akan dihapus dan Anda perlu masuk kembali.",
            confirmLabel = "Ya, keluar",
            onConfirm = {
                confirmLogout = false
                onLogout()
            },
            onDismiss = { confirmLogout = false },
        )
    }
}

@Composable
private fun MetricMiniCard(icon: ImageVector, label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(SoftMint),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
            }
            Text(value, style = TabularTimeLarge.copy(fontSize = MaterialTheme.typography.titleMedium.fontSize), color = InkPrimary, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = InkSecondary, maxLines = 1)
        }
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            color = InkPrimary,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 16.dp),
        )
    }
}

@Composable
private fun ProfileMenuRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    SoftCard(onClick = onClick, contentPadding = 14.dp) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SoftMint),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = InkPrimary, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
            }
            Icon(
                Icons.AutoMirrored.Rounded.ArrowForwardIos,
                contentDescription = null,
                tint = InkTertiary,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}
