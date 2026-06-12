package one.taher.note.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Note : Screen("note/{noteId}") {
        fun createRoute(noteId: String) = "note/$noteId"
    }
}