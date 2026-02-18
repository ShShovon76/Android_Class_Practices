package com.example.mychatapplication.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.util.Consumer;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.mychatapplication.R;
import com.example.mychatapplication.entity.ContactItem;
import com.example.mychatapplication.entity.User;

import java.util.List;

public class ContactsAdapter extends RecyclerView.Adapter<ContactsAdapter.Holder> {


    private List<ContactItem> list;
    private Consumer<ContactItem> click;

    public ContactsAdapter(List<ContactItem> list, Consumer<ContactItem> click) {
        this.list = list;
        this.click = click;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_contact, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int pos) {

        ContactItem c = list.get(pos);

        h.tvName.setText(c.name);
        h.tvPhone.setText(c.phone);

        if (c.isRegistered) {
            h.btnInvite.setVisibility(View.GONE);
            Glide.with(h.itemView.getContext())
                    .load(c.profileImage)
                    .into(h.imgProfile);
        } else {
            h.btnInvite.setVisibility(View.VISIBLE);
            h.imgProfile.setImageResource(R.drawable.ic_profile);
        }

        h.itemView.setOnClickListener(v -> click.accept(c));
        h.btnInvite.setOnClickListener(v -> click.accept(c));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        ImageView imgProfile;
        TextView tvName, tvPhone;
        Button btnInvite;

        Holder(@NonNull View v) {
            super(v);
            imgProfile = v.findViewById(R.id.imgProfile);
            tvName = v.findViewById(R.id.tvName);
            tvPhone = v.findViewById(R.id.tvPhone);
            btnInvite = v.findViewById(R.id.btnInvite);
        }
    }

}
