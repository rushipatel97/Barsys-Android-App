#if defined(ESP8266) || defined(ESP32) || defined(AVR)
#include <EEPROM.h>
#endif

#include <BLEDevice.h>
#include <BLEServer.h>
#include <BLEUtils.h>
#include <BLE2902.h>

// BLEServer *pServer = NULL;
static BLECharacteristic *pTxCharacteristic;
static BLECharacteristic *pRxCharacteristic;

#define SERVICE_UUID "6E400001-B5A3-F393-E0A9-E50E24DCCA9E"  // UART service UUID
#define CHARACTERISTIC_UUID_RX "6E400002-B5A3-F393-E0A9-E50E24DCCA9E"
#define CHARACTERISTIC_UUID_TX "6E400003-B5A3-F393-E0A9-E50E24DCCA9E"

//Flags
static bool deviceConnected = false;
static bool oldDeviceConnected = false;
bool blenamedone_flag = false;
bool reconnect = false;
bool datareci = false;
bool command_rec_flag = false;
bool blenamechangeflag = false;

//EEPROM ADDRESSES
const int blename_set_eepromAdress_flag = 6;
const int blename_set_eepromAdress = 131;

//Global Variables
const char *BLENAME = "BARSYS_BLE_TEST";
String MYBLENAME;
String incomingdata = "";
int Conv_RawData = 0;

class MyServerCallbacks : public BLEServerCallbacks {
    void onConnect(BLEServer *pServer) {
        deviceConnected = true;
    };

    void onDisconnect(BLEServer *pServer) {
        deviceConnected = false;
    }
};

class MyCallbacks : public BLECharacteristicCallbacks {
    void onWrite(BLECharacteristic *pCharacteristic) {
        std::string rxValue = pCharacteristic->getValue();

        incomingdata = rxValue.c_str();
        Serial.print("Data received by BLE Device: ");
        Serial.println(incomingdata);
        Conv_RawData = incomingdata.substring(0, 3).toInt();
    }
};

void setup() {
    Serial.begin(115200);
    Serial.println("Initiating Barsys_360_BLE_Test Code...");
    ble_init();
}

void loop() {
    command_check();
    check_connection();
}

//Function for inititating BLE Device
void ble_init(void) {
    //Fetching BLE device name from EEPROM
    // MYBLENAME = readStringFromEEPROM(blename_set_eepromAdress);
    // BLENAME = MYBLENAME.c_str();
    // Serial.print("BLE Name from EEPROM: ");
    // Serial.println(BLENAME);

    // Create the BLE Device
    BLEDevice::init(BLENAME);
    Serial.println(BLENAME);
    // Create the BLE Server
    BLEServer *pServer = BLEDevice::createServer();
    pServer->setCallbacks(new MyServerCallbacks());

    // Create the BLE Service
    BLEService *pService = pServer->createService(SERVICE_UUID);

    // Create a BLE Characteristic
    pTxCharacteristic = pService->createCharacteristic(CHARACTERISTIC_UUID_TX,
                                                       BLECharacteristic::PROPERTY_NOTIFY);
    pTxCharacteristic->addDescriptor(new BLE2902());
    BLECharacteristic *pRxCharacteristic = pService->createCharacteristic(CHARACTERISTIC_UUID_RX,
                                                                          BLECharacteristic::PROPERTY_WRITE |
                                                                          BLECharacteristic::PROPERTY_WRITE_NR);
    pRxCharacteristic->setCallbacks(new MyCallbacks());
    pTxCharacteristic->setCallbacks(new MyCallbacks());
    pTxCharacteristic->setNotifyProperty(true);
    pService->start();

    // Start advertising
    // pServer->getAdvertising()->start();
    // Serial.println("start advertising");
    // Serial.println("Waiting a client connection to notify...");
    BLEAdvertising *pAdvertising = BLEDevice::getAdvertising();
    pAdvertising->addServiceUUID(SERVICE_UUID);
    pAdvertising->setScanResponse(true);
    pAdvertising->setMinPreferred(0x06);  // functions that help with iPhone connections issue
    pAdvertising->setMinPreferred(0x12);
    BLEDevice::startAdvertising();
    // Serial.println("start advertising");
    // Serial.println("Waiting a client connection to notify...");
}

//Function for checking BLE device connection status
void check_connection(void) {
    //Disconnecting
    if (!deviceConnected && oldDeviceConnected) {
        // do stuff here on BLE disconnection
        Serial.println("BLE disconnected.");
        delay(500);  // give the bluetooth stack the chance to get things ready
        // pServer->startAdvertising();  // restart advertising to make device discoverable again
        BLEDevice::startAdvertising();
        Serial.println("Starting BLE advertising again!");
        Serial.println("Waiting for a client connection to notify...");
        oldDeviceConnected = deviceConnected;
    }

    //Connecting
    if (deviceConnected && !oldDeviceConnected) {
        // do stuff here on BLE connection
        Serial.println("BLE connected.");
        oldDeviceConnected = deviceConnected;
    }
}

//Function to perform action based on the received command
void command_check(void) {
    if (command_rec_flag == true) {
        if (Conv_RawData == 241) {  //Changing BLE device name
            Conv_RawData = 0;
            blenamechangeflag = true;
            blechange();
        } else if (incomingdata != "") {  //responding with the received command

            char datastring[100];
            incomingdata.toCharArray(datastring, 100);

            pTxCharacteristic->setValue("Received data: ");
            pTxCharacteristic->notify();
            pTxCharacteristic->setValue(datastring);
            pTxCharacteristic->notify();
            pTxCharacteristic->setValue("\n");
            pTxCharacteristic->notify();

            incomingdata = "";
        }
        // command_rec_flag = false;
    }
}

//Function for changing the BLE device name
void
blechange() {  //Function for changing the BLE Device Name (Default ESP32 if no name has been saved)
    int blelen = incomingdata.length();
    String BLName = incomingdata.substring(3, blelen + 1);
    byte len = BLName.length();
    EEPROM.write(blename_set_eepromAdress, len);

    for (int i = 0; i < len; i++) {
        EEPROM.write(blename_set_eepromAdress + 1 + i, BLName[i]);
    }
    EEPROM.commit();
    delay(1500);

    char bleNameString[100];
    BLName.toCharArray(bleNameString, 100);

    pTxCharacteristic->setValue("BLE device name changed successfully.");
    pTxCharacteristic->notify();
    pTxCharacteristic->setValue("\n");
    pTxCharacteristic->notify();
    pTxCharacteristic->setValue("BLE device name: ");
    pTxCharacteristic->notify();
    pTxCharacteristic->setValue(bleNameString);
    pTxCharacteristic->notify();

    blenamechangeflag = false;
}

String readStringFromEEPROM(int addrOffset) {
    int newStrLen = EEPROM.read(addrOffset);
    char data[newStrLen + 1];
    for (int i = 0; i < newStrLen; i++) {
        data[i] = EEPROM.read(addrOffset + 1 + i);
    }
    data[newStrLen] = '\0';
    return String(data);
}