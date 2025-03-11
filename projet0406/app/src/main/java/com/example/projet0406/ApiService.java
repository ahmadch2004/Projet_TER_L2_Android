package com.example.projet0406;
import android.os.StrictMode;
import android.util.Log;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class ApiService {

    private static final String API_URL = "http://10.11.25.161:8000/api/user/" + 3 + "collections"; // Remplace par ton URL Laravel

    public static List<Collection> getUserCollections(int userId) {
        List<Collection> collections = new ArrayList<>();

        // Autoriser l'accès au réseau sur le thread principal (PAS RECOMMANDÉ, uniquement pour le test rapide)
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);

        try {
            URL url = new URL(API_URL + userId + "/collections");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Accept", "application/json");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                // Parser la réponse JSON
                JSONObject jsonResponse = new JSONObject(response.toString());
                JSONArray data = jsonResponse.getJSONArray("data");

                for (int i = 0; i < data.length(); i++) {
                    JSONObject collectionJson = data.getJSONObject(i);
                    Collection collection = new Collection(
                            collectionJson.getInt("id"),
                            collectionJson.getString("nom_collection"),
                            getObjectsFromJson(collectionJson.getJSONArray("objets"))
                    );
                    collections.add(collection);
                }
            } else {
                Log.e("HTTP_ERROR", "Erreur HTTP : " + responseCode);
            }
            connection.disconnect();
        } catch (Exception e) {
            Log.e("HTTP_ERROR", "Exception : " + e.getMessage());
        }
        return collections;
    }

    private static List<Objet> getObjectsFromJson(JSONArray objetsJson) {
        List<Objet> objets = new ArrayList<>();
        try {
            for (int i = 0; i < objetsJson.length(); i++) {
                JSONObject objetJson = objetsJson.getJSONObject(i);
                objets.add(new Objet(
                        objetJson.getInt("id"),
                        objetJson.getString("nom_objet"),
                        objetJson.getString("image_url")
                ));
            }
        } catch (Exception e) {
            Log.e("JSON_ERROR", "Erreur lors du parsing des objets : " + e.getMessage());
        }
        return objets;
    }
}
