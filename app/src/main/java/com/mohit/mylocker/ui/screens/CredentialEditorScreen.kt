package com.mohit.mylocker.ui.screens

import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mohit.mylocker.domain.model.Credential
import com.mohit.mylocker.ui.components.ConfirmDeleteDialog
import com.mohit.mylocker.ui.viewmodel.CredentialViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CredentialEditorScreen(
    credentialId: Int = -1,
    onBack: () -> Unit,
    viewModel: CredentialViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val credentials by viewModel.credentials.collectAsState()
    val existingCredential = remember(credentialId, credentials) {
        if (credentialId != -1) credentials.find { it.id == credentialId } else null
    }

    var label by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var isPinned by remember { mutableStateOf(false) }
    var selectedColor by remember { mutableStateOf("#FFFFFF") }
    var showPassword by remember { mutableStateOf(false) }
    var isLoaded by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(existingCredential) {
        if (existingCredential != null && !isLoaded) {
            label = existingCredential.label
            username = existingCredential.username
            password = existingCredential.password
            isPinned = existingCredential.isPinned
            selectedColor = existingCredential.colorHex
            isLoaded = true
        } else if (credentialId == -1) {
            isLoaded = true
        }
    }

    fun saveAndExit() {
        if (label.isNotBlank() || username.isNotBlank() || password.isNotBlank()) {
            if (existingCredential != null) {
                viewModel.updateCredential(
                    existingCredential.copy(
                        label = label.ifBlank { "Untitled" }, username = username,
                        password = password, isPinned = isPinned,
                        colorHex = selectedColor
                    )
                )
            } else {
                viewModel.insertCredential(label.ifBlank { "Untitled" }, username, password, selectedColor, isPinned)
            }
        }
        onBack()
    }

    BackHandler { saveAndExit() }

    if (showDeleteDialog && existingCredential != null) {
        ConfirmDeleteDialog(
            message = "Delete \"${existingCredential.label}\"?",
            onConfirm = {
                viewModel.deleteCredential(existingCredential)
                showDeleteDialog = false
                onBack()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    val isDefault = selectedColor == "#FFFFFF" || selectedColor.isBlank()
    val bgColor = if (isDefault) MaterialTheme.colorScheme.background
    else try { Color(android.graphics.Color.parseColor(selectedColor)) }
    catch (e: Exception) { MaterialTheme.colorScheme.background }
    val textColor = if (isDefault) MaterialTheme.colorScheme.onBackground
    else Color.Black.copy(alpha = 0.87f)

    Scaffold(
//        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
//                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    Text(
                        if (credentialId == -1) "New Credential" else "Edit Credential",
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { saveAndExit() }) {
                        Icon(Icons.Filled.ArrowBack, "Back", tint = textColor)
                    }
                },
                actions = {
                    IconButton(onClick = { isPinned = !isPinned }) {
                        Icon(
                            Icons.Filled.PushPin, "Pin",
                            tint = if (isPinned) MaterialTheme.colorScheme.primary
                            else textColor.copy(alpha = 0.5f)
                        )
                    }
                    IconButton(onClick = { copyText(context, username) }) {
                        Icon(Icons.Filled.PersonOutline, "Copy username", tint = textColor)
                    }
                    IconButton(onClick = { copyText(context, password) }) {
                        Icon(Icons.Filled.ContentCopy, "Copy password", tint = textColor)
                    }
                    if (existingCredential != null) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                Icons.Filled.Delete, "Delete",
                                tint = Color.Red.copy(alpha = 0.8f)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bgColor)
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bgColor)
                    .navigationBarsPadding()
.imePadding()
            ) {
                HorizontalDivider(thickness = 0.5.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Color",
                        fontSize = 12.sp,
                        color = if (isDefault)
                            MaterialTheme.colorScheme.onSurfaceVariant
                        else Color.Black.copy(alpha = 0.5f),
                        modifier = Modifier.padding(end = 10.dp)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CREDENTIAL_COLORS) { (hex, _) ->
                            val color = try {
                                Color(android.graphics.Color.parseColor(hex))
                            } catch (e: Exception) { Color.White }
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (hex == "#FFFFFF")
                                            MaterialTheme.colorScheme.surfaceVariant
                                        else color
                                    )
                                    .border(
                                        width = if (selectedColor == hex) 2.dp else 0.8.dp,
                                        color = if (selectedColor == hex)
                                            MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outline
                                            .copy(alpha = 0.3f),
                                        shape = CircleShape
                                    )
                                    .clickable { selectedColor = hex },
                                contentAlignment = Alignment.Center
                            ) {
                                if (selectedColor == hex) {
                                    Icon(
                                        Icons.Filled.Check, null,
                                        modifier = Modifier.size(14.dp),
                                        tint = if (hex == "#FFFFFF")
                                            MaterialTheme.colorScheme.onSurface
                                        else Color.Black.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor)
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Label
            EditorField(
                value = label,
                onValueChange = { label = it },
                hint = "Label (e.g. Gmail, GitHub)",
                textStyle = TextStyle(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            )

            HorizontalDivider(thickness = 0.5.dp)

            // Username row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.Person, null,
                    tint = textColor.copy(alpha = 0.5f),
                    modifier = Modifier
                        .size(20.dp)
                        .padding(end = 0.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                EditorField(
                    value = username,
                    onValueChange = { username = it },
                    hint = "Username / Email",
                    textStyle = TextStyle(
                        fontSize = 16.sp,
                        color = textColor
                    )
                )
            }

            HorizontalDivider(thickness = 0.5.dp)

            // Password row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Lock, null,
                        tint = textColor.copy(alpha = 0.5f),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    androidx.compose.material3.OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = if (showPassword)
                            VisualTransformation.None
                        else
                            PasswordVisualTransformation(),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor
                        )
                    )
                }
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        imageVector = if (showPassword)
                            Icons.Filled.VisibilityOff
                        else Icons.Filled.Visibility,
                        contentDescription = null,
                        tint = textColor.copy(alpha = 0.6f)
                    )
                }
            }

            HorizontalDivider(thickness = 0.5.dp)

            // Password strength indicator
            if (password.isNotBlank()) {
                val strength = getPasswordStrength(password)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Strength:",
                        fontSize = 12.sp,
                        color = textColor.copy(alpha = 0.5f)
                    )
                    repeat(4) { i ->
                        Box(
                            modifier = Modifier
                                .height(4.dp)
                                .width(32.dp)
                                .clip(CircleShape)
                                .background(
                                    if (i < strength.level)
                                        strength.color
                                    else
                                        MaterialTheme.colorScheme.surfaceVariant
                                )
                        )
                    }
                    Text(
                        strength.label,
                        fontSize = 12.sp,
                        color = strength.color
                    )
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

data class PasswordStrength(val level: Int, val label: String, val color: Color)

fun getPasswordStrength(password: String): PasswordStrength {
    var score = 0
    if (password.length >= 8) score++
    if (password.any { it.isUpperCase() }) score++
    if (password.any { it.isDigit() }) score++
    if (password.any { !it.isLetterOrDigit() }) score++
    return when (score) {
        0, 1 -> PasswordStrength(1, "Weak", Color(0xFFE53935))
        2 -> PasswordStrength(2, "Fair", Color(0xFFFF9800))
        3 -> PasswordStrength(3, "Good", Color(0xFF43A047))
        else -> PasswordStrength(4, "Strong", Color(0xFF1B5E20))
    }
}