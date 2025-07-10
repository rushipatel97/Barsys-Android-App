package com.app.barsys.bluetooth;

import android.bluetooth.BluetoothDevice;

public class BLEdevice {

    public String name;
    short rssi;
    BluetoothDevice bluetoothDevice;

    BLEdevice(BluetoothDevice device, String name) {
        this.bluetoothDevice = device;
        this.name = name;
    }
}
