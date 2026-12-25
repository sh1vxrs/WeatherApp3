package com.example.weatherapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var tvCityName: TextView
    private lateinit var tvTemp: TextView
    private lateinit var tvWeatherDesc: TextView
    private lateinit var tvPrecipitation: TextView
    private lateinit var tvWindSpeed: TextView
    private lateinit var tvWindDir: TextView
    private lateinit var tvError: TextView
    private lateinit var progressBar: ProgressBar

    private var currentCity: City = CityRepository.cities.first()

    private val cityPickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val cityName = result.data?.getStringExtra("selected_city")
            currentCity = CityRepository.findByName(cityName)
            saveSelectedCity(currentCity.name)
            loadWeather(currentCity)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvCityName = findViewById(R.id.tvCityName)
        tvTemp = findViewById(R.id.tvTemp)
        tvWeatherDesc = findViewById(R.id.tvWeatherDesc)
        tvPrecipitation = findViewById(R.id.tvPrecipitation)
        tvWindSpeed = findViewById(R.id.tvWindSpeed)
        tvWindDir = findViewById(R.id.tvWindDir)
        tvError = findViewById(R.id.tvError)
        progressBar = findViewById(R.id.progressBar)

        val btnSelectCity = findViewById<Button>(R.id.btnSelectCity)
        val btnRefresh = findViewById<Button>(R.id.btnRefresh)
        val btnAuthors = findViewById<Button>(R.id.btnAuthors)

        val savedName = getSharedPreferences("weather_prefs", MODE_PRIVATE)
            .getString("city_name", null)
        currentCity = CityRepository.findByName(savedName)

        btnSelectCity.setOnClickListener {
            val intent = Intent(this, CitiesActivity::class.java)
            cityPickerLauncher.launch(intent)
        }

        btnRefresh.setOnClickListener {
            loadWeather(currentCity)
        }

        btnAuthors.setOnClickListener {
            startActivity(Intent(this, AuthorsActivity::class.java))
        }

        loadWeather(currentCity)
    }

    private fun saveSelectedCity(name: String) {
        getSharedPreferences("weather_prefs", MODE_PRIVATE)
            .edit()
            .putString("city_name", name)
            .apply()
    }

    private fun loadWeather(city: City) {
        tvCityName.text = city.name
        progressBar.visibility = View.VISIBLE
        tvError.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.getWeather(city.lat, city.lon)
                val w = response.current

                val tempSign = if (w.temperature > 0) "+" else ""
                tvTemp.text = String.format("%s%.1f °C", tempSign, w.temperature)
                tvWeatherDesc.text = weatherCodeToText(w.weatherCode)

                tvPrecipitation.text = if (w.precipitation > 0.0) {
                    String.format("%.1f мм", w.precipitation)
                } else {
                    "Без осадков (0.0 мм)"
                }

                tvWindSpeed.text = String.format("%.1f м/с", w.windSpeed)
                tvWindDir.text = "${windDirectionToText(w.windDirection)} (${w.windDirection}°)"
            } catch (e: Exception) {
                tvError.text = "Ошибка загрузки данных. Проверьте подключение к интернету."
                tvError.visibility = View.VISIBLE
            } finally {
                progressBar.visibility = View.GONE
            }
        }
    }

    private fun windDirectionToText(deg: Int): String {
        val directions = arrayOf(
            "Северный (С)",
            "Северо-восточный (СВ)",
            "Восточный (В)",
            "Юго-восточный (ЮВ)",
            "Южный (Ю)",
            "Юго-западный (ЮЗ)",
            "Западный (З)",
            "Северо-западный (СЗ)"
        )
        val normalized = ((deg % 360) + 360) % 360
        val index = ((normalized + 22.5) / 45.0).toInt() % 8
        return directions[index]
    }

    private fun weatherCodeToText(code: Int): String = when (code) {
        0 -> "Ясно"
        1 -> "Преимущественно ясно"
        2 -> "Переменная облачность"
        3 -> "Пасмурно"
        45, 48 -> "Туман"
        51, 53, 55 -> "Морось"
        56, 57 -> "Ледяная морось"
        61 -> "Слабый дождь"
        63 -> "Умеренный дождь"
        65 -> "Сильный дождь"
        66, 67 -> "Ледяной дождь"
        71 -> "Слабый снег"
        73 -> "Умеренный снег"
        75 -> "Сильный снег"
        77 -> "Снежная крупа"
        80, 81, 82 -> "Ливень"
        85, 86 -> "Снегопад"
        95, 96, 99 -> "Гроза"
        else -> "Облачно"
    }
}