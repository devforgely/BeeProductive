package com.devforgely.beeproductive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.devforgely.beeproductive.data.repository.BillingRepository
import com.devforgely.beeproductive.ui.BeeProductiveApp
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var billingRepository: BillingRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BeeProductiveApp()
        }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            billingRepository.refresh()
        }
    }
}
