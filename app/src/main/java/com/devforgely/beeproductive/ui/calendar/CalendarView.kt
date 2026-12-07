package com.devforgely.beeproductive.ui.calendar

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import com.devforgely.beeproductive.core.theme.HiveInk
import com.devforgely.beeproductive.ui.common.HiveBackButton
import com.devforgely.beeproductive.ui.common.PaperPage

@Composable
fun CalendarView(onBack: () -> Unit) {
    PaperPage {
        HiveBackButton(onBack)
        Text(
            text = "Calendar",
            color = HiveInk,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}
