package com.example.ethiospot.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.data.model.*
import com.example.ethiospot.data.pipeline.EthioSpotConnectors
import com.example.ethiospot.data.pipeline.EthiopiaHierarchyManager
import com.example.ethiospot.data.pipeline.ImportPipelineEngine
import com.example.ethiospot.data.repository.EthioSpotRepository
import com.example.ethiospot.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    pendingBusinesses: List<Business>,
    reports: List<ModerationReport>,
    claimRequests: List<BusinessClaimRequest>,
    importJobs: List<ImportJob>,
    importedRecords: List<ImportedRecord>,
    allBusinesses: List<Business>,
    onApprovePending: (String) -> Unit,
    onRejectPending: (String) -> Unit,
    onDismissReport: (String) -> Unit,
    onApproveClaim: (String) -> Unit,
    onRejectClaim: (String) -> Unit,
    onRequestAdditionalClaimInfo: (String, String) -> Unit = { _, _ -> },
    onApproveImportedRecord: (String) -> Unit,
    onRejectImportedRecord: (String) -> Unit,
    onMergeDuplicate: (String, String) -> Unit,
    onRunImportJob: (String) -> Unit,
    onNavigateImportsSummary: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Imports (${importJobs.size})", "Review Queue (${importedRecords.count { it.status == BusinessStatus.PENDING_REVIEW }})", "Claims (${claimRequests.count { it.status == ClaimStatus.PENDING }})", "Taxonomy")

    var selectedConnectorForImport by remember { mutableStateOf<String?>(null) }
    var selectedRecordForInspect by remember { mutableStateOf<ImportedRecord?>(null) }
    var showConnectorDialog by remember { mutableStateOf(false) }
    var claimForFeedbackDialog by remember { mutableStateOf<BusinessClaimRequest?>(null) }
    var claimFeedbackText by remember { mutableStateOf("") }
    var selectedClaimFilter by remember { mutableStateOf<ClaimStatus?>(null) }

    val filteredClaims = remember(claimRequests, selectedClaimFilter) {
        if (selectedClaimFilter == null) claimRequests else claimRequests.filter { it.status == selectedClaimFilter }
    }

    // Request Additional Info Dialog
    if (claimForFeedbackDialog != null) {
        val claim = claimForFeedbackDialog!!
        AlertDialog(
            onDismissRequest = { claimForFeedbackDialog = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.HelpOutline, contentDescription = null, tint = BrandGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Request Additional Verification", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Specify what document or proof is required from ${claim.claimantName} to approve ownership of ${claim.businessName}:", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = claimFeedbackText,
                        onValueChange = { claimFeedbackText = it },
                        label = { Text("Audit Requirement / Notes") },
                        placeholder = { Text("e.g. Please provide 2016 E.C. stamped business license renewal or corporate power of attorney.") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRequestAdditionalClaimInfo(claim.id, claimFeedbackText.ifBlank { "Please provide additional trade registration documents or audited TIN certificate." })
                        claimForFeedbackDialog = null
                        claimFeedbackText = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGold)
                ) {
                    Text("Send Request to Claimant")
                }
            },
            dismissButton = {
                TextButton(onClick = { claimForFeedbackDialog = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Run import dialog
    if (showConnectorDialog) {
        AlertDialog(
            onDismissRequest = { showConnectorDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CloudDownload, contentDescription = null, tint = BrandGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Safe Import Pipeline", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Select a compliant data connector with verified licensing and attribution according to EthioSpot Data Policy:",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    EthioSpotConnectors.availableConnectors.forEach { connector ->
                        val isGoogle = connector.connectorId == "google_places_assistant"
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selectedConnectorForImport == connector.connectorId) BrandGreenContainer else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            border = if (selectedConnectorForImport == connector.connectorId) androidx.compose.foundation.BorderStroke(1.5.dp, BrandGreen) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (!isGoogle) {
                                        selectedConnectorForImport = connector.connectorId
                                    }
                                }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(connector.sourceName, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = if (isGoogle) BrandGoldContainer else BrandGreenContainer
                                    ) {
                                        Text(
                                            if (isGoogle) "SEARCH ASSISTANT ONLY" else connector.legalLicense,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isGoogle) BrandGold else BrandGreenDark,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(connector.description, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 16.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text("Cost: ${connector.apiCost}", fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = BrandGreen)
                                    Text("Rate limit: ${connector.rateLimit}", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (isGoogle) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("⚠️ Policy: EthioSpot does NOT bulk copy Google Places to permanent database.", fontSize = 10.sp, color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedConnectorForImport?.let { connectorId ->
                            onRunImportJob(connectorId)
                        }
                        showConnectorDialog = false
                    },
                    enabled = selectedConnectorForImport != null,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                ) {
                    Text("Start Discovery & Pipeline")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConnectorDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Inspect Record Dialog
    selectedRecordForInspect?.let { record ->
        AlertDialog(
            onDismissRequest = { selectedRecordForInspect = null },
            title = {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(record.normalizedName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        ConfidenceBadge(record.confidenceScore)
                    }
                    Text("${record.category} · ${record.subCity ?: record.city}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Confidence Breakdown
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("CONFIDENCE SCORE BREAKDOWN (0-100)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BrandGreen, letterSpacing = 0.5.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            record.confidenceBreakdown.forEach { (factor, points) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(factor, fontSize = 12.sp)
                                    Text("+$points pts", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BrandGreen)
                                }
                            }
                        }
                    }

                    // Provenance & Source Metadata
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("PROVENANCE & LICENSING", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BrandGold, letterSpacing = 0.5.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Source: ${record.source.sourceName} (${record.source.sourceType.label})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("License: ${record.source.licenseOrUsageNote}", fontSize = 11.5.sp)
                            Text("Attribution: ${record.source.attribution}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Imported: ${record.source.importedAt}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    // Duplicate Alert if any
                    if (record.possibleDuplicateOfId != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("POSSIBLE DUPLICATE DETECTED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Matched with '${record.possibleDuplicateName}' (${((record.similarityScore ?: 0.0) * 100).toInt()}% match)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onErrorContainer)
                            }
                        }
                    }

                    // Contact & Coordinates
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Address: ${record.address}", fontSize = 12.5.sp)
                        Text("Phone: ${record.normalizedPhone ?: "None"}", fontSize = 12.5.sp)
                        Text("Coordinates: ${record.lat}, ${record.lng}", fontSize = 12.5.sp)
                        if (!record.website.isNullOrBlank()) Text("Website: ${record.website}", fontSize = 12.5.sp)
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (record.possibleDuplicateOfId != null) {
                        Button(
                            onClick = {
                                onMergeDuplicate(record.id, record.possibleDuplicateOfId)
                                selectedRecordForInspect = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGold)
                        ) {
                            Text("Merge", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = {
                            onApproveImportedRecord(record.id)
                            selectedRecordForInspect = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                    ) {
                        Text("Approve & Publish")
                    }
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        onRejectImportedRecord(record.id)
                        selectedRecordForInspect = null
                    }
                ) {
                    Text("Reject")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BrandGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                    }
                    Column {
                        Text("ADMINISTRATION", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandGreen, letterSpacing = 1.sp)
                        Text("Discovery & Imports", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = { showConnectorDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Import")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Navigation Tabs
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 0.dp,
                containerColor = Color.Transparent,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = BrandGreen
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == index) BrandGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        when (selectedTab) {
            // TAB 0: OVERVIEW
            0 -> {
                item {
                    // Platform KPIs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminKpiCard(title = "Live Businesses", value = "${allBusinesses.size}", change = "+3 verified", isPositive = true, icon = Icons.Filled.Store, modifier = Modifier.weight(1f))
                        AdminKpiCard(title = "Imported Staged", value = "${importedRecords.size}", change = "${importedRecords.count { it.status == BusinessStatus.PENDING_REVIEW }} review", isPositive = true, icon = Icons.Filled.CloudDownload, modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminKpiCard(title = "Owner Claims", value = "${claimRequests.size}", change = "${claimRequests.count { it.status == ClaimStatus.PENDING }} pending", isPositive = true, icon = Icons.Filled.VerifiedUser, modifier = Modifier.weight(1f))
                        AdminKpiCard(title = "User Reports", value = "${reports.size}", change = "Active", isPositive = false, icon = Icons.Filled.Flag, modifier = Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text("Direct Business Submissions", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (pendingBusinesses.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Box(modifier = Modifier.padding(20.dp), contentAlignment = Alignment.Center) {
                                Text("No pending direct submissions awaiting review 🎉", fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                } else {
                    items(pendingBusinesses) { biz ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(1.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = biz.imageRes),
                                    contentDescription = biz.name,
                                    modifier = Modifier.size(52.dp).clip(RoundedCornerShape(10.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(biz.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text("${biz.category} · ${biz.address}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Provenance: ${biz.source?.sourceName ?: "Owner"}", fontSize = 10.5.sp, color = BrandGreen)
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Button(
                                        onClick = { onApprovePending(biz.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Text("Approve", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = { onRejectPending(biz.id) },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Text("Reject", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Community Data Quality Reports", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (reports.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Box(modifier = Modifier.padding(20.dp), contentAlignment = Alignment.Center) {
                                Text("All user quality reports resolved!", fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                } else {
                    items(reports) { rep ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(1.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(rep.title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
                                    Text(rep.timeAgo, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Listing: ${rep.businessName}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(rep.details, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                Spacer(modifier = Modifier.height(10.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    Button(
                                        onClick = { onDismissReport(rep.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Text("Mark Resolved", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // TAB 1: IMPORTS HUB
            1 -> {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Import Jobs & Connectors", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Track discovery runs, rate limits, API cost, and source licensing.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Button(
                            onClick = onNavigateImportsSummary,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen.copy(alpha = 0.12f), contentColor = BrandGreen),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Filled.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Summary Table", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                items(importJobs) { job ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(1.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(job.sourceName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("Job #${job.id} · ${job.startedAt}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = when (job.status) {
                                        ImportJobStatus.COMPLETED -> BrandGreenContainer
                                        ImportJobStatus.RUNNING -> BrandGoldContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ) {
                                    Text(
                                        text = job.status.label.uppercase(),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (job.status == ImportJobStatus.COMPLETED) BrandGreenDark else BrandGold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Job Breakdown Table
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                MetricColumn("Found", "${job.totalDiscovered}")
                                MetricColumn("Accepted", "${job.acceptedCount}", BrandGreen)
                                MetricColumn("Duplicates", "${job.duplicatedCount}", BrandGold)
                                MetricColumn("Review Req.", "${job.needsReviewCount}")
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Attribution: ${job.licenseAttribution}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Cost: ${job.estimatedApiCost}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = BrandGreen)

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(onClick = { selectedTab = 2 }) {
                                    Text("Inspect Records", color = BrandGreen, fontWeight = FontWeight.Bold)
                                    Icon(Icons.Filled.ChevronRight, contentDescription = null, modifier = Modifier.size(16.dp), tint = BrandGreen)
                                }
                            }
                        }
                    }
                }
            }

            // TAB 2: RECORD REVIEW & DEDUPLICATION QUEUE
            2 -> {
                item {
                    Text("Staged Records & Duplicate Review", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Safely review, approve, reject, or merge records before publishing to EthioSpot.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(14.dp))
                }

                val reviewList = importedRecords.filter { it.status == BusinessStatus.PENDING_REVIEW }

                if (reviewList.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                                Text("All staged import records have been reviewed 🎉", fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                } else {
                    items(reviewList) { record ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(1.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable { selectedRecordForInspect = record }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(record.normalizedName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    ConfidenceBadge(record.confidenceScore)
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text("${record.category} · ${record.address}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Source: ${record.source.sourceName}", fontSize = 11.sp, color = BrandGreen)

                                if (record.possibleDuplicateOfId != null) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = BrandGoldContainer
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Icon(Icons.Filled.Warning, contentDescription = null, tint = BrandGold, modifier = Modifier.size(13.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                "Possible duplicate: ${record.possibleDuplicateName} (${((record.similarityScore ?: 0.0) * 100).toInt()}%)",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Black
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = { onRejectImportedRecord(record.id) },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Text("Reject", fontSize = 11.sp)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = { onApproveImportedRecord(record.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Text("Approve", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // TAB 3: OWNER CLAIMS
            3 -> {
                item {
                    Text("Business Owner Verification & Claims", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Verify trade licenses, TIN certificates, and Phone OTPs to grant official merchant ownership.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Status Filters
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            FilterChip(
                                selected = selectedClaimFilter == null,
                                onClick = { selectedClaimFilter = null },
                                label = { Text("All (${claimRequests.size})", fontSize = 11.5.sp) }
                            )
                        }
                        ClaimStatus.values().forEach { status ->
                            val count = claimRequests.count { it.status == status }
                            item {
                                FilterChip(
                                    selected = selectedClaimFilter == status,
                                    onClick = { selectedClaimFilter = status },
                                    label = { Text("${status.label} ($count)", fontSize = 11.5.sp) }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                if (filteredClaims.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                                Text("No claim requests in this category.", fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                } else {
                    items(filteredClaims) { claim ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(1.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .testTag("admin_claim_card_${claim.id}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(claim.businessName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text("Submitted ${claim.submittedAt} · Method: ${claim.verificationMethod.label}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = when (claim.status) {
                                            ClaimStatus.APPROVED -> BrandGreenContainer
                                            ClaimStatus.PENDING -> BrandGoldContainer
                                            ClaimStatus.ADDITIONAL_INFO_REQUESTED -> Color(0xFFEFF6FF)
                                            ClaimStatus.REJECTED -> Color(0xFFFEE2E2)
                                        }
                                    ) {
                                        Text(
                                            claim.status.label.uppercase(),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (claim.status) {
                                                ClaimStatus.APPROVED -> BrandGreenDark
                                                ClaimStatus.PENDING -> BrandGold
                                                ClaimStatus.ADDITIONAL_INFO_REQUESTED -> Color(0xFF1D4ED8)
                                                ClaimStatus.REJECTED -> MaterialTheme.colorScheme.error
                                            },
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Claimant Details Box
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("👤 Claimant: ${claim.claimantName} · Role: ${claim.claimantRole}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        Text("📞 Phone: ${claim.claimantPhone} · ✉️ ${claim.claimantEmail}", fontSize = 11.5.sp)
                                        Text("📄 Proof / TIN: ${claim.proofDocumentNumber}", fontSize = 11.5.sp, color = BrandGreenDark, fontWeight = FontWeight.Medium)
                                        if (claim.isOtpVerified) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = BrandGreenDark, modifier = Modifier.size(13.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("SMS OTP Instant Verified", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandGreenDark)
                                            }
                                        }
                                    }
                                }

                                if (claim.additionalNotes.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("Claimant Notes: ${claim.additionalNotes}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }

                                if (!claim.adminFeedback.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFFFFBEB),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE68A)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            "Admin Requirement: ${claim.adminFeedback}",
                                            fontSize = 11.5.sp,
                                            color = Color(0xFF92400E),
                                            modifier = Modifier.padding(8.dp)
                                        )
                                    }
                                }

                                // Action Buttons (Pending or Info Requested)
                                if (claim.status == ClaimStatus.PENDING || claim.status == ClaimStatus.ADDITIONAL_INFO_REQUESTED) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedButton(
                                            onClick = { onRejectClaim(claim.id) },
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Text("Reject", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                                        }

                                        Spacer(modifier = Modifier.width(6.dp))

                                        OutlinedButton(
                                            onClick = { claimForFeedbackDialog = claim },
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Icon(Icons.Filled.HelpOutline, contentDescription = null, modifier = Modifier.size(13.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Request Info", fontSize = 11.sp)
                                        }

                                        Spacer(modifier = Modifier.width(6.dp))

                                        Button(
                                            onClick = { onApproveClaim(claim.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(13.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Approve & Verify Owner", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // TAB 4: TAXONOMY & GEOGRAPHY
            4 -> {
                item {
                    Text("Ethiopian Geographic & Category Structure", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Standardized administrative hierarchy and scalable business categories.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(14.dp))

                    Text("Active Ethiopian Regions (${EthiopiaHierarchyManager.ethiopianRegions.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                }

                items(EthiopiaHierarchyManager.ethiopianRegions) { reg ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${reg.name} (${reg.code})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            val cities = reg.majorCities.joinToString(", ") { it.name }
                            Text("Major Cities: $cities", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (reg.code == "AA") {
                                val subcities = reg.majorCities.firstOrNull()?.subCities?.joinToString(", ") { it.name } ?: ""
                                Text("11 Sub-cities: $subcities", fontSize = 11.sp, color = BrandGreen)
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(18.dp))
                    Text("Standard Business Categories (${EthiopiaHierarchyManager.defaultCategories.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                }

                items(EthiopiaHierarchyManager.defaultCategories) { cat ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${cat.icon} ${cat.name}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            val subs = cat.subcategories.joinToString(" · ") { it.name }
                            Text("Subcategories: $subs", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(36.dp))
        }
    }
}

@Composable
private fun MetricColumn(label: String, value: String, color: Color = MaterialTheme.colorScheme.onSurface) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = color)
    }
}

@Composable
private fun ConfidenceBadge(score: Int) {
    val (bg, textColor, label) = when {
        score >= 90 -> Triple(BrandGreenContainer, BrandGreenDark, "$score% HIGH")
        score >= 70 -> Triple(BrandGreenContainer, BrandGreen, "$score% GOOD")
        score >= 50 -> Triple(BrandGoldContainer, BrandGold, "$score% REVIEW")
        else -> Triple(MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.error, "$score% LOW")
    }

    Surface(
        shape = RoundedCornerShape(6.dp),
        color = bg
    ) {
        Text(
            text = label,
            color = textColor,
            fontWeight = FontWeight.Bold,
            fontSize = 10.5.sp,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun AdminKpiCard(
    title: String,
    value: String,
    change: String,
    isPositive: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                Icon(icon, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = change,
                fontSize = 11.sp,
                color = if (isPositive) BrandGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
