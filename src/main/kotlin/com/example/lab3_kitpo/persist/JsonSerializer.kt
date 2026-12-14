package com.example.lab3_kitpo.persist

import com.example.lab3_kitpo.list.SinglyLinkedList
import com.example.lab3_kitpo.types.UserFactory
import com.example.lab3_kitpo.types.UserType
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path

/**
 * JSON-сериализация/десериализация структуры данных.
 *
 * Формат файла (pretty-printed JSON):
 * ```json
 * {
 *   "typeName": "IntegerBitSet",
 *   "elements": ["{1, 5, 10}", "{3, 7}"]
 * }
 * ```
 *
 * Элементы хранятся как результат `toString()`, что не привязывает
 * формат к внутреннему устройству конкретного типа: при загрузке
 * они восстанавливаются через `parseValue()`.
 */
class JsonSerializer<T : Any> : Serializer<T> {

    private companion object {
        const val KEY_TYPE = "typeName"
        const val KEY_ELEMENTS = "elements"
    }

    override fun save(typePrototype: UserType<*>, list: SinglyLinkedList<T>, path: Path) {
        val root = JSONObject()
        root.put(KEY_TYPE, typePrototype.typeName())

        val elements = JSONArray()
        list.forEach { elements.put(it.toString()) }
        root.put(KEY_ELEMENTS, elements)

        Files.writeString(path, root.toString(2), StandardCharsets.UTF_8)
    }

    override fun peekTypeName(path: Path): String? {
        val root = JSONObject(Files.readString(path, StandardCharsets.UTF_8))
        return root.optString(KEY_TYPE, "").takeIf { it.isNotEmpty() }
    }

    override fun load(path: Path): SinglyLinkedList<T> {
        val root = JSONObject(Files.readString(path, StandardCharsets.UTF_8))

        val typeName = root.getString(KEY_TYPE)
        val proto = UserFactory.getBuilderByName(typeName)
            ?: throw IOException("Неизвестный тип: \"$typeName\"")

        val elements = root.getJSONArray(KEY_ELEMENTS)
        val list = SinglyLinkedList<T>()
        for (i in 0 until elements.length()) {
            @Suppress("UNCHECKED_CAST")
            list.addToEnd(proto.parseValue(elements.getString(i)) as T)
        }
        return list
    }
}
