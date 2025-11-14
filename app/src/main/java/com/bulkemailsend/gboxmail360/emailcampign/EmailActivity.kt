package com.bulkemailsend.gboxmail360.emailcampign

import android.app.Activity
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.webkit.WebView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.bulkemailsend.gboxmail360.ui.theme.GboxMail360Theme
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.googleapis.extensions.android.gms.auth.UserRecoverableAuthIOException
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.gmail.Gmail
import com.google.api.services.gmail.GmailScopes
import com.google.api.services.gmail.model.Message
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.Properties
import javax.mail.Session
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage

class EmailActivity : ComponentActivity() {

    private val TAG = "EmailActivity"
    private lateinit var credential: GoogleAccountCredential

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                Log.d(TAG, "User granted permission.")
                Toast.makeText(this, "Permission granted. Please tap 'Start Campaign' again.", Toast.LENGTH_LONG).show()
            } else {
                Log.w(TAG, "User denied permission.")
                Toast.makeText(this, "Permission denied. Cannot send emails.", Toast.LENGTH_LONG).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        credential = GoogleAccountCredential.usingOAuth2(this, setOf(GmailScopes.GMAIL_SEND))

        setContent {
            GboxMail360Theme {
                CampaignScreen(
                    onSendClicked = { recipients, subject, body, delaySeconds, campaignState ->
                        launchCampaign(recipients, subject, body, delaySeconds, campaignState)
                    }
                )
            }
        }
    }

    private fun launchCampaign(
        recipients: List<String>,
        subject: String,
        body: String,
        delaySeconds: Long,
        campaignState: MutableState<String>
    ) {
        Log.d(TAG, "Starting campaign for ${recipients.size} recipients with a delay of $delaySeconds seconds.")
        val lastSignedInAccount = GoogleSignIn.getLastSignedInAccount(this)
        if (lastSignedInAccount == null) {
            Log.e(TAG, "No signed-in account found.")
            Toast.makeText(this, "Error: Not signed in.", Toast.LENGTH_SHORT).show()
            return
        }

        credential.selectedAccount = lastSignedInAccount.account
        Log.d(TAG, "User email fetched: ${lastSignedInAccount.email}")

        val httpTransport = com.google.api.client.http.javanet.NetHttpTransport()
        val jsonFactory = GsonFactory.getDefaultInstance()
        
        // Build Gmail service with API key for quota tracking
        val gmailService = Gmail.Builder(httpTransport, jsonFactory, credential)
            .setApplicationName("GboxMail360")
            .build()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                for ((index, recipientEmail) in recipients.withIndex()) {
                    val currentRecipient = recipientEmail.trim()
                    if (currentRecipient.isBlank()) continue

                    val status = "Sending ${index + 1} of ${recipients.size} to $currentRecipient..."
                    Log.d(TAG, status)
                    withContext(Dispatchers.Main) { campaignState.value = status }

                    // --- Placeholder Replacement ---
                    val personalizedSubject = subject.replace("{{email}}", currentRecipient)
                    val personalizedBody = body.replace("{{email}}", currentRecipient)


                    // --- Create HTML Email ---
                    val props = Properties()
                    val session = Session.getDefaultInstance(props, null)
                    val mimeMessage = MimeMessage(session)
                    mimeMessage.setFrom(InternetAddress(lastSignedInAccount.email))
                    mimeMessage.addRecipient(MimeMessage.RecipientType.TO, InternetAddress(currentRecipient))
                    mimeMessage.subject = personalizedSubject
                    mimeMessage.setContent(personalizedBody, "text/html; charset=utf-8")

                    val buffer = ByteArrayOutputStream()
                    mimeMessage.writeTo(buffer)
                    val rawMessageBytes = buffer.toByteArray()
                    val encodedEmail = Base64.encodeToString(rawMessageBytes, Base64.URL_SAFE or Base64.NO_WRAP)

                    val message = Message().setRaw(encodedEmail)
                    gmailService.users().messages().send("me", message).execute()

                    Log.d(TAG, "Successfully sent to $currentRecipient")

                    // --- Delay ---
                    if (index < recipients.size - 1) {
                        val delayStatus = "Waiting for $delaySeconds seconds..."
                        Log.d(TAG, delayStatus)
                        withContext(Dispatchers.Main) { campaignState.value = delayStatus }
                        delay(delaySeconds * 1000)
                    }
                }
                withContext(Dispatchers.Main) {
                    val finalStatus = "Campaign finished. Sent ${recipients.size} emails."
                    campaignState.value = finalStatus
                    Toast.makeText(this@EmailActivity, "Campaign Finished!", Toast.LENGTH_LONG).show()
                }

            } catch (e: UserRecoverableAuthIOException) {
                Log.w(TAG, "User permission required. Launching consent screen.", e)
                withContext(Dispatchers.Main) {
                    campaignState.value = "Permission required. Please grant access and try again."
                    requestPermissionLauncher.launch(e.intent)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Campaign failed", e)
                withContext(Dispatchers.Main) {
                    campaignState.value = "Error: ${e.message}"
                    Toast.makeText(this@EmailActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}

@Composable
fun CampaignScreen(
    onSendClicked: (List<String>, String, String, Long, MutableState<String>) -> Unit
) {
    var recipientList by remember { mutableStateOf("example1@gmail.com, example2@yahoo.com") }
    var subject by remember { mutableStateOf("Exciting News For You!") }
    var body by remember {
        mutableStateOf(
            """
            <h1>Hello {{email}}!</h1>
            <p>This is an email sent from our new campaign tool.</p>
            <p>You can use <strong>HTML tags</strong> to format your content.</p>
            <p>Thank you!</p>
            <a href="https://google.com" style="padding: 10px 15px; background-color: #4CAF50; color: white; text-decoration: none; border-radius: 5px;">Click Here</a>
            """.trimIndent()
        )
    }
    var delaySeconds by remember { mutableStateOf("5") }
    val campaignState = remember { mutableStateOf("Idle") }
    val showPreviewDialog = remember { mutableStateOf(false) }
    val context = LocalContext.current

    if (showPreviewDialog.value) {
        AlertDialog(
            onDismissRequest = { showPreviewDialog.value = false },
            title = { Text("HTML Preview") },
            text = {
                AndroidView(factory = {
                    WebView(it).apply {
                        loadDataWithBaseURL(null, body, "text/html", "UTF-8", null)
                    }
                })
            },
            confirmButton = {
                Button(onClick = { showPreviewDialog.value = false }) {
                    Text("Close")
                }
            }
        )
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Create New Campaign", style = MaterialTheme.typography.headlineMedium)

            OutlinedTextField(
                value = recipientList,
                onValueChange = { recipientList = it },
                label = { Text("Recipient Emails (comma-separated)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            )

            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text("Subject") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Body (HTML Supported)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Use {{email}} as a placeholder for the recipient's address.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = delaySeconds,
                    onValueChange = { delaySeconds = it.filter { char -> char.isDigit() } },
                    label = { Text("Delay (seconds)") },
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = { showPreviewDialog.value = true }, modifier = Modifier.weight(1f)) {
                    Text("Preview HTML")
                }
            }

            Button(
                onClick = {
                    val recipients = recipientList.split(",").map { it.trim() }.filter { it.isNotBlank() }
                    val delay = delaySeconds.toLongOrNull() ?: 5L
                    if (recipients.isNotEmpty() && subject.isNotBlank() && body.isNotBlank()) {
                        onSendClicked(recipients, subject, body, delay, campaignState)
                    } else {
                        Toast.makeText(context, "Please fill all fields and add recipients.", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Start Campaign")
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "Status: ${campaignState.value}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.small)
                    .padding(12.dp)
            )
        }
    }
}
