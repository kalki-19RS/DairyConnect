package com.example.dairyconnect;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BroadcastCustomerAdapter
        extends RecyclerView.Adapter<BroadcastCustomerAdapter.ViewHolder> {

    private List<CustomerModel> customerList;
    private Set<String> selectedCustomerIds;

    public BroadcastCustomerAdapter(List<CustomerModel> customerList,
                                    Set<String> selectedCustomerIds) {
        this.customerList = customerList;
        this.selectedCustomerIds = selectedCustomerIds;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_broadcast_customer, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CustomerModel customer = customerList.get(position);

        String displayText =
                customer.getName() + " (" + customer.getEmail() + ")";
        holder.tvNameEmail.setText(displayText);

        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(
                selectedCustomerIds.contains(customer.getUid())
        );

        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                selectedCustomerIds.add(customer.getUid());
            } else {
                selectedCustomerIds.remove(customer.getUid());
            }
        });
    }

    @Override
    public int getItemCount() {
        return customerList.size();
    }

    public Set<String> getSelectedCustomerIds() {
        return selectedCustomerIds;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        CheckBox checkBox;
        TextView tvNameEmail;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.checkBox);
            tvNameEmail = itemView.findViewById(R.id.tvNameEmail);
        }
    }
}
