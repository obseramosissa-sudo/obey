package com.example.ethiospot.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.data.model.*
import com.example.ethiospot.data.pipeline.EthioSpotConnectors
import com.example.ethiospot.ui.theme.*

/**
 * Admin Imports Screen (`/admin/imports`)
 * Displays a clean summary table of current data ingestion and import jobs,
 * tracking provenance, rate limiting, licensing, and record breakdown
 * (discovered, pending review, approved, rejected, duplicated).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminImportsScreen(
    importJobs: List<ImportJob>,
    importedRecords: List<ImportedRecord> = emptyList(),
    onBack: () -> Unit = {},
    onRunImportJob: (String) -> Unit = {},
    onApproveImportedRecord: (String) -> Unit = {},
    onRejectImportedRecord: (String) -> Unit = {},
    onNavigateReviewQueue: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf<ImportJobStatus?>(null) }
    var selectedJobForDetails by remember { mutableStateOf<ImportJob?>(null) }
    var showConnectorDialog by remember { mutableStateOf(false) }
    var selectedConnectorId by remember { mutableStateOf("osm_ethiopia") }

    // Summary calculations
    val totalDiscovered = importJobs.sumOf { it.totalDiscovered }
    val totalPending = importJobs.sumOf { it.needsReviewCount }
    val totalApproved = importJobs.sumOf { it.acceptedCount }
    val totalRejected = importJobs.sumOf { it.rejectedCount }
    val totalDuplicated = importJobs.sumOf { it.duplicatedCount }

    val filteredJobs = importJobs.filter { job ->
        val matchesSearch = searchQuery.isBlank() ||
                job.sourceName.contains(searchQuery, ignoreCase = true) ||
                job.id.contains(searchQuery, ignoreCase = true) ||
                job.connectorId.contains(searchQuery, ignoreCase = true) ||
                job.licenseAttribution.contains(searchQuery, ignoreCase = true)
        val matchesStatus = selectedStatusFilter == null || job.status == selectedStatusFilter
        matchesSearch && matchesStatus
    }

    // Modal: Run Safe Import Dialog
    if (showConnectorDialog) {
        AlertDialog(
            onDismissRequest = { showConnectorDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(BrandGreen.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.CloudDownload, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Trigger Safe Import Pipeline", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Select a compliant data connector with verified licensing and rate limit policies:",
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    EthioSpotConnectors.availableConnectors.forEach { connector ->
                        val isGoogle = connector.connectorId == "google_places_assistant"
                        val isSelected = selectedConnectorId == connector.connectorId

                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) BrandGreenContainer else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, BrandGreen) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (!isGoogle) {
                                        selectedConnectorId = connector.connectorId
                                    }
                                }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        connector.sourceName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (isSelected) BrandGreenDark else MaterialTheme.colorScheme.onSurface
                                    )
                                    SourceTypeBadge(connector.sourceType)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(connector.description, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Cost: ${connector.apiCost}", fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = BrandGreen)
                                    Text("Rate: ${connector.rateLimit}", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (isGoogle) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("⚠ Ephemeral API only — database storage not permitted per Google terms.", fontSize = 10.sp, color = Color(0xFFD97706), fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConnectorDialog = false
                        onRunImportJob(selectedConnectorId)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                    modifier = Modifier.testTag("confirm_run_import_btn")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Start Ingestion Batch")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConnectorDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Modal: Job Details & Staged Records Inspection
    selectedJobForDetails?.let { job ->
        val jobRecords = importedRecords.filter { it.jobId == job.id }

        AlertDialog(
            onDismissRequest = { selectedJobForDetails = null },
            title = {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Job #${job.id}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        ImportJobStatusBadge(job.status)
                    }
                    Text(job.sourceName, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Record Status Metrics Grid
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            JobMetricColumn("Discovered", job.totalDiscovered.toString(), MaterialTheme.colorScheme.onSurface)
                            JobMetricColumn("Pending", job.needsReviewCount.toString(), Color(0xFFD97706))
                            JobMetricColumn("Approved", job.acceptedCount.toString(), BrandGreen)
                            JobMetricColumn("Rejected", job.rejectedCount.toString(), Color(0xFFDC2626))
                            JobMetricColumn("Duplicates", job.duplicatedCount.toString(), Color(0xFF6B7280))
                        }
                    }

                    // Compliance & Provenance Metadata
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("PROVENANCE & COMPLIANCE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BrandGreen, letterSpacing = 0.5.sp)
                            Text("Connector: ${job.connectorId}", fontSize = 11.5.sp, fontFamily = FontFamily.Monospace)
                            Text("License: ${job.licenseAttribution}", fontSize = 11.5.sp)
                            Text("Rate Limit: ${job.rateLimitNote}", fontSize = 11.5.sp)
                            Text("API Cost: ${job.estimatedApiCost}", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = BrandGreen)
                            Text("Started: ${job.startedAt} ${job.completedAt?.let { "· Completed: $it" } ?: "· (In Progress)"}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    // Staged Records Preview
                    if (jobRecords.isNotEmpty()) {
                        Text("STAGED RECORDS (${jobRecords.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            jobRecords.take(4).forEach { record ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(6.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(6.dp))
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(record.rawName, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${record.category} · Score: ${record.confidenceScore}%", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    StatusPill(record.status.name)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedJobForDetails = null
                        onNavigateReviewQueue()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                ) {
                    Text("Open Review Queue")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedJobForDetails = null }) {
                    Text("Close")
                }
            }
        )
    }

    Scaffold(
        modifier = Modifier.testTag("admin_imports_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Imports Summary",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = BrandGreen.copy(alpha = 0.12f),
                                contentColor = BrandGreen
                            ) {
                                Text(
                                    "${importJobs.size} Jobs",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            "/admin/imports · Ingestion Pipelines & Data Provenance",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Button(
                        onClick = { showConnectorDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("run_new_import_header_btn")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New Import", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))

                // KPI / Metric Summary Cards
                Text(
                    "RECORD INGESTION METRICS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandGreen,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KpiCard(
                        title = "Discovered",
                        count = totalDiscovered,
                        icon = Icons.Filled.Public,
                        accentColor = BrandGreen,
                        containerColor = BrandGreenContainer,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "Pending",
                        count = totalPending,
                        icon = Icons.Filled.HourglassTop,
                        accentColor = Color(0xFFD97706),
                        containerColor = Color(0xFFFEF3C7),
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "Approved",
                        count = totalApproved,
                        icon = Icons.Filled.CheckCircle,
                        accentColor = BrandGreenLight,
                        containerColor = Color(0xFFDCFCE7),
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "Rejected",
                        count = totalRejected + totalDuplicated,
                        icon = Icons.Filled.Cancel,
                        accentColor = Color(0xFFDC2626),
                        containerColor = Color(0xFFFEE2E2),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Search & Filter Bar
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Filter jobs by name, ID, connector, or license...", fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = BrandGreen) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Filled.Clear, contentDescription = "Clear")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("import_search_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandGreen,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            )
                        )

                        // Status Filter Chips
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = selectedStatusFilter == null,
                                onClick = { selectedStatusFilter = null },
                                label = { Text("All (${importJobs.size})", fontSize = 11.5.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandGreen,
                                    selectedLabelColor = Color.White
                                )
                            )
                            ImportJobStatus.values().forEach { status ->
                                val count = importJobs.count { it.status == status }
                                if (count > 0 || status == ImportJobStatus.COMPLETED || status == ImportJobStatus.RUNNING) {
                                    FilterChip(
                                        selected = selectedStatusFilter == status,
                                        onClick = { selectedStatusFilter = if (selectedStatusFilter == status) null else status },
                                        label = { Text("${status.label} ($count)", fontSize = 11.5.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = BrandGreen,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Summary Table Header & Title
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "CURRENT IMPORT JOBS SUMMARY TABLE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandGreen,
                            letterSpacing = 1.sp
                        )
                        Text(
                            "Showing ${filteredJobs.size} of ${importJobs.size} total batch runs",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    TextButton(
                        onClick = onNavigateReviewQueue,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("Review Queue (${totalPending})", fontSize = 12.sp, color = BrandGreen, fontWeight = FontWeight.SemiBold)
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp), tint = BrandGreen)
                    }
                }
            }

            // The Clean Summary Table
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("import_jobs_table")
                ) {
                    Column {
                        // Table Scrollable Container
                        Box(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            Column(modifier = Modifier.widthIn(min = 680.dp)) {
                                // Table Header Row
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("JOB & SOURCE", modifier = Modifier.width(220.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("STATUS", modifier = Modifier.width(110.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("DISCOVERED", modifier = Modifier.width(85.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("PENDING", modifier = Modifier.width(75.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center, color = Color(0xFFD97706))
                                    Text("APPROVED", modifier = Modifier.width(80.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center, color = BrandGreen)
                                    Text("REJECTED", modifier = Modifier.width(80.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center, color = Color(0xFFDC2626))
                                    Text("ACTIONS", modifier = Modifier.width(90.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                if (filteredJobs.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "No import jobs match current search or filters.",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                } else {
                                    filteredJobs.forEachIndexed { index, job ->
                                        val isEven = index % 2 == 0
                                        val rowBg = if (isEven) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(rowBg)
                                                .clickable { selectedJobForDetails = job }
                                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                                .testTag("import_job_row_${job.id}"),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Job & Source Info
                                            Column(modifier = Modifier.width(220.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        job.sourceName,
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 12.5.sp,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        job.id,
                                                        fontSize = 10.sp,
                                                        fontFamily = FontFamily.Monospace,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    Text("·", fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                                                    Text(
                                                        job.sourceType.label,
                                                        fontSize = 10.sp,
                                                        color = BrandGreen,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }
                                                Text(
                                                    job.startedAt,
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }

                                            // Status Badge
                                            Box(modifier = Modifier.width(110.dp)) {
                                                ImportJobStatusBadge(job.status)
                                            }

                                            // Discovered Count
                                            Box(modifier = Modifier.width(85.dp), contentAlignment = Alignment.Center) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                                    modifier = Modifier.padding(horizontal = 4.dp)
                                                ) {
                                                    Text(
                                                        text = job.totalDiscovered.toString(),
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }

                                            // Pending Count (Needs Review)
                                            Box(modifier = Modifier.width(75.dp), contentAlignment = Alignment.Center) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = if (job.needsReviewCount > 0) Color(0xFFFEF3C7) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                                    contentColor = if (job.needsReviewCount > 0) Color(0xFFB45309) else MaterialTheme.colorScheme.onSurfaceVariant
                                                ) {
                                                    Text(
                                                        text = job.needsReviewCount.toString(),
                                                        fontWeight = if (job.needsReviewCount > 0) FontWeight.Bold else FontWeight.Normal,
                                                        fontSize = 12.sp,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }

                                            // Approved Count
                                            Box(modifier = Modifier.width(80.dp), contentAlignment = Alignment.Center) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = if (job.acceptedCount > 0) Color(0xFFDCFCE7) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                                    contentColor = if (job.acceptedCount > 0) BrandGreenDark else MaterialTheme.colorScheme.onSurfaceVariant
                                                ) {
                                                    Text(
                                                        text = job.acceptedCount.toString(),
                                                        fontWeight = if (job.acceptedCount > 0) FontWeight.Bold else FontWeight.Normal,
                                                        fontSize = 12.sp,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }

                                            // Rejected Count
                                            Box(modifier = Modifier.width(80.dp), contentAlignment = Alignment.Center) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = if (job.rejectedCount > 0) Color(0xFFFEE2E2) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                                    contentColor = if (job.rejectedCount > 0) Color(0xFFB91C1C) else MaterialTheme.colorScheme.onSurfaceVariant
                                                ) {
                                                    Text(
                                                        text = job.rejectedCount.toString(),
                                                        fontWeight = if (job.rejectedCount > 0) FontWeight.Bold else FontWeight.Normal,
                                                        fontSize = 12.sp,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }

                                            // Action Buttons
                                            Box(modifier = Modifier.width(90.dp), contentAlignment = Alignment.Center) {
                                                FilledTonalButton(
                                                    onClick = { selectedJobForDetails = job },
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                                    shape = RoundedCornerShape(8.dp),
                                                    colors = ButtonDefaults.filledTonalButtonColors(
                                                        containerColor = BrandGreen.copy(alpha = 0.1f),
                                                        contentColor = BrandGreen
                                                    )
                                                ) {
                                                    Text("Inspect", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }

                                        if (index < filteredJobs.size - 1) {
                                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Legal & Rate Limit Compliance Footnote Card
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Filled.VerifiedUser,
                            contentDescription = null,
                            tint = BrandGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                "EthioSpot Compliance & Anti-Scraping Policy",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "All import connectors are limited to 1 request every 2 seconds with public licensing (ODbL 1.0, Ethiopian Open Government License). Commercial directory rights and source attribution are strictly maintained across every record in Room.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

// -----------------------------------------------------------------------------
// Component Helpers
// -----------------------------------------------------------------------------

@Composable
private fun KpiCard(
    title: String,
    count: Int,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    title.uppercase(),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    letterSpacing = 0.5.sp
                )
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(14.dp))
            }
            Text(
                count.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
        }
    }
}

@Composable
private fun ImportJobStatusBadge(status: ImportJobStatus) {
    val (bgColor, textColor, icon) = when (status) {
        ImportJobStatus.COMPLETED -> Triple(Color(0xFFDCFCE7), Color(0xFF15803D), Icons.Filled.CheckCircle)
        ImportJobStatus.RUNNING -> Triple(Color(0xFFDBEAFE), Color(0xFF1D4ED8), Icons.Filled.Sync)
        ImportJobStatus.PENDING -> Triple(Color(0xFFFEF3C7), Color(0xFFB45309), Icons.Filled.HourglassEmpty)
        ImportJobStatus.FAILED -> Triple(Color(0xFFFEE2E2), Color(0xFFB91C1C), Icons.Filled.Error)
        ImportJobStatus.PAUSED -> Triple(Color(0xFFF3F4F6), Color(0xFF4B5563), Icons.Filled.Pause)
        ImportJobStatus.CANCELLED -> Triple(Color(0xFFF3F4F6), Color(0xFF6B7280), Icons.Filled.Cancel)
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        contentColor = textColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (status == ImportJobStatus.RUNNING) {
                val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                val alpha by infiniteTransition.animateFloat(
                    initialValue = 0.4f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(600, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "alpha"
                )
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(textColor.copy(alpha = alpha))
                )
            } else {
                Icon(icon, contentDescription = null, modifier = Modifier.size(11.dp), tint = textColor)
            }
            Text(status.label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SourceTypeBadge(sourceType: SourceType) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = BrandGreen.copy(alpha = 0.12f),
        contentColor = BrandGreen
    ) {
        Text(
            sourceType.label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun StatusPill(status: String) {
    val (bg, fg) = when (status.lowercase()) {
        "approved" -> Color(0xFFDCFCE7) to Color(0xFF15803D)
        "pending_review", "pending" -> Color(0xFFFEF3C7) to Color(0xFFB45309)
        "rejected" -> Color(0xFFFEE2E2) to Color(0xFFB91C1C)
        else -> Color(0xFFF3F4F6) to Color(0xFF4B5563)
    }
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = bg,
        contentColor = fg
    ) {
        Text(
            status.replace("_", " ").uppercase(),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
        )
    }
}

@Composable
private fun JobMetricColumn(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = color)
        Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
