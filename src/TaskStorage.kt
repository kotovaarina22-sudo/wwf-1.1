import java.io.File

class TaskStorage(private val fileName: String = "tasks.txt") {

    fun load(): List<Task> {
        val file = File(fileName)
        if (!file.exists()) return emptyList()

        return file.readLines().mapNotNull { line ->
            try {
                val parts = line.split('|')
                if (parts.size != 8) return@mapNotNull null
                val id = parts[0]
                val title = parts[1]
                val desc = parts[2]
                val cat = parts[3]
                val prioStr = parts[4]
                val due = parts[5]
                val isCompStr = parts[6]
                val created = parts[7]
                Task(
                    id = id.toInt(),
                    title = title,
                    description = desc,
                    category = cat,
                    priority = Priority.valueOf(prioStr),
                    dueDate = due,
                    isCompleted = isCompStr.toBoolean(),
                    createdAt = created
                )
            } catch (e: Exception) {
                null
            }
        }
    }

    fun save(tasks: List<Task>) {
        val lines = tasks.map { task ->
            "${task.id}|${task.title}|${task.description}|${task.category}|${task.priority}|${task.dueDate}|${task.isCompleted}|${task.createdAt}"
        }
        File(fileName).writeText(lines.joinToString("\n"))
    }
}