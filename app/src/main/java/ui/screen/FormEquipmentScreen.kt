package ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import model.EquipmentRequest
import ui.viewmodel.EquipmentActionUiState
import ui.viewmodel.EquipmentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormEquipmentScreen(
    equipmentId: String?,
    viewModel: EquipmentViewModel,
    onNavigateBack: () -> Unit
) {
    val isEditMode = !equipmentId.isNullOrBlank()
    val selectedEquipment by viewModel.selectedEquipment.collectAsState()
    val actionState by viewModel.actionState.collectAsState()

    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Audio") }
    var description by remember { mutableStateOf("") }
    var totalStockText by remember { mutableStateOf("") }
    var availableStockText by remember { mutableStateOf("") }
    var condition by remember { mutableStateOf("BAIK") }
    var localError by remember { mutableStateOf<String?>(null) }

    val categories = listOf("Audio", "Visual", "Komunikasi", "Pencahayaan", "Dokumentasi")
    val conditions = listOf("BAIK", "RUSAK_RINGAN", "RUSAK_BERAT")

    LaunchedEffect(equipmentId) {
        if (isEditMode && equipmentId != null) {
            viewModel.loadEquipmentById(equipmentId)
        }
    }

    LaunchedEffect(selectedEquipment, isEditMode) {
        if (isEditMode && selectedEquipment != null && selectedEquipment!!.id == equipmentId) {
            name = selectedEquipment!!.name
            category = selectedEquipment!!.category
            description = selectedEquipment!!.description ?: ""
            totalStockText = selectedEquipment!!.totalStock.toString()
            availableStockText = selectedEquipment!!.availableStock.toString()
            condition = selectedEquipment!!.condition
        }
    }

    LaunchedEffect(actionState) {
        if (actionState is EquipmentActionUiState.Success) {
            viewModel.resetActionState()
            onNavigateBack()
        }
    }

    Scaffold(
        containerColor = Color(0xFFEFF6FF),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                ),
                title = {
                    Text(
                        text = if (isEditMode) "Edit Peralatan" else "Tambah Peralatan",
                        fontWeight = FontWeight.Bold
                    )
                },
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
                    Text(
                        text = "Informasi Alat",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nama Peralatan") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Kategori",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.take(3).forEach { cat ->
                            val isSelected = category == cat
                            FilterChip(
                                selected = isSelected,
                                onClick = { category = cat },
                                label = { Text(cat) },
                                leadingIcon = if (isSelected) {
                                    {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null,
                                shape = RoundedCornerShape(50),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color.White
                                )
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.drop(3).forEach { cat ->
                            val isSelected = category == cat
                            FilterChip(
                                selected = isSelected,
                                onClick = { category = cat },
                                label = { Text(cat) },
                                leadingIcon = if (isSelected) {
                                    {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null,
                                shape = RoundedCornerShape(50),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color.White
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = totalStockText,
                        onValueChange = { input ->
                            if (input.all { it.isDigit() }) {
                                totalStockText = input
                            }
                        },
                        label = { Text("Total Stok") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (isEditMode) {
                        OutlinedTextField(
                            value = availableStockText,
                            onValueChange = { input ->
                                if (input.all { it.isDigit() }) {
                                    availableStockText = input
                                }
                            },
                            label = { Text("Stok Tersedia") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Text(
                        text = "Kondisi",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        conditions.forEach { cond ->
                            val isSelected = condition == cond
                            FilterChip(
                                selected = isSelected,
                                onClick = { condition = cond },
                                label = { Text(cond) },
                                shape = RoundedCornerShape(50),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Deskripsi (Opsional)") },
                        minLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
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
            if (actionState is EquipmentActionUiState.Error) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = (actionState as EquipmentActionUiState.Error).message,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = {
                    val trimmedName = name.trim()
                    val totalStock = totalStockText.toIntOrNull()
                    val availableStock = availableStockText.toIntOrNull()

                    when {
                        trimmedName.isEmpty() -> {
                            localError = "Nama peralatan wajib diisi."
                            return@Button
                        }
                        totalStockText.isBlank() || !totalStockText.all { it.isDigit() } || totalStock == null || totalStock <= 0 -> {
                            localError = "Total stok wajib diisi angka bulat lebih dari 0 (tanpa huruf atau simbol)."
                            return@Button
                        }
                        isEditMode && (availableStockText.isBlank() || !availableStockText.all { it.isDigit() } || availableStock == null) -> {
                            localError = "Stok tersedia wajib diisi angka bulat (tanpa huruf atau simbol)."
                            return@Button
                        }
                        isEditMode && availableStock != null && availableStock > totalStock -> {
                            localError = "Stok tersedia tidak boleh melebihi total stok."
                            return@Button
                        }
                    }

                    localError = null
                    val request = EquipmentRequest(
                        name = trimmedName,
                        category = category,
                        description = description.trim().ifBlank { null },
                        totalStock = totalStock!!,
                        availableStock = if (isEditMode) availableStock else totalStock,
                        condition = condition
                    )
                    if (isEditMode && equipmentId != null) {
                        viewModel.updateEquipment(equipmentId, request)
                    } else {
                        viewModel.createEquipment(request)
                    }
                },
                enabled = actionState !is EquipmentActionUiState.Loading,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (actionState is EquipmentActionUiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Text(
                        text = if (isEditMode) "Simpan Perubahan" else "Tambah Peralatan",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}