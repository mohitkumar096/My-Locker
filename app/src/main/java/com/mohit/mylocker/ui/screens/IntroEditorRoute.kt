package com.mohit.mylocker.ui.screens

import androidx.compose.runtime.produceState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.mohit.mylocker.ui.viewmodel.ProfileViewModel

@Composable
fun IntroEditorRoute(
    type: String,
    onBack: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val saved by produceState<String?>(null, type) { value = viewModel.loadIntro(type) }
    val initial = saved ?: return

    IntroEditorScreen(
        title = if (type == "short") "Short Intro" else "Long Intro",
        initialText = initial,
        hint = if (type == "short")
            "A brief intro about yourself (1-2 sentences)"
        else
            "Write a detailed introduction about yourself, your skills, experience and what you are looking for...",
        onBack = onBack,
        onSave = { text ->
            if (type == "short") viewModel.saveShortIntro(text)
            else viewModel.saveLongIntro(text)
        }
    )
}