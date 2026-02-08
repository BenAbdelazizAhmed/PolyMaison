package com.example.projet

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.polyhome.Api
import com.example.polyhome.AuthResponse
import com.example.polyhome.PreferencesManager
import com.example.polyhome.UserCredentials

class LoginActivity : AppCompatActivity() {

    private val api = Api()
    private lateinit var prefs: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        prefs = PreferencesManager(this)

        // Check if token exists, if so, go directly to MainActivity
        if (prefs.getUserToken() != null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        val inputUsername = findViewById<EditText>(R.id.inputUsername)
        val inputPassword = findViewById<EditText>(R.id.inputPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnRegister = findViewById<Button>(R.id.btnRegister)

        btnLogin.setOnClickListener {
            val login = inputUsername.text.toString()
            val password = inputPassword.text.toString()

            if (login.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val credentials = UserCredentials(login, password)
            // Correction: Spécifier explicitement les types K et T pour éviter l'ambiguïté
            api.post<UserCredentials, AuthResponse>(
                "${api.baseUrl}/users/auth",
                credentials,
                { code, result ->
                    runOnUiThread {
                        when (code) {
                            200 -> {
                                result?.token?.let { token ->
                                    prefs.saveUserToken(token)
                                    Toast.makeText(this, "Connexion réussie !", Toast.LENGTH_SHORT)
                                        .show()
                                    startActivity(Intent(this, MainActivity::class.java))
                                    finish()
                                } ?: Toast.makeText(this, "Token non reçu", Toast.LENGTH_SHORT)
                                    .show()
                            }

                            400 -> Toast.makeText(
                                this,
                                "Données fournies incorrectes",
                                Toast.LENGTH_SHORT
                            ).show()

                            404 -> Toast.makeText(
                                this,
                                "Identifiants incorrects",
                                Toast.LENGTH_SHORT
                            ).show()

                            else -> Toast.makeText(
                                this,
                                "Erreur de connexion: $code",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                })
        }

        btnRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }}