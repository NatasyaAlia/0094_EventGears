package ui.screen

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import model.CreateLoanRequest
import ui.viewmodel.EquipmentViewModel
import ui.viewmodel.LoanActionUiState
import ui.viewmodel.LoanViewModel
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormLoanScreen(
    equipmentId: String,
    equipmentViewModel: EquipmentViewModel,
    loanViewModel: LoanViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val selectedEquipment by equipmentViewModel.selectedEquipment.collectAsState()
    val actionState by loanViewModel.actionState.collectAsState()

    var quantityText by remember { mutableStateOf("1") }
    var borrowDate by remember { mutableStateOf("") }
    var borrowDateUtcMillis by remember { mutableStateOf<Long?>(null) }
    var returnDate by remember { mutableStateOf("") }
    var returnDateUtcMillis by remember { mutableStateOf<Long?>(null) }
    var purpose by remember { mutableStateOf("") }
    var permitFilePath by remember { mutableStateOf<String?>(null) }
    var permitFileName by remember { mutableStateOf<String?>(null) }
    var localError by remember { mutableStateOf<String?>(null) }

    var showBorrowDatePicker by remember { mutableStateOf(false) }
    var showReturnDatePicker by remember { mutableStateOf(false) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedPath = copyFileToInternalStorage(context, uri)
            if (savedPath != null) {
                permitFilePath = savedPath
                permitFileName = getFileNameFromUri(context, uri) ?: File(savedPath).name
                localError = null
            } else {
                localError = "Gagal menyimpan file surat izin ke penyimpanan lokal."
            }
        }
    }

    LaunchedEffect(equipmentId) {
        equipmentViewModel.loadEquipmentById(equipmentId)
    }

    LaunchedEffect(actionState) {
        if (actionState is LoanActionUiState.Success) {
            loanViewModel.resetActionState()
            onNavigateBack()
        }
    }

    // Dialog pilih Tanggal Pinjam (minimal hari ini)
    if (showBorrowDatePicker) {
        LoanDatePickerDialog(
            title = "Pilih Tanggal Pinjam",
            minSelectableUtcMillis = todayStartUtcMillis(),
            initialSelectedUtcMillis = borrowDateUtcMillis,
            onDismiss = { showBorrowDatePicker = false },
            onConfirm = { isoDate, selectedMillis ->
                borrowDate = isoDate
                borrowDateUtcMillis = selectedMillis
                // Reset tanggal kembali jika lebih awal dari tanggal pinjam baru
                if (returnDate.isNotBlank() && returnDate < isoDate) {
                    returnDate = ""
                    returnDateUtcMillis = null
                }
                localError = null
                showBorrowDatePicker = false
            }
        )
    }

    // Dialog pilih Tanggal Kembali (minimal sama dengan tanggal pinjam / hari ini)
    if (showReturnDatePicker) {
        val minReturnMillis = borrowDateUtcMillis ?: todayStartUtcMillis()
        LoanDatePickerDialog(
            title = "Pilih Tanggal Kembali",
            minSelectableUtcMillis = minReturnMillis,
            initialSelectedUtcMillis = returnDateUtcMillis ?: minReturnMillis,
            onDismiss = { showReturnDatePicker = false },
            onConfirm = { isoDate, selectedMillis ->
                returnDate = isoDate
                returnDateUtcMillis = selectedMillis
                localError = null
                showReturnDatePicker = false
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                title = { Text("Ajukan Peminjaman", fontWeight = FontWeight.Bold) },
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
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            selectedEquipment?.let { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Inventory2,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Stok tersedia: ${item.availableStock} unit",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = quantityText,
                        onValueChange = { input ->
                            if (input.all { it.isDigit() }) {
                                quantityText = input
                            }
                        },
                        label = { Text("Jumlah Unit") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Tanggal Pinjam dengan DatePicker tervalidasi
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = if (borrowDate.isNotBlank()) formatDisplayDate(borrowDate) else "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tanggal Pinjam") },
                            placeholder = { Text("Pilih tanggal pinjam") },
                            trailingIcon = {
                                IconButton(onClick = { showBorrowDatePicker = true }) {
                                    Icon(
                                        Icons.Default.DateRange,
                                        contentDescription = "Pilih Tanggal Pinjam",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { showBorrowDatePicker = true }
                        )
                    }

                    // Tanggal Kembali dengan DatePicker tervalidasi
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = if (returnDate.isNotBlank()) formatDisplayDate(returnDate) else "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tanggal Kembali") },
                            placeholder = { Text("Pilih tanggal kembali") },
                            trailingIcon = {
                                IconButton(onClick = { showReturnDatePicker = true }) {
                                    Icon(
                                        Icons.Default.DateRange,
                                        contentDescription = "Pilih Tanggal Kembali",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { showReturnDatePicker = true }
                        )
                    }

                    OutlinedTextField(
                        value = purpose,
                        onValueChange = { purpose = it },
                        label = { Text("Keperluan / Nama Acara") },
                        minLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Tombol pilih file surat izin lokal (PDF / Gambar)
                    Text(
                        text = "Surat Izin Peminjaman (PDF / Gambar)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedButton(
                        onClick = {
                            filePickerLauncher.launch(arrayOf("application/pdf", "image/*"))
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.AttachFile, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (permitFileName != null) "Ganti File Surat Izin" else "Pilih File Surat Izin"
                        )
                    }
                    if (permitFileName != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = permitFileName ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }

            localError?.let {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            if (actionState is LoanActionUiState.Error) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = (actionState as LoanActionUiState.Error).message,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = {
                    val qty = quantityText.toIntOrNull()
                    if (qty == null || qty <= 0) {
                        localError = "Jumlah unit harus lebih dari 0."
                        return@Button
                    }
                    val maxStock = selectedEquipment?.availableStock
                    if (maxStock != null && qty > maxStock) {
                        localError = "Jumlah unit melebihi stok tersedia ($maxStock unit)."
                        return@Button
                    }
                    if (borrowDate.isBlank() || returnDate.isBlank() || purpose.isBlank()) {
                        localError = "Tanggal pinjam, tanggal kembali, dan keperluan wajib diisi."
                        return@Button
                    }
                    val dateError = validateLoanDateRange(borrowDate.trim(), returnDate.trim())
                    if (dateError != null) {
                        localError = dateError
                        return@Button
                    }
                    if (permitFilePath.isNullOrBlank()) {
                        localError = "File surat izin peminjaman wajib dilampirkan."
                        return@Button
                    }
                    localError = null
                    loanViewModel.createLoan(
                        CreateLoanRequest(
                            equipmentId = equipmentId,
                            quantity = qty,
                            borrowDate = borrowDate.trim(),
                            returnDate = returnDate.trim(),
                            purpose = purpose.trim(),
                            permitFilePath = permitFilePath
                        )
                    )
                },
                enabled = actionState !is LoanActionUiState.Loading,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (actionState is LoanActionUiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Text("Kirim Pengajuan", fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

private fun copyFileToInternalStorage(context: Context, uri: Uri): String? {
    return try {
        val originalName = getFileNameFromUri(context, uri) ?: "surat_izin_${System.currentTimeMillis()}"
        val safeName = "permit_${System.currentTimeMillis()}_${originalName.replace(" ", "_")}"
        val destinationFile = File(context.filesDir, safeName)
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            FileOutputStream(destinationFile).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
        }
        destinationFile.absolutePath
    } catch (e: Exception) {
        null
    }
}

private fun getFileNameFromUri(context: Context, uri: Uri): String? {
    var name: String? = null
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (nameIndex != -1 && cursor.moveToFirst()) {
            name = cursor.getString(nameIndex)
        }
    }
    return name
}