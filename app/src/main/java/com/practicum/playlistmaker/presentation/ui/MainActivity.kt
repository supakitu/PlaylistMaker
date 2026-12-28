package com.practicum.playlistmaker.presentation.ui

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.practicum.playlistmaker.presentation.utils.OnClickDebouncer
import com.practicum.playlistmaker.R

class MainActivity : AppCompatActivity() {

    private lateinit var btnSearch: Button
    private lateinit var btnSettings: Button
    private lateinit var btnMediaLibrary: Button

    private val onClickDebouncer = OnClickDebouncer(500L)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupViews()
        setupListeners()
    }

    private fun setupViews() {
        btnSearch = findViewById(R.id.btn_search)
        btnSettings = findViewById(R.id.btn_settings)
        btnMediaLibrary = findViewById(R.id.btn_media_library)
    }

    private fun setupListeners() {
        btnSearch.setOnClickListener {
            onClickDebouncer.clickDebounce {
                startActivity(Intent(this, SearchActivity::class.java))
            }
        }

        btnMediaLibrary.setOnClickListener {
            onClickDebouncer.clickDebounce {
                startActivity(Intent(this, MediaLibraryActivity::class.java))
            }
        }

        btnSettings.setOnClickListener {
            onClickDebouncer.clickDebounce {
                startActivity(Intent(this, SettingsActivity::class.java))
            }
        }
    }
}