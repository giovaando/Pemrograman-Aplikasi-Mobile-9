package com.example.myprofile.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.myprofile.screens.*
import com.example.myprofile.viewmodel.AIViewModel
import com.example.myprofile.viewmodel.NoteViewModel
import com.example.myprofile.viewmodel.ProfileViewModel
import com.example.myprofile.viewmodel.SettingsViewModel
import org.koin.compose.viewmodel.koinViewModel

/**
 * Main navigation host.
 * ViewModels disediakan oleh Koin — tidak perlu wiring manual.
 */
@Composable
fun AppNavigation(
    navController: NavHostController,
    modifier:      Modifier = Modifier
) {
    val noteViewModel:     NoteViewModel     = koinViewModel()
    val settingsViewModel: SettingsViewModel = koinViewModel()
    val profileViewModel:  ProfileViewModel  = koinViewModel()
    val aiViewModel:       AIViewModel       = koinViewModel()   // ← BARU

    NavHost(
        navController    = navController,
        startDestination = Screen.Notes.route,
        modifier         = modifier
    ) {
        composable(Screen.Notes.route) {
            NotesScreen(
                viewModel   = noteViewModel,
                onNoteClick = { id -> navController.navigate(Screen.NoteDetail.createRoute(id)) },
                onAddClick  = { navController.navigate(Screen.AddNote.route) }
            )
        }
        composable(Screen.Favorites.route) {
            FavoritesScreen(
                viewModel   = noteViewModel,
                onNoteClick = { id -> navController.navigate(Screen.NoteDetail.createRoute(id)) }
            )
        }
        // ── AI Chat ────────────────────────────────────────────────────────
        composable(Screen.AIChat.route) {
            AIChatScreen(
                viewModel = aiViewModel,
                onBack    = { navController.popBackStack() }
            )
        }
        composable(Screen.Profile.route) {
            ProfileScreen(viewModel = profileViewModel)
        }
        composable(Screen.Settings.route) {
            SettingsScreen(viewModel = settingsViewModel)
        }
        composable(
            route     = Screen.NoteDetail.route,
            arguments = listOf(navArgument("noteId") { type = NavType.LongType })
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getLong("noteId") ?: return@composable
            NoteDetailScreen(
                noteId      = noteId,
                viewModel   = noteViewModel,
                aiViewModel = aiViewModel,            // ← BARU
                onBack      = { navController.popBackStack() },
                onEdit      = { id -> navController.navigate(Screen.EditNote.createRoute(id)) }
            )
        }
        composable(Screen.AddNote.route) {
            AddNoteScreen(viewModel = noteViewModel, onBack = { navController.popBackStack() })
        }
        composable(
            route     = Screen.EditNote.route,
            arguments = listOf(navArgument("noteId") { type = NavType.LongType })
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getLong("noteId") ?: return@composable
            EditNoteScreen(
                noteId      = noteId,
                viewModel   = noteViewModel,
                aiViewModel = aiViewModel,            // ← BARU
                onBack      = { navController.popBackStack() }
            )
        }
    }
}
