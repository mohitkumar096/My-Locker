package com.mohit.mylocker.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mohit.mylocker.domain.model.Link
import com.mohit.mylocker.ui.components.ConfirmDeleteDialog
import com.mohit.mylocker.ui.viewmodel.LinkViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LinkEditorScreen(
    linkId: Int = -1,
    onBack: () -> Unit,
    viewModel: LinkViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val links by viewModel.links.collectAsState()
    val existingLink = remember(linkId, links) {
        if (linkId != -1) links.find { it.id == linkId } else null
    }

    var title by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var isPinned by remember { mutableStateOf(false) }
    var isLoaded by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(existingLink) {
        if (existingLink != null && !isLoaded) {
            title = existingLink.title
            url = existingLink.url
            category = existingLink.category
            isPinned = existingLink.isPinned
            isLoaded = true
        } else if (linkId == -1) {
            isLoaded = true
        }
    }

    fun saveAndExit() {
        if (title.isNotBlank() || url.isNotBlank()) {
            if (existingLink != null) {
                viewModel.updateLink(
                    existingLink.copy(
                        title = title.ifBlank { url }, url = url,
                        category = category, isPinned = isPinned
                    )
                )
            } else {
                viewModel.insertLink(title.ifBlank { url }, url, category, isPinned)
            }
        }
        onBack()
    }

    BackHandler { saveAndExit() }

    if (showDeleteDialog && existingLink != null) {
        ConfirmDeleteDialog(
            message = "Delete \"${existingLink.title}\"?",
            onConfirm = {
                viewModel.deleteLink(existingLink)
                showDeleteDialog = false
                onBack()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
//                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    Text(
                        if (linkId == -1) "New Link" else "Edit Link",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { saveAndExit() }) {
                        Icon(Icons.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { isPinned = !isPinned }) {
                        Icon(
                            Icons.Filled.PushPin, "Pin",
                            tint = if (isPinned) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (url.isNotBlank()) {
                        IconButton(onClick = { copyText(context, url) }) {
                            Icon(Icons.Filled.ContentCopy, "Copy URL")
                        }
                        IconButton(onClick = {
                            shareText(context, "$title\n$url")
                        }) {
                            Icon(Icons.Filled.Share, "Share")
                        }
                        IconButton(onClick = { openUrl(context, url) }) {
                            Icon(Icons.Filled.OpenInBrowser, "Open")
                        }
                    }
                    if (existingLink != null) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                Icons.Filled.Delete, "Delete",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Title field
            EditorField(
                value = title,
                onValueChange = { title = it },
                hint = "Title",
                textStyle = TextStyle(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )

            HorizontalDivider(thickness = 0.5.dp)

            // URL field
            EditorField(
                value = url,
                onValueChange = { url = it },
                hint = "https://...",
                textStyle = TextStyle(
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.primary,
                    lineHeight = 24.sp
                )
            )

            HorizontalDivider(thickness = 0.5.dp)

            // Category field
            EditorField(
                value = category,
                onValueChange = { category = it },
                hint = "Category (optional)",
                textStyle = TextStyle(
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )

            HorizontalDivider(thickness = 0.5.dp)

            // Quick category chips
            Text(
                "Quick categories",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            val quickCategories = listOf(
                "Work", "Personal", "Social",
                "Dev", "Design", "Reference", "Shopping"
            )
            androidx.compose.foundation.layout.FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickCategories.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = if (category == cat) "" else cat },
                        label = { Text(cat, fontSize = 12.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun EditorField(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    textStyle: TextStyle
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = textStyle,
        cursorBrush = SolidColor(textStyle.color),
        decorationBox = { inner ->
            Box {
                if (value.isEmpty()) {
                    Text(
                        hint,
                        style = textStyle.copy(
                            color = textStyle.color.copy(alpha = 0.4f)
                        )
                    )
                }
                inner()
            }
        },
        modifier = Modifier.fillMaxWidth()
    )
}