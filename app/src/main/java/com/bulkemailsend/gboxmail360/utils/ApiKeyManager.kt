package com.bulkemailsend.gboxmail360.utils

import android.content.Context
import com.bulkemailsend.gboxmail360.R

/**
 * API Key Manager for accessing Google API credentials
 */
object ApiKeyManager {
    
    /**
     * Get Google API Key from resources
     */
    fun getGoogleApiKey(context: Context): String {
        return context.getString(R.string.google_api_key)
    }
    
    /**
     * Check if API key is configured
     */
    fun isApiKeyConfigured(context: Context): Boolean {
        val apiKey = getGoogleApiKey(context)
        return apiKey.isNotEmpty() && !apiKey.startsWith("YOUR_")
    }
}
