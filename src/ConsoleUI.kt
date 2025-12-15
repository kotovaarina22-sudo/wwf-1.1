class ConsoleUI(private val service: TaskService) {

    fun showMainMenu() {
        println()
        println("=== TO-DO LIST ===")
        println("1. Показать все задачи")
        println("2. Добавить задачу")
        println("3. Найти задачу")
        println("4. Отметить как выполненную")
        println("5. Удалить задачу")
        println("6. Статистика")
        println("0. Выход")
        print("Выберите действие: ")
    }

    fun showAllTasks(tasks: List<Task>) {
        if (tasks.isEmpty()) {
            println("Нет задач.")
            return
        }
        val sorted = service.sortTasks(tasks)
        sorted.forEach { task ->
            val status = if (task.isCompleted) "[x]" else "[ ]"
            println("$status ${task.id}. ${task.title} | ${task.category} | ${task.priority} | до ${task.dueDate}")
            if (task.description.isNotBlank()) {
                println("    ${task.description}")
            }
        }
    }

    fun addTaskInteractive(tasks: MutableList<Task>): Task? {
        print("Введите название задачи: ")
        val title = readLine()?.trim() ?: ""
        if (title.isEmpty()) {
            println("Название не может быть пустым.")
            return null
        }
        print("Описание (можно оставить пустым): ")
        val description = readLine()?.trim() ?: ""
        print("Категория: ")
        val category = readLine()?.trim() ?: ""
        val priority = selectPriority()
        val dueDate = selectDueDate()
        return service.addTask(tasks, title, description, category, priority, dueDate)
    }

    fun selectPriority(): Priority {
        while (true) {
            println("Выберите приоритет:")
            println("1. Высокий")
            println("2. Средний")
            println("3. Низкий")
            print("Ваш выбор: ")
            when (readLine()?.trim()) {
                "1" -> return Priority.HIGH
                "2" -> return Priority.MEDIUM
                "3" -> return Priority.LOW
                else -> println("Некорректный выбор.")
            }
        }
    }

    fun selectDueDate(): String {
        while (true) {
            print("Срок выполнения (ГГГГ-ММ-ДД): ")
            val input = readLine()?.trim() ?: ""
            if (service.validateDate(input)) return input
            println("Неверный формат. Пример: 2025-12-20")
        }
    }

    fun findTaskInteractive(tasks: List<Task>) {
        println("Поиск по:")
        println("1. Названию")
        println("2. Категории")
        println("3. Приоритету")
        print("Ваш выбор: ")
        val results = when (readLine()?.trim()) {
            "1" -> {
                print("Часть названия: ")
                service.searchByTitle(tasks, readLine()?.trim() ?: "")
            }
            "2" -> {
                print("Категория: ")
                service.searchByCategory(tasks, readLine()?.trim() ?: "")
            }
            "3" -> {
                val p = selectPriority()
                service.searchByPriority(tasks, p)
            }
            else -> {
                println("Отмена.")
                return
            }
        }
        if (results.isEmpty()) {
            println("Ничего не найдено.")
        } else {
            println("Найдено ${results.size}:")
            results.forEach { t ->
                val s = if (t.isCompleted) "[x]" else "[ ]"
                println("$s ${t.id}. ${t.title} — ${t.category} — ${t.priority} — до ${t.dueDate}")
            }
        }
    }

    fun confirmDelete(task: Task): Boolean {
        print("Удалить задачу «${task.title}»? (y/n): ")
        return readLine()?.trim()?.lowercase() == "y"
    }

    fun showStatistics(tasks: List<Task>) {
        val stats = service.getStatistics(tasks)
        println()
        println("Статистика:")
        println("Всего: ${stats["total"]}")
        println("Выполнено: ${stats["completed"]}")
        println("В работе: ${stats["pending"]}")

        @Suppress("UNCHECKED_CAST")
        val byCat = stats["byCategory"] as Map<String, Int>
        if (byCat.isNotEmpty()) {
            println()
            println("По категориям:")
            byCat.toSortedMap().forEach { (cat, total) ->
                val comp = (stats["completedByCategory"] as Map<String, Int>)[cat] ?: 0
                println("  $cat: $total (выполнено: $comp)")
            }
        }

        @Suppress("UNCHECKED_CAST")
        val byPrio = stats["byPriority"] as Map<Priority, Int>
        if (byPrio.isNotEmpty()) {
            println()
            println("По приоритетам:")
            listOf(Priority.HIGH, Priority.MEDIUM, Priority.LOW).forEach { p ->
                val total = byPrio[p] ?: 0
                val comp = (stats["completedByPriority"] as Map<Priority, Int>)[p] ?: 0
                println("  $p: $total (выполнено: $comp)")
            }
        }
    }
}