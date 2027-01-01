package com.frostcore.fantemp.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WindPower
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostcore.fantemp.data.TempSampleEntity
import com.frostcore.fantemp.data.UserSettings
import com.frostcore.fantemp.domain.BadgeDef
import com.frostcore.fantemp.domain.EngagementEngine
import com.frostcore.fantemp.domain.MazeNode
import com.frostcore.fantemp.domain.ReportShareHelper
import com.frostcore.fantemp.ui.DashboardUiState
import com.frostcore.fantemp.ui.animations.AnimatedNeonProgressBar
import com.frostcore.fantemp.ui.components.DashboardGlowCard
import com.frostcore.fantemp.ui.components.FanLevelLogo
import com.frostcore.fantemp.ui.components.MockupPillButton
import com.frostcore.fantemp.ui.components.NeonRingGauge
import com.frostcore.fantemp.ui.theme.LocalFanTempPalette
import com.frostcore.fantemp.ui.theme.LocalReduceMotion
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Reports & Neon Circuit-Board Maze Journey Screen:
 * - Tab 0: Winding Neon Circuit-Board Maze with animated energy-flow pulses, "?" mystery side branches, and 4 Chapter theme unlocks
 * - Tab 1: XP, Levels, Streak & Interactive 3D-Flip Badges Grid
 * - Tab 2: Weekly Heat Report (Peak, Average, Hottest Time, Health Score vs yesterday + Share PNG)
 */
@Composable
fun JourneyScreen(
    uiState: DashboardUiState,
    settings: UserSettings,
    samples7d: List<TempSampleEntity>,
    onOpenRoute: (String) -> Unit,
    onApplyTheme: (String) -> Unit,
    onUnlockMysteryNode: (String, String?) -> Unit = { _, _ -> },
    onScrollChanged: (Float) -> Unit = {}
) {
    val scrollState = rememberScrollState()
    LaunchedEffect(scrollState.value) { onScrollChanged(scrollState.value.toFloat()) }

    var activeTab by remember { mutableIntStateOf(0) }
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header with XP Level Ring
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FanLevelLogo(
                level = settings.level,
                levelProgress = settings.levelProgress,
                size = 54.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Neon Maze & Reports",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Level ${settings.level} · ${settings.xp} XP · ${settings.xpToNextLevel} XP to next level",
                    color = Color(0xFF9AB0DF),
                    fontSize = 11.sp
                )
                Spacer(Modifier.height(4.dp))
                AnimatedNeonProgressBar(
                    progress = settings.levelProgress,
                    accentStart = Color(0xFF00E5FF),
                    accentEnd = Color(0xFFFF2EA6),
                    height = 7.dp
                )
            }
        }

        // Expressive segmented pill switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xAA0D1536))
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("Maze Journey", "Badges", "Weekly Report").forEachIndexed { idx, label ->
                val selected = activeTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .then(
                            if (selected) Modifier.background(Brush.horizontalGradient(listOf(Color(0xFF00AEFF), Color(0xFF9D3BFF))))
                            else Modifier
                        )
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            activeTab = idx
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (selected) Color.White else Color(0xFF9BB2E0),
                        fontSize = 11.5.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        when (activeTab) {
            0 -> NeonCircuitMazeContent(
                settings = settings,
                onOpenRoute = onOpenRoute,
                onApplyTheme = onApplyTheme,
                onUnlockMysteryNode = onUnlockMysteryNode
            )
            1 -> BadgesAndXpContent(settings = settings)
            else -> WeeklyReportContent(
                uiState = uiState,
                settings = settings,
                samples7d = samples7d
            )
        }

        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun NeonCircuitMazeContent(
    settings: UserSettings,
    onOpenRoute: (String) -> Unit,
    onApplyTheme: (String) -> Unit,
    onUnlockMysteryNode: (String, String?) -> Unit = { _, _ -> }
) {
    val activity = androidx.compose.ui.platform.LocalContext.current as? android.app.Activity
    val reduceMotion = LocalReduceMotion.current
    val haptics = LocalHapticFeedback.current
    val infinite = rememberInfiniteTransition(label = "mazeEnergy")
    val energyPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "mazeFlow"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "nodePulse"
    )

    val nextNode = remember(settings) { EngagementEngine.nextStepNode(settings) }
    var selectedNode by remember { mutableStateOf(nextNode ?: EngagementEngine.mazeNodes.first()) }

    // Selected node action card at top
    val selDone = selectedNode.isCompleted(settings)
    DashboardGlowCard(
        modifier = Modifier.fillMaxWidth(),
        borderColors = listOf(Color(0xFF00E5FF), Color(0xFF9D4DFF), Color(0xFFFF2EA6)),
        innerGlowColor = if (selDone) Color(0xFF28F0B4) else Color(0xFF00E5FF),
        innerGlowAlpha = 0.22f,
        contentPadding = 12.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (selectedNode.isSideBranch && !selDone) "Mystery Side Branch (?)" else selectedNode.title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = if (selectedNode.isSideBranch && !selDone)
                        "Explore real actions in FanTemp to unlock this hidden badge (+${selectedNode.xpReward} XP)"
                    else "${selectedNode.subtitle} (+${selectedNode.xpReward} XP)",
                    color = Color(0xFFAEC5F2),
                    fontSize = 11.sp
                )
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (selDone) Brush.horizontalGradient(listOf(Color(0xFF1CC984), Color(0xFF00C2FF)))
                        else Brush.horizontalGradient(listOf(Color(0xFF00AEFF), Color(0xFFB52BFF)))
                    )
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (selectedNode.isSideBranch && !selDone && activity != null) {
                            com.frostcore.fantemp.ads.AdManager.showRewarded(activity, onEarned = {
                                onUnlockMysteryNode(selectedNode.id, selectedNode.badgeId)
                            })
                        } else {
                            onOpenRoute(selectedNode.actionRoute)
                        }
                    }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text(
                    text = if (selDone) "Done ✓" else if (selectedNode.isSideBranch) "Watch ad" else "Go →",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    // Chapters + Winding Circuit-Board Maze Path
    EngagementEngine.chapters.forEach { chapter ->
        val chapterUnlocked = EngagementEngine.isChapterUnlocked(chapter.number, settings)
        val chapterColor = Color(chapter.accentHex)
        val nodesInChapter = EngagementEngine.mazeNodes.filter { it.chapter == chapter.number }

        DashboardGlowCard(
            modifier = Modifier.fillMaxWidth(),
            borderColors = listOf(
                if (chapterUnlocked) chapterColor else Color(0x446677AA),
                if (chapterUnlocked) Color(0xFF9D4DFF) else Color(0x33445577)
            ),
            innerGlowColor = chapterColor,
            innerGlowAlpha = if (chapterUnlocked) 0.16f else 0.04f,
            contentPadding = 12.dp
        ) {
            // Chapter header + Theme Reward pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = chapter.title,
                        color = if (chapterUnlocked) Color.White else Color(0xFF8396BF),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (chapterUnlocked) "Reward unlocked: ${chapter.themeLabel}" else "Complete previous chapter to unlock ${chapter.themeLabel}",
                        color = if (chapterUnlocked) chapterColor else Color(0xFF6B7CA3),
                        fontSize = 10.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (chapterUnlocked) chapterColor.copy(alpha = 0.22f) else Color(0x33FFFFFF))
                        .border(0.9.dp, if (chapterUnlocked) chapterColor else Color(0x33FFFFFF), RoundedCornerShape(999.dp))
                        .clickable(enabled = chapterUnlocked) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onApplyTheme(chapter.themeId)
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (settings.backgroundStyle == chapter.themeId) "Active ✓" else if (chapterUnlocked) "Use Theme" else "Locked",
                        color = if (chapterUnlocked) Color.White else Color(0xFF7B8DB5),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Circuit-board winding maze lanes for this chapter's nodes
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height((nodesInChapter.size * 76).dp)
            ) {
                // Circuit traces + animated energy-flow pulse along completed paths
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val rowH = size.height / nodesInChapter.size
                    val pts = nodesInChapter.mapIndexed { idx, node ->
                        val fracX = when {
                            node.isSideBranch -> 0.80f
                            idx % 2 == 0 -> 0.22f
                            else -> 0.56f
                        }
                        Offset(size.width * fracX, rowH * idx + rowH / 2f)
                    }
                    for (i in 0 until pts.lastIndex) {
                        val a = pts[i]
                        val b = pts[i + 1]
                        val lit = nodesInChapter[i].isCompleted(settings)
                        val midY = (a.y + b.y) / 2f
                        val circuitPath = Path().apply {
                            moveTo(a.x, a.y)
                            lineTo(a.x, midY)
                            lineTo(b.x, midY)
                            lineTo(b.x, b.y)
                        }
                        // Base circuit trace
                        drawPath(
                            path = circuitPath,
                            color = if (lit) chapterColor.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.14f),
                            style = Stroke(width = if (lit) 3.dp.toPx() else 2.dp.toPx(), cap = StrokeCap.Round)
                        )
                        // Glowing energy-flow pulse packet moving along lit circuit
                        if (lit && !reduceMotion) {
                            val t = (energyPhase + i * 0.25f) % 1f
                            val px = when {
                                t < 0.33f -> a.x
                                t < 0.66f -> a.x + (b.x - a.x) * ((t - 0.33f) / 0.33f)
                                else -> b.x
                            }
                            val py = when {
                                t < 0.33f -> a.y + (midY - a.y) * (t / 0.33f)
                                t < 0.66f -> midY
                                else -> midY + (b.y - midY) * ((t - 0.66f) / 0.34f)
                            }
                            drawCircle(chapterColor.copy(alpha = 0.42f), 8.dp.toPx(), Offset(px, py))
                            drawCircle(Color.White, 3.dp.toPx(), Offset(px, py))
                        }
                    }
                }

                // Interactive maze nodes overlaid on the circuit junctions
                Column(modifier = Modifier.fillMaxSize()) {
                    nodesInChapter.forEachIndexed { idx, node ->
                        val done = node.isCompleted(settings)
                        val isNext = nextNode?.id == node.id
                        val align = when {
                            node.isSideBranch -> Alignment.End
                            idx % 2 == 0 -> Alignment.Start
                            else -> Alignment.CenterHorizontally
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = when (align) {
                                Alignment.Start -> Alignment.CenterStart
                                Alignment.End -> Alignment.CenterEnd
                                else -> Alignment.Center
                            }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (selectedNode.id == node.id) Color(0x881A2B60) else Color.Transparent
                                    )
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedNode = node
                                    }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .graphicsLayer {
                                            val sc = if (isNext && !reduceMotion) pulse else 1f
                                            scaleX = sc
                                            scaleY = sc
                                        }
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                done -> Brush.linearGradient(listOf(chapterColor, Color(0xFF28F0B4)))
                                                isNext -> Brush.linearGradient(listOf(Color(0xFF00AEFF), Color(0xFFFF2EA6)))
                                                else -> Brush.linearGradient(listOf(Color(0xFF192244), Color(0xFF0E142D)))
                                            }
                                        )
                                        .border(
                                            width = if (isNext || done) 2.dp else 1.2.dp,
                                            color = if (done) Color.White.copy(alpha = 0.7f) else if (isNext) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.22f),
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = when {
                                            done -> Icons.Rounded.Check
                                            node.isSideBranch -> Icons.Rounded.QuestionMark
                                            isNext -> Icons.Rounded.Route
                                            else -> Icons.Rounded.Lock
                                        },
                                        contentDescription = node.title,
                                        tint = if (done || isNext) Color.White else Color(0xFF7B90BE),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = if (node.isSideBranch && !done) "Mystery ?" else node.title,
                                        color = if (done || isNext) Color.White else Color(0xFF8FA6D4),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (done) "Completed · +${node.xpReward} XP" else if (isNext) "Next Step" else "+${node.xpReward} XP",
                                        color = if (done) Color(0xFF56FFD0) else if (isNext) Color(0xFF00E5FF) else Color(0xFF6B7CA3),
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BadgesAndXpContent(settings: UserSettings) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val badges = EngagementEngine.badges

    // Streak & XP summary
    DashboardGlowCard(
        modifier = Modifier.fillMaxWidth(),
        borderColors = listOf(Color(0xFFFF9838), Color(0xFFFF2EA6)),
        innerGlowColor = Color(0xFFFF9838),
        innerGlowAlpha = 0.20f,
        contentPadding = 12.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.LocalFireDepartment, null, tint = Color(0xFFFF9838), modifier = Modifier.size(28.dp))
                Column {
                    Text("${settings.streakCount}-Day Heat Check Streak", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Milestones celebrate at 3, 7, 14 & 30 days", color = Color(0xFFAEC5F2), fontSize = 10.sp)
                }
            }
            Text(
                text = "${settings.unlockedBadges.size}/${badges.size}",
                color = Color(0xFF56FFD0),
                fontSize = 16.sp,
                fontWeight = FontWeight.Black
            )
        }
    }

    // 3-column Badges Grid with 3D Y-axis flip on tap!
    badges.chunked(3).forEach { rowBadges ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            rowBadges.forEach { badge ->
                val unlocked = badge.id in settings.unlockedBadges
                val flip = remember(badge.id) { Animatable(0f) }
                DashboardGlowCard(
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer { rotationY = flip.value },
                    borderColors = if (unlocked) listOf(Color(0xFF00E5FF), Color(0xFFFF2EA6)) else listOf(Color(0x33FFFFFF), Color(0x22FFFFFF)),
                    innerGlowColor = if (unlocked) Color(0xFF00E5FF) else Color(0xFF1A2244),
                    innerGlowAlpha = if (unlocked) 0.24f else 0.05f,
                    contentPadding = 10.dp,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        scope.launch {
                            flip.snapTo(0f)
                            flip.animateTo(360f, spring(dampingRatio = 0.55f, stiffness = 220f))
                        }
                    }
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(
                                    if (unlocked) Brush.linearGradient(listOf(Color(0xFF00E5FF), Color(0xFF9D4DFF), Color(0xFFFF2EA6)))
                                    else Brush.linearGradient(listOf(Color(0xFF182040), Color(0xFF101630)))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (!unlocked && badge.isSecret) Icons.Rounded.QuestionMark else badgeIcon(badge.iconKey),
                                contentDescription = badge.title,
                                tint = if (unlocked) Color.White else Color(0xFF6B7CA3),
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (!unlocked && badge.isSecret) "Secret ?" else badge.title,
                            color = if (unlocked) Color.White else Color(0xFF889BC4),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                        Text(
                            text = if (!unlocked && badge.isSecret) "Hidden maze branch" else badge.description,
                            color = Color(0xFF7B90BE),
                            fontSize = 8.5.sp,
                            lineHeight = 11.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyReportContent(
    uiState: DashboardUiState,
    settings: UserSettings,
    samples7d: List<TempSampleEntity>
) {
    val ctx = LocalContext.current
    val report = remember(samples7d) { EngagementEngine.computeWeeklyReport(samples7d) }
    val yesterdayDelta = settings.yesterdayHealthScore?.let { uiState.healthScore - it }

    DashboardGlowCard(
        modifier = Modifier.fillMaxWidth(),
        borderColors = listOf(Color(0xFF00E5FF), Color(0xFF28F0B4)),
        innerGlowColor = Color(0xFF28F0B4),
        innerGlowAlpha = 0.20f,
        contentPadding = 14.dp
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            NeonRingGauge(
                progress = uiState.healthScore / 100f,
                targetPercent = uiState.healthScore,
                subtitle = "Health",
                accentStart = Color(0xFF00E5FF),
                accentEnd = Color(0xFF28F0B4),
                size = 96.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text("Daily Health Score", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                Text(
                    text = when {
                        yesterdayDelta != null && yesterdayDelta > 0 -> "↑ +$yesterdayDelta better than yesterday"
                        yesterdayDelta != null && yesterdayDelta < 0 -> "↓ ${abs(yesterdayDelta)} lower than yesterday"
                        else -> "Computed from real battery temp, RAM & storage"
                    },
                    color = Color(0xFF56FFD0),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    DashboardGlowCard(
        modifier = Modifier.fillMaxWidth(),
        borderColors = listOf(Color(0xFF00E5FF), Color(0xFF9D4DFF), Color(0xFFFF2EA6)),
        innerGlowColor = Color(0xFF9D4DFF),
        innerGlowAlpha = 0.20f,
        contentPadding = 14.dp
    ) {
        Text("Weekly Heat Report (7 Days)", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
        Text("${report.sampleCount} real temperature readings logged", color = Color(0xFF9AB0DF), fontSize = 11.sp)
        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ReportMetricTile("Peak", EngagementEngine.formatCompactTemp(report.peakC, settings.useFahrenheit), Color(0xFFFF49B8), Modifier.weight(1f))
            ReportMetricTile("Average", EngagementEngine.formatCompactTemp(report.avgC, settings.useFahrenheit), Color(0xFF00E5FF), Modifier.weight(1f))
            ReportMetricTile("Hottest Time", report.hottestHourLabel, Color(0xFF28F0B4), Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        MockupPillButton(
            text = "Share Weekly Report Image",
            icon = Icons.Rounded.Share,
            showChevron = false,
            onClick = {
                ReportShareHelper.shareWeeklyReportImage(
                    context = ctx,
                    report = report,
                    healthScore = uiState.healthScore,
                    streakDays = settings.streakCount,
                    level = settings.level,
                    useFahrenheit = settings.useFahrenheit
                )
            },
            height = 42.dp,
            fontSize = 12.5.sp
        )
    }
}

@Composable
private fun ReportMetricTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0x88101C42))
            .border(0.8.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = Color(0xFF9AB0DF), fontSize = 10.sp)
        Spacer(Modifier.height(3.dp))
        Text(value, color = accent, fontSize = 13.5.sp, fontWeight = FontWeight.Black, maxLines = 1)
    }
}

private fun badgeIcon(key: String): ImageVector = when (key) {
    "thermometer" -> Icons.Rounded.Thermostat
    "flame" -> Icons.Rounded.LocalFireDepartment
    "trophy" -> Icons.Rounded.EmojiEvents
    "ice" -> Icons.Rounded.AcUnit
    "moon" -> Icons.Rounded.DarkMode
    "gamepad" -> Icons.Rounded.SportsEsports
    "chart" -> Icons.Rounded.ShowChart
    "cpu" -> Icons.Rounded.Memory
    "fan" -> Icons.Rounded.WindPower
    else -> Icons.Rounded.EmojiEvents
}
