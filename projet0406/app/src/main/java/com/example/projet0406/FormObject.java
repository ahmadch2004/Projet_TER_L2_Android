package com.example.projet0406;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.provider.MediaStore;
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

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.widget.Toolbar;


import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.FileOutputStream;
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

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.FileProvider;
import android.provider.MediaStore;
import android.os.Environment;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import android.util.Base64;
import android.graphics.Matrix;

public class FormObject extends AppCompatActivity {
    private ImageView imageView;
    private EditText editTextName, editTextDescription, editTextTags;
    private Button buttonSubmit;
    private Button buttonCamera;
    private Uri imageUri;
    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<Intent> galleryLauncher;

    //gestion collections
    private Spinner spinner;
    String selectedCollection;
    int selectedCollectionId;
    List<String> collectionNames;
    private ArrayAdapter<String> adapter;
    HashMap<String, Integer> collectionMap;

    // constantes pour la compression d'image
    private static final int MAX_IMAGE_DIMENSION = 1024;
    private static final int COMPRESSION_QUALITY = 70; // 0-100, plus bas = plus compressé

    private Uri compressImage(Uri sourceUri) {
        try {
            // créer un nouveau fichier pour l'image compressée
            File compressedFile = CameraUtils.createImageFile(this);
            if (compressedFile == null) return sourceUri;

            // lire l'image source
            Bitmap originalBitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), sourceUri);
            if (originalBitmap == null) return sourceUri;

            // calculer les nouvelles dimensions
            int width = originalBitmap.getWidth();
            int height = originalBitmap.getHeight();
            float scale = 1.0f;

            if (width > MAX_IMAGE_DIMENSION || height > MAX_IMAGE_DIMENSION) {
                if (width > height) {
                    scale = (float) MAX_IMAGE_DIMENSION / width;
                } else {
                    scale = (float) MAX_IMAGE_DIMENSION / height;
                }
                width = Math.round(width * scale);
                height = Math.round(height * scale);
            }

            // créer une nouvelle bitmap redimensionnée
            Bitmap resizedBitmap = Bitmap.createScaledBitmap(originalBitmap, width, height, true);

            // sauvegarder l'image compressée
            try (FileOutputStream out = new FileOutputStream(compressedFile)) {
                resizedBitmap.compress(Bitmap.CompressFormat.JPEG, COMPRESSION_QUALITY, out);
            }

            // nettoyage (nécessaire?)
            originalBitmap.recycle();
            resizedBitmap.recycle();

            // retourner l'URI du fichier compressé
            return FileProvider.getUriForFile(this, "com.example.projet0406.provider", compressedFile);
        } catch (Exception e) {
            Log.e("ERROR", "Error compressing image: " + e.getMessage());
            e.printStackTrace();
            return sourceUri;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_form_object);

        // initialiser tous les elements de l'interface
        imageView = findViewById(R.id.imageView);
        editTextName = findViewById(R.id.editTextName);
        editTextDescription = findViewById(R.id.editTextDescription);
        buttonSubmit = findViewById(R.id.buttonSubmit);
        buttonCamera = findViewById(R.id.button_camera);
        spinner = findViewById(R.id.spinner_collection);

        // initialiser les launchers pour la camera et la galerie
        cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    if (imageUri != null) {
                        try {
                            // read the original image
                            Bitmap originalBitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                            if (originalBitmap != null) {
                                // rotation de l'image (encore une fois telephone d'ethan :((( )
                                Matrix matrix = new Matrix();
                                matrix.postRotate(90);
                                Bitmap rotatedBitmap = Bitmap.createBitmap(originalBitmap, 0, 0, 
                                    originalBitmap.getWidth(), originalBitmap.getHeight(), matrix, true);
                                originalBitmap.recycle();

                                // sauvegarde de l'image rotated
                                File rotatedFile = CameraUtils.createImageFile(this);
                                if (rotatedFile != null) {
                                    try (FileOutputStream out = new FileOutputStream(rotatedFile)) {
                                        rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                                    }
                                    rotatedBitmap.recycle();

                                    // mettre à jour imageUri pour qu'il pointe vers le fichier pivoté
                                    imageUri = FileProvider.getUriForFile(this, "com.example.projet0406.provider", rotatedFile);
                                }
                            }

                            // compression (parfois qualité de l'image trop élevée et plante le code lors de la visualisation)
                            Uri compressedUri = compressImage(imageUri);
                            if (compressedUri != null) {
                                imageUri = compressedUri;
                                imageView.setImageURI(imageUri);
                                Toast.makeText(this, "Image saved", Toast.LENGTH_LONG).show();
                            } else {
                                Toast.makeText(this, "Error compressing image", Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            Log.e("ERROR", "Error processing camera image: " + e.getMessage());
                            e.printStackTrace();
                            Toast.makeText(this, "Error processing image", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            }
        );

        galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri selectedImageUri = result.getData().getData();
                    if (selectedImageUri != null) {
                        try {
                            // compresser l'image
                            imageUri = compressImage(selectedImageUri);
                            
                            imageView.setImageURI(imageUri);
                            Toast.makeText(this, "image sauvegardee depuis la galerie", Toast.LENGTH_SHORT).show();
                        } catch (Exception e) {
                            Log.e("ERROR", "erreur lors de la sauvegarde de l'image : " + e.getMessage());
                            e.printStackTrace();
                            Toast.makeText(this, "erreur lors de la sauvegarde de l'image", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            }
        );

        // verifier si une image a ete passee par l'intent
        imageUri = getIntent().getParcelableExtra("imageUri");
        boolean shouldOpenCamera = getIntent().getBooleanExtra("open_camera", false);
        
        if (shouldOpenCamera) {
            // ouvrir directement la camera/galerie
            try {
                File photoFile = CameraUtils.createImageFile(this);
                if (photoFile != null) {
                    imageUri = FileProvider.getUriForFile(
                        this, "com.example.projet0406.provider", photoFile);
                    CameraUtils.openCamera(this, cameraLauncher, galleryLauncher, imageUri);
                }
            } catch (IOException e) {
                Log.e("ERROR", "Error creating image file: " + e.getMessage());
                e.printStackTrace();
                Toast.makeText(this, "Error creating image file", Toast.LENGTH_SHORT).show();
            }
        } else if (imageUri != null) {
            // si une image est passee, l'afficher
            imageView.setImageURI(imageUri);
        } else {
            // si aucune image n'est passee, rediriger vers pictureapplication
            Intent intent = new Intent(this, PictureApplication.class);
            startActivity(intent);
            finish();
            return;
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // initialiser les collections
        collectionNames = new ArrayList<>();
        collectionMap = new HashMap<>();
        getUserCollections();

        // recuperer l'id de la collection depuis l'intent
        int collectionId = getIntent().getIntExtra("collection_id", -1);
        String collectionName = getIntent().getStringExtra("collection_name");

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, collectionNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedCollection = collectionNames.get(position);
                Integer collectionId = collectionMap.get(selectedCollection);
                if (collectionId != null) {
                    selectedCollectionId = collectionId;
                    Log.d("Collection", "Collection selectionnee: " + selectedCollection + " (ID: " + selectedCollectionId + ")");
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedCollectionId = -1;
                Log.d("Collection", "Aucune collection selectionnee");
            }
        });

        if (collectionId != -1 && collectionName != null) {
            Log.d("Collection", "Tentative de selection de la collection: " + collectionName + " (ID: " + collectionId + ")");
            collectionMap.put(collectionName, collectionId);
            if (!collectionNames.contains(collectionName)) {
                collectionNames.add(collectionName);
            }
            updateSpinner();
            int position = collectionNames.indexOf(collectionName);
            if (position >= 0) {
                spinner.setSelection(position);
                Log.d("Collection", "Collection preselectionee: " + collectionName + " a la position " + position);
            } else {
                Log.e("Collection", "Position non trouvee pour la collection: " + collectionName);
            }
        }

        // bouton pour ouvrir la camera/galerie
        buttonCamera.setOnClickListener(v -> CameraUtils.openCamera(this, cameraLauncher, galleryLauncher, imageUri));

        // bouton de validation
        buttonSubmit.setOnClickListener(v -> {
            if (imageUri == null) {
                Toast.makeText(this, "veuillez prendre une photo ou en selectionner une", Toast.LENGTH_SHORT).show();
                return;
            }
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

                // obtenir le code de reponse de la requete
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

                // solution provisoire, la reponse renvoi du json mais il manque la derniere } fermante
                response.append("}");

                Log.d("Collection_name", "reponse brute : " + response.toString());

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
                        Log.d("Collection_name", "collection : " + collectionName);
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
        // validation des champs
        if (selectedCollectionId == -1) {
            Toast.makeText(this, "Veuillez selectionner une collection", Toast.LENGTH_SHORT).show();
            Log.e("SendObject", "Tentative d'envoi sans collection valide. ID: " + selectedCollectionId + ", Nom: " + selectedCollection);
            return;
        }

        String nomObjet = editTextName.getText().toString().trim();
        if (nomObjet.isEmpty()) {
            Toast.makeText(this, "Veuillez entrer un nom pour l'objet", Toast.LENGTH_SHORT).show();
            return;
        }

        if (imageUri == null) {
            Toast.makeText(this, "Veuillez ajouter une image", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d("SendObject", "Debut de l'envoi - Collection ID: " + selectedCollectionId + ", Nom collection: " + selectedCollection + ", Nom objet: " + nomObjet);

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
                String url_txt = "http://10.11.25.161:80/api/collections/" + selectedCollectionId + "/objet";
                URL url = new URL(url_txt);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Authorization", "Bearer " + token);
                conn.setRequestProperty("Accept", "application/json");
                conn.setDoOutput(true);
                conn.setDoInput(true);
                conn.setRequestProperty("Connection", "Keep-Alive");

                // definition de la frontiere pour le multipart
                String boundary = "----WebKitFormBoundary" + System.currentTimeMillis();
                conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);

                Log.d("SendObject", "Headers configures - Token: " + token.substring(0, Math.min(token.length(), 10)) + "...");

                OutputStream outputStream = conn.getOutputStream();
                PrintWriter writer = new PrintWriter(new OutputStreamWriter(outputStream, "UTF-8"), true);

                // ajouter le nom de l'objet
                writer.append("--").append(boundary).append("\r\n");
                writer.append("Content-Disposition: form-data; name=\"nom_objet\"").append("\r\n");
                writer.append("Content-Type: text/plain; charset=UTF-8").append("\r\n");
                writer.append("\r\n");
                Log.i("errorOPA", "objet json log nom :" + nomObjet);
                writer.append(nomObjet).append("\r\n");

                // ajouter la description
                writer.append("--").append(boundary).append("\r\n");
                writer.append("Content-Disposition: form-data; name=\"description_objet\"").append("\r\n");
                writer.append("Content-Type: text/plain; charset=UTF-8").append("\r\n");
                writer.append("\r\n");
                Log.i("errorOPA", "objet json log desc :" + editTextDescription.getText());
                writer.append(editTextDescription.getText().toString().trim()).append("\r\n");

                Log.d("SendObject", "Donnees textuelles ajoutees - Nom: " + nomObjet);

                // ajouter l'image
                writer.append("--").append(boundary).append("\r\n");
                writer.append("Content-Disposition: form-data; name=\"image\"; filename=\"image.jpg\"").append("\r\n");
                writer.append("Content-Type: image/jpeg").append("\r\n");
                writer.append("Content-Transfer-Encoding: binary").append("\r\n");
                Log.i("errorOPA", "objet json log img :" + imageUri);
                writer.append("\r\n");
                writer.flush();

                Log.d("SendObject", "Debut de l'envoi de l'image depuis URI: " + imageUri);

                // ecrire l'image
                try (InputStream inputStream = getContentResolver().openInputStream(imageUri)) {
                    if (inputStream != null) {
                        byte[] buffer = new byte[4096];
                        int bytesRead;
                        int totalBytes = 0;
                        while ((bytesRead = inputStream.read(buffer)) != -1) {
                            outputStream.write(buffer, 0, bytesRead);
                            totalBytes += bytesRead;
                        }
                        outputStream.flush();
                        Log.d("errorOPA", "Image envoyee: " + totalBytes + " bytes");
                    } else {
                        throw new IOException("Impossible de lire l'image");
                    }
                }

                writer.append("\r\n");
                writer.append("--").append(boundary).append("--").append("\r\n");
                writer.flush();
                writer.close();
                outputStream.close();

                // obtenir la reponse du serveur
                int responseCode = conn.getResponseCode();
                Log.d("SendObject", "Code de reponse: " + responseCode);

                // lire la reponse, que ce soit une erreur ou un succes
                InputStream responseStream;
                if (responseCode >= 400) {
                    responseStream = conn.getErrorStream();
                    Log.e("SendObject", "Erreur detectee, lecture du flux d'erreur");
                } else {
                    responseStream = conn.getInputStream();
                }

                BufferedReader in = new BufferedReader(new InputStreamReader(responseStream));
                StringBuilder response = new StringBuilder();
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();
                
                String responseBody = response.toString();
                Log.d("SendObject", "Reponse complete du serveur: " + responseBody);

                conn.disconnect();

                if (responseCode == HttpURLConnection.HTTP_CREATED || responseCode == HttpURLConnection.HTTP_OK) {
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Objet cree avec succes !", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(FormObject.this, CollectionGallery.class);
                        startActivity(intent);
                        finish();
                    });
                } else {
                    runOnUiThread(() -> {
                        String errorMessage = "Erreur lors de la creation de l'objet (Code: " + responseCode + ")\n";
                        if (!responseBody.isEmpty()) {
                            errorMessage += "Details: " + responseBody;
                        }
                        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
                        Log.e("SendObject", "Erreur complete: " + errorMessage);
                    });
                }
            } catch (Exception e) {
                Log.e("SendObject", "Erreur lors de l'envoi de l'objet : " + e.getMessage());
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Erreur lors de l'envoi de l'objet : " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }


}
