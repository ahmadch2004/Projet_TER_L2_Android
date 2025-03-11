package com.example.projet0406;

import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SignupActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.signup);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        EdgeToEdge.enable(this);

        // gérer les insets système (barres de statut, navigation, etc.)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            // ajuster les marges/padding en fonction des barres système
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // récupérer la référence du WebView dans le layout
        WebView webView = findViewById(R.id.webview);

        // définir un client WebView pour rester dans l'application lors de l'ouverture de liens
        webView.setWebViewClient(new WebViewClient());

        // supprimer tous les cookies existants pour éviter que Laravel détecte une session active
        android.webkit.CookieManager cookieManager = android.webkit.CookieManager.getInstance();
        cookieManager.removeAllCookies(null); // supprime les cookies
        cookieManager.flush();               // confirme la suppression

        // vider le cache du WebView (historique, ressources stockées, etc.)
        webView.clearCache(true);
        webView.clearHistory();

        // charger l'URL d'inscription (page Laravel) dans le WebView
        webView.loadUrl("http://10.11.25.161:8000/register");
    }
}