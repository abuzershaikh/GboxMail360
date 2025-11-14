package com.bulkemailsend.gboxmail360.data

import android.content.Context
import android.util.Log
import io.objectbox.BoxStore
import java.lang.IllegalStateException

object ObjectBoxManager {
    // Make the store private to prevent direct access
    private var _store: BoxStore? = null

    // Expose the store via a getter that ensures it's initialized
    val store: BoxStore
        get() = _store ?: throw IllegalStateException("ObjectBox not initialized. Call init() in your Application class.")

    fun init(context: Context) {
        // Prevent re-initialization
        if (_store != null && !_store!!.isClosed) {
            Log.d("ObjectBoxManager", "ObjectBox already initialized.")
            return
        }

        try {
            _store = MyObjectBox.builder()
                .androidContext(context.applicationContext)
                .build()
            Log.d("ObjectBoxManager", "ObjectBox initialized successfully")
        } catch (e: Exception) {
            Log.e("ObjectBoxManager", "Failed to initialize ObjectBox", e)
            throw e
        }
    }
}
