package com.example.studyapplication

import android.os.Bundle
import android.view.View
import android.widget.RadioGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment

class SettingsFragment : Fragment(R.layout.fragment_settings) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val themeRadioGroup = view.findViewById<RadioGroup>(R.id.theme_radio_group)
        val currentMode = AppPreferences.getNightMode(requireContext())

        val initialCheckedId = when (currentMode) {
            AppCompatDelegate.MODE_NIGHT_NO -> R.id.radio_theme_light
            AppCompatDelegate.MODE_NIGHT_YES -> R.id.radio_theme_dark
            else -> R.id.radio_theme_system
        }
        themeRadioGroup.check(initialCheckedId)

        themeRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            val selectedMode = when (checkedId) {
                R.id.radio_theme_light -> AppCompatDelegate.MODE_NIGHT_NO
                R.id.radio_theme_dark -> AppCompatDelegate.MODE_NIGHT_YES
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }

            if (selectedMode != AppPreferences.getNightMode(requireContext())) {
                AppPreferences.setNightMode(requireContext(), selectedMode)
                AppCompatDelegate.setDefaultNightMode(selectedMode)
            }
        }
    }
}