package com.bulkemailsend.gboxmail360

import android.app.Application
import com.bulkemailsend.gboxmail360.data.ObjectBoxManager

class GboxMailApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ObjectBoxManager.init(this)
    }
}
