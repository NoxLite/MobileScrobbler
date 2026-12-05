package com.example.studyapplication

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.widget.TextView

import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentContainer
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.navigation.NavigationBarMenu


class MainActivity : AppCompatActivity() {
    lateinit var viewModel: MainViewModel

    lateinit var addSongButton: ExtendedFloatingActionButton
    lateinit var navigation: BottomNavigationView
    lateinit var topLabel: TextView

    @SuppressLint("MissingInflatedId", "ResourceType")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val fragmentActivity = supportFragmentManager.findFragmentById(R.id.fragment_container)

        addSongButton = findViewById(R.id.add_track_button)
        navigation = findViewById(R.id.bottom_navigation_container)
        topLabel = findViewById(R.id.top_label)
        val provider = ViewModelProvider(this)
        viewModel = provider.get(MainViewModel::class.java)

        if (fragmentActivity == null) {
            val fragment = HomeActivity()
            supportFragmentManager
                .beginTransaction()
                .add(R.id.fragment_container, fragment)
                .commit()
        }

        navigation.setOnItemSelectedListener { item ->
            val fragment: Fragment
            val pageTitle: String

            when (item.itemId) {
                R.id.nav_home -> {
                    fragment = HomeActivity()
                    pageTitle = "Главная"
                }

                R.id.nav_history -> {
                    fragment = HistoryActivity()
                    pageTitle = "История"
                }

                else -> return@setOnItemSelectedListener false
            }

            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit()

            topLabel.text = pageTitle
            true
        }

        navigation.setOnItemReselectedListener { }

        if (savedInstanceState == null) {
            navigation.selectedItemId = R.id.nav_home
        }

        addSongButton.setOnClickListener {
            val dialog = AddSongDialog()
            dialog.show(supportFragmentManager, "AddSongDialog")
        }
    }

}