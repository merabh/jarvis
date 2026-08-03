package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.db.MemoryDatabase
import com.example.db.SecurityLogEntity
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecuritySettingsScreen(viewModel: VoiceViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    val privateModeEnabled by viewModel.securityManager.privateModeEnabled.collectAsState()
    val voiceAuthEnabled by viewModel.securityManager.voiceAuthEnabled.collectAsState()
    
    var logs by remember { mutableStateOf<List<SecurityLogEntity>>(emptyList()) }
    
    LaunchedEffect(Unit) {
        logs = MemoryDatabase.getDatabase(context).securityLogDao().getRecentLogs()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Security & Privacy") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("Privacy Modes", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Private Mode", style = MaterialTheme.typography.titleMedium)
                    Text("Hides notification content and requires extra confirmation for actions.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = privateModeEnabled, onCheckedChange = { viewModel.securityManager.togglePrivateMode(it) })
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Voice Authentication", style = MaterialTheme.typography.titleMedium)
                    Text("Require recognized voice profile for high-risk actions.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = voiceAuthEnabled, onCheckedChange = { viewModel.securityManager.toggleVoiceAuth(it) })
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            Text("Permissions Dashboard", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))
            
            PermissionItem(
                name = "Microphone",
                isGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
            )
            PermissionItem(
                name = "Notifications",
                isGranted = NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)
            )
            PermissionItem(
                name = "Accessibility",
                isGranted = isAccessibilityServiceEnabled(context, com.example.service.JarvisAccessibilityService::class.java)
            )
            PermissionItem(
                name = "Screen Vision",
                isGranted = com.example.modules.ScreenCaptureManager.isPermissionGranted
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Audit Logs", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = { 
                    scope.launch {
                        MemoryDatabase.getDatabase(context).securityLogDao().clearLogs()
                        logs = emptyList()
                    }
                }) {
                    Text("Clear")
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            if (logs.isEmpty()) {
                Text("No security logs found.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                logs.forEach { log ->
                    LogItem(log)
                }
            }
        }
    }
}

@Composable
fun PermissionItem(name: String, isGranted: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(name, style = MaterialTheme.typography.bodyLarge)
        if (isGranted) {
            Icon(Icons.Default.CheckCircle, contentDescription = "Granted", tint = MaterialTheme.colorScheme.primary)
        } else {
            Icon(Icons.Default.Warning, contentDescription = "Not Granted", tint = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun LogItem(log: SecurityLogEntity) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(log.actionType, fontWeight = FontWeight.Bold)
                Text(log.status, color = if (log.status == "EXECUTED" || log.status == "CONFIRMED") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
            }
            if (log.parameters.isNotEmpty()) {
                Text("Param: ${log.parameters}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("Risk: ${log.riskLevel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

fun isAccessibilityServiceEnabled(context: Context, service: Class<*>): Boolean {
    var accessibilityEnabled = 0
    val serviceStr = context.packageName + "/" + service.canonicalName
    try {
        accessibilityEnabled = Settings.Secure.getInt(
            context.applicationContext.contentResolver,
            Settings.Secure.ACCESSIBILITY_ENABLED
        )
    } catch (e: Settings.SettingNotFoundException) {
        // ignore
    }
    val mStringColonSplitter = android.text.TextUtils.SimpleStringSplitter(':')
    if (accessibilityEnabled == 1) {
        val settingValue = Settings.Secure.getString(
            context.applicationContext.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        )
        if (settingValue != null) {
            mStringColonSplitter.setString(settingValue)
            while (mStringColonSplitter.hasNext()) {
                val accessibilityService = mStringColonSplitter.next()
                if (accessibilityService.equals(serviceStr, ignoreCase = true)) {
                    return true
                }
            }
        }
    }
    return false
}
