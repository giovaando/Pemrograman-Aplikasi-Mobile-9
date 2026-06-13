package com.example.myprofile.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myprofile.theme.AppColors
import com.example.myprofile.viewmodel.AIViewModel
import com.example.myprofile.viewmodel.NoteViewModel

/**
 * Edit catatan + integrasi AI:
 *  - Tombol "Perbaiki" → improve ejaan/struktur via AI
 *  - Tombol "💡 Judul" → saran 3 judul kreatif via AI
 *  - Dialog konfirmasi sebelum mengganti teks
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditNoteScreen(
    noteId:      Long,
    viewModel:   NoteViewModel,
    aiViewModel: AIViewModel,
    onBack:      () -> Unit
) {
    LaunchedEffect(noteId) { viewModel.selectNote(noteId) }
    val note    by viewModel.selectedNote.collectAsState()
    val aiState by aiViewModel.uiState.collectAsState()

    var title   by remember(note) { mutableStateOf(note?.title   ?: "") }
    var content by remember(note) { mutableStateOf(note?.content ?: "") }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(aiState.errorSnackbar) {
        aiState.errorSnackbar?.let { msg ->
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
            aiViewModel.dismissSnackbar()
        }
    }

    // Dialog — konfirmasi terapkan teks yang diperbaiki AI
    if (aiState.showImproveDialog && aiState.improvedText != null) {
        AlertDialog(
            onDismissRequest = { aiViewModel.dismissImproveDialog() },
            icon = {
                Icon(
                    Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = AppColors.AccentYellow
                )
            },
            title   = { Text("Terapkan Perbaikan AI?") },
            text    = {
                Column {
                    Text(
                        "AI telah memperbaiki teks catatan Anda. Ingin menerapkannya?",
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text     = (aiState.improvedText ?: "").take(200) +
                                       if ((aiState.improvedText?.length ?: 0) > 200) "..." else "",
                            fontSize = 13.sp,
                            modifier = Modifier.padding(10.dp),
                            color    = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        content = aiState.improvedText ?: content
                        aiViewModel.dismissImproveDialog()
                    }
                ) { Text("Terapkan") }
            },
            dismissButton = {
                TextButton(onClick = { aiViewModel.dismissImproveDialog() }) {
                    Text("Batal")
                }
            }
        )
    }

    // Dialog — saran judul
    if (aiState.showTitleDialog && aiState.titleSuggestions.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { aiViewModel.dismissTitleDialog() },
            icon = {
                Icon(Icons.Filled.Lightbulb, null, tint = AppColors.AccentYellow)
            },
            title = { Text("Saran Judul dari AI") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Pilih salah satu atau gunakan sebagai inspirasi:", fontSize = 13.sp)
                    aiState.titleSuggestions.forEach { suggestion ->
                        OutlinedButton(
                            onClick = {
                                title = suggestion
                                aiViewModel.dismissTitleDialog()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape    = RoundedCornerShape(10.dp)
                        ) {
                            Text(suggestion, fontSize = 13.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { aiViewModel.dismissTitleDialog() }) {
                    Text("Tutup")
                }
            }
        )
    }

    Scaffold(
        snackbarHost   = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Edit Catatan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ── Judul ───────────────────────────────────────────────
            OutlinedTextField(
                value         = title,
                onValueChange = { title = it },
                label         = { Text("Judul") },
                modifier      = Modifier.fillMaxWidth(),
                shape         = RoundedCornerShape(12.dp),
                singleLine    = true
            )

            // ── Isi catatan ─────────────────────────────────────────
            OutlinedTextField(
                value         = content,
                onValueChange = { content = it },
                label         = { Text("Isi Catatan") },
                modifier      = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                shape         = RoundedCornerShape(12.dp)
            )

            // ── Tombol AI ───────────────────────────────────────────
            Row(
                modifier             = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Perbaiki dengan AI
                OutlinedButton(
                    onClick  = { aiViewModel.improveNote(content) },
                    enabled  = content.isNotBlank() && !aiState.isAnalyzing,
                    modifier = Modifier.weight(1f),
                    shape    = RoundedCornerShape(10.dp)
                ) {
                    if (aiState.isAnalyzing) {
                        CircularProgressIndicator(
                            modifier    = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color       = AppColors.AccentYellow
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Memproses...", fontSize = 12.sp)
                    } else {
                        Icon(
                            Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint     = AppColors.AccentYellow
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Perbaiki", fontSize = 12.sp)
                    }
                }

                // Saran judul
                OutlinedButton(
                    onClick  = { aiViewModel.suggestTitles(content) },
                    enabled  = content.isNotBlank() && !aiState.isAnalyzing,
                    modifier = Modifier.weight(1f),
                    shape    = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        Icons.Filled.Lightbulb,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint     = AppColors.AccentYellow
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Saran Judul", fontSize = 12.sp)
                }
            }

            Spacer(Modifier.weight(1f))

            // ── Tombol simpan ────────────────────────────────────────
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        viewModel.updateNote(noteId, title.trim(), content.trim())
                        onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(12.dp),
                enabled  = title.isNotBlank()
            ) {
                Text("Simpan Perubahan", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
