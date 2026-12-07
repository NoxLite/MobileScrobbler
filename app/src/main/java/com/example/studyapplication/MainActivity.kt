package com.example.studyapplication

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton

class MainActivity : AppCompatActivity() {
    lateinit var viewModel: MainViewModel
    lateinit var addSongButton: ExtendedFloatingActionButton
    lateinit var navigation: BottomNavigationView
    lateinit var topLabel: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        AppCompatDelegate.setDefaultNightMode(AppPreferences.getNightMode(this))
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        addSongButton = findViewById(R.id.add_track_button)
        navigation = findViewById(R.id.bottom_navigation_container)
        topLabel = findViewById(R.id.top_label)

        val provider = ViewModelProvider(this)
        viewModel = provider.get(MainViewModel::class.java)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        navigation.setupWithNavController(navController)

        navController.addOnDestinationChangedListener { _, destination, _ ->
            topLabel.text = destination.label
        }

        addSongButton.setOnClickListener {
            val dialog = AddSongDialog()
            dialog.show(supportFragmentManager, "AddSongDialog")
        }
    }
}
