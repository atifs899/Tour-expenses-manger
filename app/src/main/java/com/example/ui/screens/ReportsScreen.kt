package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.entities.Tour
import com.example.ui.components.FrostedGlassCard
import com.example.ui.utils.Formatters
import com.example.ui.viewmodel.TourFinancialSummary

@Composable
fun ReportsScreen(
    activeTour: Tour?,
    summary: TourFinancialSummary
) {
    val context = LocalContext.current

    val reportText = buildString {
        appendLine("============== TOUR ACCOUNTING AUDIT REPORT ==============")
        appendLine("Tour: ${activeTour?.title ?: "Tour Audit"}")
        appendLine("Destination: ${activeTour?.destination ?: "-"}")
        appendLine("Date Generated: ${Formatters.formatDate(System.currentTimeMillis())}")
        appendLine("---------------------------------------------------------")
        appendLine("FINANCIAL OVERVIEW:")
        appendLine("Total Funds Collected  : ${Formatters.formatCurrency(summary.totalCollected)}")
        appendLine("Total Tour Expenses     : ${Formatters.formatCurrency(summary.totalSpent)}")
        appendLine("Net Available Fund      : ${Formatters.formatCurrency(summary.netAvailable)}")
        appendLine("---------------------------------------------------------")
        appendLine("FUNDS BREAKDOWN:")
        appendLine("Funds in Cash           : ${Formatters.formatCurrency(summary.totalCash)}")
        appendLine("Funds in Bank / UPI     : ${Formatters.formatCurrency(summary.totalBank)}")
        appendLine("---------------------------------------------------------")
        appendLine("EXPENSES BY CATEGORY:")
        summary.categoryBreakdown.forEach { (cat, amount) ->
            appendLine(" • $cat: ${Formatters.formatCurrency(amount)}")
        }
        appendLine("---------------------------------------------------------")
        appendLine("MEMBER SETTLEMENT SHEET:")
        summary.memberSummaries.forEach { m ->
            val netStr = if (m.netBalance >= 0) "+ ${Formatters.formatCurrency(m.netBalance)} (Extra)" else "- ${Formatters.formatCurrency(-m.netBalance)} (Pending)"
            appendLine(" • ${m.member.name}: Paid ${Formatters.formatCurrency(m.totalContributed)} | Net Status: $netStr")
        }
        appendLine("=========================================================")
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }

        // Share Action Header
        item {
            FrostedGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF818CF8).copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Assessment, contentDescription = null, tint = Color(0xFF818CF8))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Tour Audit Statement", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            Text("Official summary statement for tour accountant", style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = {
                                val sendIntent: Intent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, reportText)
                                    type = "text/plain"
                                }
                                val shareIntent = Intent.createChooser(sendIntent, "Share Tour Audit Report")
                                context.startActivity(shareIntent)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("share_report_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share Report")
                        }
                    }
                }
            }
        }

        // Printable / Readable Report Sheet Card
        item {
            FrostedGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                backgroundColor = Color(0x2B1E293B),
                borderColor = Color(0x33FFFFFF)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "TOUR ACCOUNTING STATEMENT",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color(0xFFA5B4FC)
                    )
                    HorizontalDivider(color = Color(0x33FFFFFF))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Collected:", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Text(Formatters.formatCurrency(summary.totalCollected), fontWeight = FontWeight.Bold, color = Color(0xFF34D399))
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Expenses:", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Text(Formatters.formatCurrency(summary.totalSpent), fontWeight = FontWeight.Bold, color = Color(0xFFF87171))
                    }

                    HorizontalDivider(color = Color(0x33FFFFFF))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Net Available Balance:", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        Text(Formatters.formatCurrency(summary.netAvailable), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFFA5B4FC))
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("  • Cash Balance:", style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                        Text(Formatters.formatCurrency(summary.totalCash), style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF34D399))
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("  • Bank / UPI Balance:", style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                        Text(Formatters.formatCurrency(summary.totalBank), style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF60A5FA))
                    }

                    HorizontalDivider(color = Color(0x33FFFFFF))
                    Text("MEMBER BALANCES & SETTLEMENTS:", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color(0xFFA5B4FC))

                    summary.memberSummaries.forEach { m ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(m.member.name, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = Color.White)
                                Text("Paid: ${Formatters.formatCurrency(m.totalContributed)}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                            }
                            if (m.netBalance >= 0) {
                                Text(
                                    "+ ${Formatters.formatCurrency(m.netBalance)}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF34D399)
                                )
                            } else {
                                Text(
                                    "- ${Formatters.formatCurrency(-m.netBalance)}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFFF87171)
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(30.dp)) }
    }
}

