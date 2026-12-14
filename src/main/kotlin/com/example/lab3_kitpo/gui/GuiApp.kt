package com.example.lab3_kitpo.gui

import com.example.lab3_kitpo.list.SinglyLinkedList
import com.example.lab3_kitpo.persist.JsonSerializer
import com.example.lab3_kitpo.persist.Serializer
import com.example.lab3_kitpo.persist.TextSerializer
import com.example.lab3_kitpo.types.Comparator
import com.example.lab3_kitpo.types.UserFactory
import com.example.lab3_kitpo.types.UserType
import javafx.application.Application
import javafx.collections.FXCollections
import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.Scene
import javafx.scene.control.Button
import javafx.scene.control.ComboBox
import javafx.scene.control.Label
import javafx.scene.control.ListView
import javafx.scene.control.TextField
import javafx.scene.control.ToggleButton
import javafx.scene.layout.HBox
import javafx.scene.layout.Priority
import javafx.scene.layout.VBox
import javafx.stage.FileChooser
import javafx.stage.Stage

/**
 * GUI на JavaFX (программная разметка, без FXML).
 *
 * Окно повторяет структуру `hello-view.fxml` из lab1:
 *
 *   Строка 1: тип (ComboBox) + значение + «В конец» + «Найти»
 *   Строка 2: индекс + «Вставить» + «Получить» + «Удалить»
 *   Строка 3: «Сортировать» + формат TXT/JSON + «Сохранить» + «Загрузить» + «Очистить»
 *   ListView — содержимое списка
 *   Label    — строка состояния
 *
 * Вьюшка не знает о конкретных ТД: работает через `UserType<*>` и `Serializer<Any>`.
 */
class GuiApp : Application() {

    // ==================== Состояние ====================

    private var currentList = SinglyLinkedList<Any>()
    private var currentPrototype: UserType<*>? = null
    private var skipClearOnTypeChange = false
    private var serializer: Serializer<Any> = TextSerializer()
    private var fileExtension = ".txt"

    private lateinit var primaryStage: Stage

    // ==================== Контролы ====================

    private val typeSelector = ComboBox<String>()
    private val valueField = TextField()
    private val indexField = TextField()
    private val formatButton = ToggleButton("Формат: TXT")
    private val listView = ListView<String>()
    private val statusLabel = Label("Выберите тип данных и начните работу")

    // ==================== Запуск ====================

    override fun start(stage: Stage) {
        primaryStage = stage

        valueField.promptText = "{1, 5, 10} или текст"
        indexField.promptText = "0"
        indexField.prefWidth = 70.0
        typeSelector.prefWidth = 140.0

        val typeNames = UserFactory.getTypeNameList()
        typeSelector.items = FXCollections.observableArrayList(typeNames)
        if (typeNames.isNotEmpty()) {
            typeSelector.value = typeNames.first()
            onTypeChanged()
        }

        typeSelector.setOnAction { onTypeChanged() }
        formatButton.setOnAction { onToggleFormat() }

        stage.title = "lab3_kitpo — Односвязный список"
        stage.scene = Scene(buildLayout(), 780.0, 560.0)
        stage.show()
    }

    // ==================== Разметка ====================

    private fun buildLayout(): VBox {
        val row1 = HBox(
            10.0,
            Label("Тип:"), typeSelector,
            Label("Значение:"), valueField,
            button("В конец", ::onAddEnd, default = true),
            button("Найти", ::onFind)
        ).apply { alignment = Pos.CENTER_LEFT }
        HBox.setHgrow(valueField, Priority.ALWAYS)

        val row2 = HBox(
            10.0,
            Label("Индекс:"), indexField,
            button("Вставить", ::onInsert),
            button("Получить", ::onGet),
            button("Удалить", ::onRemove)
        ).apply { alignment = Pos.CENTER_LEFT }

        val row3 = HBox(
            10.0,
            button("Сортировать", ::onSort),
            formatButton,
            button("Сохранить", ::onSave),
            button("Загрузить", ::onLoad),
            button("Очистить", ::onClear)
        ).apply { alignment = Pos.CENTER_LEFT }

        VBox.setVgrow(listView, Priority.ALWAYS)

        return VBox(10.0, row1, row2, row3, listView, statusLabel).apply {
            padding = Insets(15.0)
        }
    }

    /** Кнопка с действием-ссылкой на метод. */
    private fun button(text: String, action: () -> Unit, default: Boolean = false): Button =
        Button(text).apply {
            setOnAction { action() }
            isDefaultButton = default
        }

    // ==================== Обработчики: тип и элементы ====================

    private fun onTypeChanged() {
        val name = typeSelector.value ?: return
        val proto = UserFactory.getBuilderByName(name) ?: return
        currentPrototype = proto

        if (!skipClearOnTypeChange) {
            currentList = SinglyLinkedList()
        }
        updateValuePrompt()
        updateListView()
        status("Тип: $name.  Элементов: ${currentList.size}")
    }

    private fun onAddEnd() {
        val proto = checkPrototype() ?: return
        try {
            val item = proto.parseValue(valueField.text)
            currentList.addToEnd(item)
            updateListView()
            status("Добавлено в конец: $item")
            valueField.clear()
        } catch (e: Exception) {
            status("Ошибка ввода: ${e.message}")
        }
    }

    private fun onInsert() {
        val proto = checkPrototype() ?: return
        try {
            val index = parseIndex()
            val item = proto.parseValue(valueField.text)
            currentList.insert(index, item)
            updateListView()
            status("Вставлено [$index]: $item")
            valueField.clear()
        } catch (e: NumberFormatException) {
            status("Ошибка: индекс — целое число")
        } catch (e: Exception) {
            status("Ошибка: ${e.message}")
        }
    }

    private fun onGet() {
        checkPrototype() ?: return
        try {
            val index = parseIndex()
            val item = currentList.get(index)
            status("Элемент [$index] = $item")
            listView.selectionModel.select(index)
        } catch (e: NumberFormatException) {
            status("Ошибка: индекс — целое число")
        } catch (e: Exception) {
            status("Ошибка: ${e.message}")
        }
    }

    private fun onRemove() {
        checkPrototype() ?: return
        try {
            val index = parseIndex()
            val removed = currentList.remove(index)
            updateListView()
            status("Удалён [$index]: $removed")
        } catch (e: NumberFormatException) {
            status("Ошибка: индекс — целое число")
        } catch (e: Exception) {
            status("Ошибка: ${e.message}")
        }
    }

    // ==================== Обработчики: сортировка, поиск, файлы ====================

    @Suppress("UNCHECKED_CAST")
    private fun onSort() {
        val proto = checkPrototype() ?: return
        try {
            val comp = proto.getTypeComparator() as Comparator<Any>
            currentList.sort(comp)
            updateListView()
            status("Список отсортирован (in-place merge sort)")
        } catch (e: Exception) {
            status("Ошибка сортировки: ${e.message}")
        }
    }

    private fun onFind() {
        checkPrototype() ?: return
        try {
            val search = valueField.text
            val found = currentList.firstThat { it.toString().contains(search) }
            if (found != null) {
                status("Найдено: $found")
                val idx = currentList.toList().indexOf(found)
                if (idx >= 0) listView.selectionModel.select(idx)
            } else {
                status("Не найдено: \"$search\"")
            }
        } catch (e: Exception) {
            status("Ошибка поиска: ${e.message}")
        }
    }

    private fun onToggleFormat() {
        if (formatButton.isSelected) {
            serializer = JsonSerializer()
            fileExtension = ".json"
            formatButton.text = "Формат: JSON"
            status("Формат сериализации: JSON")
        } else {
            serializer = TextSerializer()
            fileExtension = ".txt"
            formatButton.text = "Формат: TXT"
            status("Формат сериализации: TXT")
        }
    }

    private fun onSave() {
        val proto = checkPrototype() ?: return
        try {
            val chooser = FileChooser().apply {
                title = "Сохранить список"
                extensionFilters.add(extensionFilter(fileExtension))
                initialFileName = "list_${proto.typeName()}$fileExtension"
            }
            val file = chooser.showSaveDialog(primaryStage) ?: return
            serializer.save(proto, currentList, file.toPath())
            status("Сохранено: ${file.name}")
        } catch (e: Exception) {
            status("Ошибка сохранения: ${e.message}")
        }
    }

    private fun onLoad() {
        checkPrototype() ?: return
        try {
            val chooser = FileChooser().apply {
                title = "Загрузить список"
                extensionFilters.add(extensionFilter(fileExtension))
            }
            val file = chooser.showOpenDialog(primaryStage) ?: return
            val path = file.toPath()

            // Формат загрузчика — по расширению файла
            val isJson = path.toString().lowercase().endsWith(".json")
            val loader: Serializer<Any> = if (isJson) JsonSerializer() else TextSerializer()

            // Авто-переключение типа, если в файле другой ТД
            val fileTypeName = loader.peekTypeName(path)
            if (fileTypeName != null && fileTypeName != currentPrototype?.typeName()) {
                skipClearOnTypeChange = true
                typeSelector.value = fileTypeName
                skipClearOnTypeChange = false
            }

            currentList = loader.load(path)

            // Синхронизировать переключатель формата с загруженным файлом
            serializer = if (isJson) JsonSerializer() else TextSerializer()
            fileExtension = if (isJson) ".json" else ".txt"
            formatButton.isSelected = isJson
            formatButton.text = if (isJson) "Формат: JSON" else "Формат: TXT"

            updateListView()
            status("Загружено ${currentList.size} элементов из ${file.name}")
        } catch (e: Exception) {
            status("Ошибка загрузки: ${e.message}")
        }
    }

    private fun onClear() {
        currentList = SinglyLinkedList()
        updateListView()
        status("Список очищен")
    }

    // ==================== Служебные ====================

    /** Проверяет, выбран ли тип; иначе пишет подсказку в статус. */
    private fun checkPrototype(): UserType<*>? {
        val proto = currentPrototype
        if (proto == null) status("Сначала выберите тип данных")
        return proto
    }

    private fun parseIndex(): Int = indexField.text.trim().toInt()

    private fun updateListView() {
        listView.items = FXCollections.observableArrayList(currentList.toList().map { it.toString() })
    }

    private fun updateValuePrompt() {
        val proto = currentPrototype ?: return
        valueField.promptText = when (proto.typeName()) {
            "IntegerBitSet" -> "{1, 5, 10} или 1 5 10"
            "String" -> "Введите текст"
            else -> "Значение"
        }
    }

    private fun extensionFilter(ext: String): FileChooser.ExtensionFilter =
        if (ext == ".json") FileChooser.ExtensionFilter("JSON files (*.json)", "*.json")
        else FileChooser.ExtensionFilter("Text files (*.txt)", "*.txt")

    private fun status(message: String) {
        statusLabel.text = message
    }
}

/** Точка входа GUI: запускает JavaFX-приложение. */
fun main() {
    Application.launch(GuiApp::class.java)
}


