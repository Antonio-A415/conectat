package com.example.reto10.utils

import android.content.Context
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.Response
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class ApiManager private constructor(context: Context) {

    companion object {
        @Volatile
        private var INSTANCE: ApiManager? = null
        private const val BASE_URL = "https://flexible-hermit-allegedly.ngrok-free.app/server/api.php"

        fun getInstance(context: Context): ApiManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ApiManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    private val requestQueue: RequestQueue by lazy {
        Volley.newRequestQueue(context.applicationContext)
    }

    fun <T> addToRequestQueue(req: Request<T>) {
        requestQueue.add(req)
    }

    // Request con autenticación
    fun makeAuthenticatedRequest(
        method: Int,
        endpoint: String,
        jsonBody: JSONObject?,
        context: Context,
        listener: Response.Listener<JSONObject>,
        errorListener: Response.ErrorListener
    ) {
        val prefs = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)
        val token = prefs.getString("auth_token", "")

        val request = object : JsonObjectRequest(
            method,
            if (endpoint.startsWith("http")) endpoint else "$BASE_URL?action=$endpoint",
            jsonBody,
            listener,
            errorListener
        ) {
            override fun getHeaders(): MutableMap<String, String> {
                val headers = HashMap<String, String>()
                headers["Content-Type"] = "application/json"
                if (!token.isNullOrEmpty()) {
                    headers["Authorization"] = "Bearer $token"
                }
                return headers
            }
        }

        addToRequestQueue(request)
    }

    // Request simple
    fun makeRequest(
        method: Int,
        action: String,
        jsonBody: JSONObject?,
        listener: Response.Listener<JSONObject>,
        errorListener: Response.ErrorListener
    ) {
        val request = JsonObjectRequest(
            method,
            "$BASE_URL?action=$action",
            jsonBody,
            listener,
            errorListener
        )

        addToRequestQueue(request)
    }
}
