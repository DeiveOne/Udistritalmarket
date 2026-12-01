package com.udistrital.market

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.udistrital.market.data.ServiceLocator
import com.udistrital.market.navigation.AppNavHost
import com.udistrital.market.ui.theme.UDistritalTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Respaldo por si MarketApp no se registró en el Manifest
        ServiceLocator.init(applicationContext)
        setContent {
            UDistritalTheme {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AppNavHost()
                }
            }
        }
    }
}