package com.example.lab3_kitpo

import com.example.lab3_kitpo.list.SinglyLinkedList
import com.example.lab3_kitpo.persist.TextSerializer
import com.example.lab3_kitpo.types.Comparator
import com.example.lab3_kitpo.types.UserFactory
import com.example.lab3_kitpo.types.UserType
import com.example.lab3_kitpo.types.impl.IntegerBitSet
import java.nio.file.Path

/**
 * Л.р.3. Kotlin. Разработка класса структуры данных.
 *
 * Консольная демонстрация: один и тот же сценарий операций прогоняется
 * для каждого типа из [UserFactory], затем отдельно демонстрируются
 * операции множества (вариант ТД 10).
 */
fun main() {
    for (typeName in UserFactory.getTypeNameList()) {
        println()
        println("============================================")
        println("  Тип: $typeName")
        println("============================================")
        UserFactory.getBuilderByName(typeName)?.let { testType(it) }
    }

    testSetOperations()
}

/**
 * Единый сценарий тестирования для произвольного типа:
 * addToEnd → insert → get → remove → forEach → sort → firstThat → save → load → toString.
 */
@Suppress("UNCHECKED_CAST")
private fun testType(proto: UserType<*>) {
    val serializer = TextSerializer<Any>()
    val list = SinglyLinkedList<Any>()

    // 1. addToEnd
    val initial = getInitial(proto)
    println()
    println("[1] addToEnd x ${initial.size}")
    initial.forEach { list.addToEnd(proto.parseValue(it)) }
    printList(list)

    // 2. insert
    val insertHead = getInsertHead(proto)
    println()
    println("[2] insert(0, $insertHead)")
    list.insert(0, proto.parseValue(insertHead))
    printList(list)

    val insertMid = getInsertMid(proto)
    println()
    println("[2] insert(2, $insertMid)")
    list.insert(2, proto.parseValue(insertMid))
    printList(list)

    // 3. get
    println()
    println("[3] get(0) = ${list.get(0)}")
    println("[3] get(2) = ${list.get(2)}")
    println("[3] get(последний) = ${list.get(list.size - 1)}")

    // 4. remove
    println()
    println("[4] remove(0)")
    println("    удалён: ${list.remove(0)}")
    printList(list)

    // 5. forEach
    println()
    println("[5] forEach:")
    list.forEach { println("    -> $it") }

    // 6. sort (компаратор получаем у прототипа и передаём в СД)
    println()
    println("[6] sort — по компаратору типа:")
    val comp = proto.getTypeComparator() as Comparator<Any>
    list.sort(comp)
    printList(list)

    // 7. firstThat
    println()
    println("[7] firstThat(toString().length > 5):")
    println("    найдено: ${list.firstThat { it.toString().length > 5 } ?: "<ничего>"}")

    // 8. save
    val file = Path.of("demo_${proto.typeName()}.txt")
    println()
    println("[8] save -> ${file.toAbsolutePath()}")
    val saved = try {
        serializer.save(proto, list, file)
        println("    OK")
        true
    } catch (e: Exception) {
        println("    ОШИБКА: ${e.message}")
        false
    }

    if (saved) {
        // 9. load
        println()
        println("[9] load <- $file")
        try {
            val loaded = serializer.load(file)
            println("    загружено ${loaded.size} элементов:")
            loaded.forEach { println("    -> $it") }
        } catch (e: Exception) {
            println("    ОШИБКА: ${e.message}")
        }

        // 10. Итоговый toString
        println()
        println("[10] итоговый toString: $list")
    }
}

/**
 * Демонстрация операций множества (вариант ТД 10).
 *
 * Это операции уровня ТД — вызываются на самих элементах, а не на списке;
 * СД об операциях множеств ничего не знает.
 * union / intersection / difference мутируют объект-получатель
 * (this = this ∪ other), поэтому для каждого вычисления берётся [IntegerBitSet.copy].
 */
private fun testSetOperations() {
    println()
    println("============================================")
    println("  Операции множества (IntegerBitSet)")
    println("============================================")

    val a = IntegerBitSet().parseValue("{1, 5, 10}")
    val b = IntegerBitSet().parseValue("{5, 10, 20}")

    println()
    println("A = $a   (мощность ${a.cardinality()})")
    println("B = $b   (мощность ${b.cardinality()})")

    println()
    println("[1] union: A ∪ B")
    val u = a.copy(); u.union(b)
    println("    $a ∪ $b = $u")

    println()
    println("[2] intersection: A ∩ B")
    val i = a.copy(); i.intersection(b)
    println("    $a ∩ $b = $i")

    println()
    println("[3] difference: A \\ B")
    val d = a.copy(); d.difference(b)
    println("    $a \\ $b = $d")

    println()
    println("[4] add / contains:")
    println("    A.contains(5) = ${a.contains(5)}")
    println("    A.contains(7) = ${a.contains(7)}")
    a.add(7)
    println("    A.add(7) -> A = $a")

    println()
    println("[5] состояние после операций:")
    println("    A = $a   (мощность ${a.cardinality()})")
    println("    B = $b   (мощность ${b.cardinality()})")
}

// ==================== Вспомогательные ====================

/** Печать размера и содержимого списка. */
private fun printList(list: SinglyLinkedList<Any>) {
    println("    (${list.size}) $list")
}

// ====== Тестовые данные по типам ======

private fun getInitial(proto: UserType<*>): List<String> = when (proto.typeName()) {
    "IntegerBitSet" -> listOf("{1, 5, 10}", "{3, 7}", "{2}", "{0, 4, 8, 12}", "{6}")
    "String" -> listOf("banana", "apple", "cherry", "date", "elderberry")
    else -> listOf("a", "b", "c", "d", "e")
}

private fun getInsertHead(proto: UserType<*>): String = when (proto.typeName()) {
    "IntegerBitSet" -> "{99}"
    "String" -> "zzz"
    else -> "x"
}

private fun getInsertMid(proto: UserType<*>): String = when (proto.typeName()) {
    "IntegerBitSet" -> "{42}"
    "String" -> "mmm"
    else -> "y"
}

