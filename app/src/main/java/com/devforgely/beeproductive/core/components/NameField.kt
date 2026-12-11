package com.devforgely.beeproductive.core.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devforgely.beeproductive.R
import com.devforgely.beeproductive.core.theme.BeeProductiveTheme
import com.devforgely.beeproductive.core.theme.Charcoal
import com.devforgely.beeproductive.core.theme.LineGray
import com.devforgely.beeproductive.core.theme.MutedGray
import com.devforgely.beeproductive.core.theme.RubikFontFamily
import com.devforgely.beeproductive.core.theme.SkyBlue

@Composable
fun NameField(
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    onClear: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            textStyle = TextStyle(
                fontFamily = RubikFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Charcoal,
                textAlign = TextAlign.Center,
            ),
            placeholder = {
                Text(
                    text = placeholder,
                    modifier = Modifier.fillMaxWidth(),
                    color = MutedGray,
                    fontFamily = RubikFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SkyBlue,
                unfocusedBorderColor = LineGray,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                cursorColor = SkyBlue,
            ),
        )
        if (value.isNotEmpty()) {
            IconButton(
                onClick = onClear,
                modifier = Modifier.align(Alignment.CenterEnd),
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_x),
                    contentDescription = "Clear",
                    modifier = Modifier.size(20.dp),
                    colorFilter = ColorFilter.tint(MutedGray),
                )
            }
        }
    }
}

@Preview(name = "Empty", showBackground = true)
@Composable
private fun NameFieldEmptyPreview() {
    BeeProductiveTheme {
        Column(Modifier.padding(24.dp)) {
            NameField(
                value = "",
                placeholder = "Bee name",
                onValueChange = {},
                onClear = {},
            )
        }
    }
}

@Preview(name = "Filled", showBackground = true)
@Composable
private fun NameFieldFilledPreview() {
    BeeProductiveTheme {
        Column(Modifier.padding(24.dp)) {
            NameField(
                value = "Honey",
                placeholder = "Bee name",
                onValueChange = {},
                onClear = {},
            )
        }
    }
}

@Preview(name = "Interactive", showBackground = true)
@Composable
private fun NameFieldInteractivePreview() {
    var name by remember { mutableStateOf("Honey") }
    BeeProductiveTheme {
        Column(Modifier.padding(24.dp)) {
            NameField(
                value = name,
                placeholder = "Bee name",
                onValueChange = { name = it },
                onClear = { name = "" },
            )
        }
    }
}
