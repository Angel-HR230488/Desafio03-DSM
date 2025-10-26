package com.example.desafio03.ui.candidate

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.desafio03.data.repository.AppRepository
import com.example.desafio03.databinding.ActivityMyApplicationsBinding
import com.example.desafio03.model.ApplicationRequest
import com.google.firebase.auth.FirebaseAuth

class MyApplicationsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMyApplicationsBinding
    private lateinit var repo: AppRepository
    private lateinit var adapter: MyApplicationsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyApplicationsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repo = AppRepository(applicationContext)
        adapter = MyApplicationsAdapter(mutableListOf())

        binding.rvMyApps.layoutManager = LinearLayoutManager(this)
        binding.rvMyApps.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val data: List<ApplicationRequest> = repo.listApplicationsByUser(uid)
        adapter.setData(data)
        binding.tvEmpty.visibility = if (data.isEmpty()) View.VISIBLE else View.GONE
    }
}
