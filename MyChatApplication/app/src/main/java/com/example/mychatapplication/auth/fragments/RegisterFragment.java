package com.example.mychatapplication.auth.fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.mychatapplication.MainActivity;
import com.example.mychatapplication.R;
import com.example.mychatapplication.entity.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class RegisterFragment extends Fragment {

    private EditText etName, etPhone, etEmail, etPassword;
    private ImageView imgProfile;
    private Uri imageUri;
    private FirebaseAuth auth;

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

        View view = inflater.inflate(R.layout.fragment_register, container, false);

        auth = FirebaseAuth.getInstance();

        etName = view.findViewById(R.id.etRegisterName);
        etPhone = view.findViewById(R.id.etRegisterPhone);
        etEmail = view.findViewById(R.id.etRegisterEmail);
        etPassword = view.findViewById(R.id.etRegisterPassword);
        imgProfile = view.findViewById(R.id.imgProfile);

        view.findViewById(R.id.btnPickImage).setOnClickListener(v ->
                imagePicker.launch("image/*"));

        view.findViewById(R.id.btnRegister).setOnClickListener(v ->
                register());

        return view;
    }

    private void register() {

        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            toast("All fields required");
            return;
        }

        if (imageUri == null) {
            toast("Select profile image");
            return;
        }

        auth.createUserWithEmailAndPassword(email, pass)
                .addOnSuccessListener(r -> uploadImage(name, phone, email))
                .addOnFailureListener(e -> toast(e.getMessage()));
    }

    private void uploadImage(String name, String phone, String email) {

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
                @Override
                public void onFailure(Call call, IOException e) {
                    toastUi("Upload failed");
                }

                @Override
                public void onResponse(Call call, Response response) {
                    try {
                        JSONObject json =
                                new JSONObject(response.body().string());
                        saveUser(name, phone, email,
                                json.getString("secure_url"));
                    } catch (Exception e) {
                        toastUi("Upload error");
                    }
                }
            });

        } catch (Exception e) {
            toast("Image error");
        }
    }

    private void saveUser(String name, String phone, String email, String imageUrl) {

        String uid = auth.getCurrentUser().getUid();

        User user = new User(uid, name, email, phone, imageUrl);

        FirebaseDatabase.getInstance().getReference("users")
                .child(uid)
                .setValue(user)
                .addOnSuccessListener(v -> openMain())
                .addOnFailureListener(e -> toast(e.getMessage()));
    }

    private void openMain() {
        Intent i = new Intent(requireActivity(), MainActivity.class);
        startActivity(i);
        requireActivity().finish();
    }

    private void toast(String msg) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
    }

    private void toastUi(String msg) {
        requireActivity().runOnUiThread(() -> toast(msg));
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