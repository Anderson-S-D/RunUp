package com.example.runup.di

import android.content.Context
import com.example.runup.data.repository.AuthRepository
import com.example.runup.data.repository.ProfileRepository
import com.example.runup.data.repository.TrainingRepository
import com.example.runup.service.TrainingNotifier
import com.example.runup.ui.theme.ui.common.FormValidator
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    val authRepository: AuthRepository by lazy { AuthRepository(auth) }
    val profileRepository: ProfileRepository by lazy { ProfileRepository(auth, firestore) }
    val trainingRepository: TrainingRepository by lazy { TrainingRepository(auth, firestore) }
    val formValidator: FormValidator by lazy { FormValidator() }
    val trainingNotifier: TrainingNotifier by lazy { TrainingNotifier(appContext) }
}
