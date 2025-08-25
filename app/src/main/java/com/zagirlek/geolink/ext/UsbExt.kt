package com.zagirlek.geolink.ext

import com.hoho.android.usbserial.driver.UsbSerialPort

fun UsbSerialPort.setParameters(
    braudRate: Int,
    dataBits: Int,
    stopBits: Int,
    parityBit: Int
){
    setParameters(
        braudRate,
        dataBits,
        stopBits,
        parityBit
    )
}

