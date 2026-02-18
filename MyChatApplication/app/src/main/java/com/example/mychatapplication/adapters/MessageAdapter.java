package com.example.mychatapplication.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.mychatapplication.R;
import com.example.mychatapplication.entity.Message;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.Holder> {

    private List<Message> messages;
    private String currentUserId;
    private String otherUserImage;
    private String myImage;

    public MessageAdapter(
            List<Message> messages,
            String currentUserId,
            String myImage,
            String otherUserImage
    ) {
        this.messages = messages;
        this.currentUserId = currentUserId;
        this.myImage = myImage;
        this.otherUserImage = otherUserImage;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int pos) {

        Message msg = messages.get(pos);

        boolean isSent = msg.senderId.equals(currentUserId);

        // Reset visibility
        h.sentLayout.setVisibility(View.GONE);
        h.receivedLayout.setVisibility(View.GONE);

        if (isSent) {
            // 🔵 SENT MESSAGE
            h.sentLayout.setVisibility(View.VISIBLE);
            h.tvSentMessage.setText(msg.text);
            h.tvSentTime.setText(formatTime(msg.timestamp));

            Glide.with(h.itemView.getContext())
                    .load(myImage)
                    .placeholder(R.drawable.ic_profile)
                    .into(h.imgSentProfile);

            // ✓✓ Read indicator
            h.tvSentTime.setCompoundDrawablesWithIntrinsicBounds(
                    msg.isSeen ? R.drawable.ic_seen : R.drawable.ic_sent,
                    0, 0, 0
            );

        } else {
            // 🟢 RECEIVED MESSAGE
            h.receivedLayout.setVisibility(View.VISIBLE);
            h.tvReceivedMessage.setText(msg.text);
            h.tvReceivedTime.setText(formatTime(msg.timestamp));

            Glide.with(h.itemView.getContext())
                    .load(otherUserImage)
                    .placeholder(R.drawable.ic_profile)
                    .into(h.imgReceivedProfile);
        }
    }

    private String formatTime(long time) {
        return new SimpleDateFormat("hh:mm a", Locale.getDefault())
                .format(new Date(time));
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class Holder extends RecyclerView.ViewHolder {

        LinearLayout sentLayout, receivedLayout;

        TextView tvSentMessage, tvSentTime;
        TextView tvReceivedMessage, tvReceivedTime;

        ImageView imgSentProfile, imgReceivedProfile;

        Holder(@NonNull View v) {
            super(v);

            sentLayout = v.findViewById(R.id.sentMessageLayout);
            receivedLayout = v.findViewById(R.id.receivedMessageLayout);

            tvSentMessage = v.findViewById(R.id.tvSentMessage);
            tvSentTime = v.findViewById(R.id.tvSentTime);
            imgSentProfile = v.findViewById(R.id.imgSentProfile);

            tvReceivedMessage = v.findViewById(R.id.tvReceivedMessage);
            tvReceivedTime = v.findViewById(R.id.tvReceivedTime);
            imgReceivedProfile = v.findViewById(R.id.imgReceivedProfile);
        }
    }
}
