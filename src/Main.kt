fun main() {
    val storage = TaskStorage()
    val service = TaskService()
    val ui = ConsoleUI(service)

    val tasks = storage.load().toMutableList()

    while (true) {
        ui.showMainMenu()
        when (val choice = readLine()?.trim()) {
            "1" -> ui.showAllTasks(tasks)
            "2" -> {
                val task = ui.addTaskInteractive(tasks)
                if (task != null) println("Задача добавлена: '${task.title}' (ID=${task.id})")
            }
            "3" -> ui.findTaskInteractive(tasks)
            "4" -> {
                print("ID задачи: ")
                val id = readLine()?.trim()?.toIntOrNull()
                if (id == null) {
                    println("Некорректный ID.")
                } else if (service.markAsCompleted(tasks, id)) {
                    println("Задача отмечена как выполненная.")
                } else {
                    println("Задача не найдена или уже выполнена.")
                }
            }
            "5" -> {
                print("ID задачи: ")
                val id = readLine()?.trim()?.toIntOrNull()
                if (id == null) {
                    println("Некорректный ID.")
                } else {
                    val task = service.findById(tasks, id)
                    if (task == null) {
                        println("Задача не найдена.")
                    } else if (ui.confirmDelete(task)) {
                        service.deleteTask(tasks, id)
                        println("Удалено.")
                    } else {
                        println("Удаление отменено.")
                    }
                }
            }
            "6" -> ui.showStatistics(tasks)
            "0" -> {
                storage.save(tasks)
                println("Данные сохранены. До свидания!")
                break
            }
            else -> println("Неизвестная команда.")
        }
    }
}