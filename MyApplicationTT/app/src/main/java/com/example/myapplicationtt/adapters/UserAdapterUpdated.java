package com.example.myapplicationtt.adapters;



import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplicationtt.R;
import com.example.myapplicationtt.entity.User;

import java.util.List;
public class UserAdapterUpdated extends RecyclerView.Adapter<UserAdapterUpdated.UserViewHolder> {

    public interface OnUserClick {
        void onLongClick(User user);
        void onClick(User user);
    }

    private final Context context;
    private final List<User> userList;
    private final OnUserClick listener;

    public UserAdapterUpdated(Context context, List<User> userList, OnUserClick listener) {
        this.context = context;
        this.userList = userList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.row_user_updated, parent, false);
        return new UserViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {

        User user = userList.get(position);

        holder.tvName.setText(user.getName());
        holder.tvEmail.setText(user.getEmail());
        holder.tvPhone.setText(user.getPhone());
        holder.tvCountry.setText(user.getCountry());
        holder.tvSkills.setText(user.getSkills());

        // ✅ IMAGE (optional)
        if (user.getImagePath() != null && !user.getImagePath().isEmpty()) {
            holder.ivUser.setImageURI(Uri.parse(user.getImagePath()));
        } else {
            holder.ivUser.setImageResource(R.drawable.ic_profile_placeholder);
        }

        // Click → Edit
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(user);
        });

        // Long Click → Delete
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) listener.onLongClick(user);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        ImageView ivUser;
        TextView tvName, tvEmail, tvPhone, tvCountry, tvSkills;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            ivUser = itemView.findViewById(R.id.ivUser);
            tvName = itemView.findViewById(R.id.tvName);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvPhone = itemView.findViewById(R.id.tvPhone);
            tvCountry = itemView.findViewById(R.id.tvCountry);
            tvSkills = itemView.findViewById(R.id.tvSkills);
        }
    }
}