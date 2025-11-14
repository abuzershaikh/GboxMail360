package com.bulkemailsend.gboxmail360.emailcampign

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

class SelectActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SelectCampaignTheme {
                SelectCampaignScreen()
            }
        }
    }
}

@Composable
fun SelectCampaignTheme(content: @Composable () -> Unit) {
    val colors = lightColorScheme(
        primary = Color(0xFF6C63FF),
        primaryContainer = Color(0xFFE8E1FF),
        secondary = Color(0xFFFF6B9D),
        secondaryContainer = Color(0xFFFFD6E5),
        tertiary = Color(0xFF4ECDC4),
        tertiaryContainer = Color(0xFFC5F6F2),
        surface = Color(0xFFFFFFFF),
        background = Color(0xFFF8FAFF),
        onSurface = Color(0xFF1A1A2E),
        onBackground = Color(0xFF16213E),
        outline = Color(0xFFE8E8E8),
        error = Color(0xFFE53935),
        onError = Color.White
    )

    MaterialTheme(
        colorScheme = colors,
        content = content
    )
}

@Composable
fun SelectCampaignScreen() {
    val context = LocalContext.current
    var isVisible by remember { mutableStateOf(false) }

    val sharedPrefs = remember {
        context.getSharedPreferences("SelectActivityPrefs", Context.MODE_PRIVATE)
    }

    var isGridView by remember {
        mutableStateOf(sharedPrefs.getBoolean("isGridView", true))
    }

    LaunchedEffect(Unit) {
        delay(100)
        isVisible = true
    }

    val infiniteTransition = rememberInfiniteTransition(label = "background")
    val gradientOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "gradient"
    )

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFFFFFF).copy(alpha = 0.9f),
            Color(0xFFF8FAFF).copy(alpha = 0.8f + gradientOffset * 0.2f),
            Color(0xFFF0F4FF).copy(alpha = 0.7f + gradientOffset * 0.3f)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
    ) {
        FloatingParticles()

        Scaffold(
            containerColor = Color.Transparent
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                AnimatedVisibility(
                    visible = isVisible,
                    enter = slideInVertically(
                        initialOffsetY = { -100 },
                        animationSpec = tween(800, easing = FastOutSlowInEasing)
                    ) + fadeIn(animationSpec = tween(800))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val rotation by infiniteTransition.animateFloat(
                            initialValue = 0f,
                            targetValue = 360f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(10000, easing = LinearEasing)
                            ), label = "rotation"
                        )

                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.secondary
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = "Email Campaign",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(30.dp)
                                    .rotate(rotation * 0.1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Choose Your Email Campaign",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "Select the perfect way to reach your audience via email",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 6.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ViewToggleButton(
                                icon = Icons.Default.Home,
                                text = "Grid",
                                isSelected = isGridView,
                                onClick = {
                                    isGridView = true
                                    sharedPrefs.edit().putBoolean("isGridView", true).apply()
                                }
                            )
                            ViewToggleButton(
                                icon = Icons.Default.List,
                                text = "List",
                                isSelected = !isGridView,
                                onClick = {
                                    isGridView = false
                                    sharedPrefs.edit().putBoolean("isGridView", false).apply()
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                AnimatedVisibility(
                    visible = isVisible,
                    enter = slideInVertically(
                        initialOffsetY = { 200 },
                        animationSpec = tween(1000, delayMillis = 300, easing = FastOutSlowInEasing)
                    ) + fadeIn(animationSpec = tween(1000, delayMillis = 300))
                ) {
                    if (isGridView) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                GridCampaignCard(
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.Outlined.Email,
                                    title = "Simple Email",
                                    gradient = listOf(Color(0xFF667EEA), Color(0xFF764BA2)),
                                    onClick = {
                                        val intent = Intent(context, EmailActivity::class.java)
                                        intent.putExtra("CAMPAIGN_TYPE", "SIMPLE")
                                        context.startActivity(intent)
                                    }
                                )
                                GridCampaignCard(
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.Outlined.Image,
                                    title = "Email + Attachment",
                                    gradient = listOf(Color(0xFFFF6B9D), Color(0xFFC44569)),
                                    onClick = {
                                        Toast.makeText(context, "Coming Soon", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                GridCampaignCard(
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.Outlined.Description,
                                    title = "Sheet Campaign",
                                    gradient = listOf(Color(0xFF43A047), Color(0xFF66BB6A)),
                                    onClick = {
                                        Toast.makeText(context, "Coming Soon", Toast.LENGTH_SHORT).show()
                                    }
                                )
                                GridCampaignCard(
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.Outlined.Star,
                                    title = "AI Email",
                                    gradient = listOf(Color(0xFFFFD740), Color(0xFFF9A825)),
                                    onClick = {
                                        Toast.makeText(context, "Coming Soon", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        }
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(24.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            EnhancedCampaignTypeCard(
                                modifier = Modifier.fillMaxWidth(),
                                icon = Icons.Outlined.Email,
                                title = "Simple Email Campaign",
                                description = "Send bulk HTML emails instantly",
                                benefits = listOf(
                                    "Fast and direct communication",
                                    "HTML formatting support",
                                    "Email tracking with analytics",
                                    "Personalized messaging with placeholders"
                                ),
                                gradient = listOf(Color(0xFF667EEA), Color(0xFF764BA2)),
                                onClick = {
                                    val intent = Intent(context, EmailActivity::class.java)
                                    intent.putExtra("CAMPAIGN_TYPE", "SIMPLE")
                                    context.startActivity(intent)
                                }
                            )

                            EnhancedCampaignTypeCard(
                                modifier = Modifier.fillMaxWidth(),
                                icon = Icons.Outlined.Image,
                                title = "Email with Attachments",
                                description = "Send emails with file attachments",
                                benefits = listOf(
                                    "Attach PDFs, images, documents",
                                    "Professional email campaigns",
                                    "Perfect for invoices and reports",
                                    "Track opens and clicks"
                                ),
                                gradient = listOf(Color(0xFFFF6B9D), Color(0xFFC44569)),
                                onClick = {
                                    Toast.makeText(context, "Coming Soon", Toast.LENGTH_SHORT).show()
                                }
                            )

                            EnhancedCampaignTypeCard(
                                modifier = Modifier.fillMaxWidth(),
                                icon = Icons.Outlined.Description,
                                title = "Sheet-Based Campaign",
                                description = "Import contacts from Google Sheets or Excel",
                                benefits = listOf(
                                    "Upload Google Sheet link or Excel file",
                                    "Auto-personalize with column data",
                                    "Use placeholders like {{Name}}, {{Email}}",
                                    "Perfect for large-scale campaigns"
                                ),
                                gradient = listOf(Color(0xFF43A047), Color(0xFF66BB6A)),
                                onClick = {
                                    Toast.makeText(context, "Coming Soon", Toast.LENGTH_SHORT).show()
                                }
                            )

                            EnhancedCampaignTypeCard(
                                modifier = Modifier.fillMaxWidth(),
                                icon = Icons.Outlined.Star,
                                title = "AI-Powered Email",
                                description = "Generate emails with AI assistance",
                                benefits = listOf(
                                    "AI-generated email content",
                                    "Smart subject line suggestions",
                                    "Optimize for engagement",
                                    "A/B testing support"
                                ),
                                gradient = listOf(Color(0xFFFFD740), Color(0xFFF9A825)),
                                onClick = {
                                    Toast.makeText(context, "Coming Soon", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun FloatingParticles() {
    val particles = remember {
        List(12) {
            Particle(
                x = (0..100).random().dp,
                y = (0..100).random().dp,
                size = (4..8).random().dp,
                color = listOf(
                    Color(0xFF6C63FF).copy(alpha = 0.3f),
                    Color(0xFFFF6B9D).copy(alpha = 0.3f),
                    Color(0xFF4ECDC4).copy(alpha = 0.3f),
                    Color(0xFFFFD93D).copy(alpha = 0.3f)
                ).random()
            )
        }
    }

    particles.forEach { particle ->
        FloatingParticle(particle = particle)
    }
}

@Composable
fun FloatingParticle(particle: Particle) {
    val infiniteTransition = rememberInfiniteTransition(label = "particle")
    val offsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 40f,
        animationSpec = infiniteRepeatable(
            animation = tween((3000..5000).random(), easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "offsetY"
    )
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.5f,
        animationSpec = infiniteRepeatable(
            animation = tween((2000..4000).random(), easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "alpha"
    )

    Box(
        modifier = Modifier
            .offset(x = particle.x, y = particle.y + offsetY.dp)
            .size(particle.size)
            .clip(CircleShape)
            .background(particle.color.copy(alpha = alpha))
    )
}

data class Particle(
    val x: Dp,
    val y: Dp,
    val size: Dp,
    val color: Color
)

@Composable
fun ViewToggleButton(
    icon: ImageVector,
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
            contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier.height(36.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = text,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text, fontSize = 12.sp)
    }
}

@Composable
fun GridCampaignCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    gradient: List<Color>,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = tween(100), label = "scale"
    )

    Card(
        onClick = {
            isPressed = true
            onClick()
        },
        modifier = modifier
            .height(140.dp)
            .scale(scale),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, gradient.first().copy(alpha = 0.2f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = gradient.map { it.copy(alpha = 0.1f) }
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(gradient)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
fun EnhancedCampaignTypeCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    description: String,
    benefits: List<String>,
    gradient: List<Color>,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    var isExpanded by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ), label = "scale"
    )

    Card(
        onClick = onClick,
        modifier = modifier.scale(scale),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, gradient.first().copy(alpha = 0.2f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = gradient.map { it.copy(alpha = 0.05f) }
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(gradient)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = description,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    lineHeight = 18.sp
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Key Benefits:",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = { isExpanded = !isExpanded },
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Icon(
                                imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = if (isExpanded) "Collapse" else "Expand",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = isExpanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            benefits.forEach { benefit ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(gradient.first())
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = benefit,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.horizontalGradient(gradient)),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Select Campaign",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "Start",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
