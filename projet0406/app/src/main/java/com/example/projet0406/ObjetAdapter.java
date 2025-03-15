package com.example.projet0406;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.util.Log;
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
        Objet objet = objets.get(position);

        Log.d("debugImage", "Nom de l'objet : " + objet.getNomObjet());

        holder.objetName.setText(objet.getNomObjet());

        String base64String = objet.getImageBase64();

        if (base64String.startsWith("data:image")) {
            // Supprime la partie "data:image/png;base64,"
            base64String = base64String.substring(base64String.indexOf(",") + 1);
        }
        Log.d("debugImage", "Base64 nettoyé pour " + objet.getNomObjet() + " : " + base64String.substring(0, Math.min(30, base64String.length())) + "...");

        try {
            byte[] decodedBytes = Base64.decode(base64String, Base64.DEFAULT);

            Log.d("debugImage", "Décodage réussi, taille des octets : " + decodedBytes.length);

            Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);

            if (bitmap != null) {
                holder.objetImage.setImageBitmap(bitmap);
            } else {
                Log.e("debugImage", "Erreur : le Bitmap est null après décodage !");
                holder.objetImage.setImageResource(R.drawable.ic_chat2);
            }
        } catch (Exception e) {
            Log.e("debugImage", "Erreur lors du décodage de l'image", e);
            holder.objetImage.setImageResource(R.drawable.ic_chat2);
        }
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

