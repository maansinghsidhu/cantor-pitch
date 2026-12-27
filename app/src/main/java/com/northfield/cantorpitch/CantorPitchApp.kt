package com.northfield.cantorpitch

import android.app.Application
import com.google.firebase.FirebaseApp

class CantorPitchApp : Application() {
    override fun onCreate() {
        super.onCreate()
        runCatching {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        }
    }
}
