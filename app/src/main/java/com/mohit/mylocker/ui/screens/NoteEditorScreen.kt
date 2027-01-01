package com.mohit.mylocker.ui.screens

import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.ui.text.TextRange
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mohit.mylocker.ui.components.ConfirmDeleteDialog
import com.mohit.mylocker.ui.viewmodel.NoteEditorState
import com.mohit.mylocker.ui.viewmodel.NoteViewModel
import java.text.SimpleDateFormat
import java.util.*
import com.mohit.mylocker.ui.util.renderMarkdown
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.OffsetMapping
import com.mohit.mylocker.ui.util.MarkdownVisualTransformation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    noteId: Int = -1,
    onBack: () -> Unit,
    viewModel: NoteViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val currentNote by viewModel.currentNote.collectAsState()
    val editorState by viewModel.editorState.collectAsState()
    val canUndo by viewModel.canUndo.collectAsState()
    val canRedo by viewModel.canRedo.collectAsState()

    val scrollState = rememberScrollState()
    var isBodyFocused by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    // Local TextFieldValue for cursor position — text synced to ViewModel
    var titleFieldValue by remember { mutableStateOf(TextFieldValue("")) }
    var bodyFieldValue by remember { mutableStateOf(TextFieldValue("")) }
    var localInitDone by remember { mutableStateOf(false) }

    // Load note
    LaunchedEffect(noteId) {
        if (noteId != -1) viewModel.loadNote(noteId)
        else viewModel.initNewEditor()
    }

    // Initialise local fields once note is loaded
    LaunchedEffect(editorState.isLoaded) {
        if (editorState.isLoaded && !localInitDone) {
            titleFieldValue = TextFieldValue(editorState.title, TextRange(editorState.title.length))
            bodyFieldValue = TextFieldValue(editorState.body, TextRange(editorState.body.length))
            localInitDone = true
        }
    }

    LaunchedEffect(currentNote) {
        if (noteId != -1 && currentNote != null && !editorState.isLoaded) {
            viewModel.initEditorFromNote(currentNote!!)
        }
    }

    // Sync ViewModel state back to local when undo/redo changes state
    LaunchedEffect(editorState.title, editorState.body) {
        if (localInitDone) {
            if (editorState.title != titleFieldValue.text) {
                titleFieldValue = TextFieldValue(editorState.title, TextRange(editorState.title.length))
            }
            if (editorState.body != bodyFieldValue.text) {
                bodyFieldValue = TextFieldValue(editorState.body, TextRange(editorState.body.length))
            }
        }
    }

    // Auto scroll as body grows
    LaunchedEffect(bodyFieldValue.text.length) {
        if (isBodyFocused) scrollState.animateScrollTo(scrollState.maxValue)
    }

    fun saveAndExit() {
        val title = titleFieldValue.text.trim()
        val body = bodyFieldValue.text.trim()
        if (title.isNotBlank() || body.isNotBlank() || (noteId != -1 && currentNote != null)) {
            if (noteId != -1 && currentNote != null) {
                viewModel.updateNote(
                    currentNote!!.copy(
                        title = title,
                        body = body,
                        isPinned = editorState.isPinned,
                        colorHex = editorState.colorHex
                    )
                )
            } else {
                viewModel.insertNote(
                    title = title,
                    body = body,
                    colorHex = editorState.colorHex,
                    isPinned = editorState.isPinned
                )
            }
        }
        onBack()
    }

    BackHandler { saveAndExit() }

    // Colors
    val isDefault = editorState.colorHex == "#FFFFFF" || editorState.colorHex.isBlank()
    val bgColor = if (isDefault) MaterialTheme.colorScheme.background
    else try { Color(android.graphics.Color.parseColor(editorState.colorHex)) }
    catch (e: Exception) { MaterialTheme.colorScheme.background }

    val textColor = if (isDefault) MaterialTheme.colorScheme.onBackground
    else Color.Black.copy(alpha = 0.87f)

    val hintColor = if (isDefault)
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
    else Color.Black.copy(alpha = 0.30f)

    val subtleColor = if (isDefault) MaterialTheme.colorScheme.onSurfaceVariant
    else Color.Black.copy(alpha = 0.50f)

    // Stats
    val wordCount = bodyFieldValue.text.trim()
        .split("\\s+".toRegex()).count { it.isNotBlank() }
    val charCount = bodyFieldValue.text.length
    val lineCount = bodyFieldValue.text.lines().size
    val editedTime = remember(currentNote) {
        SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(currentNote?.createdAt ?: System.currentTimeMillis()))
    }

    // Apply inline formatting to selected body text
    // ──  applyFormat ────────────────────────────────────────────────────
    fun applyFormat(prefix: String) {
        val sel = bodyFieldValue.selection
        if (sel.collapsed) {
            val text = bodyFieldValue.text
            val pos = sel.start
            val newText = text.substring(0, pos) +
                    "$prefix$prefix" +
                    text.substring(pos)
            bodyFieldValue = bodyFieldValue.copy(text = newText, selection = TextRange(pos + prefix.length))
            viewModel.updateEditorState(editorState.copy(body = newText))
            return
        }
        val text = bodyFieldValue.text
        val selected = text.substring(sel.start, sel.end)
        val alreadyWrapped = selected.startsWith(prefix) &&
                selected.endsWith(prefix)
        val newSelected = if (alreadyWrapped) {
            selected.substring(prefix.length, selected.length - prefix.length)
        } else {
            "$prefix$selected$prefix"
        }
        val newText = text.substring(0, sel.start) +
                newSelected +
                text.substring(sel.end)
        bodyFieldValue = bodyFieldValue.copy(text = newText)
        viewModel.updateEditorState(editorState.copy(body = newText))
    }

    // Delete dialog
    if (showDeleteDialog && currentNote != null) {
        ConfirmDeleteDialog(
            title = "Delete Note?",
            message = "\"${currentNote!!.title.ifBlank { "Untitled" }}\" " +
                    "will be permanently deleted.",
            onConfirm = {
                viewModel.deleteNote(currentNote!!)
                showDeleteDialog = false
                onBack()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        Scaffold(
            containerColor = bgColor,
//            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                TopAppBar(
//                    windowInsets = WindowInsets(0, 0, 0, 0),
                    title = {},
                    navigationIcon = {
                        IconButton(onClick = { saveAndExit() }) {
                            Icon(Icons.Filled.ArrowBack, "Back", tint = textColor)
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.undo() }, enabled = canUndo) {
                            Icon(
                                Icons.Filled.Undo, "Undo",
                                tint = if (canUndo) textColor
                                else textColor.copy(alpha = 0.25f)
                            )
                        }
                        IconButton(onClick = { viewModel.redo() }, enabled = canRedo) {
                            Icon(
                                Icons.Filled.Redo, "Redo",
                                tint = if (canRedo) textColor
                                else textColor.copy(alpha = 0.25f)
                            )
                        }
                        IconButton(onClick = {
                            viewModel.updateEditorState(
                                editorState.copy(isPinned = !editorState.isPinned),
                                pushToUndo = false
                            )
                        }) {
                            Icon(
                                Icons.Filled.PushPin, "Pin",
                                tint = if (editorState.isPinned)
                                    MaterialTheme.colorScheme.primary
                                else textColor.copy(alpha = 0.5f)
                            )
                        }
                        IconButton(onClick = {
                            val text = buildString {
                                if (titleFieldValue.text.isNotBlank()) {
                                    append(titleFieldValue.text); append("\n\n")
                                }
                                append(bodyFieldValue.text)
                            }
                            val cb = context.getSystemService(
                                Context.CLIPBOARD_SERVICE
                            ) as ClipboardManager
                            cb.setPrimaryClip(ClipData.newPlainText("note", text))
                        }) {
                            Icon(Icons.Filled.ContentCopy, "Copy", tint = textColor)
                        }
                        IconButton(onClick = {
                            val text = buildString {
                                if (titleFieldValue.text.isNotBlank()) {
                                    append(titleFieldValue.text); append("\n\n")
                                }
                                append(bodyFieldValue.text)
                            }
                            shareText(context, text)
                        }) {
                            Icon(Icons.Filled.Share, "Share", tint = textColor)
                        }
                        if (noteId != -1 && currentNote != null) {
                            IconButton(onClick = { showDeleteDialog = true }) {
                                Icon(
                                    Icons.Filled.Delete, "Delete",
                                    tint = Color.Red.copy(alpha = 0.8f)
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = bgColor
                    )
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = if (isBodyFocused) 200.dp else 140.dp)
            ) {
                // Title field
                BasicTextField(
                    value = titleFieldValue,
                    onValueChange = { new ->
                        titleFieldValue = new
                        viewModel.updateEditorState(
                            editorState.copy(title = new.text)
                        )
                    },
                    textStyle = TextStyle(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    ),
                    cursorBrush = SolidColor(textColor),
                    decorationBox = { inner ->
                        Box {
                            if (titleFieldValue.text.isEmpty()) {
                                Text(
                                    "Title", fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold, color = hintColor
                                )
                            }
                            inner()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                )

                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = if (isDefault) MaterialTheme.colorScheme.outlineVariant
                    else Color.Black.copy(alpha = 0.12f)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Body field
                // ── body BasicTextField ────────────────────────────────────────────

                //  isPreviewMode state entirely
//  preview toggle button from toolbar

//  body BasicTextField with:
                val markdownTransformation = remember { MarkdownVisualTransformation() }

                BasicTextField(
                    value = bodyFieldValue,
                    onValueChange = { new ->
                        bodyFieldValue = new
                        viewModel.updateEditorState(editorState.copy(body = new.text))
                    },
                    textStyle = TextStyle(
                        fontSize = 16.sp,
                        color = textColor,
                        lineHeight = 26.sp
                    ),
                    cursorBrush = SolidColor(textColor),
                    visualTransformation = markdownTransformation,
                    decorationBox = { inner ->
                        Box {
                            if (bodyFieldValue.text.isEmpty()) {
                                Text(
                                    "Start writing...",
                                    fontSize = 16.sp,
                                    color = hintColor
                                )
                            }
                            inner()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 300.dp)
                        .onFocusChanged { isBodyFocused = it.isFocused }
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // ── Bottom toolbar — floats above keyboard ─────────────────────────
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(bgColor)
                .navigationBarsPadding()
.imePadding()
        ) {
            // Formatting toolbar (only when body focused)
            if (isBodyFocused) {
                HorizontalDivider(thickness = 0.5.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Bold button
                    IconButton(onClick = { applyFormat("**") }) {
                        Text(
                            "B",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = textColor
                        )
                    }

// Italic button
                    IconButton(onClick = { applyFormat("_") }) {
                        Text(
                            "I",
                            fontSize = 16.sp,
                            color = textColor,
                            style = TextStyle(fontStyle = FontStyle.Italic)
                        )
                    }

// Underline button
                    IconButton(onClick = { applyFormat("__") }) {
                        Text(
                            "U",
                            fontSize = 16.sp,
                            color = textColor,
                            style = TextStyle(textDecoration = TextDecoration.Underline)
                        )
                    }
                    IconButton(onClick = {
                        val text = bodyFieldValue.text
                        val pos = bodyFieldValue.selection.start
                        val newText = text.substring(0, pos) +
                                "\n• " + text.substring(pos)
                        bodyFieldValue = bodyFieldValue.copy(text = newText, selection = TextRange(pos + 3))
                        viewModel.updateEditorState(editorState.copy(body = newText))
                    }) {
                        Icon(
                            Icons.Filled.FormatListBulleted, null,
                            modifier = Modifier.size(20.dp),
                            tint = textColor
                        )
                    }

                    VerticalDivider(
                        modifier = Modifier
                            .height(20.dp)
                            .padding(horizontal = 4.dp),
                        thickness = 0.5.dp
                    )

                    Text(
                        "$wordCount w · $charCount c · $lineCount ln",
                        fontSize = 11.sp,
                        color = subtleColor,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }

            // Color picker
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
                    color = subtleColor,
                    modifier = Modifier.padding(end = 10.dp)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(NOTE_COLORS) { (hex, _) ->
                        val color = try {
                            Color(android.graphics.Color.parseColor(hex))
                        } catch (e: Exception) { Color.White }
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(
                                    if (hex == "#FFFFFF")
                                        MaterialTheme.colorScheme.surfaceVariant
                                    else color
                                )
                                .border(
                                    width = if (editorState.colorHex == hex) 2.dp
                                    else 0.8.dp,
                                    color = if (editorState.colorHex == hex)
                                        MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline
                                        .copy(alpha = 0.3f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    viewModel.updateEditorState(
                                        editorState.copy(colorHex = hex),
                                        pushToUndo = false
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (editorState.colorHex == hex) {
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

            // Timestamp
            Text(
                "Created $editedTime",
                fontSize = 11.sp,
                color = subtleColor.copy(alpha = 0.6f),
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 8.dp)
            )
        }
    }
}