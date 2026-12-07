package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** Nilai status sesuai backend. */
object HewanStatus {
    const val TERSEDIA = "tersedia"
    const val TERJUAL = "terjual"
}

enum class HewanFilter(val label: String) {
    SEMUA("Semua"),
    TERSEDIA("Tersedia"),
    TERJUAL("Terjual")
}

enum class HewanSort(val label: String) {
    TERBARU("Terbaru"),
    TERLAMA("Terlama"),
    NAMA_AZ("Nama A-Z"),
    NAMA_ZA("Nama Z-A")
}

/** Kejadian sekali pakai yang memicu navigasi atau snackbar. */
sealed interface HewanEvent {
    data class Saved(val message: String) : HewanEvent
    data class Deleted(val message: String) : HewanEvent
}

data class HewanUiState(
    val hewanList: List<Hewan> = emptyList(),
    val selectedHewan: Hewan? = null,

    val isLoading: Boolean = false,
    val isDetailLoading: Boolean = false,
    val isSaving: Boolean = false,

    val errorMessage: String? = null,
    val detailError: String? = null,
    val actionError: String? = null,

    val searchQuery: String = "",
    val filter: HewanFilter = HewanFilter.SEMUA,
    val sortOption: HewanSort = HewanSort.TERBARU
) {
    // ---------- Statistik dashboard ----------
    val total: Int
        get() = hewanList.size

    val tersedia: Int
        get() = hewanList.count { it.status.equals(HewanStatus.TERSEDIA, ignoreCase = true) }

    val terjual: Int
        get() = hewanList.count { it.status.equals(HewanStatus.TERJUAL, ignoreCase = true) }

    /** Tersedia / total x 100. Bernilai 0 jika belum ada hewan. */
    val availabilityPercent: Int
        get() = if (total == 0) 0 else (tersedia * 100.0 / total).roundToInt()

    /** Maksimal tiga hewan terbaru (id terbesar = paling akhir ditambahkan). */
    val latest: List<Hewan>
        get() = hewanList.sortedByDescending { it.id }.take(3)

    // ---------- Daftar hasil search, filter, sort ----------
    val visibleList: List<Hewan>
        get() {
            val query = searchQuery.trim()

            val filtered = hewanList
                .filter { hewan ->
                    when (filter) {
                        HewanFilter.SEMUA -> true
                        HewanFilter.TERSEDIA ->
                            hewan.status.equals(HewanStatus.TERSEDIA, ignoreCase = true)
                        HewanFilter.TERJUAL ->
                            hewan.status.equals(HewanStatus.TERJUAL, ignoreCase = true)
                    }
                }
                .filter { hewan ->
                    query.isEmpty() ||
                            hewan.nama.contains(query, ignoreCase = true) ||
                            hewan.jenis.contains(query, ignoreCase = true)
                }

            return when (sortOption) {
                HewanSort.TERBARU -> filtered.sortedByDescending { it.id }
                HewanSort.TERLAMA -> filtered.sortedBy { it.id }
                HewanSort.NAMA_AZ -> filtered.sortedBy { it.nama.lowercase() }
                HewanSort.NAMA_ZA -> filtered.sortedByDescending { it.nama.lowercase() }
            }
        }

    /** True jika pencarian atau filter sedang aktif. */
    val isFiltering: Boolean
        get() = searchQuery.isNotBlank() || filter != HewanFilter.SEMUA
}

class HewanViewModel : ViewModel() {

    private val repository = HewanRepository()

    private val _uiState = MutableStateFlow(HewanUiState())
    val uiState: StateFlow<HewanUiState> = _uiState.asStateFlow()

    private val _events = Channel<HewanEvent>(Channel.BUFFERED)
    val events: Flow<HewanEvent> = _events.receiveAsFlow()

    // =========================
    // SEARCH, FILTER, SORT
    // =========================

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setFilter(filter: HewanFilter) {
        _uiState.update { it.copy(filter = filter) }
    }

    fun setSort(sort: HewanSort) {
        _uiState.update { it.copy(sortOption = sort) }
    }

    // =========================
    // READ
    // =========================

    fun loadHewan() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null)
            }

            repository.getAllHewan().fold(
                onSuccess = { data ->
                    _uiState.update {
                        it.copy(hewanList = data, isLoading = false)
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal mengambil data hewan"
                        )
                    }
                }
            )
        }
    }

    fun loadDetail(id: Int) {
        viewModelScope.launch {
            // Pakai data dari list lebih dulu agar layar tidak kosong.
            val cached = _uiState.value.hewanList.firstOrNull { it.id == id }

            _uiState.update {
                it.copy(
                    selectedHewan = cached,
                    isDetailLoading = cached == null,
                    detailError = null
                )
            }

            repository.getHewanById(id).fold(
                onSuccess = { data ->
                    _uiState.update {
                        it.copy(selectedHewan = data, isDetailLoading = false)
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isDetailLoading = false,
                            // Jika data cache sudah tampil, kegagalan refresh tidak mengganggu.
                            detailError = if (cached == null) {
                                error.message ?: "Gagal mengambil detail hewan"
                            } else {
                                null
                            }
                        )
                    }
                }
            )
        }
    }

    // =========================
    // CREATE
    // =========================

    fun createHewan(request: HewanRequest) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSaving = true, actionError = null)
            }

            repository.createHewan(request).fold(
                onSuccess = { data ->
                    _uiState.update {
                        it.copy(
                            hewanList = it.hewanList + data,
                            isSaving = false
                        )
                    }
                    _events.send(HewanEvent.Saved("Data hewan berhasil ditambahkan"))
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            actionError = error.message ?: "Gagal menambahkan hewan"
                        )
                    }
                }
            )
        }
    }

    // =========================
    // UPDATE
    // =========================

    fun updateHewan(id: Int, request: HewanRequest) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSaving = true, actionError = null)
            }

            repository.updateHewan(id, request).fold(
                onSuccess = { data ->
                    _uiState.update {
                        it.copy(
                            hewanList = it.hewanList.map { hewan ->
                                if (hewan.id == id) data else hewan
                            },
                            selectedHewan = data,
                            isSaving = false
                        )
                    }
                    _events.send(HewanEvent.Saved("Data hewan berhasil diperbarui"))
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            actionError = error.message ?: "Gagal memperbarui hewan"
                        )
                    }
                }
            )
        }
    }

    // =========================
    // DELETE
    // =========================

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSaving = true, actionError = null)
            }

            repository.deleteHewan(id).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            hewanList = it.hewanList.filter { hewan -> hewan.id != id },
                            selectedHewan = if (it.selectedHewan?.id == id) null else it.selectedHewan,
                            isSaving = false
                        )
                    }
                    _events.send(HewanEvent.Deleted("Data hewan berhasil dihapus"))
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            actionError = error.message ?: "Gagal menghapus hewan"
                        )
                    }
                }
            )
        }
    }

    // =========================
    // UTILITAS
    // =========================

    fun clearSelectedHewan() {
        _uiState.update {
            it.copy(selectedHewan = null, detailError = null)
        }
    }

    fun clearActionError() {
        _uiState.update { it.copy(actionError = null) }
    }

    /** Mengosongkan semua data. Dipanggil saat logout agar data user lama tidak bocor. */
    fun reset() {
        _uiState.value = HewanUiState()
    }
}