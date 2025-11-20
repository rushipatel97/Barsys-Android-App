package com.app.barsys.bluetooth;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.app.barsys.R;
import com.app.barsys.utils.Config;
import com.app.barsys.utils.Constants;

import java.util.ArrayList;

public class AvailableMachineAdapter extends RecyclerView.Adapter<AvailableMachineAdapter.MyViewHolder> {

    private final ArrayList<BLEdevice> list;
    private final BLservice bLservice;
    private final Activity activity;
    private final AvailableMachinesDialog availableMachinesDialog;
    public Dialog dialog = null;

    public AvailableMachineAdapter(ArrayList<BLEdevice> list, BLservice bLservice,
                                   Activity activity, AvailableMachinesDialog availableMachinesDialog) {
        this.list = list;
        this.bLservice = bLservice;
        this.activity = activity;
        this.availableMachinesDialog = availableMachinesDialog;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_available_machines, parent, false);
        return new MyViewHolder(itemView);

    }

    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder holder, int position) {
        String name = list.get(position).name;
        if (name != null && list.get(position).bluetoothDevice.getAddress().equals(Interchange.getMachineNumberConnected())) {
            holder.textView.setTextColor(Color.parseColor("#0CE714"));
        } else {
            holder.textView.setTextColor(Color.parseColor("#FFFFFF"));
        }

        holder.textView.setText(name == null ? "Un-named" : name);
        holder.textView.setOnClickListener(view -> {
            if (bLservice.btConnect && list.get(holder.getAbsoluteAdapterPosition()).bluetoothDevice.getAddress().equals(Interchange.getMachineNumberConnected())) {
                bLservice.disconnectble(activity);
            } else {
                BLservice.deviceFinal = list.get(holder.getAbsoluteAdapterPosition()).bluetoothDevice;
                bLservice.connectToDevice(list.get(holder.getAbsoluteAdapterPosition()).bluetoothDevice, activity);
            }

            if (availableMachinesDialog != null) {
                availableMachinesDialog.dismiss();
            }

            if (dialog != null) {
                dialog.dismiss();
            }
        });
    }

    @Override
    public int getItemCount() {
        if (list == null) {
            return 0;
        }
        return list.size();
    }

    static class MyViewHolder extends RecyclerView.ViewHolder {

        private final TextView textView;

        MyViewHolder(View view) {
            super(view);
            textView = view.findViewById(R.id.textView);
        }
    }
}
