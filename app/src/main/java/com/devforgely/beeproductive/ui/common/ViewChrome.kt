package com.devforgely.beeproductive.ui.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.devforgely.beeproductive.R
import com.devforgely.beeproductive.core.theme.CombLine
import com.devforgely.beeproductive.core.theme.HiveInk
import com.devforgely.beeproductive.core.theme.WaxShadow
import java.text.NumberFormat

@Composable
fun PaperPage(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        content = content,
    )
}

@Composable
fun HiveBackButton(onBack: () -> Unit) {
    Image(
        painter = painterResource(R.drawable.back),
        contentDescription = "Back",
        modifier = Modifier
            .size(36.dp)
            .clickable(onClick = onBack),
    )
}

@Composable
fun HoneyBalanceChip(amount: Int, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(topEnd = 13.dp, bottomEnd = 13.dp)
    BoxWithConstraints(
        modifier
            .height(42.dp)
            .widthIn(max = 130.dp),
    ) {
        val textMax = if (constraints.hasBoundedWidth) {
            (maxWidth - 60.dp).coerceAtLeast(24.dp)
        } else {
            Dp.Unspecified
        }
        Row(
            Modifier
                .align(Alignment.CenterStart)
                .padding(start = 16.dp)
                .shadow(6.dp, shape, ambientColor = Color(0x14000000), spotColor = Color(0x1A000000))
                .height(26.dp)
                .clip(shape)
                .background(Color.White)
                .padding(start = 30.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = NumberFormat.getIntegerInstance().format(amount),
                modifier = Modifier.widthIn(max = textMax),
                color = HiveInk,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                softWrap = false,
            )
        }
        Image(
            painter = painterResource(R.drawable.honey),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(42.dp),
        )
    }
}

@Composable
fun HoneyPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier
            .fillMaxWidth()
            .height(56.dp)
            .shadow(
                elevation = if (enabled) 8.dp else 0.dp,
                shape = shape,
                ambientColor = WaxShadow.copy(alpha = 0.12f),
                spotColor = WaxShadow.copy(alpha = 0.18f),
            )
            .clip(shape)
            .background(if (enabled) Color.White else Color.White.copy(alpha = 0.72f))
            .border(1.dp, CombLine.copy(alpha = if (enabled) 0.5f else 0.25f), shape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (enabled) HiveInk else HiveInk.copy(alpha = 0.45f),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

fun forageLabel(count: Int): String = when (count) {
    0 -> "New to the hive"
    1 -> "1st Forage"
    else -> "$count Forages"
}
