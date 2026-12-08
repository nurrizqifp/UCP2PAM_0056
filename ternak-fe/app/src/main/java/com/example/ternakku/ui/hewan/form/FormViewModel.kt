package com.example.ternakku.ui.hewan.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.remote.Hewan
import com.example.ternakku.data.remote.HewanRequest
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.ui.navigation.Routes
import com.example.ternakku.util.parseDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

val JenisCepat = listOf("Sapi", "Kambing", "Domba", "Kerbau", "Ayam", "Bebek")

internal fun sanitizeHargaDigits(raw: String): String =
    raw.filter { it.isDigit() }.take(12)

internal data class FormValidation(
    val namaError: String? = null,
    val jenisError: String? = null,
    val tanggalError: String? = null,
    val hargaError: String? = null,
    val parsedHarga: Long? = null,
) {
    val isValid: Boolean
        get() = namaError == null &&
            jenisError == null &&
            tanggalError == null &&
            hargaError == null &&
            parsedHarga != null
}

internal fun validateHewanForm(
    nama: String,
    jenis: String,
    tanggalLahir: String,
    hargaDigits: String,
    today: LocalDate = LocalDate.now(),
): FormValidation {
    val namaError = if (nama.trim().isEmpty()) "Nama ternak wajib diisi." else null
    val jenisError = if (jenis.trim().isEmpty()) "Jenis ternak wajib diisi." else null

    val parsedDate = parseDate(tanggalLahir)
    val tanggalError = when {
        tanggalLahir.isBlank() || parsedDate == null -> "Tanggal lahir wajib dipilih."
        parsedDate.isAfter(today) -> "Tanggal lahir tidak boleh di masa depan."
        else -> null
    }

    val parsedHarga = hargaDigits.toLongOrNull()
    val hargaError = if (parsedHarga == null || parsedHarga <= 0L) {
        "Harga harus lebih dari 0."
    } else {
        null
    }

    return FormValidation(
        namaError = namaError,
        jenisError = jenisError,
        tanggalError = tanggalError,
        hargaError = hargaError,
        parsedHarga = parsedHarga,
    )
}

data class FormUiState(
    val isEdit: Boolean = false,
    val editId: Int = -1,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val hargaDigits: String = "",
    val status: String = "tersedia",
    val namaError: String? = null,
    val jenisError: String? = null,
    val tanggalError: String? = null,
    val hargaError: String? = null,
    val loadingInitial: Boolean = false,
    val loadError: String? = null,
    val saving: Boolean = false,
    val serverError: String? = null,
    val savedHewanId: Int? = null,
)

class FormViewModel(
    savedStateHandle: SavedStateHandle,
    private val hewanRepository: HewanRepository,
) : ViewModel() {

    private val editId: Int = savedStateHandle.get<Int>(Routes.ARG_ID) ?: -1
    private val isEdit: Boolean = editId > 0

    private val _uiState = MutableStateFlow(
        FormUiState(
            isEdit = isEdit,
            editId = editId,
            loadingInitial = isEdit && hewanRepository.findCached(editId) == null,
        ),
    )
    val uiState: StateFlow<FormUiState> = _uiState.asStateFlow()

    init {
        if (isEdit) {
            val cached = hewanRepository.findCached(editId)
            if (cached != null) {
                applyLoadedHewan(cached)
            } else {
                loadForEdit()
            }
        }
    }

    fun loadForEdit() {
        if (!isEdit) return
        viewModelScope.launch {
            _uiState.update { it.copy(loadingInitial = true, loadError = null) }
            hewanRepository.fetch(editId)
                .onSuccess { hewan ->
                    applyLoadedHewan(hewan)
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            loadingInitial = false,
                            loadError = err.message ?: "Gagal memuat data ternak.",
                        )
                    }
                }
        }
    }

    private fun applyLoadedHewan(hewan: Hewan) {
        _uiState.update {
            it.copy(
                nama = hewan.nama,
                jenis = hewan.jenis,
                tanggalLahir = hewan.tanggalLahir.orEmpty(),
                hargaDigits = if (hewan.harga > 0L) hewan.harga.toString() else "",
                status = if (hewan.isTerjual) "terjual" else "tersedia",
                loadingInitial = false,
                loadError = null,
            )
        }
    }

    fun onNamaChange(value: String) {
        _uiState.update { it.copy(nama = value, namaError = null, serverError = null) }
    }

    fun onJenisChange(value: String) {
        _uiState.update { it.copy(jenis = value, jenisError = null, serverError = null) }
    }

    fun onTanggalChange(date: LocalDate) {
        _uiState.update {
            it.copy(
                tanggalLahir = date.format(DateTimeFormatter.ISO_LOCAL_DATE),
                tanggalError = null,
                serverError = null,
            )
        }
    }

    fun onHargaChange(raw: String) {
        _uiState.update {
            it.copy(
                hargaDigits = sanitizeHargaDigits(raw),
                hargaError = null,
                serverError = null,
            )
        }
    }

    fun onStatusChange(status: String) {
        val normalized = if (status.equals("terjual", ignoreCase = true)) "terjual" else "tersedia"
        _uiState.update { it.copy(status = normalized, serverError = null) }
    }

    fun consumeSaved() {
        _uiState.update { it.copy(savedHewanId = null) }
    }

    fun submit() {
        val current = _uiState.value
        if (current.saving || current.loadingInitial) return

        val validation = validateHewanForm(
            nama = current.nama,
            jenis = current.jenis,
            tanggalLahir = current.tanggalLahir,
            hargaDigits = current.hargaDigits,
        )

        if (!validation.isValid) {
            _uiState.update {
                it.copy(
                    namaError = validation.namaError,
                    jenisError = validation.jenisError,
                    tanggalError = validation.tanggalError,
                    hargaError = validation.hargaError,
                    serverError = null,
                )
            }
            return
        }

        val request = HewanRequest(
            nama = current.nama.trim(),
            jenis = current.jenis.trim(),
            tanggalLahir = current.tanggalLahir,
            harga = validation.parsedHarga!!,
            status = current.status,
        )

        _uiState.update { it.copy(saving = true, serverError = null) }
        viewModelScope.launch {
            val result = if (isEdit) {
                hewanRepository.update(editId, request)
            } else {
                hewanRepository.create(request)
            }
            result
                .onSuccess { hewan ->
                    _uiState.update { it.copy(saving = false, savedHewanId = hewan.id) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            saving = false,
                            serverError = err.message ?: "Gagal menyimpan catatan ternak.",
                        )
                    }
                }
        }
    }
}
