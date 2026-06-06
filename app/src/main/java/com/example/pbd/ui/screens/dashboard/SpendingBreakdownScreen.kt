package com.example.pbd.ui.screens.dashboard

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.pbd.data.model.Transaction
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.*

// ── Colour Palette (matches TransactionHistoryScreen exactly) ─────────────────
private val SB_BackgroundDark    = Color(0xFF0F101C)
private val SB_CardDark          = Color(0xFF181B2B)
private val SB_CardDarker        = Color(0xFF111325)
private val SB_TabUnselected     = Color(0xFF212437)
private val SB_TabSelected       = Color(0xFF32364D)
private val SB_TextWhite         = Color(0xFFFFFFFF)
private val SB_TextSecondary     = Color(0xFF8C91A5)
private val SB_GradientPurple    = Color(0xFF7B61FF)
private val SB_GradientCyan      = Color(0xFF00B4D8)
private val SB_AccentOrange      = Color(0xFFFF9800)
private val SB_ExpenseRed        = Color(0xFFFF6B6B)
private val SB_DarkBorder        = Color(0xFF252840)

private val SB_CardGradient = Brush.linearGradient(
    colors = listOf(SB_GradientPurple, SB_GradientCyan)
)

@Composable
fun SpendingBreakdownScreen(
    navController: NavHostController,
    viewModel: SpendingBreakdownViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // 0 = Fixed, 1 = Variable
    var selectedTab by remember { mutableStateOf(0) }
    var expandedSubCatName by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SB_BackgroundDark)
    ) {
        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = SB_GradientPurple
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(48.dp))

                // ── Header (matches TransactionHistoryScreen style) ───────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(SB_CardDark)
                                .clickable { navController.popBackStack() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = SB_TextWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "Analytics",
                                color = SB_TextSecondary,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Spending Breakdown",
                                color = SB_TextWhite,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // ── Gradient Summary Card (matches TransactionHistoryScreen) ──
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(SB_CardGradient)
                        .padding(24.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PieChart,
                                contentDescription = "Breakdown",
                                tint = SB_TextWhite.copy(alpha = 0.9f),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Fixed vs Variable Summary",
                                color = SB_TextWhite.copy(alpha = 0.85f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "LKR %,.0f".format(uiState.totalExpenses),
                            color = SB_TextWhite,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // ── Split Progress Bar ────────────────────────────────
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        ) {
                            val fixedW = if (uiState.fixedTotal > 0) uiState.fixedTotal.toFloat() else 0.01f
                            val varW   = if (uiState.variableTotal > 0) uiState.variableTotal.toFloat() else 0.01f
                            Box(
                                modifier = Modifier
                                    .weight(fixedW)
                                    .fillMaxHeight()
                                    .background(SB_TextWhite.copy(alpha = 0.9f))
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Box(
                                modifier = Modifier
                                    .weight(varW)
                                    .fillMaxHeight()
                                    .background(SB_TextWhite.copy(alpha = 0.4f))
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // ── Fixed & Variable rows — CLICKABLE ─────────────────
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Fixed Expenses — tap to switch to Fixed tab
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selectedTab == 0)
                                            SB_TextWhite.copy(alpha = 0.2f)
                                        else
                                            SB_TextWhite.copy(alpha = 0.08f)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (selectedTab == 0)
                                            SB_TextWhite.copy(alpha = 0.5f)
                                        else
                                            Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        selectedTab = 0
                                        expandedSubCatName = null
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(SB_TextWhite)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Fixed (${uiState.fixedPercent}%)",
                                            color = SB_TextWhite.copy(alpha = 0.9f),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "LKR %,.0f".format(uiState.fixedTotal),
                                        color = SB_TextWhite,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // Variable Expenses — tap to switch to Variable tab
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selectedTab == 1)
                                            SB_TextWhite.copy(alpha = 0.2f)
                                        else
                                            SB_TextWhite.copy(alpha = 0.08f)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (selectedTab == 1)
                                            SB_TextWhite.copy(alpha = 0.5f)
                                        else
                                            Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        selectedTab = 1
                                        expandedSubCatName = null
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(SB_TextWhite.copy(alpha = 0.5f))
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Variable (${uiState.variablePercent}%)",
                                            color = SB_TextWhite.copy(alpha = 0.9f),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "LKR %,.0f".format(uiState.variableTotal),
                                        color = SB_TextWhite,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // ── Tab Pills (matches FilterTabs style in TransactionHistoryScreen) ──
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Fixed Expenses", "Variable Expenses").forEachIndexed { index, label ->
                        val isSelected = selectedTab == index
                        val bgColor by animateColorAsState(
                            targetValue = if (isSelected) SB_TabSelected else SB_TabUnselected,
                            label = "tabBg"
                        )
                        val textColor by animateColorAsState(
                            targetValue = if (isSelected) SB_TextWhite else SB_TextSecondary,
                            label = "tabText"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(bgColor)
                                .clickable {
                                    selectedTab = index
                                    expandedSubCatName = null
                                }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = textColor,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ── Category List ─────────────────────────────────────────────
                val currentSubcategories =
                    if (selectedTab == 0) uiState.fixedSubCategories
                    else uiState.variableSubCategories

                if (currentSubcategories.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = SB_TextSecondary,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No expenses recorded in this group",
                                color = SB_TextSecondary,
                                fontSize = 15.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 32.dp)
                    ) {
                        items(currentSubcategories) { breakdown ->
                            val isExpanded = expandedSubCatName == breakdown.subCategoryName
                            val (icon, accentColor) = sbGetCategoryMeta(breakdown.subCategoryName)

                            // ── Subcategory Card ─────────────────────────────
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(SB_CardDark)
                                    .border(
                                        width = 1.dp,
                                        color = if (isExpanded) accentColor.copy(alpha = 0.4f) else SB_DarkBorder,
                                        shape = RoundedCornerShape(18.dp)
                                    )
                            ) {
                                // Header row — always visible, always clickable
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            expandedSubCatName =
                                                if (isExpanded) null else breakdown.subCategoryName
                                        }
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(accentColor.copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = breakdown.subCategoryName,
                                                tint = accentColor,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(14.dp))
                                        Column {
                                            Text(
                                                text = breakdown.subCategoryName,
                                                color = SB_TextWhite,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "${breakdown.percentageOfGroup}% of group  •  ${breakdown.transactions.size} txns",
                                                color = SB_TextSecondary,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "LKR %,.0f".format(breakdown.totalAmount),
                                            color = SB_ExpenseRed,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Icon(
                                            imageVector = if (isExpanded)
                                                Icons.Default.KeyboardArrowUp
                                            else
                                                Icons.Default.KeyboardArrowDown,
                                            contentDescription = if (isExpanded) "Collapse" else "Expand",
                                            tint = SB_TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                // ── Progress bar inside card ──────────────────
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 16.dp)
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(SB_TextSecondary.copy(alpha = 0.15f))
                                ) {
                                    val fraction = (breakdown.percentageOfGroup / 100f).coerceIn(0f, 1f)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(fraction)
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(accentColor, accentColor.copy(alpha = 0.5f))
                                                )
                                            )
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // ── Expandable Transaction List ───────────────
                                AnimatedVisibility(
                                    visible = isExpanded,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(
                                            start = 16.dp, end = 16.dp, bottom = 12.dp
                                        )
                                    ) {
                                        HorizontalDivider(
                                            color = SB_DarkBorder,
                                            thickness = 0.8.dp
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))

                                        breakdown.transactions.forEach { tx ->
                                            SBTransactionItemRow(transaction = tx)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── Transaction Row ───────────────────────────────────────────────────────────

@Composable
private fun SBTransactionItemRow(transaction: Transaction) {
    val dateString = remember(transaction.timestamp) {
        SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()).format(Date(transaction.timestamp))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = transaction.note.ifEmpty { transaction.subCategory },
                color = SB_TextWhite,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = dateString,
                color = SB_TextSecondary,
                fontSize = 11.sp
            )
        }
        Text(
            text = "-LKR %,.0f".format(transaction.baseAmountLKR),
            color = SB_ExpenseRed,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// ── Category Meta Helper ──────────────────────────────────────────────────────

private fun sbGetCategoryMeta(subCategory: String): Pair<ImageVector, Color> {
    return when (subCategory.lowercase(Locale.getDefault())) {
        "shopping"      -> Icons.Default.ShoppingCart to Color(0xFF7B61FF)
        "transport"     -> Icons.Default.DirectionsCar to Color(0xFF00B4D8)
        "food"          -> Icons.Default.Restaurant to Color(0xFFFF9800)
        "entertainment" -> Icons.Default.SportsEsports to Color(0xFF4CAF50)
        "home"          -> Icons.Default.Home to Color(0xFFFFEB3B)
        "bills"         -> Icons.Default.Receipt to Color(0xFFE91E63)
        "coffee"        -> Icons.Default.LocalCafe to Color(0xFF8D6E63)
        "gifts"         -> Icons.Default.CardGiftcard to Color(0xFFAB47BC)
        "health"        -> Icons.Default.Favorite to Color(0xFF26A69A)
        "salary"        -> Icons.Default.Work to Color(0xFF4CAF50)
        "freelance"     -> Icons.Default.Computer to Color(0xFF00B4D8)
        "crypto"        -> Icons.Default.AccountBalanceWallet to Color(0xFFFF9800)
        "adsense"       -> Icons.Default.Language to Color(0xFF00B4D8)
        else            -> Icons.Default.MoreHoriz to Color(0xFF8C91A5)
    }
}
