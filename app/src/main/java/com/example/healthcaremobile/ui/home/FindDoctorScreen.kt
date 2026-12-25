package com.example.healthcaremobile.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.healthcaremobile.ui.components.DoctorCard
import com.example.healthcaremobile.ui.components.DoctorCardShimmer
import com.example.healthcaremobile.ui.components.EmptyState
import com.example.healthcaremobile.ui.components.ErrorBanner
import com.example.healthcaremobile.ui.components.SpecialtyIconTile
import com.example.healthcaremobile.ui.components.polyclinicIcon
import com.example.healthcaremobile.ui.theme.CardBorder
import com.example.healthcaremobile.ui.theme.EmeraldPrimary
import com.example.healthcaremobile.ui.theme.InkPrimary
import com.example.healthcaremobile.ui.theme.InkSecondary
import com.example.healthcaremobile.ui.theme.ScreenBackground
import com.example.healthcaremobile.ui.theme.SoftMint

@Composable
fun FindDoctorTab(
    state: CatalogViewModel.UiState,
    onQueryChange: (String) -> Unit,
    onSelectPolyclinic: (Int?) -> Unit,
    onRetry: () -> Unit,
    onBookDoctor: (Long) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ScreenBackground),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Cari Dokter & Poli", style = MaterialTheme.typography.headlineMedium, color = InkPrimary)
                Text(
                    "Pilih poliklinik atau cari dokter sesuai kebutuhan konsultasi Anda.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                )
            }
        }

        // Search bar
        item {
            OutlinedTextField(
                value = state.query,
                onValueChange = onQueryChange,
                placeholder = { Text("Cari nama dokter, spesialis, atau poli…", color = InkSecondary) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = EmeraldPrimary) },
                trailingIcon = {
                    if (state.query.isNotBlank()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Hapus", tint = InkSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldPrimary,
                    unfocusedBorderColor = CardBorder,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // Specialization / Polyclinic soft-mint icon grid (gaya gambar referensi tengah)
        if (state.polyclinics.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Kategori Poliklinik", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                    state.polyclinics.chunked(3).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            row.forEach { poli ->
                                SpecialtyIconTile(
                                    label = poli.nama,
                                    icon = polyclinicIcon(poli.nama),
                                    selected = state.selectedPoliId == poli.idPolyclinic,
                                    onClick = { onSelectPolyclinic(poli.idPolyclinic) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            repeat(3 - row.size) {
                                androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Horizontal pill filter chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = state.selectedPoliId == null,
                        onClick = { onSelectPolyclinic(null) },
                        label = { Text("Semua") },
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
                items(state.polyclinics, key = { it.idPolyclinic }) { poli ->
                    FilterChip(
                        selected = state.selectedPoliId == poli.idPolyclinic,
                        onClick = { onSelectPolyclinic(poli.idPolyclinic) },
                        label = { Text(poli.nama.removePrefix("Poli ")) },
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

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Daftar Dokter Aktif",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                )
                Text(
                    "${state.doctors.size} dokter",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary,
                )
            }
        }

        state.error?.let { msg ->
            item { ErrorBanner(msg, onRetry = onRetry) }
        }

        if (state.loading && state.doctors.isEmpty()) {
            items(4) { DoctorCardShimmer() }
        } else if (!state.loading && state.doctors.isEmpty()) {
            item {
                EmptyState(
                    title = "Dokter tidak ditemukan",
                    message = "Coba ubah kata kunci pencarian atau pilih kategori poliklinik lain.",
                    icon = Icons.Outlined.PersonSearch,
                    actionLabel = "Reset Filter",
                    onAction = {
                        onQueryChange("")
                        onSelectPolyclinic(null)
                    },
                )
            }
        } else {
            items(state.doctors, key = { it.idDoctor }) { doctor ->
                DoctorCard(
                    name = doctor.nama,
                    specialization = doctor.spesialisasi.nama,
                    polyclinic = doctor.poliklinik.nama,
                    experienceYears = doctor.pengalamanTahun,
                    actionLabel = "Buat Janji",
                    onAction = { onBookDoctor(doctor.idDoctor) },
                )
            }
        }
    }
}
