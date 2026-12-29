package ui.screen

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import ui.viewmodel.LoanActionUiState
import ui.viewmodel.LoanViewModel
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailLoanScreen(
    loanId: String,
    isAdmin: Boolean,
    loanViewModel: LoanViewModel,
    onNavigateBack: () -> Unit,
    onVerifyReturnClick: (String) -> Unit
) {
    val context = LocalContext.current
    val selectedLoan by loanViewModel.selectedLoan.collectAsState()
    val actionState by loanViewModel.actionState.collectAsState()
    var adminNote by remember { mutableStateOf("") }

    LaunchedEffect(loanId) {
        loanViewModel.loadLoanById(loanId)
    }

    LaunchedEffect(actionState) {
        if (actionState is LoanActionUiState.Success) {
            loanViewModel.resetActionState()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Peminjaman") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        val loan = selectedLoan
        if (loan == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = loan.equipmentName ?: "Peralatan #${loan.equipmentId.take(6)}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                AssistChip(onClick = {}, label = { Text("Status: ${loan.status}") })

                StatusInfoBanner(status = loan.status)

                HorizontalDivider()

                if (!loan.userName.isNullOrBlank()) {
                    LoanDetailRow("Peminjam", loan.userName)
                }
                LoanDetailRow("Jumlah", "${loan.quantity} unit")
                LoanDetailRow("Tanggal Pinjam", loan.borrowDate)
                LoanDetailRow("Tanggal Kembali", loan.returnDate)
                LoanDetailRow("Keperluan", loan.purpose ?: "-")

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Catatan Admin (Tempat, Jam Ambil & No. WA)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = loan.adminNote?.takeIf { it.isNotBlank() } ?: "Belum ada catatan dari admin.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                if (loan.status == "RETURNED" || !loan.returnNotes.isNullOrBlank() || !loan.returnCondition.isNullOrBlank()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Catatan Verifikasi Pengembalian",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (!loan.returnCondition.isNullOrBlank()) {
                                Text(
                                    text = "Kondisi: ${loan.returnCondition}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Text(
                                text = loan.returnNotes?.takeIf { it.isNotBlank() } ?: "Tidak ada catatan pengembalian.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                HorizontalDivider()
                PermitSection(
                    permitFilePath = loan.permitFilePath,
                    context = context
                )

                if (actionState is LoanActionUiState.Error) {
                    Text(
                        text = (actionState as LoanActionUiState.Error).message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (isAdmin && loan.status == "PENDING") {
                    OutlinedTextField(
                        value = adminNote,
                        onValueChange = { adminNote = it },
                        label = { Text("Catatan Admin (Tempat, jam ambil & No. WA)") },
                        placeholder = { Text("Contoh: Lab TI Lt.2, 09.00-15.00, WA 0812xxxx") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val note = adminNote.trim().ifBlank { "Pengajuan ditolak" }
                                loanViewModel.rejectLoan(loan.id, note)
                            },
                            modifier = Modifier.weight(1f),
                            enabled = actionState !is LoanActionUiState.Loading
                        ) {
                            Text("Tolak")
                        }
                        Button(
                            onClick = {
                                val note = adminNote.trim().ifBlank { null }
                                loanViewModel.approveLoan(loan.id, note)
                            },
                            modifier = Modifier.weight(1f),
                            enabled = actionState !is LoanActionUiState.Loading
                        ) {
                            Text("Setujui")
                        }
                    }
                }

                if (isAdmin && loan.status == "APPROVED") {
                    Button(
                        onClick = { onVerifyReturnClick(loan.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Verifikasi Pengembalian")
                    }
                }

                if (!isAdmin && loan.status == "PENDING") {
                    OutlinedButton(
                        onClick = { loanViewModel.cancelLoan(loan.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        enabled = actionState !is LoanActionUiState.Loading
                    ) {
                        Text("Batalkan Pengajuan", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusInfoBanner(status: String) {
    val message = when (status) {
        "PENDING" -> "Menunggu peninjauan dan keputusan admin."
        "APPROVED" -> "Disetujui. Silakan ambil alat sesuai catatan admin lalu verifikasi saat kembali."
        "REJECTED" -> "Pengajuan ditolak oleh admin (status akhir)."
        "CANCELLED" -> "Pengajuan dibatalkan oleh peminjam (status akhir)."
        "RETURNED" -> "Alat sudah dikembalikan dan diverifikasi oleh admin."
        else -> null
    }

    if (message != null) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PermitSection(
    permitFilePath: String?,
    context: Context
) {
    Text(
        text = "Surat Izin Peminjaman",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold
    )

    if (permitFilePath.isNullOrBlank()) {
        Text(
            text = "Tidak ada file surat izin yang dilampirkan.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }

    val file = remember(permitFilePath) { File(permitFilePath) }
    val exists = remember(permitFilePath) { file.exists() && file.length() > 0L }
    val lowerName = remember(permitFilePath) { file.name.lowercase(Locale.ROOT) }
    val isImage = lowerName.endsWith(".jpg") ||
            lowerName.endsWith(".jpeg") ||
            lowerName.endsWith(".png") ||
            lowerName.endsWith(".webp")

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Description, contentDescription = null)
                Text(
                    text = file.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }

            if (!exists) {
                Text(
                    text = "File tidak ditemukan di penyimpanan lokal perangkat ini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    text = permitFilePath,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else if (isImage) {
                val bitmap = remember(permitFilePath) {
                    try {
                        BitmapFactory.decodeFile(file.absolutePath)
                    } catch (_: Exception) {
                        null
                    }
                }
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Preview Surat Izin",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 160.dp, max = 280.dp)
                    )
                } else {
                    Text(
                        text = "Preview gambar tidak dapat dimuat.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            if (exists) {
                OutlinedButton(
                    onClick = { openPermitFile(context, file, isImage) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.OpenInNew, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Buka File Surat Izin")
                }
            }
        }
    }
}

private fun openPermitFile(context: Context, file: File, isImage: Boolean) {
    try {
        val authority = "${context.packageName}.fileprovider"
        val uri: Uri = FileProvider.getUriForFile(context, authority, file)
        val mimeType = when {
            isImage -> "image/*"
            file.name.lowercase(Locale.ROOT).endsWith(".pdf") -> "application/pdf"
            else -> "*/*"
        }
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Buka Surat Izin"))
    } catch (_: Exception) {
        Toast.makeText(
            context,
            "Tidak ada aplikasi pembuka file atau FileProvider belum dikonfigurasi.",
            Toast.LENGTH_SHORT
        ).show()
    }
}

@Composable
private fun LoanDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

internal fun todayStartUtcMillis(): Long {
    return LocalDate.now(ZoneOffset.UTC)
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()
}

internal fun formatUtcMillisToIsoDate(utcMillis: Long): String {
    return Instant.ofEpochMilli(utcMillis)
        .atZone(ZoneOffset.UTC)
        .toLocalDate()
        .toString()
}

internal fun validateLoanDateRange(
    borrowDateIso: String,
    returnDateIso: String,
    today: LocalDate = LocalDate.now()
): String? {
    val borrow = runCatching { LocalDate.parse(borrowDateIso) }.getOrNull()
        ?: return "Format tanggal pinjam tidak valid."
    val ret = runCatching { LocalDate.parse(returnDateIso) }.getOrNull()
        ?: return "Format tanggal kembali tidak valid."

    if (borrow.isBefore(today)) {
        return "Tanggal pinjam tidak boleh sebelum hari ini."
    }
    if (ret.isBefore(borrow)) {
        return "Tanggal kembali tidak boleh lebih awal dari tanggal pinjam."
    }
    return null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LoanDatePickerDialog(
    title: String,
    minSelectableUtcMillis: Long = todayStartUtcMillis(),
    initialSelectedUtcMillis: Long? = null,
    onDismiss: () -> Unit,
    onConfirm: (isoDate: String, selectedUtcMillis: Long) -> Unit
) {
    val selectableDates = remember(minSelectableUtcMillis) {
        object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis >= minSelectableUtcMillis
            }

            override fun isSelectableYear(year: Int): Boolean {
                val minYear = Instant.ofEpochMilli(minSelectableUtcMillis)
                    .atZone(ZoneOffset.UTC)
                    .year
                return year >= minYear
            }
        }
    }

    val initialSelection = remember(minSelectableUtcMillis, initialSelectedUtcMillis) {
        val candidate = initialSelectedUtcMillis ?: minSelectableUtcMillis
        if (candidate < minSelectableUtcMillis) minSelectableUtcMillis else candidate
    }

    val state = rememberDatePickerState(
        initialSelectedDateMillis = initialSelection,
        selectableDates = selectableDates
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val picked = state.selectedDateMillis ?: return@TextButton
                    if (picked >= minSelectableUtcMillis) {
                        onConfirm(formatUtcMillisToIsoDate(picked), picked)
                    }
                }
            ) {
                Text("Pilih")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    ) {
        DatePicker(state = state, title = { Text(title) })
    }
}