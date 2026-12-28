package com.northfield.kilnmark

import android.app.Application
import androidx.room.Room
import com.northfield.kilnmark.data.ai.HallmarkAiDecoder
import com.northfield.kilnmark.data.billing.BillingRepository
import com.northfield.kilnmark.data.local.KilnMarkDatabase
import com.northfield.kilnmark.data.prefs.KilnMarkPreferences
import com.northfield.kilnmark.data.sync.CloudSyncRepository

class KilnMarkApp : Application() {
    val database: KilnMarkDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            KilnMarkDatabase::class.java,
            "kilnmark.db",
        ).build()
    }

    val preferences: KilnMarkPreferences by lazy {
        KilnMarkPreferences(applicationContext)
    }

    val billingRepository: BillingRepository by lazy {
        BillingRepository(applicationContext)
    }

    val aiDecoder: HallmarkAiDecoder by lazy {
        HallmarkAiDecoder(applicationContext)
    }

    val cloudSyncRepository: CloudSyncRepository by lazy {
        CloudSyncRepository(applicationContext)
    }
}
