package ui.screen

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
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
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                title = { Text("Detail Peminjaman", fontWeight = FontWeight.Bold) },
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
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Judul & Status Banner
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = loan.equipmentName ?: "Peralatan #${loan.equipmentId.take(6)}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        StatusInfoBanner(status = loan.status)
                    }
                }

                // Kartu Informasi Utama
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Informasi Peminjaman",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (!loan.userName.isNullOrBlank()) {
                            LoanDetailRow("Peminjam", loan.userName)
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                        }
                        LoanDetailRow("Jumlah", "${loan.quantity} unit")
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                        LoanDetailRow("Tanggal Pinjam", formatDisplayDate(loan.borrowDate))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                        LoanDetailRow("Tanggal Kembali", formatDisplayDate(loan.returnDate))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                        LoanDetailRow("Keperluan", loan.purpose ?: "-")
                    }
                }

                // Catatan Admin
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Catatan Admin (Tempat, Jam Ambil & No. WA)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Text(
                            text = loan.adminNote?.takeIf { it.isNotBlank() } ?: "Belum ada catatan dari admin.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                // Catatan Verifikasi Pengembalian
                if (loan.status == "RETURNED" || !loan.returnNotes.isNullOrBlank() || !loan.returnCondition.isNullOrBlank()) {
                    val condColor = when (loan.returnCondition?.uppercase()) {
                        "RUSAK_BERAT" -> Color(0xFFB91C1C)
                        "RUSAK_RINGAN" -> Color(0xFFD97706)
                        else -> Color(0xFF15803D)
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FactCheck,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Verifikasi Pengembalian",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                if (!loan.returnCondition.isNullOrBlank()) {
                                    Surface(
                                        color = condColor.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = loan.returnCondition,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = condColor,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = loan.returnNotes?.takeIf { it.isNotBlank() } ?: "Tidak ada catatan pengembalian.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Surat Izin
                PermitSection(
                    permitFilePath = loan.permitFilePath,
                    context = context
                )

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

                // Tombol Aksi
                if (isAdmin && loan.status == "PENDING") {
                    OutlinedTextField(
                        value = adminNote,
                        onValueChange = { adminNote = it },
                        label = { Text("Catatan Admin (Tempat, jam ambil & No. WA)") },
                        placeholder = { Text("Contoh: Lab TI Lt.2, 09.00-15.00, WA 0812xxxx") },
                        minLines = 2,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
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
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            enabled = actionState !is LoanActionUiState.Loading
                        ) {
                            Text("Tolak")
                        }
                        Button(
                            onClick = {
                                val note = adminNote.trim().ifBlank { null }
                                loanViewModel.approveLoan(loan.id, note)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            enabled = actionState !is LoanActionUiState.Loading
                        ) {
                            Text("Setujui")
                        }
                    }
                }

                if (isAdmin && loan.status == "APPROVED") {
                    Button(
                        onClick = { onVerifyReturnClick(loan.id) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(Icons.Default.FactCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Verifikasi Pengembalian", fontWeight = FontWeight.SemiBold)
                    }
                }

                if (!isAdmin && loan.status == "PENDING") {
                    OutlinedButton(
                        onClick = { loanViewModel.cancelLoan(loan.id) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        enabled = actionState !is LoanActionUiState.Loading
                    ) {
                        Text("Batalkan Pengajuan", color = MaterialTheme.colorScheme.error)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun StatusInfoBanner(status: String) {
    data class BannerStyle(
        val label: String,
        val message: String,
        val icon: ImageVector,
        val bg: Color,
        val fg: Color
    )

    val style = when (status.uppercase()) {
        "PENDING" -> BannerStyle(
            "Menunggu",
            "Menunggu peninjauan dan keputusan admin.",
            Icons.Default.Schedule,
            Color(0xFFFFF3E0),
            Color(0xFFE65100)
        )
        "APPROVED" -> BannerStyle(
            "Disetujui",
            "Silakan ambil alat sesuai catatan admin lalu verifikasi saat kembali.",
            Icons.Default.CheckCircle,
            Color(0xFFE8F5E9),
            Color(0xFF1B5E20)
        )
        "REJECTED" -> BannerStyle(
            "Ditolak",
            "Pengajuan ditolak oleh admin (status akhir).",
            Icons.Default.Cancel,
            Color(0xFFFFEBEE),
            Color(0xFFB71C1C)
        )
        "CANCELLED" -> BannerStyle(
            "Dibatalkan",
            "Pengajuan dibatalkan oleh peminjam (status akhir).",
            Icons.Default.DoNotDisturbOn,
            Color(0xFFF5F5F5),
            Color(0xFF424242)
        )
        "RETURNED" -> BannerStyle(
            "Dikembalikan",
            "Alat sudah dikembalikan dan diverifikasi oleh admin.",
            Icons.Default.TaskAlt,
            Color(0xFFE3F2FD),
            Color(0xFF0D47A1)
        )
        else -> BannerStyle(
            status,
            "",
            Icons.Default.Info,
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Surface(
            color = style.bg,
            shape = RoundedCornerShape(50)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = style.icon,
                    contentDescription = null,
                    tint = style.fg,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = style.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = style.fg
                )
            }
        }
        if (style.message.isNotBlank()) {
            Text(
                text = style.message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PermitSection(
    permitFilePath: String?,
    context: Context
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Surat Izin Peminjaman",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            if (permitFilePath.isNullOrBlank()) {
                Text(
                    text = "Tidak ada file surat izin yang dilampirkan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                return@Column
            }

            val file = remember(permitFilePath) { File(permitFilePath) }
            val exists = remember(permitFilePath) { file.exists() && file.length() > 0L }
            val lowerName = remember(permitFilePath) { file.name.lowercase(Locale.ROOT) }
            val isImage = lowerName.endsWith(".jpg") ||
                    lowerName.endsWith(".jpeg") ||
                    lowerName.endsWith(".png") ||
                    lowerName.endsWith(".webp")

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.Description,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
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
                            .clip(RoundedCornerShape(12.dp))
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
                    shape = RoundedCornerShape(12.dp),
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