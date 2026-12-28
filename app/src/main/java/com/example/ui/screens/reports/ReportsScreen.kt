package com.example.ui.screens.reports

import com.example.ui.theme.StrongFontFamily
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.components.FloatingNavContentBottomPadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import com.example.ui.components.motionBlurOnScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.platform.LocalContext
import com.example.util.MonthlyDotMatrixComposable
import com.example.ui.components.fluidLensedGlass
import com.example.ui.theme.InnerCornerShape
import com.example.ui.theme.OuterCornerRadius
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AppEmptyState
import com.example.ui.components.AppHeader
import com.example.ui.components.BentoHeroCard
import com.example.ui.components.CircularProgressGauge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassSegmentedControl
import com.example.ui.components.GlassSegmented
import com.example.ui.components.bounceClick
import com.example.ui.components.heroEntrance
import com.example.ui.components.isReducedMotionEnabled
import com.example.ui.components.staggeredEntrance
import com.example.ui.components.paperDotBackground
import com.example.ui.motion.AppleMotionSpecs
import com.example.ui.motion.AppleOdometerText
import com.example.ui.theme.AccentTerracotta
import com.example.ui.theme.OklchPurple
import com.example.ui.theme.OklchIndigo
import com.example.ui.theme.OklchEmerald
import com.example.ui.theme.CardBackground
import com.example.ui.theme.CardBorder
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PaperBackground
import com.example.ui.theme.PillBackgroundDark
import com.example.ui.theme.PillTextDark
import com.example.ui.theme.PrimaryAccentLime
import com.example.ui.theme.PrimaryDarkCanvas
import com.example.ui.theme.ProgressBarFilled
import com.example.ui.theme.ProgressBarTrack
import com.example.ui.viewmodel.ReportPeriod
import com.example.ui.viewmodel.ReportStats
import com.example.ui.viewmodel.ReportsViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun ReportsScreen(
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onNavigateToAddTask: (() -> Unit)? = null
) {
    val viewModel: ReportsViewModel = viewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val reduceMotion = remember { isReducedMotionEnabled(context) }
    val listState = rememberLazyListState()

    Box(modifier = modifier.fillMaxSize().paperDotBackground()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = FloatingNavContentBottomPadding + 56.dp)
        ) {
            // Header
            item {
                AppHeader(
                    title = "Insights",
                    onBack = onBack
                )
                Spacer(Modifier.height(10.dp))
            }

            // Period selector - Canonical Liquid Glass Segmented
            item {
                GlassSegmented(
                    options = listOf("Weekly", "Monthly"),
                    value = if (state.period == ReportPeriod.WEEKLY) 0 else 1,
                    onChange = {
                        viewModel.setPeriod(if (it == 0) ReportPeriod.WEEKLY else ReportPeriod.MONTHLY)
                    },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                )
            }

            // Navigation row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassButton(
                        onClick = { viewModel.navigatePrevious() },
                        contentDescription = "Previous period",
                        size = 38.dp
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = InkPrimary, modifier = Modifier.size(18.dp))
                    }

                    Text(
                        text = state.stats.periodLabel.ifEmpty { "Loading…" },
                        style = TextStyle(fontFamily = StrongFontFamily, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary),
                        textAlign = TextAlign.Center
                    )

                    val canGoNext = (state.period == ReportPeriod.WEEKLY && state.weekOffset < 0) ||
                            (state.period == ReportPeriod.MONTHLY && state.monthOffset < 0)
                    GlassButton(
                        onClick = { if (canGoNext) viewModel.navigateNext() },
                        contentDescription = "Next period",
                        size = 38.dp,
                        enabled = canGoNext
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null,
                            tint = if (canGoNext) InkPrimary else InkMuted,
                            modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Stats cards
            item {
                if (!state.stats.hasEnoughData) {
                    EmptyStatsCard()
                } else {
                    StatsSection(stats = state.stats)
                }
            }

            // Deterministic Activity Dot Matrix Section
            item {
                Spacer(Modifier.height(16.dp))
                val currentMonth = remember(state.monthOffset) {
                    java.time.YearMonth.now().plusMonths(state.monthOffset.toLong())
                }
                val isDark = com.example.ui.theme.LocalAppColors.current.isDark

                MonthlyDotMatrixComposable(
                    yearMonth = currentMonth,
                    activityMap = state.monthlyActivity
                )

                Spacer(Modifier.height(12.dp))

                // Actions: Save to Downloads & Share
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Save Report Button
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .fluidLensedGlass(shape = InnerCornerShape, elevation = 2.dp)
                            .bounceClick {
                                viewModel.downloadMonthlyReport(context, isDark)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FileDownload,
                                contentDescription = null,
                                tint = InkPrimary,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = "Save Report",
                                style = TextStyle(
                                    fontFamily = StrongFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InkPrimary
                                )
                            )
                        }
                    }

                    // Share Report Button (Liquid Glass)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .fluidLensedGlass(
                                shape = InnerCornerShape,
                                elevation = 3.dp,
                                borderWidth = 0.85.dp,
                                isElevated = true,
                                isInteractive = true,
                                onClick = {
                                    viewModel.shareMonthlyReport(context, isDark)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                tint = if (isDark) PrimaryAccentLime else InkPrimary,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = "Share",
                                style = TextStyle(
                                    fontFamily = StrongFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) PrimaryAccentLime else InkPrimary
                                )
                            )
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun StatsSection(stats: ReportStats) {
    val overallScore = remember(stats) {
        val taskRate = if (stats.tasksTotal > 0) stats.taskCompletionRate else 1f
        val habitRate = if (stats.habitsTotal > 0) stats.habitCompletionRate else 1f
        ((taskRate * 0.5f + habitRate * 0.5f) * 100).roundToInt().coerceIn(0, 100)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Executive Score Bento Card
        BentoHeroCard(
            modifier = Modifier.fillMaxWidth().heroEntrance(delayMs = 40),
            accentColor = OklchPurple,
            cornerRadius = 18.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressGauge(
                    progress = overallScore / 100f,
                    modifier = Modifier.size(68.dp),
                    strokeWidth = 7.dp,
                    primaryColor = OklchPurple,
                    secondaryColor = OklchIndigo
                )

                Spacer(Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "EXECUTIVE SCORE",
                        style = TextStyle(
                            fontFamily = StrongFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = OklchPurple
                        )
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = when {
                            overallScore >= 80 -> "Optimal Momentum"
                            overallScore >= 50 -> "Steady Progress"
                            else -> "Building Cadence"
                        },
                        style = TextStyle(
                            fontFamily = StrongFontFamily,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${stats.tasksCompleted} Tasks • ${stats.habitsCompleted} Habits Met",
                        style = TextStyle(fontSize = 12.sp, color = InkSecondary)
                    )
                }
            }
        }

        Text("DETAILED METRICS", style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = InkSecondary))

        // Tasks card
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth().staggeredEntrance(index = 0),
            cornerRadius = 16.dp,
            borderWidth = 0.75.dp
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                if (stats.tasksTotal > 0) {
                    StatRow("Tasks Completed", "${stats.tasksCompleted} / ${stats.tasksTotal}", stats.taskCompletionRate)
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Tasks Scheduled", style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary))
                        Text("No tasks scheduled", style = TextStyle(fontSize = 13.sp, color = InkMuted))
                    }
                }
                if (stats.tasksOverdue > 0) {
                    Spacer(Modifier.height(8.dp))
                    Text("${stats.tasksOverdue} overdue", style = TextStyle(fontSize = 13.sp, color = com.example.ui.theme.AccentRed))
                }
            }
        }

        // Habits card
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth().staggeredEntrance(index = 1),
            cornerRadius = 16.dp,
            borderWidth = 0.75.dp
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                StatRow("Habit Targets Met", "${stats.habitsCompleted} / ${stats.habitsTotal} days", stats.habitCompletionRate)
                if (stats.sessionsTotal > stats.habitsTotal) {
                    Spacer(Modifier.height(8.dp))
                    StatRow("Habit Sessions Logged", "${stats.sessionsCompleted} / ${stats.sessionsTotal} sessions", stats.sessionCompletionRate)
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Longest streak:",
                        style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = AccentTerracotta)
                    )
                    AppleOdometerText(
                        value = stats.longestStreak,
                        suffix = " days",
                        style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AccentTerracotta)
                    )
                }
            }
        }

        // Smooth DesignBookmark StatCard completion trajectory area chart
        if (stats.dailyTaskCompletion.size >= 2) {
            AnimatedCompletionTrendCard(
                points = stats.dailyTaskCompletion,
                accentColor = OklchPurple
            )
        }

        // Category distribution
        if (stats.categoryDistribution.isNotEmpty()) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth().staggeredEntrance(index = 2),
                cornerRadius = 16.dp,
                borderWidth = 0.75.dp
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("Category Distribution", style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary))
                    Spacer(Modifier.height(10.dp))
                    val total = stats.categoryDistribution.values.sum().toFloat()
                    stats.categoryDistribution.entries.sortedByDescending { it.value }.take(5).forEach { (cat, count) ->
                        val pct = (count / total * 100).roundToInt()
                        val pctFloat by animateFloatAsState(targetValue = count / total, animationSpec = tween(600), label = "cat_$cat")
                        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(cat, style = TextStyle(fontSize = 13.sp, color = InkPrimary), modifier = Modifier.width(90.dp))
                            LinearProgressIndicator(
                                progress = { pctFloat },
                                modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(3.dp)),
                                color = ProgressBarFilled,
                                trackColor = ProgressBarTrack
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("$pct%", style = TextStyle(fontSize = 12.sp, color = InkSecondary), modifier = Modifier.width(32.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String, rate: Float) {
    Text(label, style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary))
    Spacer(Modifier.height(4.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        val animatedRate by animateFloatAsState(targetValue = rate, animationSpec = tween(700), label = "rate_$label")
        LinearProgressIndicator(
            progress = { animatedRate },
            modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)),
            color = ProgressBarFilled,
            trackColor = ProgressBarTrack
        )
        Spacer(Modifier.width(12.dp))
        Text(value, style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InkPrimary))
    }
    Spacer(Modifier.height(2.dp))
    Text("${(rate * 100).roundToInt()}% completion",
        style = TextStyle(fontSize = 12.sp, color = InkSecondary))
}

@Composable
private fun AnimatedCompletionTrendCard(
    points: List<Pair<String, Float>>,
    accentColor: Color
) {
    val context = LocalContext.current
    val reduceMotion = remember { isReducedMotionEnabled(context) }
    val normalized = remember(points) { points.map { it.second.coerceIn(0f, 1f) } }
    val animPoints = remember(normalized.size) { List(normalized.size) { Animatable(0f) } }

    LaunchedEffect(normalized, reduceMotion) {
        normalized.forEachIndexed { idx, target ->
            if (reduceMotion) {
                animPoints[idx].snapTo(target)
            } else {
                launch {
                    delay(idx * 28L)
                    animPoints[idx].animateTo(target, AppleMotionSpecs.ChartPoint)
                }
            }
        }
    }

    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth().staggeredEntrance(index = 2),
        cornerRadius = 16.dp,
        borderWidth = 0.75.dp
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Completion Trajectory",
                    style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary)
                )
                AppleOdometerText(
                    value = ((normalized.lastOrNull() ?: 0f) * 100f).roundToInt().coerceIn(0, 100),
                    suffix = "% latest",
                    style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = accentColor)
                )
            }
            Spacer(Modifier.height(12.dp))

            Canvas(modifier = Modifier.fillMaxWidth().height(92.dp)) {
                val count = animPoints.size
                if (count < 2) return@Canvas
                val w = size.width
                val h = size.height
                val coords = List(count) { i ->
                    val x = 6.dp.toPx() + (i.toFloat() / (count - 1).toFloat()) * (w - 12.dp.toPx())
                    val y = 8.dp.toPx() + (1f - animPoints[i].value.coerceIn(0f, 1.05f)) * (h - 16.dp.toPx())
                    Offset(x, y)
                }

                val strokePath = Path().apply {
                    moveTo(coords[0].x, coords[0].y)
                    for (i in 0 until count - 1) {
                        val p0 = coords[(i - 1).coerceAtLeast(0)]
                        val p1 = coords[i]
                        val p2 = coords[i + 1]
                        val p3 = coords[(i + 2).coerceAtMost(count - 1)]
                        cubicTo(
                            p1.x + (p2.x - p0.x) / 6f,
                            p1.y + (p2.y - p0.y) / 6f,
                            p2.x - (p3.x - p1.x) / 6f,
                            p2.y - (p3.y - p1.y) / 6f,
                            p2.x,
                            p2.y
                        )
                    }
                }

                val areaPath = Path().apply {
                    addPath(strokePath)
                    lineTo(coords.last().x, h)
                    lineTo(coords.first().x, h)
                    close()
                }

                drawPath(
                    path = areaPath,
                    brush = Brush.verticalGradient(
                        listOf(accentColor.copy(alpha = 0.28f), accentColor.copy(alpha = 0.02f))
                    )
                )
                drawPath(
                    path = strokePath,
                    color = accentColor,
                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                )
                val end = coords.last()
                drawCircle(color = accentColor.copy(alpha = 0.24f), radius = 8.dp.toPx(), center = end)
                drawCircle(color = accentColor, radius = 4.dp.toPx(), center = end)
            }
        }
    }
}

@Composable
private fun EmptyStatsCard() {
    AppEmptyState(
        icon = Icons.AutoMirrored.Filled.ShowChart,
        title = "No data yet",
        subtitle = "Complete tasks or habits to generate insights"
    )
}
