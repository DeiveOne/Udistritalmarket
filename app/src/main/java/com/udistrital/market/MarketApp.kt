package com.udistrital.market

import android.app.Application
import com.udistrital.market.data.ServiceLocator

class MarketApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
    }
}