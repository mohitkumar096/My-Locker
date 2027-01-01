package com.mohit.mylocker.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Intro suggestions based on common developer profiles
val INTRO_SUGGESTIONS = listOf(
    "Hi, I'm a Mobile Developer with experience in Kotlin and Jetpack Compose. I love building clean, scalable apps.",
    "Hi, I'm a Full Stack Developer skilled in Android and backend development. Open to exciting opportunities.",
    "Hi, I'm a Software Engineer passionate about clean code and great user experiences. Let's connect!",
    "Hi, I'm an Android Developer with hands-on experience in MVVM, Hilt, and Room. Always learning.",
    "Hi, I'm a Flutter & Android Developer who enjoys crafting beautiful mobile experiences."
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    onComplete: (name: String, email: String, intro: String) -> Unit
) {
    var currentStep by remember { mutableStateOf(0) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var intro by remember { mutableStateOf("") }

    // Step 0 = Name + Email, Step 1 = Intro
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        // App icon placeholder
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(20.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Person,
                contentDescription = null,
                modifier = Modifier.size(44.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = if (currentStep == 0) "Welcome to MyLocker" else "Your Short Intro",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (currentStep == 0)
                "Let's set up your profile first"
            else
                "Write a short intro about yourself.\nThis will be shown on your profile.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Step indicator
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 32.dp)
        ) {
            repeat(2) { index ->
                Box(
                    modifier = Modifier
                        .height(4.dp)
                        .width(if (currentStep == index) 32.dp else 16.dp)
                        .background(
                            color = if (currentStep == index)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(2.dp)
                        )
                )
            }
        }

        // Step 0 — Name + Email
        AnimatedVisibility(
            visible = currentStep == 0,
            enter = fadeIn() + slideInHorizontally(),
            exit = fadeOut() + slideOutHorizontally()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    placeholder = { Text("e.g. Mohit Kumar") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    placeholder = { Text("e.g. mohit@gmail.com") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        // Step 1 — Intro with suggestions
        AnimatedVisibility(
            visible = currentStep == 1,
            enter = fadeIn() + slideInHorizontally { it },
            exit = fadeOut() + slideOutHorizontally { -it }
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = intro,
                    onValueChange = { intro = it },
                    label = { Text("Short Intro") },
                    placeholder = { Text("Write something about yourself...") },
                    minLines = 4,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Text(
                    text = "Suggestions — tap to use",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    INTRO_SUGGESTIONS.forEach { suggestion ->
                        SuggestionChip(suggestion = suggestion) {
                            intro = suggestion
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Next / Finish button
        Button(
            onClick = {
                if (currentStep == 0) {
                    currentStep = 1
                } else {
                    onComplete(name, email, intro)
                }
            },
            enabled = if (currentStep == 0)
                name.isNotBlank() && email.isNotBlank()
            else
                intro.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = if (currentStep == 0) "Continue" else "Get Started",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        // Back button on step 1
        if (currentStep == 1) {
            Spacer(modifier = Modifier.height(12.dp))
            TextButton(onClick = { currentStep = 0 }) {
                Text("Back")
            }
        }
    }
}

@Composable
fun SuggestionChip(
    suggestion: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Text(
            text = suggestion,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 18.sp
        )
    }
}