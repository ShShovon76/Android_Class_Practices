package com.example.myemployerapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myemployerapplication.adapters.EmployeeAdapter;
import com.example.myemployerapplication.db.EmployeeDao;
import com.example.myemployerapplication.entity.Employee;

import java.util.List;

public class EmployeeListActivity extends AppCompatActivity {
    RecyclerView recyclerView;
    EmployeeAdapter adapter;
    EmployeeDao employeeDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_employee_list);

        recyclerView = findViewById(R.id.recycleView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        employeeDao = new EmployeeDao(this);

        loadEmployees();

    }
    private void loadEmployees() {
        List<Employee> list = employeeDao.getAllEmployees();

        adapter = new EmployeeAdapter(this, list, new EmployeeAdapter.OnClickActionListener() {
            @Override
            public void onEdit(Employee employee) {
                Intent intent = new Intent(EmployeeListActivity.this,
                        EmployeeFormActivity.class);
                intent.putExtra("employeeId", employee.getId());
                startActivity(intent);
            }

            @Override
            public void onDelete(Employee employee) {
                showDeleteDialog(employee);
            }
        });

        recyclerView.setAdapter(adapter);
    }

    private void showDeleteDialog(Employee employee) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Employee")
                .setMessage("Are you sure you want to delete this employee?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    employeeDao.deleteEmployee(employee.getId());
                    Toast.makeText(this, "Employee deleted", Toast.LENGTH_SHORT).show();
                    loadEmployees();
                })
                .setNegativeButton("No", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEmployees();
    }

}