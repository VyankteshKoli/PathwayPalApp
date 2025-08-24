package com.example.pathwaypalapp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthProvider;

import java.util.concurrent.TimeUnit;

@SuppressWarnings("ALL")
public class otpverification extends AppCompatActivity {

    private EditText otpET1,otpET2,otpET3,otpET4,otpET5,otpET6;
    private String verificationId;
    Button verify, resendBtn;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otpverification);

        Intent intent = getIntent();
        String str = intent.getStringExtra("message_key");

        TextView otpMobile = findViewById(R.id.otpMobile);
        otpMobile.setText("+91 "+str);

        otpET1 = findViewById(R.id.otpET1);
        otpET2 = findViewById(R.id.otpET2);
        otpET3 = findViewById(R.id.otpET3);
        otpET4 = findViewById(R.id.otpET4);
        otpET5 = findViewById(R.id.otpET5);
        otpET6 = findViewById(R.id.otpET6);

        verify= findViewById(R.id.verify);

        setupOTPInputs();

        @SuppressLint({"MissingInflatedId", "LocalSuppress"})
        final ProgressBar progress = findViewById(R.id.progress);

        verificationId = getIntent().getStringExtra("verificationId");

        verify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(otpET1.getText().toString().trim().isEmpty()
                        ||otpET2.getText().toString().trim().isEmpty()
                        ||otpET3.getText().toString().trim().isEmpty()
                        ||otpET4.getText().toString().trim().isEmpty()
                        ||otpET5.getText().toString().trim().isEmpty()
                        ||otpET6.getText().toString().trim().isEmpty())
                {
                    Toast.makeText(otpverification.this, "Please Enter Valid Code", Toast.LENGTH_SHORT).show();
                    return;
                }
                String code =
                                otpET1.getText().toString() +
                                otpET2.getText().toString() +
                                otpET3.getText().toString() +
                                otpET4.getText().toString() +
                                otpET5.getText().toString() +
                                otpET6.getText().toString();

                if(verificationId != null)
                {
                    progress.setVisibility(View.VISIBLE);
                    verify.setVisibility(View.INVISIBLE);
                    PhoneAuthCredential phoneAuthCredential = PhoneAuthProvider.getCredential(verificationId,code);
                    FirebaseAuth.getInstance().signInWithCredential(phoneAuthCredential)
                            .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                                @Override
                                public void onComplete(@NonNull Task<AuthResult> task) {
                                    progress.setVisibility(View.GONE);
                                    verify.setVisibility(View.VISIBLE);
                                    if(task.isSuccessful())
                                    {
                                        Intent intent = new Intent(getApplicationContext(), personalInfo.class);
                                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                        startActivity(intent);
                                    }
                                    else
                                    {
                                        Toast.makeText(otpverification.this, "The Verification Code entered was Invalid", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            });
                }
            }
        });
        findViewById(R.id.resendBtn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PhoneAuthProvider.getInstance().verifyPhoneNumber("+91" +getIntent().getStringExtra("mobile"),
                        60,
                        TimeUnit.SECONDS,
                        otpverification.this,
                        new PhoneAuthProvider.OnVerificationStateChangedCallbacks(){
                            @Override
                            public void onVerificationCompleted(@NonNull PhoneAuthCredential phoneAuthCredential) {

                            }

                            @Override
                            public void onVerificationFailed(@NonNull FirebaseException e) {

                                Toast.makeText(otpverification.this,e.getMessage(),Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onCodeSent(@NonNull String newVerificationId, @NonNull PhoneAuthProvider.ForceResendingToken forceResendingToken) {
                                verificationId = newVerificationId;
                                Toast.makeText(otpverification.this, "OTP send successfully", Toast.LENGTH_SHORT).show();
                            }
                });
            }
        });
    }
    private void setupOTPInputs(){

        otpET1.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int count, int after) {

                if(charSequence.toString().length()==1)
                {
                    otpET2.requestFocus();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
        otpET2.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int count, int after) {

                if(charSequence.toString().length()==1)
                {
                    otpET3.requestFocus();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
        otpET3.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int count, int after) {

                if(charSequence.toString().length()==1)
                {
                    otpET4.requestFocus();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
        otpET4.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int count, int after) {

                if(charSequence.toString().length()==1)
                {
                    otpET5.requestFocus();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
        otpET5.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int count, int after) {

                if(charSequence.toString().length()==1)
                {
                    otpET6.requestFocus();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }

        });

    }
}