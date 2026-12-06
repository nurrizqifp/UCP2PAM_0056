package com.example.ternakku.data.repository

import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException

class ApiException(
    val code: Int? = null,
    override val message: String,
) : Exception(message)

suspend inline fun <T, R> safeCall(
    crossinline call: suspend () -> Response<T>,
    crossinline transform: (T) -> R,
): Result<R> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
                ?: return Result.failure(ApiException(response.code(), "Respons server kosong."))
            Result.success(transform(body))
        } else {
            val rawError = response.errorBody()?.string()
            Result.failure(ApiException(response.code(), parseBackendError(response.code(), rawError)))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: ApiException) {
        Result.failure(e)
    } catch (_: IOException) {
        Result.failure(
            ApiException(
                code = null,
                message = "Tidak bisa terhubung ke server. Periksa koneksi internet dan pastikan server aktif.",
            ),
        )
    } catch (e: Exception) {
        Result.failure(ApiException(null, e.message ?: "Terjadi kesalahan yang tidak terduga."))
    }
}

suspend inline fun <T> safeCall(
    crossinline call: suspend () -> Response<T>,
): Result<T> = safeCall(call = call, transform = { it })

@PublishedApi
internal fun parseBackendError(code: Int, rawBody: String?): String {
    if (!rawBody.isNullOrBlank()) {
        runCatching {
            val root = JsonParser.parseString(rawBody)
            if (root.isJsonObject) {
                val obj = root.asJsonObject
                val errorsElement = obj.get("errors")
                if (errorsElement != null && errorsElement.isJsonArray) {
                    val messages = errorsElement.asJsonArray
                        .mapNotNull { item ->
                            if (item.isJsonObject) {
                                item.asJsonObject.get("msg")?.takeIf { !it.isJsonNull }?.asString?.trim()
                            } else {
                                null
                            }
                        }
                        .filter { it.isNotEmpty() }
                        .distinct()
                    if (messages.isNotEmpty()) {
                        return messages.joinToString(", ")
                    }
                }

                val message = obj.get("message")?.takeIf { !it.isJsonNull }?.asString?.trim()
                if (!message.isNullOrEmpty()) {
                    return message
                }
            }
        }
    }

    return when (code) {
        400 -> "Data yang dikirim kurang tepat. Periksa kembali isianmu."
        401 -> "Email atau kata sandi salah, atau sesi tidak valid."
        403 -> "Sesi sudah habis. Silakan masuk kembali."
        404 -> "Data tidak ditemukan di kandang."
        in 500..599 -> "Server sedang bermasalah. Coba beberapa saat lagi."
        else -> "Terjadi kesalahan (kode $code)."
    }
}
