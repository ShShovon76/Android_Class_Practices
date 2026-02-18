package com.example.mychatapplication.mainfragments;

import android.Manifest;
import android.content.Intent;

import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mychatapplication.R;
import com.example.mychatapplication.adapters.ContactsAdapter;
import com.example.mychatapplication.entity.Chat;
import com.example.mychatapplication.entity.ContactItem;
import com.example.mychatapplication.entity.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;

import java.util.List;
import java.util.Map;



public class ContactsFragment extends Fragment {

    private RecyclerView recyclerView;
    private ContactsAdapter adapter;
    private List<ContactItem> contactList = new ArrayList<>();



    private String myUid;

    @Override
    public View onCreateView(
            LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_contacts, container, false);

        myUid = FirebaseAuth.getInstance().getUid();



        recyclerView = view.findViewById(R.id.rvContacts);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new ContactsAdapter(contactList, this::onContactClick);
        recyclerView.setAdapter(adapter);

        if (ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.READ_CONTACTS}, 101);
        } else {
            loadContacts();
        }


        return view;
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 101 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            loadContacts();
        } else {
            Toast.makeText(getContext(), "Permission denied", Toast.LENGTH_SHORT).show();
        }
    }


    private void loadContacts() {

        Map<String, ContactItem> phoneMap = new HashMap<>();

        Cursor cursor = requireActivity().getContentResolver().query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                null, null, null, null);

        if (cursor != null) {
            while (cursor.moveToNext()) {

                String name = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME));

                String phone = normalize(cursor.getString(
                        cursor.getColumnIndexOrThrow(
                                ContactsContract.CommonDataKinds.Phone.NUMBER)));

                ContactItem item = new ContactItem();
                item.name = name;
                item.phone = phone;
                item.isRegistered = false;

                phoneMap.put(phone, item);
            }
            cursor.close();
        }

        matchWithFirebase(phoneMap);
    }

    private void matchWithFirebase(Map<String, ContactItem> phoneMap) {

        FirebaseDatabase.getInstance().getReference("users")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                        for (DataSnapshot snap : snapshot.getChildren()) {

                            User u = snap.getValue(User.class);
                            if (u == null || u.uid.equals(myUid)) continue;

                            String phone = normalize(u.phone);

                            if (phoneMap.containsKey(phone)) {
                                // Contact exists in phone
                                ContactItem item = phoneMap.get(phone);
                                item.uid = u.uid;
                                item.profileImage = u.imageUrl;
                                item.isRegistered = true;

                            } else {
                                // 🔥 Registered user NOT in phone contacts
                                ContactItem item = new ContactItem();
                                if (item.name == null || item.name.isEmpty()) {
                                    item.name = "Unknown User";
                                }
                                // from Firebase
                                item.phone = phone;
                                item.uid = u.uid;
                                item.profileImage = u.imageUrl;
                                item.isRegistered = true;

                                phoneMap.put(phone, item);
                            }

                        }

                        contactList.clear();
                        contactList.addAll(phoneMap.values());

                        // 🔥 SORT ALPHABETICALLY
                        contactList.sort((c1, c2) -> {
                            if (c1.isRegistered && !c2.isRegistered) return -1; // c1 first
                            if (!c1.isRegistered && c2.isRegistered) return 1;  // c2 first
                            return c1.name.toLowerCase().compareTo(c2.name.toLowerCase()); // then alphabetically
                        });


                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void onContactClick(ContactItem item) {
        if (!item.isRegistered) {
            inviteContact(item.phone);
            return;
        }

        if (item.uid == null || myUid == null) {
            Toast.makeText(getContext(), "Unable to open chat", Toast.LENGTH_SHORT).show();
            return;
        }

        createOrOpenChat(item.uid);
    }


    // 🔐 PREVENT DUPLICATE CHAT
    private void createOrOpenChat(String otherUid) {

        if (myUid == null || otherUid == null) return;

        String chatId = generateChatId(myUid, otherUid);

        DatabaseReference chatRef = FirebaseDatabase.getInstance()
                .getReference("chats")
                .child(chatId);

        chatRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if (!snapshot.exists()) {
                    // Chat does not exist → create it
                    Chat chat = new Chat();
                    chat.chatId = chatId;
                    chat.participants = Arrays.asList(myUid, otherUid);
                    chat.lastMessage = "";
                    chat.lastMessageTime = System.currentTimeMillis();

                    DatabaseReference root = FirebaseDatabase.getInstance().getReference();
                    root.child("chats").child(chatId).setValue(chat);
                }

                // Ensure userChats index exists for both users
                DatabaseReference root = FirebaseDatabase.getInstance().getReference();
                root.child("userChats").child(myUid).child(chatId).setValue(true);
                root.child("userChats").child(otherUid).child(chatId).setValue(true);

                // Open ChatFragment
                openChat(chatId, otherUid);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }



    private void createNewChat(String otherUid) {

        String chatId = FirebaseDatabase.getInstance()
                .getReference("chats")
                .push().getKey();

        Chat chat = new Chat();
        chat.chatId = chatId;
        chat.participants = Arrays.asList(myUid, otherUid);
        chat.lastMessage = "";
        chat.lastMessageTime = System.currentTimeMillis();

        DatabaseReference root = FirebaseDatabase.getInstance().getReference();

        root.child("chats").child(chatId).setValue(chat);
        root.child("userChats").child(myUid).child(chatId).setValue(true);
        root.child("userChats").child(otherUid).child(chatId).setValue(true);

        openChat(chatId, otherUid);
    }

    private void openChat(String chatId, String otherUid) {
        Bundle b = new Bundle();
        b.putString("chatId", chatId); // Used in ChatFragment
        b.putString("userId", otherUid); // Used in ChatFragment

        NavHostFragment.findNavController(this)
                .navigate(R.id.chatFragment, b);
    }


    private void inviteContact(String phone) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT,
                "Hey! Join me on this chat app 🚀");
        startActivity(Intent.createChooser(intent, "Invite via"));
    }

    private String generateChatId(String uid1, String uid2) {
        return uid1.compareTo(uid2) < 0 ? uid1 + "_" + uid2 : uid2 + "_" + uid1;
    }


    private String normalize(String phone) {
        return phone.replaceAll("[^0-9]", "");
    }
}