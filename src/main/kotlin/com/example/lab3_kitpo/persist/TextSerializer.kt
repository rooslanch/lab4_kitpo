package com.example.lab3_kitpo.persist

import com.example.lab3_kitpo.list.SinglyLinkedList
import com.example.lab3_kitpo.types.UserFactory
import com.example.lab3_kitpo.types.UserType
import java.io.IOException
import java.io.PrintWriter
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path

/**
 * Текстовая сериализация/десериализация структуры данных.
 *
 * Формат файла:
 * ```
 * строка 1:  имя типа (например, "IntegerBitSet")
 * строка 2+: toString() каждого элемента списка
 * ```
 *
 * Отличие от lab1: `use { }` вместо try/finally — потоки закрываются
 * автоматически; checked-исключений в Kotlin нет.
 */
class TextSerializer<T : Any> : Serializer<T> {

    override fun save(typePrototype: UserType<*>, list: SinglyLinkedList<T>, path: Path) {
        Files.newBufferedWriter(path, StandardCharsets.UTF_8).use { out ->
            val writer = PrintWriter(out)
            writer.println(typePrototype.typeName())
            list.forEach { writer.println(it.toString()) }
            writer.flush()
        }
    }

    override fun peekTypeName(path: Path): String? =
        Files.newBufferedReader(path, StandardCharsets.UTF_8).use { reader ->
            reader.readLine()?.trim()?.takeIf { it.isNotEmpty() }
        }

    override fun load(path: Path): SinglyLinkedList<T> =
        Files.newBufferedReader(path, StandardCharsets.UTF_8).use { reader ->
            val typeName = reader.readLine()
            if (typeName.isNullOrBlank()) {
                throw IOException("Файл пуст или не содержит имени типа: $path")
            }
            val proto = UserFactory.getBuilderByName(typeName.trim())
                ?: throw IOException("Неизвестный тип: \"${typeName.trim()}\"")

            val list = SinglyLinkedList<T>()
            while (true) {
                val line = reader.readLine() ?: break
                @Suppress("UNCHECKED_CAST")
                list.addToEnd(proto.parseValue(line) as T)
            }
            list
        }
}
