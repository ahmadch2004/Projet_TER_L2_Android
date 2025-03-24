package com.example.projet0406;

import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ObjetAdapter extends RecyclerView.Adapter<ObjetAdapter.ObjetViewHolder> {
    private Context context;
    private List<Objet> objets;

    public ObjetAdapter(Context context, List<Objet> objets) {
        this.context = context;
        this.objets = objets;
    }

    @NonNull
    @Override
    public ObjetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_objet, parent, false);
        return new ObjetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ObjetViewHolder holder, int position) {
        int screenWidth = Resources.getSystem().getDisplayMetrics().widthPixels;
        ViewGroup.LayoutParams layoutParams = holder.itemView.getLayoutParams();
        layoutParams.width = screenWidth / 3;  // 3 objets par ligne
        holder.itemView.setLayoutParams(layoutParams);

        // Logique d'affichage des objets
        Objet objet = objets.get(position);
        holder.objetName.setText(objet.getNomObjet());

        String base64String = objet.getImageBase64();
        if (base64String.startsWith("data:image")) {
            base64String = base64String.substring(base64String.indexOf(",") + 1);
        }
        try {
            byte[] decodedBytes = Base64.decode(base64String, Base64.DEFAULT);
            Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
            if (bitmap != null) {
                holder.objetImage.setImageBitmap(bitmap);
            } else {
                holder.objetImage.setImageResource(R.drawable.ic_chat2);
            }
        } catch (Exception e) {
            holder.objetImage.setImageResource(R.drawable.ic_chat2);
        }

        // Gestion du clic sur un objet
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ObjetActivity.class);
            intent.putExtra("nomObjet", objet.getNomObjet());
            intent.putExtra("idObjet", objet.getId());
            intent.putExtra("descriptionObjet", objet.getDescriptionObjet());
            intent.putExtra("imageBase64", objet.getImageBase64());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return objets.size();
    }

    public static class ObjetViewHolder extends RecyclerView.ViewHolder {
        TextView objetName;
        ImageView objetImage;

        public ObjetViewHolder(@NonNull View itemView) {
            super(itemView);
            objetName = itemView.findViewById(R.id.objet_name);
            objetImage = itemView.findViewById(R.id.objet_image);
        }
    }
}
