package com.bulkemailsend.gboxmail360.template

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.WebView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import com.bulkemailsend.gboxmail360.data.EmailTemplate
import com.bulkemailsend.gboxmail360.data.ObjectBoxManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TemplateEditorActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val templateId = intent.getLongExtra("TEMPLATE_ID", 0L)
        
        setContent {
            TemplateEditorScreen(
                templateId = templateId,
                onSaved = { finish() },
                onCancel = { finish() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplateEditorScreen(
    templateId: Long,
    onSaved: () -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    var templateName by remember { mutableStateOf("") }
    var htmlContent by remember { mutableStateOf("") }
    var attachmentUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var showPreview by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    // Load existing template if editing
    LaunchedEffect(templateId) {
        if (templateId > 0) {
            val template = loadTemplate(templateId)
            template?.let {
                templateName = it.name
                htmlContent = it.htmlContent
                // Load attachment URIs from paths
                val paths = it.attachmentPaths.split(",").filter { path -> path.isNotBlank() }
                attachmentUris = paths.map { Uri.parse(it) }
            }
        }
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        attachmentUris = attachmentUris + uris
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (templateId > 0) "Edit Template" else "New Template") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                ),
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showPreview = true }) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = "Preview",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = { showSaveDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = "Save",
                            tint = Color.White
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // HTML Editor
            Text(
                text = "HTML Content",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            OutlinedTextField(
                value = htmlContent,
                onValueChange = { htmlContent = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                placeholder = { Text("Paste your HTML code here...") },
                maxLines = 15
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Attachments Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Attachments",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    onClick = { filePicker.launch("*/*") }
                ) {
                    Icon(
                        imageVector = Icons.Default.AttachFile,
                        contentDescription = "Add Attachment"
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Files")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (attachmentUris.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No attachments added",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                attachmentUris.forEachIndexed { index, uri ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AttachFile,
                                    contentDescription = "File",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = uri.lastPathSegment ?: "File ${index + 1}",
                                    fontSize = 14.sp
                                )
                            }
                            IconButton(onClick = {
                                attachmentUris = attachmentUris.filterIndexed { i, _ -> i != index }
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Remove",
                                    tint = Color.Red
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Preview Dialog
    if (showPreview) {
        PreviewDialog(
            htmlContent = htmlContent,
            onDismiss = { showPreview = false }
        )
    }

    // Save Dialog
    if (showSaveDialog) {
        SaveTemplateDialog(
            currentName = templateName,
            onDismiss = { showSaveDialog = false },
            onSave = { name ->
                if (name.isNotBlank() && htmlContent.isNotBlank()) {
                    scope.launch {
                        isLoading = true
                        saveTemplate(
                            id = templateId,
                            name = name,
                            htmlContent = htmlContent,
                            attachmentUris = attachmentUris
                        )
                        isLoading = false
                        Toast.makeText(context, "Template saved!", Toast.LENGTH_SHORT).show()
                        onSaved()
                    }
                } else {
                    Toast.makeText(context, "Please enter name and HTML content", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}

@Composable
fun PreviewDialog(
    htmlContent: String,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.8f),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Preview",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Divider()

                AndroidView(
                    factory = { context ->
                        WebView(context).apply {
                            settings.javaScriptEnabled = true
                            settings.loadWithOverviewMode = true
                            settings.useWideViewPort = true
                        }
                    },
                    update = { webView ->
                        webView.loadDataWithBaseURL(
                            null,
                            htmlContent,
                            "text/html",
                            "UTF-8",
                            null
                        )
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun SaveTemplateDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var templateName by remember { mutableStateOf(currentName) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Save Template",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = templateName,
                    onValueChange = { templateName = it },
                    label = { Text("Template Name") },
                    placeholder = { Text("e.g., Welcome Email") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSave(templateName) },
                        enabled = templateName.isNotBlank()
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}

// Helper Functions
suspend fun loadTemplate(id: Long): EmailTemplate? = withContext(Dispatchers.IO) {
    try {
        val box = ObjectBoxManager.store.boxFor(EmailTemplate::class.java)
        box.get(id)
    } catch (e: Exception) {
        android.util.Log.e("TemplateEditorActivity", "Error loading template", e)
        null
    }
}

suspend fun saveTemplate(
    id: Long,
    name: String,
    htmlContent: String,
    attachmentUris: List<Uri>
) = withContext(Dispatchers.IO) {
    try {
        val box = ObjectBoxManager.store.boxFor(EmailTemplate::class.java)
        
        val attachmentPaths = attachmentUris.joinToString(",") { it.toString() }
        
        val template = if (id > 0) {
            box.get(id)?.apply {
                this.name = name
                this.htmlContent = htmlContent
                this.attachmentPaths = attachmentPaths
                this.updatedAt = System.currentTimeMillis()
            } ?: EmailTemplate(
                name = name,
                htmlContent = htmlContent,
                attachmentPaths = attachmentPaths
            )
        } else {
            EmailTemplate(
                name = name,
                htmlContent = htmlContent,
                attachmentPaths = attachmentPaths
            )
        }
        
        box.put(template)
    } catch (e: Exception) {
        android.util.Log.e("TemplateEditorActivity", "Error saving template", e)
    }
}
