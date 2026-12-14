package com.example.lab3_kitpo

import com.example.lab3_kitpo.support.CountingComparator
import com.example.lab3_kitpo.support.IntValue
import com.example.lab3_kitpo.support.PrintResult
import com.example.lab3_kitpo.support.assertSorted
import com.example.lab3_kitpo.support.fingerprint
import com.example.lab3_kitpo.support.ints
import com.example.lab3_kitpo.support.linkedListOf
import com.example.lab3_kitpo.types.impl.IntegerBitSet
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import kotlin.math.log2
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Батч 4. Тестирование полупрозрачного ящика.
 *
 * Дополнительные свойства получены чтением кода SinglyLinkedList.sort/merge:
 *
 *  1. Слияние сравнивает `comp.compare(left, right) <= 0`, значит сортировка УСТОЙЧИВА:
 *     равные по компаратору элементы сохраняют исходный относительный порядок
 *     (следствие: `<=` вместо `<` и порядок аргументов именно (левый, правый)).
 *  2. `sort` после перестановки ссылок заново вычисляет `tail` (цикл while в конце sort),
 *     иначе `addToEnd` перестал бы добавлять в конец.
 *  3. Сортировка выполняется на существующих узлах: объекты данных не подменяются.
 *  4. `sort` идемпотентна: повторный вызов не меняет порядок.
 *  5. Число обращений к компаратору растет как n*log2(n) — программный счетчик трудоемкости.
 */
@ExtendWith(PrintResult::class)
@Tag("greybox")
@DisplayName("Батч 4. Полупрозрачный ящик: свойства реализации")
class GreyBoxSortTest {

    @Test
    @DisplayName("устойчивость: равные IntValue сохраняют относительный порядок")
    fun stabilityWithEqualIntValues() {
        val first = IntValue(1)
        val second = IntValue(1)
        val third = IntValue(1)

        val list = linkedListOf(first, IntValue(5), second, IntValue(3), third)
        list.sort(IntValue.COMPARATOR)

        val result = list.toList()
        assertSorted(listOf(1, 1, 1, 3, 5), list)

        val posFirst = result.indexOfFirst { it === first }
        val posSecond = result.indexOfFirst { it === second }
        val posThird = result.indexOfFirst { it === third }
        println("    позиции равных элементов: $posFirst, $posSecond, $posThird")
        assertTrue(posFirst < posSecond && posSecond < posThird,
            "Устойчивость нарушена: $posFirst, $posSecond, $posThird")
    }

    @Test
    @DisplayName("устойчивость: множества равной мощности остаются в исходном порядке")
    fun stabilityWithEqualCardinality() {
        val s0 = IntegerBitSet().parseValue("{0}")
        val s1 = IntegerBitSet().parseValue("{1}")
        val s2 = IntegerBitSet().parseValue("{2}")

        val list = linkedListOf(s0, s1, s2)
        list.sort(IntegerBitSet().getTypeComparator())

        assertEquals(listOf("{0}", "{1}", "{2}"), fingerprint(list),
            "Множества равной мощности переставлены — устойчивость нарушена")
    }

    @Test
    @DisplayName("после сортировки tail указывает на последний элемент")
    fun tailUpdatedAfterSort() {
        val list = ints(5, 4, 3, 2, 1)
        list.sort(IntValue.COMPARATOR)
        val sizeBefore = list.size

        list.addToEnd(IntValue(100))

        assertEquals(sizeBefore + 1, list.size, "Размер не увеличился")
        assertSorted(listOf(1, 2, 3, 4, 5, 100), list)
    }

    @Test
    @DisplayName("идемпотентность: повторная сортировка не меняет порядок")
    fun idempotent() {
        val list = ints(9, 2, 7, 2, 5, 1, 8)
        list.sort(IntValue.COMPARATOR)
        val afterFirst = fingerprint(list)
        list.sort(IntValue.COMPARATOR)
        val afterSecond = fingerprint(list)
        assertEquals(afterFirst, afterSecond, "Повторная сортировка изменила порядок")
    }

    @Test
    @DisplayName("объекты данных не подменяются и не создаются заново")
    fun dataObjectsAreNotReplaced() {
        val values = IntArray(17) { 17 - it }
        val list = ints(*values)
        val before = list.toList().map { System.identityHashCode(it) }.sorted()

        list.sort(IntValue.COMPARATOR)

        val after = list.toList().map { System.identityHashCode(it) }.sorted()
        assertEquals(before, after, "Набор объектов данных изменился: узлы пересозданы")
        assertEquals(values.size, list.size)
    }

    @Test
    @DisplayName("счетчик сравнений: n=1024 укладывается в n*log2(n), а не в n^2")
    fun comparisonCountGrowsLikeNLogN() {
        val n = 1024
        val values = IntArray(n) { (it * 7919) % 1000 }
        val counter = CountingComparator(IntValue.COMPARATOR)

        val list = ints(*values)
        list.sort(counter)

        val nLogN = n * log2(n.toDouble())
        println("    n=$n, сравнений=${counter.calls}, n*log2(n)=${nLogN.toInt()}, n^2=${n * n}")

        assertTrue(counter.calls >= (nLogN / 2).toLong(), "Сравнений слишком мало: ${counter.calls}")
        assertTrue(counter.calls <= (nLogN * 1.5).toLong(), "Сравнений больше, чем n*log2(n): ${counter.calls}")
        assertTrue(counter.calls < n.toLong() * n / 10, "Сравнений порядка n^2 — сортировка не слиянием")
    }

    @Test
    @DisplayName("счетчик сравнений растет при удвоении n (грубая проверка сложности)")
    fun comparisonCountGrowsWithN() {
        fun callsFor(n: Int): Long {
            val values = IntArray(n) { (it * 7919) % 1000 }
            val counter = CountingComparator(IntValue.COMPARATOR)
            val list = ints(*values)
            list.sort(counter)
            return counter.calls
        }

        val calls512 = callsFor(512)
        val calls1024 = callsFor(1024)
        val ratio = calls1024.toDouble() / calls512
        println("    сравнений: n=512 -> $calls512, n=1024 -> $calls1024 (отношение ${"%.2f".format(ratio)})")
        assertTrue(calls1024 > calls512, "Число сравнений не выросло при удвоении n")
        assertTrue(calls1024 < calls512 * 3, "Рост сравнений ближе к n^2, чем к n*log2(n)")
    }
}
