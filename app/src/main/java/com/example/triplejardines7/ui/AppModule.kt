package com.example.triplejardines7.ui

import com.example.triplejardines7.data.repository.AuthRepository
import com.example.triplejardines7.data.repository.TemporaryAuthRepository

object AppModule {
    // TEMPORAL: punto único de inyección. Cambiar aquí cuando exista el repositorio con Room.
    fun provideAuthRepository(): AuthRepository = TemporaryAuthRepository()
}
