package com.example.passwordgenerator

import java.security.SecureRandom

/**
 * Параметры генерации паролей.
 *
 * @property length            длина одного пароля
 * @property passwordCount     количество паролей для генерации
 * @property includeLowercase  включать строчные буквы (a-z)
 * @property includeUppercase  включать заглавные буквы (A-Z)
 * @property includeDigits     включать цифры (0-9)
 * @property includeSpecial    включать специальные символы (!@#$%^&*)
 */
data class PasswordOptions(
    val length: Int,
    val passwordCount: Int,
    val includeLowercase: Boolean,
    val includeUppercase: Boolean,
    val includeDigits: Boolean,
    val includeSpecial: Boolean
)

/**
 * Результат запроса на генерацию паролей.
 *
 * @property success   признак успешного выполнения
 * @property passwords сгенерированные пароли (валидны при success == true)
 * @property error     текст ошибки (валиден при success == false)
 */
data class PasswordResult(
    val success: Boolean,
    val passwords: List<String> = emptyList(),
    val error: String = ""
)

/**
 * Класс, реализующий генерацию случайных паролей в соответствии с заданными
 * настройками.
 *
 * Для выбора символов используется [SecureRandom] — криптографически стойкий
 * генератор случайных чисел, что предпочтительнее обычного Random при работе
 * с паролями.
 */
class PasswordGenerator(private val random: SecureRandom = SecureRandom()) {

    /**
     * Проверяет корректность настроек и генерирует пароли.
     *
     * @param options параметры генерации
     * @return [PasswordResult] с паролями или описанием ошибки
     */
    fun generate(options: PasswordOptions): PasswordResult {
        val validationError = validate(options)
        if (validationError != null) {
            return PasswordResult(success = false, error = validationError)
        }

        val alphabet = buildAlphabet(options)
        val passwords = List(options.passwordCount) {
            generateSinglePassword(options.length, alphabet)
        }
        return PasswordResult(success = true, passwords = passwords)
    }

    /**
     * Проверяет корректность входных параметров.
     *
     * @return текст ошибки или null, если параметры корректны
     */
    private fun validate(options: PasswordOptions): String? {
        if (options.length < MIN_LENGTH || options.length > MAX_LENGTH) {
            return "Длина пароля должна быть от $MIN_LENGTH до $MAX_LENGTH символов"
        }
        if (options.passwordCount < MIN_PASSWORD_COUNT ||
            options.passwordCount > MAX_PASSWORD_COUNT
        ) {
            return "Количество паролей должно быть от $MIN_PASSWORD_COUNT до $MAX_PASSWORD_COUNT"
        }
        if (!hasAnyCharacterType(options)) {
            return "Выберите хотя бы один тип символов"
        }
        return null
    }

    /**
     * Проверяет, выбран ли хотя бы один тип символов.
     *
     * @return true, если выбран минимум один набор символов
     */
    private fun hasAnyCharacterType(options: PasswordOptions): Boolean =
        options.includeLowercase || options.includeUppercase ||
            options.includeDigits || options.includeSpecial

    /**
     * Формирует строку-алфавит из выбранных наборов символов.
     *
     * @return строка со всеми допустимыми символами
     */
    private fun buildAlphabet(options: PasswordOptions): String {
        val builder = StringBuilder()
        if (options.includeLowercase) builder.append(LOWERCASE_CHARS)
        if (options.includeUppercase) builder.append(UPPERCASE_CHARS)
        if (options.includeDigits) builder.append(DIGIT_CHARS)
        if (options.includeSpecial) builder.append(SPECIAL_CHARS)
        return builder.toString()
    }

    /**
     * Генерирует один пароль заданной длины из указанного алфавита.
     *
     * @param length   длина пароля
     * @param alphabet строка допустимых символов
     * @return сгенерированный пароль
     */
    private fun generateSinglePassword(length: Int, alphabet: String): String {
        val builder = StringBuilder(length)
        repeat(length) {
            val index = random.nextInt(alphabet.length)
            builder.append(alphabet[index])
        }
        return builder.toString()
    }

    companion object {
        /** Минимальная длина пароля. */
        const val MIN_LENGTH = 6

        /** Максимальная длина пароля. */
        const val MAX_LENGTH = 20

        /** Длина пароля по умолчанию. */
        const val DEFAULT_LENGTH = 12

        /** Минимальное количество паролей. */
        const val MIN_PASSWORD_COUNT = 1

        /** Максимальное количество паролей. */
        const val MAX_PASSWORD_COUNT = 15

        /** Набор строчных букв. */
        const val LOWERCASE_CHARS = "abcdefghijklmnopqrstuvwxyz"

        /** Набор заглавных букв. */
        const val UPPERCASE_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"

        /** Набор цифр. */
        const val DIGIT_CHARS = "0123456789"

        /** Набор специальных символов. */
        const val SPECIAL_CHARS = "!@#\$%^&*"
    }
}
