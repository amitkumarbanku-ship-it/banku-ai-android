package com.banku.ai

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import android.text.InputType
import android.widget.Toast

class DialerActivity : Activity() {

    private lateinit var numberInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 30, 24, 30)
            setBackgroundColor(Color.rgb(7, 20, 38))
        }

        val title = TextView(this).apply {
            text = "📞 BANKU AI DIALER"
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(Color.CYAN)
        }

        numberInput = EditText(this).apply {
            hint = "Enter phone number"
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            inputType = InputType.TYPE_CLASS_PHONE
            setSingleLine(true)
        }

        val grid = GridLayout(this).apply {
            columnCount = 3
            rowCount = 4
        }

        val keys = listOf(
            "1", "2", "3",
            "4", "5", "6",
            "7", "8", "9",
            "*", "0", "#"
        )

        keys.forEach { key ->
            val button = Button(this).apply {
                text = key
                textSize = 22f
                setOnClickListener {
                    numberInput.append(key)
                }
            }

            grid.addView(
                button,
                GridLayout.LayoutParams().apply {
                    width = 0
                    height = ViewGroup.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(
                        GridLayout.UNDEFINED, 1f
                    )
                    setMargins(4, 4, 4, 4)
                }
            )
        }

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val delete = Button(this).apply {
            text = "⌫ Delete"
            setOnClickListener {
                val current = numberInput.text.toString()
                if (current.isNotEmpty()) {
                    numberInput.setText(current.dropLast(1))
                    numberInput.setSelection(
                        numberInput.text.length
                    )
                }
            }
        }

        val clear = Button(this).apply {
            text = "Clear"
            setOnClickListener {
                numberInput.text.clear()
            }
        }

        controls.addView(delete)
        controls.addView(clear)

        val contacts = Button(this).apply {
            text = "Choose Contact"
            setOnClickListener {
                chooseContact()
            }
        }

        val call = Button(this).apply {
            text = "📞 Continue to Call"
            textSize = 18f
            setOnClickListener {
                openSystemDialer()
            }
        }

        val back = Button(this).apply {
            text = "Back to BANKU AI"
            setOnClickListener {
                finish()
            }
        }

        root.addView(title)
        root.addView(numberInput)
        root.addView(grid)
        root.addView(controls)
        root.addView(contacts)
        root.addView(call)
        root.addView(back)

        setContentView(root)

        // Accept a number passed through ACTION_DIAL
        intent?.data?.schemeSpecificPart?.let {
            numberInput.setText(it)
            numberInput.setSelection(numberInput.text.length)
        }
    }

    private fun chooseContact() {
        try {
            val intent = Intent(Intent.ACTION_PICK).apply {
                type = android.provider.ContactsContract
                    .CommonDataKinds.Phone.CONTENT_TYPE
            }
            startActivityForResult(intent, 200)
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Contacts app unavailable",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    @Deprecated("Use Activity Result API in a future update")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 200 && resultCode == RESULT_OK) {
            val contactUri = data?.data ?: return

            val projection = arrayOf(
                android.provider.ContactsContract
                    .CommonDataKinds.Phone.NUMBER
            )

            contentResolver.query(
                contactUri,
                projection,
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(
                        android.provider.ContactsContract
                            .CommonDataKinds.Phone.NUMBER
                    )

                    if (index >= 0) {
                        val number = cursor.getString(index)
                        numberInput.setText(number)
                    }
                }
            }
        }
    }

    private fun openSystemDialer() {
        val number = numberInput.text.toString().trim()

        if (number.isEmpty()) {
            Toast.makeText(
                this,
                "पहले नंबर डालिए",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val dialIntent = Intent(
            Intent.ACTION_DIAL,
            Uri.fromParts("tel", number, null)
        )

        try {
            startActivity(dialIntent)
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Dialer खोलने में समस्या हुई",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
