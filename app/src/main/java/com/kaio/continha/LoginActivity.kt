package com.kaio.continha

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val email = findViewById<EditText>(R.id.email)
        val senha = findViewById<EditText>(R.id.senha)
        val entrar = findViewById<Button>(R.id.entrar)

        entrar.setOnClickListener {
            val e = email.text.toString().trim()
            val s = senha.text.toString()
            if (e.isBlank() || s.isBlank()) {
                Toast.makeText(this, "Preencha e-mail e senha", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            entrar.isEnabled = false
            lifecycleScope.launch {
                try {
                    val token = withContext(Dispatchers.IO) { Api.login(e, s) }
                    Sessao.token = token
                    startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                    finish()
                } catch (ex: Exception) {
                    Toast.makeText(this@LoginActivity, "Login inválido", Toast.LENGTH_SHORT).show()
                    entrar.isEnabled = true
                }
            }
        }
    }
}
