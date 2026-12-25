package com.example.weatherapp

data class City(
    val name: String,
    val lat: Double,
    val lon: Double
)

object CityRepository {
    val cities = listOf(
        City("Нижний Новгород", 56.3269, 44.0059),
        City("Москва", 55.7558, 37.6173),
        City("Санкт-Петербург", 59.9343, 30.3351),
        City("Владимир", 56.1290, 40.4066),
        City("Казань", 55.7961, 49.1064),
        City("Екатеринбург", 56.8389, 60.6057),
        City("Новосибирск", 55.0084, 82.9357),
        City("Сочи", 43.5855, 39.7231),
        City("Краснодар", 45.0355, 38.9753),
        City("Самара", 53.1959, 50.1002),
        City("Воронеж", 51.6608, 39.2003),
        City("Калининград", 54.7104, 20.4522),
        City("Владивосток", 43.1155, 131.8855),
        City("Минск", 53.9006, 27.5590)
    )

    fun findByName(name: String?): City {
        return cities.firstOrNull { it.name == name } ?: cities.first()
    }
}