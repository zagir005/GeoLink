package com.zagirlek.geolink.ui.elements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hoho.android.usbserial.driver.UsbSerialDriver
import com.zagirlek.geolink.ui.theme.Purple40

@Composable
    fun DriversListScreen(
    drivers: List<UsbSerialDriver>,
    modifier: Modifier = Modifier,
    onRefresh: () -> Unit,
    onDriverConnect: (UsbSerialDriver) -> Unit,
    ) {
        Scaffold(
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        onRefresh()
                    }
                ) {
                    Icon(Icons.Default.Refresh, "")
                }
            }
        ) { paddingValues ->
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                items(
                    items = drivers
                ) {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .border(border = BorderStroke(1.dp, Purple40))
                            .clickable {
                                onDriverConnect(it)
                            },
                        text = it.device.deviceName,
                    )
                }
            }
        }
    }