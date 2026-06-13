package com.example.myprofile.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myprofile.theme.AppColors
import com.example.myprofile.viewmodel.AIViewModel
import com.example.myprofile.viewmodel.NoteViewModel
import kotlinx.datetime.Instant

/**
 * Detail catatan + integrasi AI:
 *  - Tombol "Ringkas" → memanggil AI untuk summarize
 *  - Hasil ringkasan ditampilkan dalam card yang bisa di-dismiss
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteDetailScreen(
    noteId:    Long,
    viewModel: NoteViewModel,
    aiViewModel: AIViewModel,
    onBack:    () -> Unit,
    onEdit:    (Long) -> Unit
) {
    LaunchedEffect(noteId) { viewModel.selectNote(noteId) }
    val note    by viewModel.selectedNote.collectAsState()
    val aiState by aiViewModel.uiState.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    // Tampilkan snackbar jika ada error dari AI
    LaunchedEffect(aiState.errorSnackbar) {
        aiState.errorSnackbar?.let { msg ->
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
            aiViewModel.dismissSnackbar()
        }
    }

    Scaffold(
        snackbarHost   = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Detail Catatan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali")
                    }
                },
                actions = {
                    note?.let { n ->
                        // Tombol AI ringkasan
                        IconButton(
                            onClick  = { aiViewModel.summarizeNote(n.title, n.content) },
                            enabled  = !aiState.isAnalyzing
                        ) {
                            if (aiState.isAnalyzing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = AppColors.AccentYellow
                                )
                            } else {
                                Icon(
                                    Icons.Filled.AutoAwesome,
                                    contentDescription = "Ringkas dengan AI",
                                    tint = AppColors.AccentYellow
                                )
                            }
                        }
                        // Favorite & Edit
                        IconButton(onClick = { viewModel.toggleFavorite(n.id) }) {
                            Icon(
                                imageVector = if (n.is_favorite == 1L) Icons.Filled.Favorite
                                              else Icons.Filled.FavoriteBorder,
                                contentDescription = "Favorit",
                                tint = if (n.is_favorite == 1L)
                                    MaterialTheme.colorScheme.error
                                else
                                    MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(onClick = { onEdit(n.id) }) {
                            Icon(Icons.Filled.Edit, "Edit")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        if (note == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AppColors.AccentYellow)
            }
        } else {
            val n = note!!
            val dateStr = remember(n.updated_at) {
                try { Instant.fromEpochMilliseconds(n.updated_at).toString().take(10) }
                catch (e: Exception) { "" }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                // ── Judul & tanggal ─────────────────────────────────
                Text(n.title, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    dateStr,
                    fontSize = 12.sp,
                    color    = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                // ── Hasil ringkasan AI (animated) ───────────────────
                AnimatedVisibility(
                    visible = aiState.noteAnalysis != null,
                    enter   = fadeIn() + expandVertically(),
                    exit    = fadeOut() + shrinkVertically()
                ) {
                    aiState.noteAnalysis?.let { summary ->
                        AIAnalysisCard(
                            summary  = summary,
                            onDismiss = { aiViewModel.dismissNoteAnalysis() }
                        )
                    }
                }

                // ── Isi catatan ─────────────────────────────────────
                Text(n.content, fontSize = 16.sp, lineHeight = 26.sp)
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun AIAnalysisCard(summary: String, onDismiss: () -> Unit) {
    Surface(
        shape  = RoundedCornerShape(16.dp),
        color  = AppColors.AccentYellow.copy(alpha = 0.12f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment  = Alignment.CenterVertically,
                modifier           = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint     = AppColors.AccentYellow,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "Ringkasan AI",
                    fontSize   = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color      = AppColors.AccentYellow,
                    modifier   = Modifier.weight(1f)
                )
                IconButton(
                    onClick  = onDismiss,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = "Tutup",
                        tint     = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                summary,
                fontSize   = 13.sp,
                lineHeight = 20.sp,
                color      = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
            )
        }
    }
}
