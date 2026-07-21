package com.company.chatapp.views;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.Settings;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.company.chatapp.R;
import com.company.chatapp.databinding.ActivityEditProfileBinding;
import com.company.chatapp.logins.SignupActivity;
import com.company.chatapp.models.User;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.Firebase;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.squareup.picasso.Picasso;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.util.ArrayList;

public class EditProfileActivity extends AppCompatActivity {
    ActivityEditProfileBinding binding;
    FirebaseAuth auth=FirebaseAuth.getInstance();
    FirebaseUser currUser;
    FirebaseDatabase database= FirebaseDatabase.getInstance();
    DatabaseReference databaseReference=database.getReference();
    String userName,UserId,UserEmail,ImageUrl;
    ValueEventListener valueEventListener;
    ActivityResultLauncher<String[]> permissionResultLauncher;
    int deniedPermissionCount=0;
    ArrayList<String> permissionsList=new ArrayList<>();
    ActivityResultLauncher<Intent> photoPickerResultLauncher;
    ActivityResultLauncher<Intent> cropPhotoResultLauncher;
    Uri croppedImageUri;boolean imageControl=false;
    FirebaseStorage storage=FirebaseStorage.getInstance();
    StorageReference storageRef=storage.getReference().child("images");
    String updateProfileImageUrl;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding=ActivityEditProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbarEditProfile.setNavigationOnClickListener(v->{
            finish();
        });
        if (Build.VERSION.SDK_INT > 33){
            permissionsList.add(Manifest.permission.READ_MEDIA_IMAGES);
            permissionsList.add(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED);
        }else if(Build.VERSION.SDK_INT > 32) {
            permissionsList.add(Manifest.permission.READ_MEDIA_IMAGES);
        }else{
            permissionsList.add(Manifest.permission.READ_EXTERNAL_STORAGE);
        }
        multiplePermissions();
        registerActivityForPhotoPicker();
        registerActivityForPhotoCrop();

        currUser=auth.getCurrentUser();
        getAndShowUserInfo();
        binding.editPfpBtn.setOnClickListener(v->{
            if(hasPermission()){
                openPhotoPicker();
            }else{
                shouldShowPermissionRationalIfNeeded();
            }
        });
        binding.backBtn.setOnClickListener(v->{
            Intent intent=new Intent(EditProfileActivity.this,MainActivity.class);
            startActivity(intent);
            finish();
        });
        binding.EditProfileBtn.setOnClickListener(v->{
            updateUserInfo();
        });
    }

    public void updateUserInfo() {
        binding.progressBarEditProfile.setVisibility(View.INVISIBLE);
        binding.EditProfileBtn.setEnabled(false);

        StorageReference imageRef= storageRef.child(currUser.getUid());
        if(imageControl){
            imageRef.putFile(croppedImageUri).addOnSuccessListener(taskSnapshot -> {
                StorageReference uploadImageRef=storageRef.child(currUser.getUid());
                uploadImageRef.getDownloadUrl().addOnSuccessListener(uri->{
                    updateProfileImageUrl=uri.toString();
                    updateUserData();
                });
            }).addOnFailureListener(e->{
                Toast.makeText(this,e.getLocalizedMessage(),Toast.LENGTH_SHORT).show();
                binding.progressBarEditProfile.setVisibility(View.INVISIBLE);
                binding.EditProfileBtn.setEnabled(true);
            });
        }else{
            updateProfileImageUrl=ImageUrl;
            updateUserData();
        }

    }

    public void updateUserData() {
        String updateUserName=binding.editUserName.getText().toString().trim();
        databaseReference.child(currUser.getUid()).child("userName").setValue(updateUserName);
        databaseReference.child(currUser.getUid()).child("imageUrl").setValue(updateProfileImageUrl);
        Toast.makeText(this,"Profile updated successfully",Toast.LENGTH_SHORT).show();
        finish();
    }

    public void getAndShowUserInfo(){
        if(currUser!=null) {
           valueEventListener= databaseReference.child(currUser.getUid()).addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    User user = dataSnapshot.getValue(User.class);
                    if(user!=null){
                        UserId=user.getUserId();
                        userName=user.getUserName();
                        UserEmail=user.getUserEmail();
                        ImageUrl = user.getImageUrl();

                        binding.editUserName.setText(userName);
                        if(ImageUrl.equals("null")){
                            binding.editPfpBtn.setImageResource(R.drawable.account);
                        }else{
                            Picasso.get().load(ImageUrl).into(binding.editPfpBtn);
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(EditProfileActivity.this,error.getMessage(),Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
    public void multiplePermissions(){
        permissionResultLauncher = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
            boolean allGranted = true;
            for(Boolean isAllowed : result.values()){
                if(!isAllowed){
                    allGranted = false;
                    break;
                }
            }
            if(allGranted){
                openPhotoPicker();
            }else {
                deniedPermissionCount++;
                if (deniedPermissionCount < 2) {
                    shouldShowPermissionRationalIfNeeded();
                }else{
                    AlertDialog.Builder builder=new AlertDialog.Builder(EditProfileActivity.this);
                    builder.setTitle("Chat App");
                    builder.setMessage("Please grant all permissions to continue");
                    builder.setPositiveButton("OK", (dialog, which) -> {
                        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                        Uri uri = Uri.fromParts("package", getPackageName(), null);
                        intent.setData(uri);
                        startActivity(intent);
                        dialog.dismiss();
                    });
                    builder.setNegativeButton("Cancel", (dialog, which) -> {
                        dialog.dismiss();
                    });
                    builder.create().show();
                }
            }
        });
    }
    public  void  registerActivityForPhotoPicker(){
        photoPickerResultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            int resultCode = result.getResultCode();
            Intent data=result.getData();
            if(resultCode==RESULT_OK && data!=null){
                Uri uncroppedImageUri=data.getData();
                cropSelectedImage(uncroppedImageUri);
            }
        });
    }
    public void registerActivityForPhotoCrop(){
        cropPhotoResultLauncher=registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), cropResult -> {
            int resultCode = cropResult.getResultCode();
            Intent data = cropResult.getData();

            if(resultCode == RESULT_OK && data!=null) {
                croppedImageUri= UCrop.getOutput(data);
                if(croppedImageUri!=null){
                    Picasso.get().load(croppedImageUri)
                            .into(binding.editPfpBtn);
                    imageControl=true;
                }
            }else if(resultCode == UCrop.RESULT_ERROR && data!=null){
                Toast.makeText(this,UCrop.getError(data).getLocalizedMessage(),Toast.LENGTH_SHORT).show();
            }
        });
    }
    public void openPhotoPicker(){
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        photoPickerResultLauncher.launch(intent);

    }
    public  void cropSelectedImage(Uri sourceUri) {
        Uri destinationUri = Uri.fromFile(new File(getCacheDir(), "cropped" + System.currentTimeMillis()));
        Intent croppedIntent = UCrop.of(sourceUri,destinationUri)
                .withAspectRatio(1,1)
                .getIntent(EditProfileActivity.this);
        cropPhotoResultLauncher.launch(croppedIntent);
    }
    public void shouldShowPermissionRationalIfNeeded(){

        ArrayList<String> deniedPermissions = new ArrayList<>();

        for(String permission : permissionsList){
            if(ActivityCompat.shouldShowRequestPermissionRationale(this,permission)){
                deniedPermissions.add(permission);
            }
        }

        if(!deniedPermissions.isEmpty()) {
            Snackbar.make(binding.mainEditProfile, "Please grant all permissions to continue", Snackbar.LENGTH_INDEFINITE)
                    .setAction("OK", v -> {
                        permissionResultLauncher.launch(deniedPermissions.toArray(new String[0]));
                    }).show();
        } else {
            permissionResultLauncher.launch(permissionsList.toArray(new String[0]));
        }
    }
    public boolean hasPermission(){
        for(String permission : permissionsList){
            if(ContextCompat.checkSelfPermission(this,permission)!= PackageManager.PERMISSION_GRANTED){
                return false;
            }
        }
        return true;
    }
    @Override
    protected void onPause(){
        super.onPause();
        if(valueEventListener!=null){
            databaseReference.child(currUser.getUid()).removeEventListener(valueEventListener);
        }
    }
    @Override
    protected void onResume(){
        super.onResume();
        if(valueEventListener!=null){
            databaseReference.child(currUser.getUid()).addValueEventListener(valueEventListener);
        }

    }
}