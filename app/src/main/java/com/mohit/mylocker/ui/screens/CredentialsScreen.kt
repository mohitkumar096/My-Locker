package com.mohit.mylocker.ui.screens

import androidx.compose.runtime.saveable.rememberSaveable
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.mohit.mylocker.domain.model.Credential
import com.mohit.mylocker.ui.components.ConfirmDeleteDialog
import com.mohit.mylocker.ui.navigation.Screen
import com.mohit.mylocker.ui.viewmodel.CredentialViewModel

// Credential color palette
val CREDENTIAL_COLORS = listOf(
    "#FFFFFF" to "Default",
    "#FAAFA8" to "Red",
    "#FFF8B8" to "Yellow",
    "#E2F6D3" to "Green",
    "#D4E4ED" to "Blue",
    "#D3BFDB" to "Purple",
    "#F6E2DD" to "Pink",
    "#EFEFF1" to "Gray"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CredentialsScreen(
    navController: NavController,
    viewModel: CredentialViewModel = hiltViewModel()
) {
    val credentials by viewModel.credentials.collectAsState()
    val visiblePasswords by viewModel.visiblePasswords.collectAsState()
    val context = LocalContext.current

    var showDialog by remember { mutableStateOf(false) }
    var editingCredential by remember { mutableStateOf<Credential?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<Credential?>(null) }

    val filtered = if (searchQuery.isBlank()) credentials
    else credentials.filter {
        it.label.lowercase().contains(searchQuery.lowercase()) ||
                it.username.lowercase().contains(searchQuery.lowercase())
    }

    if (deleteTarget != null) {
        ConfirmDeleteDialog(
            message = "Delete \"${deleteTarget!!.label}\"? Cannot be undone.",
            onConfirm = {
                viewModel.deleteCredential(deleteTarget!!)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }

    Scaffold(
//        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column {
                TopAppBar(
//                    windowInsets = WindowInsets(0, 0, 0, 0),
                    title = { Text("Credentials", fontWeight = FontWeight.Bold) }
                )
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search credentials...") },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, null, modifier = Modifier.size(20.dp))
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, null, modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    shape = MaterialTheme.shapes.large
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                navController.navigate(Screen.CredentialEditor.createRoute())
//                editingCredential = null
//                showDialog = true
            }) {
                Icon(Icons.Filled.Add, contentDescription = "Add Credential")
            }
        }
    ) { padding ->
        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (searchQuery.isNotBlank())
                        "No credentials match \"$searchQuery\""
                    else
                        "No credentials yet. Tap + to add one.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(filtered, key = { it.id }) { credential ->
                    CredentialItemCard(
                        credential = credential,
                        isPasswordVisible = visiblePasswords.contains(credential.id),
                        onTogglePassword = {
                            viewModel.togglePasswordVisibility(credential.id)
                        },
                        onDelete = { deleteTarget = credential },
                        onEdit = {
                            navController.navigate(Screen.CredentialEditor.createRoute(credential.id))
                        },
                        onPin = { viewModel.togglePin(credential) },
                        onCopyUsername = {
                            copyToClipboard(context, "username", credential.username)
                        },
                        onCopyPassword = {
                            copyToClipboard(context, "password", credential.password)
                        }
                    )
                }
            }
        }
    }

    if (showDialog) {
        CredentialDialog(
            existingCredential = editingCredential,
            onDismiss = { showDialog = false },
            onConfirm = { label, username, password, colorHex ->
                if (editingCredential != null) {
                    viewModel.updateCredential(
                        editingCredential!!.copy(
                            label = label,
                            username = username,
                            password = password,
                            colorHex = colorHex
                        )
                    )
                } else {
                    viewModel.insertCredential(label, username, password, colorHex)
                }
                showDialog = false
            }
        )
    }
}

@Composable
fun CredentialItemCard(
    credential: Credential,
    isPasswordVisible: Boolean,
    onTogglePassword: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    onPin: () -> Unit,
    onCopyUsername: () -> Unit,
    onCopyPassword: () -> Unit
) {
    val isDefault = credential.colorHex == "#FFFFFF" || credential.colorHex.isBlank()
    val bgColor = if (isDefault) {
        MaterialTheme.colorScheme.surface
    } else {
        try { Color(android.graphics.Color.parseColor(credential.colorHex)) }
        catch (e: Exception) { MaterialTheme.colorScheme.surface }
    }
    val contentColor = if (isDefault) MaterialTheme.colorScheme.onSurface
    else Color.Black.copy(alpha = 0.87f)
    val subtleColor = if (isDefault) MaterialTheme.colorScheme.onSurfaceVariant
    else Color.Black.copy(alpha = 0.55f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onEdit,
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = credential.label,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = contentColor
                )
                Row {
                    IconButton(onClick = onPin, modifier = Modifier.size(32.dp)) {
                        Icon(
                            Icons.Filled.PushPin, null,
                            modifier = Modifier.size(16.dp),
                            tint = if (credential.isPinned) contentColor
                            else subtleColor.copy(alpha = 0.4f)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(
                            Icons.Filled.Delete, null,
                            modifier = Modifier.size(16.dp),
                            tint = Color.Red.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Username row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Username", fontSize = 11.sp, color = subtleColor)
                    Text(credential.username, fontSize = 14.sp, color = contentColor)
                }
                IconButton(onClick = onCopyUsername, modifier = Modifier.size(32.dp)) {
                    Icon(
                        Icons.Filled.ContentCopy, null,
                        modifier = Modifier.size(16.dp),
                        tint = subtleColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Password row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Password", fontSize = 11.sp, color = subtleColor)
                    Text(
                        text = if (isPasswordVisible) credential.password else "••••••••",
                        fontSize = 14.sp,
                        color = contentColor
                    )
                }
                Row {
                    IconButton(onClick = onTogglePassword, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = if (isPasswordVisible)
                                Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = subtleColor
                        )
                    }
                    IconButton(onClick = onCopyPassword, modifier = Modifier.size(32.dp)) {
                        Icon(
                            Icons.Filled.ContentCopy, null,
                            modifier = Modifier.size(16.dp),
                            tint = subtleColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CredentialDialog(
    existingCredential: Credential?,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    var label by remember { mutableStateOf(existingCredential?.label ?: "") }
    var username by remember { mutableStateOf(existingCredential?.username ?: "") }
    var password by remember { mutableStateOf(existingCredential?.password ?: "") }
    var selectedColor by remember {
        mutableStateOf(existingCredential?.colorHex ?: "#FFFFFF")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (existingCredential != null) "Edit Credential" else "New Credential")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = label, onValueChange = { label = it },
                    label = { Text("Label (e.g. Gmail)") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = username, onValueChange = { username = it },
                    label = { Text("Username / Email") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password, onValueChange = { password = it },
                    label = { Text("Password") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                // Color picker row
                Text(
                    "Card Color",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CREDENTIAL_COLORS) { (hex, _) ->
                        val color = try {
                            Color(android.graphics.Color.parseColor(hex))
                        } catch (e: Exception) { Color.White }
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (selectedColor == hex) 2.dp else 1.dp,
                                    color = if (selectedColor == hex)
                                        MaterialTheme.colorScheme.primary
                                    else
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedColor == hex) {
                                Icon(
                                    Icons.Filled.Check, null,
                                    modifier = Modifier.size(14.dp),
                                    tint = Color.Black.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (label.isNotBlank() && username.isNotBlank() && password.isNotBlank())
                        onConfirm(label, username, password, selectedColor)
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cb.setPrimaryClip(ClipData.newPlainText(label, text).sensitive())
}