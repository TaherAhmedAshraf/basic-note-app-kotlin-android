package one.taher.note.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import one.taher.note.screens.HomeScreen
import one.taher.note.screens.NoteScreen
import one.taher.note.ui.theme.PurpleGrey40

@Composable
fun AppNavigation(onSignOut: () -> Unit) {
    val systemUiController = rememberSystemUiController()

    val useDarkIcons = false // true = dark icons, false = light icons

    SideEffect {
        systemUiController.setStatusBarColor(
            color = PurpleGrey40,
            darkIcons = useDarkIcons
        )
    }

    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {

        composable(Screen.Home.route) {
            HomeScreen(
                onNoteClick = { noteId ->
                    navController.navigate(Screen.Note.createRoute(noteId))
                },
                onCreateNote = {navController.navigate("note")},
                onSignOut=onSignOut
            )
        }

        composable("note") {
            NoteScreen(
                noteId = null,
                onBackClick = { navController.popBackStack() },
//                onSaveClick = {
//                    navController.popBackStack()
//                }
            )
        }

        composable(
            route = Screen.Note.route,
            arguments = listOf(
                navArgument("noteId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->

            val noteId = backStackEntry.arguments?.getString("noteId")

            NoteScreen(
                noteId = noteId,
                onBackClick = { navController.popBackStack() },
//                onSaveClick = {
//                    navController.popBackStack()
//                }
            )
        }
    }
}