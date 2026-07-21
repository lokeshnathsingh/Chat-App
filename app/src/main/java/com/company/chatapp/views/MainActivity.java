package com.company.chatapp.views;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.company.chatapp.R;
import com.company.chatapp.adapters.UserAdapter;
import com.company.chatapp.databinding.ActivityMainBinding;
import com.company.chatapp.logins.LoginActivity;
import com.company.chatapp.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

     ActivityMainBinding binding;

     FirebaseAuth auth;
     DatabaseReference databaseRef;

     UserAdapter userAdapter;
     ArrayList<User> userList;

     ValueEventListener valueEventListener;

     String currUserId;
     String currUserName;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        auth = FirebaseAuth.getInstance();

        databaseRef = FirebaseDatabase
                .getInstance()
                .getReference("Users");


        FirebaseUser currentUser = auth.getCurrentUser();

        if (currentUser == null) {

            startActivity(
                    new Intent(
                            MainActivity.this,
                            LoginActivity.class
                    )
            );

            finish();

            return;
        }

        currUserId = currentUser.getUid();

        userList = new ArrayList<>();

        binding.userRecyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );


        userAdapter = new UserAdapter(
                userList,
                this::openMessagingActivity
        );


        binding.userRecyclerView.setAdapter(userAdapter);


        binding.toolbarMain.setOverflowIcon(
                AppCompatResources.getDrawable(
                        this,
                        R.drawable.more
                )
        );


        binding.toolbarMain.setOnMenuItemClickListener(item -> {


            if (
                    item.getItemId()
                            == R.id.editProfileItem
            ) {


                Intent intent = new Intent(
                        MainActivity.this,
                        EditProfileActivity.class
                );


                startActivity(intent);


                return true;
            }


            if (
                    item.getItemId()
                            == R.id.editSignOutItem
            ) {


                if (valueEventListener != null) {

                    databaseRef.removeEventListener(
                            valueEventListener
                    );
                }


                auth.signOut();


                Intent intent = new Intent(
                        MainActivity.this,
                        LoginActivity.class
                );


                startActivity(intent);


                finish();


                return true;
            }


            return false;
        });


        retrieveUsers();
    }


    private void retrieveUsers() {


        valueEventListener =
                databaseRef.addValueEventListener(

                        new ValueEventListener() {

                            @Override
                            public void onDataChange(
                                    @NonNull DataSnapshot snapshot
                            ) {


                                userList.clear();


                                for (
                                        DataSnapshot dataSnapshot :
                                        snapshot.getChildren()
                                ) {


                                    User user =
                                            dataSnapshot.getValue(
                                                    User.class
                                            );


                                    if (
                                            user == null
                                                    ||
                                                    user.getUserId() == null
                                    ) {

                                        continue;
                                    }


                                    if (
                                            user.getUserId().equals(
                                                    currUserId
                                            )
                                    ) {


                                        currUserName =
                                                user.getUserName();


                                        continue;
                                    }

                                    userList.add(user);
                                }


                                userAdapter.notifyDataSetChanged();


                                Toast.makeText(
                                        MainActivity.this,
                                        "Users: "
                                                + userList.size(),
                                        Toast.LENGTH_SHORT
                                ).show();
                            }


                            @Override
                            public void onCancelled(
                                    @NonNull DatabaseError error
                            ) {


                                Toast.makeText(
                                        MainActivity.this,
                                        error.getMessage(),
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }
                );
    }


    private void openMessagingActivity(User user) {


        Intent intent = new Intent(
                MainActivity.this,
                MessagingActivity.class
        );


        intent.putExtra(
                "targetUserId",
                user.getUserId()
        );


        intent.putExtra(
                "targetUserName",
                user.getUserName()
        );


        intent.putExtra(
                "targetUserImageUrl",
                user.getImageUrl()
        );


        intent.putExtra(
                "currUsername",
                currUserName
        );


        intent.putExtra(
                "currUserId",
                currUserId
        );


        startActivity(intent);
    }


    @Override
    protected void onDestroy() {

        super.onDestroy();


        if (
                databaseRef != null
                        &&
                        valueEventListener != null
        ) {


            databaseRef.removeEventListener(
                    valueEventListener
            );
        }
        binding = null;
    }
}