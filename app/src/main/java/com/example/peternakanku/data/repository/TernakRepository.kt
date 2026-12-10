package com.example.peternakanku.data.repository

import com.example.peternakanku.data.local.SessionManager
import com.example.peternakanku.data.model.*
import com.example.peternakanku.data.remote.ApiService
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import org.json.JSONObject

class TernakRepository(
    private val api: ApiService,
    private val sessionManager: SessionManager
) {
    private val gson = Gson()

    private fun parseError(errorBody: String?): String = try {
        if (errorBody.isNullOrBlank()) "Terjadi kesalahan pada server"
        else {
            val json = JSONObject(errorBody)
            val errorsArray = json.optJSONArray("errors")
            if (errorsArray != null && errorsArray.length() > 0) {
                val firstErr = errorsArray.opt(0)
                if (firstErr is JSONObject) {
                    firstErr.optString("msg", firstErr.optString("message", json.optString("message", "Validasi gagal")))
                } else {
                    firstErr.toString()
                }
            } else {
                json.optString("message", json.optString("error", "Permintaan gagal"))
            }
        }
    } catch (e: Exception) {
        "Gagal memproses respons server"
    }

    private fun extractToken(obj: JsonObject): String? {
        if (obj.has("token") && !obj.get("token").isJsonNull) return obj.get("token").asString
        if (obj.has("accessToken") && !obj.get("accessToken").isJsonNull) return obj.get("accessToken").asString
        if (obj.has("data") && obj.get("data").isJsonObject) {
            val dataObj = obj.getAsJsonObject("data")
            if (dataObj.has("token") && !dataObj.get("token").isJsonNull) return dataObj.get("token").asString
            if (dataObj.has("accessToken") && !dataObj.get("accessToken").isJsonNull) return dataObj.get("accessToken").asString
        }
        return null
    }

    private fun extractUsername(obj: JsonObject, fallbackEmail: String): String {
        val candidate = when {
            obj.has("user") && obj.get("user").isJsonObject -> obj.getAsJsonObject("user")
            obj.has("account") && obj.get("account").isJsonObject -> obj.getAsJsonObject("account")
            obj.has("data") && obj.get("data").isJsonObject -> {
                val d = obj.getAsJsonObject("data")
                if (d.has("user") && d.get("user").isJsonObject) d.getAsJsonObject("user") else d
            }
            else -> obj
        }
        return if (candidate.has("username") && !candidate.get("username").isJsonNull) {
            candidate.get("username").asString
        } else {
            fallbackEmail.substringBefore("@")
        }
    }

    suspend fun login(email: String, password: String): Result<String> = try {
        val res = api.login(LoginRequest(email.trim(), password))
        val body = res.body()
        if (res.isSuccessful && body != null && body.isJsonObject) {
            val obj = body.asJsonObject
            val token = extractToken(obj)
            if (!token.isNullOrBlank()) {
                val uname = extractUsername(obj, email.trim())
                sessionManager.saveSession(token, uname, email.trim())
                Result.success("Login berhasil")
            } else {
                val msg = if (obj.has("message")) obj.get("message").asString else "Token tidak ditemukan"
                Result.failure(Exception(msg))
            }
        } else {
            Result.failure(Exception(parseError(res.errorBody()?.string())))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Tidak dapat terhubung ke server: ${e.localizedMessage}"))
    }

    suspend fun register(username: String, email: String, password: String): Result<String> = try {
        val res = api.register(RegisterRequest(username.trim(), email.trim(), password))
        val body = res.body()
        if (res.isSuccessful) {
            val msg = if (body != null && body.isJsonObject && body.asJsonObject.has("message")) {
                body.asJsonObject.get("message").asString
            } else "Registrasi berhasil, silakan masuk"
            Result.success(msg)
        } else {
            Result.failure(Exception(parseError(res.errorBody()?.string())))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Tidak dapat terhubung ke server: ${e.localizedMessage}"))
    }

    suspend fun getAllHewan(search: String? = null, jenis: String? = null): Result<List<HewanDto>> = try {
        val res = api.getAllHewan(search?.takeIf { it.isNotBlank() }, jenis)
        val body: JsonElement? = res.body()
        if (res.isSuccessful && body != null) {
            val listType = object : TypeToken<List<HewanDto>>() {}.type
            val list: List<HewanDto> = when {
                body.isJsonArray -> gson.fromJson(body, listType)
                body.isJsonObject && body.asJsonObject.has("data") && body.asJsonObject.get("data").isJsonArray -> {
                    gson.fromJson(body.asJsonObject.getAsJsonArray("data"), listType)
                }
                else -> emptyList()
            }
            Result.success(list)
        } else {
            Result.failure(Exception(parseError(res.errorBody()?.string())))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Gagal memuat data ternak: ${e.localizedMessage}"))
    }

    suspend fun createHewan(request: HewanRequest): Result<String> = try {
        val res = api.createHewan(request)
        if (res.isSuccessful) Result.success("Data hewan berhasil ditambahkan")
        else Result.failure(Exception(parseError(res.errorBody()?.string())))
    } catch (e: Exception) {
        Result.failure(Exception("Gagal menambah data: ${e.localizedMessage}"))
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): Result<String> = try {
        val res = api.updateHewan(id, request)
        if (res.isSuccessful) Result.success("Data hewan berhasil diperbarui")
        else Result.failure(Exception(parseError(res.errorBody()?.string())))
    } catch (e: Exception) {
        Result.failure(Exception("Gagal memperbarui data: ${e.localizedMessage}"))
    }

    suspend fun deleteHewan(id: Int): Result<String> = try {
        val res = api.deleteHewan(id)
        if (res.isSuccessful) Result.success("Data hewan berhasil dihapus")
        else Result.failure(Exception(parseError(res.errorBody()?.string())))
    } catch (e: Exception) {
        Result.failure(Exception("Gagal menghapus data: ${e.localizedMessage}"))
    }
}
