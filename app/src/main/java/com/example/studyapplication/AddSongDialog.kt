package com.example.studyapplication

import android.os.Bundle
import android.text.format.DateFormat
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import java.sql.Time
import java.util.Calendar
import java.util.Locale

class AddSongDialog : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): AlertDialog {
        val viewModel = ViewModelProvider(requireActivity())[MainViewModel::class.java]
        val content = layoutInflater.inflate(R.layout.add_song_dialog, null)

        val trackInput = content.findViewById<EditText>(R.id.track_input)
        val artistInput = content.findViewById<EditText>(R.id.artist_input)
        val albumInput = content.findViewById<EditText>(R.id.album_input)
        val durationMinutesInput = content.findViewById<EditText>(R.id.minutes_input)
        val durationSecondsInput = content.findViewById<EditText>(R.id.seconds_input)
        val timeInputLayout = content.findViewById<TextInputLayout>(R.id.time_input_layout)
        val timeInput = content.findViewById<TextInputEditText>(R.id.time_input)

        val now = Calendar.getInstance()
        var selectedHour = now.get(Calendar.HOUR_OF_DAY)
        var selectedMinute = now.get(Calendar.MINUTE)

        fun updateTimeText() {
            timeInput.setText(String.format(Locale.getDefault(), "%02d:%02d", selectedHour, selectedMinute))
        }

        fun showTimePicker() {
            if (parentFragmentManager.findFragmentByTag(TIME_PICKER_TAG) != null) return

            val timeFormat = if (DateFormat.is24HourFormat(requireContext())) {
                TimeFormat.CLOCK_24H
            } else {
                TimeFormat.CLOCK_12H
            }

            val picker = MaterialTimePicker.Builder()
                .setTimeFormat(timeFormat)
                .setHour(selectedHour)
                .setMinute(selectedMinute)
                .setTitleText("Выберите время")
                .build()

            picker.addOnPositiveButtonClickListener {
                selectedHour = picker.hour
                selectedMinute = picker.minute
                updateTimeText()
                timeInputLayout.error = null
            }

            picker.show(parentFragmentManager, TIME_PICKER_TAG)
        }

        updateTimeText()

        timeInputLayout.setOnClickListener { showTimePicker() }
        timeInputLayout.setEndIconOnClickListener { showTimePicker() }
        timeInput.setOnClickListener { showTimePicker() }

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Добавить скроббл")
            .setView(content)
            .setNegativeButton("Отмена", null)
            .setPositiveButton("Добавить", null)
            .create()

        dialog.setOnShowListener {
            val addButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            addButton.setOnClickListener {
                val track = trackInput.text.toString().trim()
                val artist = artistInput.text.toString().trim()
                val album = albumInput.text.toString().trim()

                val minutes = durationMinutesInput.text.toString().toIntOrNull()
                val seconds = durationSecondsInput.text.toString().toIntOrNull()

                trackInput.error = null
                artistInput.error = null
                durationMinutesInput.error = null
                durationSecondsInput.error = null
                timeInputLayout.error = null

                var isValid = true

                if (track.isBlank()) {
                    trackInput.error = "Укажите название трека"
                    isValid = false
                }

                if (artist.isBlank()) {
                    artistInput.error = "Укажите исполнителя"
                    isValid = false
                }

                if (minutes == null || minutes < 0) {
                    durationMinutesInput.error = "Введите минуты"
                    isValid = false
                }

                if (seconds == null || seconds < 0 || seconds > 59) {
                    durationSecondsInput.error = "Введите секунды от 0 до 59"
                    isValid = false
                }

                if (timeInput.text.isNullOrBlank()) {
                    timeInputLayout.error = "Выберите время"
                    isValid = false
                }

                if (isValid) {
                    val duration = minutes!!.toLong() * 60 + seconds!!
                    val scrobbleTime = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, selectedHour)
                        set(Calendar.MINUTE, selectedMinute)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }.let { Time(it.timeInMillis) }

                    viewModel.addTrack(Track(track, artist, album, duration.toInt(), scrobbleTime))
                    dialog.dismiss()
                }
            }
        }

        return dialog
    }

    companion object {
        private const val TIME_PICKER_TAG = "AddSongTimePicker"
    }
}