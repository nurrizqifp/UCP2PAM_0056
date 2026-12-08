package com.example.ternakku.ui.hewan.list

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.remote.Hewan
import com.example.ternakku.ui.AppViewModelProvider
import com.example.ternakku.ui.components.AnimalPanel
import com.example.ternakku.ui.components.BrandMark
import com.example.ternakku.ui.components.Caption
import com.example.ternakku.ui.components.DoubleRule
import com.example.ternakku.ui.components.EmptyNote
import com.example.ternakku.ui.components.ErrorNote
import com.example.ternakku.ui.components.FenceLine
import com.example.ternakku.ui.components.LedgerField
import com.example.ternakku.ui.components.StatusMark
import com.example.ternakku.ui.theme.Barn
import com.example.ternakku.ui.theme.Ink
import com.example.ternakku.ui.theme.InkSoft
import com.example.ternakku.ui.theme.Numeric
import com.example.ternakku.ui.theme.Paper
import com.example.ternakku.ui.theme.PaperDeep
import com.example.ternakku.ui.theme.Pasture
import com.example.ternakku.ui.theme.Rule
import com.example.ternakku.util.rupiah
import com.example.ternakku.util.rupiahCompact
import com.example.ternakku.util.umur

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(
    onItemClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    viewModel: ListViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = Paper,
            shape = RoundedCornerShape(2.dp),
            tonalElevation = 0.dp,
            title = {
                Text(
                    text = "Keluar dari buku catatan?",
                    style = MaterialTheme.typography.titleLarge,
                    color = Ink,
                )
            },
            text = {
                Text(
                    text = "Sesi akun ini akan ditutup. Kamu bisa masuk lagi kapan saja.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout()
                    },
                ) {
                    Text(
                        text = "KELUAR",
                        style = MaterialTheme.typography.labelLarge,
                        color = Barn,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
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
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                shape = RoundedCornerShape(2.dp),
                containerColor = Ink,
                contentColor = Paper,
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp,
                    focusedElevation = 0.dp,
                    hoveredElevation = 0.dp,
                ),
                modifier = Modifier.navigationBarsPadding(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "+ CATAT TERNAK",
                        style = MaterialTheme.typography.labelLarge,
                        color = Paper,
                    )
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Paper)
                .statusBarsPadding()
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
                    Caption(
                        text = if (state.username.isNotBlank()) {
                            "TernakKU · ${state.username}"
                        } else {
                            "TernakKU"
                        },
                    )
                    Text(
                        text = "KELUAR",
                        style = MaterialTheme.typography.labelMedium,
                        color = Barn,
                        modifier = Modifier
                            .clip(RoundedCornerShape(2.dp))
                            .border(1.dp, Rule, RoundedCornerShape(2.dp))
                            .clickable { showLogoutDialog = true }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BrandMark(size = 30.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Katalog Ternak",
                        style = MaterialTheme.typography.displaySmall,
                        color = Ink,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                DoubleRule()
                Spacer(modifier = Modifier.height(10.dp))
                FenceLine()
                Spacer(modifier = Modifier.height(10.dp))

                SummaryStrip(summary = state.summary)

                Spacer(modifier = Modifier.height(14.dp))
                LedgerField(
                    label = "Cari di kandang",
                    value = state.query,
                    onValueChange = viewModel::onQueryChange,
                    placeholder = "Cari nama atau jenis...",
                    trailing = if (state.query.isNotEmpty()) {
                        {
                            Caption(
                                text = "HAPUS",
                                color = Barn,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(2.dp))
                                    .clickable { viewModel.onQueryChange("") }
                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                            )
                        }
                    } else {
                        null
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                )

                Spacer(modifier = Modifier.height(12.dp))
                FilterBar(
                    selected = state.filter,
                    onSelect = viewModel::onFilterChange,
                )
            }

            HorizontalDivider(thickness = 1.dp, color = Rule)

            PullToRefreshBox(
                isRefreshing = state.refreshing,
                onRefresh = { viewModel.refresh(pullToRefresh = true) },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                when {
                    state.initialLoading -> {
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
                                Caption(text = "Membuka catatan kandang...")
                            }
                        }
                    }

                    state.error != null && state.allItems.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            ErrorNote(
                                message = state.error!!,
                                onRetry = { viewModel.refresh() },
                            )
                        }
                    }

                    state.visibleItems.isEmpty() -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 96.dp),
                        ) {
                            if (state.error != null) {
                                item {
                                    Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                                        ErrorNote(
                                            message = state.error!!,
                                            onRetry = { viewModel.refresh() },
                                        )
                                    }
                                }
                            }
                            item {
                                if (state.allItems.isEmpty()) {
                                    EmptyNote(
                                        title = "Kandang masih kosong.",
                                        subtitle = "Belum ada ternak dicatat. Mulai catat hewan pertamamu.",
                                        actionLabel = "Catat ternak",
                                        onAction = onAddClick,
                                    )
                                } else {
                                    EmptyNote(
                                        title = "Tidak ada ternak yang cocok.",
                                        subtitle = "Coba ubah pencarian atau pilih filter lain.",
                                        actionLabel = "Reset filter",
                                        onAction = {
                                            viewModel.onQueryChange("")
                                            viewModel.onFilterChange(StatusFilter.SEMUA)
                                        },
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 96.dp),
                        ) {
                            if (state.error != null) {
                                item {
                                    Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                                        ErrorNote(
                                            message = state.error!!,
                                            onRetry = { viewModel.refresh() },
                                        )
                                    }
                                }
                            }

                            items(
                                items = state.visibleItems,
                                key = { it.id },
                            ) { hewan ->
                                HewanLedgerRow(
                                    hewan = hewan,
                                    onClick = { onItemClick(hewan.id) },
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 20.dp),
                                    thickness = 1.dp,
                                    color = Rule,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStrip(summary: ListSummary) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(2.dp))
            .background(PaperDeep)
            .border(1.dp, Rule, RoundedCornerShape(2.dp)),
    ) {
        SummaryCell(
            label = "Jumlah",
            value = "${summary.totalCount} ekor",
            valueColor = Ink,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(Rule),
        )
        SummaryCell(
            label = "Tersedia",
            value = "${summary.tersediaCount} ekor",
            valueColor = Pasture,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(Rule),
        )
        SummaryCell(
            label = "Nilai stok",
            value = rupiahCompact(summary.nilaiStokTersedia),
            valueColor = Ink,
            modifier = Modifier.weight(1.25f),
        )
    }
}

@Composable
private fun SummaryCell(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Caption(text = label)
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            style = Numeric,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun FilterBar(
    selected: StatusFilter,
    onSelect: (StatusFilter) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StatusFilter.entries.forEach { filter ->
            val isSelected = filter == selected
            val activeBg = when (filter) {
                StatusFilter.SEMUA -> Ink
                StatusFilter.TERSEDIA -> Pasture
                StatusFilter.TERJUAL -> Barn
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (isSelected) activeBg else Color.Transparent)
                    .border(
                        BorderStroke(1.dp, if (isSelected) activeBg else Rule),
                        RoundedCornerShape(2.dp),
                    )
                    .clickable { onSelect(filter) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = filter.label.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) Paper else InkSoft,
                )
            }
        }
    }
}

@Composable
private fun HewanLedgerRow(
    hewan: Hewan,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnimalPanel(
            jenis = hewan.jenis,
            lotNumber = hewan.id,
            isTerjual = hewan.isTerjual,
            hangTag = true,
            modifier = Modifier.size(width = 88.dp, height = 70.dp),
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = hewan.nama,
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${hewan.jenis} · ${umur(hewan.tanggalLahir)}",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = rupiah(hewan.harga),
                style = Numeric,
                color = if (hewan.isTerjual) InkSoft else Ink,
            )
        }

        Spacer(modifier = Modifier.width(10.dp))
        StatusMark(isTerjual = hewan.isTerjual)
    }
}
