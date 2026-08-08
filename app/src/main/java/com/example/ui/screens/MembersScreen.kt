package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.FrostedGlassCard
import com.example.ui.utils.Formatters
import com.example.ui.viewmodel.MemberFinancialSummary

@Composable
fun MembersScreen(
    memberSummaries: List<MemberFinancialSummary>,
    onOpenAddMember: () -> Unit,
    onOpenAddContributionForMember: (Long) -> Unit,
    onDeleteMember: (com.example.data.entities.Member) -> Unit
) {
    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenAddMember,
                containerColor = Color(0xFF6366F1),
                contentColor = Color.White,
                modifier = Modifier.testTag("fab_add_member")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Member")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            // Members Header Summary Card
            item {
                FrostedGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    backgroundColor = Color(0x336366F1),
                    borderColor = Color(0x4DA78BFA)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("TOUR GROUP MEMBERS", style = MaterialTheme.typography.labelMedium, color = Color(0xFFA5B4FC))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "${memberSummaries.size} Active Members",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF818CF8).copy(alpha = 0.3f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Group, contentDescription = null, tint = Color(0xFFA5B4FC))
                        }
                    }
                }
            }

            // Members List
            if (memberSummaries.isEmpty()) {
                item {
                    FrostedGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 16.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("No tour members added", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text("Tap the + button to add tour members.", style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                        }
                    }
                }
            } else {
                items(memberSummaries) { summary ->
                    val member = summary.member
                    FrostedGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 20.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF818CF8).copy(alpha = 0.25f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF818CF8))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(member.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(member.role, style = MaterialTheme.typography.labelMedium, color = Color(0xFF818CF8))
                                            if (member.phone.isNotBlank()) {
                                                Text(" • ${member.phone}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                                            }
                                        }
                                    }
                                }

                                IconButton(onClick = { onDeleteMember(member) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Member", tint = Color(0xFFF87171).copy(alpha = 0.8f))
                                }
                            }

                            // Contribution & Share Breakdown
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0x1F2A3858), RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Paid to Accountant", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                                    Text(
                                        Formatters.formatCurrency(summary.totalContributed),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Net Status", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                                    if (summary.netBalance >= 0) {
                                        Text(
                                            "+ ${Formatters.formatCurrency(summary.netBalance)} (Extra)",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFF34D399)
                                        )
                                    } else {
                                        Text(
                                            "- ${Formatters.formatCurrency(-summary.netBalance)} (Owes)",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFFF87171)
                                        )
                                    }
                                }
                            }

                            OutlinedButton(
                                onClick = { onOpenAddContributionForMember(member.id) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("collect_from_member_button_${member.id}")
                            ) {
                                Text("+ Collect Funds from ${member.name.split(" ").first()}", color = Color.White)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(70.dp)) }
        }
    }
}

