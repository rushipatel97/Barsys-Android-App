package com.app.barsys.models;

public class PushModel {

    //0=>Android, 1=>iOS
    public int fk_user_id;
    public String authentication_token;
    public String deviceId;
    public String deviceType;
    public String apnsToken;

    public PushModel(int fk_user_id, String authentication_token, String deviceId, String deviceType, String apnsToken) {
        this.fk_user_id = fk_user_id;
        this.authentication_token = authentication_token;
        this.deviceId = deviceId;
        this.deviceType = deviceType;
        this.apnsToken = apnsToken;
    }
}
