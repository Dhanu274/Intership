package com.surakshasetu.v2

import android.app.Application
import com.google.firebase.FirebaseApp

class SurakshaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}
