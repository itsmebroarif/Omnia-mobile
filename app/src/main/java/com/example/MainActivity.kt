package com.example

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.*
import com.example.ui.TemplateScreen
import com.example.ui.theme.AppAccent
import com.example.ui.theme.MyApplicationTheme
import com.example.util.AppLanguage
import com.example.util.AppStrings
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.Screen
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
            val appAccent by viewModel.appAccent.collectAsStateWithLifecycle()

            MyApplicationTheme(darkTheme = isDarkTheme, accent = appAccent) {
                MainAppLayout(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppLayout(viewModel: MainViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val strings by viewModel.strings.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.importBackupJson(context, it)
        }
    }

    // Modal Drawer
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    // App Drawer Header Banner
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Apps,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = strings.appTitle,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Workspace Produktivitas All-in-One",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Trakteer / Donate Callout Card in Drawer
                    OutlinedCard(
                        onClick = { viewModel.openDonateUrl(context) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.outlinedCardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = strings.donateTitle,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "Trakteer kopi pengembang ☕",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(bottom = 8.dp))

                // Drawer items
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Description, contentDescription = null) },
                    label = { Text(strings.templatesTitle) },
                    selected = currentScreen == Screen.TEMPLATES,
                    onClick = {
                        viewModel.setScreen(Screen.TEMPLATES)
                        coroutineScope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Calculate, contentDescription = null) },
                    label = { Text(strings.calculatorTitle) },
                    selected = currentScreen == Screen.CALCULATOR,
                    onClick = {
                        viewModel.setScreen(Screen.CALCULATOR)
                        coroutineScope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Receipt, contentDescription = null) },
                    label = { Text(strings.invoicesTitle) },
                    selected = currentScreen == Screen.INVOICES,
                    onClick = {
                        viewModel.setScreen(Screen.INVOICES)
                        coroutineScope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.CalendarToday, contentDescription = null) },
                    label = { Text(strings.habitsTitle) },
                    selected = currentScreen == Screen.HABITS,
                    onClick = {
                        viewModel.setScreen(Screen.HABITS)
                        coroutineScope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Backup, contentDescription = null) },
                    label = { Text(strings.exportImportTitle) },
                    selected = currentScreen == Screen.EXPORT_IMPORT,
                    onClick = {
                        viewModel.setScreen(Screen.EXPORT_IMPORT)
                        coroutineScope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = { Text(strings.settingsTitle) },
                    selected = currentScreen == Screen.SETTINGS,
                    onClick = {
                        viewModel.setScreen(Screen.SETTINGS)
                        coroutineScope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = when (currentScreen) {
                                Screen.TASKS -> strings.tasksTitle
                                Screen.NOTES -> strings.notesTitle
                                Screen.FINANCE -> strings.financeTitle
                                Screen.TEMPLATES -> strings.templatesTitle
                                Screen.CALCULATOR -> strings.calculatorTitle
                                Screen.INVOICES -> strings.invoicesTitle
                                Screen.HABITS -> strings.habitsTitle
                                Screen.SETTINGS -> strings.settingsTitle
                                Screen.EXPORT_IMPORT -> strings.exportImportTitle
                            },
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            coroutineScope.launch {
                                if (drawerState.isClosed) drawerState.open() else drawerState.close()
                            }
                        }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu Drawer")
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.openDonateUrl(context) }) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = "Donate",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
                        IconButton(onClick = { viewModel.toggleTheme() }) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Toggle Theme"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                )
            },
            bottomBar = {
                // Bottom Bar handles Tasks, Notes, Finance, Templates
                NavigationBar(
                    windowInsets = WindowInsets.navigationBars
                ) {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Task, contentDescription = strings.tasksTitle) },
                        label = { Text(strings.tasksTitle, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, fontSize = 11.sp) },
                        selected = currentScreen == Screen.TASKS,
                        onClick = { viewModel.setScreen(Screen.TASKS) },
                        alwaysShowLabel = false
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Notes, contentDescription = strings.notesTitle) },
                        label = { Text(strings.notesTitle, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, fontSize = 11.sp) },
                        selected = currentScreen == Screen.NOTES,
                        onClick = { viewModel.setScreen(Screen.NOTES) },
                        alwaysShowLabel = false
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.AttachMoney, contentDescription = strings.financeTitle) },
                        label = { Text(strings.financeTitle, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, fontSize = 11.sp) },
                        selected = currentScreen == Screen.FINANCE,
                        onClick = { viewModel.setScreen(Screen.FINANCE) },
                        alwaysShowLabel = false
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Description, contentDescription = strings.templatesTitle) },
                        label = { Text(strings.templatesTitle, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, fontSize = 11.sp) },
                        selected = currentScreen == Screen.TEMPLATES,
                        onClick = { viewModel.setScreen(Screen.TEMPLATES) },
                        alwaysShowLabel = false
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Screen Navigation Controller
                when (currentScreen) {
                    Screen.TASKS -> TaskScreen(viewModel)
                    Screen.NOTES -> NoteScreen(viewModel)
                    Screen.FINANCE -> FinanceScreen(viewModel)
                    Screen.TEMPLATES -> TemplateScreen(viewModel)
                    Screen.CALCULATOR -> CalculatorScreen()
                    Screen.INVOICES -> InvoiceScreen(viewModel)
                    Screen.HABITS -> HabitScreen(viewModel)
                    Screen.SETTINGS -> SettingsScreen(viewModel)
                    Screen.EXPORT_IMPORT -> ExportImportScreen(viewModel, filePickerLauncher)
                }

                // Custom Status Message Alert (Snackbar overlay)
                AnimatedVisibility(
                    visible = statusMessage != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp)
                ) {
                    statusMessage?.let {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.inverseSurface,
                                contentColor = MaterialTheme.colorScheme.inverseOnSurface
                            ),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.padding(horizontal = 24.dp)
                        ) {
                            Text(
                                text = it,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 1: ADVANCED KANBAN TASKS
// ==========================================
@Composable
fun TaskScreen(viewModel: MainViewModel) {
    val tasksList by viewModel.tasks.collectAsStateWithLifecycle()
    val strings by viewModel.strings.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    // Status tabs
    val statuses = listOf(
        "PLANNING" to strings.statusPlanning,
        "ON_PROGRESS" to strings.statusProgress,
        "CHECKING" to strings.statusChecking,
        "DONE" to strings.statusDone,
        "FAIL" to strings.statusFail
    )
    var selectedTabIdx by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Tab row to toggle columns
        ScrollableTabRow(
            selectedTabIndex = selectedTabIdx,
            edgePadding = 16.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            statuses.forEachIndexed { index, (statusKey, statusLabel) ->
                val count = tasksList.count { it.status == statusKey }
                Tab(
                    selected = selectedTabIdx == index,
                    onClick = { selectedTabIdx = index },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(statusLabel)
                            Spacer(modifier = Modifier.width(6.dp))
                            Badge(
                                containerColor = if (selectedTabIdx == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = count.toString(),
                                    color = if (selectedTabIdx == index) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                )
            }
        }

        val activeStatusKey = statuses[selectedTabIdx].first
        val filteredTasks = tasksList.filter { it.status == activeStatusKey }

        Box(modifier = Modifier.weight(1f)) {
            if (filteredTasks.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Inbox,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        strings.emptyState,
                        color = MaterialTheme.colorScheme.outline,
                        fontSize = 15.sp
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredTasks) { task ->
                        TaskCard(task, viewModel, statuses)
                    }
                }
            }

            // FAB for adding
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .testTag("add_task_fab"),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Tugas")
            }
        }
    }

    if (showAddDialog) {
        AddEditTaskDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { title, desc, priority, dueDate ->
                viewModel.addTask(title, desc, "PLANNING", priority, dueDate)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun TaskCard(task: Task, viewModel: MainViewModel, statuses: List<Pair<String, String>>) {
    var expandedMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("task_item_card_${task.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = when (task.priority) {
                            "HIGH" -> MaterialTheme.colorScheme.errorContainer
                            "MEDIUM" -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.secondaryContainer
                        }
                    ),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = task.priority,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = when (task.priority) {
                            "HIGH" -> MaterialTheme.colorScheme.onErrorContainer
                            "MEDIUM" -> MaterialTheme.colorScheme.onPrimaryContainer
                            else -> MaterialTheme.colorScheme.onSecondaryContainer
                        }
                    )
                }

                Box {
                    IconButton(onClick = { expandedMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Action Menu")
                    }
                    DropdownMenu(
                        expanded = expandedMenu,
                        onDismissRequest = { expandedMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Pindahkan Status") },
                            onClick = {},
                            leadingIcon = { Icon(Icons.Default.SwapHoriz, contentDescription = null) },
                            enabled = false
                        )
                        statuses.forEach { (statusKey, statusLabel) ->
                            if (statusKey != task.status) {
                                DropdownMenuItem(
                                    text = { Text("Ke: $statusLabel") },
                                    onClick = {
                                        viewModel.updateTask(task.copy(status = statusKey))
                                        expandedMenu = false
                                        viewModel.showStatus("Tugas dipindahkan ke $statusLabel")
                                    }
                                )
                            }
                        }
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("Hapus", color = MaterialTheme.colorScheme.error) },
                            onClick = {
                                viewModel.deleteTask(task)
                                expandedMenu = false
                            },
                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = task.title,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (task.description.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = task.description,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val dateString = if (task.dueDate > 0) {
                    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    "Jatuh tempo: ${sdf.format(Date(task.dueDate))}"
                } else {
                    "Tanpa tenggat waktu"
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Event,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = dateString,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }
}

@Composable
fun AddEditTaskDialog(onDismiss: () -> Unit, onConfirm: (String, String, String, Long) -> Unit) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("MEDIUM") }
    var selectDueDateOption by remember { mutableStateOf("TODAY") } // TODAY, TOMORROW, NO_LIMIT

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Tambah Tugas Rencana",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Judul Tugas") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_title_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Deskripsi (Opsional)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text("Prioritas:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val priorityOptions = listOf("LOW" to "Rendah", "MEDIUM" to "Sedang", "HIGH" to "Tinggi")
                    priorityOptions.forEach { (key, label) ->
                        FilterChip(
                            selected = priority == key,
                            onClick = { priority = key },
                            label = { Text(label) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Tenggat Waktu:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val dueOptions = listOf("TODAY" to "Hari Ini", "TOMORROW" to "Besok", "NO_LIMIT" to "Tanpa Batas")
                    dueOptions.forEach { (key, label) ->
                        FilterChip(
                            selected = selectDueDateOption == key,
                            onClick = { selectDueDateOption = key },
                            label = { Text(label) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Batal") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.trim().isNotEmpty()) {
                                val cal = Calendar.getInstance()
                                val dueDateMs = when (selectDueDateOption) {
                                    "TODAY" -> cal.timeInMillis
                                    "TOMORROW" -> {
                                        cal.add(Calendar.DAY_OF_YEAR, 1)
                                        cal.timeInMillis
                                    }
                                    else -> 0L
                                }
                                onConfirm(title, desc, priority, dueDateMs)
                            }
                        },
                        enabled = title.trim().isNotEmpty(),
                        modifier = Modifier.testTag("submit_task_button")
                    ) {
                        Text("Simpan")
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 2: MULTIPLE NOTES LOKAL
// ==========================================
@Composable
fun NoteScreen(viewModel: MainViewModel) {
    val notesList by viewModel.notes.collectAsStateWithLifecycle()
    var searchTxt by remember { mutableStateOf("") }
    var selectedFolder by remember { mutableStateOf("Semua") }

    var showEditDialog by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<Note?>(null) }

    val folders = listOf("Semua") + notesList.map { it.folder }.distinct().filter { it != "Uncategorized" } + listOf("Uncategorized")

    val filteredNotes = notesList.filter {
        (selectedFolder == "Semua" || it.folder == selectedFolder) &&
        (it.title.contains(searchTxt, ignoreCase = true) || it.content.contains(searchTxt, ignoreCase = true))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Search & Filter header
            OutlinedTextField(
                value = searchTxt,
                onValueChange = { searchTxt = it },
                label = { Text("Cari Catatan...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            // Folders carousel
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                items(folders) { folder ->
                    FilterChip(
                        selected = selectedFolder == folder,
                        onClick = { selectedFolder = folder },
                        label = { Text(folder) }
                    )
                }
            }

            if (filteredNotes.isEmpty()) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.EditNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Catatan kosong atau tidak ditemukan",
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredNotes) { note ->
                        NoteCard(
                            note = note,
                            onClick = {
                                editingNote = note
                                showEditDialog = true
                            },
                            onDelete = { viewModel.deleteNote(note) }
                        )
                    }
                }
            }
        }

        // FAB to add new note
        FloatingActionButton(
            onClick = {
                editingNote = null
                showEditDialog = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_note_fab"),
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        ) {
            Icon(Icons.Default.Add, contentDescription = "Tambah Catatan")
        }
    }

    if (showEditDialog) {
        NoteEditorDialog(
            note = editingNote,
            onDismiss = { showEditDialog = false },
            onSave = { title, content, folder ->
                if (editingNote == null) {
                    viewModel.addNote(title, content, folder)
                } else {
                    viewModel.updateNote(editingNote!!.copy(title = title, content = content, folder = folder))
                }
                showEditDialog = false
            }
        )
    }
}

@Composable
fun NoteCard(note: Note, onClick: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("note_item_card_${note.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = note.folder,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus Catatan",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = note.title.ifEmpty { "Tanpa Judul" },
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = note.content,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            val dateStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(note.updatedAt))
            Text(
                text = "Diperbarui: $dateStr",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}

@Composable
fun NoteEditorDialog(note: Note?, onDismiss: () -> Unit, onSave: (String, String, String) -> Unit) {
    var title by remember { mutableStateOf(note?.title ?: "") }
    var content by remember { mutableStateOf(note?.content ?: "") }
    var folder by remember { mutableStateOf(note?.folder ?: "Uncategorized") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (note == null) "Tulis Catatan Baru" else "Edit Catatan",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Judul Catatan") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_title_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = folder,
                    onValueChange = { folder = it },
                    label = { Text("Folder / Kategori") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Tulis sesuatu...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    maxLines = 10
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Batal") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSave(title, content, folder) },
                        enabled = content.trim().isNotEmpty() || title.trim().isNotEmpty(),
                        modifier = Modifier.testTag("save_note_button")
                    ) {
                        Text("Simpan")
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 3: FINANCE (MONEY MANAGEMENT)
// ==========================================
@Composable
fun FinanceScreen(viewModel: MainViewModel) {
    val txList by viewModel.transactions.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    val totalIncome = txList.filter { it.type == "INCOME" }.sumOf { it.amount }
    val totalExpense = txList.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    val balance = totalIncome - totalExpense

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Balance Overview Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Total Saldo Bersih", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Rp $balance",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = Color.Green, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Pemasukan", fontSize = 12.sp)
                            }
                            Text("Rp $totalIncome", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = Color.Red, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Pengeluaran", fontSize = 12.sp)
                            }
                            Text("Rp $totalExpense", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                }
            }
        }

        // Custom Graphics Analytics (Canvas Chart)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Analitik Keuangan", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    if (txList.isEmpty()) {
                        Text(
                            "Belum ada data visualisasi",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            // Render two solid Canvas bars to represent Income vs Expense
                            val maxAmount = maxOf(totalIncome, totalExpense, 1.0)
                            val incomeHeightRatio = (totalIncome / maxAmount).toFloat()
                            val expenseHeightRatio = (totalExpense / maxAmount).toFloat()

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Canvas(modifier = Modifier.size(width = 60.dp, height = 110.dp)) {
                                    val barHeight = size.height * incomeHeightRatio
                                    drawRect(
                                        color = Color(0xFF4CAF50),
                                        topLeft = androidx.compose.ui.geometry.Offset(0f, size.height - barHeight),
                                        size = androidx.compose.ui.geometry.Size(size.width, barHeight)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Masuk", fontSize = 12.sp)
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Canvas(modifier = Modifier.size(width = 60.dp, height = 110.dp)) {
                                    val barHeight = size.height * expenseHeightRatio
                                    drawRect(
                                        color = Color(0xFFE57373),
                                        topLeft = androidx.compose.ui.geometry.Offset(0f, size.height - barHeight),
                                        size = androidx.compose.ui.geometry.Size(size.width, barHeight)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Keluar", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // Transactions list section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Log Transaksi", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.testTag("add_transaction_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Catat")
                }
            }
        }

        if (txList.isEmpty()) {
            item {
                Text(
                    "Catatan transaksi harian masih kosong.",
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        } else {
            items(txList) { tx ->
                TransactionItemRow(tx, viewModel)
            }
        }
    }

    if (showAddDialog) {
        AddTransactionDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { type, amount, category, note ->
                viewModel.addTransaction(type, amount, category, note, System.currentTimeMillis())
                showAddDialog = false
            }
        )
    }
}

@Composable
fun TransactionItemRow(tx: FinanceTransaction, viewModel: MainViewModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Card(
                    shape = CircleShape,
                    colors = CardDefaults.cardColors(
                        containerColor = if (tx.type == "INCOME") Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                    ),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (tx.type == "INCOME") Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                            contentDescription = null,
                            tint = if (tx.type == "INCOME") Color(0xFF2E7D32) else Color(0xFFC62828),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = tx.category, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    if (tx.note.isNotEmpty()) {
                        Text(text = tx.note, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    Text(text = sdf.format(Date(tx.date)), fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${if (tx.type == "INCOME") "+" else "-"} Rp ${tx.amount}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = if (tx.type == "INCOME") Color(0xFF2E7D32) else Color(0xFFC62828)
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = { viewModel.deleteTransaction(tx) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun AddTransactionDialog(onDismiss: () -> Unit, onConfirm: (String, Double, String, String) -> Unit) {
    var type by remember { mutableStateOf("EXPENSE") }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.padding(16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Pencatatan Keuangan", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(bottom = 12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = type == "EXPENSE", onClick = { type = "EXPENSE" }, label = { Text("Pengeluaran") })
                    FilterChip(selected = type == "INCOME", onClick = { type = "INCOME" }, label = { Text("Pemasukan") })
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Jumlah (Rupiah)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("tx_amount_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Kategori (Contoh: Makanan, Gaji)") },
                    modifier = Modifier.fillMaxWidth().testTag("tx_category_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Catatan Detail") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Batal") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val doubleAmount = amount.toDoubleOrNull() ?: 0.0
                            if (doubleAmount > 0 && category.trim().isNotEmpty()) {
                                onConfirm(type, doubleAmount, category, note)
                            }
                        },
                        enabled = (amount.toDoubleOrNull() ?: 0.0) > 0 && category.trim().isNotEmpty(),
                        modifier = Modifier.testTag("submit_tx_button")
                    ) {
                        Text("Simpan")
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 4: CALCULATOR INTERNAL
// ==========================================
@Composable
fun CalculatorScreen() {
    var equationText by remember { mutableStateOf("") }
    var resultText by remember { mutableStateOf("0") }
    val context = LocalContext.current

    val keys = listOf(
        listOf("C", "(", ")", "/"),
        listOf("7", "8", "9", "*"),
        listOf("4", "5", "6", "-"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "Copy", "=")
    )

    fun evaluateSimpleEquation(eq: String): Double {
        return try {
            // Evaluates simple expressions securely
            val clean = eq.replace(" ", "")
            var currentNumber = ""
            var currentOp = '+'
            var total = 0.0
            var i = 0
            while (i < clean.length) {
                val c = clean[i]
                if (c.isDigit() || c == '.') {
                    currentNumber += c
                }
                if (!c.isDigit() && c != '.' || i == clean.length - 1) {
                    val num = currentNumber.toDoubleOrNull() ?: 0.0
                    when (currentOp) {
                        '+' -> total += num
                        '-' -> total -= num
                        '*' -> total *= num
                        '/' -> if (num != 0.0) total /= num
                    }
                    currentOp = c
                    currentNumber = ""
                }
                i++
            }
            total
        } catch (e: Exception) {
            0.0
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Output display
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.3f),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
                Text(text = equationText, fontSize = 20.sp, color = MaterialTheme.colorScheme.outline)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = resultText, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Grid buttons
        Column(
            modifier = Modifier.weight(0.7f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            keys.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { char ->
                        Button(
                            onClick = {
                                when (char) {
                                    "C" -> {
                                        equationText = ""
                                        resultText = "0"
                                    }
                                    "=" -> {
                                        if (equationText.isNotEmpty()) {
                                            val finalResult = evaluateSimpleEquation(equationText)
                                            resultText = finalResult.toString()
                                        }
                                    }
                                    "Copy" -> {
                                        val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                        val clipData = android.content.ClipData.newPlainText("calc_result", resultText)
                                        clipboardManager.setPrimaryClip(clipData)
                                    }
                                    else -> {
                                        equationText += char
                                        resultText = evaluateSimpleEquation(equationText).toString()
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.2f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when (char) {
                                    "C" -> MaterialTheme.colorScheme.errorContainer
                                    "=", "Copy" -> MaterialTheme.colorScheme.primaryContainer
                                    "/", "*", "-", "+" -> MaterialTheme.colorScheme.secondaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                },
                                contentColor = when (char) {
                                    "C" -> MaterialTheme.colorScheme.onErrorContainer
                                    "=", "Copy" -> MaterialTheme.colorScheme.onPrimaryContainer
                                    "/", "*", "-", "+" -> MaterialTheme.colorScheme.onSecondaryContainer
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(text = char, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 5: INVOICE MAKER
// ==========================================
@Composable
fun InvoiceScreen(viewModel: MainViewModel) {
    val invoiceList by viewModel.invoices.collectAsStateWithLifecycle()
    var showCreateScreen by remember { mutableStateOf(false) }
    val context = LocalContext.current

    if (showCreateScreen) {
        CreateInvoiceForm(
            onDismiss = { showCreateScreen = false },
            onSubmit = { invoice ->
                viewModel.addInvoice(invoice)
                showCreateScreen = false
            }
        )
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
            if (invoiceList.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ReceiptLong,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Belum ada data Invoice",
                        color = MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { showCreateScreen = true }) {
                        Text("Buat Invoice Baru")
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Riwayat Invoice", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Button(onClick = { showCreateScreen = true }) {
                            Text("Buat Baru")
                        }
                    }

                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(invoiceList) { invoice ->
                            InvoiceCard(invoice, viewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InvoiceCard(invoice: Invoice, viewModel: MainViewModel) {
    val context = LocalContext.current
    val subtotal = invoice.items.sumOf { it.price * it.quantity }
    val tax = subtotal * (invoice.taxRate / 100.0)
    val totalAmount = subtotal + tax - invoice.discount

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = invoice.invoiceNumber,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (invoice.isPaid) "LUNAS" else "BELUM LUNAS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (invoice.isPaid) Color(0xFF2E7D32) else Color(0xFFC62828),
                    modifier = Modifier
                        .background(
                            color = if (invoice.isPaid) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                            shape = RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Klien: ${invoice.clientName}", fontSize = 14.sp)
            Text(text = "Total Tagihan: Rp $totalAmount", fontWeight = FontWeight.Bold, fontSize = 15.sp)

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // PDF Export action
                OutlinedButton(
                    onClick = { viewModel.exportInvoicePdf(context, invoice) },
                    modifier = Modifier.testTag("export_pdf_button_${invoice.id}")
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Bagikan PDF")
                }

                Row {
                    if (!invoice.isPaid) {
                        TextButton(
                            onClick = {
                                viewModel.updateInvoice(invoice.copy(isPaid = true))
                                viewModel.showStatus("Status Invoice diubah ke Lunas")
                            }
                        ) {
                            Text("Tandai Lunas")
                        }
                    }
                    IconButton(onClick = { viewModel.deleteInvoice(invoice) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
fun CreateInvoiceForm(onDismiss: () -> Unit, onSubmit: (Invoice) -> Unit) {
    var invoiceNum by remember { mutableStateOf("INV-${System.currentTimeMillis() % 10000}") }
    var clientName by remember { mutableStateOf("") }
    var clientEmail by remember { mutableStateOf("") }
    var clientAddress by remember { mutableStateOf("") }
    var taxRate by remember { mutableStateOf("") }
    var discount by remember { mutableStateOf("") }

    // Dynamic Items builder inside Invoice Form
    var itemName by remember { mutableStateOf("") }
    var itemPrice by remember { mutableStateOf("") }
    var itemQty by remember { mutableStateOf("") }
    val itemsList = remember { mutableStateListOf<InvoiceItem>() }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Pembuat Invoice Baru", fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.padding(bottom = 12.dp))
        }

        item {
            OutlinedTextField(
                value = invoiceNum,
                onValueChange = { invoiceNum = it },
                label = { Text("Nomor Invoice") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = clientName,
                onValueChange = { clientName = it },
                label = { Text("Nama Klien") },
                modifier = Modifier.fillMaxWidth().testTag("client_name_input")
            )
        }

        item {
            OutlinedTextField(
                value = clientEmail,
                onValueChange = { clientEmail = it },
                label = { Text("Email Klien") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = clientAddress,
                onValueChange = { clientAddress = it },
                label = { Text("Alamat Klien") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = taxRate,
                onValueChange = { taxRate = it },
                label = { Text("Pajak (%)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = discount,
                onValueChange = { discount = it },
                label = { Text("Potongan Harga Flat (Rupiah)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Section to add multiple items dynamically
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Tambahkan Item Rincian", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = itemName,
                        onValueChange = { itemName = it },
                        label = { Text("Nama Item") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = itemPrice,
                            onValueChange = { itemPrice = it },
                            label = { Text("Harga") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = itemQty,
                            onValueChange = { itemQty = it },
                            label = { Text("Jumlah") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            val price = itemPrice.toDoubleOrNull() ?: 0.0
                            val qty = itemQty.toIntOrNull() ?: 0
                            if (itemName.isNotEmpty() && price > 0 && qty > 0) {
                                itemsList.add(InvoiceItem(itemName, price, qty))
                                itemName = ""
                                itemPrice = ""
                                itemQty = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Tambahkan Item")
                    }
                }
            }
        }

        // Render added items summary inside form
        if (itemsList.isNotEmpty()) {
            item {
                Text("Daftar Item Ditambahkan:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            items(itemsList) { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("- ${item.name} (${item.quantity}x) Rp ${item.price}", fontSize = 14.sp)
                    IconButton(onClick = { itemsList.remove(item) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus Item", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        // Action Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) { Text("Batal") }
                Spacer(modifier = Modifier.width(12.dp))
                Button(
                    onClick = {
                        val invoice = Invoice(
                            invoiceNumber = invoiceNum,
                            clientName = clientName,
                            clientEmail = clientEmail,
                            clientAddress = clientAddress,
                            issueDate = System.currentTimeMillis(),
                            dueDate = System.currentTimeMillis() + (7 * 24 * 60 * 60 * 1000L), // default 7 days due
                            items = itemsList.toList(),
                            taxRate = taxRate.toDoubleOrNull() ?: 0.0,
                            discount = discount.toDoubleOrNull() ?: 0.0,
                            isPaid = false
                        )
                        onSubmit(invoice)
                    },
                    enabled = clientName.trim().isNotEmpty() && itemsList.isNotEmpty()
                ) {
                    Text("Simpan Invoice")
                }
            }
        }
    }
}

// ==========================================
// SCREEN 6: HABIT TRACKER (VISUAL CALENDAR)
// ==========================================
@Composable
fun HabitScreen(viewModel: MainViewModel) {
    val habitsList by viewModel.habits.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        if (habitsList.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Belum ada Habit yang didaftarkan",
                    color = MaterialTheme.colorScheme.outline
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { showAddDialog = true }) {
                    Text("Tambahkan Habit")
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Daftar Kebiasaan (Habits)", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Button(onClick = { showAddDialog = true }) {
                        Text("Tambah Habit")
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(habitsList) { habit ->
                        HabitItemCard(habit, viewModel)
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddHabitDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name ->
                viewModel.addHabit(name, "Daily")
                showAddDialog = false
            }
        )
    }
}

@Composable
fun HabitItemCard(habit: Habit, viewModel: MainViewModel) {
    var showCalendar by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = habit.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Whatshot, contentDescription = "Streak", tint = Color(0xFFFF5722), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Streak: ${habit.streak} hari", fontWeight = FontWeight.Bold, color = Color(0xFFFF5722), fontSize = 14.sp)
                    }
                }

                Row {
                    val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                    val isCompletedToday = habit.history.contains(todayStr)
                    Button(
                        onClick = { viewModel.toggleHabitDate(habit, todayStr) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCompletedToday) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(if (isCompletedToday) Icons.Default.Check else Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isCompletedToday) "Selesai" else "Centang")
                    }

                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = { viewModel.deleteHabit(habit) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = { showCalendar = !showCalendar },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(if (showCalendar) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (showCalendar) "Sembunyikan Kalender" else "Lihat Visual Kalender Bulanan")
            }

            if (showCalendar) {
                Spacer(modifier = Modifier.height(12.dp))
                HabitVisualCalendar(habit = habit, onDateToggle = { dateStr ->
                    viewModel.toggleHabitDate(habit, dateStr)
                })
            }
        }
    }
}

@Composable
fun HabitVisualCalendar(habit: Habit, onDateToggle: (String) -> Unit) {
    // Basic calendar helper logic for current month
    val cal = Calendar.getInstance()
    val sdfMonth = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    val monthTitle = sdfMonth.format(cal.time)

    val currentMonthIdx = cal.get(Calendar.MONTH)
    val currentYear = cal.get(Calendar.YEAR)

    // Set to 1st of current month
    cal.set(Calendar.DAY_OF_MONTH, 1)
    val startDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // 1 = Sunday, 2 = Monday...
    val totalDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

    // Offset count
    val offset = if (startDayOfWeek == Calendar.SUNDAY) 6 else startDayOfWeek - 2

    val daysLabel = listOf("S", "S", "R", "K", "J", "S", "M")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text(
            text = monthTitle,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.primary
        )

        // Headers row
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            daysLabel.forEach { day ->
                Text(text = day, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Weeks & Days Grid builder
        val totalCells = offset + totalDays
        var currentCell = 0

        while (currentCell < totalCells) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                for (col in 0..6) {
                    if (currentCell >= offset && (currentCell - offset) < totalDays) {
                        val dayNum = currentCell - offset + 1
                        val formatSdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        val checkCal = Calendar.getInstance().apply {
                            set(Calendar.YEAR, currentYear)
                            set(Calendar.MONTH, currentMonthIdx)
                            set(Calendar.DAY_OF_MONTH, dayNum)
                        }
                        val cellDateStr = formatSdf.format(checkCal.time)
                        val isCompleted = habit.history.contains(cellDateStr)

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(
                                    color = if (isCompleted) Color(0xFF2E7D32) else Color.Transparent
                                )
                                .clickable { onDateToggle(cellDateStr) }
                        ) {
                            Text(
                                text = dayNum.toString(),
                                fontSize = 12.sp,
                                color = if (isCompleted) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (isCompleted) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    } else {
                        // Empty spacer cell
                        Spacer(modifier = Modifier.size(32.dp))
                    }
                    currentCell++
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
fun AddHabitDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var habitName by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.padding(16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Daftar Kebiasaan Baru", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(bottom = 12.dp))

                OutlinedTextField(
                    value = habitName,
                    onValueChange = { habitName = it },
                    label = { Text("Nama Kebiasaan") },
                    modifier = Modifier.fillMaxWidth().testTag("habit_name_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Batal") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { if (habitName.trim().isNotEmpty()) onConfirm(habitName) },
                        enabled = habitName.trim().isNotEmpty(),
                        modifier = Modifier.testTag("submit_habit_button")
                    ) {
                        Text("Simpan")
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 7: SETTINGS SCREEN
// ==========================================
@Composable
fun SettingsScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val strings by viewModel.strings.collectAsStateWithLifecycle()
    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    val currentLang by viewModel.appLanguage.collectAsStateWithLifecycle()
    val currentAccent by viewModel.appAccent.collectAsStateWithLifecycle()

    var reminderTitle by remember { mutableStateOf("") }
    var reminderMsg by remember { mutableStateOf("") }
    var delayMin by remember { mutableStateOf("1") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // --- 1. APPEARANCE & THEME MODE ---
        item {
            Text(
                text = strings.appearance,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isDarkTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        Column {
                            Text(strings.themeMode, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(
                                if (isDarkTheme) strings.darkMode else strings.lightMode,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    Switch(
                        checked = isDarkTheme,
                        onCheckedChange = { viewModel.toggleTheme() },
                        modifier = Modifier.testTag("dark_mode_switch")
                    )
                }
            }
        }

        // --- 2. ACCENT COLOR SELECTION ---
        item {
            Text(
                text = strings.accentColor,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Pilih aksen warna tema favorit untuk mempercantik aplikasi:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (rowAccents in AppAccent.values().toList().chunked(2)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                for (accent in rowAccents) {
                                    val isSelected = accent == currentAccent
                                    val displayName = when (currentLang) {
                                        AppLanguage.ID -> accent.displayNameId
                                        AppLanguage.EN -> accent.displayNameEn
                                        AppLanguage.JA -> accent.displayNameJa
                                    }

                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { viewModel.setAccent(accent) },
                                        label = {
                                            Text(
                                                text = displayName,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                fontSize = 13.sp
                                            )
                                        },
                                        leadingIcon = {
                                            Box(
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clip(CircleShape)
                                                    .background(accent.primary)
                                            )
                                        },
                                        trailingIcon = if (isSelected) {
                                            {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        } else null,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowAccents.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- 3. LANGUAGE SELECTION (ID, EN, JA) ---
        item {
            Text(
                text = strings.selectLanguage,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (language in AppLanguage.values()) {
                        val isSelected = language == currentLang
                        OutlinedCard(
                            onClick = { viewModel.setLanguage(language) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            colors = CardDefaults.outlinedCardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = language.label,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 14.sp
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- 4. LOCAL REMINDER TESTER ---
        item {
            Text(
                text = strings.reminderSettings,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Jadwalkan alarm pengujian lokal di perangkat. Alarm akan menembakkan push notifikasi sistem.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = reminderTitle,
                        onValueChange = { reminderTitle = it },
                        label = { Text("Judul Notifikasi") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = reminderMsg,
                        onValueChange = { reminderMsg = it },
                        label = { Text("Isi Pesan") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = delayMin,
                        onValueChange = { delayMin = it },
                        label = { Text("Jeda (Menit)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val mins = delayMin.toIntOrNull() ?: 1
                            if (reminderTitle.isNotEmpty() && reminderMsg.isNotEmpty()) {
                                viewModel.scheduleReminder(context, reminderTitle, reminderMsg, mins)
                            }
                        },
                        enabled = reminderTitle.isNotEmpty() && reminderMsg.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(strings.testReminder)
                    }
                }
            }
        }

        // --- 5. DONATE / TRAKTEER ---
        item {
            Text(
                text = strings.donateTitle,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Dukung Pengembangan Aplikasi ☕",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.donateDesc,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.openDonateUrl(context) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Trakteer Sekarang", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // --- 6. APP INFO ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(strings.appInfo, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(strings.version, fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                }
            }
        }
    }
}

// ==========================================
// SCREEN 8: DATA EXPORT & IMPORT (JSON/PDF/CSV)
// ==========================================
@Composable
fun ExportImportScreen(viewModel: MainViewModel, filePickerLauncher: androidx.activity.result.ActivityResultLauncher<String>) {
    val context = LocalContext.current
    val invoiceList by viewModel.invoices.collectAsStateWithLifecycle()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Manajemen Cadangan & Ekspor", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }

        // Cadangan JSON
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Cadangan JSON (Backup & Restore)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Ekspor seluruh database lokal Anda menjadi berkas cadangan JSON tunggal. Anda bisa memulihkannya kembali kapan saja.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { viewModel.exportBackupJson(context) },
                            modifier = Modifier.weight(1f).testTag("json_backup_export_button")
                        ) {
                            Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Cadangkan JSON")
                        }

                        OutlinedButton(
                            onClick = { filePickerLauncher.launch("application/json") },
                            modifier = Modifier.weight(1f).testTag("json_backup_import_button")
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pulihkan JSON")
                        }
                    }
                }
            }
        }

        // Laporan Keuangan PDF & CSV
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Laporan Keuangan Ekspor", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Ekspor laporan ringkasan transaksi keuangan lokal Anda ke format PDF yang siap cetak atau CSV untuk Excel.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { viewModel.exportFinanceReportPdf(context) },
                            modifier = Modifier.weight(1f).testTag("export_finance_pdf")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Unduh PDF")
                        }

                        OutlinedButton(
                            onClick = { viewModel.exportTransactionsCsv(context) },
                            modifier = Modifier.weight(1f).testTag("export_finance_csv")
                        ) {
                            Icon(Icons.Default.GridOn, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Unduh CSV")
                        }
                    }
                }
            }
        }

        // Ekspor Invoice PDF
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Ekspor Invoice Pelanggan", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Render PDF profesional dari invoice pelanggan yang tersimpan secara lokal dan langsung bagikan.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    if (invoiceList.isEmpty()) {
                        Text(
                            "Belum ada data Invoice yang tersimpan",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.outline,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                        )
                    } else {
                        invoiceList.forEach { invoice ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = invoice.invoiceNumber, fontWeight = FontWeight.Bold)
                                    Text(text = "Klien: ${invoice.clientName}", fontSize = 12.sp)
                                }
                                IconButton(onClick = { viewModel.exportInvoicePdf(context, invoice) }) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = "Ekspor", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}
