package com.mohit.mylocker.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Notes : Screen("notes")
    object Links : Screen("links")
    object Credentials : Screen("credentials")
    object Profile : Screen("profile")
    object Settings : Screen("settings")
    object About : Screen("about")
    object NoteEditor : Screen("note_editor/{noteId}") {
        fun createRoute(noteId: Int = -1) = "note_editor/$noteId"
    }
    object IntroEditor : Screen("intro_editor/{type}") {
        fun createRoute(type: String) = "intro_editor/$type"
    }
    object LinkEditor : Screen("link_editor/{linkId}") {
        fun createRoute(linkId: Int = -1) = "link_editor/$linkId"
    }
    object CredentialEditor : Screen("credential_editor/{credentialId}") {
        fun createRoute(credentialId: Int = -1) = "credential_editor/$credentialId"
    }
}