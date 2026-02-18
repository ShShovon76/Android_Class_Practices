//FormActivityUpdated

package com.example.myapplicationtt.testActivity;

import android.Manifest;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplicationtt.R;
import com.example.myapplicationtt.db.UserDao;
import com.example.myapplicationtt.entity.User;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.snackbar.Snackbar;

import java.io.ByteArrayOutputStream;
import java.util.*;

public class FormActivityUpdated extends AppCompatActivity {

//    ProgressBar progressBar;
    ImageView ivProfile;
    Button btnUploadImage;

    // 🔹 Image handling
    private String selectedImagePath = null;

    ActivityResultLauncher<Intent> cameraLauncher;
    ActivityResultLauncher<Intent> galleryLauncher;
    ActivityResultLauncher<String> cameraPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_form_updated);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 🔹 Views
        EditText etName = findViewById(R.id.etName);
        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPassword = findViewById(R.id.etPassword);
        EditText etPhone = findViewById(R.id.etPhone);
        RadioGroup rgGender = findViewById(R.id.rgGender);
        DatePicker datePicker = findViewById(R.id.datePicker);
        Spinner spCountry = findViewById(R.id.spCountry);
        CheckBox cbJava = findViewById(R.id.cbJava);
        CheckBox cbAndroid = findViewById(R.id.cbAndroid);
        CheckBox cbFlutter = findViewById(R.id.cbFlutter);
        CheckBox cbTerms = findViewById(R.id.cbTerms);
        Button btnRegister = findViewById(R.id.btnRegister);

        ivProfile = findViewById(R.id.ivProfile);
        btnUploadImage = findViewById(R.id.btnUploadImage);

        initLaunchers();

        btnUploadImage.setOnClickListener(v -> showImageChooser());

        // 🔹 Spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                Arrays.asList("Bangladesh", "India", "USA", "UK")
        );
        spCountry.setAdapter(adapter);

        UserDao userDao = new UserDao(this);
        long userId = getIntent().getLongExtra("userId", -1);
        User editingUser = null;

        // ================= PREFILL FOR UPDATE =================
        if (userId != -1) {
            editingUser = userDao.getUserByID(userId);

            etName.setText(editingUser.getName());
            etEmail.setText(editingUser.getEmail());
            etPassword.setText(editingUser.getPassword());
            etPhone.setText(editingUser.getPhone());

            for (int i = 0; i < rgGender.getChildCount(); i++) {
                RadioButton rb = (RadioButton) rgGender.getChildAt(i);
                if (rb.getText().toString().equals(editingUser.getGender())) {
                    rb.setChecked(true);
                    break;
                }
            }

            String[] dob = editingUser.getDob().split("/");
            datePicker.updateDate(
                    Integer.parseInt(dob[2]),
                    Integer.parseInt(dob[1]) - 1,
                    Integer.parseInt(dob[0])
            );

            spCountry.setSelection(adapter.getPosition(editingUser.getCountry()));

            List<String> skillList = Arrays.asList(editingUser.getSkills().split(","));
            cbJava.setChecked(skillList.contains("Java"));
            cbAndroid.setChecked(skillList.contains("Android"));
            cbFlutter.setChecked(skillList.contains("Flutter"));

            cbTerms.setChecked(editingUser.isTermsAccepted());

            // ✅ Image prefill
            if (editingUser.getImagePath() != null) {
                selectedImagePath = editingUser.getImagePath();
                ivProfile.setImageURI(Uri.parse(selectedImagePath));
            }

            btnRegister.setText("Update");
        }

        // ================= SAVE / UPDATE =================
        btnRegister.setOnClickListener(v -> {

            String name = etName.getText().toString();
            String email = etEmail.getText().toString();
            String password = etPassword.getText().toString();
            String phone = etPhone.getText().toString();

            int selectedGenderId = rgGender.getCheckedRadioButtonId();
            String gender = selectedGenderId == -1 ? "Not Selected"
                    : ((RadioButton) findViewById(selectedGenderId)).getText().toString();

            String dob = datePicker.getDayOfMonth() + "/"
                    + (datePicker.getMonth() + 1) + "/"
                    + datePicker.getYear();

            String country = spCountry.getSelectedItem().toString();

            List<String> skills = new ArrayList<>();
            if (cbJava.isChecked()) skills.add("Java");
            if (cbAndroid.isChecked()) skills.add("Android");
            if (cbFlutter.isChecked()) skills.add("Flutter");

            String skillString = skills.isEmpty() ? "" : String.join(",", skills);

            User user = new User(
                    name,
                    email,
                    password,
                    phone,
                    gender,
                    dob,
                    country,
                    skillString,
                    cbTerms.isChecked(),
                    selectedImagePath
            );

            if (userId != -1) {
                user.setId(userId);
                boolean updated = userDao.updateUser(userId, user) != 0;
                Toast.makeText(this, updated ? "User Updated!" : "Update Failed!", Toast.LENGTH_SHORT).show();
            } else {
                long id = userDao.insertUser(user);
                Toast.makeText(this, "Saved! ID: " + id, Toast.LENGTH_SHORT).show();
            }

            startActivity(new Intent(this, UserListActivityUpdated.class));
        });
    }

    // ================= IMAGE SECTION =================

    private void showImageChooser() {
        String[] options = {"Camera", "Gallery", "Remove Image"};

        new AlertDialog.Builder(this)
                .setTitle("Select Image")
                .setItems(options, (d, w) -> {
                    if (w == 0) requestCameraPermissionAndOpen();
                    else if (w == 1) openGallery();
                    else removeImage();
                }).show();
    }

    // Open gallery
    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    // Open camera (checks permission first)
    private void requestCameraPermissionAndOpen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    // Open camera directly
    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraLauncher.launch(intent);
    }

    // Remove image
    private void removeImage() {
        selectedImagePath = null;
        ivProfile.setImageResource(R.drawable.photo_24); // default placeholder
    }

    // Initialize launchers (simpler)
    private void initLaunchers() {
        // Camera result
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Bitmap bmp = (Bitmap) Objects.requireNonNull(result.getData().getExtras()).get("data");
                        ivProfile.setImageBitmap(bmp);
                        selectedImagePath = bitmapToUri(bmp).toString();
                    }
                }
        );

        // Gallery result
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        selectedImagePath = uri.toString();
                        ivProfile.setImageURI(uri);
                    }
                }
        );

        // Camera permission
        cameraPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> {
                    if (granted) openCamera();
                    else Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
                }
        );
    }

    // Convert Bitmap to Uri
    private Uri bitmapToUri(Bitmap bitmap) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, bytes);

        String path = MediaStore.Images.Media.insertImage(
                getContentResolver(),
                bitmap,
                "profile_" + System.currentTimeMillis(),
                null
        );
        return Uri.parse(path);
    }

}
