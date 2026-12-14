package com.example.lab3_kitpo.types.impl

import com.example.lab3_kitpo.types.Comparator
import com.example.lab3_kitpo.types.UserType
import java.io.InputStreamReader
import java.util.BitSet

/**
 * Множество целых неотрицательных чисел, представленное битовым массивом (вариант 10).
 * i-й разряд 1/0 — наличие/отсутствие числа i в множестве.
 *
 * Операции: объединение, пересечение, разность, добавление, проверка вхождения.
 * Сравнение — по мощности (cardinality).
 *
 * Внутреннее хранилище — `java.util.BitSet` (тот же, что в lab1).
 * Конструктор клонирует переданный BitSet, чтобы не было алиасинга.
 */
class IntegerBitSet(rawBits: BitSet = BitSet()) : UserType<IntegerBitSet> {

    private val bits: BitSet = rawBits.clone() as BitSet

    // ==================== Операции множества ====================

    /** Добавляет элемент в множество. */
    fun add(value: Int) {
        require(value >= 0) { "Отрицательные числа не поддерживаются: $value" }
        bits.set(value)
    }

    /** Проверяет, входит ли число в множество. */
    fun contains(value: Int): Boolean {
        require(value >= 0) { "Отрицательные числа не поддерживаются: $value" }
        return bits.get(value)
    }

    /** Объединение: this = this ∪ other. */
    fun union(other: IntegerBitSet) {
        bits.or(other.bits)
    }

    /** Пересечение: this = this ∩ other. */
    fun intersection(other: IntegerBitSet) {
        bits.and(other.bits)
    }

    /** Разность: this = this \ other. */
    fun difference(other: IntegerBitSet) {
        bits.andNot(other.bits)
    }

    /** Мощность множества (количество элементов). */
    fun cardinality(): Int = bits.cardinality()

    // ==================== Реализация UserType ====================

    override fun typeName(): String = "IntegerBitSet"

    override fun create(): IntegerBitSet = IntegerBitSet()

    override fun copy(): IntegerBitSet = IntegerBitSet(bits)

    override fun readValue(input: InputStreamReader): IntegerBitSet {
        val sb = StringBuilder()
        var c = input.read()
        while (c != -1 && c != '\n'.code) {
            if (c != '\r'.code) sb.append(c.toChar())
            c = input.read()
        }
        return parseValue(sb.toString())
    }

    /**
     * Парсит строку вида "{1, 3, 5}", "1, 3, 5", "1 3 5" или "{}".
     * Разделители — запятые и/или пробелы. Фигурные скобки необязательны.
     */
    override fun parseValue(ss: String): IntegerBitSet {
        val result = IntegerBitSet()
        if (ss.isBlank()) return result

        var cleaned = ss.trim()
        if (cleaned.startsWith("{")) cleaned = cleaned.substring(1)
        if (cleaned.endsWith("}")) cleaned = cleaned.substring(0, cleaned.length - 1)
        if (cleaned.isBlank()) return result

        cleaned.split(Regex("[,\\s]+")).forEach { part ->
            if (part.isNotBlank()) result.add(part.trim().toInt())
        }
        return result
    }

    /** Компаратор — по мощности множества (cardinality). */
    override fun getTypeComparator(): Comparator<IntegerBitSet> =
        Comparator { a, b -> a.cardinality().compareTo(b.cardinality()) }

    // ==================== Отображение ====================

    /** Формат: "{1, 3, 5}" или "{}" для пустого. Используется и для сериализации. */
    override fun toString(): String {
        val sb = StringBuilder("{")
        var first = true
        var i = bits.nextSetBit(0)
        while (i >= 0) {
            if (!first) sb.append(", ")
            sb.append(i)
            first = false
            i = bits.nextSetBit(i + 1)
        }
        sb.append("}")
        return sb.toString()
    }

    override fun equals(other: Any?): Boolean =
        this === other || (other is IntegerBitSet && bits == other.bits)

    override fun hashCode(): Int = bits.hashCode()
}
