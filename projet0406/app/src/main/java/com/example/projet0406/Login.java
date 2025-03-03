package com.example.projet0406;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class Login extends AppCompatActivity {
    private EditText emailInput, passwordInput;
    private Button loginButton;
    private static final String LOGIN_URL = "http://10.11.25.161:8000/api/login";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginButton = findViewById(R.id.loginButton);

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = emailInput.getText().toString().trim();
                String password = passwordInput.getText().toString().trim();

                if (!email.isEmpty() && !password.isEmpty()) {
                    HttpRequestLogin(email, password);
                } else {
                    Toast.makeText(Login.this, "Remplis tous les champs !", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    public void HttpRequestLogin(String email, String password) {
        new Thread(() -> {
            try {
                Log.d("LOGIN_SUCCESS", "Fonction http url connexion lancé");

                URL url = new URL(LOGIN_URL);

                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Accept", "application/json"); // S'assurer que Laravel retourne du JSON
                conn.setDoOutput(true);

                // Création de l'objet JSON pour la requête
                JSONObject postData = new JSONObject();
                postData.put("email", email);
                postData.put("password", password);

                OutputStream os = conn.getOutputStream();
                os.write(postData.toString().getBytes("UTF-8"));
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode(); // Obtenir le code HTTP de la réponse
                InputStreamReader streamReader;

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    streamReader = new InputStreamReader(conn.getInputStream());
                } else {
                    streamReader = new InputStreamReader(conn.getErrorStream());
                }

                BufferedReader in = new BufferedReader(streamReader);
                StringBuilder response = new StringBuilder();
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();

                // 🔍 Vérifier si le code HTTP indique une connexion réussie (200)
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    JSONObject jsonResponse = new JSONObject(response.toString());
                    String status = jsonResponse.getString("status");

                    if (status.equals("success")) {
                        // 🔐 Récupérer le token
                        String token = jsonResponse.getJSONObject("data").getString("token");

                        // Enregistrer le token dans SharedPreferences
                        getSharedPreferences("APP_PREFS", MODE_PRIVATE)
                                .edit()
                                .putString("auth_token", token)
                                .apply();

                        runOnUiThread(() -> {
                            Log.d("LOGIN_SUCCESS", "Token enregistré, passage à PictureApplication");
                            Toast.makeText(Login.this, "Connexion réussie !", Toast.LENGTH_SHORT).show();
                            // Démarrer l'activité suivante
                            Intent intent = new Intent(Login.this, PictureApplication.class);
                            startActivity(intent);
                            finish();
                        });
                    } else {
                        // Le statut JSON indique un échec
                        String errorMessage = jsonResponse.getString("message");
                        runOnUiThread(() -> Toast.makeText(Login.this, errorMessage, Toast.LENGTH_SHORT).show());
                    }
                } else {
                    // Le serveur a retourné un code d'erreur
                    runOnUiThread(() -> Toast.makeText(Login.this, "Erreur serveur: " + responseCode, Toast.LENGTH_SHORT).show());
                }

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(Login.this, "Erreur : " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}