package com.example.myemployerapplication;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myemployerapplication.db.EmployeeDao;
import com.example.myemployerapplication.entity.Employee;
import com.google.android.material.textfield.TextInputEditText;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class EmployeeFormActivity extends AppCompatActivity {

    ImageView imgProfile;
    Button btnUploadImage, btnSave;

    TextInputEditText etName, etEmail, etPhone, etAge, etSalary;
    CheckBox cbActive, cbJava, cbAndroid, cbFlutter;
    Spinner spDepartment;
    DatePicker datePicker;

    EmployeeDao employeeDao;

    long employeeId = -1; // for edit
    private String selectedImagePath = null;

    ActivityResultLauncher<Intent> cameraLauncher;
    ActivityResultLauncher<Intent> galleryLauncher;
    ActivityResultLauncher<String> cameraPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_employee_form);


        bindViews();

        employeeDao = new EmployeeDao(this);

        initLaunchers();


        String[] departments = {"HR", "IT", "Finance", "Marketing"};

        ArrayAdapter<String> departmentAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_dropdown_item,
                        departments
                );

        spDepartment.setAdapter(departmentAdapter);


        // check edit mode
        if (getIntent().hasExtra("employeeId")) {
            employeeId = getIntent().getLongExtra("employeeId", -1);
            loadEmployee(employeeId);
        }


        // upload image click
        btnUploadImage.setOnClickListener(v -> showImageChooser());


        // save click
        btnSave.setOnClickListener(v -> {
            saveEmployee();
            startActivity(new Intent(this, EmployeeListActivity.class));
        });

    }


    private void bindViews() {

        imgProfile = findViewById(R.id.imgProfile);
        btnUploadImage = findViewById(R.id.btnUploadImage);
        btnSave = findViewById(R.id.btnSave);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etAge = findViewById(R.id.etAge);
        etSalary = findViewById(R.id.etSalary);
        cbActive = findViewById(R.id.cbActive);

        cbJava = findViewById(R.id.cbJava);
        cbAndroid = findViewById(R.id.cbAndroid);
        cbFlutter = findViewById(R.id.cbFlutter);

        spDepartment = findViewById(R.id.spDepartment);
        datePicker = findViewById(R.id.datePicker);
    }

    private void loadEmployee(long id) {

        Employee e = employeeDao.getByEmployeeId(id);
        if (e == null) return;

        etName.setText(e.getName());
        etEmail.setText(e.getEmail());
        etPhone.setText(e.getPhone());
        etAge.setText(String.valueOf(e.getAge()));
        etSalary.setText(String.valueOf(e.getSalary()));
        ArrayAdapter adapter = (ArrayAdapter) spDepartment.getAdapter();
        int position = adapter.getPosition(e.getDepartment());
        spDepartment.setSelection(position);

        if (e.getJoiningDate() != null){
            String[] parts = e.getJoiningDate().split("/");
            int day = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]) - 1;
            int year = Integer.parseInt(parts[2]);
            datePicker.updateDate(year, month, day);
        }

        cbActive.setChecked(e.isActive());

        if (e.getProfileImagePath() != null) {
            selectedImagePath = e.getProfileImagePath();
            imgProfile.setImageURI(Uri.parse(selectedImagePath));
        }


        // skills
        if (e.getSkills() != null) {
            if (e.getSkills().contains("Java")) cbJava.setChecked(true);
            if (e.getSkills().contains("Android")) cbAndroid.setChecked(true);
            if (e.getSkills().contains("Flutter")) cbFlutter.setChecked(true);
        }

        btnSave.setText("Update Employee");
    }

    private void saveEmployee() {

        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Name & Email required", Toast.LENGTH_SHORT).show();
            return;
        }

        String phone = etPhone.getText().toString();
        int age = Integer.parseInt(etAge.getText().toString());
        double salary = Double.parseDouble(etSalary.getText().toString());

        boolean active = cbActive.isChecked();

        String joinDate = datePicker.getDayOfMonth() + "/" +
                (datePicker.getMonth() + 1) + "/" +
                datePicker.getYear();

        String department = spDepartment.getSelectedItem().toString();

        // skills
        List<String> skills = new ArrayList<>();
        if (cbJava.isChecked()) skills.add("Java");
        if (cbAndroid.isChecked()) skills.add("Android");
        if (cbFlutter.isChecked()) skills.add("Flutter");

        String skillStr = TextUtils.join(", ", skills);

        Employee employee = new Employee(
                name, email, phone, age, salary,
                active, joinDate, department, skillStr, selectedImagePath
        );

        long result;
        if (employeeId == -1) {
            result = employeeDao.insertEmployee(employee);
            Toast.makeText(this, "Employee Added" + result, Toast.LENGTH_SHORT).show();
        } else {
            employeeDao.updateEmployee(employeeId, employee);
            Toast.makeText(this, "Employee Updated", Toast.LENGTH_SHORT).show();
        }

        finish();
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
        imgProfile.setImageResource(R.drawable.ic_user_placeholder); // default placeholder
    }

    // Initialize launchers (simpler)
    private void initLaunchers() {
        // Camera result
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Bitmap bmp = (Bitmap) Objects.requireNonNull(result.getData().getExtras()).get("data");
                        imgProfile.setImageBitmap(bmp);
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
                        selectedImagePath = copyImageToInternalStorage(uri);
                        imgProfile.setImageURI(
                                Uri.fromFile(new File(selectedImagePath))
                        );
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

    private String copyImageToInternalStorage(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);

            File dir = new File(getFilesDir(), "images");
            if (!dir.exists()) dir.mkdirs();

            File file = new File(dir, "emp_" + System.currentTimeMillis() + ".jpg");
            FileOutputStream outputStream = new FileOutputStream(file);

            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }

            outputStream.close();
            inputStream.close();

            return file.getAbsolutePath(); // 🔑 permanent path
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

}