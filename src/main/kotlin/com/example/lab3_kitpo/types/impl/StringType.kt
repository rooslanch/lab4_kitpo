package com.example.lab3_kitpo.types.impl

import com.example.lab3_kitpo.types.Comparator
import com.example.lab3_kitpo.types.UserType
import java.io.InputStreamReader

/**
 * Обёртка над строкой — простейший хранимый тип для демонстрации
 * работы структуры данных с произвольным типом.
 * Сравнение — лексикографическое (`String.compareTo`).
 *
 * В отличие от lab1, поле `value` не может быть `null`:
 * null-safety обеспечена системой типов Kotlin.
 */
class StringType(private var value: String = "") : UserType<StringType> {

    // ==================== Операции ====================

    fun getValue(): String = value

    fun setValue(v: String) {
        value = v
    }

    // ==================== Реализация UserType ====================

    override fun typeName(): String = "String"

    override fun create(): StringType = StringType("")

    override fun copy(): StringType = StringType(value)

    override fun readValue(input: InputStreamReader): StringType {
        val sb = StringBuilder()
        var c = input.read()
        while (c != -1 && c != '\n'.code) {
            if (c != '\r'.code) sb.append(c.toChar())
            c = input.read()
        }
        return parseValue(sb.toString())
    }

    /** Строка берётся как есть — без разбора форматов. */
    override fun parseValue(ss: String): StringType = StringType(ss)

    /** Компаратор — лексикографическое сравнение строк. */
    override fun getTypeComparator(): Comparator<StringType> =
        Comparator { a, b -> a.value.compareTo(b.value) }

    // ==================== Отображение ====================

    /** Возвращает содержимое строки как есть. */
    override fun toString(): String = value

    override fun equals(other: Any?): Boolean =
        this === other || (other is StringType && value == other.value)

    override fun hashCode(): Int = value.hashCode()
}
