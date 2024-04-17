package com.app.barsys.bluetooth;

import android.bluetooth.BluetoothDevice;

public class Interchange {

    public static void setConnectedDevice(BluetoothDevice connectedDevice) {
        Interchange.connectedDevice = connectedDevice;
    }

    private static BluetoothDevice connectedDevice;

    public static String getMachineNumberConnected() {
        return machineNumberConnected;
    }

    public static void setMachineNumberConnected(String machineNumberConnected) {
        Interchange.machineNumberConnected = machineNumberConnected;
    }

    public static void setMachineName(String name) {
        Interchange.name = name;
    }

    public static String machineNumberConnected;
    public static String name;

}
