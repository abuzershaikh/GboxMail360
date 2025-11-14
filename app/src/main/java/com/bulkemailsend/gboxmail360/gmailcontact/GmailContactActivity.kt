package com.bulkemailsend.gboxmail360.gmailcontact

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.bulkemailsend.gboxmail360.data.Contact
import com.bulkemailsend.gboxmail360.data.ContactList
import com.bulkemailsend.gboxmail360.data.Contact_
import com.bulkemailsend.gboxmail360.data.ObjectBoxManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import androidx.activity.enableEdgeToEdge

class GmailContactActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // Make layout edge-to-edge

        try {
            val store = ObjectBoxManager.store
            android.util.Log.d("GmailContactActivity", "ObjectBox store is ready")
        } catch (e: Exception) {
            android.util.Log.e("GmailContactActivity", "ObjectBox not initialized!", e)
            Toast.makeText(this, "Database error: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        setContent {
            GmailContactTheme {
                GmailContactScreen()
            }
        }
    }
}

@Composable
fun GmailContactTheme(content: @Composable () -> Unit) {
    val colorScheme = darkColorScheme(
        primary = Color(0xFF6C5CE7),
        secondary = Color(0xFF00B4DB),
        tertiary = Color(0xFF0093E9),
        background = Color(0xFF0F1419),
        surface = Color(0xFF1A1F28)
    )

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GmailContactScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showAddEmailDialog by remember { mutableStateOf(false) }
    var showNameDialog by remember { mutableStateOf(false) }
    var pendingImportData by remember { mutableStateOf<Pair<String, List<Pair<String, String>>>?>(null) }
    var contactLists by remember { mutableStateOf<List<ContactList>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }

    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                scope.launch {
                    val data = parseFromCsv(context, uri)
                    if (data.isNotEmpty()) {
                        pendingImportData = "CSV" to data
                        showNameDialog = true
                    } else {
                        Toast.makeText(context, "No valid contacts found in CSV file.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    val excelLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                scope.launch {
                    val data = parseFromExcel(context, uri)
                    if (data.isNotEmpty()) {
                        pendingImportData = "Excel" to data
                        showNameDialog = true
                    } else {
                        Toast.makeText(context, "No valid contacts found in Excel file.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        contactLists = loadContactLists()
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Email,
                                contentDescription = null,
                                modifier = Modifier.size(28.dp),
                                tint = Color.White
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("ContactHub", fontWeight = FontWeight.Bold)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF6C5CE7),
                        titleContentColor = Color.White
                    )
                )
                SearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 12.dp)
                )
            }
        },
        containerColor = Color(0xFF0F1419)
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            item {
                SectionHeader("Quick Import")
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GradientImportCard(
                        icon = Icons.Default.Description,
                        label = "CSV",
                        gradient = Brush.linearGradient(
                            colors = listOf(Color(0xFF667EEA), Color(0xFF764BA2))
                        ),
                        onClick = {
                            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                                type = "text/*"
                                addCategory(Intent.CATEGORY_OPENABLE)
                            }
                            csvLauncher.launch(intent)
                        }
                    )

                    GradientImportCard(
                        icon = Icons.Default.TableChart,
                        label = "Excel",
                        gradient = Brush.linearGradient(
                            colors = listOf(Color(0xFF00B4DB), Color(0xFF0093E9))
                        ),
                        onClick = {
                            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                                type = "*/*"
                                putExtra(Intent.EXTRA_MIME_TYPES, arrayOf(
                                    "application/vnd.ms-excel",
                                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                                ))
                                addCategory(Intent.CATEGORY_OPENABLE)
                            }
                            excelLauncher.launch(intent)
                        }
                    )

                    GradientImportCard(
                        icon = Icons.Default.Edit,
                        label = "Manual",
                        gradient = Brush.linearGradient(
                            colors = listOf(Color(0xFFF093FB), Color(0xFFF5576C))
                        ),
                        onClick = { showAddEmailDialog = true }
                    )
                }
            }

            item {
                StatsCard(contactLists)
            }

            item {
                SectionHeader("Your Contact Lists (${contactLists.size})")
            }

            val filteredLists = contactLists.filter {
                it.name.contains(searchQuery, ignoreCase = true)
            }

            if (filteredLists.isEmpty() && searchQuery.isEmpty()) {
                item { EmptyStateCard() }
            } else {
                items(filteredLists) { contactList ->
                    ExpandableContactListItem(
                        contactList = contactList,
                        onDelete = {
                            scope.launch {
                                deleteContactList(contactList)
                                contactLists = loadContactLists()
                            }
                        }
                    )
                }
            }

            item {
                Spacer(Modifier.height(16.dp))
                FooterCard()
                Spacer(Modifier.height(16.dp))
            }
        }
    }


    if (showAddEmailDialog) {
        AddEmailDialog(
            onDismiss = { showAddEmailDialog = false },
            onSave = { listName, emails ->
                scope.launch {
                    saveManualEmails(listName, emails.map { it to "" })
                    contactLists = loadContactLists()
                    showAddEmailDialog = false
                }
            }
        )
    }

    if (showNameDialog && pendingImportData != null) {
        ListNameDialog(
            importType = pendingImportData!!.first,
            onDismiss = {
                showNameDialog = false
                pendingImportData = null
            },
            onSave = { listName ->
                scope.launch {
                    saveManualEmails(listName, pendingImportData!!.second)
                    contactLists = loadContactLists()
                    showNameDialog = false
                    pendingImportData = null
                }
            }
        )
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
    )
}

@Composable
fun FooterCard() {
    Text(
        text = "ContactHub v1.0 • Made with ❤️",
        fontSize = 12.sp,
        color = Color.Gray,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        textAlign = TextAlign.Center
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .height(52.dp),
        leadingIcon = {
            Icon(Icons.Default.Search, null, tint = Color(0xFF6C5CE7), modifier = Modifier.size(20.dp))
        },
        trailingIcon = if (query.isNotEmpty()) {
            {
                Icon(
                    Icons.Default.Close,
                    null,
                    modifier = Modifier
                        .clickable { onQueryChange("") }
                        .size(20.dp),
                    tint = Color(0xFF6C5CE7)
                )
            }
        } else null,
        placeholder = { Text("Search lists...", color = Color.Gray, fontSize = 14.sp) },
        singleLine = true,
        shape = RoundedCornerShape(50),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color(0xFF1A1F28),
            unfocusedContainerColor = Color(0xFF1A1F28),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = Color(0xFF6C5CE7),
            unfocusedBorderColor = Color(0xFF2A2F38),
            focusedLabelColor = Color(0xFF6C5CE7),
            unfocusedLabelColor = Color.Gray
        ),
        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp)
    )
}

@Composable
fun GradientImportCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    gradient: Brush,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .size(110.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    modifier = Modifier.size(44.dp),
                    tint = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
fun StatsCard(contactLists: List<ContactList>) {
    val totalContacts = contactLists.sumOf { it.totalContacts }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1F28))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF6C5CE7).copy(alpha = 0.2f),
                            Color(0xFF00B4DB).copy(alpha = 0.2f)
                        )
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem(
                    icon = Icons.Default.Folder,
                    label = "Lists",
                    value = contactLists.size.toString(),
                    color = Color(0xFF6C5CE7)
                )
                Divider(
                    modifier = Modifier
                        .width(1.dp)
                        .height(60.dp),
                    color = Color(0xFF2A2F38)
                )
                StatItem(
                    icon = Icons.Default.Person,
                    label = "Contacts",
                    value = totalContacts.toString(),
                    color = Color(0xFF00B4DB)
                )
            }
        }
    }
}

@Composable
fun StatItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,

    ) {
        Icon(
            icon,
            contentDescription = label,
            modifier = Modifier.size(28.dp),
            tint = color
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = value,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color.Gray
        )
    }
}

@Composable
fun EmptyStateCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1F28))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.Folder,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = Color(0xFF6C5CE7)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                "No contact lists yet",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Import or create your first contact list to get started",
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ExpandableContactListItem(
    contactList: ContactList,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var contacts by remember { mutableStateOf<List<Contact>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val onExpandToggle = {
        expanded = !expanded
        if (expanded && contacts.isEmpty() && !isLoading) {
            isLoading = true
            scope.launch {
                contacts = loadContactsForList(contactList.id)
                isLoading = false
            }
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1F28))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onExpandToggle() }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = contactList.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${contactList.totalContacts} contacts",
                            fontSize = 13.sp,
                            color = Color(0xFF6C5CE7),
                            fontWeight = FontWeight.SemiBold
                        )
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(Color(0xFF2A2F38), RoundedCornerShape(3.dp))
                        )
                        Text(
                            text = if (expanded) "Expanded" else "Click to expand",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }

                Row {
                    IconButton(onClick = { onExpandToggle() }) {
                        Icon(
                            imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = if (expanded) "Collapse" else "Expand",
                            tint = Color(0xFF6C5CE7),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = Color(0xFFF5576C),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                ) {
                    Divider(color = Color(0xFF2A2F38), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    if (isLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = Color(0xFF6C5CE7),
                                modifier = Modifier.size(40.dp),
                                strokeWidth = 3.dp
                            )
                        }
                    } else if (contacts.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No contacts in this list",
                                color = Color.Gray,
                                fontSize = 14.sp
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 320.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF0F1419))
                        ) {
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                items(contacts) { contact ->
                                    ContactItemRow(contact)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        DeleteConfirmationDialog(
            listName = contactList.name,
            contactCount = contactList.totalContacts,
            onConfirm = {
                showDeleteConfirm = false
                onDelete()
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}

@Composable
fun ContactItemRow(contact: Contact) {
    val avatarColors = listOf(
        Color(0xFF6C5CE7), Color(0xFF00B4DB), Color(0xFFF093FB),
        Color(0xFF0093E9), Color(0xFFF5576C)
    )
    val colorIndex = contact.email.hashCode() % avatarColors.size
    val avatarColor = avatarColors[if (colorIndex < 0) -colorIndex else colorIndex]

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
            .background(Color(0xFF0F1419).copy(alpha = 0.5f), RoundedCornerShape(10.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(avatarColor, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = (contact.name.firstOrNull() ?: contact.email.firstOrNull())?.uppercase() ?: "?",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            if (contact.name.isNotBlank()) {
                Text(
                    text = contact.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Spacer(Modifier.height(2.dp))
            }
            Text(
                text = contact.email,
                fontSize = 12.sp,
                color = Color(0xFF6C5CE7),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            Icons.Default.Mail,
            contentDescription = "Email contact",
            modifier = Modifier.size(22.dp),
            tint = Color(0xFF00B4DB)
        )
    }
}

@Composable
fun ListNameDialog(
    importType: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var listName by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1F28))
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = "Name Your $importType List",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = listName,
                    onValueChange = { listName = it },
                    label = { Text("List Name", color = Color.Gray) },
                    placeholder = { Text("e.g., Marketing Team") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF0F1419),
                        unfocusedContainerColor = Color(0xFF0F1419),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF6C5CE7)
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = Color.Gray)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (listName.isNotBlank()) {
                                onSave(listName)
                            }
                        },
                        enabled = listName.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF6C5CE7),
                            disabledContainerColor = Color(0xFF2A2F38)
                        ),
                        modifier = Modifier.clip(RoundedCornerShape(8.dp))
                    ) {
                        Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun DeleteConfirmationDialog(
    listName: String,
    contactCount: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f) // Increased width
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1F28))
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .background(Color(0xFFF5576C).copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        modifier = Modifier.size(36.dp),
                        tint = Color(0xFFF5576C)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Delete List?",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Are you sure you want to delete \"$listName\"? This will remove $contactCount contact(s). This action cannot be undone.",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2A2F38)
                        )
                    ) {
                        Text("Cancel", color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onConfirm,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF5576C)
                        )
                    ) {
                        Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun AddEmailDialog(
    onDismiss: () -> Unit,
    onSave: (String, List<String>) -> Unit
) {
    var listName by remember { mutableStateOf("") }
    var emailText by remember { mutableStateOf("") }
    var validEmailCount by remember { mutableStateOf(0) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1F28))
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = "Add Email List",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = listName,
                    onValueChange = { listName = it },
                    label = { Text("List Name", color = Color.Gray) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF0F1419),
                        unfocusedContainerColor = Color(0xFF0F1419),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF6C5CE7),
                        unfocusedBorderColor = Color(0xFF2A2F38)
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = emailText,
                    onValueChange = {
                        emailText = it
                        validEmailCount = it.split("\n")
                            .map { email -> email.trim() }
                            .filter { email -> email.isNotBlank() && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() }
                            .size
                    },
                    label = { Text("Emails (one per line)", color = Color.Gray) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    maxLines = 10,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF0F1419),
                        unfocusedContainerColor = Color(0xFF0F1419),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF6C5CE7),
                        unfocusedBorderColor = Color(0xFF2A2F38)
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (validEmailCount > 0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF6C5CE7).copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF6C5CE7),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "$validEmailCount valid email(s) found",
                            fontSize = 12.sp,
                            color = Color(0xFF6C5CE7),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.height(44.dp)
                    ) {
                        Text("Cancel", color = Color.Gray, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            if (listName.isNotBlank() && emailText.isNotBlank()) {
                                val emails = emailText.split("\n")
                                    .map { it.trim() }
                                    .filter { it.isNotBlank() && android.util.Patterns.EMAIL_ADDRESS.matcher(it).matches() }
                                if (emails.isNotEmpty()) {
                                    onSave(listName, emails)
                                }
                            }
                        },
                        enabled = listName.isNotBlank() && validEmailCount > 0,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF6C5CE7),
                            disabledContainerColor = Color(0xFF2A2F38)
                        ),
                        modifier = Modifier
                            .height(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Add List", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}


// Helper Functions (same as before)
suspend fun loadContactLists(): List<ContactList> = withContext(Dispatchers.IO) {
    try {
        val box = ObjectBoxManager.store.boxFor(ContactList::class.java)
        box.all
    } catch (e: Exception) {
        android.util.Log.e("GmailContactActivity", "Error loading contact lists", e)
        emptyList()
    }
}

suspend fun loadContactsForList(listId: Long): List<Contact> = withContext(Dispatchers.IO) {
    try {
        val contactBox = ObjectBoxManager.store.boxFor(Contact::class.java)
        return@withContext contactBox.query(Contact_.contactListId.equal(listId)).build().find()
    } catch (e: Exception) {
        android.util.Log.e("GmailContactActivity", "Error loading contacts for list", e)
        return@withContext emptyList()
    }
}

suspend fun saveManualEmails(listName: String, contacts: List<Pair<String, String>>) = withContext(Dispatchers.IO) {
    val contactListBox = ObjectBoxManager.store.boxFor(ContactList::class.java)
    val contactBox = ObjectBoxManager.store.boxFor(Contact::class.java)

    val contactList = ContactList(
        name = listName,
        totalContacts = contacts.size
    )
    contactListBox.put(contactList)

    contacts.forEach { (email, name) ->
        val contact = Contact(email = email, name = name)
        contact.contactList.target = contactList
        contactBox.put(contact)
    }
}

suspend fun parseFromCsv(context: android.content.Context, uri: Uri): List<Pair<String, String>> = withContext(Dispatchers.IO) {
    try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val reader = BufferedReader(InputStreamReader(inputStream))
        val contacts = mutableListOf<Pair<String, String>>()
        val seenEmails = mutableSetOf<String>()

        reader.useLines { lines ->
            lines.forEach { line ->
                val parts = line.split(",").map { it.trim() }
                when {
                    parts.size >= 2 -> {
                        val email = parts.find { android.util.Patterns.EMAIL_ADDRESS.matcher(it).matches() }
                        val name = parts.find { it != email && it.isNotBlank() }
                        if (email != null && !seenEmails.contains(email.lowercase())) {
                            contacts.add(email to (name ?: ""))
                            seenEmails.add(email.lowercase())
                        }
                    }
                    parts.size == 1 && android.util.Patterns.EMAIL_ADDRESS.matcher(parts[0]).matches() -> {
                        val email = parts[0]
                        if (!seenEmails.contains(email.lowercase())) {
                            contacts.add(email to "")
                            seenEmails.add(email.lowercase())
                        }
                    }
                }
            }
        }
        contacts
    } catch (e: Exception) {
        android.util.Log.e("GmailContactActivity", "Error parsing CSV", e)
        emptyList()
    }
}

suspend fun parseFromExcel(context: android.content.Context, uri: Uri): List<Pair<String, String>> = withContext(Dispatchers.IO) {
    try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val workbook = org.apache.poi.ss.usermodel.WorkbookFactory.create(inputStream)
        val sheet = workbook.getSheetAt(0)
        val contacts = mutableListOf<Pair<String, String>>()
        val seenEmails = mutableSetOf<String>()

        for (row in sheet) {
            val cells = row.map { it.toString().trim() }
            val email = cells.find { android.util.Patterns.EMAIL_ADDRESS.matcher(it).matches() }
            val name = cells.find { it != email && it.isNotBlank() }

            if (email != null && !seenEmails.contains(email.lowercase())) {
                contacts.add(email to (name ?: ""))
                seenEmails.add(email.lowercase())
            }
        }

        workbook.close()
        contacts
    } catch (e: Exception) {
        android.util.Log.e("GmailContactActivity", "Error parsing Excel", e)
        emptyList()
    }
}

suspend fun deleteContactList(contactList: ContactList) = withContext(Dispatchers.IO) {
    val contactListBox = ObjectBoxManager.store.boxFor(ContactList::class.java)
    val contactBox = ObjectBoxManager.store.boxFor(Contact::class.java)

    val contactsToDelete = contactBox.query(Contact_.contactListId.equal(contactList.id)).build().find()
    contactBox.remove(contactsToDelete)

    contactListBox.remove(contactList)
}

