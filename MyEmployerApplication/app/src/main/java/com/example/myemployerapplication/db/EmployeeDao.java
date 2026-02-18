package com.example.myemployerapplication.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.myemployerapplication.entity.Employee;

import java.util.ArrayList;
import java.util.List;

public class EmployeeDao {
    private final DatabaseHelper dbHelper;

    public EmployeeDao(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public long insertEmployee(Employee employee){
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put("name" , employee.getName());
        cv.put("email" , employee.getEmail());
        cv.put("phone" , employee.getPhone());
        cv.put("age" , employee.getAge());
        cv.put("salary" , employee.getSalary());
        cv.put("active" , employee.isActive() ? 1 : 0);
        cv.put("joiningDate" , employee.getJoiningDate());
        cv.put("department" , employee.getDepartment());
        cv.put("skills" , employee.getSkills());

        if (employee.getProfileImagePath() != null && !employee.getProfileImagePath().isEmpty()){
            cv.put("profileImagePath", employee.getProfileImagePath());
        }
        long result = db.insert(DatabaseHelper.TABLE_EMPLOYEE, null, cv);
        db.close();
        return result;
    }

    public List<Employee> getAllEmployees(){
        List<Employee> employeeList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor c = db.rawQuery("Select * from " + DatabaseHelper.TABLE_EMPLOYEE , null);
        if (c.moveToFirst()){
            do {
                Employee e = new Employee(
                        c.getString(1),
                        c.getString(2),
                        c.getString(3),
                        c.getInt(4),
                        c.getDouble(5),
                        c.getInt(6) == 1,
                        c.getString(7),
                        c.getString(8),
                        c.getString(9),
                        c.getString(10)
                );
                e.setId(c.getLong(0));
                employeeList.add(e);

            }while (c.moveToNext());
        }
        c.close();

        return employeeList;
    }

    public Employee getByEmployeeId(long id){
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor c = db.rawQuery("Select * from "+ DatabaseHelper.TABLE_EMPLOYEE +
                " Where id = ? ", new String[]{String.valueOf(id)});

        Employee e = null;

        if (c.moveToFirst()){
            e = new Employee(
                    c.getString(1),
                    c.getString(2),
                    c.getString(3),
                    c.getInt(4),
                    c.getDouble(5),
                    c.getInt(6) == 1,
                    c.getString(7),
                    c.getString(8),
                    c.getString(9),
                    c.getString(10)
            );
            e.setId(c.getLong(0));
        }
        c.close();
        db.close();
        return e;
    }

    public int updateEmployee(long id, Employee employee){
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put("name" , employee.getName());
        cv.put("email" , employee.getEmail());
        cv.put("phone" , employee.getPhone());
        cv.put("age" , employee.getAge());
        cv.put("salary" , employee.getSalary());
        cv.put("active" , employee.isActive() ? 1 : 0);
        cv.put("joiningDate" , employee.getJoiningDate());
        cv.put("department" , employee.getDepartment());
        cv.put("skills" , employee.getSkills());

        if (employee.getProfileImagePath() != null && !employee.getProfileImagePath().isEmpty()){
            cv.put("profileImagePath", employee.getProfileImagePath());
        }

        int rows = db.update(
                DatabaseHelper.TABLE_EMPLOYEE,
                cv,
                "id=?",
                new String[]{String.valueOf(id)}
        );

        db.close();
        return rows;
    }

    public int deleteEmployee(long id){
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        int rows = db.delete(
                DatabaseHelper.TABLE_EMPLOYEE,
                "id=?",
                new String[]{String.valueOf(id)}
        );

        db.close();
        return rows;
    }
}
