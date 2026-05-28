package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import android.net.Uri
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import coil.compose.AsyncImage
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.Equipment
import com.example.model.RentalItem
import com.example.model.RentalTransaction
import com.example.ui.viewmodel.MainViewModel
import com.example.utils.JsonUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRentalScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    var clientName by remember { mutableStateOf("") }
    var clientPhone by remember { mutableStateOf("") }
    var clientAddress by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var rentalDays by remember { mutableStateOf("1") }
    var paidAmount by remember { mutableStateOf("0") }
    var idImageUri by remember { mutableStateOf<Uri?>(null) }
    
    val allEquipment by viewModel.allEquipment.collectAsStateWithLifecycle()
    val selectedEquipment = remember { mutableStateMapOf<Equipment, Int>() }
    
    var totalRent by remember { mutableStateOf(0.0) }
    var remainingAmount by remember { mutableStateOf(0.0) }
    val context = LocalContext.current

    val imagePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let {
            idImageUri = it
            try {
                context.contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (e: Exception) {
                // Ignore exception if provider doesn't support it
            }
        }
    }

    fun calculateTotals() {
        var dailyTotal = 0.0
        selectedEquipment.forEach { (eq, quantity) ->
            dailyTotal += (eq.dailyPrice * quantity)
        }
        val days = rentalDays.toIntOrNull() ?: 1
        totalRent = dailyTotal * days
        val paid = paidAmount.toDoubleOrNull() ?: 0.0
        remainingAmount = totalRent - paid
    }

    LaunchedEffect(selectedEquipment.values.toList(), rentalDays, paidAmount) {
        calculateTotals()
    }

    val speechRecognizerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull() ?: ""
            // Simple NLP rules for Arabic commands:
            val text = spokenText.lowercase()
            
            // Name
            if (text.contains("اسمه") || text.contains("اسم العميل")) {
                val words = text.split(" ")
                val index = mapOf(
                    "اسمه" to words.indexOf("اسمه"),
                    "العميل" to words.indexOf("العميل")
                ).values.maxOrNull() ?: -1
                if (index != -1 && index < words.size - 1) {
                    clientName = words.subList(index + 1, words.size).joinToString(" ")
                }
            } else if (clientName.isEmpty() && !text.contains("اختار") && !text.contains("مدة") && !text.contains("مبلغ") && !text.contains("احفظ")) {
                // If it's just a name
                if (text.split(" ").size in 2..4) {
                    clientName = spokenText
                }
            }
            
            // Equipment selection
            if (text.contains("اختار") || text.contains("اضف") || text.contains("هات")) {
                allEquipment.forEach { eq ->
                    if (text.contains(eq.name.lowercase())) {
                        selectedEquipment[eq] = (selectedEquipment[eq] ?: 0) + 1
                    }
                }
            }

            // Duration
            if (text.contains("مدة") || text.contains("ايام") || text.contains("أيام") || text.contains("يوم")) {
                val numbers = text.filter { it.isDigit() }
                if (numbers.isNotEmpty()) {
                    rentalDays = numbers
                } else if (text.contains("يومين")) rentalDays = "2"
                else if (text.contains("ثلاث") || text.contains("تلت")) rentalDays = "3"
                else if (text.contains("اربع")) rentalDays = "4"
                else if (text.contains("خمس")) rentalDays = "5"
            }

            // Paid
            if (text.contains("دفع") || text.contains("مدفوع") || text.contains("مبلغ")) {
                val numbers = text.filter { it.isDigit() }
                if (numbers.isNotEmpty()) {
                    paidAmount = numbers
                }
            }
            
            // Save Trigger
            if (text.contains("احفظ") || text.contains("سيف") || text.contains("تم")) {
                // Not saving automatically to prevent mistakes, but we could trigger save action here
            }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("إضافة عميل جديد", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-EG")
                            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "تحدث بالأمر (مثال: اختار هيلتي) - يعمل بدون إنترنت")
                        }
                        try { speechRecognizerLauncher.launch(intent) } catch (e: Exception) {}
                    },
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ) {
                    Icon(Icons.Filled.Mic, contentDescription = "أوامر صوتية")
                }
            }
        ) { padding ->
            // the rest of the layout code remains similar as before we just modify the padding usage
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Client Info
                Text("بيانات العميل", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                
                OutlinedTextField(
                    value = clientName,
                    onValueChange = { clientName = it },
                    label = { Text("الاسم الكامل") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )
                OutlinedTextField(
                    value = clientPhone,
                    onValueChange = { clientPhone = it },
                    label = { Text("رقم الهاتف") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )
                OutlinedTextField(
                    value = clientAddress,
                    onValueChange = { clientAddress = it },
                    label = { Text("العنوان") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("ملاحظات (اختياري)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )
                
                OutlinedButton(
                    onClick = { imagePickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Filled.Image, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (idImageUri == null) "إرفاق صورة الهوية" else "تم إرفاق صورة الهوية (تغيير)")
                }
                
                if (idImageUri != null) {
                    AsyncImage(
                        model = idImageUri,
                        contentDescription = "صورة الهوية",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text("المعدات المتاحة", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        allEquipment.forEach { equipment ->
                            val currentQty = selectedEquipment[equipment] ?: 0
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = equipment.name, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Text(text = "${equipment.dailyPrice} جنيه / يوم", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { if (currentQty > 0) selectedEquipment[equipment] = currentQty - 1 else selectedEquipment.remove(equipment) }
                                    ) { Text("-", fontWeight = FontWeight.Bold, fontSize = MaterialTheme.typography.titleLarge.fontSize) }
                                    Text(text = "$currentQty", modifier = Modifier.padding(horizontal = 8.dp), color = MaterialTheme.colorScheme.onSurface)
                                    IconButton(
                                        onClick = { selectedEquipment[equipment] = currentQty + 1 }
                                    ) { Text("+", fontWeight = FontWeight.Bold, fontSize = MaterialTheme.typography.titleLarge.fontSize) }
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))

                Text("تفاصيل الإيجار", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = rentalDays,
                        onValueChange = { rentalDays = it },
                        label = { Text("عدد الأيام") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    OutlinedTextField(
                        value = paidAmount,
                        onValueChange = { paidAmount = it },
                        label = { Text("المبلغ المدفوع") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    )
                }

                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("إجمالي الإيجار:", fontWeight = FontWeight.Bold)
                            Text("$totalRent جنيه", fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("المتبقي على العميل:", fontWeight = FontWeight.Bold)
                            Text("$remainingAmount جنيه", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                
                Button(
                    onClick = {
                        val items = selectedEquipment.map { 
                            RentalItem(equipmentId = it.key.id, equipmentName = it.key.name, quantity = it.value, dailyPrice = it.key.dailyPrice) 
                        }.filter { it.quantity > 0 }

                        if (clientName.isNotBlank() && items.isNotEmpty()) {
                           val tx = RentalTransaction(
                               clientName = clientName,
                               clientPhone = clientPhone,
                               clientAddress = clientAddress,
                               notes = notes,
                               idImageUri = idImageUri?.toString(),
                               rentalDateTime = System.currentTimeMillis(),
                               rentalDays = rentalDays.toIntOrNull() ?: 1,
                               paidAmount = paidAmount.toDoubleOrNull() ?: 0.0,
                               equipmentListJson = JsonUtils.toJson(items),
                               totalRent = totalRent,
                               dailyRentPrice = totalRent / (rentalDays.toIntOrNull()?.takeIf { it > 0 } ?: 1),
                               remainingAmount = remainingAmount
                           )
                           viewModel.addTransaction(tx)
                           onBack()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("حفظ العملية", fontSize = MaterialTheme.typography.titleMedium.fontSize)
                }
                
                Spacer(modifier = Modifier.height(64.dp))
            }
        }
    }
}
