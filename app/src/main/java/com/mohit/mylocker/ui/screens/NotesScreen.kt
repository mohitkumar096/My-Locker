package com.mohit.mylocker.ui.screens

import androidx.compose.runtime.saveable.rememberSaveable
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.mohit.mylocker.domain.model.Note
import com.mohit.mylocker.ui.components.ConfirmDeleteDialog
import com.mohit.mylocker.ui.navigation.Screen
import com.mohit.mylocker.ui.util.renderMarkdown
import androidx.compose.foundation.isSystemInDarkTheme
import com.mohit.mylocker.ui.viewmodel.NoteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen(
    navController: NavController,
    viewModel: NoteViewModel = hiltViewModel()
) {
    val notes by viewModel.notes.collectAsState()
    val context = LocalContext.current

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var isGridView by rememberSaveable { mutableStateOf(true) }
    var deleteTarget by remember { mutableStateOf<Note?>(null) }

    val filtered = if (searchQuery.isBlank()) notes
    else notes.filter {
        it.title.lowercase().contains(searchQuery.lowercase()) ||
                it.body.lowercase().contains(searchQuery.lowercase())
    }

    if (deleteTarget != null) {
        ConfirmDeleteDialog(
            message = "Delete \"${deleteTarget!!.title.ifBlank { "this note" }}\"? Cannot be undone.",
            onConfirm = {
                viewModel.deleteNote(deleteTarget!!)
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
                    title = {
                        Text("Notes", fontWeight = FontWeight.Bold)
                    },
                    actions = {
                        IconButton(onClick = { isGridView = !isGridView }) {
                            Icon(
                                imageVector = if (isGridView)
                                    Icons.Filled.ViewList
                                else
                                    Icons.Filled.GridView,
                                contentDescription = "Toggle view"
                            )
                        }
                    }
                )
                // Search bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search notes...") },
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
                navController.navigate(Screen.NoteEditor.createRoute())
            }) {
                Icon(Icons.Filled.Add, contentDescription = "Add Note")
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
                        "No notes match \"$searchQuery\""
                    else
                        "No notes yet. Tap + to add one.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else if (isGridView) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(filtered, key = { it.id }) { note ->
                    NoteCard(
                        note = note,
                        onClick = {
                            navController.navigate(Screen.NoteEditor.createRoute(note.id))
                        },
                        onDelete = { deleteTarget = note },
                        onPin = { viewModel.togglePin(note) },
                        onCopy = {
                            copyNote(context, note)
                        }
                    )
                }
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
                items(filtered, key = { it.id }) { note ->
                    NoteCard(
                        note = note,
                        onClick = {
                            navController.navigate(Screen.NoteEditor.createRoute(note.id))
                        },
                        onDelete = { deleteTarget = note },
                        onPin = { viewModel.togglePin(note) },
                        onCopy = { copyNote(context, note) }
                    )
                }
            }
        }
    }
}

@Composable
fun NoteCard(
    note: Note,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onPin: () -> Unit,
    onCopy: () -> Unit
) {
    // Fix: use system surface color for default white cards
    val isDark = isSystemInDarkTheme()
    val isDefaultColor = note.colorHex == "#FFFFFF" || note.colorHex.isBlank()

    // In dark mode with default color → use system surface
    // In dark mode with a color → darken the color slightly
    // In light mode → use color as-is
    val bgColor = when {
        isDefaultColor -> MaterialTheme.colorScheme.surface
        isDark -> {
            try {
                val parsed = android.graphics.Color.parseColor(note.colorHex)
                // Blend color with dark background for dark mode
                val r = (android.graphics.Color.red(parsed) * 0.6f).toInt()
                val g = (android.graphics.Color.green(parsed) * 0.6f).toInt()
                val b = (android.graphics.Color.blue(parsed) * 0.6f).toInt()
                Color(android.graphics.Color.rgb(r, g, b))
            } catch (e: Exception) {
                MaterialTheme.colorScheme.surface
            }
        }
        else -> {
            try { Color(android.graphics.Color.parseColor(note.colorHex)) }
            catch (e: Exception) { MaterialTheme.colorScheme.surface }
        }
    }

    // Text color based on background and theme
    val contentColor = when {
        isDefaultColor -> MaterialTheme.colorScheme.onSurface
        isDark -> Color.White.copy(alpha = 0.87f)
        else -> Color.Black.copy(alpha = 0.87f)
    }
    val subtleContentColor = when {
        isDefaultColor -> MaterialTheme.colorScheme.onSurfaceVariant
        isDark -> Color.White.copy(alpha = 0.55f)
        else -> Color.Black.copy(alpha = 0.55f)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (note.title.isNotBlank()) {
                        Text(
                            text = note.title,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = contentColor,
                            maxLines = 2
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    // the body Text in NoteCard with:
                    if (note.body.isNotBlank()) {
                        Text(
                            text = renderMarkdown(note.body),
                            fontSize = 12.sp,
                            color = subtleContentColor,
                            maxLines = 5,
                            lineHeight = 17.sp
                        )
                    }
                }
                // Pin indicator
                if (note.isPinned) {
                    Icon(
                        Icons.Filled.PushPin,
                        contentDescription = null,
                        modifier = Modifier
                            .size(14.dp)
                            .padding(start = 2.dp),
                        tint = contentColor.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Action row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onPin, modifier = Modifier.size(28.dp)) {
                    Icon(
                        Icons.Filled.PushPin, null,
                        modifier = Modifier.size(14.dp),
                        tint = if (note.isPinned) contentColor
                        else subtleContentColor.copy(alpha = 0.5f)
                    )
                }
                IconButton(onClick = onCopy, modifier = Modifier.size(28.dp)) {
                    Icon(
                        Icons.Filled.ContentCopy, null,
                        modifier = Modifier.size(14.dp),
                        tint = subtleContentColor
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                    Icon(
                        Icons.Filled.Delete, null,
                        modifier = Modifier.size(14.dp),
                        tint = Color.Red.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

private fun copyNote(context: Context, note: Note) {
    val text = buildString {
        if (note.title.isNotBlank()) { append(note.title); append("\n\n") }
        append(note.body)
    }
    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cb.setPrimaryClip(ClipData.newPlainText("note", text))
}