package com.musicverse.app.presentation.admin

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.musicverse.app.domain.repository.*

// ── Design Tokens (mirrored from Dashboard) ────────────────────────────────
private val BgDeep    = Color(0xFF121212)
private val BgCard    = Color(0xFF181818)
private val BgCard2   = Color(0xFF282828)
private val Green     = Color(0xFF1DB954)
private val GreenDim  = Color(0xFF1DB95420)
private val RedAcc    = Color(0xFFE53935)
private val RedDim    = Color(0xFFE5393515)
private val OrangeAcc = Color(0xFFFF9800)
private val BlueAcc   = Color(0xFF1976D2)
private val BlueDim   = Color(0xFF1976D215)
private val PurpleAcc = Color(0xFF7B1FA2)
private val TextPrim  = Color(0xFFFFFFFF)
private val TextSec   = Color(0xFFB3B3B3)
private val Divider   = Color(0xFF282828)

// ── Shared Composables ─────────────────────────────────────────────────────
@Composable
private fun ScreenHeader(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = TextPrim, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, lineHeight = 30.sp)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, color = TextSec, fontSize = 13.sp)
        }
        if (actionLabel != null && onAction != null) {
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Green),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(actionLabel, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun MetricCard(
    label: String, value: String, trend: String? = null,
    accentColor: Color = Green, icon: ImageVector? = null
) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BgCard)
    ) {
        Row(
            Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Box(
                    Modifier.size(44.dp).clip(CircleShape).background(accentColor.copy(alpha = 0.15f)),
                    Alignment.Center
                ) {
                    Icon(icon, null, tint = accentColor, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(14.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(label.uppercase(), color = TextSec, fontSize = 11.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(4.dp))
                Text(value, color = TextPrim, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp)
            }
            if (trend != null) {
                Text(trend, color = if (trend.startsWith("+")) Green else RedAcc, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text.uppercase(),
        color = TextSec,
        fontSize = 11.sp,
        letterSpacing = 1.5.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
    )
}

@Composable
private fun StatusBadge(label: String, color: Color) {
    Box(
        Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.18f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(label, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SCREEN 1 — Platform Overview
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun SystemOverviewScreen(
    stats: SystemStats,
    users: List<UserDto>,
    songs: List<AdminSongDto>,
    reports: List<ReportDto>
) {
    val pendingReports = reports.count { it.status == "pending" }
    val pendingSongs   = songs.count { (it.status ?: "pending") == "pending" }

    LazyColumn(
        Modifier.fillMaxSize().background(BgDeep),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            ScreenHeader(
                title = "Platform Overview",
                subtitle = "Real-time metrics and operational status"
            )
        }

        // ── Primary Metrics
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(Modifier.weight(1f)) {
                    MetricCard("Total Users", stats.totalUsers.toString(), "+${(stats.totalUsers * 0.12).toInt()}%", BlueAcc, Icons.Default.Group)
                }
                Box(Modifier.weight(1f)) {
                    MetricCard("Artists", stats.totalArtists.toString(), "+5%", OrangeAcc, Icons.Default.Mic)
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(Modifier.weight(1f)) {
                    MetricCard("Total Songs", stats.totalSongs.toString(), null, Green, Icons.Default.LibraryMusic)
                }
                Box(Modifier.weight(1f)) {
                    MetricCard("Reports", pendingReports.toString(), if (pendingReports > 0) "URGENT" else "Clear", if (pendingReports > 0) RedAcc else Green, Icons.Default.Flag)
                }
            }
        }

        // ── Content Moderation Status
        item { SectionTitle("Content Moderation Queue") }
        item {
            Card(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BgCard)
            ) {
                Column(Modifier.padding(18.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Pending Submissions", color = TextPrim, fontWeight = FontWeight.SemiBold)
                        StatusBadge(if (pendingSongs > 0) "IN QUEUE" else "CLEAR", if (pendingSongs > 0) OrangeAcc else Green)
                    }
                    Spacer(Modifier.height(12.dp))
                    if (pendingSongs == 0) {
                        Box(Modifier.fillMaxWidth().padding(vertical = 20.dp), Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.CheckCircle, null, tint = Green, modifier = Modifier.size(40.dp))
                                Spacer(Modifier.height(8.dp))
                                Text("Queue is Clear", color = TextPrim, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("All submissions processed.", color = TextSec, fontSize = 13.sp)
                            }
                        }
                    } else {
                        Text("$pendingSongs songs awaiting review", color = OrangeAcc, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // ── System Alerts
        item { SectionTitle("Recent System Alerts") }
        item {
            Card(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BgCard)
            ) {
                Column(Modifier.padding(18.dp)) {
                    if (reports.isEmpty()) {
                        Text("No active alerts.", color = TextSec, fontSize = 14.sp)
                    } else {
                        reports.take(3).forEach { report ->
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(if (report.status == "pending") RedAcc else TextSec))
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(report.reason.take(50), color = TextPrim, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(report.target_type + " — " + report.status, color = TextSec, fontSize = 12.sp)
                                }
                            }
                            if (report != reports.take(3).last()) HorizontalDivider(color = Divider, thickness = 0.5.dp)
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SCREEN 2 — User / Artist Management
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun UserManagementScreen(users: List<UserDto>) {
    var searchQuery by remember { mutableStateOf("") }
    val filtered = users.filter {
        searchQuery.isBlank() ||
        (it.display_name ?: "").contains(searchQuery, true) ||
        it.email.contains(searchQuery, true)
    }

    Column(Modifier.fillMaxSize().background(BgDeep)) {
        ScreenHeader(
            title = "User Management",
            subtitle = "System Oversight",
            actionLabel = "Export"
        ) {}

        // Stats row
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(Modifier.weight(1f), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = BgCard)) {
                Column(Modifier.padding(14.dp)) {
                    Text("TOTAL", color = TextSec, fontSize = 11.sp, letterSpacing = 1.sp)
                    Text(users.size.toString(), color = TextPrim, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                }
            }
            Card(Modifier.weight(1f), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = BgCard)) {
                Column(Modifier.padding(14.dp)) {
                    Text("BANNED", color = RedAcc, fontSize = 11.sp, letterSpacing = 1.sp)
                    Text(users.count { it.is_banned == true }.toString(), color = RedAcc, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                }
            }
            Card(Modifier.weight(1f), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = BgCard)) {
                Column(Modifier.padding(14.dp)) {
                    Text("ADMINS", color = PurpleAcc, fontSize = 11.sp, letterSpacing = 1.sp)
                    Text(users.count { it.role == "admin" }.toString(), color = PurpleAcc, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Search
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search by name or email…", color = TextSec) },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = TextSec) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = BgCard,
                unfocusedContainerColor = BgCard,
                focusedBorderColor = Green,
                unfocusedBorderColor = Divider,
                cursorColor = Green,
                focusedTextColor = TextPrim,
                unfocusedTextColor = TextPrim
            ),
            singleLine = true
        )

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = Divider)

        // Table header
        Row(
            Modifier.fillMaxWidth().background(BgCard2).padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
            Text("IDENTITY", color = TextSec, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, modifier = Modifier.weight(1f))
            Text("ROLE", color = TextSec, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, modifier = Modifier.width(80.dp))
        }

        LazyColumn {
            items(filtered) { user ->
                UserRow(user)
                HorizontalDivider(color = Divider, thickness = 0.5.dp)
            }
            if (filtered.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(40.dp), Alignment.Center) {
                        Text("No users found.", color = TextSec)
                    }
                }
            }
        }
    }
}

@Composable
private fun UserRow(user: UserDto) {
    val banned = user.is_banned == true
    Row(
        Modifier.fillMaxWidth().background(BgDeep).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar
        Box(
            Modifier.size(38.dp).clip(CircleShape).background(Divider),
            Alignment.Center
        ) {
            Text(
                (user.display_name ?: user.email).take(1).uppercase(),
                color = TextPrim,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                user.display_name ?: "Unknown",
                color = if (banned) TextSec else TextPrim,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Text(user.email, color = TextSec, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        val roleColor = when (user.role) {
            "admin"  -> PurpleAcc
            "artist" -> OrangeAcc
            else     -> BlueAcc
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusBadge((user.role ?: "user").uppercase(), roleColor)
            Spacer(Modifier.width(8.dp))
            if (banned) {
                Icon(Icons.Default.Block, null, tint = RedAcc, modifier = Modifier.size(18.dp))
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SCREEN 3 — Song Moderation
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun SongModerationScreen(songs: List<AdminSongDto>, onUpdateSongStatus: (String, String) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Pending", "Approved", "Rejected")
    val filtered = songs.filter {
        when (tab) {
            0 -> (it.status ?: "pending") == "pending"
            1 -> it.status == "approved"
            2 -> it.status == "rejected"
            else -> true
        }
    }

    Column(Modifier.fillMaxSize().background(BgDeep)) {
        ScreenHeader(title = "Content Moderation", subtitle = "Review and manage song submissions")

        // Tab row
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { i, label ->
                val selected = tab == i
                Box(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) GreenDim else BgCard)
                        .clickable { tab = i }
                        .padding(vertical = 10.dp),
                    Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (selected) Icon(Icons.Default.CheckCircle, null, tint = Green, modifier = Modifier.size(14.dp))
                        else Icon(Icons.Default.RadioButtonUnchecked, null, tint = TextSec, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(label, color = if (selected) Green else TextSec, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, fontSize = 13.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        if (filtered.isEmpty()) {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CheckCircle, null, tint = Green, modifier = Modifier.size(56.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Queue is clear", color = TextPrim, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text("All pending song submissions have been processed.", color = TextSec, fontSize = 14.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 40.dp))
                }
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered) { song ->
                    SongModerationCard(song, onUpdateSongStatus)
                }
            }
        }
    }
}

@Composable
private fun SongModerationCard(song: AdminSongDto, onUpdateSongStatus: (String, String) -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BgCard)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(46.dp).clip(RoundedCornerShape(10.dp)).background(BgCard2),
                Alignment.Center
            ) {
                Icon(Icons.Default.MusicNote, null, tint = Green, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(song.title, color = TextPrim, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Streams: ${song.stream_count ?: 0}", color = TextSec, fontSize = 12.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(RedDim).clickable { onUpdateSongStatus(song.id, "rejected") },
                    Alignment.Center
                ) { Icon(Icons.Default.Close, null, tint = RedAcc, modifier = Modifier.size(18.dp)) }
                Box(
                    Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(GreenDim).clickable { onUpdateSongStatus(song.id, "approved") },
                    Alignment.Center
                ) { Icon(Icons.Default.Check, null, tint = Green, modifier = Modifier.size(18.dp)) }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SCREEN 4 — Reports & Complaints
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun ReportsComplaintsScreen(reports: List<ReportDto>) {
    Column(Modifier.fillMaxSize().background(BgDeep)) {
        ScreenHeader(title = "Reports", subtitle = "${reports.size} total reports")

        if (reports.isEmpty()) {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Flag, null, tint = TextSec, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("No reports submitted.", color = TextSec)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(reports) { report ->
                    Card(
                        Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = BgCard)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                StatusBadge(report.target_type.uppercase(), OrangeAcc)
                                StatusBadge(report.status.uppercase(), if (report.status == "pending") RedAcc else if (report.status == "resolved") Green else TextSec)
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(report.reason, color = TextPrim, fontSize = 14.sp)
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = {}, border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp), shape = RoundedCornerShape(8.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSec)) { Text("Dismiss", fontSize = 12.sp) }
                                Button(onClick = {}, shape = RoundedCornerShape(8.dp), colors = ButtonDefaults.buttonColors(containerColor = Green), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)) { Text("Resolve", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SCREEN 5 — Revenue
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun RevenueManagementScreen(revenue: List<RevenueDto>) {
    val total = revenue.sumOf { it.amount_usd }
    Column(Modifier.fillMaxSize().background(BgDeep)) {
        ScreenHeader(title = "Revenue", subtitle = "Financial ledger & transactions")

        // Summary card
        Card(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = BgCard)
        ) {
            Box(Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(Green.copy(0.15f), PurpleAcc.copy(0.1f)))).padding(20.dp)) {
                Column {
                    Text("TOTAL REVENUE", color = TextSec, fontSize = 11.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("$${String.format("%.2f", total)}", color = TextPrim, fontWeight = FontWeight.ExtraBold, fontSize = 34.sp)
                    Text("${revenue.size} transactions", color = TextSec, fontSize = 12.sp)
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        if (revenue.isEmpty()) {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.AttachMoney, null, tint = TextSec, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("No transactions recorded yet.", color = TextSec)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(revenue) { rev ->
                    val srcColor = when (rev.source) {
                        "subscription" -> Green
                        "ads"          -> BlueAcc
                        "donations"    -> OrangeAcc
                        else           -> PurpleAcc
                    }
                    Card(
                        Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = BgCard)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(40.dp).clip(CircleShape).background(srcColor.copy(0.15f)), Alignment.Center) {
                                Icon(Icons.Default.AttachMoney, null, tint = srcColor, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(rev.source.replaceFirstChar { it.uppercase() }, color = TextPrim, fontWeight = FontWeight.SemiBold)
                                Text(rev.transaction_date, color = TextSec, fontSize = 12.sp)
                            }
                            Text("+$${rev.amount_usd}", color = Green, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SCREEN 6 — Analytics
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun AnalyticsScreen(analytics: List<AnalyticsDto>, users: List<UserDto>, songs: List<AdminSongDto>) {
    val totalStreams = analytics.sumOf { it.total_streams }
    val totalSignups = analytics.sumOf { it.new_signups }

    LazyColumn(
        Modifier.fillMaxSize().background(BgDeep),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item { ScreenHeader(title = "Analytics", subtitle = "Platform growth and streaming data") }

        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.weight(1f)) {
                    MetricCard("Total Streams", totalStreams.toString(), null, Green, Icons.Default.PlayArrow)
                }
                Box(Modifier.weight(1f)) {
                    MetricCard("New Sign-ups", totalSignups.toString(), null, BlueAcc, Icons.Default.PersonAdd)
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }

        if (analytics.isEmpty()) {
            item {
                Box(Modifier.fillMaxWidth().padding(40.dp), Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.BarChart, null, tint = TextSec, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("No analytics snapshots yet.", color = TextSec, textAlign = TextAlign.Center)
                        Text("Data will appear as the platform grows.", color = TextSec, fontSize = 12.sp, textAlign = TextAlign.Center)
                    }
                }
            }
        } else {
            item { SectionTitle("Daily Snapshots") }
            items(analytics) { stat ->
                Card(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = BgCard)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(stat.snapshot_date, color = Green, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(stat.active_users.toString(), color = TextPrim, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                                Text("Active Users", color = TextSec, fontSize = 11.sp)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(stat.new_signups.toString(), color = TextPrim, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                                Text("New Sign-ups", color = TextSec, fontSize = 11.sp)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(stat.total_streams.toString(), color = TextPrim, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                                Text("Streams", color = TextSec, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SCREEN 7 — System Settings
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun SystemSettingsScreen(settings: List<SystemSettingDto>) {
    Column(Modifier.fillMaxSize().background(BgDeep)) {
        ScreenHeader(title = "System Settings", subtitle = "Global application configuration")

        if (settings.isEmpty()) {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Settings, null, tint = TextSec, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("No configurations defined.", color = TextSec)
                    Spacer(Modifier.height(6.dp))
                    Text("Insert rows into the `system_settings` table in Supabase to configure your app.", color = TextSec, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 32.dp))
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(settings) { config ->
                    val isBool = config.setting_value == "true" || config.setting_value == "false"
                    Card(
                        Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = BgCard)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(config.setting_key.replace("_", " ").replaceFirstChar { it.uppercase() }, color = TextPrim, fontWeight = FontWeight.SemiBold)
                                if (!config.description.isNullOrBlank()) Text(config.description, color = TextSec, fontSize = 12.sp)
                            }
                            if (isBool) {
                                Switch(
                                    checked = config.setting_value == "true",
                                    onCheckedChange = {},
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Green, uncheckedTrackColor = BgCard2)
                                )
                            } else {
                                Text(config.setting_value, color = Green, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// PLACEHOLDER (Fallback)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun PlaceholderAdminScreen(title: String) {
    Box(Modifier.fillMaxSize().background(BgDeep), Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
            Icon(Icons.Default.Build, null, tint = Green, modifier = Modifier.size(56.dp))
            Spacer(Modifier.height(16.dp))
            Text(title, color = TextPrim, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text("Module is connected to the real database.\nAdditional UI coming soon.", color = TextSec, fontSize = 14.sp, textAlign = TextAlign.Center)
        }
    }
}
