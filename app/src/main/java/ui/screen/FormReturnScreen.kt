package ui.screen

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import model.CreateReturnRequest
import ui.viewmodel.ReturnActionUiState
import ui.viewmodel.ReturnViewModel
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormReturnScreen(
    loanId: String,
    returnViewModel: ReturnViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val actionState by returnViewModel.actionState.collectAsState()

    var returnCondition by remember { mutableStateOf("BAIK") }
    var damageNotes by remember { mutableStateOf("") }
    var savedPhotoPath by remember { mutableStateOf<String?>(null) }
    var localError by remember { mutableStateOf<String?>(null) }

    val conditions = listOf("BAIK", "RUSAK_RINGAN", "RUSAK_BERAT", "HILANG")

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            savedPhotoPath = saveImageToInternalStorage(context, uri, loanId)
        }
    }

    LaunchedEffect(actionState) {
        if (actionState is ReturnActionUiState.Success) {
            returnViewModel.resetActionState()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Verifikasi Pengembalian") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "ID Peminjaman: ${loanId.take(8)}...",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(text = "Kondisi Pengembalian", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                conditions.take(2).forEach { cond ->
                    FilterChip(
                        selected = returnCondition == cond,
                        onClick = { returnCondition = cond },
                        label = { Text(cond) }
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                conditions.drop(2).forEach { cond ->
                    FilterChip(
                        selected = returnCondition == cond,
                        onClick = { returnCondition = cond },
                        label = { Text(cond) }
                    )
                }
            }

            OutlinedTextField(
                value = damageNotes,
                onValueChange = { damageNotes = it },
                label = { Text("Catatan Kondisi / Kerusakan (Opsional)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Text(text = "Bukti Foto Pengembalian (Local Storage)", style = MaterialTheme.typography.labelLarge)
            OutlinedButton(
                onClick = { imagePickerLauncher.launch("image/*") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.AddAPhoto, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (savedPhotoPath == null) "Pilih Foto Bukti" else "Ganti Foto Bukti")
            }

            savedPhotoPath?.let { path ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AsyncImage(
                            model = File(path),
                            contentDescription = "Foto Bukti Pengembalian",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tersimpan lokal: ${File(path).name}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            localError?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            if (actionState is ReturnActionUiState.Error) {
                Text(
                    text = (actionState as ReturnActionUiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (returnCondition != "BAIK" && damageNotes.isBlank()) {
                        localError = "Catatan wajib diisi jika kondisi tidak BAIK."
                        return@Button
                    }
                    localError = null
                    val todayDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                    returnViewModel.verifyReturn(
                        CreateReturnRequest(
                            loanRequestId = loanId,
                            actualReturnDate = todayDate,
                            returnCondition = returnCondition,
                            notes = damageNotes.trim().ifBlank { null },
                            proofPhotoPath = savedPhotoPath
                        )
                    )
                },
                enabled = actionState !is ReturnActionUiState.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Simpan Verifikasi")
            }
        }
    }
}

private fun saveImageToInternalStorage(context: Context, uri: Uri, loanId: String): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val fileName = "return_${loanId.take(8)}_${System.currentTimeMillis()}.jpg"
        val file = File(context.filesDir, fileName)
        FileOutputStream(file).use { output ->
            inputStream.copyTo(output)
        }
        inputStream.close()
        file.absolutePath
    } catch (e: Exception) {
        null
    }
}