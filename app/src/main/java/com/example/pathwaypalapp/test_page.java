package com.example.pathwaypalapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class test_page extends AppCompatActivity {

    RadioGroup edu;
    EditText q2, q3, q4, q5, q6, q7, q8;    // q1 is CheckBox
    RadioButton ssc, hsc, diploma, graduate, postgraduate;
    TextView submit;
    ProgressBar progressBar;

    ImageView exit;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.test_page);

        q2 = findViewById(R.id.q2);
        q3 = findViewById(R.id.q3);
        q4 = findViewById(R.id.q4);
        q5 = findViewById(R.id.q5);
        q6 = findViewById(R.id.q6);
        q7 = findViewById(R.id.q7);
        q8 = findViewById(R.id.q8);

        edu = findViewById(R.id.edu);

        ssc = findViewById(R.id.ssc);
        hsc = findViewById(R.id.hsc);
        diploma = findViewById(R.id.diploma);
        graduate = findViewById(R.id.graduate);
        postgraduate = findViewById(R.id.postgraduate);

        submit = findViewById(R.id.submit);
        progressBar = findViewById(R.id.progressbar);

        exit = findViewById(R.id.exit);

        exit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(test_page.this,Chatbotpage.class);
                startActivity(intent);
            }
        });


        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // RadioButton SetErrors
                RadioGroup eduRadioGroup = findViewById(R.id.edu);
                int selectedId = eduRadioGroup.getCheckedRadioButtonId();
                if (selectedId == -1) {
                    // No radio button is selected, show an error message
                    Toast.makeText(test_page.this, "Please Select an Education Level", Toast.LENGTH_SHORT).show();
                    return;
                }

                // EditText SetErrors
                if (q2.getText().toString().trim().isEmpty()) {
                    q2.setError("Current Profession Must be Required");
                    return;
                }
                if (q3.getText().toString().trim().isEmpty()) {
                    q3.setError("Your Goals Must be Required");
                    return;
                }
                if (q4.getText().toString().trim().isEmpty()) {
                    q4.setError("This Field Cannot be Empty");
                    return;
                }
                if (q5.getText().toString().trim().isEmpty()) {
                    q5.setError("Your Interest Must be Required");
                    return;
                }
                if (q6.getText().toString().trim().isEmpty()) {
                    q6.setError("This Field Cannot be Empty");
                    return;
                }
                if (q7.getText().toString().trim().isEmpty()) {
                    q7.setError("Your Hobby Must be Required");
                    return;
                }
                if (q8.getText().toString().trim().isEmpty()) {
                    q8.setError("This Field Cannot be Empty");
                    return;
                }

                // All Filled Entered then Its Execute
                Intent intent = new Intent(test_page.this, Chatbotpage.class);
                startActivity(intent);
                finish();
                Toast.makeText(test_page.this, "Test was Submitted", Toast.LENGTH_SHORT).show();
                progressBar.setVisibility(View.GONE);
            }
        });

    }
}
