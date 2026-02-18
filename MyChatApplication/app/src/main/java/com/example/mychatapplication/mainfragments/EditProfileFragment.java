package com.example.mychatapplication.mainfragments;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.mychatapplication.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;


public class EditProfileFragment extends Fragment {

    private EditText etName, etPhone;
    private ImageView imgProfile;
    private Uri imageUri;
    private ImageButton btnProfileBack;

    private static final String CLOUD_NAME = "diyehcukl";
    private static final String UPLOAD_PRESET = "imageUploads";

    private final ActivityResultLauncher<String> imagePicker =
            registerForActivityResult(
                    new ActivityResultContracts.GetContent(),
                    uri -> {
                        if (uri != null) {
                            imageUri = uri;
                            imgProfile.setImageURI(uri);
                        }
                    });

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_edit_profile, container, false);

        etName = view.findViewById(R.id.etName);
        etPhone = view.findViewById(R.id.etPhone);
        imgProfile = view.findViewById(R.id.imgProfile);
        btnProfileBack = view.findViewById(R.id.btnProfileBack);

        btnProfileBack.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigateUp()
        );


        loadCurrentData();

        view.findViewById(R.id.btnPickImage)
                .setOnClickListener(v -> imagePicker.launch("image/*"));

        view.findViewById(R.id.btnSave)
                .setOnClickListener(v -> save());

        return view;
    }

    private void loadCurrentData() {

        String uid = FirebaseAuth.getInstance().getUid();

        FirebaseDatabase.getInstance()
                .getReference("users")
                .child(uid)
                .get()
                .addOnSuccessListener(snap -> {
                    etName.setText(snap.child("name").getValue(String.class));
                    etPhone.setText(snap.child("phone").getValue(String.class));
                });
    }

    private void save() {

        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (imageUri == null) {
            updateProfile(name, phone, null);
        } else {
            uploadImage(name, phone);
        }
    }

    private void uploadImage(String name, String phone) {

        try {
            InputStream is =
                    requireActivity().getContentResolver().openInputStream(imageUri);

            byte[] bytes = getBytes(is);

            RequestBody body = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("file", "image.jpg",
                            RequestBody.create(bytes, MediaType.parse("image/*")))
                    .addFormDataPart("upload_preset", UPLOAD_PRESET)
                    .build();

            Request request = new Request.Builder()
                    .url("https://api.cloudinary.com/v1_1/" + CLOUD_NAME + "/image/upload")
                    .post(body)
                    .build();

            new OkHttpClient().newCall(request).enqueue(new Callback() {
                @Override public void onFailure(Call call, java.io.IOException e) {}

                @Override
                public void onResponse(Call call, Response response) {
                    try {
                        String url = new JSONObject(response.body().string())
                                .getString("secure_url");
                        updateProfile(name, phone, url);
                    } catch (Exception ignored) {}
                }
            });

        } catch (Exception ignored) {}
    }

    private void updateProfile(String name, String phone, String imageUrl) {

        String uid = FirebaseAuth.getInstance().getUid();

        if (imageUrl != null) {
            FirebaseDatabase.getInstance().getReference("users")
                    .child(uid)
                    .child("imageUrl")
                    .setValue(imageUrl);
        }

        FirebaseDatabase.getInstance().getReference("users")
                .child(uid)
                .child("name")
                .setValue(name);

        FirebaseDatabase.getInstance().getReference("users")
                .child(uid)
                .child("phone")
                .setValue(phone)
                .addOnSuccessListener(v ->
                        NavHostFragment.findNavController(this).navigateUp());
    }

    private byte[] getBytes(InputStream is) throws Exception {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] data = new byte[16384];
        int n;
        while ((n = is.read(data)) != -1) {
            buffer.write(data, 0, n);
        }
        return buffer.toByteArray();
    }
}