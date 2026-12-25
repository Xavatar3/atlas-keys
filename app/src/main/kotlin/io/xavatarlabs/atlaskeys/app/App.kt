package io.xavatarlabs.atlaskeys

import android.app.Application 
import io.xavatarlabs.atlaskeys.data.SettingsRepository 

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        SettingsRepository.init(this)
    }
}
