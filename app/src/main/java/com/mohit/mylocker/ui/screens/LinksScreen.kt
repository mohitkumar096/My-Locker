package com.mohit.mylocker.ui.screens

import androidx.compose.runtime.saveable.rememberSaveable
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.mohit.mylocker.domain.model.Link
import com.mohit.mylocker.ui.components.ConfirmDeleteDialog
import com.mohit.mylocker.ui.navigation.Screen
import com.mohit.mylocker.ui.viewmodel.LinkViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LinksScreen(
    navController: NavController,
    viewModel: LinkViewModel = hiltViewModel()
) {
    val links by viewModel.links.collectAsState()
    val context = LocalContext.current

    var showDialog by remember { mutableStateOf(false) }
    var editingLink by remember { mutableStateOf<Link?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<Link?>(null) }

    val filtered = if (searchQuery.isBlank()) links
    else links.filter {
        it.title.lowercase().contains(searchQuery.lowercase()) ||
                it.url.lowercase().contains(searchQuery.lowercase()) ||
                it.category.lowercase().contains(searchQuery.lowercase())
    }

    if (deleteTarget != null) {
        ConfirmDeleteDialog(
            message = "Delete \"${deleteTarget!!.title}\"? Cannot be undone.",
            onConfirm = {
                viewModel.deleteLink(deleteTarget!!)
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
                    title = { Text("Links", fontWeight = FontWeight.Bold) }
                )
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search links...") },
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
                navController.navigate(Screen.LinkEditor.createRoute())
            }) {
                Icon(Icons.Filled.Add, contentDescription = "Add Link")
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
                        "No links match \"$searchQuery\""
                    else
                        "No links yet. Tap + to add one.",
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
                items(filtered, key = { it.id }) { link ->
                    LinkItemCard(
                        link = link,
                        onDelete = { deleteTarget = link },
                        onEdit = {
                            navController.navigate(Screen.LinkEditor.createRoute(link.id))
                        },
                        onCopy = {
                            val cb = context.getSystemService(
                                Context.CLIPBOARD_SERVICE
                            ) as ClipboardManager
                            cb.setPrimaryClip(ClipData.newPlainText("link", link.url))
                        },
                        onOpen = { openUrl(context, link.url) },
                        onShare = { shareText(context, "${link.title}\n${link.url}") },
                        onPin = { viewModel.togglePin(link) }
                    )
                }
            }
        }
    }

    if (showDialog) {
        LinkDialog(
            existingLink = editingLink,
            onDismiss = { showDialog = false },
            onConfirm = { title, url, category ->
                if (editingLink != null) {
                    viewModel.updateLink(
                        editingLink!!.copy(title = title, url = url, category = category)
                    )
                } else {
                    viewModel.insertLink(title, url, category)
                }
                showDialog = false
            }
        )
    }
}

@Composable
fun LinkItemCard(
    link: Link,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    onCopy: () -> Unit,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onPin: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onEdit,
        elevation = CardDefaults.cardElevation(
            defaultElevation = 8.dp
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = link.title, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = link.url,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1
                    )
                    if (link.category.isNotBlank()) {
                        Text(
                            text = link.category,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onPin, modifier = Modifier.size(32.dp)) {
                    Icon(
                        Icons.Filled.PushPin, null,
                        modifier = Modifier.size(16.dp),
                        tint = if (link.isPinned)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onCopy, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Filled.ContentCopy, null, modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = onShare, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Filled.Share, null, modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = onOpen, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Filled.OpenInBrowser, null, modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(
                        Icons.Filled.Delete, null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun LinkDialog(
    existingLink: Link?,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf(existingLink?.title ?: "") }
    var url by remember { mutableStateOf(existingLink?.url ?: "") }
    var category by remember { mutableStateOf(existingLink?.category ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existingLink != null) "Edit Link" else "New Link") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title, onValueChange = { title = it },
                    label = { Text("Title") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = url, onValueChange = { url = it },
                    label = { Text("URL") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category, onValueChange = { category = it },
                    label = { Text("Category (optional)") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isNotBlank() && url.isNotBlank())
                        onConfirm(title, url, category)
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}