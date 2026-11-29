package com.silviticas.dumplings.ui.home.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.dp
import com.silviticas.dumplings.ui.style.IcostSearchField
import com.silviticas.dumplings.ui.home.SortingField
import com.silviticas.dumplings.ui.home.SortingOrder
import com.silviticas.dumplings.ui.style.Palette

@Composable
fun SearchBar(
    keyword: String?,
    updateKeyword: (keyword: String) -> Unit,
    updateSorting: (SortingField, SortingOrder) -> Unit
) {
    var isMenuVisible by rememberSaveable { mutableStateOf(false) }

    IcostSearchField(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        value = keyword ?: "",
        onValueChange = { newValue ->
            updateKeyword(newValue)
        },
        placeholder = "输入关键词"
    ) {
        AnimatedVisibility(keyword.isNullOrBlank().not()) {
            IconButton(
                modifier = Modifier.size(28.dp),
                onClick = { updateKeyword("") }
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "清空关键词",
                    modifier = Modifier.size(18.dp),
                    tint = Palette.TextSecondary
                )
            }
        }

        IconButton(
            modifier = Modifier.size(28.dp),
            onClick = { isMenuVisible = !isMenuVisible }
        ) {
            Icon(
                imageVector = Icons.Rounded.Sort,
                contentDescription = "排序",
                modifier = Modifier.size(18.dp),
                tint = Palette.TextSecondary
            )
        }

        SortingMenu(isMenuVisible, { isMenuVisible = it }) { sortingField, order ->
            updateSorting(sortingField, order)
            isMenuVisible = false
        }
    }
}
