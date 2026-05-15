package com.sahyadri.samrakshane.ui.education

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sahyadri.samrakshane.ui.theme.*

// ─── Data ─────────────────────────────────────────────────────────────────────

data class EcoCategory(
    val id: String,
    val emoji: String,
    val title: String,
    val color: Color,
    val articles: List<EcoArticle>
)

data class EcoArticle(
    val emoji: String,
    val title: String,
    val content: String
)

val ecoCategories = listOf(
    EcoCategory(
        id = "fire", emoji = "🔥", title = "Forest Fire Safety", color = Color(0xFFFF5722),
        articles = listOf(
            EcoArticle("⚠️", "Identifying a Forest Fire",
                "Look for unusual smoke columns, smell of burning wood, or orange glow in the distance. Early detection is critical. Report immediately by calling 1926."),
            EcoArticle("🚶", "Safe Evacuation Routes",
                "Always move perpendicular to the wind direction. Avoid valleys and saddles where fire moves fastest. Move uphill with caution as fire spreads faster uphill."),
            EcoArticle("📵", "What NOT to Do",
                "Never try to outrun a fire downhill. Do not ignore warning signs. Avoid dense smoke areas. Never return to a burned area without authority clearance."),
            EcoArticle("🌧️", "Prevention Tips",
                "Avoid lighting campfires during dry season. Never leave a fire unattended. Extinguish cigarettes completely. Report illegal burning activities immediately.")
        )
    ),
    EcoCategory(
        id = "landslide", emoji = "⛰️", title = "Landslide Awareness", color = Color(0xFF795548),
        articles = listOf(
            EcoArticle("🌧️", "Warning Signs",
                "Watch for sudden cracks in the ground, unusual sounds like rumbling, tilting of trees or utility poles, and rapid increase in water flow in streams."),
            EcoArticle("🏃", "During a Landslide",
                "Move away from the slide path immediately. Curl into a ball to protect your head if escape is impossible. Stay alert for additional slides after the initial event."),
            EcoArticle("🏠", "Safe Zones",
                "Stay away from steep slopes, river banks, and drainage channels during heavy rain. Move to higher, stable ground. Contact NDRF: 011-24363260."),
            EcoArticle("🌳", "Root Cause",
                "Deforestation is a leading cause of landslides. Tree roots bind soil. Report illegal tree cutting — you help prevent future landslides.")
        )
    ),
    EcoCategory(
        id = "wildlife", emoji = "🐘", title = "Wildlife Safety", color = Color(0xFFFF9800),
        articles = listOf(
            EcoArticle("👁️", "Encountering Wildlife",
                "Never approach wild animals. Maintain a minimum distance of 100 metres from elephants and large animals. Make noise while trekking to avoid surprise encounters."),
            EcoArticle("🐆", "Big Cat Encounters",
                "If you see a leopard or tiger, do not run. Stand tall, make yourself look bigger, back away slowly without turning your back on the animal."),
            EcoArticle("🐍", "Snake Safety",
                "Watch where you step, especially at night. Wear closed shoes on trails. If bitten, immobilise the affected limb and seek immediate medical help. Do not suck the wound."),
            EcoArticle("📵", "What Not To Do",
                "Never feed wild animals. Never block an animal's path. Do not use flash photography. Never take selfies with wild animals. Report poaching to Wildlife Crime Bureau: 1800-425-0510.")
        )
    ),
    EcoCategory(
        id = "trees", emoji = "🌳", title = "Forest Protection", color = Color(0xFF2E7D32),
        articles = listOf(
            EcoArticle("⚖️", "Legal Protection",
                "Cutting trees in forest areas without permission is a criminal offence under the Forest Conservation Act, 1980. Penalty includes imprisonment up to 15 years."),
            EcoArticle("🌿", "Biodiversity Importance",
                "The Western Ghats harbour over 5,000 species of flowering plants, 139 mammal species, and 508 bird species. Every tree is home to hundreds of species."),
            EcoArticle("📸", "How to Report",
                "Document the location with GPS, photograph the stumps and equipment. Note the number of trees and approximate size. Report to Forest Department immediately."),
            EcoArticle("🌱", "Restoration",
                "Support local reforestation drives. Plant native species. Participate in community forest protection groups. One tree planted can offset 22 kg of CO₂ annually.")
        )
    ),
    EcoCategory(
        id = "general", emoji = "🌍", title = "Eco-Sensitive Zones", color = Color(0xFF0288D1),
        articles = listOf(
            EcoArticle("📋", "What are ESZs?",
                "Eco-Sensitive Zones (ESZs) are buffer zones around National Parks and Wildlife Sanctuaries. They regulate activities to protect the core area from human pressure."),
            EcoArticle("🚫", "Prohibited Activities",
                "Mining, quarrying, large-scale construction, commercial logging, and high-tension electric lines are banned in ESZs under the Environment Protection Act, 1986."),
            EcoArticle("✅", "Permitted Activities",
                "Small-scale agricultural activities, organic farming, rainwater harvesting, and non-invasive research are permitted with appropriate approvals."),
            EcoArticle("📞", "Key Contacts",
                "MoEFCC Helpline: 1800-11-8197\nForest Fire: 1926\nWildlife Crime Bureau: 1800-425-0510\nNDRF: 011-24363260\nNational Emergency: 112")
        )
    )
)

// ─── Screen ───────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcoEducationScreen(onNavigateBack: () -> Unit) {
    var selectedCategory by remember { mutableStateOf<EcoCategory?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (selectedCategory == null) "Eco Awareness" else selectedCategory!!.title
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (selectedCategory != null) selectedCategory = null
                        else onNavigateBack()
                    }) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MediumGreen,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        AnimatedContent(
            targetState = selectedCategory,
            transitionSpec = {
                slideInHorizontally { it } + fadeIn() togetherWith
                        slideOutHorizontally { -it } + fadeOut()
            },
            label = "edu_nav",
            modifier = Modifier.padding(padding)
        ) { category ->
            if (category == null) {
                CategoryListScreen(
                    categories = ecoCategories,
                    onCategoryClick = { selectedCategory = it }
                )
            } else {
                ArticleListScreen(category = category)
            }
        }
    }
}

@Composable
private fun CategoryListScreen(
    categories: List<EcoCategory>,
    onCategoryClick: (EcoCategory) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            // Hero Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(ForestGreen, MediumGreen))
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Text("🌿 Learn & Protect", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Eco-Awareness\nGuide",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 26.sp,
                            lineHeight = 32.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Knowledge that saves lives and protects the Western Ghats. Available offline.",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        item {
            Text(
                "Browse Topics",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        items(categories) { category ->
            CategoryCard(category = category, onClick = { onCategoryClick(category) })
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun CategoryCard(category: EcoCategory, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = category.color.copy(alpha = 0.08f)),
        border = BorderStroke(1.dp, category.color.copy(alpha = 0.3f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(category.color.copy(alpha = 0.15f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(category.emoji, fontSize = 28.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(category.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = category.color)
                Text(
                    "${category.articles.size} articles  •  Offline available",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Icon(Icons.Default.ChevronRight, null, tint = category.color)
        }
    }
}

@Composable
private fun ArticleListScreen(category: EcoCategory) {
    var expandedIndex by remember { mutableStateOf<Int?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Category header
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = category.color.copy(alpha = 0.1f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(category.emoji, fontSize = 40.sp)
                    Column {
                        Text(category.title, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = category.color)
                        Text(
                            "${category.articles.size} topics to explore",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }

        itemsIndexed(category.articles) { index, article ->
            ArticleCard(
                article = article,
                accentColor = category.color,
                isExpanded = expandedIndex == index,
                onToggle = { expandedIndex = if (expandedIndex == index) null else index }
            )
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun ArticleCard(
    article: EcoArticle,
    accentColor: Color,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 4.dp else 1.dp),
        border = if (isExpanded) BorderStroke(1.5.dp, accentColor.copy(alpha = 0.4f)) else null
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(article.emoji, fontSize = 24.sp)
                    Text(
                        article.title,
                        fontWeight = if (isExpanded) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = if (isExpanded) accentColor else MaterialTheme.colorScheme.onSurface
                    )
                }
                Icon(
                    if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    null,
                    tint = accentColor
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column {
                    Spacer(Modifier.height(12.dp))
                    Divider(color = accentColor.copy(alpha = 0.2f))
                    Spacer(Modifier.height(12.dp))
                    Text(
                        article.content,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}
