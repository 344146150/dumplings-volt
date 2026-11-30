package com.silviticas.dumplings.ui.privacy

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.silviticas.common.AppDatabase
import com.silviticas.common.data.AccountModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PrivacyViewModel @Inject constructor(
    appDb: AppDatabase
) : ViewModel() {
    val accounts: LiveData<List<AccountModel>> = appDb.getDao().getPrivateAccounts()
}
