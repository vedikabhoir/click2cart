package com.example.click2cart;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class DashBoardActivity extends AppCompatActivity {

    private Button btnProfileSettings, btnViewStore, btnProductsCollections, btnOrdersSettlements;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard); // Replace with your XML filename

        // Initialize buttons
        btnProfileSettings = findViewById(R.id.btnProfileSettings);
        btnViewStore = findViewById(R.id.btnViewStore);
        btnProductsCollections = findViewById(R.id.btnProductsCollections);
        btnOrdersSettlements = findViewById(R.id.btnOrdersSettlements);

        // Set click listeners
        btnProfileSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Example: Navigate to Profile Settings Activity
                 startActivity(new Intent(DashBoardActivity.this, ProfileSettingsActivity.class));
            }
        });

        btnViewStore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Example: Navigate to Store Activity
                // startActivity(new Intent(DashBoardActivity.this, ViewStoreActivity.class));
            }
        });

        btnProductsCollections.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Example: Navigate to Products & Collections Activity
                startActivity(new Intent(DashBoardActivity.this, ProductsCollectionsActivity.class));
            }
        });

        btnOrdersSettlements.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Example: Navigate to Orders & Settlements Activity
                // startActivity(new Intent(DashBoardActivity.this, OrdersSettlementsActivity.class));
            }
        });
    }
}
