package com.silviticas.dumplings.ui.backupsImport

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.silviticas.dumplings.ui.style.DumplingsIcons
import com.silviticas.dumplings.R
import com.silviticas.dumplings.importer.AccountsImporter
import com.silviticas.dumplings.importer.AutoCsvImporter
import com.silviticas.dumplings.importer.KeyPassAccountImporter
import com.silviticas.dumplings.ui.commonComponents.DefaultTopAppBar
import com.silviticas.dumplings.ui.nav.AppDialog
import com.silviticas.dumplings.ui.settings.OpenKeyPassBackup

// Define import option data structure
data class ImportOption(
    val importer: AccountsImporter,
    val icon: ImageVector,
    val backgroundColor: androidx.compose.ui.graphics.Color
)

// Create list of import options with metadata
@Composable
private fun getImportOptions(): List<ImportOption> {
    return listOf(
        ImportOption(
            importer = KeyPassAccountImporter(),
            icon = DumplingsIcons.KeyFilled,
            backgroundColor = MaterialTheme.colorScheme.primaryContainer
        ),
        ImportOption(
            importer = AutoCsvImporter(),
            icon = DumplingsIcons.DataArray,
            backgroundColor = MaterialTheme.colorScheme.secondaryContainer
        ),

    )
}

/**
 * 导入备份页。
 *
 * 选中的 importer 与挑选的文件都留在本页状态里；文件确定后把要弹的恢复弹窗
 * 通过 [onShowDialog] 交给根组合渲染（原 UpdateDialogAction 全局槽位的等价通路）。
 */
@Composable
fun BackupImporter(onShowDialog: (AppDialog) -> Unit) {
    val (result, setResult) = remember { mutableStateOf<Uri?>(null) }
    var selectedImported by remember { mutableStateOf<AccountsImporter?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val launcher =
        rememberLauncherForActivityResult(OpenKeyPassBackup(selectedImported)) {
            setResult(it)
            if (it == null) {
                selectedImported = null
            }
        }

    // Get import options list with icons and colors
    val importOptions = getImportOptions()

    LaunchedEffect(selectedImported, block = {
        selectedImported?.let {
            isLoading = true
            launcher.launch(arrayOf())
        }
    })

    // 文件选定：交给 importer 生成恢复弹窗，本页状态复位以便下次再选同一个 importer
    LaunchedEffect(result, selectedImported) {
        val uri = result
        val importer = selectedImported
        if (uri != null && importer != null) {
            isLoading = false
            setResult(null)
            selectedImported = null
            onShowDialog(importer.readFileGetDialog(uri))
        }
    }

    Scaffold(
        topBar = {
            DefaultTopAppBar(
                showBackButton = true,
                title = R.string.restore_credentials,
                subtitle = R.string.restore_credentials_desc
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier
            .padding(paddingValues)
            .fillMaxSize()) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                        ) {

                            // Info card
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                )
                            ) {
                                Text(
                                    text = "在下方选择备份格式以导入你的凭据",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(16.dp),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    items(importOptions) { option ->
                        ImportOptionCard(
                            option = option,
                            onClick = {
                                selectedImported = option.importer
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ImportOptionCard(option: ImportOption, onClick: () -> Unit) {
    val desc = option.importer.getImporterDesc()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        onClick = onClick,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon background
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(option.backgroundColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = option.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(28.dp)
                )
            }

            Column(
                modifier = Modifier
                    .padding(start = 16.dp)
                    .weight(1f)
            ) {
                Text(
                    text = stringResource(id = option.importer.getImporterTitle()),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = if (desc == null) "" else stringResource(id = desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = DumplingsIcons.FileUpload,
                contentDescription = "导入",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
