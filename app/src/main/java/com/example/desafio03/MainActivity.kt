package com.example.desafio03

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.desafio03.data.repository.AppRepository
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var repo: AppRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // No necesitamos layout aquí (router simple)
        auth = FirebaseAuth.getInstance()
        repo = AppRepository(applicationContext)

        val current = auth.currentUser
        if (current == null) {
            startActivity(Intent(this, com.example.desafio03.ui.auth.LoginActivity::class.java))
            finish()
            return
        }

        val localUser = repo.getUserByUid(current.uid)
        if (localUser == null) {
            // Si no hay perfil local, ir a completar perfil
            startActivity(
                Intent(this, com.example.desafio03.ui.auth.RegisterActivity::class.java).apply {
                    putExtra("uid", current.uid)
                    putExtra("mode", "completeProfile")
                }
            )
            finish()
            return
        }


        val isEntrevistador = localUser.type.equals("entrevistador", ignoreCase = true)
        val next = if (isEntrevistador)
            com.example.desafio03.ui.interviewer.RequestsActivity::class.java
        else
            com.example.desafio03.ui.candidate.OffersActivity::class.java


        startActivity(Intent(this, com.example.desafio03.MainActivity::class.java))
        finishAffinity() // cierra stack anterior

    }
}
