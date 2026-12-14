package com.example.lab3_kitpo.support

import com.example.lab3_kitpo.types.Comparator
import com.example.lab3_kitpo.types.UserType
import java.io.InputStreamReader

/**
 * Тестовый тип данных: целое число с числовым компаратором.
 *
 * Живет только в тестах (main-код не трогаем). Нужен, чтобы кейсы были читаемыми:
 * [3, 1, 4, 1, 5] -> [1, 1, 3, 4, 5], а ожидаемые последовательности задавались
 * числами, без разбора строковых форматов.
 */
class IntValue(val value: Int = 0) : UserType<IntValue> {

    override fun typeName(): String = "IntValue"

    override fun create(): IntValue = IntValue(0)

    override fun copy(): IntValue = IntValue(value)

    override fun readValue(input: InputStreamReader): IntValue {
        val sb = StringBuilder()
        var c = input.read()
        while (c != -1 && c != '\n'.code) {
            if (c != '\r'.code) sb.append(c.toChar())
            c = input.read()
        }
        return parseValue(sb.toString())
    }

    override fun parseValue(ss: String): IntValue = IntValue(ss.trim().toInt())

    override fun getTypeComparator(): Comparator<IntValue> = COMPARATOR

    override fun toString(): String = value.toString()

    override fun equals(other: Any?): Boolean =
        this === other || (other is IntValue && value == other.value)

    override fun hashCode(): Int = value

    companion object {
        /** Компаратор по значению — используется и в main-сценарии, и в тестах. */
        val COMPARATOR: Comparator<IntValue> = Comparator { a, b -> a.value.compareTo(b.value) }
    }
}
