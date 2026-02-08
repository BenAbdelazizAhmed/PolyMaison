package com.example.projet

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.polyhome.Api
import com.example.polyhome.UserCredentials

class RegisterActivity : AppCompatActivity() {

    private val api = Api()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val inputUsername = findViewById<EditText>(R.id.inputUsername)
        val inputPassword = findViewById<EditText>(R.id.inputPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        btnRegister.setOnClickListener {
            val login = inputUsername.text.toString()
            val password = inputPassword.text.toString()

            if (login.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val credentials = UserCredentials(login, password)
            api.post<UserCredentials>("${api.baseUrl}/users/register", credentials, { code ->
                runOnUiThread {
                    when (code) {
                        200 -> {
                            Toast.makeText(this, "Compte créé avec succès !", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this, LoginActivity::class.java))
                            finish()
                        }
                        400 -> Toast.makeText(this, "Données fournies incorrectes", Toast.LENGTH_SHORT).show()
                        409 -> Toast.makeText(this, "Ce nom d'utilisateur est déjà pris", Toast.LENGTH_SHORT).show()
                        else -> Toast.makeText(this, "Erreur lors de la création du compte: $code", Toast.LENGTH_SHORT).show()
                    }
                }
            })
        }

        btnLogin.setOnClickListener {
            finish()
        }
    }
}