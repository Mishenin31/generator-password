package com.example.passwordgenerator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Юнит-тесты для [PasswordGenerator].
 */
class PasswordGeneratorTest {

    private val generator = PasswordGenerator()

    /** Удобный конструктор настроек с разумными значениями по умолчанию. */
    private fun options(
        length: Int = 12,
        count: Int = 5,
        lower: Boolean = true,
        upper: Boolean = true,
        digits: Boolean = true,
        special: Boolean = false
    ) = PasswordOptions(length, count, lower, upper, digits, special)

    @Test
    fun `генерируется нужное количество паролей`() {
        val result = generator.generate(options(count = 10))
        assertTrue(result.success)
        assertEquals(10, result.passwords.size)
    }

    @Test
    fun `каждый пароль имеет заданную длину`() {
        val result = generator.generate(options(length = 16, count = 5))
        assertTrue(result.success)
        result.passwords.forEach { assertEquals(16, it.length) }
    }

    @Test
    fun `ошибка - не выбран ни один тип символов`() {
        val result = generator.generate(
            options(lower = false, upper = false, digits = false, special = false)
        )
        assertFalse(result.success)
        assertTrue(result.error.isNotEmpty())
    }

    @Test
    fun `только цифры - пароль состоит только из цифр`() {
        val result = generator.generate(
            options(lower = false, upper = false, digits = true, special = false)
        )
        assertTrue(result.success)
        result.passwords.forEach { pwd ->
            assertTrue(pwd.all { it in '0'..'9' })
        }
    }

    @Test
    fun `только строчные буквы`() {
        val result = generator.generate(
            options(lower = true, upper = false, digits = false, special = false)
        )
        assertTrue(result.success)
        result.passwords.forEach { pwd ->
            assertTrue(pwd.all { it in 'a'..'z' })
        }
    }

    @Test
    fun `только специальные символы`() {
        val result = generator.generate(
            options(lower = false, upper = false, digits = false, special = true)
        )
        assertTrue(result.success)
        result.passwords.forEach { pwd ->
            assertTrue(pwd.all { it in PasswordGenerator.SPECIAL_CHARS })
        }
    }

    @Test
    fun `ошибка - длина меньше минимальной`() {
        val result = generator.generate(options(length = 5))
        assertFalse(result.success)
    }

    @Test
    fun `ошибка - длина больше максимальной`() {
        val result = generator.generate(options(length = 21))
        assertFalse(result.success)
    }

    @Test
    fun `ошибка - количество меньше минимального`() {
        val result = generator.generate(options(count = 0))
        assertFalse(result.success)
    }

    @Test
    fun `ошибка - количество больше максимального`() {
        val result = generator.generate(options(count = 16))
        assertFalse(result.success)
    }

    @Test
    fun `граничные значения длины и количества допустимы`() {
        assertTrue(generator.generate(options(length = 6, count = 1)).success)
        assertTrue(generator.generate(options(length = 20, count = 15)).success)
    }

    @Test
    fun `все типы символов - пароль содержит только допустимые символы`() {
        val result = generator.generate(
            options(lower = true, upper = true, digits = true, special = true)
        )
        assertTrue(result.success)
        val allowed = PasswordGenerator.LOWERCASE_CHARS +
            PasswordGenerator.UPPERCASE_CHARS +
            PasswordGenerator.DIGIT_CHARS +
            PasswordGenerator.SPECIAL_CHARS
        result.passwords.forEach { pwd ->
            assertTrue(pwd.all { it in allowed })
        }
    }
}
