package com.example.desafio03.ui.interviewer

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.desafio03.R
import com.example.desafio03.data.repository.AppRepository
import com.example.desafio03.databinding.ActivityRequestsBinding
import com.example.desafio03.model.ApplicationRequest
import com.example.desafio03.ui.auth.LoginActivity
import com.google.firebase.auth.FirebaseAuth

class RequestsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRequestsBinding
    private lateinit var repo: AppRepository
    private lateinit var adapter: RequestsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRequestsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repo = AppRepository(applicationContext)
        adapter = RequestsAdapter(mutableListOf(),
            onApprove = { updateStatus(it, "APROBADA") },
            onReject = { updateStatus(it, "RECHAZADA") }
        )

        binding.rvRequests.layoutManager = LinearLayoutManager(this)
        binding.rvRequests.adapter = adapter

        // Toolbar: solo logout
        binding.topAppBar.menu.clear()
        binding.topAppBar.inflateMenu(R.menu.menu_offers)
        binding.topAppBar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_logout -> {
                    FirebaseAuth.getInstance().signOut()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finishAffinity(); true
                }
                else -> false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        val list: List<ApplicationRequest> = repo.listAllApplications()
        adapter.setData(list)
        binding.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun updateStatus(a: ApplicationRequest, status: String) {
        val rows = repo.updateApplicationStatus(a.id, status)
        if (rows > 0) {
            Toast.makeText(this, "Solicitud ${status.lowercase()}", Toast.LENGTH_SHORT).show()
            loadData()
        } else {
            Toast.makeText(this, "No se pudo actualizar", Toast.LENGTH_SHORT).show()
        }
    }
}
