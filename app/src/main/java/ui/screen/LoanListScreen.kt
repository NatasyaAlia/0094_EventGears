package ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import model.RentalRequest
import ui.viewmodel.LoanListUiState
import ui.viewmodel.LoanViewModel

private data class StatusStyle(
    val label: String,
    val bgSelected: Color,
    val textSelected: Color,
    val bgUnselected: Color,
    val textUnselected: Color
)

private fun getStatusStyle(status: String): StatusStyle = when (status.uppercase()) {
    "PENDING" -> StatusStyle(
        label = "Menunggu",
        bgSelected = Color(0xFFFFA000),
        textSelected = Color.White,
        bgUnselected = Color(0xFFFFF3E0),
        textUnselected = Color(0xFFE65100)
    )
    "APPROVED" -> StatusStyle(
        label = "Disetujui",
        bgSelected = Color(0xFF2E7D32),
        textSelected = Color.White,
        bgUnselected = Color(0xFFE8F5E9),
        textUnselected = Color(0xFF1B5E20)
    )
    "REJECTED" -> StatusStyle(
        label = "Ditolak",
        bgSelected = Color(0xFFC62828),
        textSelected = Color.White,
        bgUnselected = Color(0xFFFFEBEE),
        textUnselected = Color(0xFFB71C1C)
    )
    "RETURNED" -> StatusStyle(
        label = "Dikembalikan",
        bgSelected = Color(0xFF1565C0),
        textSelected = Color.White,
        bgUnselected = Color(0xFFE3F2FD),
        textUnselected = Color(0xFF0D47A1)
    )
    "CANCELLED" -> StatusStyle(
        label = "Dibatalkan",
        bgSelected = Color(0xFF616161),
        textSelected = Color.White,
        bgUnselected = Color(0xFFF5F5F5),
        textUnselected = Color(0xFF424242)
    )
    else -> StatusStyle(
        label = "Semua",
        bgSelected = Color(0xFF2563EB),
        textSelected = Color.White,
        bgUnselected = Color(0xFFDBEAFE),
        textUnselected = Color(0xFF1E3A8A)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanListScreen(
    isAdmin: Boolean,
    loanViewModel: LoanViewModel,
    onNavigateBack: () -> Unit,
    onLoanClick: (String) -> Unit
) {
    val listState by loanViewModel.listState.collectAsState()
    var selectedStatus by remember { mutableStateOf("Semua") }
    var searchQuery by remember { mutableStateOf("") }

    val statuses = listOf("Semua", "PENDING", "APPROVED", "REJECTED", "RETURNED", "CANCELLED")

    LaunchedEffect(Unit) {
        loanViewModel.loadLoans(selectedStatus)
    }

    Scaffold(
        containerColor = Color(0xFFEFF6FF),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                title = {
                    Text(
                        text = if (isAdmin) "Kelola Peminjaman" else "Peminjaman Saya",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = { loanViewModel.loadLoans(selectedStatus) }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari nama alat atau keperluan...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                statuses.forEach { status ->
                    val style = getStatusStyle(status)
                    val isSelected = selectedStatus == status

                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedStatus = status
                            loanViewModel.loadLoans(status)
                        },
                        label = {
                            Text(
                                text = style.label,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        leadingIcon = if (isSelected) {
                            {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null,
                        shape = RoundedCornerShape(50),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = style.textUnselected.copy(alpha = 0.25f),
                            selectedBorderColor = Color.Transparent,
                            borderWidth = 1.dp
                        ),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = style.bgUnselected,
                            labelColor = style.textUnselected,
                            selectedContainerColor = style.bgSelected,
                            selectedLabelColor = style.textSelected,
                            selectedLeadingIconColor = style.textSelected
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (val state = listState) {
                is LoanListUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is LoanListUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = state.message, color = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(onClick = { loanViewModel.loadLoans(selectedStatus) }) {
                                Text("Coba Lagi")
                            }
                        }
                    }
                }
                is LoanListUiState.Success -> {
                    val filtered = state.items.filter { loan ->
                        val q = searchQuery.trim().lowercase()
                        q.isBlank() ||
                                (loan.equipmentName?.lowercase()?.contains(q) == true) ||
                                (loan.purpose?.lowercase()?.contains(q) == true) ||
                                (loan.userName?.lowercase()?.contains(q) == true) ||
                                (loan.adminNote?.lowercase()?.contains(q) == true) ||
                                (loan.returnNotes?.lowercase()?.contains(q) == true) ||
                                (loan.returnCondition?.lowercase()?.contains(q) == true)
                    }
                    if (filtered.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Assignment,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.size(56.dp)
                                )
                                Text(
                                    text = "Belum ada data peminjaman.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(filtered, key = { it.id }) { loan ->
                                LoanCard(loan = loan, isAdmin = isAdmin, onClick = { onLoanClick(loan.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoanCard(
    loan: RentalRequest,
    isAdmin: Boolean,
    onClick: () -> Unit
) {
    val statusStyle = getStatusStyle(loan.status)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = loan.equipmentName ?: "Peralatan #${loan.equipmentId.take(6)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = statusStyle.bgUnselected,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = statusStyle.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = statusStyle.textUnselected,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (isAdmin && !loan.userName.isNullOrBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = loan.userName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Inventory2,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${loan.quantity} unit",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${formatDisplayDate(loan.borrowDate)} s.d. ${formatDisplayDate(loan.returnDate)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            if (!loan.purpose.isNullOrBlank()) {
                Text(
                    text = "Keperluan: ${loan.purpose}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            val isReturned = loan.status == "RETURNED"
            val noteLabel = if (isReturned) "Catatan Pengembalian" else "Catatan Admin"
            val noteText = if (isReturned) {
                val conditionPrefix = loan.returnCondition?.takeIf { it.isNotBlank() }?.let { "[$it] " } ?: ""
                val bodyNote = loan.returnNotes?.takeIf { it.isNotBlank() } ?: loan.adminNote?.takeIf { it.isNotBlank() }
                if (bodyNote != null) "$conditionPrefix$bodyNote" else loan.returnCondition?.takeIf { it.isNotBlank() }
            } else {
                loan.adminNote?.takeIf { it.isNotBlank() }
            }

            if (noteText != null || loan.status == "APPROVED" || loan.status == "REJECTED" || isReturned) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "$noteLabel: ${noteText ?: "-"}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

private val shortMonths = listOf(
    "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
    "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
)

internal fun formatDisplayDate(raw: String?): String {
    if (raw.isNullOrBlank()) return "-"
    val datePart = raw.substringBefore("T").trim()
    val parts = datePart.split("-")
    if (parts.size != 3) return raw

    val year = parts[0]
    val monthIndex = parts[1].toIntOrNull()?.minus(1) ?: return raw
    val day = parts[2].toIntOrNull() ?: return raw

    if (monthIndex !in shortMonths.indices) return raw
    return "$day ${shortMonths[monthIndex]} $year"
}