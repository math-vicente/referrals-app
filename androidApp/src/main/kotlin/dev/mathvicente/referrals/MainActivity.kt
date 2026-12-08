package dev.mathvicente.referrals

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.mathvicente.referrals.di.androidAppContainer
import dev.mathvicente.referrals.ui.App

class MainActivity : ComponentActivity() {

    private val container by lazy { androidAppContainer(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            App(container)
        }
    }
}
