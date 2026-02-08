package com.example.polyhome

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {
    private val sharedPrefs: SharedPreferences =
        context.getSharedPreferences("polyhome_storage", Context.MODE_PRIVATE)

    companion object {
        private const val TOKEN_KEY = "user_auth_token"
        private const val HOUSE_ID_KEY = "current_house_id"
    }

    fun saveUserToken(token: String) {
        sharedPrefs.edit().putString(TOKEN_KEY, token).apply()
    }

    fun getUserToken(): String? {
        return sharedPrefs.getString(TOKEN_KEY, null)
    }

    fun saveCurrentHouseId(houseId: Int) {
        sharedPrefs.edit().putInt(HOUSE_ID_KEY, houseId).apply()
    }

    fun getCurrentHouseId(): Int {
        return sharedPrefs.getInt(HOUSE_ID_KEY, -1)
    }

    fun clearAllData() {
        sharedPrefs.edit().clear().apply()
    }
}
