package com.example.dairyconnect;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.*;

public class MessageAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_DATE = 0;
    private static final int TYPE_LEFT = 1;
    private static final int TYPE_RIGHT = 2;

    public interface OnMessageLongClick {
        void onLongClick(String messageId);
    }

    private final List<Object> items = new ArrayList<>();
    private final String currentUser;
    private final OnMessageLongClick longClickListener;

    public MessageAdapter(List<MessageModel> messages,
                          String currentUser,
                          OnMessageLongClick listener) {
        this.currentUser = currentUser;
        this.longClickListener = listener;
        buildList(messages);
    }

    private void buildList(List<MessageModel> messages) {
        items.clear();
        String lastDate = "";

        for (MessageModel msg : messages) {
            String date = formatDate(msg.getTimestamp());
            if (!date.equals(lastDate)) {
                items.add(date);
                lastDate = date;
            }
            items.add(msg);
        }
    }

    @Override
    public int getItemViewType(int position) {
        if (items.get(position) instanceof String) return TYPE_DATE;
        MessageModel msg = (MessageModel) items.get(position);
        return msg.getSender().equals(currentUser) ? TYPE_RIGHT : TYPE_LEFT;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int type) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());

        if (type == TYPE_DATE)
            return new DateHolder(inflater.inflate(R.layout.item_date_separator, parent, false));
        if (type == TYPE_LEFT)
            return new LeftHolder(inflater.inflate(R.layout.item_message_left, parent, false));

        return new RightHolder(inflater.inflate(R.layout.item_message_right, parent, false));
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {

        if (holder instanceof DateHolder) {
            ((DateHolder) holder).tvDate.setText((String) items.get(position));
            return;
        }

        MessageModel msg = (MessageModel) items.get(position);
        String time = formatTime(msg.getTimestamp());

        if (holder instanceof LeftHolder) {
            LeftHolder h = (LeftHolder) holder;
            h.tvMessage.setText(msg.getText());
            h.tvTime.setText(time);
        } else {
            RightHolder h = (RightHolder) holder;
            h.tvMessage.setText(msg.getText());
            h.tvTime.setText(time);

            if (msg.getStatus() == 2) {
                h.tvStatus.setText("✓✓");
                h.tvStatus.setTextColor(Color.BLUE);
            } else {
                h.tvStatus.setText("✓");
                h.tvStatus.setTextColor(Color.GRAY);
            }
        }

        holder.itemView.setOnLongClickListener(v -> {
            if (msg.getId() != null && longClickListener != null) {
                longClickListener.onLongClick(msg.getId());
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class DateHolder extends RecyclerView.ViewHolder {
        TextView tvDate;
        DateHolder(View v) {
            super(v);
            tvDate = v.findViewById(R.id.tvDate);
        }
    }

    static class LeftHolder extends RecyclerView.ViewHolder {
        TextView tvMessage, tvTime;
        LeftHolder(View v) {
            super(v);
            tvMessage = v.findViewById(R.id.tvMessage);
            tvTime = v.findViewById(R.id.tvTime);
        }
    }

    static class RightHolder extends RecyclerView.ViewHolder {
        TextView tvMessage, tvTime, tvStatus;
        RightHolder(View v) {
            super(v);
            tvMessage = v.findViewById(R.id.tvMessage);
            tvTime = v.findViewById(R.id.tvTime);
            tvStatus = v.findViewById(R.id.tvStatus);
        }
    }

    private String formatTime(long ts) {
        return new SimpleDateFormat("hh:mm a", Locale.getDefault())
                .format(new Date(ts));
    }

    private String formatDate(long ts) {
        Calendar msg = Calendar.getInstance();
        msg.setTimeInMillis(ts);

        Calendar today = Calendar.getInstance();
        Calendar yesterday = Calendar.getInstance();
        yesterday.add(Calendar.DAY_OF_YEAR, -1);

        if (sameDay(msg, today)) return "Today";
        if (sameDay(msg, yesterday)) return "Yesterday";

        return new SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                .format(new Date(ts));
    }

    private boolean sameDay(Calendar a, Calendar b) {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
                && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR);
    }
}
