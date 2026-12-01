package com.silviticas.dumplings.ui.nav.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.silviticas.dumplings.ui.nav.NavigationModelItem

@Composable
fun NavMenuFolder(folder: NavigationModelItem.NavTagItem, onClick: () -> Unit) {
    TextButton(onClick) {
        Text(
            text = folder.tag,
            style = MaterialTheme.typography.titleMedium
        )
    }
}
