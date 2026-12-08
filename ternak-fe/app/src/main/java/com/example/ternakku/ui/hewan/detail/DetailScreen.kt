package com.example.ternakku.ui.hewan.detail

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.remote.Hewan
import com.example.ternakku.ui.AppViewModelProvider
import com.example.ternakku.ui.components.AnimalPanel
import com.example.ternakku.ui.components.Caption
import com.example.ternakku.ui.components.DoubleRule
import com.example.ternakku.ui.components.EarTag
import com.example.ternakku.ui.components.ErrorNote
import com.example.ternakku.ui.components.InkButton
import com.example.ternakku.ui.components.LineButton
import com.example.ternakku.ui.components.StatusMark
import com.example.ternakku.ui.theme.Barn
import com.example.ternakku.ui.theme.Ink
import com.example.ternakku.ui.theme.InkSoft
import com.example.ternakku.ui.theme.Numeric
import com.example.ternakku.ui.theme.Paper
import com.example.ternakku.ui.theme.PaperDeep
import com.example.ternakku.ui.theme.Pasture
import com.example.ternakku.ui.theme.Rule
import com.example.ternakku.util.formatDate
import com.example.ternakku.util.formatTimestamp
import com.example.ternakku.util.rupiah
import com.example.ternakku.util.umur

@Composable
fun DetailScreen(
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
    viewModel: DetailViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.message) {
        val msg = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeMessage()
    }

    LaunchedEffect(state.deleted) {
        if (state.deleted) {
            viewModel.consumeDeleted()
            onBack()
        }
    }

    val currentHewan = state.hewan
    if (showDeleteDialog && currentHewan != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = Paper,
            shape = RoundedCornerShape(2.dp),
            tonalElevation = 0.dp,
            title = {
                Text(
                    text = "Hapus catatan ${currentHewan.nama}?",
                    style = MaterialTheme.typography.titleLarge,
                    color = Ink,
                )
            },
            text = {
                Text(
                    text = "Catatan lot #%03d akan dihapus permanen dari katalog ternak.".format(currentHewan.id),
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.delete()
                    },
                ) {
                    Text(
                        text = "HAPUS",
                        style = MaterialTheme.typography.labelLarge,
                        color = Barn,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(
                        text = "BATAL",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkSoft,
                    )
                }
            },
        )
    }

    Scaffold(
        containerColor = Paper,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(2.dp),
                    containerColor = Ink,
                    contentColor = Paper,
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Paper)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(bottom = innerPadding.calculateBottomPadding()),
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
                        text = "← KEMBALI",
                        style = MaterialTheme.typography.labelMedium,
                        color = Ink,
                        modifier = Modifier
                            .clip(RoundedCornerShape(2.dp))
                            .clickable(onClick = onBack)
                            .padding(vertical = 4.dp),
                    )
                    Caption(text = "Katalog Ternak")
                }
                Spacer(modifier = Modifier.height(8.dp))
                DoubleRule()
            }

            when {
                state.loading && currentHewan == null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Ink,
                                strokeWidth = 2.dp,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Caption(text = "Membuka kartu ternak...")
                        }
                    }
                }

                state.error != null && currentHewan == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                    ) {
                        ErrorNote(
                            message = state.error!!,
                            onRetry = viewModel::reload,
                        )
                    }
                }

                currentHewan != null -> {
                    DetailContent(
                        hewan = currentHewan,
                        mutating = state.mutating,
                        error = state.error,
                        onRetry = viewModel::reload,
                        onToggleStatus = viewModel::toggleStatus,
                        onEdit = { onEdit(currentHewan.id) },
                        onRequestDelete = { showDeleteDialog = true },
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailContent(
    hewan: Hewan,
    mutating: Boolean,
    error: String?,
    onRetry: () -> Unit,
    onToggleStatus: () -> Unit,
    onEdit: () -> Unit,
    onRequestDelete: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
        if (!error.isNullOrBlank()) {
            ErrorNote(message = error, onRetry = onRetry)
            Spacer(modifier = Modifier.height(16.dp))
        }

        AnimalPanel(
            jenis = hewan.jenis,
            lotNumber = hewan.id,
            isTerjual = hewan.isTerjual,
            hangTag = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
        )

        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EarTag(
                lotNumber = hewan.id,
                isTerjual = hewan.isTerjual,
                compact = false,
            )
            StatusMark(isTerjual = hewan.isTerjual)
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = hewan.nama,
            style = MaterialTheme.typography.displaySmall,
            color = Ink,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = rupiah(hewan.harga),
            style = Numeric.copy(fontSize = 22.sp, lineHeight = 28.sp),
            color = if (hewan.isTerjual) InkSoft else Pasture,
        )

        Spacer(modifier = Modifier.height(18.dp))
        DoubleRule()
        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(2.dp))
                .background(PaperDeep.copy(alpha = 0.45f))
                .border(1.dp, Rule, RoundedCornerShape(2.dp)),
        ) {
            DetailFieldRow(label = "Nomor Lot", value = "#%03d".format(hewan.id), numeric = true)
            FieldDivider()
            DetailFieldRow(label = "Jenis", value = hewan.jenis)
            FieldDivider()
            DetailFieldRow(label = "Tanggal Lahir", value = formatDate(hewan.tanggalLahir))
            FieldDivider()
            DetailFieldRow(label = "Umur", value = umur(hewan.tanggalLahir))
            FieldDivider()
            DetailFieldRow(label = "Harga", value = rupiah(hewan.harga), numeric = true)
            FieldDivider()
            DetailFieldRow(
                label = "Status",
                value = if (hewan.isTerjual) "Terjual" else "Tersedia",
            )
            FieldDivider()
            DetailFieldRow(label = "Dicatat", value = formatTimestamp(hewan.createdAt))
            FieldDivider()
            DetailFieldRow(label = "Diperbarui", value = formatTimestamp(hewan.updatedAt))
        }

        Spacer(modifier = Modifier.height(24.dp))
        InkButton(
            text = if (hewan.isTerjual) "Kembalikan ke tersedia" else "Tandai terjual",
            onClick = onToggleStatus,
            loading = mutating,
            containerColor = if (hewan.isTerjual) Pasture else Ink,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            LineButton(
                text = "Ubah",
                onClick = onEdit,
                enabled = !mutating,
                modifier = Modifier.weight(1f),
            )
            LineButton(
                text = "Hapus",
                onClick = onRequestDelete,
                enabled = !mutating,
                color = Barn,
                borderColor = Barn.copy(alpha = 0.55f),
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun DetailFieldRow(
    label: String,
    value: String,
    numeric: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Caption(text = label)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = if (numeric) Numeric else MaterialTheme.typography.bodyMedium,
            color = Ink,
        )
    }
}

@Composable
private fun FieldDivider() {
    HorizontalDivider(thickness = 1.dp, color = Rule)
}
