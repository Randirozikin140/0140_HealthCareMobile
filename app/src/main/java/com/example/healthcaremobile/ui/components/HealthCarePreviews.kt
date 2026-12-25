package com.example.healthcaremobile.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.healthcaremobile.data.SlotDto
import com.example.healthcaremobile.ui.theme.HealthCareTheme
import com.example.healthcaremobile.ui.theme.ScreenBackground

@Preview(showBackground = true, name = "DoctorCard Preview")
@Composable
private fun PreviewDoctorCard() {
    HealthCareTheme {
        Column(
            modifier = Modifier
                .background(ScreenBackground)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DoctorCard(
                name = "dr. Budi Santoso",
                specialization = "Dokter Umum",
                polyclinic = "Poli Umum",
                experienceYears = 8,
                onAction = {},
            )
            DoctorCard(
                name = "dr. Siti Rahma, Sp.A",
                specialization = "Spesialis Anak",
                polyclinic = "Poli Anak",
                experienceYears = 10,
                selected = true,
                onAction = {},
            )
        }
    }
}

@Preview(showBackground = true, name = "DateStrip & TimeSlot Preview")
@Composable
private fun PreviewDateAndSlots() {
    val sampleDates = listOf(
        "2026-12-25",
        "2026-12-26",
        "2026-12-27",
        "2026-12-28",
        "2026-12-29",
        "2026-12-30",
        "2026-12-31",
    )
    val sampleSlots = listOf(
        SlotDto("08:00", "08:30", true),
        SlotDto("08:30", "09:00", false),
        SlotDto("09:00", "09:30", true),
        SlotDto("09:30", "10:00", true),
        SlotDto("10:00", "10:30", false),
        SlotDto("10:30", "11:00", true),
        SlotDto("11:00", "11:30", true),
        SlotDto("11:30", "12:00", true),
    )
    HealthCareTheme {
        Column(
            modifier = Modifier
                .background(ScreenBackground)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            DateStripPicker(
                dates = sampleDates,
                selectedDate = "2026-12-26",
                onDateSelected = {},
            )
            TimeOfDaySelector(selected = TimePeriod.PAGI, onSelect = {})
            TimeSlotGrid(
                slots = sampleSlots,
                selectedSlot = sampleSlots[2],
                onSlotSelected = {},
            )
        }
    }
}

@Preview(showBackground = true, name = "Status Badges & States")
@Composable
private fun PreviewStatusAndStates() {
    HealthCareTheme {
        Column(
            modifier = Modifier
                .background(ScreenBackground)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppointmentStatusBadge("Menunggu")
                AppointmentStatusBadge("Dikonfirmasi")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppointmentStatusBadge("Selesai")
                AppointmentStatusBadge("Dibatalkan")
            }
            DoctorCardShimmer()
            EmptyState(
                title = "Belum ada janji temu",
                message = "Pilih dokter dan jadwal konsultasi yang sesuai kebutuhan Anda.",
                actionLabel = "Cari Dokter",
                onAction = {},
            )
        }
    }
}
