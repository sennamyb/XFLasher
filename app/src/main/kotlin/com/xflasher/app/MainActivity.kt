package com.xflasher.app

import android.content.Context
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.enableEdgeToEdge
import com.xflasher.app.ui.XFlasherApp

class MainActivity : AppCompatActivity() {
    private val controller by viewModels<AppController>()

    override fun attachBaseContext(base: Context) {
        Lang.restore(base)
        super.attachBaseContext(base)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Lang.init(this)
        supportActionBar?.hide()
        enableEdgeToEdge()
        setContent {
            XFlasherTheme {
                SelectionHost { XFlasherApp(controller) }
            }
        }
    }
}
