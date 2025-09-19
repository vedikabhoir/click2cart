package com.example.click2cart;
import androidx.core.content.ContextCompat;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ProductsCollectionsActivity extends AppCompatActivity {

    private TextView tvBusinessName;
    private EditText etSearch;
    private Button btnProducts, btnCollections;
    private RecyclerView rvItems;
    private ImageButton btnAddItem;

    private boolean showingProducts = true; // toggle state

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products_collections);

        tvBusinessName = findViewById(R.id.tvBusinessName);
        etSearch = findViewById(R.id.etSearch);
        btnProducts = findViewById(R.id.btnProducts);
        btnCollections = findViewById(R.id.btnCollections);
        rvItems = findViewById(R.id.rvItems);
        btnAddItem = findViewById(R.id.btnAddItem);

        // Set business name from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE);
        String businessName = prefs.getString("business_name", "My Store");
        tvBusinessName.setText(businessName);

        // Setup RecyclerView
        rvItems.setLayoutManager(new LinearLayoutManager(this));

        // Toggle buttons
        btnProducts.setOnClickListener(v -> {
            showingProducts = true;



// inside onClick
            btnProducts.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.brown_600));
            btnCollections.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.brown_300));

            loadProducts();
        });

        btnCollections.setOnClickListener(v -> {
            showingProducts = false;
            btnCollections.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.brown_600));
            btnProducts.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.brown_300));

            loadCollections();
        });

        // Add item button
        btnAddItem.setOnClickListener(v -> {
            if (showingProducts) {
                openAddProductDialog();
            } else {
                openAddCollectionDialog();
            }
        });

        // Load products by default
        loadProducts();
    }

    private void loadProducts() {
        // TODO: Load products from Firestore and set adapter
    }

    private void loadCollections() {
        // TODO: Load collections from Firestore and set adapter
    }

    private void openAddProductDialog() {
        // TODO: Implement add product flow
    }

    private void openAddCollectionDialog() {
        // TODO: Implement add collection flow
    }
}
