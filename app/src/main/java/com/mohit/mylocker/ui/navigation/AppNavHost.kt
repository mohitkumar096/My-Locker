package com.mohit.mylocker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.mohit.mylocker.ui.screens.AboutScreen
import com.mohit.mylocker.ui.screens.CredentialEditorScreen
import com.mohit.mylocker.ui.screens.CredentialsScreen
import com.mohit.mylocker.ui.screens.HomeScreen
import com.mohit.mylocker.ui.screens.IntroEditorRoute
import com.mohit.mylocker.ui.screens.LinkEditorScreen
import com.mohit.mylocker.ui.screens.LinksScreen
import com.mohit.mylocker.ui.screens.NoteEditorScreen
import com.mohit.mylocker.ui.screens.NotesScreen
import com.mohit.mylocker.ui.screens.ProfileScreen
import com.mohit.mylocker.ui.screens.SettingsScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    onOpenDrawer: () -> Unit = {}
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                navController,
                onOpenDrawer = onOpenDrawer
            )
        }
        composable(Screen.Notes.route) { NotesScreen(navController) }
        composable(Screen.Links.route) { LinksScreen(navController) }
        composable(Screen.Credentials.route) { CredentialsScreen(navController) }
        composable(Screen.Profile.route) { ProfileScreen(navController) }
        composable(Screen.Settings.route) { SettingsScreen(navController) }
        composable(Screen.About.route) {
            AboutScreen(navController)
        }
        composable(
            route = Screen.NoteEditor.route,
            arguments = listOf(navArgument("noteId") {
                type = NavType.IntType; defaultValue = -1
            })
        ) { backStackEntry ->
            NoteEditorScreen(
                noteId = backStackEntry.arguments?.getInt("noteId") ?: -1,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.IntroEditor.route,
            arguments = listOf(navArgument("type") {
                type = NavType.StringType; defaultValue = "short"
            })
        ) { backStackEntry ->
            IntroEditorRoute(
                type = backStackEntry.arguments?.getString("type") ?: "short",
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.LinkEditor.route,
            arguments = listOf(navArgument("linkId") {
                type = NavType.IntType; defaultValue = -1
            })
        ) { backStackEntry ->
            LinkEditorScreen(
                linkId = backStackEntry.arguments?.getInt("linkId") ?: -1,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.CredentialEditor.route,
            arguments = listOf(navArgument("credentialId") {
                type = NavType.IntType; defaultValue = -1
            })
        ) { backStackEntry ->
            CredentialEditorScreen(
                credentialId = backStackEntry.arguments?.getInt("credentialId") ?: -1,
                onBack = { navController.popBackStack() }
            )
        }

    }
}