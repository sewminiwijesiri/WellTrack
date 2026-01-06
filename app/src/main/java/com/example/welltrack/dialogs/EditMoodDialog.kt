package com.example.welltrack.dialogs

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.example.welltrack.R
import com.example.welltrack.data.MoodEntry
import com.google.android.material.button.MaterialButton

/**
 * Dialog for editing an existing mood entry
 */
class EditMoodDialog(
    private val context: Context,
    private val moodEntry: MoodEntry,
    private val onSave: (MoodEntry) -> Unit
) : DialogFragment() {

    private var selectedEmoji = moodEntry.emoji
    private lateinit var noteEditText: EditText

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_mood, null)
        
        noteEditText = view.findViewById(R.id.editTextNote)
        noteEditText.setText(moodEntry.note)
        
        // Setup emoji selection
        setupEmojiSelection(view)
        
        return AlertDialog.Builder(requireContext())
            .setView(view)
            .setPositiveButton("Update Log") { _, _ ->
                val note = noteEditText.text.toString().trim()
                val updatedMoodEntry = moodEntry.copy(
                    emoji = selectedEmoji,
                    note = note
                )
                onSave(updatedMoodEntry)
            }
            .setNegativeButton("Keep Original", null)
            .create()
    }

    private fun setupEmojiSelection(view: View) {
        val emojiContainer = view.findViewById<LinearLayout>(R.id.emojiContainer)
        val emojis = listOf("😢", "😔", "😐", "😊", "😄", "🤩")
        
        emojis.forEach { emoji ->
            val button = MaterialButton(requireContext()).apply {
                text = emoji
                textSize = 28f
                minWidth = 0
                setPadding(12, 12, 12, 12)
                val layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                layoutParams.marginEnd = 12
                this.layoutParams = layoutParams
                backgroundTintList = resources.getColorStateList(R.color.mood_selector, null)
                rippleColor = resources.getColorStateList(R.color.primary_light, null)
                
                isSelected = emoji == selectedEmoji
                
                setOnClickListener {
                    selectedEmoji = emoji
                    for (i in 0 until emojiContainer.childCount) {
                        val child = emojiContainer.getChildAt(i)
                        if (child is MaterialButton) {
                            child.isSelected = child.text == emoji
                        }
                    }
                }
            }
            emojiContainer.addView(button)
        }
    }
}
