package com.example.pathwaypalapp;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.os.Bundle;
import android.content.Intent;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseUser;

// ... (other imports)

public class loginpage extends AppCompatActivity {

    TextInputLayout EmailLayout,PassswordLayout;
    TextInputEditText email, password;
    TextView loginBtn, signupBtn ,forgot_password;
    ProgressBar progressbar;

    private FirebaseAuth authProfile;
    private static final String TAG = "loginpage";


    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loginpage);

      EmailLayout = findViewById(R.id.EmailLayout);
      PassswordLayout = findViewById(R.id.PasswordLayout);
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        loginBtn = findViewById(R.id.loginBtn);
        signupBtn = findViewById(R.id.signupBtn);
        forgot_password = findViewById(R.id.forgot_password);

        progressbar = findViewById(R.id.progressbar);
        authProfile = FirebaseAuth.getInstance();


        forgot_password.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Toast.makeText(loginpage.this,"Reset Password", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(loginpage.this, ForgotPassword.class));
            }
        });

        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String textEmail = email.getText().toString();
                String textPwd = password.getText().toString();
                if (TextUtils.isEmpty(textEmail)) {
                    Toast.makeText(loginpage.this, "Please Enter Your Email", Toast.LENGTH_SHORT).show();
                    EmailLayout.setError("Email is required");
                    EmailLayout.requestFocus();
                } else if (!Patterns.EMAIL_ADDRESS.matcher(textEmail).matches()) {
                    Toast.makeText(loginpage.this, "Please Re-enter Your Email", Toast.LENGTH_SHORT).show();
                    EmailLayout.setError("Valid email is Required");
                    EmailLayout.requestFocus();
                } else if (TextUtils.isEmpty(textPwd)) {
                    Toast.makeText(loginpage.this, "Please Enter Your Password", Toast.LENGTH_SHORT).show();
                    PassswordLayout.setError("Password is Required");
                    PassswordLayout.requestFocus();
                } else {

                    progressbar.setVisibility(View.VISIBLE);
                    loginUser(textEmail, textPwd);
                }
            }
        });

        signupBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                    Intent intent = new Intent(loginpage.this, sendotp.class);
                    startActivity(intent);
                }
        });
    }

    private void loginUser(String emai, String pass ) {

        authProfile.signInWithEmailAndPassword(emai,pass).addOnCompleteListener(loginpage.this,new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {

                if(task.isSuccessful())
                {
                    Toast.makeText(loginpage.this,"You are Logged In",Toast.LENGTH_LONG).show();
                    //Get instance of the current User
                    FirebaseUser firebaseUser = authProfile.getCurrentUser();
                    //Check if email is verified before user can access their profile
                    if (firebaseUser.isEmailVerified()) {
                        Toast.makeText(loginpage.this,"You are Logged In", Toast.LENGTH_SHORT).show();

                        //Open User Profile
                        //Start the UserProfileActivity

                        Intent intent = new Intent(loginpage.this,Chatbotpage.class);
                        startActivity(intent);
                        finish();

                    } else {
                        firebaseUser.sendEmailVerification();
                        authProfile.signOut(); //Sign out user
                        showAlertDialog();
                    }
                }
                else{
                    Toast.makeText(loginpage.this,"Something Went Wrong",Toast.LENGTH_LONG).show();

                    try {
                        throw task.getException();
                    } catch (FirebaseAuthInvalidUserException e) {
                        EmailLayout.setError("User does not exists or is no longer valid. Please Register Again.");
                        EmailLayout.requestFocus ();
                    } catch (FirebaseAuthInvalidCredentialsException e) {
                        EmailLayout.setError("Invalid Credentials. Kindly,Check and Re-Enter.");
                        EmailLayout.requestFocus ();
                    } catch (Exception e) {
                        Log.e(TAG, e.getMessage());
                        Toast.makeText( loginpage. this, e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
                progressbar.setVisibility(View.GONE);
            }
        });
    }

    // Alert DialogBox 
    private void showAlertDialog() {
        //Setup the Alert Builder
        AlertDialog.Builder builder = new AlertDialog. Builder(loginpage.this);
        builder.setTitle("Email Not Verified");
        builder.setMessage("Please Verify your Email now. You can Not Login without Email Verification.");
        //Open Email Apps if User clicks/taps Continue button
        builder.setPositiveButton( "Continue", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                Intent intent = new Intent(Intent.ACTION_MAIN);
                intent.addCategory (Intent.CATEGORY_APP_EMAIL);
                intent.addFlags (Intent.FLAG_ACTIVITY_NEW_TASK); // To email app in new window and not within our app
                startActivity(intent);
            }
        });
             //Create the AlertDialog
               AlertDialog alertDialog = builder.create();
             //Show the AlertDialog
                alertDialog.show();
    }


    //Check if User is already logged in. In such case, straightaway take the User to the User's profile
    @Override
    protected void onStart() {
        super.onStart();
        if (authProfile.getCurrentUser() != null) {

            Toast.makeText(loginpage.this,"Already Logged In!",Toast.LENGTH_SHORT).show();

        }
        else
        {
            Toast.makeText(loginpage.this,"You can Login Now",Toast.LENGTH_SHORT).show();
        }
    }
}