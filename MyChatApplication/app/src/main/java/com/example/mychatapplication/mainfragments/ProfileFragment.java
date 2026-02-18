package com.example.mychatapplication.mainfragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.bumptech.glide.Glide;
import com.example.mychatapplication.R;
import com.example.mychatapplication.auth.AuthActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import android.content.Intent;
import com.google.firebase.auth.FirebaseAuth;




public class ProfileFragment extends Fragment {
    private ImageView imgProfile;
    private TextView tvName, tvPhone, tvEmail;

    private String uid;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        imgProfile = view.findViewById(R.id.imgProfile);
        tvName = view.findViewById(R.id.tvName);
        tvPhone = view.findViewById(R.id.tvPhone);
        tvEmail = view.findViewById(R.id.tvEmail);

        uid = FirebaseAuth.getInstance().getUid();

        loadProfile();
        view.findViewById(R.id.btnLogout)
                .setOnClickListener(v -> logout());

        view.findViewById(R.id.btnEditProfile)
                .setOnClickListener(v ->
                        NavHostFragment.findNavController(this)
                                .navigate(R.id.editProfileFragment));

        return view;

    }


    private void loadProfile() {

        FirebaseDatabase.getInstance()
                .getReference("users")
                .child(uid)
                .get()
                .addOnSuccessListener(snap -> {

                    tvName.setText(snap.child("name").getValue(String.class));
                    tvPhone.setText(snap.child("phone").getValue(String.class));
                    tvEmail.setText(snap.child("email").getValue(String.class));

                    String img = snap.child("imageUrl").getValue(String.class);

                    Glide.with(requireContext())
                            .load(img)
                            .placeholder(R.drawable.ic_profile)
                            .into(imgProfile);
                });
    }

    private void logout() {

        FirebaseAuth.getInstance().signOut();

        Intent i = new Intent(requireActivity(), AuthActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);

        requireActivity().finish();
    }


}