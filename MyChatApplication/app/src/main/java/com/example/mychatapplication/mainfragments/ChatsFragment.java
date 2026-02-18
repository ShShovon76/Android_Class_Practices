package com.example.mychatapplication.mainfragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mychatapplication.R;
import com.example.mychatapplication.adapters.ChatsAdapter;
import com.example.mychatapplication.entity.ChatItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;


public class ChatsFragment extends Fragment {

    private RecyclerView recyclerView;
    private ChatsAdapter adapter;
    private List<ChatItem> chatList = new ArrayList<>();

    private String myUid;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_chats, container, false);

        myUid = FirebaseAuth.getInstance().getUid();

        recyclerView = view.findViewById(R.id.rvChats);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new ChatsAdapter(chatList, chatItem -> {
            Bundle b = new Bundle();
            b.putString("userId", chatItem.otherUserId);
            b.putString("chatId", chatItem.chatId); // 🔥 VERY IMPORTANT
            NavHostFragment.findNavController(this)
                    .navigate(R.id.chatFragment, b);

        });

        recyclerView.setAdapter(adapter);

        loadChats();

        return view;
    }

    private void loadChats() {

        FirebaseDatabase.getInstance()
                .getReference("chats")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                        chatList.clear();

                        for (DataSnapshot chatSnap : snapshot.getChildren()) {

                            if (!chatSnap.child("participants").hasChild(myUid))
                                continue;

                            String chatId = chatSnap.getKey();
                            String lastMessage = chatSnap.child("lastMessage")
                                    .getValue(String.class);
                            Long time = chatSnap.child("lastMessageTime")
                                    .getValue(Long.class);

                            String otherUid = null;
                            for (DataSnapshot p : chatSnap.child("participants").getChildren()) {
                                if (!p.getKey().equals(myUid)) {
                                    otherUid = p.getKey();
                                    break;
                                }
                            }

                            if (otherUid == null) continue;

                            fetchUser(chatId, otherUid, lastMessage, time);

                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void fetchUser(String chatId, String otherUid,
                           String lastMessage, Long time) {

        FirebaseDatabase.getInstance()
                .getReference("users")
                .child(otherUid)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                        ChatItem item = new ChatItem();

                        // 🔥 THIS IS WHERE IT GOES
                        item.chatId = chatId;

                        item.otherUserId = otherUid;
                        item.name = snapshot.child("name").getValue(String.class);
                        item.profileImage = snapshot.child("imageUrl").getValue(String.class);
                        item.lastMessage = lastMessage;
                        item.lastMessageTime = time != null ? time : 0;

                        chatList.add(item);
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

}