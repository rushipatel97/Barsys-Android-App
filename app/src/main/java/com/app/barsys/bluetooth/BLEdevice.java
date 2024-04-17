package com.app.barsys.bluetooth;

import android.bluetooth.BluetoothDevice;

public class BLEdevice {

    short rssi;
    public String name;
    BluetoothDevice bluetoothDevice;

    BLEdevice(BluetoothDevice device, String name) {
        this.bluetoothDevice = device;
        this.name = name;
    }
}
