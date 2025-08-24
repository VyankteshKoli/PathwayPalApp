package com.example.pathwaypalapp;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.OpenForTesting;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import android.app.DownloadManager;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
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

import de.hdodenhof.circleimageview.CircleImageView;

/** @noinspection ALL*/
public class Profilepage extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {


    TextView name,email,date,phoneno,gender,degree;

     ProgressBar progressbar;

    private String NAME,EMAIL,DATE,GENDERR,DEGREEE;

    CircleImageView profileimage;
    private FirebaseAuth authProfile;

    private static final int PICK_IMAGE_REQUEST = 1;


    private StorageReference storageReference;
    private FirebaseUser firebaseUser;
    private DrawerLayout drawerLayout;
    BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.profilepage);

        Toolbar toolbar = findViewById(R.id.toolbar); //Ignore red line errors
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.open_nav, R.string.close_nav);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();


        name = findViewById(R.id.name);
        email = findViewById(R.id.email);
        gender = findViewById(R.id.gender);
        degree = findViewById(R.id.degree);
        date = findViewById(R.id.date);
        profileimage = findViewById(R.id.profileimage);

       progressbar = findViewById(R.id.progressbar);

        authProfile = FirebaseAuth.getInstance();
        firebaseUser = authProfile.getCurrentUser();


        if (firebaseUser != null && firebaseUser.getPhotoUrl() != null) {
            // Load user's current profile image using Glide
            Glide.with(this)
                    .load(firebaseUser.getPhotoUrl())
                    .apply(RequestOptions.diskCacheStrategyOf(DiskCacheStrategy.NONE)) // Disable caching
                    .into(profileimage);
        } else {
            // User does not have a profile photo available
            // Set a default image or display a placeholder
            profileimage.setImageResource(R.drawable.sender);
        }




        if(firebaseUser == null)
        {
            Toast.makeText(Profilepage.this,"Something Went Wrong! User's Details Are Not Avilable At The Moment",Toast.LENGTH_LONG).show();
        }
        else{

            checkifEmailVerified(firebaseUser);
            progressbar.setVisibility(View.VISIBLE);
            showUserProfile(firebaseUser);
        }
    }
    private void checkifEmailVerified(FirebaseUser firebaseUser) {

        if (!firebaseUser.isEmailVerified()) {
            showAlertDialog();
        }
    }
    private void showAlertDialog() {

        //Setup the Alert Builder
        AlertDialog.Builder builder = new AlertDialog. Builder(Profilepage.this);
        builder.setTitle("Email Not Verified");
        builder.setMessage("Please Verify your Email now. You can Not Login without Email Verification.");
        //Open Email Apps if User clicks/taps Continue button
        builder.setPositiveButton( "Continue", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                Intent intent = new Intent(Intent.ACTION_MAIN);
                intent.addCategory (Intent.CATEGORY_APP_EMAIL);
                intent.addFlags (Intent.FLAG_ACTIVITY_NEW_TASK); // To email app in new window and not within our app
                startActivity (intent);
            }
        });
        //Create the AlertDialog
        AlertDialog alertDialog = builder.create();
        //Show the AlertDialog
        alertDialog.show();
    }
    private void showUserProfile(FirebaseUser firebaseUser) {

        String userID = firebaseUser.getUid();

        //Extracting User Reference from Database for "Registered Users"
        DatabaseReference referenceProfile = FirebaseDatabase.getInstance().getReference ( "Registered Users");
        referenceProfile.child(userID).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                ReadWriteUsersDetails readUserDetails = snapshot.getValue(ReadWriteUsersDetails.class);
                if (readUserDetails != null) {
                    NAME = firebaseUser.getDisplayName();
                    EMAIL = firebaseUser.getEmail();

                    DATE = readUserDetails.DOB;
                    GENDERR = readUserDetails.GENDER;
                    DEGREEE = readUserDetails.DEGREE;

                    name.setText("Heyy, " + NAME + " !");
                    email.setText(EMAIL);
                    date.setText(DATE);
                    gender.setText(GENDERR);
                    degree.setText(DEGREEE);

                    // set the dp profile
                    Uri uri = firebaseUser.getPhotoUrl();
                    //imageview setImageUri()
                    Picasso.with(Profilepage.this).load(uri).into(profileimage);
                }
                else
                {
                    Toast.makeText(Profilepage.this, "Something went wrong!", Toast.LENGTH_LONG).show();
                }
                progressbar.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(Profilepage.this, "Something went wrong!", Toast.LENGTH_LONG).show();
                progressbar.setVisibility(View.GONE);
            }
        });
    }



    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {

        int id = item.getItemId();

        if (id == R.id.nav_profile) {
            // This is already the Chatbotpage activity, no need to start it again.
            // If you have specific logic to handle, put it here.
        } else if (id == R.id.nav_about) {

            Intent intent = new Intent(Profilepage.this, test_page.class);
            startActivity(intent);
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        } else if (id == R.id.nav_chatbot) {

            Intent intent = new Intent(Profilepage.this, Chatbotpage.class);
            startActivity(intent);
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        }
        else if (id == R.id.nav_logout) {
            Intent intent = new Intent(Profilepage.this, Logoutpage.class);
            startActivity(intent);
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        }
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected (@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_refresh) {
            startActivity(getIntent());
            finish();
            overridePendingTransition(0,0);
        }
        else {
            if (id == R.id.menu_update_profile)
            {
                Intent intent = new Intent(Profilepage.this,UpdateProfile.class);
                startActivity(intent);
            }
            else if(id == R.id.menu_change_password)
            {
                Intent intent = new Intent(Profilepage.this,ChangePasswordProfile.class);
                startActivity(intent);
            }
            else if(id == R.id.menu_logout_profile)
            {
                authProfile.signOut();
                Toast.makeText(Profilepage.this,"Logged Out",Toast.LENGTH_LONG).show();
                Intent intent = new Intent(Profilepage.this,loginpage.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
            else
            {
                Toast.makeText(Profilepage.this,"Something Went Wrong",Toast.LENGTH_LONG).show();
            }
        }
        return super.onOptionsItemSelected(item);
    }


    // For 3 dot (Menu)

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu, menu);
        return true;
    }





    // back pressed
    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

}
