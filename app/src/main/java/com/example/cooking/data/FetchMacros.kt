package com.example.cooking.data

import android.util.Log
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

suspend fun fetchMacros(ingredientName: String): Macros? = withContext(Dispatchers.IO) {
	if (ingredientName.isBlank()) return@withContext null

	try {
		val query = URLEncoder.encode(ingredientName, "UTF-8")
		val url = URL(
			"https://world.openfoodfacts.org/cgi/search.pl" +
					"?search_terms=$query&search_simple=1&action=process&json=1" +
					"&page_size=10&fields=product_name,nutriments"
		)

		val connection = url.openConnection() as HttpURLConnection
		connection.connectTimeout = 10_000
		connection.readTimeout = 10_000
		connection.requestMethod = "GET"
		connection.setRequestProperty("User-Agent", "CookingApp/1.0 (contact: you@example.com)")

		val status = connection.responseCode
		Log.d("FetchMacros", "HTTP status: $status")

		if (status !in 200..299) {
			val errorBody = connection.errorStream?.bufferedReader()?.use { it.readText() }
			Log.e("FetchMacros", "HTTP error $status; response: $errorBody")
			connection.disconnect()
			return@withContext null
		}

		val body = connection.inputStream.bufferedReader().use { it.readText() }
		connection.disconnect()

		val products = JSONObject(body).optJSONArray("products") ?: run {
			Log.e("FetchMacros", "Response has no products")
			return@withContext null
		}

		for (i in 0 until products.length()) {
			val nutriments = products.getJSONObject(i).optJSONObject("nutriments") ?: continue
			if (!nutriments.has("energy-kcal_100g")) continue

			return@withContext Macros(
				calories = nutriments.optDouble("energy-kcal_100g", 0.0).toFloat(),
				protein = nutriments.optDouble("proteins_100g", 0.0).toFloat(),
				carbs = nutriments.optDouble("carbohydrates_100g", 0.0).toFloat(),
				fat = nutriments.optDouble("fat_100g", 0.0).toFloat(),
				fibre = nutriments.optDouble("fiber_100g", 0.0).toFloat()
			)
		}
		Log.w("FetchMacros", "No products with nutrition data found")
		null
	} catch (e: Exception) {
		Log.e("FetchMacros", "Failed to fetch macros", e)
		null
	}
}
