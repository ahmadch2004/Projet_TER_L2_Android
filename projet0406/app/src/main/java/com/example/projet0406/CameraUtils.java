package com.example.projet0406;

import android.content.Intent;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CameraUtils {
    public static File createImageFile(android.content.Context context) throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "IMG_" + timeStamp + ".jpg";
        File storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        return new File(storageDir, imageFileName);
    }

    public static void openCamera(android.app.Activity activity, 
                                androidx.activity.result.ActivityResultLauncher<Intent> cameraLauncher,
                                androidx.activity.result.ActivityResultLauncher<Intent> galleryLauncher,
                                Uri imageUri) {
        Log.d("DEBUG", "openCamera() function called");

        File storageDir = activity.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (!storageDir.exists()) {
            if (!storageDir.mkdirs()) {
                Log.e("ERROR", "Failed to create directory");
                return;
            }
        }

        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        try {
            File photoFile = createImageFile(activity);
            if (photoFile != null) {
                Uri uri = FileProvider.getUriForFile(
                        activity, "com.example.projet0406.provider", photoFile);

                if (cameraIntent.resolveActivity(activity.getPackageManager()) != null) {
                    cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, uri);
                    cameraLauncher.launch(cameraIntent);
                } else {
                    Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                    galleryLauncher.launch(galleryIntent);
                }
            }
        } catch (IOException e) {
            Log.e("ERROR", "IOException while creating file: " + e.getMessage());
            e.printStackTrace();
            Toast.makeText(activity, "erreur lors de la creation du fichier image", Toast.LENGTH_SHORT).show();
        }
    }
} 