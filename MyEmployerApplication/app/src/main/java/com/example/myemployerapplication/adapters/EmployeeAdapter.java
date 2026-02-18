package com.example.myemployerapplication.adapters;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myemployerapplication.R;
import com.example.myemployerapplication.entity.Employee;

import java.util.List;

public class EmployeeAdapter extends RecyclerView.Adapter<EmployeeAdapter.EmployeeViewHolder> {

    @NonNull
    @Override
    public EmployeeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.row_employee, parent, false );
        return new EmployeeViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull EmployeeViewHolder holder, int position) {
        Employee employee = employeeList.get(position);

        holder.tvName.setText(employee.getName());
        holder.tvEmail.setText(employee.getEmail());
        holder.tvPhone.setText("📞 " + employee.getPhone());
        holder.tvAge.setText("🎂 Age: " + employee.getAge());
        holder.tvDepartment.setText("🏢 " + employee.getDepartment());
        holder.tvJoiningDate.setText("📅 " + employee.getJoiningDate());
        holder.tvSkills.setText("💡 " + employee.getSkills());
        holder.tvSalary.setText("💰 " + String.format("%.2f", employee.getSalary()));

        holder.tvStatus.setText(
                employee.isActive() ? "Status: Active" : "Status: Inactive"
        );


        if (employee.getProfileImagePath() != null && !employee.getProfileImagePath().isEmpty()) {
            holder.imgProfile.setImageURI(Uri.parse(employee.getProfileImagePath()));
        } else {
            holder.imgProfile.setImageResource(R.drawable.ic_user_placeholder);
        }
        // 👉 Edit Button
        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(employee);
        });

        // 👉 Delete Button
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(employee);
        });

    }

    @Override
    public int getItemCount() {
        return employeeList.size();
    }

    public interface OnClickActionListener{
        void onEdit(Employee employee);
        void onDelete(Employee employee);
    }

    private final Context context;

    private final List<Employee> employeeList;

    private final OnClickActionListener listener;

    public EmployeeAdapter(Context context, List<Employee> employeeList, OnClickActionListener listener) {
        this.context = context;
        this.employeeList = employeeList;
        this.listener = listener;
    }

    static class EmployeeViewHolder extends RecyclerView.ViewHolder{
        ImageView imgProfile;

        TextView tvName, tvEmail, tvPhone, tvAge, tvDepartment,
                tvJoiningDate, tvSkills, tvSalary, tvStatus;
        ImageButton btnEdit, btnDelete;

        public EmployeeViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProfile = itemView.findViewById(R.id.imgProfile);
            tvName = itemView.findViewById(R.id.tvName);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvPhone = itemView.findViewById(R.id.tvPhone);
            tvAge = itemView.findViewById(R.id.tvAge);
            tvDepartment = itemView.findViewById(R.id.tvDepartment);
            tvJoiningDate = itemView.findViewById(R.id.tvJoiningDate);
            tvSkills = itemView.findViewById(R.id.tvSkills);
            tvSalary = itemView.findViewById(R.id.tvSalary);
            tvStatus = itemView.findViewById(R.id.tvStatus);

            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
