package com.example.pathwaypalapp;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;


/** @noinspection ALL*/

public class Chatbotpage extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {


    private DrawerLayout drawerLayout;
    BottomNavigationView bottomNavigationView;
    TextView messageTextView;
    ImageView bot_image;
    CircleImageView sender_img;
    private FirebaseAuth authProfile;
    private FirebaseUser firebaseUser;

    TextView bot_msg;

    //CHATBOT

    private RecyclerView recyclerView;
    private ChatAdapter adapter;
    private List<ChatMessage> chatMessages;
    private EditText inputEditText;
    private CardView sendButton;

    public String userInput, s ;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chatbotpage);

        Toolbar toolbar = findViewById(R.id.toolbar); //Ignore red line errors
        setSupportActionBar(toolbar);


        recyclerView = findViewById(R.id.recyclerView);
        inputEditText = findViewById(R.id.inputEditText);
        sendButton = findViewById(R.id.sendButton);
        bot_msg = findViewById(R.id.bot_msg);

        chatMessages = new ArrayList<>();
        adapter = new ChatAdapter(chatMessages);
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));

        }

        //recyclerView.setAdapter(adapter);
        recyclerView = findViewById(R.id.recyclerView); // Ensure this matches the ID in your XML layout file
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));

            // Instantiate your adapter (ChatAdapter) and set it to the recyclerView
            chatMessages = new ArrayList<>();
            adapter = new ChatAdapter(chatMessages);
            recyclerView.setAdapter(adapter);

            recyclerView.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(View v, int left, int top, int right, int bottom, int oldLeft, int oldTop, int oldRight, int oldBottom) {
                    if (bottom < oldBottom) {
                        recyclerView.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                recyclerView.smoothScrollToPosition(adapter.getItemCount());
                            }
                        }, 100);
                    }
                }
            });
        } else {
            // Handle case where recyclerView is not found
            Log.e("Chatbotpage", "RecyclerView not found in layout XML");
        }

        sendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Get the user input from the EditText
                userInput = inputEditText.getText().toString();

                // Check if the input is not empty
                if (!userInput.isEmpty()) {

                    // Add user message to chatMessages list
                    chatMessages.add(new ChatMessage(userInput, ChatMessage.USER_MESSAGE));

                    // Notify the adapter that the dataset has changed
                    adapter.notifyDataSetChanged();


                    // Clear the EditText after sending the message
                    inputEditText.setText("");

                    // Send the user input to the server for processing
                    new SendDataTask().execute();

                    String postExeStr = s;



                } else {
                    // Handle case where user input is empty
                    Toast.makeText(Chatbotpage.this, "Please enter a message", Toast.LENGTH_SHORT).show();
                }
            }
        });


        authProfile = FirebaseAuth.getInstance();
        firebaseUser = authProfile.getCurrentUser();

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.open_nav, R.string.close_nav);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_chatbot) {
            // This is already the Chatbotpage activity, no need to start it again.
            // If you have specific logic to handle, put it here.
        } else if (id == R.id.nav_profile) {

            Intent intent = new Intent(Chatbotpage.this, Profilepage.class);
            startActivity(intent);
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);

        } else if (id == R.id.nav_about) {

            Intent intent = new Intent(Chatbotpage.this, test_page.class);
            startActivity(intent);
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);


//            Intent intent = new Intent(Chatbotpage.this, Aboutuspage.class);
//            startActivity(intent);
//            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);


        } else if (id == R.id.nav_logout) {
            authProfile.signOut();
            Toast.makeText(Chatbotpage.this, "Logged Out", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(Chatbotpage.this, loginpage.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    @SuppressWarnings("ALL")
    class SendDataTask extends AsyncTask<Void, Void, String> {

        @Override
        protected String doInBackground(Void... voids) {
            List<Integer> features = new ArrayList<>();
            // Add your feature values to the list

            String predictions = "";  

            try {
                String serverAddress = "192.168.186.154";
                int serverPort = 1234;

                Socket socket = new Socket(serverAddress, serverPort);
                OutputStreamWriter out = new OutputStreamWriter(socket.getOutputStream());
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                // Send data to server
                out.write(userInput);
                out.flush();

                // Receive predictions from server
                predictions = in.readLine();

                in.close();
                out.close();
                socket.close();
            } catch (Exception e) {
                e.printStackTrace();
            }

            return predictions;
        }

        //        @Override
        protected void onPostExecute(@NonNull String predictions) {
            // Handle predictions received from server
            s = predictions.toString();

            // Add bot message to chatMessages list
            chatMessages.add(new ChatMessage(s, ChatMessage.BOT_MESSAGE));
            adapter.notifyDataSetChanged();

            Log.d("Predictions", predictions.toString());
        }
    }

}




//    class HttpRequestTask extends AsyncTask<String, Void, String> {
//
//        @Override
//        protected String doInBackground(String... params) {
//            String userSentence = params[0];
//            OkHttpClient client = new OkHttpClient();
//
//            RequestBody formBody = new FormBody.Builder()
//                    .add("inputMessage", userSentence)
//                    .build();
//
//            Request request = new Request.Builder()
//                    .url("http://127.0.0.1:5000/predict") // Replace with your actual server address
//                    .post(formBody)
//                    .build();
//
//            try (Response response = client.newCall(request).execute()) {
//                if (response.isSuccessful()) {
//                    return response.body().string();
//                }
//            } catch (IOException e) {
//                e.printStackTrace();
//            }
//            return null;
//        }
//
//        @Override
//        protected void onPostExecute(String result) {
//            if (result != null && !result.isEmpty()) {
//                try {
//                    // Trim the response and handle JSON parsing errors
//                    String trimmedResponse = result.trim();
//                    JSONObject jsonResponse = new JSONObject(trimmedResponse);
//
//                    // Check if the response contains the "response" key
//                    if (jsonResponse.has("responses")) {
//                        // Get the value associated with the "response" key
//                        String botResponse = jsonResponse.getString("responses");
//                        bot_msg.setText(botResponse);
//                    } else {
//                        // Handle case where response format is incorrect
//                        Toast.makeText(Chatbotpage.this, "Malformed response from server", Toast.LENGTH_SHORT).show();
//                    }
//                } catch (JSONException e) {
//                    // Handle JSON parsing errors
//                    Log.e("HttpRequestTask", "Error parsing JSON: " + e.getMessage());
//                    e.printStackTrace();
//                    Toast.makeText(Chatbotpage.this, "Error parsing server response", Toast.LENGTH_SHORT).show();
//                }
//            } else {
//                // Handle case where result is null or empty
//                Toast.makeText(Chatbotpage.this, "Failed to get response from server", Toast.LENGTH_SHORT).show();
//            }
//        }
//
//    }