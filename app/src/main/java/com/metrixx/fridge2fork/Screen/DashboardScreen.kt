package com.metrixx.fridge2fork.screen

import android.content.Context
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.delay

// Light-weight recipe model for this screen
data class DashboardUserData(val username: String)

data class Recipe(
    val id: String = "",
    val name: String,
    val desc: String,
    val cookTime: String,
    val difficulty: String,
    val ingredients: List<String> = emptyList(),
    val steps: List<String> = emptyList(),
    val nutrition: NutritionFacts = NutritionFacts("0 kcal", "0g", "0g", "0g"),
    val isSaved: Boolean = false
)

data class NutritionFacts(val calories: String, val protein: String, val carbs: String, val fat: String)

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalAnimationApi::class
)
@Composable
fun DashboardScreen(
    navController: NavController,
    userData: DashboardUserData,
    onLogout: () -> Unit
) {
    val ctx = LocalContext.current

    var isDarkTheme by remember { mutableStateOf(true) }
    val bgColor = if (isDarkTheme) {
        Brush.verticalGradient(
            listOf(
                Color(0xFF050816),
                Color(0xFF141A33)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color(0xFFF4F7FF),
                Color(0xFFE3E7FF)
            )
        )
    }
    val textColor = if (isDarkTheme) Color.White else Color(0xFF111827)
    val accentColor = if (isDarkTheme) Color(0xFF64FFDA) else Color(0xFF0EA5E9)
    val secondaryAccent = if (isDarkTheme) Color(0xFF8B5CF6) else Color(0xFFEC4899)

    var ingredientInput by remember { mutableStateOf("") }
    var recipes by remember { mutableStateOf<List<Recipe>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var showProfileMenu by remember { mutableStateOf(false) }

    // Saved recipes & detail bottom sheet
    var showSavedPanel by remember { mutableStateOf(false) }
    var selectedRecipe by remember { mutableStateOf<Recipe?>(null) }

    val savedRecipes = recipes.filter { it.isSaved }

    // Animated background motion
    val infiniteTransition = rememberInfiniteTransition(label = "orb")
    val orbOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            tween(20000, easing = LinearEasing),
            RepeatMode.Restart
        ),
        label = "offset"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        // soft animated orb
        Box(
            modifier = Modifier
                .offset(x = (orbOffset - 180).dp, y = 220.dp)
                .size(260.dp)
                .blur(95.dp)
                .background(
                    accentColor.copy(alpha = if (isDarkTheme) 0.18f else 0.12f),
                    RoundedCornerShape(50)
                )
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Welcome back, ${userData.username} 👋",
                            color = textColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    },
                    actions = {
                        // Saved recipes chip (top-right)
                        if (savedRecipes.isNotEmpty()) {
                            AssistChip(
                                onClick = { showSavedPanel = true },
                                label = {
                                    Text("Saved (${savedRecipes.size})")
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Favorite,
                                        contentDescription = null,
                                        tint = Color(0xFFFF4B91)
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = if (isDarkTheme)
                                        Color(0x33F97373)
                                    else
                                        Color(0xFFFFE4E6)
                                ),
                                border = BorderStroke(1.dp, Color(0xFFFF4B91).copy(alpha = 0.5f))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        // Profile dropdown
                        Box {
                            IconButton(onClick = { showProfileMenu = !showProfileMenu }) {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = "Profile",
                                    tint = accentColor
                                )
                            }

                            DropdownMenu(
                                expanded = showProfileMenu,
                                onDismissRequest = { showProfileMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(if (isDarkTheme) "Light Mode" else "Dark Mode") },
                                    onClick = {
                                        isDarkTheme = !isDarkTheme
                                        showProfileMenu = false
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                            contentDescription = null
                                        )
                                    }
                                )

                                DropdownMenuItem(
                                    text = { Text("Log Out") },
                                    onClick = {
                                        ctx.getSharedPreferences("fridge2fork_prefs", Context.MODE_PRIVATE)
                                            .edit().clear().apply()
                                        showProfileMenu = false
                                        onLogout()
                                    },
                                    leadingIcon = {
                                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                                    }
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Search section card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDarkTheme) Color(0xCC111827) else Color.White
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "What’s in your fridge? 🧊",
                            color = textColor,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Type ingredients and I’ll generate smart recipe ideas for you.",
                            color = textColor.copy(alpha = 0.7f),
                            fontSize = 13.sp
                        )

                        Spacer(Modifier.height(16.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = ingredientInput,
                                onValueChange = { ingredientInput = it },
                                placeholder = {
                                    Text(
                                        "e.g., Tomato, Chicken, Rice",
                                        color = textColor.copy(alpha = 0.5f)
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = accentColor,
                                    unfocusedBorderColor = accentColor.copy(alpha = 0.35f),
                                    focusedTextColor = textColor,
                                    unfocusedTextColor = textColor,
                                    cursorColor = accentColor,
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent
                                ),
                                singleLine = true
                            )

                            IconButton(
                                onClick = {
                                    if (ingredientInput.isNotBlank()) {
                                        isLoading = true
                                        recipes = emptyList()
                                    }
                                },
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(accentColor, secondaryAccent)
                                        ),
                                        CircleShape
                                    )
                            ) {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }

                // Results / Loading
                AnimatedContent(
                    targetState = isLoading,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(400)) togetherWith
                                fadeOut(animationSpec = tween(400))
                    },
                    modifier = Modifier.weight(1f)
                ) { loading ->
                    if (loading) {
                        // Centered loader
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                color = accentColor,
                                strokeWidth = 4.dp
                            )
                            Spacer(Modifier.height(16.dp))
                            Text("Finding recipes...", color = textColor)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Generating recipes from your ingredients",
                                color = textColor.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        // Launch generation once when loading becomes true
                        LaunchedEffect(isLoading) {
                            if (isLoading) {
                                delay(1200) // simulate API
                                recipes = generateSampleRecipes(ingredientInput)
                                isLoading = false
                            }
                        }
                    } else {
                        if (recipes.isEmpty()) {
                            // Empty state
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Default.Fastfood,
                                    contentDescription = null,
                                    tint = accentColor.copy(alpha = 0.9f),
                                    modifier = Modifier.size(42.dp)
                                )
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    "No recipes yet",
                                    color = textColor.copy(alpha = 0.9f),
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Type ingredients and tap the search icon to get ideas.",
                                    color = textColor.copy(alpha = 0.6f),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                item {
                                    Text(
                                        text = "Found ${recipes.size} recipes for you",
                                        color = Color(0xFF4CAF50),
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
                                    )
                                }
                                items(recipes, key = { it.id }) { recipe ->
                                    RecipeCard(
                                        recipe = recipe,
                                        textColor = textColor,
                                        isDarkTheme = isDarkTheme,
                                        onClick = {
                                            selectedRecipe = recipe
                                        },
                                        onToggleSave = {
                                            recipes = recipes.map {
                                                if (it.id == recipe.id)
                                                    it.copy(isSaved = !it.isSaved)
                                                else it
                                            }
                                        }
                                    )
                                }
                                item { Spacer(modifier = Modifier.height(24.dp)) }
                            }
                        }
                    }
                }
            }
        }

        // Bottom sheet: Recipe details
        val detailSheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true
        )

        if (selectedRecipe != null) {
            ModalBottomSheet(
                onDismissRequest = { selectedRecipe = null },
                sheetState = detailSheetState,
                containerColor = if (isDarkTheme) Color(0xFF020617) else Color(0xFFF9FAFB)
            ) {
                RecipeDetailSheet(
                    recipe = selectedRecipe!!,
                    isDarkTheme = isDarkTheme,
                    accentColor = accentColor,
                    secondaryAccent = secondaryAccent,
                    onToggleSave = {
                        recipes = recipes.map {
                            if (it.id == selectedRecipe!!.id)
                                it.copy(isSaved = !it.isSaved)
                            else it
                        }
                        selectedRecipe = recipes.firstOrNull { it.id == selectedRecipe!!.id }
                    }
                )
            }
        }

        // Bottom sheet: Saved recipes panel
        val savedSheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true
        )

        if (showSavedPanel) {
            ModalBottomSheet(
                onDismissRequest = { showSavedPanel = false },
                sheetState = savedSheetState,
                containerColor = if (isDarkTheme) Color(0xFF020617) else Color(0xFFF9FAFB)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Saved Recipes",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp
                        )
                        IconButton(onClick = { showSavedPanel = false }) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Close"
                            )
                        }
                    }

                    if (savedRecipes.isEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "No recipes saved yet. Tap the heart on a recipe to save it.",
                            color = textColor.copy(alpha = 0.7f),
                            fontSize = 13.sp
                        )
                    } else {
                        Spacer(Modifier.height(8.dp))
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(savedRecipes, key = { it.id }) { recipe ->
                                SavedRecipeRow(
                                    recipe = recipe,
                                    onClick = {
                                        selectedRecipe = recipe
                                        showSavedPanel = false
                                    }
                                )
                            }
                            item { Spacer(modifier = Modifier.height(16.dp)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecipeCard(
    recipe: Recipe,
    textColor: Color,
    isDarkTheme: Boolean,
    onClick: () -> Unit,
    onToggleSave: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(
                BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xFF38BDF8).copy(alpha = 0.7f),
                            Color(0xFF22C55E).copy(alpha = 0.7f)
                        )
                    )
                ),
                RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDarkTheme) Color(0xE6111827) else Color(0xFFFFFFFF)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recipe.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = textColor
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = recipe.desc,
                        color = textColor.copy(alpha = 0.75f),
                        maxLines = 2,
                        fontSize = 13.sp
                    )
                }

                IconButton(onClick = { onToggleSave() }) {
                    Icon(
                        imageVector = if (recipe.isSaved) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (recipe.isSaved) "Unsave" else "Save",
                        tint = if (recipe.isSaved) Color(0xFFFF4B91) else textColor.copy(alpha = 0.7f)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                InfoChip(Icons.Default.Timer, recipe.cookTime, Color(0xFF38BDF8), isDarkTheme)
                InfoChip(Icons.Default.Star, recipe.difficulty, Color(0xFFFACC15), isDarkTheme)
                InfoChip(Icons.Default.LocalFireDepartment, recipe.nutrition.calories, Color(0xFFF97316), isDarkTheme)
            }

            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF22C55E),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "Uses ${recipe.ingredients.size} of your ingredients",
                    color = Color(0xFF22C55E),
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun InfoChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    color: Color,
    isDarkTheme: Boolean
) {
    Row(
        modifier = Modifier
            .background(
                if (isDarkTheme) color.copy(alpha = 0.25f) else color.copy(alpha = 0.14f),
                shape = RoundedCornerShape(999.dp)
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(6.dp))
        Text(text = text, color = if (isDarkTheme) Color.White else Color(0xFF020617), fontSize = 12.sp)
    }
}

@Composable
fun RecipeDetailSheet(
    recipe: Recipe,
    isDarkTheme: Boolean,
    accentColor: Color,
    secondaryAccent: Color,
    onToggleSave: () -> Unit
) {
    val textColor = if (isDarkTheme) Color.White else Color(0xFF020617)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    recipe.name,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp,
                    color = textColor
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    recipe.desc,
                    color = textColor.copy(alpha = 0.7f),
                    fontSize = 13.sp
                )
            }

            IconButton(onClick = { onToggleSave() }) {
                Icon(
                    imageVector = if (recipe.isSaved) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = null,
                    tint = if (recipe.isSaved) Color(0xFFFF4B91) else textColor.copy(alpha = 0.7f)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            InfoChip(Icons.Default.Timer, recipe.cookTime, Color(0xFF38BDF8), isDarkTheme)
            InfoChip(Icons.Default.Star, recipe.difficulty, Color(0xFFFACC15), isDarkTheme)
            InfoChip(Icons.Default.LocalFireDepartment, recipe.nutrition.calories, Color(0xFFF97316), isDarkTheme)
        }

        Spacer(Modifier.height(16.dp))

        // Ingredients
        Text(
            "Ingredients",
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color = textColor
        )
        Spacer(Modifier.height(6.dp))
        if (recipe.ingredients.isEmpty()) {
            Text(
                "No ingredients list available.",
                color = textColor.copy(alpha = 0.7f),
                fontSize = 13.sp
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                recipe.ingredients.forEach { ingredient ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(
                                    Brush.radialGradient(
                                        listOf(accentColor, secondaryAccent)
                                    ),
                                    CircleShape
                                )
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            ingredient,
                            color = textColor,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Steps
        Text(
            "Steps",
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color = textColor
        )
        Spacer(Modifier.height(6.dp))
        if (recipe.steps.isEmpty()) {
            Text(
                "No step-by-step instructions available.",
                color = textColor.copy(alpha = 0.7f),
                fontSize = 13.sp
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                recipe.steps.forEachIndexed { index, step ->
                    Row(
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            "${index + 1}. ",
                            fontWeight = FontWeight.SemiBold,
                            color = accentColor,
                            fontSize = 13.sp
                        )
                        Text(
                            step,
                            color = textColor,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Nutrition
        Text(
            "Nutrition (approx.)",
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color = textColor
        )
        Spacer(Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            NutritionBox("Calories", recipe.nutrition.calories, isDarkTheme)
            NutritionBox("Protein", recipe.nutrition.protein, isDarkTheme)
            NutritionBox("Carbs", recipe.nutrition.carbs, isDarkTheme)
            NutritionBox("Fat", recipe.nutrition.fat, isDarkTheme)
        }

        Spacer(Modifier.height(18.dp))

        Button(
            onClick = { onToggleSave() },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Brush.horizontalGradient(
                    listOf(accentColor, secondaryAccent)
                ).let { Color(0xFF22C55E) } // fallback solid; gradient not directly supported here
            )
        ) {
            Icon(
                imageVector = if (recipe.isSaved) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = null
            )
            Spacer(Modifier.width(8.dp))
            Text(if (recipe.isSaved) "Remove from saved" else "Save this recipe")
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun NutritionBox(
    label: String,
    value: String,
    isDarkTheme: Boolean
) {
    val bg = if (isDarkTheme) Color(0xFF020617) else Color(0xFFFFFFFF)
    val border = if (isDarkTheme) Color(0xFF1F2937) else Color(0xFFE5E7EB)
    val textColor = if (isDarkTheme) Color.White else Color(0xFF020617)

    Column(
        modifier = Modifier
            .widthIn(min = 70.dp)
            .border(1.dp, border, RoundedCornerShape(12.dp))
            .background(bg, RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(label, color = textColor.copy(alpha = 0.7f), fontSize = 11.sp)
        Text(value, color = textColor, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

@Composable
fun SavedRecipeRow(
    recipe: Recipe,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Default.Favorite,
            contentDescription = null,
            tint = Color(0xFFFF4B91),
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(10.dp))
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                recipe.name,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
            Text(
                "${recipe.cookTime} • ${recipe.difficulty}",
                fontSize = 11.sp,
                color = Color.Gray
            )
        }
        Icon(
            Icons.Default.KeyboardArrowRight,
            contentDescription = null
        )
    }
}

// Simple sample generator — replace with AI call in repository
fun generateSampleRecipes(ingredientInput: String): List<Recipe> {
    val base = if (ingredientInput.isBlank()) "Ingredient" else ingredientInput.trim()
    return listOf(
        Recipe(
            id = "r1",
            name = "Quick $base Stir-Fry",
            desc = "A fast and easy meal using your ingredients.",
            cookTime = "15 min",
            difficulty = "Easy",
            ingredients = listOf(base, "Soy sauce", "Garlic", "Ginger"),
            steps = listOf(
                "Heat oil in a pan over medium-high heat.",
                "Add $base and stir-fry for 5–7 minutes until slightly golden.",
                "Stir in soy sauce, garlic, and ginger and cook for another 2 minutes.",
                "Serve hot with steamed rice or noodles."
            ),
            nutrition = NutritionFacts(
                calories = "250 kcal",
                protein = "12g",
                carbs = "30g",
                fat = "8g"
            )
        ),
        Recipe(
            id = "r2",
            name = "$base Pasta Delight",
            desc = "Simple pasta dish with bold flavor.",
            cookTime = "25 min",
            difficulty = "Medium",
            ingredients = listOf(base, "Pasta", "Garlic", "Olive oil", "Parmesan"),
            steps = listOf(
                "Boil pasta in salted water according to package directions.",
                "In a pan, sauté garlic in olive oil until fragrant.",
                "Add cooked $base (if needed) and toss for 3–4 minutes.",
                "Mix the cooked pasta into the pan and coat with the sauce.",
                "Top with grated parmesan and serve warm."
            ),
            nutrition = NutritionFacts(
                calories = "420 kcal",
                protein = "15g",
                carbs = "65g",
                fat = "12g"
            )
        ),
        Recipe(
            id = "r3",
            name = "Fresh $base Salad Bowl",
            desc = "A refreshing and light salad bowl.",
            cookTime = "10 min",
            difficulty = "Easy",
            ingredients = listOf(base, "Lettuce", "Cherry tomatoes", "Cucumber", "Vinaigrette"),
            steps = listOf(
                "Wash and chop all vegetables into bite-sized pieces.",
                "Add $base, lettuce, cherry tomatoes, and cucumber to a large bowl.",
                "Drizzle with vinaigrette or olive oil and lemon juice.",
                "Toss well and serve immediately."
            ),
            nutrition = NutritionFacts(
                calories = "150 kcal",
                protein = "5g",
                carbs = "18g",
                fat = "6g"
            )
        ),
        Recipe(
            id = "r4",
            name = "Comfort $base Curry",
            desc = "Rich and cozy curry made at home.",
            cookTime = "30 min",
            difficulty = "Hard",
            ingredients = listOf(base, "Curry powder", "Coconut milk", "Onion", "Tomatoes"),
            steps = listOf(
                "Heat oil in a pot and sauté sliced onions until golden.",
                "Add $base and curry powder and cook for 5 minutes, stirring often.",
                "Pour in coconut milk and chopped tomatoes.",
                "Simmer for 15–20 minutes until the curry thickens.",
                "Taste and adjust salt, then serve with rice or naan."
            ),
            nutrition = NutritionFacts(
                calories = "380 kcal",
                protein = "18g",
                carbs = "42g",
                fat = "16g"
            )
        ),
        Recipe(
            id = "r5",
            name = "Crispy $base Wraps",
            desc = "Quick grab-and-go wrap idea.",
            cookTime = "12 min",
            difficulty = "Easy",
            ingredients = listOf(base, "Tortillas", "Lettuce", "Sauce"),
            steps = listOf(
                "Warm tortillas in a dry pan or microwave.",
                "Layer lettuce and cooked $base in the center of each tortilla.",
                "Drizzle your favorite sauce (mayo, yogurt, or spicy sauce).",
                "Roll up tightly, slice in half, and serve."
            ),
            nutrition = NutritionFacts(
                calories = "280 kcal",
                protein = "10g",
                carbs = "35g",
                fat = "9g"
            )
        )
    )
}