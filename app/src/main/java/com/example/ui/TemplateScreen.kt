package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DocumentTemplate
import com.example.data.model.DocumentTemplateRegistry
import com.example.data.model.TemplateCategory
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplateScreen(viewModel: MainViewModel) {
    val strings by viewModel.strings.collectAsStateWithLifecycle()
    var selectedCategoryFilter by remember { mutableStateOf<TemplateCategory?>(null) }
    var activeTemplate by remember { mutableStateOf<DocumentTemplate?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredTemplates = remember(selectedCategoryFilter, searchQuery) {
        DocumentTemplateRegistry.templates.filter { template ->
            val matchesCategory = selectedCategoryFilter == null || template.category == selectedCategoryFilter
            val matchesSearch = searchQuery.isEmpty() ||
                    template.title.contains(searchQuery, ignoreCase = true) ||
                    template.description.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // --- HERO HEADER ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.templatesTitle,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Template resmi Surat RT/RW, Undangan & Laporan Keuangan siap pakai.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // --- SEARCH BAR ---
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Cari surat atau laporan...", fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
            trailingIcon = if (searchQuery.isNotEmpty()) {
                {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            } else null,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )

        // --- HORIZONTALLY SCROLLABLE CATEGORY CHIPS ---
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                FilterChip(
                    selected = selectedCategoryFilter == null,
                    onClick = { selectedCategoryFilter = null },
                    label = { Text("Semua (${DocumentTemplateRegistry.templates.size})", fontSize = 12.sp) },
                    leadingIcon = if (selectedCategoryFilter == null) {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                    } else null
                )
            }

            item {
                FilterChip(
                    selected = selectedCategoryFilter == TemplateCategory.POPULATION,
                    onClick = { selectedCategoryFilter = TemplateCategory.POPULATION },
                    label = { Text("Surat RT/RW / Domisili", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.LocationCity,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                )
            }

            item {
                FilterChip(
                    selected = selectedCategoryFilter == TemplateCategory.INVITATION,
                    onClick = { selectedCategoryFilter = TemplateCategory.INVITATION },
                    label = { Text("Surat Undangan", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Mail,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                )
            }

            item {
                FilterChip(
                    selected = selectedCategoryFilter == TemplateCategory.FINANCIAL_REPORT,
                    onClick = { selectedCategoryFilter = TemplateCategory.FINANCIAL_REPORT },
                    label = { Text("Laporan Keuangan", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Assessment,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                )
            }
        }

        // --- TEMPLATE LIST ---
        if (filteredTemplates.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.FolderOff,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Tidak ada template surat yang cocok",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredTemplates, key = { it.id }) { template ->
                    TemplateItemCard(
                        template = template,
                        onSelect = { activeTemplate = template }
                    )
                }
            }
        }
    }

    // --- TEMPLATE EDITOR & PREVIEW DIALOG ---
    activeTemplate?.let { template ->
        TemplateEditorDialog(
            template = template,
            viewModel = viewModel,
            onDismiss = { activeTemplate = null }
        )
    }
}

@Composable
fun TemplateItemCard(
    template: DocumentTemplate,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val categoryText = when (template.category) {
                    TemplateCategory.POPULATION -> "Surat RT/RW"
                    TemplateCategory.INVITATION -> "Surat Undangan"
                    TemplateCategory.FINANCIAL_REPORT -> "Laporan Keuangan"
                }

                val categoryColor = when (template.category) {
                    TemplateCategory.POPULATION -> MaterialTheme.colorScheme.secondaryContainer
                    TemplateCategory.INVITATION -> MaterialTheme.colorScheme.primaryContainer
                    TemplateCategory.FINANCIAL_REPORT -> MaterialTheme.colorScheme.tertiaryContainer
                }

                val contentColor = when (template.category) {
                    TemplateCategory.POPULATION -> MaterialTheme.colorScheme.onSecondaryContainer
                    TemplateCategory.INVITATION -> MaterialTheme.colorScheme.onPrimaryContainer
                    TemplateCategory.FINANCIAL_REPORT -> MaterialTheme.colorScheme.onTertiaryContainer
                }

                val icon = when (template.category) {
                    TemplateCategory.POPULATION -> Icons.Default.LocationCity
                    TemplateCategory.INVITATION -> Icons.Default.Mail
                    TemplateCategory.FINANCIAL_REPORT -> Icons.Default.Assessment
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = categoryColor
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = contentColor
                        )
                        Text(
                            text = categoryText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = contentColor
                        )
                    }
                }

                Text(
                    text = "${template.fields.size} Parameter",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            Text(
                text = template.title,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = template.description,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.outline,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 16.sp
            )

            Button(
                onClick = onSelect,
                modifier = Modifier.align(Alignment.End),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.EditNote,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Gunakan Template", fontSize = 12.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplateEditorDialog(
    template: DocumentTemplate,
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val strings by viewModel.strings.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()

    val fieldValues = remember {
        mutableStateMapOf<String, String>().apply {
            template.fields.forEach { field ->
                put(field.id, field.defaultValue)
            }
        }
    }

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Form Input, 1: Live Preview

    val generatedText = remember(fieldValues.toMap()) {
        template.generateContent(fieldValues)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = template.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Lengkapi data lalu cetak atau salin surat.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Batal")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Auto-fill from Finance feature for Financial Reports
                if (template.category == TemplateCategory.FINANCIAL_REPORT) {
                    ElevatedButton(
                        onClick = {
                            var totalInc = 0.0
                            var totalExp = 0.0
                            transactions.forEach { tx ->
                                if (tx.type == "INCOME") totalInc += tx.amount else totalExp += tx.amount
                            }
                            val net = totalInc - totalExp

                            if (fieldValues.containsKey("total_income") || fieldValues.containsKey("gross_revenue") || fieldValues.containsKey("budget_received")) {
                                fieldValues["total_income"] = "Rp ${totalInc.toLong()}"
                                fieldValues["gross_revenue"] = "Rp ${totalInc.toLong()}"
                                fieldValues["budget_received"] = "Rp ${totalInc.toLong()}"
                            }
                            if (fieldValues.containsKey("total_expense") || fieldValues.containsKey("cogs") || fieldValues.containsKey("budget_used")) {
                                fieldValues["total_expense"] = "Rp ${totalExp.toLong()}"
                                fieldValues["cogs"] = "Rp ${totalExp.toLong()}"
                                fieldValues["budget_used"] = "Rp ${totalExp.toLong()}"
                            }
                            if (fieldValues.containsKey("ending_balance") || fieldValues.containsKey("net_profit") || fieldValues.containsKey("remaining_balance")) {
                                fieldValues["ending_balance"] = "Rp ${net.toLong()}"
                                fieldValues["net_profit"] = "Rp ${net.toLong()}"
                                fieldValues["remaining_balance"] = "Rp ${net.toLong()}"
                            }
                            viewModel.showStatus("Data Keuangan berhasil diisikan otomatis!")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.autoFillFinance, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // Tab Row (Form vs Preview)
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("1. Isi Form (${template.fields.size})", fontSize = 12.sp) },
                        icon = { Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("2. Pratinjau Surat", fontSize = 12.sp) },
                        icon = { Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Content View based on Tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (selectedTab == 0) {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(template.fields, key = { it.id }) { field ->
                                OutlinedTextField(
                                    value = fieldValues[field.id] ?: "",
                                    onValueChange = { fieldValues[field.id] = it },
                                    label = { Text(field.label, fontSize = 12.sp) },
                                    singleLine = !field.isMultiline,
                                    maxLines = if (field.isMultiline) 4 else 1,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }
                    } else {
                        Card(
                            modifier = Modifier.fillMaxSize(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            SelectionContainer {
                                LazyColumn(modifier = Modifier.padding(14.dp)) {
                                    item {
                                        Text(
                                            text = generatedText,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 12.sp,
                                            lineHeight = 18.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("Document Content", generatedText)
                            clipboard.setPrimaryClip(clip)
                            viewModel.showStatus(strings.copiedMsg)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.copyText, fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            viewModel.exportDocumentTemplatePdf(context, template.title, generatedText)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cetak PDF", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
