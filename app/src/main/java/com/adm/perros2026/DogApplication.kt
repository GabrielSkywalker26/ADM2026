package com.adm.perros2026

import android.app.Application
import com.adm.perros2026.data.DogRepository
import com.adm.perros2026.data.local.DogDatabase

class DogApplication : Application() {
    val database by lazy { DogDatabase.getDatabase(this) }
    val repository by lazy { DogRepository(database.dogFavoriteDao()) }
}
