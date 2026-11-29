package com.silviticas.dumplings.ui.generate

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.silviticas.dumplings.ui.generate.ui.GeneratePasswordScreen
import com.silviticas.dumplings.ui.style.DumplingsTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class GeneratePasswordActivity : AppCompatActivity() {
    private val viewModel: GeneratePasswordViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DumplingsTheme {
                GeneratePasswordScreen(viewModel)
            }
        }
    }
}
