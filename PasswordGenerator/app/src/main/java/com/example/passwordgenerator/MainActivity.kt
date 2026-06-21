package com.example.passwordgenerator

import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * Главный экран приложения «Генератор паролей».
 *
 * Считывает настройки (длина, количество, наборы символов), вызывает
 * [PasswordGenerator] и отображает сгенерированные пароли либо сообщение
 * об ошибке.
 */
class MainActivity : AppCompatActivity() {

    private val generator = PasswordGenerator()

    private lateinit var lengthField: EditText
    private lateinit var countField: EditText
    private lateinit var lowercaseCheck: CheckBox
    private lateinit var uppercaseCheck: CheckBox
    private lateinit var digitsCheck: CheckBox
    private lateinit var specialCheck: CheckBox
    private lateinit var generateButton: Button
    private lateinit var resultText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bindViews()
        applyDefaults()

        generateButton.setOnClickListener { onGenerateClicked() }
    }

    /** Связывает поля класса с элементами разметки. */
    private fun bindViews() {
        lengthField = findViewById(R.id.lengthField)
        countField = findViewById(R.id.countField)
        lowercaseCheck = findViewById(R.id.lowercaseCheck)
        uppercaseCheck = findViewById(R.id.uppercaseCheck)
        digitsCheck = findViewById(R.id.digitsCheck)
        specialCheck = findViewById(R.id.specialCheck)
        generateButton = findViewById(R.id.generateButton)
        resultText = findViewById(R.id.resultText)
    }

    /** Устанавливает значения по умолчанию при запуске. */
    private fun applyDefaults() {
        lengthField.setText(PasswordGenerator.DEFAULT_LENGTH.toString())
        countField.setText(DEFAULT_COUNT.toString())
        lowercaseCheck.isChecked = true
        uppercaseCheck.isChecked = true
        digitsCheck.isChecked = true
    }

    /** Обработчик нажатия кнопки «Сгенерировать». */
    private fun onGenerateClicked() {
        val length = lengthField.text.toString().trim().toIntOrNull()
        val count = countField.text.toString().trim().toIntOrNull()

        if (length == null || count == null) {
            showResult(getString(R.string.error_invalid_numbers))
            return
        }

        val options = PasswordOptions(
            length = length,
            passwordCount = count,
            includeLowercase = lowercaseCheck.isChecked,
            includeUppercase = uppercaseCheck.isChecked,
            includeDigits = digitsCheck.isChecked,
            includeSpecial = specialCheck.isChecked
        )

        val result = generator.generate(options)
        if (result.success) {
            showResult(result.passwords.joinToString(separator = PASSWORD_SEPARATOR))
        } else {
            showResult(result.error)
        }
    }

    /** Выводит текст в область результата. */
    private fun showResult(message: String) {
        resultText.text = message
    }

    companion object {
        /** Количество паролей по умолчанию. */
        private const val DEFAULT_COUNT = 5

        /** Разделитель паролей при выводе (каждый с новой строки). */
        private const val PASSWORD_SEPARATOR = "\n"
    }
}
