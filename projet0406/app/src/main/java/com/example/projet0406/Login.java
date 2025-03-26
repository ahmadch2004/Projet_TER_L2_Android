package com.example.projet0406;

import android.content.Intent;
import android.content.SharedPreferences;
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
    private Button loginButton, signupButton;
    private static final String LOGIN_URL = "http://10.11.25.161:80/api/login";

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

        SharedPreferences prefs = getSharedPreferences("APP_PREFS", MODE_PRIVATE);
        String token = prefs.getString("auth_token", "");

        if (!token.isEmpty()) {
            // si un token est présent, rediriger directement vers l'application principale
            Intent intent = new Intent(Login.this, PictureApplication.class);
            startActivity(intent);
            finish();
        }

        //variables pour le email et password entrées
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);

        //le bouton du login
        loginButton = findViewById(R.id.loginButton);

        //le bouton de signup
        signupButton = findViewById(R.id.signupButton);

        //comportement quand on clique le bouton login
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = emailInput.getText().toString().trim(); //trim pour enlever les extra espaces vides
                String password = passwordInput.getText().toString().trim();


                //si les 2 champs sont remplis, appeler HttpRequestLogin, sinon, indiquer à l'utilisateur qu'il doit remplir tous les champs
                if (!email.isEmpty() && !password.isEmpty()) {
                    HttpRequestLogin(email, password);
                } else {
                    Toast.makeText(Login.this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                }
            }
        });

        //quand on clique le bouton de signup, on est redirigé vers l'activité signupActivity
        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Login.this, SignupActivity.class);
                startActivity(intent);
            }
        });
    }

    public void HttpRequestLogin(String email, String password) {

        //effectué en dehors du thread principal (nouveau thread) de l’interface utilisateur pour eviter de figer l’UI.
        new Thread(() -> {
            try {
                Log.d("LOGIN_SUCCESS", "Fonction http url connexion lancé");

                URL url = new URL(LOGIN_URL);


                //requete http
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Accept", "application/json"); // s'assurer que Laravel retourne du JSON
                conn.setDoOutput(true);

                // creation de l'objet JSON pour la requete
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

                // vérifier si le code HTTP indique une connexion réussie (200)
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    Log.d("LOGIN_SUCCESS", "réponse requête Ok");
                    JSONObject jsonResponse = new JSONObject(response.toString());
                    String status = jsonResponse.getString("status");

                    if (status.equals("success")) {
                        // récupérer le token
                        Log.d("LOGIN_SUCCESS", " status Success");
                        String token = jsonResponse.getJSONObject("data").getString("token");
                        int userId = jsonResponse.getJSONObject("data").getJSONObject("user").getInt("id");

                        // enregistrer le token et l'id de l'utilisateur dans SharedPreferences
                        getSharedPreferences("APP_PREFS", MODE_PRIVATE)
                                .edit()
                                .putString("auth_token", token)
                                .putInt("user_id", userId)
                                .apply();

                        runOnUiThread(() -> {
                            Log.d("LOGIN_SUCCESS", "Token enregistré, passage à PictureApplication");
                            Toast.makeText(Login.this, "Connexion réussie !", Toast.LENGTH_SHORT).show();
                            // démarrer l'activité suivante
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
                    // le serveur a retourné un code d'erreur
                    runOnUiThread(() -> Toast.makeText(Login.this, "Erreur serveur: " + responseCode, Toast.LENGTH_SHORT).show());
                }

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(Login.this, "Erreur : " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}