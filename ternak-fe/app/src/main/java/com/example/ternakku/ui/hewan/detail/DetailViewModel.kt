package com.example.ternakku.ui.hewan.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.remote.Hewan
import com.example.ternakku.data.remote.HewanRequest
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal fun buildToggleStatusRequest(hewan: Hewan): HewanRequest {
    return HewanRequest(
        nama = hewan.nama,
        jenis = hewan.jenis,
        tanggalLahir = hewan.tanggalLahir,
        harga = hewan.harga,
        status = if (hewan.isTerjual) "tersedia" else "terjual",
    )
}

private data class DetailActionState(
    val loading: Boolean = false,
    val mutating: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val deleted: Boolean = false,
)

data class DetailUiState(
    val hewan: Hewan? = null,
    val loading: Boolean = false,
    val mutating: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val deleted: Boolean = false,
)

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val hewanRepository: HewanRepository,
) : ViewModel() {

    private val hewanId: Int = savedStateHandle.get<Int>(Routes.ARG_ID) ?: -1
    private val cachedInitial = hewanRepository.findCached(hewanId)

    private val _actionState = MutableStateFlow(
        DetailActionState(loading = cachedInitial == null),
    )

    val uiState: StateFlow<DetailUiState> = combine(
        hewanRepository.observe(hewanId),
        _actionState,
    ) { hewan, action ->
        DetailUiState(
            hewan = hewan,
            loading = action.loading && hewan == null,
            mutating = action.mutating,
            error = action.error,
            message = action.message,
            deleted = action.deleted,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DetailUiState(
            hewan = cachedInitial,
            loading = cachedInitial == null,
        ),
    )

    init {
        reload()
    }

    fun reload() {
        if (hewanId <= 0) {
            _actionState.update {
                it.copy(loading = false, error = "Nomor lot ternak tidak valid.")
            }
            return
        }
        viewModelScope.launch {
            _actionState.update {
                it.copy(loading = uiState.value.hewan == null, error = null)
            }
            hewanRepository.fetch(hewanId)
                .onSuccess {
                    _actionState.update { it.copy(loading = false, error = null) }
                }
                .onFailure { err ->
                    _actionState.update {
                        it.copy(
                            loading = false,
                            error = err.message ?: "Gagal memuat detail ternak.",
                        )
                    }
                }
        }
    }

    fun toggleStatus() {
        val current = uiState.value.hewan ?: return
        if (_actionState.value.mutating) return

        val nextStatusTerjual = !current.isTerjual
        viewModelScope.launch {
            _actionState.update { it.copy(mutating = true, error = null) }
            hewanRepository.update(current.id, buildToggleStatusRequest(current))
                .onSuccess {
                    _actionState.update {
                        it.copy(
                            mutating = false,
                            message = if (nextStatusTerjual) {
                                "Ditandai terjual."
                            } else {
                                "Dikembalikan ke tersedia."
                            },
                        )
                    }
                }
                .onFailure { err ->
                    _actionState.update {
                        it.copy(
                            mutating = false,
                            message = err.message ?: "Gagal memperbarui status.",
                        )
                    }
                }
        }
    }

    fun delete() {
        if (hewanId <= 0 || _actionState.value.mutating) return
        viewModelScope.launch {
            _actionState.update { it.copy(mutating = true, error = null) }
            hewanRepository.delete(hewanId)
                .onSuccess {
                    _actionState.update {
                        it.copy(mutating = false, deleted = true)
                    }
                }
                .onFailure { err ->
                    _actionState.update {
                        it.copy(
                            mutating = false,
                            message = err.message ?: "Gagal menghapus catatan ternak.",
                        )
                    }
                }
        }
    }

    fun consumeMessage() {
        _actionState.update { it.copy(message = null) }
    }

    fun consumeDeleted() {
        _actionState.update { it.copy(deleted = false) }
    }
}
