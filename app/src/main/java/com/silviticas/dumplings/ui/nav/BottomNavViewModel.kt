package com.silviticas.dumplings.ui.nav

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/*
* @author Yogesh Paliyal
* techpaliyal@gmail.com
* https://techpaliyal.com
* created on 31-01-2021 14:11
*/
@HiltViewModel
class BottomNavViewModel @Inject constructor(
    application: Application,
    val appDb: com.silviticas.common.AppDatabase
) : AndroidViewModel(application) {
    private val _navigationList: MutableLiveData<List<NavigationModelItem>> = MutableLiveData()
    private val tagsDb = appDb.getDao().getTags()

    private var tagsList: List<String>? = null

    val navigationList: LiveData<List<NavigationModelItem>>
        get() = _navigationList

    init {
        postListUpdate()

        viewModelScope.launch {
            tagsDb.collect {
                tagsList = it.flatMap { it.split(",") }.map { it.trim() }.toSet().toList()
                postListUpdate()
            }
        }
    }

    private fun postListUpdate() {
        val newList = if (tagsList.isNullOrEmpty().not()) {
            mutableListOf<NavigationModelItem>() + NavigationModelItem.NavDivider("Tags", true) + (
                tagsList?.filter { it != null }
                    ?.map { NavigationModelItem.NavTagItem(it) } ?: listOf()
                )
        } else {
            // 没有任何标签时弹层为空：原 fallback（navigationMenuItems）随 NavMenuItem 一并移除
            emptyList()
        }

        _navigationList.value = newList
    }
}
