package com.example.myapplicationtt.testActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplicationtt.R;
import com.example.myapplicationtt.adapters.UserAdapter;
import com.example.myapplicationtt.adapters.UserAdapterUpdated;
import com.example.myapplicationtt.db.UserDao;
import com.example.myapplicationtt.entity.User;

import java.util.List;

public class UserListActivityUpdated extends AppCompatActivity {

    RecyclerView recyclerView;
    UserDao userDao;
    List<User> userList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_list_updated);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        userDao = new UserDao(this);
        loadUsers();
    }

    private void loadUsers() {

        userList = userDao.getAllUsers();

        UserAdapterUpdated adapter = new UserAdapterUpdated(
                this,
                userList,
                new UserAdapterUpdated.OnUserClick() {

                    // ✏️ Edit
                    @Override
                    public void onClick(User user) {
                        Intent i = new Intent(UserListActivityUpdated.this, TestFormActivity.class);
                        i.putExtra("userId", user.getId());
                        startActivity(i);
                    }

                    // 🗑 Delete
                    @Override
                    public void onLongClick(User user) {
                        new AlertDialog.Builder(UserListActivityUpdated.this)
                                .setTitle("Delete User")
                                .setMessage("Are you sure?")
                                .setPositiveButton("Yes", (d, w) -> {
                                    userDao.deleteUser(user.getId());
                                    loadUsers();
                                    Toast.makeText(UserListActivityUpdated.this, "Deleted", Toast.LENGTH_SHORT).show();
                                })
                                .setNegativeButton("No", null)
                                .show();
                    }
                }
        );

        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUsers(); // refresh list
    }
}