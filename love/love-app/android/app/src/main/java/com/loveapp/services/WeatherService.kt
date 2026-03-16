package com.loveapp.services

import android.util.Log
import com.squareup.okhttp.OkHttpClient
import com.squareup.okhttp.Request
import org.json.JSONObject

class WeatherService {
    private val client = OkHttpClient()
    private val baseUrl = "https://jp54e5er46.re.qweatherapi.com/v7"
    
    fun getWeather(lat: Double, lon: Double, callback: (String?, String?, String?) -> Unit) {
        val url = "${baseUrl}/weather/now?location=${lon},${lat}&key=your_api_key"
        
        val request = Request.Builder()
            .url(url)
            .build()
        
        client.newCall(request).enqueue(object : com.squareup.okhttp.Callback {
            override fun onFailure(request: com.squareup.okhttp.Request?, e: java.io.IOException?) {
                Log.e("WeatherService", "Error fetching weather", e)
                callback(null, null, null)
            }
            
            override fun onResponse(response: com.squareup.okhttp.Response?) {
                response?.let {
                    if (it.isSuccessful) {
                        val responseBody = it.body().string()
                        try {
                            val json = JSONObject(responseBody)
                            val now = json.getJSONObject("now")
                            val temp = now.getString("temp")
                            val text = now.getString("text")
                            val windDir = now.getString("windDir")
                            callback(temp, text, windDir)
                        } catch (e: Exception) {
                            Log.e("WeatherService", "Error parsing weather response", e)
                            callback(null, null, null)
                        }
                    } else {
                        Log.e("WeatherService", "Failed to fetch weather: ${it.code()}")
                        callback(null, null, null)
                    }
                }
            }
        })
    }
}
