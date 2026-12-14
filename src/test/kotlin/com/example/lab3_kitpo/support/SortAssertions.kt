package com.example.lab3_kitpo.support

import com.example.lab3_kitpo.list.SinglyLinkedList
import com.example.lab3_kitpo.types.impl.StringType
import kotlin.test.fail

// ==================== Построение списков ====================

/** Строит список из переданных значений (в том же порядке). */
fun <T : Any> linkedListOf(vararg values: T): SinglyLinkedList<T> {
    val list = SinglyLinkedList<T>()
    values.forEach { list.addToEnd(it) }
    return list
}

/** Список тестовых IntValue из чисел. */
fun ints(vararg values: Int): SinglyLinkedList<IntValue> =
    linkedListOf(*values.map { IntValue(it) }.toTypedArray())

/** Список StringType из строк. */
fun strings(vararg values: String): SinglyLinkedList<StringType> =
    linkedListOf(*values.map { StringType(it) }.toTypedArray())

// ==================== Проверка результата ====================

/**
 * Представление списка в виде набора значений в порядке следования.
 * Специально через toString(): так проверяется порядок данных, а не идентичность объектов.
 */
fun fingerprint(list: SinglyLinkedList<*>): List<String> =
    list.toList().map { it.toString().trim() }

/**
 * Проверяет порядок элементов списка.
 *
 * Требование л.р.4 «выводить несовпадения»: при расхождении печатается номер первой
 * несовпавшей позиции и оба набора целиком, после чего тест падает.
 */
fun assertSorted(expected: List<*>, list: SinglyLinkedList<*>) {
    val exp = expected.map { it.toString().trim() }
    val actual = fingerprint(list)
    if (exp == actual) {
        println("    OK: $actual")
        return
    }
    val idx = (0 until maxOf(exp.size, actual.size))
        .firstOrNull { i -> exp.getOrNull(i) != actual.getOrNull(i) } ?: 0
    println("    НЕСОВПАДЕНИЕ на позиции $idx")
    println("      ожидалось: $exp")
    println("      получено : $actual")
    fail("Позиция $idx: ожидалось ${exp.getOrNull(idx)}, получено ${actual.getOrNull(idx)}")
}

/** Проверяет, что список содержит ровно переданные значения (в любом порядке). */
fun assertSameContent(expected: List<*>, list: SinglyLinkedList<*>) {
    val exp = expected.map { it.toString().trim() }.sorted()
    val actual = fingerprint(list).sorted()
    if (exp != actual) {
        println("    НЕСОВПАДЕНИЕ состава")
        println("      ожидалось: $exp")
        println("      получено : $actual")
    }
    kotlin.test.assertEquals(exp, actual, "Состав элементов списка изменился")
}
