package com.app.barsys.bluetooth;

import static com.app.barsys.application.BarsysApplication.bleManager;
import static com.app.barsys.application.BarsysApplication.deepLinkStr;
import static com.app.barsys.application.BarsysApplication.hashMap;
import static com.app.barsys.application.BarsysApplication.isFromDeepLinks;
import static com.app.barsys.application.BarsysApplication.isSearchDialogCancel;
import static com.app.barsys.application.BarsysApplication.isSearchWorking;
import static com.app.barsys.application.BarsysApplication.isSendMessage;
import static com.app.barsys.application.BarsysApplication.message;
import static com.app.barsys.application.BarsysApplication.whichDeviceSelect;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.ParcelUuid;
import android.preference.PreferenceManager;
import android.text.Html;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.app.ActivityCompat;

import com.app.barsys.R;
import com.app.barsys.activities.BarsActivity;
import com.app.barsys.activities.CrowdFavoritesListActivity;
import com.app.barsys.activities.HomeActivity;
import com.app.barsys.activities.MedyoRecipeActivity;
import com.app.barsys.activities.MixDetailsActivity;
import com.app.barsys.activities.MixologistActivity;
import com.app.barsys.activities.MyFavoritesActivity;
import com.app.barsys.activities.PouringActivity;
import com.app.barsys.activities.RecipeActivity;
import com.app.barsys.activities.StationCleanAndFlushActivity;
import com.app.barsys.application.BarsysApplication;
import com.app.barsys.eventmapping.UserNewEventService;
import com.app.barsys.otamodule.app.ConnectionReceiver;
import com.app.barsys.otamodule.app.DataListener;
import com.app.barsys.otamodule.app.DataReceiver;
import com.app.barsys.otamodule.ble.LEManager;
import com.app.barsys.otamodule.ble.LeManagerCallbacks;
import com.app.barsys.utils.Config;
import com.app.barsys.utils.Constants;
import com.app.barsys.utils.EventMappingHelper;
import com.app.barsys.utils.MyProgressDialog;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import no.nordicsemi.android.ble.data.Data;

public class BLservice implements DataListener {
    public final static String BarsysTAG = "BarsysCoasterLogs";
    private final static String GATT_SERVICE_UUID = "0000ffe0-0000-1000-8000-00805f9b34fb";
    private final static String GATT_CHARACTERISTIC_UUID = "0000ffe1-0000-1000-8000-00805f9b34fb";
    private final static String GATT_SERVICE_UUID_NEW = "0000fff0-0000-1000-8000-00805f9b34fb";
    private final static String GATT_SERVICE_UUID_NEW2 = "6E400001-B5A3-F393-E0A9-E50E24DCCA9E";
    private final static String GATT_SERVICE_UUID_NEW3 = "fb1e4001-54ae-4a28-9f74-dfccb248601d";
    private final static String GATT_CHARACTERISTIC_UUID_NEW = "0000fff2-0000-1000-8000-00805f9b34fb";
    private final static String READ_CHARACTERISTIC_UUID_NEW = "0000fff1-0000-1000-8000-00805f9b34fb";
    private final static String GATT_CHARACTERISTIC_UUID_NEW2 = "6E400003-B5A3-F393-E0A9-E50E24DCCA9E"; //Read
    private final static String READ_CHARACTERISTIC_UUID_NEW2 = "6E400002-B5A3-F393-E0A9-E50E24DCCA9E"; // Write
    private final static String GATT_CHARACTERISTIC_UUID_NEW3 = "fb1e4003-54ae-4a28-9f74-dfccb248601d"; //Read
    private final static String READ_CHARACTERISTIC_UUID_NEW3 = "fb1e4002-54ae-4a28-9f74-dfccb248601d"; // Write
    private final static String CLIENT_CHARACTERISTIC_CONFIGURATION = "00002902-0000-1000-8000-00805f9b34fb";
    private final static String ACTION_GATT_CONNECTED = "android-er.ACTION_GATT_CONNECTED";
    private final static String ACTION_GATT_DISCONNECTED = "android-er.ACTION_GATT_DISCONNECTED";
    private final static String ACTION_DEVICE_NOT_FOUND = "android-er.ACTION_DEVICE_NOT_FOUNT ";
    public static BluetoothDevice deviceFinal;
    private final Handler mHandler = new Handler();
    public int id = 0;
    public boolean btConnect = false;
    public boolean isCancellDrink = false;
    public Activity activity;
    public MyProgressDialog myProgressDialog;
    boolean connected = false;
    boolean fastMode = false;
    private DeviceScanCallback deviceScanCallback;
    LeManagerCallbacks bleManagerCallback = new LeManagerCallbacks() {

        @RequiresApi(api = Build.VERSION_CODES.P)
        @Override
        public void onDeviceConnected(@NonNull BluetoothDevice device) {
            super.onDeviceConnected(device);
            new ConnectionReceiver().notifyStatus(true);
        }

        @Override
        public void onDeviceReady(@NonNull BluetoothDevice device) {
            super.onDeviceReady(device);
            connected = true;

            /*if (isSendMessage) {
                byte[] byteArray = message.getBytes();
                sendData(byteArray);
            }*/
        }

        @Override
        public void onDeviceConnecting(@NonNull BluetoothDevice device) {
            super.onDeviceConnecting(device);
            connected = false;
        }

        @Override
        public void onDeviceDisconnecting(@NonNull BluetoothDevice device) {
            super.onDeviceDisconnecting(device);
            connected = false;
            new ConnectionReceiver().notifyStatus(false);
        }

        @RequiresApi(api = Build.VERSION_CODES.P)
        @Override
        public void onDeviceDisconnected(@NonNull BluetoothDevice device) {
            super.onDeviceDisconnected(device);
            connected = false;
            new ConnectionReceiver().notifyStatus(false);
        }

        @RequiresApi(api = Build.VERSION_CODES.P)
        @Override
        public void onLinkLossOccurred(@NonNull BluetoothDevice device) {
            super.onLinkLossOccurred(device);
            connected = false;
            new ConnectionReceiver().notifyStatus(false);
        }

        @Override
        public void onError(@NonNull BluetoothDevice device, @NonNull String message, int errorCode) {
            super.onError(device, message, errorCode);
            connected = false;
        }
    };
    private String deviceName;
    private String machineName;

    private final BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            final String action = intent.getAction();

            if (action != null && action.equals(BluetoothDevice.ACTION_FOUND)) {
                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);

                if (activity == null) {
                    return;
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                        return;
                    }
                }


                //check device name
                System.out.println("NewDevice2=" + device);
                System.out.println("NewDevice1=" + device.getName());
                System.out.println("NewDevice3=" + whichDeviceSelect);

                if (device != null && device.getName() != null) {
                    deviceName = device.getName();
                    Log.e("TAG", "onReceive: deviceName " + deviceName);
                    String bt_target_name0 = "barsys_";
                    String bt_target_name1 = "barsys_c";
                    String bt_target_name = "barsys_c";
                    String bt_target_name2 = "barsys_c";
                    String bt_target_name3 = "barsys_c";
                    if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                        bt_target_name0 = "barsys_360";
                        bt_target_name = "barsys_360";
                        bt_target_name1 = "barsys360";
                        bt_target_name2 = "basys_360";
                        bt_target_name3 = "Barsys_CSTB1000TestShailendra";
                    }
                    if (deviceName != null) {
                        //Toast.makeText(activity, "name " + name, Toast.LENGTH_SHORT).show();
                        //                        if (deviceName.toUpperCase().contains(bt_target_name1.toUpperCase())
//                                ||deviceName.toUpperCase().contains(bt_target_name.toUpperCase())
//                                || deviceName.toUpperCase().contains(bt_target_name2.toUpperCase())
//                                || deviceName.toUpperCase().contains("Barsys_360BN".toUpperCase()))

                        //Removed the stattic name check from the condition
//                        if (deviceName.toUpperCase().contains(bt_target_name1.toUpperCase())
//                                ||deviceName.toUpperCase().contains(bt_target_name.toUpperCase())
//                                || deviceName.toUpperCase().contains(bt_target_name2.toUpperCase())) {
                        if ((deviceName.toUpperCase().contains(bt_target_name0.toUpperCase()) && !deviceName.toUpperCase().contains("360")) || deviceName.toUpperCase().contains(bt_target_name1.toUpperCase()) || deviceName.toUpperCase().contains(bt_target_name.toUpperCase()) || deviceName.toUpperCase().contains(bt_target_name2.toUpperCase()) || deviceName.toUpperCase().contains(bt_target_name3.toUpperCase())) {
                            if (!hashMap.containsKey(deviceName)) {
                                BLEdevice blEdevice = new BLEdevice(device, device.getName());
                                if (intent.getSerializableExtra(BluetoothDevice.EXTRA_RSSI) != null) {
                                    Short s = (Short) intent.getSerializableExtra(BluetoothDevice.EXTRA_RSSI);
                                    if (s != null) {
                                        blEdevice.rssi = s;
                                    }
                                }
                                hashMap.put(device.getName(), blEdevice);
                                Log.e("checkBluetoothFunction", "deviceFound: ");
                                Log.e("checkBluetoothFunction", "deviceFound: " + hashMap.size());
                                Log.e("checkBluetoothFunction", "deviceFound: " + (activity.isDestroyed())); // false
                                Log.e("checkBluetoothFunction", "deviceFound: " + (activity.getFragmentManager() != null)); // true

                                if (hashMap.size() > 0) {
                                    Log.e("TAG", "onReceive:1= " + (!activity.isDestroyed() && activity.getFragmentManager() != null));
                                    if (!activity.isDestroyed() && activity.getFragmentManager() != null) {
                                        Log.e("checkBluetoothFunction", "deviceFound: in==");
                                        if (activity instanceof HomeActivity) {
                                            if (!isSearchDialogCancel) {
                                                Log.e("checkBluetoothFunction", "deviceAdded1: ");
                                                ((HomeActivity) activity).openDialog2(hashMap);
                                            }
                                        } else if (activity instanceof RecipeActivity) {
                                            if (!isSearchDialogCancel) {
                                                Log.e("checkBluetoothFunction", "deviceAdded2: ");
                                                ((RecipeActivity) activity).openDialog2(hashMap);
                                            }
                                        } else if (activity instanceof MixDetailsActivity) {
                                            if (!isSearchDialogCancel) {
                                                Log.e("checkBluetoothFunction", "deviceAdded3: ");
                                                ((MixDetailsActivity) activity).openDialog2(hashMap);
                                            }
                                        } else if (activity instanceof BarsActivity) {
                                            if (!isSearchDialogCancel) {
                                                Log.e("checkBluetoothFunction", "deviceAdded4: ");
                                                ((BarsActivity) activity).openDialog2(hashMap);
                                            }
                                        } else if (activity instanceof CrowdFavoritesListActivity) {
                                            if (!isSearchDialogCancel) {
                                                Log.e("checkBluetoothFunction", "deviceAdded5: ");
                                                ((CrowdFavoritesListActivity) activity).openDialog2(hashMap);
                                            }
                                        } else if (activity instanceof MixologistActivity) {
                                            if (!isSearchDialogCancel) {
                                                Log.e("checkBluetoothFunction", "deviceAdded6: ");
                                                ((MixologistActivity) activity).openDialog2(hashMap);
                                            }
                                        } else if (activity instanceof MyFavoritesActivity) {
                                            if (!isSearchDialogCancel) {
                                                Log.e("checkBluetoothFunction", "deviceAdded7: ");
                                                ((MyFavoritesActivity) activity).openDialog2(hashMap);
                                            }
                                        } else if (activity instanceof MedyoRecipeActivity) {
                                            if (!isSearchDialogCancel) {
                                                ((MedyoRecipeActivity) activity).openDialog2(hashMap);
                                            }
                                        }
                                    }
                                }

                                // Get the UUIDs associated with the device
                                ParcelUuid[] uuids = device.getUuids();
                                if (uuids != null) {
                                    for (ParcelUuid uuid : uuids) {
                                        Log.d("BluetoothActivity", "UUID: " + uuid.toString());
                                    }
                                }
                            }
                        }
                    }

                }
            }
            if (action != null && action.equals(BluetoothAdapter.ACTION_DISCOVERY_STARTED)) {
                hashMap.clear();
                isSearchWorking = true;
            }
            if (action != null && action.equals(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)) {
                isSearchWorking = false;
                //bluetoothadapter.cancelDiscovery();
                if (hashMap.size() > 0) {

                    dismissProgressDialog();

                    if (!activity.isDestroyed() && activity.getFragmentManager() != null) {
                        if (hashMap.size() > 0) {
                           /* if (activity instanceof HomeActivity) {
                                if (!isSearchDialogCancel) {
                                    ((HomeActivity) activity).openDialog2(hashMap);
                                }
                            }*/
                        } else {
                            activity.sendBroadcast(new Intent().setAction(ACTION_DEVICE_NOT_FOUND));

                            activity.runOnUiThread(() -> {
                                /*if (!isSearchDialogCancel) {
                                    if (activity instanceof HomeActivity) {
                                        ((HomeActivity) activity).dismissSearchDialog();
                                    } else if (activity instanceof RecipeActivity) {
                                        ((RecipeActivity) activity).dismissSearchDialog();
                                    }
                                    dismissProgressDialog();
                                    Toast.makeText(activity, activity.getResources().getString(R.string.str_no_device_found), Toast.LENGTH_SHORT).show();
                                }*/

                            });
                        }
                    }
                } else {
                    activity.sendBroadcast(new Intent().setAction(ACTION_DEVICE_NOT_FOUND));

                    activity.runOnUiThread(() -> {
                        if (!isSearchDialogCancel) {
                          /*  if (activity instanceof HomeActivity) {
                                ((HomeActivity) activity).dismissSearchDialog();
                            } else if (activity instanceof RecipeActivity) {
                                ((RecipeActivity) activity).dismissSearchDialog();
                            }
                            dismissProgressDialog();
                            Toast.makeText(activity, activity.getResources().getString(R.string.str_no_device_found), Toast.LENGTH_SHORT).show();*/
                        }
                    });
                }
            }
        }
    };
    private BluetoothGatt connectedGatt;
    private BluetoothGatt gatt1;
    private BluetoothGattCharacteristic writeCharacteristic;
    private BluetoothAdapter bluetoothadapter;
    private BluetoothGattCharacteristic readCharacteristic;
    private final BluetoothGattCallback mGattCallback = new BluetoothGattCallback() {
        @Override
        public void onConnectionStateChange(final BluetoothGatt gatt, final int status, final int newState) {
            if (activity == null) {
                return;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                    return;
                }
            }
            switch (newState) {
                case BluetoothProfile.STATE_CONNECTED:
                    Log.d("TAG", "State Connected : " + whichDeviceSelect);
                    btConnect = true;
                    activity.runOnUiThread(() -> {
            //            dismissProgressDialog();
                        if (whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
                            machineName = gatt.getDevice().getName();
                            Log.e("TAG", "onConnectionStateChange: " + machineName);
                            Log.e("TAG", "onConnectionStateChange: " + (machineName.toUpperCase().contains("barsys_".toUpperCase()) && !machineName.toUpperCase().contains("360")));

                            if ((machineName.toUpperCase().contains("barsys_".toUpperCase())
                                    && !machineName.toUpperCase().contains("360"))
                                    || machineName.toUpperCase().contains("barsys_C".toUpperCase())
                                    || machineName.toUpperCase().contains("barsys_CST2SN".toUpperCase())
                                    || machineName.toUpperCase().contains("barsys_CST2BN".toUpperCase())) {
                                if (activity instanceof HomeActivity) {
                                    ((HomeActivity) activity).saveDeviceNameCoaster(machineName.trim());
                                    ((HomeActivity) activity).updateViewPagerForControlCenter();
                                    ((HomeActivity) activity).onboardingCoaster();
                                } else if (activity instanceof RecipeActivity) {
                                    ((RecipeActivity) activity).saveDeviceNameCoaster(machineName.trim());
                                }
                                String coaster_barsys_ = "BARSYS_";
                                String coaster_barsys_c = "BARSYS_C";
                                String coaster_series_st2 = "ST2";
                                String coaster_series_ch2b = "CH2B";
                                String coaster_series_ch2s = "CH2S";
                                String coaster_barsys_contains_BN = "CST2BN";
                                String coaster_barsys_contains_SN = "CST2SN";
                                String coaster_barsys_contains_CH2BN = "CH2BN";
                                String coaster_barsys_contains_CH2SN = "CH2SN";
                                String coaster_barsys_test = "BARSYS_CSTB1000TESTSHAILENDRA";
                                Log.e("TAG", "onConnectionStateChange:== " + machineName);
                                if (activity instanceof HomeActivity){
                                    if (machineName.toUpperCase().contains(coaster_barsys_.toUpperCase()))
                                    {
                                        Log.e("TAG", "onConnectionStateChange1:== "+machineName );

//                                                      || machineName.toUpperCase().contains(coaster_series_ch2s)
//                                        ||machineName.toUpperCase().contains(coaster_barsys_test)
//                                        ||machineName.toUpperCase().contains(coaster_series_ch2b)
//                                        || machineName.toUpperCase().contains(coaster_series_st2)

                                        if ((machineName.toUpperCase().contains(coaster_barsys_.toUpperCase()) && !machineName.toUpperCase().contains("360"))
                                                && !(machineName.toUpperCase().contains(coaster_barsys_contains_BN)
                                                       || machineName.toUpperCase().contains(coaster_barsys_contains_SN)
                                                       || machineName.toUpperCase().contains(coaster_barsys_contains_CH2BN)
                                                       || machineName.toUpperCase().contains(coaster_barsys_contains_CH2SN))) {
                                            if (machineName.toUpperCase().contains(coaster_series_ch2s)
                                                    || machineName.toUpperCase().contains(coaster_barsys_test)
                                                    || machineName.toUpperCase().contains(coaster_series_ch2b)
                                                    || machineName.toUpperCase().contains(coaster_series_st2)) {
                                                Log.e("TAG", "onConnectionStateChange=machineName: "+machineName );
                                                ((HomeActivity) activity).changeDeviceNameDialog(machineName,"");
                                            }else {
                                                ((HomeActivity) activity).verifyOldDeviceNameAPI(machineName, (isSuccess, deviceName) -> {
                                                    if (isSuccess) {
                                                        ((HomeActivity) activity).changeDeviceNameDialog(machineName, deviceName);
                                                    } else {
                                                        Toast.makeText(activity,"A valid coaster device was not detected", Toast.LENGTH_SHORT).show();
                                                    }
                                                    return null;
                                                });
                                            }
                                        }
                                    }
                                }
                                Toast.makeText(activity, Html.fromHtml("<font color='#FF8F7B'><b>" + activity.getResources().getString(R.string.str_connected_to_coaster) + "</b></font>"), Toast.LENGTH_SHORT).show();
                               UserNewEventService.INSTANCE.deviceConnectedAnalyticsEvent(activity,machineName,"Barsys Coaster");

                            if (!(activity instanceof HomeActivity)) {
                                    Intent intent = new Intent(activity, HomeActivity.class);
                                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    activity.startActivity(intent);
                                } else {
                                    ((HomeActivity) activity).refreshCraft();
                                }
                            }
//                            Toast.makeText(activity, activity.getResources().getString(R.string.str_connected_to_coaster), Toast.LENGTH_SHORT).show();
                            //Constants.INSTANCE.openFlutterCode("only_coaster",activity);
                        } else if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                            String machineName = gatt.getDevice().getName();
                            if (machineName.toUpperCase().contains("barsys_360".toUpperCase())
                                    || machineName.toUpperCase().contains("barsys360".toUpperCase())
                                    || machineName.toUpperCase().contains("Barsys_360BN".toUpperCase())
                                    || machineName.toUpperCase().contains("BARSYS_360WN".toUpperCase())) {
                                if (activity instanceof HomeActivity) {
                                    ((HomeActivity) activity).saveDeviceName360(machineName.trim());
                                    ((HomeActivity) activity).updateViewPagerForStation();
                                    ((HomeActivity) activity).updateViewPagerForControlCenter();
                                    ((HomeActivity) activity).onboarding360();
                                } else if (activity instanceof RecipeActivity) {
                                    ((RecipeActivity) activity).saveDeviceName360(machineName.trim());
                                }
                            }
                            if (activity instanceof HomeActivity) {
                                if (!(machineName.toUpperCase().contains("BARSYS_360BN") || machineName.toUpperCase().contains("BARSYS_360WN"))) {
                                    ((HomeActivity) activity).changeDeviceNameDialog(machineName, "");
                                }
                            }
                            //Constants.INSTANCE.openFlutterCode("only_360",activity);
                            Toast.makeText(activity, Html.fromHtml("<font color='#FF8F7B'><b>" + activity.getResources().getString(R.string.str_connected_to_barsys360) + "</b></font>"), Toast.LENGTH_SHORT).show();
                            UserNewEventService.INSTANCE.deviceConnectedAnalyticsEvent(activity,machineName,"Barsys 360");
//                            Toast.makeText(activity, activity.getResources().getString(R.string.str_connected_to_barsys360), Toast.LENGTH_SHORT).show();
                            if (!(activity instanceof HomeActivity)) {
                                Intent intent = new Intent(activity, HomeActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                activity.startActivity(intent);
                            } else {
                                ((HomeActivity) activity).refreshCraft();
                            }
                        }
                        callForegroundMethod();
                        /*if (activity instanceof HomeActivity) {
                            ((HomeActivity) activity).updateBluetoothIcon();
                            if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                                ((HomeActivity) activity).checkMachineExistence(activity, Config.Companion.getPrefString(Constants.deviceName360), Constants.FreeMixOrderCall);
                            }
                        } else if (activity instanceof RecipeActivity) {
                            ((RecipeActivity) activity).setBluetoothIcon();
                            if (whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
                                ((RecipeActivity) activity).checkMachineExistence(activity, Config.Companion.getPrefString(Constants.deviceName360), Constants.FreeMixOrderCall);
                            }
                        }*/
                    });

                    String machineNumber = gatt.getDevice().getAddress();
                    String machineName = gatt.getDevice().getName();
                    Interchange.setConnectedDevice(gatt.getDevice());
                    Interchange.setMachineNumberConnected(machineNumber);
                    Interchange.setMachineName(machineName);
                    gatt.discoverServices();
                    break;
                case BluetoothProfile.STATE_DISCONNECTED:
                    btConnect = false;
                    activity.runOnUiThread(() -> {
                        Log.d("TAG", "State Disconnected : " + whichDeviceSelect);
                        if (whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
                            if (!activity.isDestroyed()) {
                                if (activity instanceof HomeActivity) {
                                    whichDeviceSelect = -1;
                                    ((HomeActivity) activity).updateViewPagerForControlCenter();
                                }
                                Toast.makeText(activity, Html.fromHtml("<font color='#FF8F7B'><b>" + activity.getResources().getString(R.string.str_disconnected_from_coaster) + "</b></font>"), Toast.LENGTH_SHORT).show();
                            }
                        } else if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                            if (!activity.isDestroyed()) {
                                whichDeviceSelect = -1;
                                if (activity instanceof HomeActivity) {
                                    ((HomeActivity) activity).updateViewPagerForMyBar();
                                }
                                Toast.makeText(activity, Html.fromHtml("<font color='#FF8F7B'><b>" + activity.getResources().getString(R.string.str_disconnected_from_barsys360) + "</b></font>"), Toast.LENGTH_SHORT).show();
                            }
                        }

                        try {
                            if (bleManager != null) {
                                bleManager.disconnect().enqueue();
                            }
                            if (Constants.INSTANCE.getDeviceDisconnectByUser() != 1) {
                                UserNewEventService.INSTANCE.deviceConnectionLostAnalyticsEvent(
                                        activity
                                );
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        if (activity != null && !activity.isDestroyed() && activity instanceof PouringActivity) {
                            ((PouringActivity) activity).sendCommand("BluetoothDisconnect");
                        } else if (activity != null && !activity.isDestroyed() && activity instanceof StationCleanAndFlushActivity) {
                            ((StationCleanAndFlushActivity) activity).sendCommand("BluetoothDisconnect");
                        }

                        if (activity instanceof HomeActivity) {
                            ((HomeActivity) activity).updateBluetoothIcon();
                        } else if (activity instanceof RecipeActivity) {
                            ((RecipeActivity) activity).setBluetoothIcon();
                        }
                    });

                    Interchange.setMachineNumberConnected(null);
                    Interchange.setConnectedDevice(null);
                    if (gatt1 != null) gatt1.close();
                    gatt.close();
                    activity.sendBroadcast(new Intent().setAction(ACTION_GATT_DISCONNECTED));

                    break;

                default:
                    Log.e("gattCallback", "STATE_OTHER");
            }
        }

        @Override
        public void onServicesDiscovered(BluetoothGatt gatt, int status) {

            if (activity == null) {
                return;
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                    return;
                }
            }

            List<BluetoothGattService> services = gatt.getServices();
            Log.i("onServicesDiscovered", services.toString());

            BluetoothGattService foundService = gatt.getService(UUID.fromString(GATT_SERVICE_UUID));
            if (foundService == null) {
                foundService = gatt.getService(UUID.fromString(GATT_SERVICE_UUID_NEW));
            }

            if (foundService == null) {
                foundService = gatt.getService(UUID.fromString(GATT_SERVICE_UUID_NEW2));
            }

            if (foundService == null) {
                foundService = gatt.getService(UUID.fromString(GATT_SERVICE_UUID_NEW3));
            }

            if (foundService == null) {
                disconnectble(activity);
            } else {
                writeCharacteristic = foundService.getCharacteristic(UUID.fromString(GATT_CHARACTERISTIC_UUID));
                if (writeCharacteristic == null) {
                    readCharacteristic = foundService.getCharacteristic(UUID.fromString(READ_CHARACTERISTIC_UUID_NEW));
                    writeCharacteristic = foundService.getCharacteristic(UUID.fromString(GATT_CHARACTERISTIC_UUID_NEW));
                }

                if (writeCharacteristic == null) {
                    readCharacteristic = foundService.getCharacteristic(UUID.fromString(GATT_CHARACTERISTIC_UUID_NEW2));
                    writeCharacteristic = foundService.getCharacteristic(UUID.fromString(READ_CHARACTERISTIC_UUID_NEW2));
                }

                if (writeCharacteristic == null) {
                    readCharacteristic = foundService.getCharacteristic(UUID.fromString(GATT_CHARACTERISTIC_UUID_NEW3));
                    writeCharacteristic = foundService.getCharacteristic(UUID.fromString(READ_CHARACTERISTIC_UUID_NEW3));
                }

                if (writeCharacteristic == null) {
                    disconnectble(activity);
                } else {
                    BluetoothGattDescriptor descriptor;
                    if (readCharacteristic != null && readCharacteristic.getDescriptors().size() > 0) {
                        gatt.setCharacteristicNotification(readCharacteristic, true);
                    } else {
                        gatt.setCharacteristicNotification(writeCharacteristic, true);
                    }
                    descriptor = readCharacteristic.getDescriptor(UUID.fromString(CLIENT_CHARACTERISTIC_CONFIGURATION));

                    try {
                        descriptor.setValue(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    try {
                        gatt.writeDescriptor(descriptor);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    gatt1 = gatt;
                    activity.sendBroadcast(new Intent().setAction(ACTION_GATT_CONNECTED));
                }
            }
        }

        @Override
        public void onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
            Log.i("onCharacteristicRead", characteristic.toString());
        }

        @Override
        public void onCharacteristicWrite(BluetoothGatt gatt, final BluetoothGattCharacteristic characteristicReturn, int status) {
            super.onCharacteristicWrite(gatt, characteristicReturn, status);
        }

        @Override
        public void onCharacteristicChanged(final BluetoothGatt gatt, final BluetoothGattCharacteristic characteristic) {
            super.onCharacteristicChanged(gatt, characteristic);

            final byte[] rawValues = characteristic.getValue();
            String message = convert(rawValues).replaceAll("([\\r\\n\\t])", "");

            StringBuilder reponsebuilder = new StringBuilder();
            for (byte value : rawValues) {
                reponsebuilder.append(Integer.toHexString(Integer.parseInt(String.valueOf(value)))).append(", ");
            }

            /*String[] responseByteArray = reponsebuilder.toString().trim().split(",");
            String[] responseStringArray = message.split(",");*/
            Log.e("checkMsgForCoaster", ": " + message);

            String[] parts = message.split(",");

            if (message.equalsIgnoreCase("200,401")) {
                mHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        BarsysApplication.drinkStarted = false;
                    }
                }, 2000);

            } else if (parts[0].equals("222") && parts[1].equals("209") && parts[parts.length - 1].equals("d")) {
                if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                    if (activity instanceof PouringActivity) {
                        Log.e("checkMsgForCoaster", "PouringActivity: complete ");
                        ((PouringActivity) activity).updateToStationQuantity(message);
                    }
                }
            } else if (parts[0].equals("222") && parts[1].equals("224") && parts[parts.length - 1].equals("d")) {
                if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                    if (activity instanceof PouringActivity) {
                        Log.e("checkMsgForCoaster", "PouringActivity: cancel ");
                        //  ((PouringActivity) activity).updateToStationQuantity(message);
                    }
                }
            }

            if (activity instanceof PouringActivity) {
                ((PouringActivity) activity).setReadData(message);
            } else if (activity instanceof StationCleanAndFlushActivity) {
                ((StationCleanAndFlushActivity) activity).setReadData(message);
            }
            Log.d(BarsysTAG, message);
        }

        @Override
        public void onReliableWriteCompleted(BluetoothGatt gatt, int status) {
            super.onReliableWriteCompleted(gatt, status);

        }

        @Override
        public void onMtuChanged(BluetoothGatt gatt, int mtu, int status) {
            super.onMtuChanged(gatt, mtu, status);
        }
    };
    private boolean isReceiverRegistered = false;

    @SuppressLint("MissingPermission")
    public void scanLeDeviceNew(boolean enable, BluetoothAdapter bluetoothAdapter, Activity activity, int SCAN_PERIOD) {
        //hashMap.clear();

        if (activity == null) {
            return;
        }

        this.activity = activity;
        if (this.bluetoothadapter == null) {
            this.bluetoothadapter = bluetoothAdapter;
        }
        if (this.bluetoothadapter.isDiscovering()) {
            this.bluetoothadapter.cancelDiscovery();
            Log.e("checkBluetoothFunction", "cancelDiscover: ");
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        if (enable) {
            /*mHandler.postDelayed(() -> {
                 bluetoothadapter.cancelDiscovery();
                if (hashMap.size() > 0) {

                    dismissProgressDialog();

                    if (!activity.isDestroyed() && activity.getFragmentManager() != null) {
                            if (hashMap.size() > 0) {
                                if (activity instanceof HomeActivity){
                                    ((HomeActivity)activity).openDialog2(hashMap);
                                }
                            } else {
                                activity.sendBroadcast(new Intent().setAction(ACTION_DEVICE_NOT_FOUND));

                                activity.runOnUiThread(() -> {
                                    if (activity instanceof HomeActivity){
                                        ((HomeActivity)activity).dismissSearchDialog();
                                    }
                                    dismissProgressDialog();
                                    Toast.makeText(activity, "No device found", Toast.LENGTH_SHORT).show();
                                });
                            }
                    }
                } else {
                    activity.sendBroadcast(new Intent().setAction(ACTION_DEVICE_NOT_FOUND));

                    activity.runOnUiThread(() -> {
                        if (activity instanceof HomeActivity){
                            ((HomeActivity)activity).dismissSearchDialog();
                        }
                        dismissProgressDialog();
                        Toast.makeText(activity, "No device found", Toast.LENGTH_SHORT).show();
                    });
                }
            }, SCAN_PERIOD);*/
            mHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (!BLservice.this.bluetoothadapter.isDiscovering()) {
                        BLservice.this.bluetoothadapter.startDiscovery();
                        Log.e("checkBluetoothFunction", "startAgain: ");
                        if (!isReceiverRegistered) {
                            Log.e("checkBluetoothFunction", "callBroadCast: ");
                            IntentFilter discoverDevicesIntent = new IntentFilter(BluetoothDevice.ACTION_FOUND);
                            discoverDevicesIntent.addAction(BluetoothAdapter.ACTION_DISCOVERY_STARTED);
                            discoverDevicesIntent.addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED);

                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                activity.registerReceiver(mBroadcastReceiver, discoverDevicesIntent, Context.RECEIVER_EXPORTED);
                            } else {
                                activity.registerReceiver(mBroadcastReceiver, discoverDevicesIntent);
                            }
                            isReceiverRegistered = true;
                        }

                    }
                }
            }, 100);
        } else {
            bluetoothadapter.cancelDiscovery();
        }
    }

    void connectToDevice(BluetoothDevice device, Activity activity) {

        if (activity == null) {
            return;
        }

        this.activity = activity;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }
        try {
            connectedGatt = device.connectGatt(activity, false, mGattCallback);
            SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(activity);
            pref.edit().putString("pref_remote_mac_address", deviceFinal.getAddress()).apply();
        } catch (Exception e) {
            Log.e("TAG", "connectToDevice: " + e.getMessage());
        }


        //bluetoothadapter.getRemoteDevice(deviceFinal.getAddress()).createBond();

        if (!activity.isDestroyed() && activity instanceof PouringActivity) {
            ((PouringActivity) activity).sendCommand("Bluetooth");
        } else if (!activity.isDestroyed() && activity instanceof StationCleanAndFlushActivity) {
            ((StationCleanAndFlushActivity) activity).sendCommand("Bluetooth");
        }
        Intent intent = new Intent();
        intent.setAction("barsys.coaster.connected");
        activity.sendBroadcast(intent);

        if (isFromDeepLinks) {
            if (!activity.isDestroyed() && activity instanceof HomeActivity) {
                isFromDeepLinks = false;
                ((HomeActivity) activity).checkForDeepLink(deepLinkStr);
            }
        }
        //Air ship Tag
        if (!activity.isDestroyed() && activity instanceof HomeActivity) {
            if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                ((HomeActivity) activity).assignChannelTagGroup("360");
            } else {
                ((HomeActivity) activity).assignChannelTagUser("coaster");
                ((HomeActivity) activity).assignChannelTagGroup("coaster");
            }
            ((HomeActivity) activity).trackEvent();
        }
    }

    public boolean disconnectble(Activity activity) {
        if (activity == null) {
            return false;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        if (connectedGatt != null) {
            connectedGatt.disconnect();
            btConnect = false;

            Intent intent = new Intent();
            intent.setAction("barsys.coaster.disconnected");
            activity.sendBroadcast(intent);
        }

        return true;
    }

    private String convert(byte[] data) {
        StringBuilder sb = new StringBuilder(data.length);
        for (byte datum : data) {
            if (datum > 0) sb.append((char) datum);
        }
        return sb.toString();
    }

    public void sendMessage(String CHARACTERS) {
        BluetoothGattCharacteristic characteristic = writeCharacteristic;

        if (characteristic != null) {
            generateChunksNew(characteristic, CHARACTERS);
        }
    }

    private void generateChunksNew(BluetoothGattCharacteristic characteristic, String ss) {
        if (activity == null) {
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        if (characteristic == null) {
            disconnectble(activity);
        } else {

            if (ss.equalsIgnoreCase("202")) {

                byte[] bytes = new byte[ss.length()];
                byte[] bytess = ss.getBytes();
                int countSize = 0;
                for (byte b : bytess) {
                    bytes[countSize] = b;
                    countSize = countSize + 1;
                }

                characteristic.setValue(bytes);
            } else {
                String[] array = ss.split(",");
                int size = 0;
                for (String value : array) {
                    size += value.length();
                }

                byte[] commnaBytesL = ",".getBytes();
                size = size + (14 * commnaBytesL.length);

                byte[] bytes = new byte[size];
                int countSize = 0;
                for (int i = 0; i < array.length; i++) {
                    String s = array[i];
                    byte[] bytess = s.getBytes();

                    for (byte b : bytess) {
                        bytes[countSize] = b;
                        countSize = countSize + 1;
                    }

                    if ((i + 1) != array.length) {
                        byte[] commnaBytes = ",".getBytes();
                        for (byte b : commnaBytes) {
                            bytes[countSize] = b;
                            countSize = countSize + 1;
                        }
                    }
                }
                characteristic.setValue(bytes);
            }

            gatt1.writeCharacteristic(characteristic);
        }
    }

    private void dismissProgressDialog() {
        if (activity == null) {
            return;
        }
        if (!activity.isDestroyed() && myProgressDialog != null && myProgressDialog.isShowing()) {
            try {
                myProgressDialog.dismiss();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onDataReceived(@NonNull Data data) {
        final byte[] rawValues = data.getValue();
        /*String message = "";
        if (rawValues != null) {
            message = convert(rawValues).replaceAll("([\\r\\n\\t])", "");
        }*/

        StringBuilder reponsebuilder = new StringBuilder();
        if (rawValues != null) {
            for (byte value : rawValues) {
                reponsebuilder.append(Integer.toHexString(Integer.parseInt(String.valueOf(value)))).append(", ");
            }
        }

        /*if (activity instanceof MakeDrinkActivity){
            ((MakeDrinkActivity) activity ).setReadData(message);
        }else if(activity instanceof BaseActivity){
            ((BaseActivity)activity).logMessage(message);
        }*/
    }

    private void callForegroundMethod() {
        bleManager = new LEManager(activity);
        bleManager.setGattCallbacks(bleManagerCallback);
        String connectedDevice = Config.Companion.getPrefStringDefValueNull(Constants.connectedDevice);
        if (connectedDevice != null) {
            deviceFinal = bluetoothadapter.getRemoteDevice(connectedDevice);
        }
        bleManager.connect(BLservice.deviceFinal).enqueue();
        DataReceiver.Companion.bindListener(this);

        if (isSendMessage) {
            byte[] byteArray = message.getBytes(StandardCharsets.UTF_8);
            sendData(byteArray);
        }
    }

    private Boolean sendData(byte[] data) {
        // Send data implementation
        if (bleManager != null) {
            BarsysApplication.drinkStarted = true;
            return ((LEManager) bleManager).writeBytes(fastMode, data);
        } else {
            return false;
        }
    }

    public void startCommand() {
        if (isSendMessage && connected) {
            byte[] byteArray = message.getBytes();
            sendData(byteArray);
        }
    }

    // Getter method for name
    public String getName() {
        return deviceName;
    }

    public String getMachineName() {
        return machineName;
    }

    public interface DeviceScanCallback {
        void onDeviceFound(HashMap<String, BLEdevice> devices);
    }

    public void setDeviceScanCallback(DeviceScanCallback callback) {
        this.deviceScanCallback = callback;
    }
}