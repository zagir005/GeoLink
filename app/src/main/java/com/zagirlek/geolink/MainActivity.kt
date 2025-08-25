package com.zagirlek.geolink

import android.app.PendingIntent
import android.content.Intent
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.hoho.android.usbserial.driver.UsbSerialDriver
import com.hoho.android.usbserial.driver.UsbSerialPort
import com.hoho.android.usbserial.driver.UsbSerialProber
import com.hoho.android.usbserial.util.SerialInputOutputManager
import com.zagirlek.geolink.ext.setParameters
import com.zagirlek.geolink.ui.elements.DriversListScreen
import com.zagirlek.geolink.ui.elements.MessagingScreen
import com.zagirlek.geolink.ui.theme.GeoLinkTheme
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {

    val usbManager by lazy {
        getSystemService(USB_SERVICE) as UsbManager
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val messagesFlow = MutableStateFlow<List<String>>(emptyList())
        val driversFlow = MutableStateFlow<List<UsbSerialDriver>>(emptyList())

        setContent {
            GeoLinkTheme {
                var port: UsbSerialPort? by remember { mutableStateOf(null) }
                val messagesList by messagesFlow.collectAsState()
                val driversList by driversFlow.collectAsState()

                if (port == null){
                    DriversListScreen(
                        drivers = driversList,
                        onRefresh = {
                            getDrivers(usbManager).let {
                                driversFlow.tryEmit(it)
                            }
                        }
                    ) { clickedDriver ->
                        if (!checkPermission(usbManager, clickedDriver.device)){
                            requestPermission(usbManager, clickedDriver.device)
                        }
                        port = openPortToDriver(usbManager, getDrivers(usbManager).first())
                    }
                }else{
                    observeNewData(
                        port!!
                    ){
                        messagesFlow.tryEmit(
                            messagesFlow.value + it.decodeToString()
                        )
                    }
                    MessagingScreen(
                        messagesList
                    ) {
                        port?.write(
                            it.toByteArray(),
                            1000
                        )
                    }
                }
            }
        }
    }

    fun checkPermission(usbManager: UsbManager, usbDevice: UsbDevice) = usbManager.hasPermission(usbDevice)

    fun requestPermission(usbManager: UsbManager, usbDevice: UsbDevice){
        val permissionIntent = PendingIntent.getBroadcast(
            this,
            USB_PERMISSION_REQUEST_CODE,
            Intent(ACTION_USB_PERMISSION),
            PendingIntent.FLAG_IMMUTABLE
        )
        usbManager.requestPermission(usbDevice, permissionIntent)
    }

    fun getDrivers(usbManager: UsbManager): List<UsbSerialDriver>{
        return UsbSerialProber.getDefaultProber().findAllDrivers(usbManager)
    }

    fun openPortToDriver(usbManager: UsbManager, driver: UsbSerialDriver): UsbSerialPort{
        val connection = usbManager.openDevice(driver.device)

        val port = driver.ports.first()

        port.open(connection)
        port.setParameters(
            braudRate = 9600,
            dataBits = 8,
            stopBits = 1,
            parityBit = UsbSerialPort.PARITY_NONE
        )
        return port
    }

    fun observeNewData(
        port: UsbSerialPort,
        onNewData: (ByteArray) -> Unit,
    ): SerialInputOutputManager{
        return SerialInputOutputManager(port, object: SerialInputOutputManager.Listener{
            override fun onNewData(p0: ByteArray?) {
                p0?.let {
                    onNewData(p0)
                }
            }

            override fun onRunError(p0: Exception?) {
                Log.d("USB", p0?.message.toString())
            }
        }).apply {
            start()
        }
    }

    companion object{
        const val USB_PERMISSION_REQUEST_CODE = 123

        const val ACTION_USB_PERMISSION = "com.android.example.USB_PERMISSION"
    }
}