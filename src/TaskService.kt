import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

class TaskService {

    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    fun addTask(
        tasks: MutableList<Task>,
        title: String,
        description: String,
        category: String,
        priority: Priority,
        dueDate: String
    ): Task? {
        if (title.isBlank()) return null
        val id = (tasks.maxOfOrNull { it.id } ?: 0) + 1
        val createdAt = LocalDate.now().format(formatter)
        val task = Task(id, title.trim(), description.trim(), category.trim(), priority, dueDate, false, createdAt)
        tasks += task
        return task
    }

    fun findById(tasks: List<Task>, id: Int): Task? =
        tasks.find { it.id == id }

    fun markAsCompleted(tasks: MutableList<Task>, id: Int): Boolean {
        val task = findById(tasks, id) ?: return false
        if (task.isCompleted) return false
        val updated = task.copy(isCompleted = true)
        tasks.remove(task)
        tasks += updated
        return true
    }

    fun deleteTask(tasks: MutableList<Task>, id: Int): Boolean =
        tasks.removeIf { it.id == id }

    fun searchByTitle(tasks: List<Task>, query: String): List<Task> =
        tasks.filter { it.title.contains(query, ignoreCase = true) }

    fun searchByCategory(tasks: List<Task>, category: String): List<Task> =
        tasks.filter { it.category.equals(category, ignoreCase = true) }

    fun searchByPriority(tasks: List<Task>, priority: Priority): List<Task> =
        tasks.filter { it.priority == priority }

    fun getStatistics(tasks: List<Task>): Map<String, Any> {
        val total = tasks.size
        val completed = tasks.count { it.isCompleted }
        val pending = total - completed
        val byCategory = tasks.groupingBy { it.category }.eachCount()
        val completedByCategory = tasks.filter { it.isCompleted }.groupingBy { it.category }.eachCount()
        val byPriority = tasks.groupingBy { it.priority }.eachCount()
        val completedByPriority = tasks.filter { it.isCompleted }.groupingBy { it.priority }.eachCount()
        return mapOf(
            "total" to total,
            "completed" to completed,
            "pending" to pending,
            "byCategory" to byCategory,
            "completedByCategory" to completedByCategory,
            "byPriority" to byPriority,
            "completedByPriority" to completedByPriority
        )
    }

    fun validateDate(dateStr: String): Boolean {
        return try {
            LocalDate.parse(dateStr, formatter)
            true
        } catch (e: DateTimeParseException) {
            false
        }
    }

    fun sortTasks(tasks: List<Task>): List<Task> {
        return tasks.sortedWith(compareBy(
            { !it.isCompleted },
            { it.priority.ordinal },
            { LocalDate.parse(it.dueDate, formatter) }
        ))
    }
}