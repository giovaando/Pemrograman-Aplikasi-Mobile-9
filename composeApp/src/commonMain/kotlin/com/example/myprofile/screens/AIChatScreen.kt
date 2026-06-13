package com.example.myprofile.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myprofile.ai.ChatMessage
import com.example.myprofile.theme.AppColors
import com.example.myprofile.viewmodel.AIViewModel
import kotlinx.coroutines.launch

/**
 * Layar chat dengan AI assistant.
 *
 * Fitur:
 *  - Chat multi-turn
 *  - Typing indicator animasi
 *  - Error handling dengan snackbar
 *  - Clear chat
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIChatScreen(
    viewModel: AIViewModel,
    onBack: () -> Unit
) {
    val uiState     by viewModel.uiState.collectAsState()
    val listState   = rememberLazyListState()
    val scope       = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Auto-scroll ke pesan terbaru
    LaunchedEffect(uiState.messages.size, uiState.isTyping) {
        if (uiState.messages.isNotEmpty() || uiState.isTyping) {
            listState.animateScrollToItem(
                (uiState.messages.size + if (uiState.isTyping) 1 else 0).coerceAtLeast(1) - 1
            )
        }
    }

    // Tampilkan snackbar jika ada error
    LaunchedEffect(uiState.errorSnackbar) {
        uiState.errorSnackbar?.let { msg ->
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
            viewModel.dismissSnackbar()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(AppColors.AccentYellow),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFF1A1200),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                "AI Assistant",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Powered by Gemini",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali")
                    }
                },
                actions = {
                    if (uiState.messages.isNotEmpty()) {
                        IconButton(onClick = { viewModel.clearChat() }) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = "Hapus percakapan",
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            ChatInputBar(
                inputText   = uiState.inputText,
                onTextChange = viewModel::onInputChange,
                onSend       = { viewModel.sendMessage() },
                isLoading    = uiState.isTyping,
                enabled      = !uiState.isTyping
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (uiState.messages.isEmpty() && !uiState.isTyping) {
                // Empty state — welcome screen
                ChatWelcomeContent(
                    onSuggestionClick = { suggestion ->
                        viewModel.onInputChange(suggestion)
                        viewModel.sendMessage()
                    }
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical   = 12.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.messages, key = { it.id }) { message ->
                        AnimatedVisibility(
                            visible = true,
                            enter   = fadeIn() + slideInVertically(initialOffsetY = { it / 2 })
                        ) {
                            ChatBubble(message = message)
                        }
                    }

                    if (uiState.isTyping) {
                        item(key = "typing_indicator") {
                            TypingIndicator()
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────── KOMPONEN ────────────────────────────────────────

@Composable
private fun ChatWelcomeContent(onSuggestionClick: (String) -> Unit = {}) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(AppColors.AccentYellow.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint     = AppColors.AccentYellow,
                modifier = Modifier.size(36.dp)
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            "AI Assistant Siap Membantu",
            fontSize   = 18.sp,
            fontWeight = FontWeight.Bold,
            color      = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Tanyakan apa saja tentang catatan Anda,\natau minta bantuan produktivitas.",
            fontSize   = 13.sp,
            color      = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            textAlign  = androidx.compose.ui.text.style.TextAlign.Center,
            lineHeight = 20.sp
        )
        Spacer(Modifier.height(24.dp))
        // Contoh pertanyaan
        val examples = listOf(
            "Bantu aku buat ringkasan catatan",
            "Apa tips produktivitas yang bagus?",
            "Perbaiki tulisanku jadi lebih rapi"
        )
        examples.forEach { example ->
            SuggestionChip(
                onClick  = { onSuggestionClick(example) },
                label    = { Text(example, fontSize = 12.sp) },
                modifier = Modifier.padding(vertical = 3.dp)
            )
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        // Avatar AI
        if (!message.isUser) {
            Box(
                modifier = Modifier
                    .padding(end = 8.dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        if (message.isError)
                            MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                        else
                            AppColors.AccentYellow.copy(alpha = 0.2f)
                    )
                    .align(Alignment.Bottom),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint     = if (message.isError) MaterialTheme.colorScheme.error
                    else AppColors.AccentYellow,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        // Bubble
        val bubbleColor = when {
            message.isUser  -> MaterialTheme.colorScheme.primary
            message.isError -> MaterialTheme.colorScheme.errorContainer
            else            -> MaterialTheme.colorScheme.surfaceVariant
        }
        val textColor = when {
            message.isUser  -> MaterialTheme.colorScheme.onPrimary
            message.isError -> MaterialTheme.colorScheme.onErrorContainer
            else            -> MaterialTheme.colorScheme.onSurfaceVariant
        }
        val shape = RoundedCornerShape(
            topStart    = 18.dp,
            topEnd      = 18.dp,
            bottomStart = if (message.isUser) 18.dp else 4.dp,
            bottomEnd   = if (message.isUser) 4.dp  else 18.dp
        )

        Surface(
            shape    = shape,
            color    = bubbleColor,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Text(
                text     = message.text,
                color    = textColor,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun TypingIndicator() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(start = 36.dp, top = 4.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 4.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Row(
                modifier             = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment    = Alignment.CenterVertically
            ) {
                repeat(3) { index ->
                    val infiniteTransition = rememberInfiniteTransition(label = "dot$index")
                    val alpha by infiniteTransition.animateFloat(
                        initialValue = 0.3f,
                        targetValue  = 1f,
                        animationSpec = infiniteRepeatable(
                            animation  = tween(500, easing = EaseInOut),
                            repeatMode = RepeatMode.Reverse,
                            initialStartOffset = StartOffset(index * 160)
                        ),
                        label = "dot_alpha_$index"
                    )
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .alpha(alpha)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatInputBar(
    inputText:    String,
    onTextChange: (String) -> Unit,
    onSend:       () -> Unit,
    isLoading:    Boolean,
    enabled:      Boolean
) {
    Surface(
        shadowElevation = 8.dp,
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .navigationBarsPadding(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value         = inputText,
                onValueChange = onTextChange,
                modifier      = Modifier.weight(1f),
                placeholder   = {
                    Text(
                        "Ketik pesan...",
                        fontSize = 14.sp,
                        color    = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                },
                shape   = RoundedCornerShape(24.dp),
                colors  = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor  = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    focusedBorderColor    = AppColors.AccentYellow,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor   = MaterialTheme.colorScheme.surface
                ),
                maxLines = 4,
                enabled  = enabled
            )
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (inputText.isNotBlank() && !isLoading)
                            MaterialTheme.colorScheme.onBackground
                        else
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier  = Modifier.size(20.dp),
                        color     = MaterialTheme.colorScheme.background,
                        strokeWidth = 2.dp
                    )
                } else {
                    IconButton(
                        onClick  = onSend,
                        enabled  = inputText.isNotBlank(),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Kirim",
                            tint     = MaterialTheme.colorScheme.background,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}