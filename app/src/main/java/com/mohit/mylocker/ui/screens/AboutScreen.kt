package com.mohit.mylocker.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(navController: NavController) {
    val context = LocalContext.current

    Scaffold(
//        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
//                windowInsets = WindowInsets(0, 0, 0, 0),
                title = { Text("About", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Hero section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Text(
                        "MyLocker",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Your personal secure vault",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            "Version 1.0",
                            modifier = Modifier.padding(
                                horizontal = 16.dp, vertical = 6.dp
                            ),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Features section
                SectionTitle("Features")

                val features = listOf(
                    Triple(Icons.Filled.StickyNote2, "Notes",
                        "Rich notes with color themes, pin support, markdown formatting, and grid/list view"),
                    Triple(Icons.Filled.Link, "Links",
                        "Save and organise URLs with categories, quick copy, open in browser and share"),
                    Triple(Icons.Filled.Key, "Credentials",
                        "Securely store usernames and passwords with color coding, copy and visibility toggle"),
                    Triple(Icons.Filled.Person, "Profile",
                        "Short and long intro cards that you can copy and share for job applications"),
                    Triple(Icons.Filled.Fingerprint, "Biometric Lock",
                        "Fingerprint, face unlock or screen PIN protection with 5 minute background timeout"),
                    Triple(Icons.Filled.Lock, "Custom PIN",
                        "Set a 4-digit app-specific PIN as an alternative to biometric lock"),
                    Triple(Icons.Filled.Search, "Universal Search",
                        "Search across all notes, links and credentials from the home screen"),
                    Triple(Icons.Filled.PushPin, "Pin to Home",
                        "Pin important items from any category to the home screen for quick access"),
                    Triple(Icons.Filled.Palette, "Color Themes",
                        "Color code your notes and credentials with 12 colour options"),
                    Triple(Icons.Filled.GridView, "Grid & List View",
                        "Switch between grid and list layout in the notes screen"),
                    Triple(Icons.Filled.Undo, "Undo / Redo",
                        "Full undo and redo history in the note editor"),
                    Triple(Icons.Filled.WifiOff, "Fully Offline",
                        "All data stored locally on device — nothing is ever uploaded or shared"),
                )

                features.forEach { (icon, title, desc) ->
                    FeatureRow(icon = icon, title = title, description = desc)
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Tech stack section
                SectionTitle("Built With")

                val techStack = listOf(
                    "Jetpack Compose" to "Modern declarative Android UI",
                    "Hilt" to "Dependency injection",
                    "Room Database" to "Local SQLite storage",
                    "DataStore" to "Profile and settings persistence",
                    "Navigation Compose" to "In-app navigation",
                    "Biometric API" to "Fingerprint and screen lock",
                    "Kotlin Coroutines" to "Async and reactive data flow",
                    "MVVM + Clean Architecture" to "Scalable code structure",
                )

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(4.dp)) {
                        techStack.forEachIndexed { index, (tech, desc) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    tech,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    desc,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1.2f),
                                    textAlign = TextAlign.End
                                )
                            }
                            if (index < techStack.size - 1) {
                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Developer card
                SectionTitle("Developer")

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Avatar
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "M",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                            Column {
                                Text(
                                    "Mohit Kumar",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    "Android Developer",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                        .copy(alpha = 0.7f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            "Android & Flutter developer (1.5+ years) • " +
                                    "8+ apps shipped with Jetpack Compose, Kotlin Coroutines, " +
                                    "MVVM + offline-first architecture (Room, Retrofit). " +
                                    "Expert in scalable UIs, state management, and cross-platform delivery.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                            lineHeight = 19.sp,
                            fontWeight = FontWeight.Medium
                        )


                        Spacer(modifier = Modifier.height(16.dp))

                        // Developer links
                        val devLinks = listOf(
                            Triple(
                                Icons.Filled.Business,
                                "LinkedIn",
                                "https://linkedin.com/in/mohitkumar9639919215"
                            ),
                            Triple(
                                Icons.Filled.Code,
                                "GitHub",
                                "https://github.com/mohitkumar096"
                            ),
                            Triple(
                                Icons.Filled.Email,
                                "Email",
                                "mailto:mohitkumar96399@gmail.com"
                            ),
                        )

                        devLinks.forEach { (icon, label, url) ->
                            DeveloperLinkRow(
                                icon = icon,
                                label = label,
                                url = url,
                                onClick = { openUrl(context, url) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // App info section
                SectionTitle("App Info")

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(4.dp)) {
                        listOf(
                            "Version" to "1.0",
                            "Platform" to "Android",
                            "Min SDK" to "Android 7.0 (API 24)+",
                            "Data Storage" to "Local only, never uploaded",
                            "Internet" to "Not required",
                            "Permissions" to "Biometric only",
                        ).forEachIndexed { index, (key, value) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    key,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    value,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            if (index < 5) {
                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Privacy note
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Filled.PrivacyTip,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "Privacy First",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                "MyLocker never connects to the internet. " +
                                        "All your notes, links, credentials and profile data " +
                                        "are stored exclusively on your device using Room database. " +
                                        "No accounts, no sync, no tracking.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                                    .copy(alpha = 0.85f),
                                lineHeight = 19.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Footer
                Text(
                    "Made with ❤️ by Mohit Kumar\n© 2026 MyLocker",
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    lineHeight = 18.sp,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(vertical = 4.dp)
    )
}

@Composable
private fun FeatureRow(
    icon: ImageVector,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(
                description,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 17.sp
            )
        }
    }
}

@Composable
private fun DeveloperLinkRow(
    icon: ImageVector,
    label: String,
    url: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSecondaryContainer
        )
        Text(
            label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.weight(1f)
        )
        Icon(
            Icons.Filled.ChevronRight,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.5f)
        )
    }
}