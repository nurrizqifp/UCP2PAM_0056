package com.example.ternakku.ui.hewan.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.local.SessionManager
import com.example.ternakku.data.local.SessionState
import com.example.ternakku.data.remote.Hewan
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class StatusFilter(val label: String) {
    SEMUA("Semua"),
    TERSEDIA("Tersedia"),
    TERJUAL("Terjual"),
}

data class ListSummary(
    val totalCount: Int = 0,
    val tersediaCount: Int = 0,
    val nilaiStokTersedia: Long = 0L,
)

internal fun filterHewan(
    items: List<Hewan>,
    query: String,
    filter: StatusFilter,
): List<Hewan> {
    val q = query.trim()
    return items.filter { hewan ->
        val matchesFilter = when (filter) {
            StatusFilter.SEMUA -> true
            StatusFilter.TERSEDIA -> !hewan.isTerjual
            StatusFilter.TERJUAL -> hewan.isTerjual
        }
        val matchesQuery = q.isEmpty() ||
            hewan.nama.contains(q, ignoreCase = true) ||
            hewan.jenis.contains(q, ignoreCase = true)
        matchesFilter && matchesQuery
    }
}

internal fun summarizeHewan(items: List<Hewan>): ListSummary {
    val tersedia = items.filter { !it.isTerjual }
    return ListSummary(
        totalCount = items.size,
        tersediaCount = tersedia.size,
        nilaiStokTersedia = tersedia.sumOf { it.harga },
    )
}

private data class SyncState(
    val initialLoading: Boolean = true,
    val refreshing: Boolean = false,
    val error: String? = null,
)

data class ListUiState(
    val username: String = "",
    val allItems: List<Hewan> = emptyList(),
    val visibleItems: List<Hewan> = emptyList(),
    val query: String = "",
    val filter: StatusFilter = StatusFilter.SEMUA,
    val summary: ListSummary = ListSummary(),
    val initialLoading: Boolean = true,
    val refreshing: Boolean = false,
    val error: String? = null,
)

class ListViewModel(
    private val hewanRepository: HewanRepository,
    private val authRepository: AuthRepository,
    sessionManager: SessionManager,
) : ViewModel() {

    private val _query = MutableStateFlow("")
    private val _filter = MutableStateFlow(StatusFilter.SEMUA)
    private val _syncState = MutableStateFlow(SyncState())

    val uiState: StateFlow<ListUiState> = combine(
        hewanRepository.items,
        _query,
        _filter,
        sessionManager.state,
        _syncState,
    ) { items, query, filter, session, sync ->
        val username = (session as? SessionState.LoggedIn)?.username.orEmpty()
        ListUiState(
            username = username,
            allItems = items,
            visibleItems = filterHewan(items = items, query = query, filter = filter),
            query = query,
            filter = filter,
            summary = summarizeHewan(items),
            initialLoading = sync.initialLoading && items.isEmpty(),
            refreshing = sync.refreshing,
            error = sync.error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ListUiState(),
    )

    init {
        refresh(pullToRefresh = false)
    }

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun onFilterChange(filter: StatusFilter) {
        _filter.value = filter
    }

    fun refresh(pullToRefresh: Boolean = false) {
        viewModelScope.launch {
            _syncState.update {
                if (pullToRefresh) {
                    it.copy(refreshing = true, error = null)
                } else {
                    it.copy(initialLoading = hewanRepository.items.value.isEmpty(), error = null)
                }
            }
            hewanRepository.refresh()
                .onSuccess {
                    _syncState.update {
                        it.copy(initialLoading = false, refreshing = false, error = null)
                    }
                }
                .onFailure { err ->
                    _syncState.update {
                        it.copy(
                            initialLoading = false,
                            refreshing = false,
                            error = err.message ?: "Gagal memuat catatan kandang.",
                        )
                    }
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
}
