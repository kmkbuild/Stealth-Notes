package com.stealthnotes.ui.screens.vault

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.stealthnotes.data.local.entity.HiddenAppEntity
import com.stealthnotes.ui.components.AppListItem
import com.stealthnotes.ui.components.AppListItemSkeleton
import com.stealthnotes.data.repository.AppListCache
import com.stealthnotes.data.repository.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppLockScreen(
    viewModel: VaultViewModel = viewModel(factory = VaultViewModelFactory()),
    onComplete: () -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val cachedApps by AppListCache.installedApps.collectAsStateWithLifecycle()
    var installedApps by remember { mutableStateOf<List<InstalledApp>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    
    val categories = listOf("All", "Social", "Banking", "Media", "Other")
    var selectedCategory by remember { mutableStateOf("All") }
    
    LaunchedEffect(Unit) {
        AppListCache.loadApps(context, forceRefresh = true)
    }

    LaunchedEffect(cachedApps, uiState.hiddenApps) {
        val hiddenPackages = uiState.hiddenApps.map { it.packageName }.toSet()
        cachedApps?.let { apps ->
            installedApps = apps.map { app ->
                app.copy(isSelected = !app.isCritical && hiddenPackages.contains(app.packageName))
            }
        }
    }
    
    val selectedCount = installedApps.count { it.isSelected }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lock Apps ($selectedCount)") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val selectedEntities = installedApps.filter { it.isSelected && !it.isCritical }.map {
                                HiddenAppEntity(
                                    packageName = it.packageName,
                                    appName = it.appName
                                )
                            }
                            viewModel.saveHiddenApps(selectedEntities)
                            onComplete()
                        }
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Done")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Search apps...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                shape = RoundedCornerShape(12.dp)
            )
            
            // Category Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = androidx.compose.ui.graphics.Color.White,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = MaterialTheme.colorScheme.secondary
                        )
                    )
                }
            }

            // Select All Row
            val filteredApps = installedApps.filter {
                val matchesSearch = it.appName.contains(searchQuery, ignoreCase = true)
                val matchesCategory = selectedCategory == "All" || it.category == selectedCategory
                matchesSearch && matchesCategory
            }
            
            val selectableApps = filteredApps.filter { !it.isCritical }
            val isAllSelected = selectableApps.isNotEmpty() && selectableApps.all { it.isSelected }

            if (selectableApps.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Select All in view",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Checkbox(
                        checked = isAllSelected,
                        onCheckedChange = { checked ->
                            installedApps = installedApps.map { app ->
                                if (selectableApps.any { it.packageName == app.packageName }) {
                                    app.copy(isSelected = checked)
                                } else {
                                    app
                                }
                            }
                        }
                    )
                }
            }

            LazyColumn(modifier = Modifier.weight(1f)) {
                if (cachedApps == null) {
                    items(6) {
                        AppListItemSkeleton()
                    }
                } else {
                    items(filteredApps) { app ->
                        AppListItem(
                            packageName = app.packageName,
                            appName = app.appName,
                            category = app.category,
                            isSelected = app.isSelected,
                            isCritical = app.isCritical,
                            onToggle = { isChecked ->
                                if (!app.isCritical) {
                                    installedApps = installedApps.map { 
                                        if (it.packageName == app.packageName) it.copy(isSelected = isChecked) else it 
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
