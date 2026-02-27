package com.example.dairyconnect;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Map;

public class CustomerAdapter extends RecyclerView.Adapter<CustomerAdapter.ViewHolder> {

    private List<CustomerModel> customerList;
    private Map<String, Integer> unreadCountMap;
    private AdminDashboardActivity dashboardActivity;

    public CustomerAdapter(List<CustomerModel> customerList,
                           Map<String, Integer> unreadCountMap,
                           AdminDashboardActivity dashboardActivity) {
        this.customerList = customerList;
        this.unreadCountMap = unreadCountMap;
        this.dashboardActivity = dashboardActivity;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_customer, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CustomerModel customer = customerList.get(position);

        holder.tvName.setText(customer.getName());
        holder.tvEmail.setText(customer.getEmail());

        int unread = unreadCountMap.getOrDefault(customer.getUid(), 0);

        if (unread > 0) {
            holder.tvUnreadCount.setVisibility(View.VISIBLE);
            holder.tvUnreadCount.setText(unread > 99 ? "99+" : String.valueOf(unread));
        } else {
            holder.tvUnreadCount.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {

            // 🔥 INSTANT CLEAR (NO FIRESTORE)
            dashboardActivity.clearUnreadImmediately(customer.getUid());

            Intent intent = new Intent(v.getContext(), AdminChatActivity.class);
            intent.putExtra("customerId", customer.getUid());
            intent.putExtra("customerName", customer.getName());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return customerList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvName, tvEmail, tvUnreadCount;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvUnreadCount = itemView.findViewById(R.id.tvUnreadCount);
        }
    }
}
