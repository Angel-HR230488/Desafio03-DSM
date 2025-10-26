package com.example.desafio03.ui.candidate

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.desafio03.R
import com.example.desafio03.data.api.OfferDto
import com.example.desafio03.data.api.OffersApiService
import com.example.desafio03.data.api.RetrofitClient
import com.example.desafio03.data.repository.AppRepository
import com.example.desafio03.databinding.ActivityOffersBinding
import com.example.desafio03.model.ApplicationRequest
import com.example.desafio03.model.Offer
import com.example.desafio03.ui.auth.LoginActivity
import com.example.desafio03.ui.candidate.MyApplicationsActivity
import com.google.firebase.auth.FirebaseAuth
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class OffersActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOffersBinding
    private lateinit var adapter: OfferAdapter
    private lateinit var repo: AppRepository
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val api: OffersApiService by lazy { RetrofitClient.api }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOffersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repo = AppRepository(applicationContext)

        // Toolbar actions (menu ya inflado en XML)
        binding.topAppBar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_my_apps -> {
                    startActivity(Intent(this, MyApplicationsActivity::class.java)); true
                }
                R.id.action_logout -> {
                    FirebaseAuth.getInstance().signOut()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finishAffinity(); true
                }
                else -> false
            }
        }

        adapter = OfferAdapter(mutableListOf()) { offer -> applyToOffer(offer) }
        binding.rvOffers.layoutManager = LinearLayoutManager(this)
        binding.rvOffers.adapter = adapter

        loadOffers()
    }

    private fun loadOffers() {
        setLoading(true)
        api.getOffers().enqueue(object : Callback<List<OfferDto>> {
            override fun onResponse(call: Call<List<OfferDto>>, response: Response<List<OfferDto>>) {
                setLoading(false)


                val list: List<Offer> =
                    if (response.isSuccessful) {
                        response.body()?.map { it.toOffer() } ?: emptyList()
                    } else {
                        emptyList()
                    }

                adapter.setData(list)
                binding.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }

            override fun onFailure(call: Call<List<OfferDto>>, t: Throwable) {
                setLoading(false)
                adapter.setData(emptyList())
                binding.tvEmpty.visibility = View.VISIBLE
                Toast.makeText(this@OffersActivity, "Fallo de red: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }


    private fun applyToOffer(offer: Offer) {
        val uid = auth.currentUser?.uid ?: run {
            Toast.makeText(this, "Sesión no válida", Toast.LENGTH_SHORT).show()
            return
        }

        if (repo.existsApplication(uid, offer.id)) {
            Toast.makeText(this, "Ya aplicaste a esta oferta", Toast.LENGTH_SHORT).show()
            return
        }
        val app = ApplicationRequest(
            userId = uid,
            offerId = offer.id,
            status = "PENDIENTE",
            offerTitle = offer.title // ⬅️ guardamos título
        )
        val id = repo.saveApplication(app)
        if (id > 0) Toast.makeText(this, "Aplicación enviada", Toast.LENGTH_SHORT).show()
        else Toast.makeText(this, "No se pudo guardar la aplicación", Toast.LENGTH_SHORT).show()
    }

    private fun setLoading(b: Boolean) {
        binding.progress.visibility = if (b) View.VISIBLE else View.GONE
        binding.rvOffers.visibility = if (b) View.GONE else View.VISIBLE
    }
}
