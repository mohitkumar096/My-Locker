package com.mohit.mylocker.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.mohit.mylocker.domain.model.Credential
import com.mohit.mylocker.domain.model.Link
import com.mohit.mylocker.domain.model.Note
import com.mohit.mylocker.ui.components.ConfirmDeleteDialog
import com.mohit.mylocker.ui.navigation.Screen
import com.mohit.mylocker.ui.viewmodel.CredentialViewModel
import com.mohit.mylocker.ui.viewmodel.LinkViewModel
import com.mohit.mylocker.ui.viewmodel.NoteViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    onOpenDrawer: () -> Unit = {},
    noteViewModel: NoteViewModel = hiltViewModel(),
    linkViewModel: LinkViewModel = hiltViewModel(),
    credentialViewModel: CredentialViewModel = hiltViewModel()
) {
    val notes by noteViewModel.notes.collectAsState()
    val links by linkViewModel.links.collectAsState()
    val credentials by credentialViewModel.credentials.collectAsState()
    val visiblePasswords by credentialViewModel.visiblePasswords.collectAsState()
    val context = LocalContext.current
//    val drawerState = rememberDrawerState(DrawerValue.Closed)
//    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<Any?>(null) }
    var showAboutDialog by remember { mutableStateOf(false) }
    androidx.activity.compose.BackHandler(isSearchActive) { isSearchActive = false; searchQuery = "" }

    // Pinned items
    val pinnedNotes = notes.filter { it.isPinned }
    val pinnedLinks = links.filter { it.isPinned }
    val pinnedCredentials = credentials.filter { it.isPinned }
    val hasPinned = pinnedNotes.isNotEmpty() ||
            pinnedLinks.isNotEmpty() ||
            pinnedCredentials.isNotEmpty()

    // Search results — all items matching query
    val searchResults = if (searchQuery.isNotBlank()) {
        val q = searchQuery.lowercase()
        buildList {
            addAll(notes.filter {
                it.title.lowercase().contains(q) || it.body.lowercase().contains(q)
            })
            addAll(links.filter {
                it.title.lowercase().contains(q) ||
                        it.url.lowercase().contains(q) ||
                        it.category.lowercase().contains(q)
            })
            addAll(credentials.filter {
                it.label.lowercase().contains(q) ||
                        it.username.lowercase().contains(q)
            })
        }
    } else emptyList<Any>()

    // Delete confirmation dialog
    if (deleteTarget != null) {
        val label = when (deleteTarget) {
            is Note -> "\"${(deleteTarget as Note).title.ifBlank { "this note" }}\""
            is Link -> "\"${(deleteTarget as Link).title}\""
            is Credential -> "\"${(deleteTarget as Credential).label}\""
            else -> "this item"
        }
        ConfirmDeleteDialog(
            message = "Delete $label? This cannot be undone.",
            onConfirm = {
                when (val t = deleteTarget) {
                    is Note -> noteViewModel.deleteNote(t)
                    is Link -> linkViewModel.deleteLink(t)
                    is Credential -> credentialViewModel.deleteCredential(t)
                }
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }

    // About dialog
    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("About MyLocker") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("MyLocker v1.0")
                    Text(
                        "A personal secure vault for your notes, links and credentials.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Built with Jetpack Compose + Room + Hilt",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) { Text("Close") }
            }
        )
    }

    Scaffold(
//        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            if (isSearchActive) {
                SearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onSearch = {},
                    active = false,
                    onActiveChange = {},
                    placeholder = { Text("Search notes, links, credentials...") },
                    leadingIcon = {
                        IconButton(onClick = {
                            isSearchActive = false
                            searchQuery = ""
                        }) {
                            Icon(Icons.Filled.ArrowBack, "Close search")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                ) {}
            } else {
                TopAppBar(
                    title = { Text("MyLocker", fontWeight = FontWeight.Bold) },

                    navigationIcon = {
                        TooltipBox(
                            positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                            tooltip = {
                                PlainTooltip {
                                    Text("Open navigation drawer")
                                }
                            },
                            state = rememberTooltipState()
                        ) {
                            IconButton(onClick = onOpenDrawer) {
                                Icon(Icons.Filled.Menu, contentDescription = "Menu")
                            }
                        }
                    },

                    actions = {
                        TooltipBox(
                            positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                            tooltip = {
                                PlainTooltip {
                                    Text("Universal Search")
                                }
                            },
                            state = rememberTooltipState()
                        ) {
                            IconButton(onClick = { isSearchActive = true }) {
                                Icon(Icons.Filled.Search, contentDescription = "Search")
                            }
                        }
                    }
                )
            }
        }
    ) { padding ->
        // Search results view
        if (searchQuery.isNotBlank()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (searchResults.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 64.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "No results for \"$searchQuery\"",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    item {
                        Text(
                            "${searchResults.size} result(s) for \"$searchQuery\"",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                    items(searchResults) { item ->
                        when (item) {
                            is Note -> NoteCard(
                                note = item,
                                onClick = {
                                    navController.navigate(
                                        Screen.NoteEditor.createRoute(item.id)
                                    )
                                },
                                onDelete = { deleteTarget = item },
                                onPin = { noteViewModel.togglePin(item) },
                                onCopy = {
                                    copyText(context,
                                        buildString {
                                            if (item.title.isNotBlank()) {
                                                append(item.title); append("\n\n")
                                            }
                                            append(item.body)
                                        }
                                    )
                                }
                            )
                            is Link -> LinkItemCard(
                                link = item,
                                onEdit = { navController.navigate(Screen.LinkEditor.createRoute(item.id)) },
                                onDelete = { deleteTarget = item },
                                onPin = { linkViewModel.togglePin(item) },
                                onCopy = { copyText(context, item.url) },
                                onOpen = { openUrl(context, item.url) },
                                onShare = { shareText(context, "${item.title}\n${item.url}") }
                            )
                            is Credential -> CredentialItemCard(
                                credential = item,
                                onEdit = { navController.navigate(Screen.CredentialEditor.createRoute(item.id)) },
                                isPasswordVisible = visiblePasswords.contains(item.id),
                                onTogglePassword = {
                                    credentialViewModel.togglePasswordVisibility(item.id)
                                },
                                onDelete = { deleteTarget = item },
                                onPin = { credentialViewModel.togglePin(item) },
                                onCopyUsername = { copyText(context, item.username) },
                                onCopyPassword = { copyText(context, item.password) }
                            )
                        }
                    }
                }
            }
        } else {
            // Normal home view - Footer always at screen bottom dynamically
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                // One scrolling column, at least as tall as the screen:
                // few items -> footer sits at the bottom
                // many items -> footer comes after the last item
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = maxHeight)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        // Summary row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SummaryCard("Notes", notes.size, Modifier.weight(1f))
                            SummaryCard("Links", links.size, Modifier.weight(1f))
                            SummaryCard("Credentials", credentials.size, Modifier.weight(1f))
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        if (!hasPinned) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        Icons.Filled.PushPin,
                                        contentDescription = null,
                                        modifier = Modifier.size(40.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        "Pin your important items\nto see them here",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                        fontSize = 14.sp,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(50.dp))
                                }
                            }
                        } else {
                            // Pinned Notes
                            if (pinnedNotes.isNotEmpty()) {
                                SectionHeader("Pinned Notes")
                                pinnedNotes.forEach { note ->
                                    NoteCard(
                                        note = note,
                                        onClick = {
                                            navController.navigate(Screen.NoteEditor.createRoute(note.id))
                                        },
                                        onDelete = { deleteTarget = note },
                                        onPin = { noteViewModel.togglePin(note) },
                                        onCopy = {
                                            copyText(context, buildString {
                                                if (note.title.isNotBlank()) {
                                                    append(note.title); append("\n\n")
                                                }
                                                append(note.body)
                                            })
                                        }
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }

                            // Pinned Links
                            if (pinnedLinks.isNotEmpty()) {
                                SectionHeader("Pinned Links")
                                pinnedLinks.forEach { link ->
                                    LinkItemCard(
                                        link = link,
                                        onEdit = { navController.navigate(Screen.LinkEditor.createRoute(link.id)) },
                                        onDelete = { deleteTarget = link },
                                        onPin = { linkViewModel.togglePin(link) },
                                        onCopy = { copyText(context, link.url) },
                                        onOpen = { openUrl(context, link.url) },
                                        onShare = { shareText(context, "${link.title}\n${link.url}") }
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }

                            // Pinned Credentials
                            if (pinnedCredentials.isNotEmpty()) {
                                SectionHeader("Pinned Credentials")
                                pinnedCredentials.forEach { credential ->
                                    CredentialItemCard(
                                        credential = credential,
                                        onEdit = { navController.navigate(Screen.CredentialEditor.createRoute(credential.id)) },
                                        isPasswordVisible = visiblePasswords.contains(credential.id),
                                        onTogglePassword = {
                                            credentialViewModel.togglePasswordVisibility(credential.id)
                                        },
                                        onDelete = { deleteTarget = credential },
                                        onPin = { credentialViewModel.togglePin(credential) },
                                        onCopyUsername = { copyText(context, credential.username) },
                                        onCopyPassword = { copyText(context, credential.password) }
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Footer: part of the scroll, not pinned to the screen
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 28.dp, bottom = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "End of Your\nLocker",
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            textAlign = TextAlign.Left,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.5.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Version 1.0",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                        )
                    }
                }
            }
        }
    }
}

// ── Shared card composables used in Home ─────────────────────────────────────

@Composable
fun HomeLinkCard(
    link: Link,
    onDelete: () -> Unit,
    onPin: () -> Unit,
    onCopy: () -> Unit,
    onOpen: () -> Unit,
    onShare: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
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
                IconButton(
                    onClick = onPin,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Filled.PushPin,
                        contentDescription = "Pin",
                        modifier = Modifier.size(16.dp),
                        tint = if (link.isPinned)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant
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
fun HomeCredentialCard(
    credential: Credential,
    isPasswordVisible: Boolean,
    onTogglePassword: () -> Unit,
    onDelete: () -> Unit,
    onPin: () -> Unit,
    onCopyUsername: () -> Unit,
    onCopyPassword: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = credential.label, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Row {
                    IconButton(onClick = onPin, modifier = Modifier.size(32.dp)) {
                        Icon(
                            Icons.Filled.PushPin, null,
                            modifier = Modifier.size(16.dp),
                            tint = if (credential.isPinned)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
            Spacer(modifier = Modifier.height(8.dp))
            // Username row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Username", fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(credential.username, fontSize = 14.sp)
                }
                IconButton(onClick = onCopyUsername, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Filled.ContentCopy, null, modifier = Modifier.size(16.dp))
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
                    Text("Password", fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = if (isPasswordVisible) credential.password else "••••••••",
                        fontSize = 14.sp
                    )
                }
                Row {
                    IconButton(onClick = onTogglePassword, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = if (isPasswordVisible)
                                Icons.Filled.VisibilityOff
                            else
                                Icons.Filled.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(onClick = onCopyPassword, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.ContentCopy, null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
fun SummaryCard(title: String, count: Int, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = title,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

// ── Helpers ───────────────────────────────────────────────────────────────────

fun copyText(context: Context, text: String) {
    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cb.setPrimaryClip(ClipData.newPlainText("copy", text).sensitive())
}

fun shareText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(
        Intent.createChooser(intent, "Share").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    )
}

fun openUrl(context: Context, url: String) {
    val clean = url.trim()
    val full = if ("://" in clean || clean.startsWith("mailto:")) clean else "https://$clean"
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(full))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: android.content.ActivityNotFoundException) {
        android.widget.Toast.makeText(context, "No app can open this link", android.widget.Toast.LENGTH_SHORT).show()
    }
}

fun ClipData.sensitive(): ClipData = apply {
    description.extras = android.os.PersistableBundle().apply {
        putBoolean("android.content.extra.IS_SENSITIVE", true)
    }
}