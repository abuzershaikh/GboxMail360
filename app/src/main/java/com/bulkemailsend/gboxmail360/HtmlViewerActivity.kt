package com.bulkemailsend.gboxmail360

import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

class HtmlViewerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HtmlViewerScreen()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HtmlViewerScreen() {
    var htmlCode by remember { mutableStateOf("") }
    var showPreview by remember { mutableStateOf(false) }
    var showVisualEditor by remember { mutableStateOf(false) }

    // Visual Editor States
    var buttonText by remember { mutableStateOf("Click Me") }
    var headingText by remember { mutableStateOf("Hello World!") }
    var paragraphText by remember { mutableStateOf("This is a sample paragraph") }
    var backgroundColor by remember { mutableStateOf("#667eea") }
    var buttonColor by remember { mutableStateOf("#667eea") }
    var textColor by remember { mutableStateOf("#ffffff") }

    // Email Template States
    var emailGreeting by remember { mutableStateOf("Hello, Beautiful!") }
    var emailTitle by remember { mutableStateOf("You're invited") }
    var emailBody by remember { mutableStateOf("This is a sample HTML email with a beautiful background, an image and a bulletproof CTA button that works across clients.") }
    var emailButtonText by remember { mutableStateOf("Open Invite") }
    var emailButtonLink by remember { mutableStateOf("https://example.com") }
    var emailFooter by remember { mutableStateOf("Sent with ❤️ — Your Company") }
    var emailBgColor by remember { mutableStateOf("#7b9cff") }
    var emailButtonColor by remember { mutableStateOf("#2563eb") }
    var isEmailTemplate by remember { mutableStateOf(false) }

    val gradientColors = listOf(
        Color(0xFF667eea),
        Color(0xFF764ba2)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(gradientColors))
    ) {
        // Top App Bar
        TopAppBar(
            title = {
                Text(
                    text = "🎨 HTML Viewer",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFF2d2d2d),
                titleContentColor = Color(0xFF667eea)
            )
        )

        if (!showPreview) {
            // Editor Mode
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Tab Selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            showVisualEditor = false
                            isEmailTemplate = false
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!showVisualEditor && !isEmailTemplate) Color(0xFF667eea) else Color.LightGray
                        )
                    ) {
                        Text("📝 Code", fontSize = 12.sp)
                    }
                    Button(
                        onClick = {
                            showVisualEditor = true
                            isEmailTemplate = false
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (showVisualEditor && !isEmailTemplate) Color(0xFF667eea) else Color.LightGray
                        )
                    ) {
                        Text("🎨 Visual", fontSize = 12.sp)
                    }
                    Button(
                        onClick = {
                            showVisualEditor = true
                            isEmailTemplate = true
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isEmailTemplate) Color(0xFF667eea) else Color.LightGray
                        )
                    ) {
                        Text("📧 Email", fontSize = 12.sp)
                    }
                }

                if (!showVisualEditor) {
                    // Code Editor
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        elevation = CardDefaults.cardElevation(8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "HTML Code Editor",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF667eea),
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            OutlinedTextField(
                                value = htmlCode,
                                onValueChange = { htmlCode = it },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState()),
                                placeholder = {
                                    Text("Paste your HTML code here...")
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF667eea),
                                    unfocusedBorderColor = Color.LightGray
                                )
                            )
                        }
                    }
                } else {
                    // Visual Editor
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        elevation = CardDefaults.cardElevation(8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = if (isEmailTemplate) "📧 Email Template Editor" else "Visual Editor",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF667eea)
                            )

                            if (isEmailTemplate) {
                                // Email Template Editor
                                OutlinedTextField(
                                    value = emailGreeting,
                                    onValueChange = { emailGreeting = it },
                                    label = { Text("Greeting") },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF667eea)
                                    )
                                )

                                OutlinedTextField(
                                    value = emailTitle,
                                    onValueChange = { emailTitle = it },
                                    label = { Text("Email Title") },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF667eea)
                                    )
                                )

                                OutlinedTextField(
                                    value = emailBody,
                                    onValueChange = { emailBody = it },
                                    label = { Text("Email Body") },
                                    modifier = Modifier.fillMaxWidth(),
                                    minLines = 3,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF667eea)
                                    )
                                )

                                OutlinedTextField(
                                    value = emailButtonText,
                                    onValueChange = { emailButtonText = it },
                                    label = { Text("Button Text") },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF667eea)
                                    )
                                )

                                OutlinedTextField(
                                    value = emailButtonLink,
                                    onValueChange = { emailButtonLink = it },
                                    label = { Text("Button Link") },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF667eea)
                                    )
                                )

                                OutlinedTextField(
                                    value = emailFooter,
                                    onValueChange = { emailFooter = it },
                                    label = { Text("Footer Text") },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF667eea)
                                    )
                                )

                                Divider()

                                Text(
                                    text = "Colors",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF667eea)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = emailBgColor,
                                        onValueChange = { emailBgColor = it },
                                        label = { Text("Background") },
                                        modifier = Modifier.weight(1f),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF667eea)
                                        )
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .background(
                                                color = try {
                                                    Color(android.graphics.Color.parseColor(emailBgColor))
                                                } catch (e: Exception) {
                                                    Color.Gray
                                                },
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .border(2.dp, Color.Gray, RoundedCornerShape(8.dp))
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = emailButtonColor,
                                        onValueChange = { emailButtonColor = it },
                                        label = { Text("Button Color") },
                                        modifier = Modifier.weight(1f),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF667eea)
                                        )
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .background(
                                                color = try {
                                                    Color(android.graphics.Color.parseColor(emailButtonColor))
                                                } catch (e: Exception) {
                                                    Color.Gray
                                                },
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .border(2.dp, Color.Gray, RoundedCornerShape(8.dp))
                                    )
                                }

                                Divider()

                                Text(
                                    text = "Color Presets",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Gray
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ColorPresetButton("#7b9cff", "Blue") { emailBgColor = it }
                                    ColorPresetButton("#667eea", "Purple") { emailBgColor = it }
                                    ColorPresetButton("#f093fb", "Pink") { emailBgColor = it }
                                    ColorPresetButton("#43e97b", "Green") { emailBgColor = it }
                                }
                            } else {

                                // Heading Text
                                OutlinedTextField(
                                    value = headingText,
                                    onValueChange = { headingText = it },
                                    label = { Text("Heading Text") },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF667eea)
                                    )
                                )

                                // Paragraph Text
                                OutlinedTextField(
                                    value = paragraphText,
                                    onValueChange = { paragraphText = it },
                                    label = { Text("Paragraph Text") },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF667eea)
                                    )
                                )

                                // Button Text
                                OutlinedTextField(
                                    value = buttonText,
                                    onValueChange = { buttonText = it },
                                    label = { Text("Button Text") },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF667eea)
                                    )
                                )

                                Divider()

                                Text(
                                    text = "Colors",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF667eea)
                                )

                                // Background Color
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = backgroundColor,
                                        onValueChange = { backgroundColor = it },
                                        label = { Text("Background Color") },
                                        modifier = Modifier.weight(1f),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF667eea)
                                        )
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .background(
                                                color = try {
                                                    Color(android.graphics.Color.parseColor(backgroundColor))
                                                } catch (e: Exception) {
                                                    Color.Gray
                                                },
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .border(2.dp, Color.Gray, RoundedCornerShape(8.dp))
                                    )
                                }

                                // Button Color
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = buttonColor,
                                        onValueChange = { buttonColor = it },
                                        label = { Text("Button Color") },
                                        modifier = Modifier.weight(1f),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF667eea)
                                        )
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .background(
                                                color = try {
                                                    Color(android.graphics.Color.parseColor(buttonColor))
                                                } catch (e: Exception) {
                                                    Color.Gray
                                                },
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .border(2.dp, Color.Gray, RoundedCornerShape(8.dp))
                                    )
                                }

                                // Text Color
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = textColor,
                                        onValueChange = { textColor = it },
                                        label = { Text("Text Color") },
                                        modifier = Modifier.weight(1f),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF667eea)
                                        )
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .background(
                                                color = try {
                                                    Color(android.graphics.Color.parseColor(textColor))
                                                } catch (e: Exception) {
                                                    Color.Gray
                                                },
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .border(2.dp, Color.Gray, RoundedCornerShape(8.dp))
                                    )
                                }

                                Divider()

                                // Color Presets
                                Text(
                                    text = "Color Presets",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Gray
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ColorPresetButton("#667eea", "Purple") { backgroundColor = it }
                                    ColorPresetButton("#764ba2", "Violet") { backgroundColor = it }
                                    ColorPresetButton("#f093fb", "Pink") { backgroundColor = it }
                                    ColorPresetButton("#4facfe", "Blue") { backgroundColor = it }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ColorPresetButton("#43e97b", "Green") { backgroundColor = it }
                                    ColorPresetButton("#fa709a", "Rose") { backgroundColor = it }
                                    ColorPresetButton("#feca57", "Yellow") { backgroundColor = it }
                                    ColorPresetButton("#ff6348", "Red") { backgroundColor = it }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Buttons Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            if (showVisualEditor) {
                                htmlCode = if (isEmailTemplate) {
                                    generateEmailTemplate(
                                        emailGreeting, emailTitle, emailBody,
                                        emailButtonText, emailButtonLink, emailFooter,
                                        emailBgColor, emailButtonColor
                                    )
                                } else {
                                    generateHtmlFromVisualEditor(
                                        headingText, paragraphText, buttonText,
                                        backgroundColor, buttonColor, textColor
                                    )
                                }
                            }
                            if (htmlCode.isNotEmpty()) {
                                showPreview = true
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF667eea)
                        ),
                        enabled = if (showVisualEditor) true else htmlCode.isNotEmpty()
                    ) {
                        Text("▶ View Design", fontSize = 16.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            htmlCode = ""
                            headingText = "Hello World!"
                            paragraphText = "This is a sample paragraph"
                            buttonText = "Click Me"
                            backgroundColor = "#667eea"
                            buttonColor = "#667eea"
                            textColor = "#ffffff"
                            emailGreeting = "Hello, Beautiful!"
                            emailTitle = "You're invited"
                            emailBody = "This is a sample HTML email with a beautiful background, an image and a bulletproof CTA button that works across clients."
                            emailButtonText = "Open Invite"
                            emailButtonLink = "https://example.com"
                            emailFooter = "Sent with ❤️ — Your Company"
                            emailBgColor = "#7b9cff"
                            emailButtonColor = "#2563eb"
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.White
                        )
                    ) {
                        Text("🗑️ Clear", fontSize = 16.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (!showVisualEditor) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = {
                                htmlCode = getSampleHtml()
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF764ba2)
                            )
                        ) {
                            Text("📄 Sample", fontSize = 14.sp)
                        }

                        Button(
                            onClick = {
                                htmlCode = getEmailTemplate()
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF764ba2)
                            )
                        ) {
                            Text("📧 Email", fontSize = 14.sp)
                        }
                    }
                } else if (isEmailTemplate) {
                    Button(
                        onClick = {
                            emailGreeting = "Hello, Beautiful!"
                            emailTitle = "You're invited"
                            emailBody = "This is a sample HTML email with a beautiful background, an image and a bulletproof CTA button that works across clients."
                            emailButtonText = "Open Invite"
                            emailButtonLink = "https://example.com"
                            emailFooter = "Sent with ❤️ — Your Company"
                            emailBgColor = "#7b9cff"
                            emailButtonColor = "#2563eb"
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF764ba2)
                        )
                    ) {
                        Text("📧 Load Default Email Template", fontSize = 14.sp)
                    }
                }
            }
        } else {
            // Preview Mode
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Preview WebView
                AndroidView(
                    factory = { context ->
                        WebView(context).apply {
                            webViewClient = WebViewClient()
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.loadWithOverviewMode = true
                            settings.useWideViewPort = true
                        }
                    },
                    update = { webView ->
                        webView.loadDataWithBaseURL(
                            null,
                            htmlCode,
                            "text/html",
                            "UTF-8",
                            null
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )

                // Back Button
                Button(
                    onClick = { showPreview = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF667eea)
                    )
                ) {
                    Text("◀ Back to Editor", fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun ColorPresetButton(color: String, label: String, onClick: (String) -> Unit) {
    Button(
        onClick = { onClick(color) },
        modifier = Modifier
            .height(40.dp)
            .width(70.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = try {
                Color(android.graphics.Color.parseColor(color))
            } catch (e: Exception) {
                Color.Gray
            }
        ),
        contentPadding = PaddingValues(4.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            color = Color.White
        )
    }
}

fun generateHtmlFromVisualEditor(
    heading: String,
    paragraph: String,
    buttonText: String,
    bgColor: String,
    btnColor: String,
    txtColor: String
): String {
    return """
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Custom Design</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }
        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: linear-gradient(135deg, $bgColor 0%, ${adjustColor(bgColor)} 100%);
            min-height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
            padding: 20px;
        }
        .card {
            background: white;
            padding: 40px;
            border-radius: 20px;
            box-shadow: 0 20px 60px rgba(0,0,0,0.3);
            text-align: center;
            max-width: 400px;
            animation: slideIn 0.5s ease-out;
        }
        @keyframes slideIn {
            from {
                opacity: 0;
                transform: translateY(-30px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }
        h1 {
            color: $bgColor;
            margin-bottom: 15px;
            font-size: 32px;
        }
        p {
            color: #666;
            margin-bottom: 25px;
            font-size: 16px;
        }
        button {
            background: $btnColor;
            color: $txtColor;
            border: none;
            padding: 14px 35px;
            border-radius: 10px;
            cursor: pointer;
            font-size: 16px;
            font-weight: 600;
            transition: transform 0.2s ease;
            box-shadow: 0 4px 15px rgba(0,0,0,0.2);
        }
        button:hover {
            transform: translateY(-2px);
            box-shadow: 0 6px 20px rgba(0,0,0,0.3);
        }
    </style>
</head>
<body>
    <div class="card">
        <h1>$heading</h1>
        <p>$paragraph</p>
        <button onclick="alert('Button clicked! 🎉')">$buttonText</button>
    </div>
</body>
</html>
    """.trimIndent()
}

fun adjustColor(hexColor: String): String {
    return try {
        val color = android.graphics.Color.parseColor(hexColor)
        val r = (android.graphics.Color.red(color) * 0.8).toInt()
        val g = (android.graphics.Color.green(color) * 0.8).toInt()
        val b = (android.graphics.Color.blue(color) * 0.8).toInt()
        String.format("#%02x%02x%02x", r, g, b)
    } catch (e: Exception) {
        "#764ba2"
    }
}

fun getSampleHtml(): String {
    return """
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sample Page</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }
        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
            padding: 20px;
        }
        .card {
            background: white;
            padding: 40px;
            border-radius: 20px;
            box-shadow: 0 20px 60px rgba(0,0,0,0.3);
            text-align: center;
            max-width: 400px;
            animation: slideIn 0.5s ease-out;
        }
        @keyframes slideIn {
            from {
                opacity: 0;
                transform: translateY(-30px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }
        h1 {
            color: #667eea;
            margin-bottom: 15px;
            font-size: 32px;
        }
        p {
            color: #666;
            margin-bottom: 25px;
            font-size: 16px;
        }
        button {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            border: none;
            padding: 14px 35px;
            border-radius: 10px;
            cursor: pointer;
            font-size: 16px;
            font-weight: 600;
            transition: transform 0.2s ease;
        }
        button:hover {
            transform: translateY(-2px);
        }
    </style>
</head>
<body>
    <div class="card">
        <h1>Hello World! 👋</h1>
        <p>This is a beautiful sample HTML page with modern design</p>
        <button onclick="alert('Button clicked! 🎉')">Click Me</button>
    </div>
</body>
</html>
    """.trimIndent()
}

fun getEmailTemplate(): String {
    return """
<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width">
  <title>Beautiful HTML Email</title>
</head>
<body style="margin:0;padding:0;background-color:#f2f4f8;">
  <table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="background-color:#f2f4f8;">
    <tr>
      <td align="center" style="padding:30px 10px;">
        <table role="presentation" width="600" cellpadding="0" cellspacing="0" style="max-width:600px;width:100%;border-radius:12px;overflow:hidden;background-color:#7b9cff;box-shadow:0 4px 20px rgba(0,0,0,0.1);">
          <tr>
            <td style="padding:36px 40px;">
              <table role="presentation" width="100%" cellpadding="0" cellspacing="0">
                <tr>
                  <td style="font-family:Helvetica, Arial, sans-serif;color:#ffffff;font-size:22px;font-weight:700;line-height:1.2;">
                    Hello, Beautiful!
                  </td>
                  <td align="right">
                    <img src="https://via.placeholder.com/80x40?text=Logo" alt="Logo" width="80" style="display:block;border:0;">
                  </td>
                </tr>
              </table>
              <div style="height:18px;line-height:18px;">&nbsp;</div>
              <table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="background:rgba(255,255,255,0.92);border-radius:10px;padding:18px;">
                <tr>
                  <td style="padding:18px;font-family:Helvetica, Arial, sans-serif;color:#0f1724;">
                    <h2 style="margin:0 0 8px 0;font-size:18px;">You're invited</h2>
                    <p style="margin:0 0 14px 0;font-size:14px;line-height:1.45;color:#475569;">
                      This is a sample HTML email with a beautiful background, an image and a bulletproof CTA button that works across clients.
                    </p>
                    <table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="margin-bottom:14px;">
                      <tr>
                        <td align="center">
                          <img src="https://via.placeholder.com/520x200.png?text=Hero+Image" alt="Hero" width="520" style="width:100%;max-width:520px;height:auto;border-radius:8px;display:block;border:0;">
                        </td>
                      </tr>
                    </table>
                    <table role="presentation" cellpadding="0" cellspacing="0" align="center" style="margin:0 auto;">
                      <tr>
                        <td align="center">
                          <a href="https://example.com" target="_blank" rel="noopener" style="display:inline-block;text-decoration:none;background-color:#2563eb;color:#ffffff;padding:12px 26px;border-radius:8px;font-family:Helvetica, Arial, sans-serif;font-weight:700;font-size:16px;">
                            Open Invite
                          </a>
                        </td>
                      </tr>
                    </table>
                    <p style="margin:14px 0 0 0;font-size:12px;color:#64748b;">If you can't see images, <a href="https://example.com" style="color:#2563eb;text-decoration:none;">view it online</a>.</p>
                  </td>
                </tr>
              </table>
              <table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="margin-top:18px;">
                <tr>
                  <td style="font-family:Helvetica, Arial, sans-serif;font-size:12px;color:rgba(255,255,255,0.9);">
                    Sent with ❤️ — Your Company
                  </td>
                  <td align="right" style="font-family:Helvetica, Arial, sans-serif;font-size:12px;color:rgba(255,255,255,0.9);">
                    <a href="#" style="color:rgba(255,255,255,0.95);text-decoration:none;">Unsubscribe</a>
                  </td>
                </tr>
              </table>
            </td>
          </tr>
        </table>
      </td>
    </tr>
  </table>
</body>
</html>
    """.trimIndent()
}

fun generateEmailTemplate(
    greeting: String,
    title: String,
    body: String,
    buttonText: String,
    buttonLink: String,
    footer: String,
    bgColor: String,
    btnColor: String
): String {
    return """
<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width">
  <title>Email Template</title>
</head>
<body style="margin:0;padding:0;background-color:#f2f4f8;">
  <table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="background-color:#f2f4f8;">
    <tr>
      <td align="center" style="padding:30px 10px;">
        <table role="presentation" width="600" cellpadding="0" cellspacing="0" style="max-width:600px;width:100%;border-radius:12px;overflow:hidden;background-color:$bgColor;box-shadow:0 4px 20px rgba(0,0,0,0.1);">
          <tr>
            <td style="padding:36px 40px;">
              <table role="presentation" width="100%" cellpadding="0" cellspacing="0">
                <tr>
                  <td style="font-family:Helvetica, Arial, sans-serif;color:#ffffff;font-size:22px;font-weight:700;line-height:1.2;">
                    $greeting
                  </td>
                  <td align="right">
                    <img src="https://via.placeholder.com/80x40?text=Logo" alt="Logo" width="80" style="display:block;border:0;">
                  </td>
                </tr>
              </table>
              <div style="height:18px;line-height:18px;">&nbsp;</div>
              <table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="background:rgba(255,255,255,0.92);border-radius:10px;padding:18px;">
                <tr>
                  <td style="padding:18px;font-family:Helvetica, Arial, sans-serif;color:#0f1724;">
                    <h2 style="margin:0 0 8px 0;font-size:18px;">$title</h2>
                    <p style="margin:0 0 14px 0;font-size:14px;line-height:1.45;color:#475569;">
                      $body
                    </p>
                    <table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="margin-bottom:14px;">
                      <tr>
                        <td align="center">
                          <img src="https://via.placeholder.com/520x200.png?text=Hero+Image" alt="Hero" width="520" style="width:100%;max-width:520px;height:auto;border-radius:8px;display:block;border:0;">
                        </td>
                      </tr>
                    </table>
                    <table role="presentation" cellpadding="0" cellspacing="0" align="center" style="margin:0 auto;">
                      <tr>
                        <td align="center">
                          <a href="$buttonLink" target="_blank" rel="noopener" style="display:inline-block;text-decoration:none;background-color:$btnColor;color:#ffffff;padding:12px 26px;border-radius:8px;font-family:Helvetica, Arial, sans-serif;font-weight:700;font-size:16px;">
                            $buttonText
                          </a>
                        </td>
                      </tr>
                    </table>
                    <p style="margin:14px 0 0 0;font-size:12px;color:#64748b;">If you can't see images, <a href="$buttonLink" style="color:$btnColor;text-decoration:none;">view it online</a>.</p>
                  </td>
                </tr>
              </table>
              <table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="margin-top:18px;">
                <tr>
                  <td style="font-family:Helvetica, Arial, sans-serif;font-size:12px;color:rgba(255,255,255,0.9);">
                    $footer
                  </td>
                  <td align="right" style="font-family:Helvetica, Arial, sans-serif;font-size:12px;color:rgba(255,255,255,0.9);">
                    <a href="#" style="color:rgba(255,255,255,0.95);text-decoration:none;">Unsubscribe</a>
                  </td>
                </tr>
              </table>
            </td>
          </tr>
        </table>
      </td>
    </tr>
  </table>
</body>
</html>
    """.trimIndent()
}
