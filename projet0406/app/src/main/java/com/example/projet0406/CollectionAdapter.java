package com.example.projet0406;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.ArrayList;

public class CollectionAdapter extends RecyclerView.Adapter<CollectionAdapter.CollectionViewHolder> {
    private Context context;
    private List<Collection> collections;

    public CollectionAdapter(Context context, List<Collection> collections) {
        this.context = context;
        this.collections = collections != null ? collections : new ArrayList<>();
    }

    @NonNull
    @Override
    public CollectionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_collection, parent, false);
        return new CollectionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CollectionViewHolder holder, int position) {
        if (collections == null || position >= collections.size()) {
            return;
        }

        Collection collection = collections.get(position);
        if (collection == null) {
            return;
        }

        // affichage du nom de la collection
        holder.collectionName.setText(collection.getNomCollection());

        // configuration du RecyclerView des objets
        List<Objet> objets = collection.getObjets();
        if (objets != null) {
            ObjetAdapter objetAdapter = new ObjetAdapter(context, objets);
            holder.recyclerViewObjets.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)); // Affichage horizontal
            holder.recyclerViewObjets.setAdapter(objetAdapter);
        }

        holder.btn_delete.setOnClickListener(v -> showDeleteConfirmationDialog(collection, position));

        // ajout du clic sur l'element de la collection
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, FormObject.class);
            intent.putExtra("collection_id", collection.getId());
            intent.putExtra("collection_name", collection.getNomCollection());
            intent.putExtra("open_camera", true);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return collections != null ? collections.size() : 0;
    }

    public static class CollectionViewHolder extends RecyclerView.ViewHolder {
        TextView collectionName;
        RecyclerView recyclerViewObjets;
        Button btn_delete;

        public CollectionViewHolder(@NonNull View itemView) {
            super(itemView);
            collectionName = itemView.findViewById(R.id.collection_name);
            recyclerViewObjets = itemView.findViewById(R.id.objets_recycler_view);
            btn_delete = itemView.findViewById(R.id.btn_delete);
        }
    }
    private void showDeleteConfirmationDialog(Collection collection, int position) {
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle("Confirmer la suppression")
                .setMessage("Voulez-vous vraiment supprimer cette collection ?")
                .setPositiveButton("Oui", (dialogInterface, which) -> deleteCollection(collection, position))
                .setNegativeButton("Annuler", (dialogInterface, which) -> dialogInterface.dismiss())
                .show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(Color.RED);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(Color.GRAY);
    }

    private void deleteCollection(Collection collection, int position) {
        new Thread(() -> {
            try {
                // URL de notre API Laravel
                String urlString = "http://10.11.25.161/api/collections/" + collection.getId();
                Log.d("DELETE_REQUEST", "URL: " + urlString);

                URL url = new URL(urlString);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("DELETE");
                conn.setRequestProperty("Content-Type", "application/json");

                SharedPreferences prefs = context.getSharedPreferences("APP_PREFS", Context.MODE_PRIVATE);
                String token = prefs.getString("auth_token", "");
                Log.d("DELETE_REQUEST", "Token : " + token);

                conn.setRequestProperty("Authorization", "Bearer " + token);

                conn.setDoInput(true);

                // vérif de la réponse
                int responseCode = conn.getResponseCode();
                Log.d("DELETE_REQUEST", "Response Code: " + responseCode);

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    Log.d("DELETE_REQUEST", "Suppression réussie !");
                    ((CollectionGallery) context).runOnUiThread(() -> {
                        collections.remove(position);
                        notifyItemRemoved(position);
                        Toast.makeText(context, "Collection supprimée avec succès", Toast.LENGTH_SHORT).show();
                    });
                } else {
                    Log.e("DELETE_REQUEST", "Erreur de suppression: " + responseCode);
                    ((CollectionGallery) context).runOnUiThread(() ->
                            Toast.makeText(context, "Erreur de suppression : " + responseCode, Toast.LENGTH_SHORT).show()
                    );
                }

                conn.disconnect();
            } catch (Exception e) {
                Log.e("DELETE_REQUEST", "Exception: " + e.getMessage(), e);
                ((CollectionGallery) context).runOnUiThread(() ->
                        Toast.makeText(context, "Erreur de connexion", Toast.LENGTH_SHORT).show()
                );
            }
        }).start();
    }
}

