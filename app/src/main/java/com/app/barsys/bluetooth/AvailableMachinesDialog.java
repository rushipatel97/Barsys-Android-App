package com.app.barsys.bluetooth;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DialogFragment;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.app.barsys.R;

import java.util.ArrayList;
import java.util.HashMap;

public class AvailableMachinesDialog extends DialogFragment {

    public final static String ACTION_GATT_DISCONNECTED = "android-er.ACTION_GATT_DISCONNECTED";
    private ArrayList<BLEdevice> list;
    private BLservice bLservice;
    private Context context;
    private Activity activity;

    @SuppressLint("ValidFragment")
    public AvailableMachinesDialog(HashMap<String, BLEdevice> hashMap, Context context,
                                   BLservice bLservice, Activity activity) {
        this.activity = activity;
        this.context = context;
        this.bLservice = bLservice;

        list = new ArrayList<>();
        for (String key : hashMap.keySet()) {
            list.add(hashMap.get(key));
        }
    }

    public AvailableMachinesDialog() {

    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.layout_available_machines, container);
        RecyclerView recyclerView = view.findViewById(R.id.recyclerView);

        AvailableMachineAdapter adapter = new AvailableMachineAdapter(list, bLservice, activity, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(context));
        recyclerView.setAdapter(adapter);

        Button cancelButton = view.findViewById(R.id.cancelButton);
        ImageView crossImageView = view.findViewById(R.id.crossImageView);

        crossImageView.setOnClickListener(view1 -> dismiss());

        cancelButton.setOnClickListener(view12 -> {
            activity.sendBroadcast(new Intent().setAction(ACTION_GATT_DISCONNECTED));
            dismiss();
        });
        return view;
    }

    @Override
    public void dismiss() {
        super.dismiss();
    }
}