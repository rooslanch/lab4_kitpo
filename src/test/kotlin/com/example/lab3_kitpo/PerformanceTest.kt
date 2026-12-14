package com.example.lab3_kitpo

import com.example.lab3_kitpo.list.SinglyLinkedList
import com.example.lab3_kitpo.support.CountingComparator
import com.example.lab3_kitpo.support.IntValue
import com.example.lab3_kitpo.support.PrintResult
import com.example.lab3_kitpo.support.ints
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.openjdk.jol.info.GraphLayout
import kotlin.math.log2
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Батч 6. Тестирование производительности и профилирование памяти метода сортировки.
 *
 * Методика (по заданию «Оценка производительности программ»):
 *  - размерность СД удваивается: 500 ... 64000;
 *  - для каждой n выполняются 3 прогревочных прогона (прогрев JIT) и 5 замеров,
 *    берется медиана — это «грязное» время работы метода;
 *  - трудоемкость оценивается независимо от времени: программным счетчиком
 *    обращений к компаратору (CountingComparator);
 *  - память: используемая куча до и после построения списка
 *    (Runtime.totalMemory - freeMemory после System.gc) + точные размеры
 *    объектов через jol (GraphLayout).
 *
 * Таблицы печатаются в консоль (showStandardStreams = true), поэтому прогон
 * `scripts\gradlew-ascii.cmd perfTest` целиком пригоден для вставки в отчет.
 * Тесты помечены @Tag("perf") и НЕ входят в обычный `gradlew test`.
 */
@ExtendWith(PrintResult::class)
@Tag("perf")
@DisplayName("Батч 6. Производительность и память")
class PerformanceTest {

    private val sizes = listOf(500, 1_000, 2_000, 4_000, 8_000, 16_000, 32_000, 64_000)

    @Test
    @DisplayName("время сортировки: медиана 5 замеров, зависимость от размерности")
    fun timeGrowsLikeNLogN() {
        println()
        println("    n        | медиана, мс | t/(n*log2 n), нс | прогоны, мс")

        // Глобальный прогрев: JIT компилирует sort/merge/middle до начала замеров,
        // иначе первые размерности измеряются на интерпретаторе (артефакт: n=4000 «медленнее» n=8000).
        val warmupValues = IntArray(20_000) { (it * 7919) % 10007 }
        repeat(20) { measureOnce(warmupValues, check = false) }

        val medians = LinkedHashMap<Int, Double>()

        for (n in sizes) {
            val values = IntArray(n) { (it * 7919) % 10007 }
            repeat(3) { measureOnce(values, check = false) }         // локальный прогрев
            val runs = (1..5).map { measureOnce(values) }
            val median = runs.sorted()[runs.size / 2]
            medians[n] = median
            val perOperation = median * 1_000_000.0 / (n * log2(n.toDouble()))
            println("    %-8d | %11.3f | %16.2f | %s".format(n, median, perOperation,
                runs.joinToString(", ") { "%.3f".format(it) }))
        }

        val ratios = sizes.zipWithNext { small, big -> medians[big]!! / medians[small]!! }
        println("    отношения t(2n)/t(n): " + ratios.joinToString(", ") { "%.2f".format(it) })
        println("    для n*log2(n) ожидается около 2,1 (среднее по крупным размерностям)")
        val tailRatios = ratios.drop(ratios.size / 2)
        val averageRatio = tailRatios.average()
        println("    среднее по крупным размерностям: %.2f".format(averageRatio))

        val last = sizes.last()
        assertTrue(medians[last]!! > 0.0, "Время сортировки не измерено")
        assertTrue(averageRatio in 1.6..3.0,
            "Средний рост времени не похож на n*log2(n): $averageRatio")
    }

    @Test
    @DisplayName("трудоемкость: число сравнений растет как n*log2(n)")
    fun comparisonCountTable() {
        println()
        println("    n        | сравнений | n*log2(n) | сравнений/(n*log2 n) | n^2")
        for (n in sizes) {
            val values = IntArray(n) { (it * 7919) % 10007 }
            val counter = CountingComparator(IntValue.COMPARATOR)
            val list = ints(*values)
            list.sort(counter)
            val nLogN = n * log2(n.toDouble())
            println("    %-8d | %9d | %9d | %20.3f | %d".format(n, counter.calls, nLogN.toInt(),
                counter.calls / nLogN, n.toLong() * n))
            assertTrue(counter.calls < n.toLong() * n / 10, "Число сравнений порядка n^2 при n=$n")
        }
    }

    @Test
    @DisplayName("память: используемая куча растет линейно с размерностью")
    fun memoryGrowsLinearly() {
        println()
        println("    n        | объектов данных | узлов | байт (куча) | байт/элемент")
        val perElement = LinkedHashMap<Int, Double>()

        for (n in listOf(10_000, 20_000, 40_000, 80_000)) {
            val before = usedHeap()
            val list = SinglyLinkedList<IntValue>()
            repeat(n) { list.addToEnd(IntValue(it)) }
            val after = usedHeap()

            val bytes = after - before
            val bytesPerElement = bytes.toDouble() / n
            perElement[n] = bytesPerElement
            println("    %-8d | %15d | %5d | %11d | %12.2f".format(n, n, list.size, bytes, bytesPerElement))
            assertEquals(n, list.size, "Число узлов не совпадает с n")
        }

        val smallest = perElement.keys.min()
        val biggest = perElement.keys.max()
        val relativeSpread = perElement[smallest]!! / perElement[biggest]!!
        println("    байт/элемент: n=$smallest -> %.2f, n=$biggest -> %.2f (разброс %.2f)"
            .format(perElement[smallest], perElement[biggest], relativeSpread))
        assertTrue(perElement[biggest]!! in 8.0..256.0,
            "Неправдоподобный размер одного элемента: ${perElement[biggest]}")
        assertTrue(relativeSpread in 0.5..2.0,
            "Память на элемент зависит от n — зависимость не линейная")
    }

    @Test
    @DisplayName("точные размеры объектов через jol: узел списка и элемент данных")
    fun objectSizesWithJol() {
        val value = IntValue(42)
        val node = SinglyLinkedList.Node(value)
        val list = SinglyLinkedList<IntValue>()
        list.addToEnd(value)

        val valueSize = GraphLayout.parseInstance(value).totalSize()
        val nodeSize = GraphLayout.parseInstance(node).totalSize()
        val listSize = GraphLayout.parseInstance(list).totalSize()

        println()
        println("    IntValue (элемент данных): $valueSize байт")
        println("    Node (узел списка + элемент): $nodeSize байт")
        println("    список из 1 элемента: $listSize байт")

        assertTrue(valueSize > 0 && nodeSize > valueSize, "jol вернул неправдоподобные размеры")
    }

    @Test
    @DisplayName("количество объектов: n элементов данных и n вспомогательных узлов")
    fun objectCounts() {
        println()
        println("    n        | объектов данных | вспомогательных узлов")
        for (n in listOf(1_000, 10_000, 100_000)) {
            val list = SinglyLinkedList<IntValue>()
            repeat(n) { list.addToEnd(IntValue(it)) }
            var nodes = 0
            list.forEach { nodes++ }
            println("    %-8d | %15d | %21d".format(n, n, nodes))
            assertEquals(n, nodes, "Число узлов не равно размерности СД")
        }
    }

    // ==================== Служебное ====================

    private fun measureOnce(values: IntArray, check: Boolean = true): Double {
        val list = ints(*values)
        val start = System.nanoTime()
        list.sort(IntValue.COMPARATOR)
        val elapsed = System.nanoTime() - start
        if (check) assertEquals(values.size, list.size)
        return elapsed / 1_000_000.0
    }

    private fun usedHeap(): Long {
        val runtime = Runtime.getRuntime()
        repeat(3) {
            System.gc()
            Thread.sleep(50)
        }
        return runtime.totalMemory() - runtime.freeMemory()
    }
}
