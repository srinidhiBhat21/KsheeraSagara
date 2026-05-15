package com.ksheerasagara.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ksheerasagara.app.data.Cow
import com.ksheerasagara.app.data.ExpenseLog
import com.ksheerasagara.app.data.IncomeLog
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val PrimaryGreen = Color(0xFF4CAF50)
private val DarkGreen = Color(0xFF2E7D32)
private val LightGreen = Color(0xFFE8F5E9)
private val PrimaryBlue = Color(0xFF2196F3)
private val DarkBlue = Color(0xFF1565C0)
private val PrimaryRed = Color(0xFFF44336)
private val Orange = Color(0xFFFF6F00)
private val Grey = Color(0xFF9E9E9E)
private val Gold = Color(0xFFFFC107)
private val CardBg = Color(0xFFF5F5F5)
private val DarkText = Color(0xFF212121)
private val LightText = Color(0xFF757575)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(color = Color.White) {
                    KsheeraSagaraApp()
                }
            }
        }
    }
}

private enum class Screen { Splash, Login, Profile, Home, Income, Expense, Analytics, Cows, More, Photos, Reviews }

@Composable
private fun KsheeraSagaraApp(vm: KsheeraSagaraViewModel = viewModel()) {
    var screen by remember { mutableStateOf(Screen.Splash) }
    vm.version.value

    when (screen) {
        Screen.Splash -> SplashScreen { screen = Screen.Login }
        Screen.Login -> LoginScreen(onLogin = { screen = Screen.Home }, onNewUser = { screen = Screen.Profile })
        Screen.Profile -> ProfileSetupScreen(vm) { screen = Screen.Home }
        Screen.Home -> MainScaffold(Screen.Home, { screen = it }) { HomeScreen(vm, { screen = Screen.Income }, { screen = Screen.Expense }) }
        Screen.Income -> IncomeEntryScreen(vm, onBack = { screen = Screen.Home })
        Screen.Expense -> ExpenseEntryScreen(vm, onBack = { screen = Screen.Home })
        Screen.Analytics -> MainScaffold(Screen.Analytics, { screen = it }) { AnalyticsScreen(vm) }
        Screen.Cows -> MainScaffold(Screen.Cows, { screen = it }) { CowAnalysisScreen(vm) }
        Screen.More -> MainScaffold(Screen.More, { screen = it }) { MoreScreen({ screen = Screen.Photos }, { screen = Screen.Reviews }) }
        Screen.Photos -> PhotoRecordsScreen(vm, onBack = { screen = Screen.More })
        Screen.Reviews -> ReviewScreen(vm, onBack = { screen = Screen.More })
    }
}

@Composable
private fun SplashScreen(onDone: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1400)
        onDone()
    }
    Box(Modifier.fillMaxSize().background(DarkGreen), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Filled.Pets, null, tint = Color.White, modifier = Modifier.size(82.dp))
            Text("KSHEERA-SAGARA", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text("Every Drop Counted", color = Color.White.copy(alpha = 0.85f), fontSize = 16.sp)
            Spacer(Modifier.height(48.dp))
            CircularProgressIndicator(color = Color.White)
        }
    }
}

@Composable
private fun LoginScreen(onLogin: () -> Unit, onNewUser: () -> Unit) {
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var otpSent by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().background(LightGreen).padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(Icons.Filled.Pets, null, tint = DarkGreen, modifier = Modifier.size(64.dp))
        Text("Ksheera-Sagara", color = DarkGreen, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(8.dp)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Login to Your Farm Account", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter(Char::isDigit).take(10) },
                    label = { Text("Phone Number") },
                    prefix = { Text("+91 ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = { otpSent = phone.length == 10 },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("SEND OTP") }
                if (otpSent) {
                    OutlinedTextField(
                        value = otp,
                        onValueChange = { otp = it.filter(Char::isDigit).take(6) },
                        label = { Text("6-digit OTP") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = onLogin,
                        enabled = otp.length == 6,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("VERIFY & LOGIN") }
                    TextButton(onClick = { otp = "" }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Resend OTP") }
                }
                TextButton(onClick = onNewUser, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text("First time user? Set up profile")
                }
            }
        }
    }
}

@Composable
private fun ProfileSetupScreen(vm: KsheeraSagaraViewModel, onDone: () -> Unit) {
    var fullName by remember { mutableStateOf("") }
    var farmName by remember { mutableStateOf("Ksheera-Sagara Farm") }
    var location by remember { mutableStateOf("") }
    var cowCount by remember { mutableStateOf("5") }
    FormScreen(title = "Set Up Your Farm Profile", color = DarkGreen, onBack = null) {
        OutlinedTextField(fullName, { fullName = it }, label = { Text("Farmer Full Name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(farmName, { farmName = it }, label = { Text("Farm Name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(location, { location = it }, label = { Text("Village / Location") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(cowCount, { cowCount = it.filter(Char::isDigit).take(2) }, label = { Text("Number of Cows (2-20)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
        Button(
            onClick = {
                vm.setupProfile(fullName, farmName, location, cowCount.toIntOrNull()?.coerceIn(2, 20) ?: 5)
                onDone()
            },
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
            modifier = Modifier.fillMaxWidth(),
        ) { Text("START MY FARM JOURNEY") }
    }
}

@Composable
private fun MainScaffold(active: Screen, navigate: (Screen) -> Unit, content: @Composable () -> Unit) {
    Scaffold(
        bottomBar = {
            NavigationBar {
                navItems().forEach { (screen, label, icon) ->
                    NavigationBarItem(
                        selected = active == screen,
                        onClick = { navigate(screen) },
                        icon = { Icon(icon, label) },
                        label = { Text(label) },
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) { content() }
    }
}

@Composable
private fun HomeScreen(vm: KsheeraSagaraViewModel, addIncome: () -> Unit, addExpense: () -> Unit) {
    val summary = vm.summary
    Column(Modifier.fillMaxSize()) {
        Header("KSHEERA-SAGARA", PrimaryGreen, rightIcon = Icons.Filled.Person)
        LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item { MetricCard("Monthly Income", money(summary.monthlyIncome), PrimaryGreen, CardBg) }
            item { MetricCard("Total Expense", money(summary.totalExpense), PrimaryRed, CardBg) }
            item { MetricCard("Net Profit", money(summary.netProfit), if (summary.netProfit >= 0) DarkGreen else PrimaryRed, LightGreen, bordered = true, badge = "CHECK") }
            item {
                Text(
                    "${summary.activeCows} Active Cows | Avg: Rs.${"%.2f".format(summary.averagePricePerLiter)}/L",
                    color = LightText,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(addIncome, colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue), modifier = Modifier.weight(1f)) { Text("+ Add Income") }
                    Button(addExpense, colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed), modifier = Modifier.weight(1f)) { Text("+ Add Expense") }
                }
            }
        }
    }
}

@Composable
private fun IncomeEntryScreen(vm: KsheeraSagaraViewModel, onBack: () -> Unit) {
    var cow by remember { mutableStateOf(vm.cows.firstOrNull()) }
    var liters by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    val total = (liters.toDoubleOrNull() ?: 0.0) * (price.toDoubleOrNull() ?: 0.0)
    FormScreen("Add Income", PrimaryBlue, onBack) {
        CowDropdown(vm.cows, cow) { cow = it }
        DecimalField("Liters produced", liters, { liters = it }, suffix = "L")
        DecimalField("Fat Content", fat, { fat = it }, suffix = "%")
        DecimalField("Price/Liter", price, { price = it }, prefix = "Rs.")
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(LightGreen).border(1.dp, PrimaryGreen, RoundedCornerShape(8.dp)).padding(18.dp)) {
            Text("TOTAL: ${money(total)}", color = DarkGreen, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = {
                    val selectedCow = cow ?: return@Button
                    vm.addIncome(selectedCow.id, liters.toDoubleOrNull() ?: 0.0, fat.toDoubleOrNull() ?: 0.0, price.toDoubleOrNull() ?: 0.0)
                    onBack()
                },
                enabled = cow != null && liters.toDoubleOrNull() != null && fat.toDoubleOrNull() != null && price.toDoubleOrNull() != null,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                modifier = Modifier.weight(1f),
            ) { Text("SAVE") }
            Button(onBack, colors = ButtonDefaults.buttonColors(containerColor = Grey), modifier = Modifier.weight(1f)) { Text("CANCEL") }
        }
    }
}

@Composable
private fun ExpenseEntryScreen(vm: KsheeraSagaraViewModel, onBack: () -> Unit) {
    val categories = listOf("Fodder", "Medicine & Veterinary", "Labor & Wages", "Electricity", "Equipment", "Miscellaneous")
    var category by remember { mutableStateOf(categories.first()) }
    var amount by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    FormScreen("Add Expense", PrimaryRed, onBack) {
        StringDropdown("Expense Category", categories, category) { category = it }
        DecimalField("Amount", amount, { amount = it }, prefix = "Rs.")
        OutlinedTextField(notes, { notes = it.take(200) }, label = { Text("Notes (optional)") }, minLines = 3, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = {
                    vm.addExpense(category, amount.toDoubleOrNull() ?: 0.0, notes)
                    onBack()
                },
                enabled = amount.toDoubleOrNull() != null,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                modifier = Modifier.weight(1f),
            ) { Text("SAVE") }
            Button(onBack, colors = ButtonDefaults.buttonColors(containerColor = Grey), modifier = Modifier.weight(1f)) { Text("CANCEL") }
        }
    }
}

@Composable
private fun CowAnalysisScreen(vm: KsheeraSagaraViewModel) {
    var showAdd by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) {
        Column {
            Header("Cow Analysis", DarkGreen)
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Current Month", color = LightText)
                Text("Sort: Highest Producer", color = LightText)
            }
            LazyColumn(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(vm.cows) { cow -> CowCard(cow, vm.incomes.filter { it.cowId == cow.id }, vm.expenses.sumOf { it.amount } / vm.cows.size.coerceAtLeast(1)) }
            }
        }
        FloatingActionButton(onClick = { showAdd = true }, containerColor = PrimaryGreen, modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp)) {
            Icon(Icons.Filled.Add, null)
        }
        if (showAdd) AddCowPanel(vm) { showAdd = false }
    }
}

@Composable
private fun AnalyticsScreen(vm: KsheeraSagaraViewModel) {
    val expenses = vm.expenses.groupBy { it.category }.mapValues { it.value.sumOf(ExpenseLog::amount) }
    val totalExpense = expenses.values.sum().takeIf { it > 0.0 } ?: 1.0
    Column(Modifier.fillMaxSize()) {
        Header("Analytics & Reports", PrimaryRed, rightIcon = Icons.Filled.Download)
        LazyColumn(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item { SectionTitle("Expense Breakdown") }
            items(expenses.entries.toList()) { entry ->
                val percent = (entry.value / totalExpense * 100).toInt()
                MetricCard("${entry.key}: $percent%", money(entry.value), PrimaryRed, CardBg)
            }
            item { SectionTitle("Income vs Expense Trend") }
            item { TrendPlaceholder(vm.incomes, vm.expenses) }
            item { SectionTitle("Monthly Summary") }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    SmallSummary("Best Day", vm.incomes.maxByOrNull { it.totalAmount }?.date?.format(DateTimeFormatter.ofPattern("MMM dd")) ?: "-")
                    SmallSummary("Highest Expense", money(vm.expenses.maxOfOrNull { it.amount } ?: 0.0))
                    SmallSummary("Avg Daily Income", money(vm.incomes.sumOf { it.totalAmount } / 30.0))
                }
            }
            item { Button({}, colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue), modifier = Modifier.fillMaxWidth()) { Icon(Icons.Filled.Download, null); Spacer(Modifier.width(8.dp)); Text("Generate PDF Report") } }
        }
    }
}

@Composable
private fun PhotoRecordsScreen(vm: KsheeraSagaraViewModel, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Header("Photo Records", DarkBlue, onBack = onBack)
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "Milk Slip", "Bill", "Health Card").forEach { Text(it, color = DarkBlue, modifier = Modifier.border(1.dp, DarkBlue, RoundedCornerShape(16.dp)).padding(horizontal = 12.dp, vertical = 6.dp)) }
        }
        LazyVerticalGrid(columns = GridCells.Fixed(3), modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(vm.photos) { photo ->
                Column(Modifier.clip(RoundedCornerShape(8.dp)).background(CardBg).padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.CameraAlt, null, tint = Grey, modifier = Modifier.size(42.dp))
                    Text(photo.category, fontSize = 12.sp, color = DarkText, textAlign = TextAlign.Center)
                    Text(photo.dateUploaded.format(DateTimeFormatter.ofPattern("MMM dd")), fontSize = 11.sp, color = LightText)
                }
            }
        }
    }
}

@Composable
private fun ReviewScreen(vm: KsheeraSagaraViewModel, onBack: () -> Unit) {
    var rating by remember { mutableStateOf(0) }
    var text by remember { mutableStateOf("") }
    val avg = vm.reviews.map { it.rating }.average().takeUnless { it.isNaN() } ?: 0.0
    Column(Modifier.fillMaxSize()) {
        Header("Rate & Review", Orange, onBack = onBack)
        LazyColumn(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Card(shape = RoundedCornerShape(8.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("How was your experience?", fontWeight = FontWeight.Bold)
                        Row {
                            (1..5).forEach { star ->
                                IconButton(onClick = { rating = star }) {
                                    Icon(if (star <= rating) Icons.Filled.Star else Icons.Outlined.StarBorder, null, tint = Gold)
                                }
                            }
                        }
                        OutlinedTextField(text, { text = it.take(500) }, label = { Text("Write your review here...") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                        Button(onClick = { vm.addReview(rating, text); text = "" }, enabled = rating > 0, colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen), modifier = Modifier.fillMaxWidth()) { Text("SUBMIT REVIEW") }
                    }
                }
            }
            item { SectionTitle("What Other Farmers Say") }
            item { Text("%.1f stars (${vm.reviews.size} reviews)".format(avg), fontSize = 20.sp, fontWeight = FontWeight.Bold) }
            items(vm.reviews.sortedByDescending { it.submittedAt }) { review ->
                Card(colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(8.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("${review.rating}/5 stars", color = Gold)
                        Text(review.text)
                        Text("${review.submittedAt} - Verified Farmer", color = LightText, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun MoreScreen(openPhotos: () -> Unit, openReviews: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Header("More", DarkGreen)
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            MoreRow("Photo Records", "Milk slips, bills, and health cards", Icons.Filled.CameraAlt, openPhotos)
            MoreRow("Rate & Review", "Share your experience", Icons.Filled.Star, openReviews)
            MoreRow("Sync Status", "Offline-first sync pending records", Icons.Filled.Check) {}
        }
    }
}

@Composable
private fun FormScreen(title: String, color: Color, onBack: (() -> Unit)?, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Header(title, color, onBack = onBack)
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp), content = content)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Header(title: String, color: Color, rightIcon: androidx.compose.ui.graphics.vector.ImageVector? = null, onBack: (() -> Unit)? = null) {
    TopAppBar(
        title = { Text(title, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
        navigationIcon = { if (onBack != null) TextButton(onClick = onBack) { Text("Back", color = Color.White) } },
        actions = { if (rightIcon != null) Icon(rightIcon, null, tint = Color.White, modifier = Modifier.padding(end = 12.dp)) },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = color),
    )
}

@Composable
private fun MetricCard(label: String, value: String, valueColor: Color, background: Color, bordered: Boolean = false, badge: String? = null) {
    val modifier = if (bordered) Modifier.border(2.dp, DarkGreen, RoundedCornerShape(8.dp)) else Modifier
    Card(colors = CardDefaults.cardColors(containerColor = background), shape = RoundedCornerShape(8.dp), modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(label, color = DarkText)
                Text(value, color = valueColor, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }
            if (badge != null) Text(badge, color = Color.White, modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(DarkGreen).padding(horizontal = 12.dp, vertical = 6.dp))
        }
    }
}

@Composable
private fun CowCard(cow: Cow, incomes: List<IncomeLog>, costShare: Double) {
    val liters = incomes.sumOf { it.litersProduced }
    val income = incomes.sumOf { it.totalAmount }
    val fat = incomes.map { it.fatPercentage }.average().takeUnless { it.isNaN() } ?: 0.0
    val profit = income - costShare
    Card(colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(8.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${cow.name} - ${cow.breed}", fontWeight = FontWeight.Bold)
                Text(cow.status, color = PrimaryGreen)
            }
            Text("Total Liters this month: %.1f L".format(liters))
            Text("Income generated: ${money(income)}")
            Text("Fat average: %.1f%%".format(fat))
            Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFFD6D6D6))) {
                Box(Modifier.fillMaxWidth((profit.coerceAtLeast(0.0) / 10000.0).coerceIn(0.08, 1.0).toFloat()).height(8.dp).background(PrimaryGreen))
            }
        }
    }
}

@Composable
private fun AddCowPanel(vm: KsheeraSagaraViewModel, onClose: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var breed by remember { mutableStateOf("Jersey") }
    var age by remember { mutableStateOf("") }
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.25f)), contentAlignment = Alignment.Center) {
        Card(shape = RoundedCornerShape(8.dp), modifier = Modifier.padding(24.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Add New Cow", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                OutlinedTextField(name, { name = it }, label = { Text("Cow Name / ID") }, modifier = Modifier.fillMaxWidth())
                StringDropdown("Breed", listOf("Jersey", "HF", "Gir", "Sahiwal", "Other"), breed) { breed = it }
                OutlinedTextField(age, { age = it.filter(Char::isDigit).take(2) }, label = { Text("Age") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button({ vm.addCow(name.ifBlank { "Cow ${vm.cows.size + 1}" }, breed, age.toIntOrNull() ?: 1); onClose() }, colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen), modifier = Modifier.weight(1f)) { Text("ADD COW") }
                    Button(onClose, colors = ButtonDefaults.buttonColors(containerColor = Grey), modifier = Modifier.weight(1f)) { Text("CANCEL") }
                }
            }
        }
    }
}

@Composable
private fun TrendPlaceholder(incomes: List<IncomeLog>, expenses: List<ExpenseLog>) {
    Row(Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(8.dp)).background(CardBg).padding(12.dp), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        val maxValue = (incomes.maxOfOrNull { it.totalAmount } ?: 1.0).coerceAtLeast(expenses.maxOfOrNull { it.amount } ?: 1.0)
        incomes.takeLast(10).forEach {
            Box(Modifier.weight(1f).height(((it.totalAmount / maxValue) * 130).toFloat().dp).background(PrimaryBlue))
        }
        expenses.takeLast(4).forEach {
            Box(Modifier.weight(1f).height(((it.amount / maxValue) * 130).toFloat().dp).background(PrimaryRed))
        }
    }
}

@Composable
private fun RowScope.SmallSummary(label: String, value: String) {
    Card(colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(8.dp), modifier = Modifier.weight(1f)) {
        Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = LightText, fontSize = 12.sp, textAlign = TextAlign.Center)
            Text(value, color = DarkText, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DarkText)
}

@Composable
private fun MoreRow(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = DarkGreen, modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold)
                Text(subtitle, color = LightText)
            }
        }
    }
}

@Composable
private fun DecimalField(label: String, value: String, onValue: (String) -> Unit, prefix: String? = null, suffix: String? = null) {
    OutlinedTextField(
        value = value,
        onValueChange = { input -> onValue(input.filter { it.isDigit() || it == '.' }.take(8)) },
        label = { Text(label) },
        prefix = prefix?.let { { Text(it) } },
        suffix = suffix?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CowDropdown(cows: List<Cow>, selected: Cow?, onSelected: (Cow) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedTextField(
            value = selected?.name ?: "Select Cow",
            onValueChange = {},
            readOnly = true,
            label = { Text("Select Cow") },
            modifier = Modifier.fillMaxWidth().clickable { expanded = true },
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            cows.forEach { cow ->
                DropdownMenuItem(text = { Text("${cow.name} (${cow.breed})") }, onClick = { onSelected(cow); expanded = false })
            }
        }
    }
}

@Composable
private fun StringDropdown(label: String, values: List<String>, selected: String, onSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedTextField(value = selected, onValueChange = {}, readOnly = true, label = { Text(label) }, modifier = Modifier.fillMaxWidth().clickable { expanded = true })
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            values.forEach { value -> DropdownMenuItem(text = { Text(value) }, onClick = { onSelected(value); expanded = false }) }
        }
    }
}

private fun navItems() = listOf(
    Triple(Screen.Home, "Home", Icons.Filled.Home),
    Triple(Screen.Analytics, "Analytics", Icons.Filled.Analytics),
    Triple(Screen.Cows, "Cows", Icons.Filled.Pets),
    Triple(Screen.More, "More", Icons.Filled.Menu),
)

private fun money(value: Double): String = NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(value)
