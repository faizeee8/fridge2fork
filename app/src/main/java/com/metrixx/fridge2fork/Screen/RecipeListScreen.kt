@file:OptIn(ExperimentalMaterial3Api::class)
package com.metrixx.fridge2fork.screen

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// ---------- Data classes ----------
data class RecipeItem(
    val id: String,
    val name: String,
    val desc: String,
    val cookTime: String,
    val difficulty: String,
    val ingredients: List<String>,
    val steps: List<String>,
    val nutrition: RecipeNutritionFacts,
    val imageUrl: String? = null,
    var isSaved: Boolean = false
)

data class RecipeNutritionFacts(
    val calories: String,
    val protein: String,
    val carbs: String = "",
    val fat: String = ""
)

// ---------- Recipe List Screen ----------
@Composable
fun RecipeListScreen(
    ingredients: List<String>,
    onBack: () -> Unit,
    onRecipeClick: (RecipeItem) -> Unit = {}
) {
    var recipes by remember { mutableStateOf<List<RecipeItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // state to hold selected recipe for dialog/detail view
    var selectedRecipe by remember { mutableStateOf<RecipeItem?>(null) }

    // Simulate AI recipe generation (or API call)
    LaunchedEffect(ingredients) {
        isLoading = true
        delay(800) // keep it short for dev
        recipes = generateSampleRecipes(ingredients)
        isLoading = false
    }

    // Animated background decorative effect (kept minimal)
    val infiniteTransition = rememberInfiniteTransition()
    val animatedOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(20000))
    )

    Surface(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text(text = "Found ${recipes.size} recipes", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                }
                // removed explicit colors param for compatibility with older/newer material3 versions
            )

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                return@Column
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(recipes, key = { it.id }) { recipe ->
                    RecipeItemCard(
                        recipe = recipe,
                        onClick = {
                            // open dialog / detail view
                            selectedRecipe = recipe
                            onRecipeClick(recipe) // keep existing callback if used elsewhere
                        },
                        onSaveToggle = {
                            recipes = recipes.map {
                                if (it.id == recipe.id) it.copy(isSaved = !it.isSaved) else it
                            }
                        }
                    )
                }
            }
        }

        // Dialog / Detail view for selected recipe
        selectedRecipe?.let { recipe ->
            AlertDialog(
                onDismissRequest = { selectedRecipe = null },
                title = {
                    Text(text = recipe.name, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // short description
                        Text(text = recipe.desc, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(10.dp))

                        // Ingredients
                        Text(text = "Ingredients", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(6.dp))
                        recipe.ingredients.forEach { ing ->
                            Text(text = "• $ing", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 2.dp))
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Instructions / Steps
                        Text(text = "Instructions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(6.dp))
                        recipe.steps.forEachIndexed { idx, step ->
                            Text(text = "${idx + 1}. $step", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 4.dp))
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        // Nutrition summary
                        Text(
                            text = "Nutrition: ${recipe.nutrition.calories} • Protein: ${recipe.nutrition.protein}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = { selectedRecipe = null }) {
                        Text("Close")
                    }
                }
            )
        }
    }
}

// ---------- Recipe Item Card ----------
@Composable
fun RecipeItemCard(
    recipe: RecipeItem,
    onClick: () -> Unit,
    onSaveToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1220))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = recipe.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = recipe.desc, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis, color = Color(0xFFB6C2D0))
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        // cook time chip
                        AssistChip(
                            onClick = {},
                            label = { Text(recipe.cookTime) }
                        )
                        AssistChip(
                            onClick = {},
                            label = { Text(recipe.difficulty) }
                        )
                        AssistChip(
                            onClick = {},
                            label = { Text(recipe.nutrition.calories) }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Uses ${recipe.ingredients.size} ingredients", style = MaterialTheme.typography.bodySmall, color = Color(0xFF7ED957))
                }

                IconButton(onClick = onSaveToggle) {
                    if (recipe.isSaved) {
                        Icon(imageVector = Icons.Filled.Favorite, contentDescription = "Saved", tint = Color.Red)
                    } else {
                        Icon(imageVector = Icons.Filled.FavoriteBorder, contentDescription = "Save")
                    }
                }
            }
        }
    }
}

// ---------- Sample recipe generator (keeps existing demo behavior) ----------
fun generateSampleRecipes(ingredients: List<String>): List<RecipeItem> {
    // Simple sample generator that uses provided ingredients to build a few recipes.
    val joined = if (ingredients.isEmpty()) "basic" else ingredients.joinToString(" ")
    val base1 = RecipeItem(
        id = "r1",
        name = "Quick $joined Stir-Fry",
        desc = "A fast and easy meal using your ingredients",
        cookTime = "15 min",
        difficulty = "Easy",
        ingredients = ingredients.take(6),
        steps = listOf(
            "Prepare and chop all ingredients",
            "Heat oil in a pan and add protein",
            "Add vegetables and cook until tender-crisp",
            "Add sauce and toss well",
            "Serve hot"
        ),
        nutrition = RecipeNutritionFacts(calories = "250 kcal", protein = "18g"),
        isSaved = false
    )

    val base2 = RecipeItem(
        id = "r2",
        name = "$joined Pasta Delight",
        desc = "Simple pasta dish with great flavor",
        cookTime = "25 min",
        difficulty = "Medium",
        ingredients = ingredients + listOf("pasta", "olive oil"),
        steps = listOf(
            "Boil pasta until al dente",
            "Sauté garlic and vegetables",
            "Add cooked pasta and toss with sauce",
            "Serve with grated cheese"
        ),
        nutrition = RecipeNutritionFacts(calories = "420 kcal", protein = "14g"),
        isSaved = false
    )

    val base3 = RecipeItem(
        id = "r3",
        name = "Fresh $joined Salad",
        desc = "A refreshing light salad bowl",
        cookTime = "10 min",
        difficulty = "Easy",
        ingredients = ingredients + listOf("lettuce", "olive oil"),
        steps = listOf(
            "Chop vegetables and protein",
            "Toss all ingredients with dressing",
            "Serve chilled"
        ),
        nutrition = RecipeNutritionFacts(calories = "180 kcal", protein = "8g"),
        isSaved = false
    )

    val base4 = RecipeItem(
        id = "r4",
        name = "$joined Rice Bowl",
        desc = "Comforting rice bowl for any time",
        cookTime = "20 min",
        difficulty = "Easy",
        ingredients = ingredients + listOf("rice"),
        steps = listOf(
            "Cook rice",
            "Stir-fry vegetables and protein",
            "Assemble bowl and top with sauce"
        ),
        nutrition = RecipeNutritionFacts(calories = "360 kcal", protein = "20g"),
        isSaved = false
    )

    val base5 = RecipeItem(
        id = "r5",
        name = "$joined Wrap",
        desc = "Quick wrap to take on-the-go",
        cookTime = "12 min",
        difficulty = "Easy",
        ingredients = ingredients + listOf("tortilla"),
        steps = listOf(
            "Warm tortilla slightly",
            "Add fillings and roll up",
            "Slice and serve"
        ),
        nutrition = RecipeNutritionFacts(calories = "280 kcal", protein = "10g"),
        isSaved = false
    )

    return listOf(base1, base2, base3, base4, base5)
}
