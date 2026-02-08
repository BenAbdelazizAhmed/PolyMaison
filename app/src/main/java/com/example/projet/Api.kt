package com.example.polyhome

import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class Api {
    val baseUrl = "https://polyhome.lesmoulinsdudev.com/api"
    val gson = Gson() // Changé de private à internal

    internal inline fun <reified T> get(path: String, crossinline onSuccess: (Int, T?) -> Unit, securityToken: String? = null) {
        GlobalScope.launch(Dispatchers.IO) {
            var connection: HttpURLConnection? = null
            try {
                val url = URL(path)
                connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                securityToken?.let { connection.setRequestProperty("Authorization", "Bearer $it") }

                val responseCode = connection.responseCode
                val responseBody = if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader(InputStreamReader(connection.inputStream)).use { it.readText() }
                } else {
                    BufferedReader(InputStreamReader(connection.errorStream)).use { it.readText() }
                }

                Log.d("API_GET", "Response Code: $responseCode, Body: $responseBody")

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val type = object : TypeToken<T>() {}.type
                    val result = gson.fromJson<T>(responseBody, type)
                    onSuccess(responseCode, result)
                } else {
                    onSuccess(responseCode, null)
                }
            } catch (e: Exception) {
                Log.e("API_GET_ERROR", "Error during GET request: ${e.message}", e)
                onSuccess(-1, null) // Indicate a network or parsing error
            } finally {
                connection?.disconnect()
            }
        }
    }

    inline fun <reified K, reified T> post(path: String, data: K, crossinline onSuccess: (Int, T?) -> Unit, securityToken: String? = null) {
        GlobalScope.launch(Dispatchers.IO) {
            var connection: HttpURLConnection? = null
            try {
                val url = URL(path)
                connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "POST"
                connection.setRequestProperty("Content-Type", "application/json")
                securityToken?.let { connection.setRequestProperty("Authorization", "Bearer $it") }
                connection.doOutput = true

                OutputStreamWriter(connection.outputStream).use { it.write(gson.toJson(data)) }

                val responseCode = connection.responseCode
                val responseBody = if (responseCode in 200..299) {
                    BufferedReader(InputStreamReader(connection.inputStream)).use { it.readText() }
                } else {
                    BufferedReader(InputStreamReader(connection.errorStream)).use { it.readText() }
                }

                Log.d("API_POST", "Response Code: $responseCode, Body: $responseBody")

                if (responseCode in 200..299) {
                    val type = object : TypeToken<T>() {}.type
                    val result = gson.fromJson<T>(responseBody, type)
                    onSuccess(responseCode, result)
                } else {
                    onSuccess(responseCode, null)
                }
            } catch (e: Exception) {
                Log.e("API_POST_ERROR", "Error during POST request: ${e.message}", e)
                onSuccess(-1, null) // Indicate a network or parsing error
            } finally {
                connection?.disconnect()
            }
        }
    }

    // Overload for POST requests that don't expect a specific return object in the body
    inline fun <reified K> post(path: String, data: K, crossinline onSuccess: (Int) -> Unit, securityToken: String? = null) {
        GlobalScope.launch(Dispatchers.IO) {
            var connection: HttpURLConnection? = null
            try {
                val url = URL(path)
                connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "POST"
                connection.setRequestProperty("Content-Type", "application/json")
                securityToken?.let { connection.setRequestProperty("Authorization", "Bearer $it") }
                connection.doOutput = true

                OutputStreamWriter(connection.outputStream).use { it.write(gson.toJson(data)) }

                val responseCode = connection.responseCode
                val responseBody = if (responseCode in 200..299) {
                    BufferedReader(InputStreamReader(connection.inputStream)).use { it.readText() }
                } else {
                    BufferedReader(InputStreamReader(connection.errorStream)).use { it.readText() }
                }

                Log.d("API_POST_NO_RETURN", "Response Code: $responseCode, Body: $responseBody")
                onSuccess(responseCode)
            } catch (e: Exception) {
                Log.e("API_POST_NO_RETURN_ERROR", "Error during POST request: ${e.message}", e)
                onSuccess(-1) // Indicate a network or parsing error
            } finally {
                connection?.disconnect()
            }
        }
    }
}