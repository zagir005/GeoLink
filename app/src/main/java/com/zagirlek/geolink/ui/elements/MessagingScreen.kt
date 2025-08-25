package com.zagirlek.geolink.ui.elements

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
    fun MessagingScreen(
    list: List<String>,
    modifier: Modifier = Modifier,
    onSend: (String) -> Unit
    ) {
    Scaffold(
        modifier = modifier
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
            ) {
                items(list) {
                    Text(
                        text = it,
                        modifier = Modifier
                            .padding(4.dp)
                    )
                }
            }

            var textFieldValue by remember { mutableStateOf("") }
            TextField(
                modifier = Modifier
                    .fillMaxWidth(),
                value = textFieldValue,
                onValueChange = {
                    textFieldValue = it
                }
            )
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    onSend(textFieldValue)
                }
            ) {
                Text("Отправить сообщение")
            }
        }
    }
}