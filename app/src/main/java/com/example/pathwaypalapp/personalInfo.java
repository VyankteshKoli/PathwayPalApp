package com.example.pathwaypalapp;

import static com.google.common.io.Files.getFileExtension;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.app.WallpaperManager;
import android.content.ContentResolver;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.webkit.MimeTypeMap;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.OnProgressListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.DexterBuilder.Permission;
import com.karumi.dexter.PermissionToken;
import com.karumi.dexter.listener.PermissionDeniedResponse;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.PermissionRequest;
import com.karumi.dexter.listener.single.PermissionListener;
import com.squareup.picasso.Picasso;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Random;

import de.hdodenhof.circleimageview.CircleImageView;

/** @noinspection ALL*/
public class personalInfo extends AppCompatActivity {

    int year, month, day;

    ProgressBar progressbar;
    RadioGroup gender;
    RadioButton male, female;
    RadioButton radioButtonRegisterGenderSelected;

    private FirebaseAuth authProfile;

    private static final int PICK_IMAGE_REQUEST = 1;
    private Uri uriImage;
    private StorageReference storageReference;
    private FirebaseUser firebaseUser;

    // info
    CircleImageView profileimage;
    TextInputEditText name, email, degree, password, confirmpassword, datepicker;
    TextView submit;
    TextInputLayout EmailLayout,NameLayout,DegreeLayout,PasswordLayout,ConfirmpasswordLayout,DateLayout;

    private static final String TAG = "personalInfo";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_personal_info);

        // all information xml
        male = findViewById(R.id.male);
        female = findViewById(R.id.female);
        gender = findViewById(R.id.gender);
        profileimage = findViewById(R.id.profileimage);
        name = findViewById(R.id.name);
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        confirmpassword = findViewById(R.id.confirmpassword);
        degree = findViewById(R.id.degree);
        submit = findViewById(R.id.submit);

        EmailLayout = findViewById(R.id.EmailLayout);
        PasswordLayout = findViewById(R.id.PasswordLayout);
        ConfirmpasswordLayout = findViewById(R.id.ConfirmpasswordLayout);
        NameLayout = findViewById(R.id.NameLayout);
        DateLayout = findViewById(R.id.DateLayout);
        DegreeLayout = findViewById(R.id.DegreeLayout);

        progressbar = findViewById(R.id.progressbar);


//         profile pic
        authProfile = FirebaseAuth.getInstance();
        firebaseUser = authProfile.getCurrentUser(); // Initialize firebaseUser after getting the current user
        storageReference = FirebaseStorage.getInstance().getReference("Display Pics");

// Check if firebaseUser is not null before accessing it
        if (firebaseUser != null && firebaseUser.getPhotoUrl() != null) {
            Uri uri = firebaseUser.getPhotoUrl();
            Picasso.with(personalInfo.this).load(uri).into(profileimage);
        }

        //chooosing image to upload
        profileimage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openFileChooser();
            }
        });


        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int selectedGenderId = gender.getCheckedRadioButtonId();
                radioButtonRegisterGenderSelected = findViewById(selectedGenderId);
                String textFullName = name.getText().toString();
                String textEmail = email.getText().toString();
                String textDoB = datepicker.getText().toString();
                String textPwd = password.getText().toString();
                String textConfirmPwd = confirmpassword.getText().toString();
                String textDegree = degree.getText().toString();
                String textGender;



                if (TextUtils.isEmpty(textFullName)) {
                    Toast.makeText( personalInfo. this,"Please Enter Your Name", Toast.LENGTH_LONG).show();
                    NameLayout.setError("Name is Required");
                    NameLayout.requestFocus();
                } else if (TextUtils.isEmpty (textEmail)) {
                    Toast.makeText(personalInfo. this,"Please Enter Your Email", Toast.LENGTH_LONG).show();
                    EmailLayout.setError("Email is Required");
                    EmailLayout.requestFocus();
                } else if (!Patterns.EMAIL_ADDRESS.matcher (textEmail).matches()) {
                    Toast.makeText( personalInfo. this, "Please Re-Enter Your Email", Toast.LENGTH_LONG).show();
                    EmailLayout.setError("Please Enter Valid Email");
                    EmailLayout.requestFocus ();
                } else if (TextUtils.isEmpty (textDoB)) {
                    Toast.makeText( personalInfo. this, "Please Enter Your Date of Birth", Toast.LENGTH_LONG). show();
                    DateLayout.setError("Date of Birth is required");
                    DateLayout.requestFocus();
                } else if (gender.getCheckedRadioButtonId() == -1) {
                    Toast.makeText( personalInfo. this, "Please Select your gender", Toast.LENGTH_LONG).show();
                    radioButtonRegisterGenderSelected.setError ("Gender is Required");
                    radioButtonRegisterGenderSelected.requestFocus();
                } else if (TextUtils.isEmpty (textDegree)) {
                    Toast.makeText( personalInfo. this, "Please Enter Your Education", Toast.LENGTH_LONG).show();
                    DegreeLayout.setError ("Education is Required");
                    DegreeLayout.requestFocus();
                }else if (TextUtils.isEmpty (textPwd)) {
                    Toast.makeText ( personalInfo.this, "Please Enter Your Password", Toast. LENGTH_LONG). show();
                    PasswordLayout.setError("Password is Required");
                    PasswordLayout.requestFocus();
                } else if (textPwd.length() < 6) {
                    Toast.makeText( personalInfo. this, "Password Should be at least 6 digits", Toast.LENGTH_LONG).show();
                    PasswordLayout.setError("Password is too Weak");
                    PasswordLayout.requestFocus();
                } else if (TextUtils.isEmpty(textConfirmPwd)) {
                    Toast.makeText( personalInfo. this, "Please Confirm Your Password", Toast.LENGTH_LONG).show();
                    ConfirmpasswordLayout.setError("Password Confirmation is Required");
                    ConfirmpasswordLayout.requestFocus();
                }else if (!textPwd.equals(textConfirmPwd)) {
                    Toast.makeText( personalInfo. this, "Please Enter Same Password", Toast.LENGTH_LONG) .show();
                    ConfirmpasswordLayout.setError("Password Confirmation is Required");
                    ConfirmpasswordLayout.requestFocus ();

                    password.clearComposingText();
                    confirmpassword.clearComposingText();
                } else {
                    textGender = radioButtonRegisterGenderSelected.getText().toString();
                    progressbar.setVisibility(View.VISIBLE);
                    registerUser(textFullName, textEmail, textDoB, textGender, textDegree, textPwd, textConfirmPwd);

                }
            }
        });


        // date picker
        datepicker = findViewById(R.id.datepicker);
        final Calendar calendar = Calendar.getInstance();
        datepicker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                year = calendar.get(Calendar.YEAR);
                month = calendar.get(Calendar.MONTH);
                day = calendar.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog = new DatePickerDialog(personalInfo.this, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {

                        month = month + 1;
                        String date = dayOfMonth + "/" + month + "/" + year;
                        datepicker.setText(date);
                    }
                }, year, month, day);
                datePickerDialog.show();
            }
        });

        // Gender
        gender.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup gender, int checkedId) {
                RadioButton male = (RadioButton) findViewById(checkedId);
                Toast.makeText(getApplicationContext(), male.getText(), Toast.LENGTH_LONG).show();
            }
        });

        // Spinner Code
        Spinner spinner = findViewById(R.id.eduspin);
        List<String> items = new ArrayList<>();
        items.add("Select");
        items.add("SSC");
        items.add("HSC");
        items.add("Diploma");
        items.add("Graduate");
        items.add("PostGraduate");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedItem = items.get(position);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

    }

    private void UploadPic() {
        if (uriImage != null) {
            //save the image with of the currently logged user
            StorageReference fileReference = storageReference.child(authProfile.getCurrentUser().getUid() + "."
                    + getFileExtension(uriImage));
            fileReference.putFile(uriImage).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                @Override
                public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
               fileReference.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                   @Override
                   public void onSuccess(Uri uri) {
                  Uri downloadUri = uri;
                  firebaseUser = authProfile.getCurrentUser();

                  // Finally set the Display Image of the User after Upload
                       UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                               .setPhotoUri(downloadUri).build();
                       firebaseUser.updateProfile(profileUpdates);
                   }
               });
                }
            });
        }
    }
        // obtain file Extension of the image
        private String getFileExtension(Uri uri)
        {
            ContentResolver cR = getContentResolver();
            MimeTypeMap mime = MimeTypeMap.getSingleton();
            return mime.getExtensionFromMimeType(cR.getType(uri));
        }


    private void openFileChooser() {

        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(intent,PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if(requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null)
        {
            uriImage = data.getData();
            profileimage.setImageURI(uriImage);
        }
    }





    private void registerUser(String textFullName, String textEmail, String textDoB, String textGender, String textDegree, String textPwd, String textConfirmPwd) {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        auth.createUserWithEmailAndPassword(textEmail, textPwd).addOnCompleteListener(personalInfo.this, new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if (task.isSuccessful()) {
                    Toast.makeText(personalInfo.this, "User Registered Successfully",Toast.LENGTH_LONG).show();
                    FirebaseUser firebaseUser = auth.getCurrentUser();

                    //update display name of user
                    UserProfileChangeRequest profileChangeRequest = new UserProfileChangeRequest.Builder().setDisplayName(textFullName).build();
                    firebaseUser.updateProfile(profileChangeRequest);


                    ReadWriteUsersDetails writeUsersDetails = new ReadWriteUsersDetails(textEmail,textDoB,textPwd,textConfirmPwd,textDegree,textGender);

                    DatabaseReference referenceProfile = FirebaseDatabase.getInstance().getReference( "Registered Users");
                    referenceProfile.child(firebaseUser.getUid()).setValue(writeUsersDetails).addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {

                            if(task.isSuccessful())
                            {
                                firebaseUser.sendEmailVerification();
                                Toast.makeText(personalInfo.this ," User Registered Successfully,Please verify your Email",Toast.LENGTH_LONG).show();
                                Intent intent = new Intent(personalInfo.this, loginpage.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(intent);
                                UploadPic();
                                finish();
                            }
                            else{
                                Toast.makeText(personalInfo.this ," User Registration Failed,Please Try Again !",Toast.LENGTH_LONG).show();
                            }
                            progressbar.setVisibility(View.GONE);
                        }
                    });

                }
                else {
                    try {
                        throw task.getException();
                    } catch (FirebaseAuthWeakPasswordException e) {
                        PasswordLayout.setError("Your Password is too Weak. Kindly use a mix of Alphabets,Number and Special Characters ");
                        PasswordLayout.requestFocus();
                    } catch (FirebaseAuthInvalidCredentialsException e) {
                        EmailLayout.setError("Your Email is invalid or already in use. Kindly Re-Enter");
                        EmailLayout.requestFocus();
                    } catch (FirebaseAuthUserCollisionException e) {
                        EmailLayout.setError("User is already Registered with this Email. Use another Email");
                        EmailLayout.requestFocus();
                    } catch (Exception e) {
                        Log.e(TAG, e.getMessage());
                        Toast.makeText( personalInfo.this, e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                    progressbar.setVisibility(View.GONE);
                }
            }
        });
    }

}

