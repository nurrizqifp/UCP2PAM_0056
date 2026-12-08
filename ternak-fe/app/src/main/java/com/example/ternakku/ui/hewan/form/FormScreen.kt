package com.example.ternakku.ui.hewan.form

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.ui.AppViewModelProvider
import com.example.ternakku.ui.components.AnimalPanel
import com.example.ternakku.ui.components.Caption
import com.example.ternakku.ui.components.DoubleRule
import com.example.ternakku.ui.components.ErrorNote
import com.example.ternakku.ui.components.InkButton
import com.example.ternakku.ui.components.LedgerField
import com.example.ternakku.ui.components.LedgerPickerField
import com.example.ternakku.ui.components.ThousandsTransformation
import com.example.ternakku.ui.theme.Barn
import com.example.ternakku.ui.theme.Ink
import com.example.ternakku.ui.theme.InkSoft
import com.example.ternakku.ui.theme.Paper
import com.example.ternakku.ui.theme.Pasture
import com.example.ternakku.ui.theme.Rule
import com.example.ternakku.util.formatDate
import com.example.ternakku.util.parseDate
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    onBack: () -> Unit,
    onSavedCreate: (Int) -> Unit,
    onSavedUpdate: () -> Unit,
    viewModel: FormViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.savedHewanId) {
        val savedId = state.savedHewanId ?: return@LaunchedEffect
        viewModel.consumeSaved()
        if (state.isEdit) {
            onSavedUpdate()
        } else {
            onSavedCreate(savedId)
        }
    }

    if (showDatePicker) {
        val today = LocalDate.now()
        val todayUtcMillis = today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val initialMillis = (parseDate(state.tanggalLahir) ?: today)
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
            .coerceAtMost(todayUtcMillis)

        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis <= todayUtcMillis
                }

                override fun isSelectableYear(year: Int): Boolean {
                    return year <= today.year
                }
            },
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            shape = RoundedCornerShape(2.dp),
            tonalElevation = 0.dp,
            colors = DatePickerDefaults.colors(containerColor = Paper),
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            viewModel.onTanggalChange(picked)
                        }
                        showDatePicker = false
                    },
                ) {
                    Text(
                        text = "PILIH",
                        style = MaterialTheme.typography.labelLarge,
                        color = Pasture,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(
                        text = "BATAL",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkSoft,
                    )
                }
            },
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = Paper,
                    titleContentColor = InkSoft,
                    headlineContentColor = Ink,
                    weekdayContentColor = InkSoft,
                    subheadContentColor = InkSoft,
                    dayContentColor = Ink,
                    disabledDayContentColor = InkSoft.copy(alpha = 0.35f),
                    selectedDayContainerColor = Ink,
                    selectedDayContentColor = Paper,
                    todayContentColor = Pasture,
                    todayDateBorderColor = Pasture,
                ),
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "← BATAL",
                    style = MaterialTheme.typography.labelMedium,
                    color = Ink,
                    modifier = Modifier
                        .clip(RoundedCornerShape(2.dp))
                        .clickable(enabled = !state.saving, onClick = onBack)
                        .padding(vertical = 4.dp),
                )
                Caption(text = "Katalog Ternak")
            }

            Spacer(modifier = Modifier.height(8.dp))
            DoubleRule()
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (state.isEdit) "Ubah catatan ternak." else "Catat ternak baru.",
                style = MaterialTheme.typography.headlineMedium,
                color = Ink,
            )
        }

        when {
            state.loadingInitial -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Ink,
                            strokeWidth = 2.dp,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Caption(text = "Mengambil catatan ternak...")
                    }
                }
            }

            state.loadError != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 20.dp),
                ) {
                    ErrorNote(
                        message = state.loadError!!,
                        onRetry = viewModel::loadForEdit,
                    )
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                ) {
                    if (!state.serverError.isNullOrBlank()) {
                        ErrorNote(message = state.serverError!!)
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    Caption(
                        text = if (state.jenis.isBlank()) {
                            "Pratinjau kandang (default sapi)"
                        } else {
                            "Pratinjau · ${state.jenis.trim()}"
                        },
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    AnimalPanel(
                        jenis = state.jenis,
                        lotNumber = if (state.isEdit) state.editId else null,
                        isTerjual = state.status.equals("terjual", ignoreCase = true),
                        hangTag = state.isEdit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp),
                    )

                    Spacer(modifier = Modifier.height(18.dp))
                    LedgerField(
                        label = "Nama ternak",
                        value = state.nama,
                        onValueChange = viewModel::onNamaChange,
                        placeholder = "mis. Sapi Limosin Jantan",
                        error = state.namaError,
                        enabled = !state.saving,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next,
                        ),
                    )

                    Spacer(modifier = Modifier.height(18.dp))
                    LedgerField(
                        label = "Jenis ternak",
                        value = state.jenis,
                        onValueChange = viewModel::onJenisChange,
                        placeholder = "Ketik atau pilih di bawah",
                        error = state.jenisError,
                        enabled = !state.saving,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next,
                        ),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    QuickJenisSelector(
                        selectedJenis = state.jenis,
                        enabled = !state.saving,
                        onSelect = viewModel::onJenisChange,
                    )

                    Spacer(modifier = Modifier.height(18.dp))
                    LedgerPickerField(
                        label = "Tanggal lahir",
                        value = if (state.tanggalLahir.isNotBlank()) formatDate(state.tanggalLahir) else "",
                        placeholder = "Pilih tanggal lahir",
                        onClick = { showDatePicker = true },
                        error = state.tanggalError,
                        enabled = !state.saving,
                    )

                    Spacer(modifier = Modifier.height(18.dp))
                    LedgerField(
                        label = "Harga",
                        value = state.hargaDigits,
                        onValueChange = viewModel::onHargaChange,
                        prefix = "Rp",
                        placeholder = "mis. 18.500.000",
                        error = state.hargaError,
                        enabled = !state.saving,
                        numeric = true,
                        visualTransformation = ThousandsTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done,
                        ),
                    )

                    Spacer(modifier = Modifier.height(18.dp))
                    Caption(text = "Status ternak")
                    Spacer(modifier = Modifier.height(8.dp))
                    StatusSelector(
                        selectedStatus = state.status,
                        enabled = !state.saving,
                        onSelect = viewModel::onStatusChange,
                    )

                    Spacer(modifier = Modifier.height(28.dp))
                    InkButton(
                        text = when {
                            state.saving -> "Menyimpan..."
                            state.isEdit -> "Simpan perubahan"
                            else -> "Simpan catatan"
                        },
                        onClick = viewModel::submit,
                        loading = state.saving,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun QuickJenisSelector(
    selectedJenis: String,
    enabled: Boolean,
    onSelect: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        JenisCepat.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowItems.forEach { option ->
                    val isSelected = selectedJenis.trim().equals(option, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (isSelected) Ink else Color.Transparent)
                            .border(
                                BorderStroke(1.dp, if (isSelected) Ink else Rule),
                                RoundedCornerShape(2.dp),
                            )
                            .clickable(enabled = enabled) { onSelect(option) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = option.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) Paper else InkSoft,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusSelector(
    selectedStatus: String,
    enabled: Boolean,
    onSelect: (String) -> Unit,
) {
    val options = listOf(
        "tersedia" to Pasture,
        "terjual" to Barn,
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        options.forEach { (value, activeColor) ->
            val isSelected = selectedStatus.equals(value, ignoreCase = true)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (isSelected) activeColor else Color.Transparent)
                    .border(
                        BorderStroke(1.dp, if (isSelected) activeColor else Rule),
                        RoundedCornerShape(2.dp),
                    )
                    .clickable(enabled = enabled) { onSelect(value) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = value.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) Paper else InkSoft,
                )
            }
        }
    }
}
