package com.example.projet0406;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.net.Uri;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


public class FormObject extends AppCompatActivity {
    private ImageView imageView;
    private EditText editTextName, editTextDescription, editTextTags;
    private Button buttonSubmit;
    private Uri imageUri;

    //gestion collections
    private Spinner spinner;
    String selectedCollection;
    int selectedCollectionId;
    List<String> collectionNames;
    private ArrayAdapter<String> adapter;
    HashMap<String, Integer> collectionMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_form_object);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        collectionNames = new ArrayList<>();
        collectionMap = new HashMap<>();
        getUserCollections();
        spinner = findViewById(R.id.spinner_collection);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, collectionNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        // associer l'adaptateur au spinner
        spinner.setAdapter(adapter);

        // gerer la selection d'un element
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedCollection = collectionNames.get(position);
                selectedCollectionId = collectionMap.get(selectedCollection);
                Toast.makeText(FormObject.this, "selection : " + selectedCollection, Toast.LENGTH_SHORT).show();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        imageView = findViewById(R.id.imageView);
        editTextName = findViewById(R.id.editTextName);
        editTextDescription = findViewById(R.id.editTextDescription);
        //editTextTags = findViewById(R.id.editTextTags);
        buttonSubmit = findViewById(R.id.buttonSubmit);

        // recuperer l'uri de l'image passee par l'intent
        imageUri = getIntent().getParcelableExtra("imageUri");
        if (imageUri != null) {
            imageView.setImageURI(imageUri);
        }

        // bouton de validation
        buttonSubmit.setOnClickListener(v -> {
            SendObject();
        });
    }
    private void getUserCollections() {
        new Thread(() -> {
            try {
                // recuperer le token d'authentification de l'utilisateur depuis les preferences partagees
                String token = getSharedPreferences("APP_PREFS", MODE_PRIVATE)
                        .getString("auth_token", null);
                if (token == null) {
                    runOnUiThread(() -> Toast.makeText(this, "aucun token trouve", Toast.LENGTH_SHORT).show());
                    return;
                }

                // creation de l'url pour contacter l'api qui retourne les collections de l'utilisateur
                int userId = getSharedPreferences("APP_PREFS", MODE_PRIVATE).getInt("user_id", -1);
                // verifier que l'id est valide avant d'envoyer la requete
                String url_txt ="0";
                if (userId != -1) {
                    url_txt = "http://10.11.25.161:80/api/user/" + userId + "/collections";
                    Log.d("Collection_name", "url utilisee : " + url_txt);
                }else{
                    Log.d("Collection_name", "url non construite, userid = -1");
                }
                URL url = new URL(url_txt);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Authorization", "Bearer " + token);
                conn.setRequestProperty("Accept", "application/json");

                // Obtenir le code de réponse de la requête
                int responseCode = conn.getResponseCode();
                InputStreamReader streamReader;

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    streamReader = new InputStreamReader(conn.getInputStream());
                    Log.d("Collection_name", "reponse success ");
                } else {
                    streamReader = new InputStreamReader(conn.getErrorStream());
                    Log.d("Collection_name", "reponse fail ");

                }

                BufferedReader in = new BufferedReader(streamReader);
                StringBuilder response = new StringBuilder();
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();
                conn.disconnect();

                //solution provisoir, la réponse renvoi du json mais il manque la dernière } fermante.
                response.append("}");

                Log.d("Collection_name", "Réponse brute : " + response.toString());

                // traiter la reponse json
                JSONObject jsonResponse = new JSONObject(response.toString());
                if (jsonResponse.getString("status").equals("success")) {
                    JSONArray collections = jsonResponse.getJSONArray("data");
                    collectionNames.clear();
                    for (int i = 0; i < collections.length(); i++) {
                        JSONObject collection = collections.getJSONObject(i);
                        String collectionName = collection.getString("nom_collection");
                        int collectionId = collection.getInt("id");
                        collectionNames.add(collectionName);
                        collectionMap.put(collectionName, collectionId);
                        Log.d("Collection_name", "Collection : " + collectionName);
                    }
                    runOnUiThread(() -> {
                        updateSpinner(); // met a jour le spinner
                        Log.d("Collection_name", "spinner mis a jour");
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(this, "erreur lors de la recuperation des collections", Toast.LENGTH_SHORT).show());
                    Log.d("Collection_name", "erreur lors de la recup des collections");
                }

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "erreur : " + e.getMessage(), Toast.LENGTH_SHORT).show());
                Log.d("Collection_name", "erreur " + e.getMessage());
            }
        }).start();
    }
    private void updateSpinner() {
        adapter.notifyDataSetChanged();
    }

    public void SendObject() {
        new Thread(() -> {
            try {
                // recuperer le token d'authentification
                String token = getSharedPreferences("APP_PREFS", MODE_PRIVATE)
                        .getString("auth_token", null);
                if (token == null) {
                    runOnUiThread(() -> Toast.makeText(this, "aucun token trouve", Toast.LENGTH_SHORT).show());
                    return;
                }

                // construire l'url de l'api
                String urlTxt = "http://10.11.25.161:80/api/collections/" + selectedCollectionId + "/objet";
                URL url = new URL(urlTxt);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Authorization", "Bearer " + token);
                conn.setRequestProperty("Accept", "application/json");
                conn.setDoOutput(true);
                conn.setDoInput(true);
                conn.setRequestProperty("Connection", "Keep-Alive");
                conn.setRequestProperty("ENCTYPE", "multipart/form-data");

                // definition de la frontiere pour le multipart
                String boundary = "*****";
                conn.setRequestProperty("Content-Type", "multipart/form-data;boundary=" + boundary);

                OutputStream outputStream = conn.getOutputStream();
                PrintWriter writer = new PrintWriter(new OutputStreamWriter(outputStream, "UTF-8"), true);

                // ajouter le nom de l'objet
                writer.append("--" + boundary).append("\r\n");
                writer.append("Content-Disposition: form-data; name=\"nom_objet\"").append("\r\n\r\n");
                writer.append(editTextName.getText().toString()).append("\r\n");

                // ajouter la description
                writer.append("--" + boundary).append("\r\n");
                writer.append("Content-Disposition: form-data; name=\"description_objet\"").append("\r\n\r\n");
                writer.append(editTextDescription.getText().toString()).append("\r\n");

                // ajouter l'image si elle est selectionnee
                if (imageUri != null) {
                    InputStream inputStream = getContentResolver().openInputStream(imageUri);
                    writer.append("--" + boundary).append("\r\n");
                    writer.append("Content-Disposition: form-data; name=\"image\"; filename=\"image.jpg\"").append("\r\n");
                    writer.append("Content-Type: image/jpeg").append("\r\n\r\n");
                    writer.flush();

                    byte[] buffer = new byte[1024];
                    int bytesRead;
                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, bytesRead);
                    }
                    outputStream.flush();
                    inputStream.close();
                    writer.append("\r\n");
                }

                // fin de la requete
                writer.append("--" + boundary + "--").append("\r\n");
                writer.flush();
                writer.close();

                // lire la reponse du serveur
                int responseCode = conn.getResponseCode();
                InputStreamReader streamReader;
                if (responseCode == HttpURLConnection.HTTP_CREATED || responseCode == HttpURLConnection.HTTP_OK) {
                    streamReader = new InputStreamReader(conn.getInputStream());
                    Log.d("SendObject", "objet cree avec succes !");
                } else {
                    streamReader = new InputStreamReader(conn.getErrorStream());
                    Log.d("SendObject", "erreur lors de la creation de l'objet");
                }

                BufferedReader in = new BufferedReader(streamReader);
                StringBuilder response = new StringBuilder();
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();
                conn.disconnect();

                Log.d("SendObject", "Réponse serveur : " + response.toString());

                runOnUiThread(() -> {
                    if (responseCode == HttpURLConnection.HTTP_CREATED || responseCode == HttpURLConnection.HTTP_OK) {
                        Toast.makeText(this, "objet cree avec succes !", Toast.LENGTH_SHORT).show();
                        // redirection vers la page de collection
                        Intent intent = new Intent(FormObject.this, CollectionGallery.class);
                        startActivity(intent);
                        finish(); // ferme l'activite formobject
                    } else {
                        Toast.makeText(this, "erreur lors de la creation de l'objet", Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "erreur : " + e.getMessage(), Toast.LENGTH_SHORT).show());
                Log.d("SendObject", "Erreur : " + e.getMessage());
            }
        }).start();
    }


}
