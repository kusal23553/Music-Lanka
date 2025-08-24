package com.vidu.musiclanka;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class Shows extends AppCompatActivity {

    private FirebaseFirestore db;
    private List<TextView> showViews;

    // Firestore document IDs for 3 shows
    private final String[] showIds = {
            "rZT5iYlaS3vOmgQ117Nb",
            "EJWBWPbr3UAjxbeVIJpc",
            "NmUq3gdxYktDhmLAh5pm"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shows);

        db = FirebaseFirestore.getInstance();

        // Initialize TextViews from XML
        showViews = new ArrayList<>();
        showViews.add(findViewById(R.id.show1));
        showViews.add(findViewById(R.id.show2));
        showViews.add(findViewById(R.id.show3));

        loadShows();
    }

    private void loadShows() {
        for (int i = 0; i < showIds.length; i++) {
            int index = i; // Needed for lambda closure

            db.collection("events").document(showIds[i])
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            // Create Show object using showclass model
                            showclass show = new showclass(
                                    documentSnapshot.getId(),
                                    documentSnapshot.getString("title"),
                                    documentSnapshot.getString("date"),
                                    documentSnapshot.getString("time"),
                                    documentSnapshot.getString("venue"),
                                    documentSnapshot.getString("description"),
                                    documentSnapshot.getDouble("latitude"),
                                    documentSnapshot.getDouble("longitude")
                            );

                            // Update TextView
                            TextView showView = showViews.get(index);
                            String displayText = show.getTitle() + " - " + show.getDate() + " - " + show.getVenue();
                            showView.setText(displayText);

                            // OnClick → navigate to Showdetails
                            showView.setOnClickListener(v -> {
                                Intent intent = new Intent(Shows.this, Showdetails.class);
                                intent.putExtra("showId", show.getId()); // pass the Firestore document id
                                startActivity(intent);
                            });

                        } else {
                            Toast.makeText(Shows.this, "Show not found", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> Toast.makeText(Shows.this, "Error loading show", Toast.LENGTH_SHORT).show());
        }
    }
}
