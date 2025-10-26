package com.example.desafio03.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.desafio03.data.repository.AppRepository
import com.example.desafio03.databinding.ActivityLoginBinding
import com.example.desafio03.model.User
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val repo by lazy { AppRepository(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Si ya hay sesión, pasa directo
        auth.currentUser?.let { redirectAccordingToLocalUser(it.uid) }

        binding.btnLogin.setOnClickListener { attemptLogin() }
        binding.tvGoRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun attemptLogin() {
        val email = binding.etEmail.text?.toString()?.trim().orEmpty()
        val pass = binding.etPassword.text?.toString().orEmpty()

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Correo inválido"
            return
        } else binding.tilEmail.error = null

        if (pass.length < 6) {
            binding.tilPassword.error = "Mínimo 6 caracteres"
            return
        } else binding.tilPassword.error = null

        setLoading(true)

        auth.signInWithEmailAndPassword(email, pass)
            .addOnSuccessListener { res ->
                val uid = res.user?.uid
                if (uid == null) {
                    setLoading(false)
                    Toast.makeText(this, "UID inválido", Toast.LENGTH_LONG).show()
                } else {
                    redirectAccordingToLocalUser(uid)
                }
            }
            .addOnFailureListener { e ->
                setLoading(false)
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun redirectAccordingToLocalUser(uid: String) {

        val u = repo.getUserByUid(uid)
        setLoading(false)

        if (u == null) {
            // No hay perfil local => mandar a completar perfil (sin crear cuenta de nuevo)
            startActivity(Intent(this, RegisterActivity::class.java).apply {
                putExtra("uid", uid)
                putExtra("mode", "completeProfile")
            })
            finish()
            return
        }


        val rol = u.type.lowercase()
        when (rol) {
            "candidato" -> {
                startActivity(Intent(this, com.example.desafio03.ui.candidate.OffersActivity::class.java))
                finish() // evita volver al login con "back"
            }
            "entrevistador" -> {
                startActivity(Intent(this, com.example.desafio03.ui.interviewer.RequestsActivity::class.java))
                finish()
            }
            else -> {
                Toast.makeText(this, "Rol inválido, vuelve a registrarte.", Toast.LENGTH_LONG).show()
                FirebaseAuth.getInstance().signOut()
            }
        }
    }


    private fun setLoading(loading: Boolean) {
        binding.progress.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnLogin.isEnabled = !loading
        binding.tvGoRegister.isEnabled = !loading
    }

    override fun onStart() {
        super.onStart()
        auth.currentUser?.let { redirectAccordingToLocalUser(it.uid) }
    }

}
