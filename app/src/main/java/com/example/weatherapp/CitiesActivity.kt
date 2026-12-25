package com.example.weatherapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class CitiesActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cities)

        val btnBack = findViewById<Button>(R.id.btnBackCities)
        val etSearch = findViewById<EditText>(R.id.etSearch)
        val rvCities = findViewById<RecyclerView>(R.id.rvCities)

        btnBack.setOnClickListener { finish() }

        val adapter = CityAdapter(CityRepository.cities) { selectedCity ->
            val resultIntent = Intent().apply {
                putExtra("selected_city", selectedCity.name)
            }
            setResult(RESULT_OK, resultIntent)
            finish()
        }

        rvCities.layoutManager = LinearLayoutManager(this)
        rvCities.adapter = adapter

        etSearch.doAfterTextChanged { text ->
            val query = text.toString().trim().lowercase()
            val filtered = CityRepository.cities.filter {
                it.name.lowercase().contains(query)
            }
            adapter.updateList(filtered)
        }
    }
}