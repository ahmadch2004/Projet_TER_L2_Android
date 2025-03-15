package com.example.projet0406;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CollectionAdapter extends RecyclerView.Adapter<CollectionAdapter.CollectionViewHolder> {
    private Context context;
    private List<Collection> collections;

    public CollectionAdapter(Context context, List<Collection> collections) {
        this.context = context;
        this.collections = collections;
    }

    @NonNull
    @Override
    public CollectionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_collection, parent, false);
        return new CollectionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CollectionViewHolder holder, int position) {
        Collection collection = collections.get(position);

        // Affichage du nom de la collection
        holder.collectionName.setText(collection.getNomCollection());

        // Configuration du RecyclerView des objets
        ObjetAdapter objetAdapter = new ObjetAdapter(context, collection.getObjets());
        holder.recyclerViewObjets.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false));
        holder.recyclerViewObjets.setAdapter(objetAdapter);
    }

    @Override
    public int getItemCount() {
        return collections.size();
    }

    public static class CollectionViewHolder extends RecyclerView.ViewHolder {
        TextView collectionName;
        RecyclerView recyclerViewObjets;

        public CollectionViewHolder(@NonNull View itemView) {
            super(itemView);
            collectionName = itemView.findViewById(R.id.collection_name);
            recyclerViewObjets = itemView.findViewById(R.id.objets_recycler_view);
        }
    }
}

