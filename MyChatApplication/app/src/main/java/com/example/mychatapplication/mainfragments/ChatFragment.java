package com.example.mychatapplication.mainfragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.mychatapplication.R;
import com.example.mychatapplication.adapters.MessageAdapter;
import com.example.mychatapplication.entity.Message;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class ChatFragment extends Fragment {

    private String senderId, receiverId, chatId;
    private String receiverImage, myImage;

    private DatabaseReference chatRef, usersRef;

    private EditText etMessage;
    private RecyclerView rvMessages;
    private ImageView btnSend, imgProfile;
    private ImageButton btnBack;
    private TextView tvName, tvUserStatus;
    private LinearLayout typingIndicator;

    private final List<Message> messageList = new ArrayList<>();
    private MessageAdapter adapter;
    private boolean isMyImageLoaded = false;
    private boolean isReceiverLoaded = false;
    private ValueEventListener receiverListener;
    private ValueEventListener messageListener;


    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_chat, container, false);

        // ---------- UI ----------
        imgProfile = view.findViewById(R.id.imgUserProfile);
        tvName = view.findViewById(R.id.tvUserName);
        tvUserStatus = view.findViewById(R.id.tvUserStatus);
        typingIndicator = view.findViewById(R.id.typingIndicator);

        btnBack = view.findViewById(R.id.btnChatBack);
        etMessage = view.findViewById(R.id.etMessage);
        rvMessages = view.findViewById(R.id.rvChatMessages);
        btnSend = view.findViewById(R.id.btnSend);

        rvMessages.setLayoutManager(new LinearLayoutManager(requireContext()));

        btnBack.setOnClickListener(v -> requireActivity().onBackPressed());

        // ---------- DATA ----------
        senderId = FirebaseAuth.getInstance().getUid();
        receiverId = getArguments() != null ? getArguments().getString("userId") : null;
        if (getArguments() != null && getArguments().containsKey("chatId")) {
            chatId = getArguments().getString("chatId");
        } else {
            chatId = generateChatId(senderId, receiverId);
        }


        if (senderId == null || receiverId == null) {
            Toast.makeText(getContext(), "Unable to open chat", Toast.LENGTH_SHORT).show();
            requireActivity().onBackPressed();
            return view;
        }

        chatRef = FirebaseDatabase.getInstance()
                .getReference("chats")
                .child(chatId);


        loadUserInfo();
        setupTypingListener();

        btnSend.setOnClickListener(v -> sendMessage());

        return view;
    }

    /* ================= LOAD USER INFO ================= */

    private void loadUserInfo() {

        usersRef = FirebaseDatabase.getInstance().getReference("users");

        // 🔥 Load MY image
        usersRef.child(senderId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snap) {
                        myImage = snap.child("imageUrl").getValue(String.class);
                        isMyImageLoaded = true;
                        tryInitAdapter();
                    }

                    @Override public void onCancelled(@NonNull DatabaseError error) {}
                });

        // 🔥 Listen RECEIVER (online, typing, image)
        receiverListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snap) {

                if (!isAdded()) return; // 🔥 VERY IMPORTANT

                String name = snap.child("name").getValue(String.class);
                receiverImage = snap.child("imageUrl").getValue(String.class);
                Boolean online = snap.child("online").getValue(Boolean.class);
                Long lastSeen = snap.child("lastSeen").getValue(Long.class);
                String typingTo = snap.child("typingTo").getValue(String.class);

                tvName.setText(name);

                if (online != null && online) {
                    tvUserStatus.setText("online");
                } else if (lastSeen != null) {
                    tvUserStatus.setText("last seen " + getTimeAgo(lastSeen));
                } else {
                    tvUserStatus.setText("offline");
                }

                typingIndicator.setVisibility(
                        senderId.equals(typingTo) ? View.VISIBLE : View.GONE
                );

                // 🔥 SAFE GLIDE
                Glide.with(ChatFragment.this)
                        .load(receiverImage)
                        .placeholder(R.drawable.ic_profile)
                        .into(imgProfile);

                isReceiverLoaded = true;
                tryInitAdapter();
            }

            @Override public void onCancelled(@NonNull DatabaseError error) {}
        };

        usersRef.child(receiverId).addValueEventListener(receiverListener);

    }
    private void tryInitAdapter() {

        if (!isMyImageLoaded || !isReceiverLoaded) return;
        if (adapter != null) return;

        adapter = new MessageAdapter(
                messageList,
                senderId,
                myImage,
                receiverImage
        );

        rvMessages.setAdapter(adapter);
        listenMessages();
    }


    /* ================= SEND MESSAGE ================= */

    private void sendMessage() {

        String text = etMessage.getText().toString().trim();
        if (text.isEmpty()) return;

        String messageId = chatRef.child("messages").push().getKey();
        if (messageId == null) return;

        Message msg = new Message();
        msg.senderId = senderId;
        msg.receiverId = receiverId;
        msg.text = text;
        msg.timestamp = System.currentTimeMillis();
        msg.isSeen = false;

        chatRef.child("messages")
                .child(messageId)
                .setValue(msg);

        HashMap<String, Object> chatMeta = new HashMap<>();
        chatMeta.put("lastMessage", text);
        chatMeta.put("lastMessageTime", msg.timestamp);
        chatMeta.put("participants/" + senderId, true);
        chatMeta.put("participants/" + receiverId, true);

        chatRef.updateChildren(chatMeta);

        etMessage.setText("");
        usersRef.child(senderId).child("typingTo").setValue("");
    }

    /* ================= LISTEN + SEEN ================= */

    private void listenMessages() {

        messageListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if (!isAdded()) return; // 🔥 PREVENT CRASH

                messageList.clear();

                for (DataSnapshot snap : snapshot.getChildren()) {
                    Message msg = snap.getValue(Message.class);
                    if (msg == null) continue;

                    if (msg.receiverId.equals(senderId) && !msg.isSeen) {
                        snap.getRef().child("isSeen").setValue(true);
                    }

                    messageList.add(msg);
                }

                adapter.notifyDataSetChanged();
                rvMessages.scrollToPosition(messageList.size() - 1);
            }

            @Override public void onCancelled(@NonNull DatabaseError error) {}
        };

        chatRef.child("messages").addValueEventListener(messageListener);

    }

    /* ================= TYPING ================= */

    private void setupTypingListener() {
        etMessage.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int i, int i1, int i2) {}

            @Override
            public void onTextChanged(CharSequence s, int i, int i1, int i2) {
                usersRef.child(senderId)
                        .child("typingTo")
                        .setValue(s.length() > 0 ? receiverId : "");
            }

            @Override public void afterTextChanged(Editable s) {}
        });
    }

    /* ================= ONLINE / OFFLINE ================= */

    @Override
    public void onResume() {
        super.onResume();

        usersRef.child(senderId).child("online").setValue(true);

        View nav = requireActivity().findViewById(R.id.bottom_navigation);
        if (nav != null) nav.setVisibility(View.GONE);
    }

    @Override
    public void onPause() {
        super.onPause();

        usersRef.child(senderId).child("online").setValue(false);
        usersRef.child(senderId).child("lastSeen").setValue(System.currentTimeMillis());
        usersRef.child(senderId).child("typingTo").setValue("");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        View nav = requireActivity().findViewById(R.id.bottom_navigation);
        if (nav != null) nav.setVisibility(View.VISIBLE);
    }

    /* ================= UTILS ================= */

    private String generateChatId(String a, String b) {
        return a.compareTo(b) < 0 ? a + "_" + b : b + "_" + a;
    }

    private String getTimeAgo(long time) {
        long diff = System.currentTimeMillis() - time;
        long min = diff / (1000 * 60);
        if (min < 1) return "just now";
        if (min < 60) return min + " min ago";
        long hrs = min / 60;
        if (hrs < 24) return hrs + " hrs ago";
        return (hrs / 24) + " days ago";
    }
}

