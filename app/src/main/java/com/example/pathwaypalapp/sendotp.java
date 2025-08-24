package com.example.pathwaypalapp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.example.pathwaypalapp.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthProvider;

import java.util.concurrent.TimeUnit;

@SuppressWarnings("deprecation")
public class sendotp extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sendotp);
        @SuppressLint({"MissingInflatedId", "LocalSuppress"})

        final TextInputEditText mobile = findViewById(R.id.mobile);
        Button verifyBtn = findViewById(R.id.verifyBtn);

        @SuppressLint({"MissingInflatedId", "LocalSuppress"})
        final ProgressBar progressbar = findViewById(R.id.progressbar);


        // Action on Verify Button
        verifyBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if(TextUtils.isEmpty(mobile.getText().toString())){
                    mobile.setError("Mobile Number is Required");
                }
                else {
                    Toast.makeText(sendotp.this,"Successful",Toast.LENGTH_SHORT).show();
                }


                if(mobile.getText().toString().trim().isEmpty())
                {
                    Toast.makeText(sendotp.this, "Enter Mobile Number:", Toast.LENGTH_SHORT).show();
                    return;
                }
                progressbar.setVisibility(View.VISIBLE);
                verifyBtn.setVisibility(View.INVISIBLE);

                PhoneAuthProvider.getInstance().verifyPhoneNumber("+91" +mobile.getText().toString(),60,
                        TimeUnit.SECONDS,
                        sendotp.this,
                        new PhoneAuthProvider.OnVerificationStateChangedCallbacks(){
                            @Override
                            public void onVerificationCompleted(@NonNull PhoneAuthCredential phoneAuthCredential) {
                                progressbar.setVisibility(View.GONE);
                                verifyBtn.setVisibility(View.VISIBLE);
                            }

                            @Override
                            public void onVerificationFailed(@NonNull FirebaseException e) {
                                progressbar.setVisibility(View.GONE);
                                verifyBtn.setVisibility(View.VISIBLE);
                                Toast.makeText(sendotp.this,e.getMessage(),Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onCodeSent(@NonNull String verificationId, @NonNull PhoneAuthProvider.ForceResendingToken forceResendingToken) {
                                progressbar.setVisibility(View.GONE);
                                verifyBtn.setVisibility(View.VISIBLE);
                                Intent intent = new Intent(getApplicationContext(), com.example.pathwaypalapp.otpverification.class);
                                String str = mobile.getText().toString();
                                intent.putExtra("message_key",str);
                                intent.putExtra("verificationId",verificationId);
                                startActivity(intent);
                            }
                        });

            }
        });
    }
}