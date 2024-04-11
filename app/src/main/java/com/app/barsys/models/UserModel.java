package com.app.barsys.models;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity (tableName = "user")
public class UserModel implements Parcelable {

    @PrimaryKey
    public int id;

    @ColumnInfo (name = "username")
    public String username;

    @ColumnInfo (name = "email")
    public String email;

    @ColumnInfo (name = "password")
    public String password;

    @ColumnInfo (name = "usertype")
    public int usertype;

    @ColumnInfo (name = "hasHardware")
    public int hasHardware;

    @Ignore
    public String phone_number;

    @Ignore
    public String dateOfBirth;

    public UserModel(String username, String email, String password, int usertype, int hasHardware) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.usertype = usertype;
        this.hasHardware = hasHardware;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.id);
        dest.writeString(this.username);
        dest.writeString(this.email);
        dest.writeString(this.password);
        dest.writeInt(this.usertype);
        dest.writeInt(this.hasHardware);
        dest.writeString(this.phone_number);
        dest.writeString(this.dateOfBirth);
    }

    public void readFromParcel(Parcel source) {
        this.id = source.readInt();
        this.username = source.readString();
        this.email = source.readString();
        this.password = source.readString();
        this.usertype = source.readInt();
        this.hasHardware = source.readInt();
        this.phone_number = source.readString();
        this.dateOfBirth = source.readString();
    }

    protected UserModel(Parcel in) {
        this.id = in.readInt();
        this.username = in.readString();
        this.email = in.readString();
        this.password = in.readString();
        this.usertype = in.readInt();
        this.hasHardware = in.readInt();
        this.phone_number = in.readString();
        this.dateOfBirth = in.readString();
    }

    public static final Creator<UserModel> CREATOR = new Creator<UserModel>() {
        @Override
        public UserModel createFromParcel(Parcel source) {
            return new UserModel(source);
        }

        @Override
        public UserModel[] newArray(int size) {
            return new UserModel[size];
        }
    };
}
