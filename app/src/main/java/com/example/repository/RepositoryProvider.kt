package com.example.repository

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp

object RepositoryProvider {
    var isFirebaseAvailable: Boolean = false
        private set

    lateinit var authRepository: AuthRepository
        private set

    lateinit var newsRepository: NewsRepository
        private set

    lateinit var filesRepository: FilesRepository
        private set

    lateinit var socialLinksRepository: SocialLinksRepository
        private set

    fun initialize(context: Context) {
        try {
            // Attempt to initialize FirebaseApp.
            // If google-services.json is missing or invalid, initializeApp will throw an exception.
            val app = FirebaseApp.initializeApp(context)
            if (app != null) {
                authRepository = FirebaseAuthRepository()
                newsRepository = FirebaseNewsRepository()
                filesRepository = FirebaseFilesRepository()
                socialLinksRepository = FirebaseSocialLinksRepository()
                isFirebaseAvailable = true
                Log.d("MohCode", "Firebase initialized successfully. Using Production Repos.")
            } else {
                setupSimulated()
            }
        } catch (e: Exception) {
            Log.e("MohCode", "Firebase initialization failed: ${e.localizedMessage}. Falling back to Simulated Repos.", e)
            setupSimulated()
        }
    }

    private fun setupSimulated() {
        authRepository = SimulatedAuthRepository()
        newsRepository = SimulatedNewsRepository()
        filesRepository = SimulatedFilesRepository()
        socialLinksRepository = SimulatedSocialLinksRepository()
        isFirebaseAvailable = false
        Log.w("MohCode", "Using Local Simulated Database and Authentication.")
    }
}
