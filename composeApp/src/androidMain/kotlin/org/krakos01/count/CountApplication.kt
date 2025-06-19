package org.krakos01.count

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.krakos01.count.di.initKoin

class CountApplication: Application() {
    override fun onCreate() {
        super.onCreate()

        initKoin(
            appDeclaration = { androidContext(this@CountApplication) }
        )
    }
}