package com.example.desafio03.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.desafio03.data.repository.AppRepository
import com.example.desafio03.databinding.ActivityRegisterBinding
import com.example.desafio03.model.User
import com.google.firebase.auth.FirebaseAuth

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val repo by lazy { AppRepository(this) }

    private var modeCompleteProfile = false
    private var providedUid: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        providedUid = intent.getStringExtra("uid")
        modeCompleteProfile = intent.getStringExtra("mode") == "completeProfile"

        if (modeCompleteProfile) {
            binding.tilPassword.visibility = View.GONE
            binding.tvTitle.text = "Completar perfil"
        }

        binding.btnRegister.setOnClickListener { onRegisterClicked() }
    }

    private fun onRegisterClicked() {
        val name = binding.etName.text?.toString()?.trim().orEmpty()
        val email = binding.etEmail.text?.toString()?.trim().orEmpty()
        val pass = binding.etPassword.text?.toString().orEmpty()
        val type = if (binding.rbCandidate.isChecked) "candidato" else "entrevistador"

        if (name.isEmpty()) { toast("Ingresa tu nombre"); return }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            toast("Correo inválido"); return
        }

        setLoading(true)

        if (modeCompleteProfile) {
            val uid = providedUid ?: auth.currentUser?.uid
            if (uid == null) { setLoading(false); toast("No hay sesión activa"); return }
            repo.saveUser(User(uid, name, email, type))
            setLoading(false); toast("Perfil guardado")
            startActivity(Intent(this, com.example.desafio03.MainActivity::class.java))
            finishAffinity()
            return
        }


        auth.createUserWithEmailAndPassword(email, pass)
            .addOnSuccessListener { res ->
                val uid = res.user?.uid
                if (uid == null) {
                    setLoading(false); toast("Error: UID nulo")
                } else {
                    repo.saveUser(User(uid, name, email, type))
                    setLoading(false); toast("Registro exitoso")
                    startActivity(Intent(this, com.example.desafio03.MainActivity::class.java))
                    finishAffinity()
                }
            }
            .addOnFailureListener { e -> setLoading(false); toast("Error: ${e.message}") }
    }

    private fun setLoading(loading: Boolean) {
        binding.progress.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnRegister.isEnabled = !loading
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
}
