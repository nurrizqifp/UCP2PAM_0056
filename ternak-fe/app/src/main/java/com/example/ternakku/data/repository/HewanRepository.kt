package com.example.ternakku.data.repository

import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.Hewan
import com.example.ternakku.data.remote.HewanRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class HewanRepository(
    private val api: ApiService,
) {
    private val _items = MutableStateFlow<List<Hewan>>(emptyList())
    val items: StateFlow<List<Hewan>> = _items.asStateFlow()

    fun observeById(id: Int): Flow<Hewan?> = items.map { list -> list.firstOrNull { it.id == id } }

    fun observe(id: Int): Flow<Hewan?> = observeById(id)

    fun findCached(id: Int): Hewan? = _items.value.firstOrNull { it.id == id }

    fun clearCache() {
        _items.value = emptyList()
    }

    suspend fun refresh(): Result<List<Hewan>> {
        val res = safeCall { api.getAll() }.getOrElse { return Result.failure(it) }
        val list = res.data.orEmpty()
        _items.value = list
        return Result.success(list)
    }

    suspend fun fetch(id: Int): Result<Hewan> {
        val res = safeCall { api.getById(id) }.getOrElse { return Result.failure(it) }
        val item = res.data ?: return Result.failure(ApiException(404, "Data tidak ditemukan di kandang."))
        upsert(item)
        return Result.success(item)
    }

    suspend fun create(request: HewanRequest): Result<Hewan> {
        val res = safeCall { api.create(request) }.getOrElse { return Result.failure(it) }
        val item = res.data ?: return Result.failure(ApiException(null, "Respons server kosong."))
        _items.update { current ->
            listOf(item) + current.filterNot { it.id == item.id }
        }
        return Result.success(item)
    }

    suspend fun update(id: Int, request: HewanRequest): Result<Hewan> {
        val res = safeCall { api.update(id, request) }.getOrElse { return Result.failure(it) }
        val item = res.data ?: return Result.failure(ApiException(null, "Respons server kosong."))
        upsert(item)
        return Result.success(item)
    }

    suspend fun delete(id: Int): Result<String> {
        val res = safeCall { api.delete(id) }.getOrElse { return Result.failure(it) }
        _items.update { current -> current.filterNot { it.id == id } }
        return Result.success(res.message ?: "Data hewan berhasil dihapus")
    }

    private fun upsert(item: Hewan) {
        _items.update { current ->
            val idx = current.indexOfFirst { it.id == item.id }
            if (idx >= 0) {
                current.toMutableList().apply { set(idx, item) }
            } else {
                listOf(item) + current
            }
        }
    }
}
