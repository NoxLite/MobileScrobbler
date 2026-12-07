package com.example.studyapplication

import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.findNavController
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class AccountFragment : Fragment(R.layout.fragment_account) {
    private lateinit var accountName: TextView
    private lateinit var changeNameButton: MaterialButton
    private lateinit var settingsButton: MaterialButton

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        accountName = view.findViewById(R.id.account_name)
        changeNameButton = view.findViewById(R.id.button_change_name)
        settingsButton = view.findViewById(R.id.button_setting)

        AppPreferences.getAccountName(requireContext())?.let { savedName ->
            accountName.text = savedName
        }

        changeNameButton.setOnClickListener {
            showChangeNameDialog()
        }

        settingsButton.setOnClickListener { v ->
            v.findNavController().navigate(R.id.action_nav_account_to_nav_settings)
        }
    }

    private fun showChangeNameDialog() {
        val context = requireContext()
        val horizontalPadding = (24 * resources.displayMetrics.density).toInt()
        val topPadding = (12 * resources.displayMetrics.density).toInt()

        val textInputLayout = TextInputLayout(context).apply {
            hint = "Имя аккаунта"
        }

        val editText = TextInputEditText(textInputLayout.context).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            maxLines = 1
            val currentName = AppPreferences.getAccountName(context) ?: ""
            setText(currentName)
            setSelection(currentName.length)
        }
        textInputLayout.addView(editText)

        val container = FrameLayout(context).apply {
            setPadding(horizontalPadding, topPadding, horizontalPadding, 0)
            addView(textInputLayout)
        }

        val dialog = MaterialAlertDialogBuilder(context)
            .setTitle("Поменять имя")
            .setView(container)
            .setNegativeButton("Отмена", null)
            .setPositiveButton("Сохранить", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val newName = editText.text?.toString()?.trim().orEmpty()
                if (newName.isBlank()) {
                    textInputLayout.error = "Введите имя"
                } else {
                    textInputLayout.error = null
                    AppPreferences.setAccountName(context, newName)
                    accountName.text = newName
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }
}