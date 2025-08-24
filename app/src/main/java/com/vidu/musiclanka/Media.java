package com.vidu.musiclanka;

import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class Media extends AppCompatActivity {

    // --- NEW: Updated YouTube Video IDs for each band ---
    private final String[] videoIds = {
            "RpHK-6oftXE",  // WAYO
            "vK5P3mUBqaM",  // Sanidhapa
            "Ig1f_lIpaE8"   // Flashback
    };

    // Titles for each band
    private final String[] videoTitles = {
            "WAYO",
            "Sanidhapa",
            "Flashback"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_media);

        // --- Setup for WAYO ---
        WebView webView1 = findViewById(R.id.webView1);
        TextView title1 = findViewById(R.id.title1);
        title1.setText(videoTitles[0]); // Set title
        setupWebViewPlayer(webView1, videoIds[0]);

        // --- Setup for Sanidhapa ---
        WebView webView2 = findViewById(R.id.webView2);
        TextView title2 = findViewById(R.id.title2);
        title2.setText(videoTitles[1]); // Set title
        setupWebViewPlayer(webView2, videoIds[1]);

        // --- Setup for Flashback ---
        WebView webView3 = findViewById(R.id.webView3);
        TextView title3 = findViewById(R.id.title3);
        title3.setText(videoTitles[2]); // Set title
        setupWebViewPlayer(webView3, videoIds[2]);
    }

    /**
     * Initializes a WebView to play an embedded YouTube video.
     * @param webView The WebView from the layout.
     * @param videoId The YouTube video ID to load.
     */
    private void setupWebViewPlayer(WebView webView, String videoId) {
        // This line prevents the YouTube app from opening
        webView.setWebViewClient(new WebViewClient());

        // Enable JavaScript for the YouTube player
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);

        // Create the HTML content with the YouTube embed code
        String htmlContent = "<html><body style='margin:0;padding:0;background:black;'><iframe width='100%' height='100%' src='https://www.youtube.com/embed/" + videoId + "' frameborder='0' allowfullscreen></iframe></body></html>";

        // Load the HTML into the WebView
        webView.loadData(htmlContent, "text/html", "utf-8");
    }
}