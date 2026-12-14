package com.example.lab3_kitpo.list

import com.example.lab3_kitpo.types.Comparator

/**
 * Односвязный список, хранящий элементы произвольного типа (Layer 2).
 *
 * Элементы доступны только последовательно — «улица с односторонним движением».
 * В отличие от lab1 (raw `Object`), список обобщён по `T : Any`:
 * null-элементы невозможны по системе типов.
 *
 * Итераторы реализованы лямбдами (`forEach`, `firstThat`) — как в lab1,
 * но без интерфейсов `DoWith` / `TestIt`.
 */
class SinglyLinkedList<T : Any> {

    /** Узел списка: данные + ссылка на следующий узел (nullable — конец списка). */
    class Node<T : Any>(var data: T, var next: Node<T>? = null)

    private var head: Node<T>? = null
    private var tail: Node<T>? = null
    private var count: Int = 0

    /** Количество элементов. */
    val size: Int get() = count

    /** Список пуст? */
    val isEmpty: Boolean get() = count == 0

    // ==================== Базовые операции ====================

    /** Добавляет элемент в конец списка. O(1) — за счёт хвостового указателя. */
    fun addToEnd(value: T) {
        val node = Node(value)
        val last = tail
        if (last == null) {
            head = node
            tail = node
        } else {
            last.next = node
            tail = node
        }
        count++
    }

    /** Возвращает элемент по логическому индексу (0 — первый). */
    fun get(index: Int): T {
        checkIndex(index)
        var current = head!!
        for (i in 0 until index) current = current.next!!
        return current.data
    }

    /** Вставляет элемент по индексу (0 — перед первым, size — в конец). */
    fun insert(index: Int, value: T) {
        if (index < 0 || index > count)
            throw IndexOutOfBoundsException("Индекс $index вне [0, $count]")
        if (index == count) {
            addToEnd(value)
            return
        }
        val node = Node(value)
        if (index == 0) {
            node.next = head
            head = node
        } else {
            var prev = head!!
            for (i in 0 until index - 1) prev = prev.next!!
            node.next = prev.next
            prev.next = node
        }
        count++
    }

    /** Удаляет элемент по индексу и возвращает его. */
    fun remove(index: Int): T {
        checkIndex(index)
        val removed: T
        if (index == 0) {
            val first = head!!
            removed = first.data
            head = first.next
            if (head == null) tail = null
        } else {
            var prev = head!!
            for (i in 0 until index - 1) prev = prev.next!!
            val target = prev.next!!
            removed = target.data
            prev.next = target.next
            if (prev.next == null) tail = prev
        }
        count--
        return removed
    }

    // ==================== Итерация через функции ====================

    /** Применяет действие к каждому элементу. */
    fun forEach(action: (T) -> Unit) {
        var current = head
        while (current != null) {
            action(current.data)
            current = current.next
        }
    }

    /** Возвращает первый элемент, удовлетворяющий предикату, или null. */
    fun firstThat(predicate: (T) -> Boolean): T? {
        var current = head
        while (current != null) {
            if (predicate(current.data)) return current.data
            current = current.next
        }
        return null
    }

    // ==================== Сортировка ====================

    /**
     * Сортировка слиянием (merge sort) за O(n log n).
     * Переставляет ссылки `next` между существующими узлами:
     * новые узлы не создаются, данные не копируются.
     * Мутирует текущий список (in-place) и обновляет `tail`.
     */
    fun sort(comp: Comparator<T>) {
        if (head?.next == null) return
        head = mergeSort(head, comp)
        var last = head
        while (last?.next != null) last = last.next
        tail = last
    }

    /** Рекурсивно делит список пополам и сортирует каждую половину. */
    private fun mergeSort(node: Node<T>?, comp: Comparator<T>): Node<T>? {
        if (node?.next == null) return node
        val middleNode = middle(node)
        val rightStart = middleNode.next
        middleNode.next = null // разрываем список на две половины
        val leftSorted = mergeSort(node, comp)
        val rightSorted = mergeSort(rightStart, comp)
        return merge(leftSorted, rightSorted, comp)
    }

    /** Находит узел, на котором список делится пополам («черепаха и заяц»). */
    private fun middle(node: Node<T>): Node<T> {
        var slow = node
        var fast: Node<T>? = node.next
        while (fast != null && fast.next != null) {
            slow = slow.next!!
            fast = fast.next!!.next
        }
        return slow
    }

    /**
     * Сливает два отсортированных подсписка, перецепляя `next`.
     * Вместо dummy-узла из lab1 (там в данных допускался `null`)
     * здесь собираются `resultHead` / `resultTail`.
     */
    private fun merge(leftNode: Node<T>?, rightNode: Node<T>?, comp: Comparator<T>): Node<T>? {
        var left = leftNode
        var right = rightNode
        var resultHead: Node<T>? = null
        var resultTail: Node<T>? = null

        fun append(node: Node<T>) {
            val last = resultTail
            if (last == null) resultHead = node else last.next = node
            resultTail = node
        }

        while (left != null && right != null) {
            if (comp.compare(left.data, right.data) <= 0) {
                val next = left
                left = left.next
                append(next)
            } else {
                val next = right
                right = right.next
                append(next)
            }
        }

        // Остаток дописывается цепочкой как есть — он уже заканчивается null
        val rest = left ?: right
        if (rest != null) append(rest)

        return resultHead
    }

    // ==================== Вспомогательные ====================

    /** Возвращает элементы в виде неизменяемого списка. */
    fun toList(): List<T> {
        val result = ArrayList<T>(count)
        forEach { result.add(it) }
        return result
    }

    override fun toString(): String {
        val sb = StringBuilder("[")
        var current = head
        while (current != null) {
            sb.append(current.data)
            if (current.next != null) sb.append(", ")
            current = current.next
        }
        sb.append("]")
        return sb.toString()
    }

    private fun checkIndex(index: Int) {
        if (index < 0 || index >= count)
            throw IndexOutOfBoundsException("Индекс $index вне [0, $count)")
    }
}
