package com.example.countingcalories.presentation

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.countingcalories.R
import com.example.countingcalories.ui.theme.CountingCaloriesTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.max

sealed class TopDest(val route: String, val label: String, val icon: ImageVector){
    data object Home    :    TopDest("home", "Home", Icons.Default.Home)
    data object Search  :    TopDest("search", "Search", Icons.Default.Search)
    data object Scan    :    TopDest("scan", "Scan", Icons.Default.Info)
    data object Add     :    TopDest("add","Add", Icons.Default.AddCircle)
    data object Stats   :    TopDest("stats","Stats", Icons.Default.DateRange)
}


val topDestinations = listOf(TopDest.Home, TopDest.Search, TopDest.Scan, TopDest.Add, TopDest.Stats)
data class Meal(val name: String, val calories: Int, val isLiquid: Boolean, val amountLiquid: Int = 0)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CountingCaloriesTheme {
                AppBoot()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalorieTrackerScreen(vm: TrackerViewModel = viewModel()){
    val meals = vm.meals
    val waterLiters by remember { derivedStateOf { meals.filter{ it.isLiquid }.sumOf { it.amountLiquid }.toFloat() / 1000f} }
    val goal = 2127
    val total by remember { derivedStateOf { meals.sumOf {it.calories} } }

    Scaffold (
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Трекер калорий", fontWeight = FontWeight.SemiBold
                        )
                        CurrentDateCard()
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { meals += Meal("Бычий хуй", calories = 95, false) }) { Text("+") }
        }
    ){
        padding ->
        LazyColumn (
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally, // выравнивание по центру
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Top) // Расстояние между элементами в столбце
        ){
            item { CaloriesProgressCard(total, goal, {TODO()}) }
            item {WaterProgressCard(
                waterLiters,
                {
                    meals += Meal("Вода питьевая", 0, true, 250)
                },
                { meals += Meal("Вода питьевая", 0, true, 330) },
                { meals += Meal("Вода питьевая", 0, true, 500) },
                { meals += Meal("Вода питьевая", 0, true, 1000) }) }
            if(meals.isEmpty()){
                item { Box(
                    modifier = Modifier
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ){
                    Text("Здесь еще пусто, так как ты еще ничего не съел. Нажми на '+', чтобы добавить еду.")
                } }
            }
            else{
                    itemsIndexed(meals) { index, meal -> MealCard(meal, { meals.removeAt(index) })}
            }

        }
    }
}

@Composable
fun CurrentDateCard(){
    val currentDate = LocalDate.now()
    val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
    val formattedDate = currentDate.format(formatter)
    Text(
        "Сегодня: $formattedDate",
        modifier = Modifier.fillMaxWidth(),
        fontSize = 16.sp

    )
}

@Composable
fun CaloriesProgressCard(
    calories: Int,
    goal: Int,
    onEditClick: () -> Unit
) {
    val progress = if (goal > 0) (calories.toFloat() / goal).coerceIn(0f, 1f) else 0f
    val remaining = max(0, goal - calories)
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.elevatedCardElevation(6.dp)
    ) {
        Box(
            modifier = Modifier
                .background(Color(0xFF2273FF))
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Column()
            {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Сегодняшние калории",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onEditClick)
                    {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Изменить цель",
                            tint = Color.White
                        )
                    }
                }
                Text(
                    "$calories / $goal",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(32.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp),
                    color = Color(0xFF8CC7FF),
                    trackColor = Color.White.copy(alpha = 0.25f)
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    "$remaining калорий осталось",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

}

@SuppressLint("DefaultLocale")
@Composable
fun WaterProgressCard(
    water: Float,
    onAddWater250: () -> Unit,
    onAddWater330: () -> Unit,
    onAddWater500: () -> Unit,
    onAddWater1000: () -> Unit,
    ){
    val progress = if (water > 0f) (water / 3.12f) else 0f
    val gradient = Brush.linearGradient(colors = listOf(Color(0xFF02B7DC), Color(0xFF2980FF)))
    ElevatedCard (
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.elevatedCardElevation(6.dp)
    ){
        Box(
            modifier = Modifier
                .background(gradient)
                .fillMaxWidth()
                .padding(16.dp)
        ){
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ){
                    Icon(painter = painterResource(
                        R.drawable.waterdrop),
                        contentDescription = "Вода",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        "Питьевой режим",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    String.format("%.2fL / 3,12L", water),
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(Modifier.height(32.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp),
                    color = Color(0xFF00D3F2),
                    trackColor = Color.White.copy(alpha = 0.25f)
                )
                Spacer(Modifier.height(32.dp))

                Row (
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ){
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        IconButton(
                            onAddWater250,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Column (
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ){
                                Icon(Icons.Default.Add, contentDescription = "Добавить 250 мл воды", tint = Color.White)
                                Text(
                                    "250ml",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }

                        }
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        IconButton(onAddWater330, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Add, contentDescription = "Добавить 250 мл воды", tint = Color.White)
                        }
                        Text(
                            "330ml",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        IconButton(onAddWater500, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Add, contentDescription = "Добавить 250 мл воды", tint = Color.White)
                        }
                        Text(
                            "500ml",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        IconButton(onAddWater1000, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Add, contentDescription = "Добавить 250 мл воды", tint = Color.White)
                        }
                        Text(
                            "1L",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                }
            }

        }
    }
}
@Composable
private fun MealCard(meal: Meal, onDelete: () -> Unit){
    ElevatedCard (
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ){
            Column {
                Text(meal.name, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(2.dp))
                Text("${meal.calories} ккал", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Удалить")
            }
        }
    }
}
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun AppBoot() {
    val nav = rememberNavController()
    val currentRoute = nav.currentBackStackEntryAsState().value?.destination?.route

    val windowInfo = currentWindowAdaptiveInfo()
    val layoutType = NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(windowInfo)

    NavigationSuiteScaffold(
        layoutType = layoutType,
        navigationSuiteItems = {
            topDestinations.forEach { dest ->
                val selected = currentRoute == dest.route
                item(
                    selected = selected,
                    onClick = {
                        nav.navigate(dest.route) {
                            popUpTo(nav.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon  = { Icon(dest.icon, contentDescription = dest.label) },
                    label = { Text(dest.label) }
                )
            }
        },
    ){
        val contentPadding = WindowInsets.safeDrawing.asPaddingValues()

        NavHost(
            navController = nav,
            startDestination = TopDest.Home.route,
            modifier = Modifier.padding(contentPadding)
        ) {
            composable(TopDest.Home.route)   { CalorieTrackerScreen() }
            composable(TopDest.Search.route) { /* SearchScreen() */ }
            composable(TopDest.Scan.route)   { /* ScanScreen() */ }
            composable(TopDest.Add.route)    { /* AddMealScreen() */ }
            composable(TopDest.Stats.route)  { /* StatsScreen() */ }
        }
    }
}
@Preview(
    showSystemUi = true,
    showBackground = true
)
@Composable
fun CalorieTrackerPreview(){
    AppBoot()
}