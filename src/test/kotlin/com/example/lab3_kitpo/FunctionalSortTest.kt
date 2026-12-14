package com.example.lab3_kitpo

import com.example.lab3_kitpo.support.IntValue
import com.example.lab3_kitpo.support.PrintResult
import com.example.lab3_kitpo.support.assertSameContent
import com.example.lab3_kitpo.support.assertSorted
import com.example.lab3_kitpo.support.ints
import com.example.lab3_kitpo.support.linkedListOf
import com.example.lab3_kitpo.support.strings
import com.example.lab3_kitpo.types.impl.IntegerBitSet
import com.example.lab3_kitpo.types.impl.StringType
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import java.util.Random

/**
 * Батч 3. Функциональное тестирование метода сортировки.
 *
 * Функциональное свойство (назначение алгоритма): после сортировки элементы
 * не убывают по компаратору, состав и размер списка не меняются.
 *
 * Тестируемые свойства и границы определены по:
 *  - свойствам данных: пусто, один, два, все равные, много повторов, экстремумы
 *    в начале/середине/конце, несколько совпадающих экстремумов, отрицательные значения;
 *  - назначению алгоритма: прямой/обратный/произвольный порядок, длины 2^k и 2^k-1;
 *  - возможным ошибкам программирования: инверсия сравнения, потеря половины,
 *    потеря остатка при слиянии, несортированный результат.
 */
@ExtendWith(PrintResult::class)
@Tag("functional")
@DisplayName("Батч 3. Функциональное тестирование: свойства и границы")
class FunctionalSortTest {

    // ==================== 10 обязательных тестовых случаев ====================

    @ParameterizedTest(name = "{0}")
    @MethodSource("requiredCases")
    @DisplayName("обязательный тестовый случай")
    fun requiredCase(name: String, input: List<Int>, expected: List<Int>) {
        val list = ints(*input.toIntArray())
        list.sort(IntValue.COMPARATOR)
        assertSorted(expected, list)
        assertSameContent(input, list)
    }

    // ==================== Граничные значения ====================

    @ParameterizedTest(name = "{0}")
    @MethodSource("boundaryCases")
    @DisplayName("граничное значение")
    fun boundaryCase(name: String, input: List<Int>, expected: List<Int>) {
        val list = ints(*input.toIntArray())
        list.sort(IntValue.COMPARATOR)
        assertSorted(expected, list)
    }

    @Test
    @DisplayName("свойство: 200 случайных наборов сортируются как IntArray.sorted (seed фиксирован)")
    fun randomListsMatchStandardSort() {
        val random = Random(20261214L)
        repeat(200) { iteration ->
            val n = random.nextInt(0, 41)
            val values = IntArray(n) { random.nextInt(-50, 51) }
            val list = ints(*values)
            list.sort(IntValue.COMPARATOR)
            assertSorted(values.sorted().toList(), list)
            assertSameContent(values.toList(), list)
        }
    }

    // ==================== Независимость структуры данных от типа ====================

    @Test
    @DisplayName("StringType: лексикографический порядок")
    fun stringTypeSorted() {
        val list = strings("banana", "apple", "cherry", "date", "elderberry")
        list.sort(StringType("").getTypeComparator())
        assertSorted(listOf("apple", "banana", "cherry", "date", "elderberry"), list)
    }

    @Test
    @DisplayName("StringType: строки с общим префиксом и повторами")
    fun stringTypePrefixesAndDuplicates() {
        val list = strings("item10", "item2", "item1", "item2", "item10")
        list.sort(StringType("").getTypeComparator())
        assertSorted(listOf("item1", "item10", "item10", "item2", "item2"), list)
    }

    @Test
    @DisplayName("IntegerBitSet: порядок по мощности множества")
    fun integerBitSetSortedByCardinality() {
        val small = IntegerBitSet().parseValue("{2}")          // мощность 1
        val middle = IntegerBitSet().parseValue("{3, 7}")      // мощность 2
        val big = IntegerBitSet().parseValue("{1, 5, 10}")     // мощность 3

        val list = linkedListOf(big, small, middle)
        list.sort(IntegerBitSet().getTypeComparator())
        assertSorted(listOf(small, middle, big), list)
    }

    @Test
    @DisplayName("IntegerBitSet: множества равной мощности сохраняют состав")
    fun integerBitSetEqualCardinality() {
        val a = IntegerBitSet().parseValue("{0}")
        val b = IntegerBitSet().parseValue("{1}")
        val c = IntegerBitSet().parseValue("{2}")

        val list = linkedListOf(a, b, c)
        list.sort(IntegerBitSet().getTypeComparator())
        assertSameContent(listOf("{0}", "{1}", "{2}"), list)
    }

    companion object {

        /** Десять обязательных тестовых случаев из задания л.р.4. */
        @JvmStatic
        fun requiredCases(): List<Arguments> = listOf(
            case("1. одинаковые значения", listOf(5, 5, 5, 5, 5), listOf(5, 5, 5, 5, 5)),
            case("2. исходный набор неупорядочен", listOf(3, 1, 4, 1, 5, 9, 2, 6), listOf(1, 1, 2, 3, 4, 5, 6, 9)),
            case("3. упорядочен в прямом порядке", listOf(1, 2, 3, 4, 5), listOf(1, 2, 3, 4, 5)),
            case("4. упорядочен в обратном порядке", listOf(5, 4, 3, 2, 1), listOf(1, 2, 3, 4, 5)),
            case("5. повторяющиеся элементы", listOf(2, 1, 2, 1, 2), listOf(1, 1, 2, 2, 2)),
            case("6. несколько групп повторов", listOf(3, 3, 1, 1, 2, 2), listOf(1, 1, 2, 2, 3, 3)),
            case("7. экстремум в середине", listOf(2, 3, 9, 1, 2), listOf(1, 2, 2, 3, 9)),
            case("8. экстремум в начале", listOf(9, 1, 2, 3), listOf(1, 2, 3, 9)),
            case("9. экстремум в конце", listOf(1, 2, 3, 9), listOf(1, 2, 3, 9)),
            case("10. несколько совпадающих экстремумов", listOf(9, 1, 9, 2, 9), listOf(1, 2, 9, 9, 9)),
        )

        /** Граничные значения по размерности, повторам и диапазону значений. */
        @JvmStatic
        fun boundaryCases(): List<Arguments> = listOf(
            case("пустой набор", emptyList(), emptyList()),
            case("один элемент", listOf(42), listOf(42)),
            case("два элемента", listOf(2, 1), listOf(1, 2)),
            case("длина 2^k - 1 = 7", listOf(7, 6, 5, 4, 3, 2, 1), (1..7).toList()),
            case("длина 2^k = 8", listOf(8, 1, 7, 2, 6, 3, 5, 4), (1..8).toList()),
            case("длина 2^k + 1 = 9", listOf(9, 1, 8, 2, 7, 3, 6, 4, 5), (1..9).toList()),
            case("повторы в начале", listOf(1, 1, 1, 2, 3), listOf(1, 1, 1, 2, 3)),
            case("повторы в конце", listOf(1, 2, 3, 3, 3), listOf(1, 2, 3, 3, 3)),
            case("отрицательные значения", listOf(-3, 0, -10, 5, -1), listOf(-10, -3, -1, 0, 5)),
            case("границы диапазона Int", listOf(Int.MAX_VALUE, Int.MIN_VALUE, 0), listOf(Int.MIN_VALUE, 0, Int.MAX_VALUE)),
        )

        private fun case(name: String, input: List<Int>, expected: List<Int>): Arguments =
            Arguments.of(name, input, expected)
    }
}
