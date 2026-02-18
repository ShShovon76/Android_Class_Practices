package com.example.mychatapplication.adapters;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.mychatapplication.R;
import com.example.mychatapplication.entity.ChatItem;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChatsAdapter extends RecyclerView.Adapter<ChatsAdapter.Holder> {

    public interface OnChatClick {
        void onClick(ChatItem item);
    }

    private List<ChatItem> list;
    private OnChatClick listener;

    public ChatsAdapter(List<ChatItem> list, OnChatClick listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chat, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int pos) {

        ChatItem c = list.get(pos);

        h.tvName.setText(c.name);
        h.tvLastMessage.setText(c.lastMessage == null ? "" : c.lastMessage);

        if (c.lastMessageTime > 0) {
            String time = new SimpleDateFormat("hh:mm a", Locale.getDefault())
                    .format(new Date(c.lastMessageTime));
            h.tvTime.setText(time);
        }

        Glide.with(h.itemView.getContext())
                .load(c.profileImage) // Cloudinary URL
                .placeholder(R.drawable.ic_profile)
                .into(h.imgProfile);

        h.itemView.setOnClickListener(v -> listener.onClick(c));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class Holder extends RecyclerView.ViewHolder {

        ImageView imgProfile;
        TextView tvName, tvLastMessage, tvTime;

        Holder(@NonNull View v) {
            super(v);
            imgProfile = v.findViewById(R.id.imgProfile);
            tvName = v.findViewById(R.id.tvName);
            tvLastMessage = v.findViewById(R.id.tvLastMessage);
            tvTime = v.findViewById(R.id.tvTime);
        }
    }
}
