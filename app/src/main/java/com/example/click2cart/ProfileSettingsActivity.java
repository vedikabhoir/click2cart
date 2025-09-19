package com.example.click2cart;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class ProfileSettingsActivity extends AppCompatActivity {

    private static final String BASE_URL = "https://click2cart-22bac.web.app/";

    private EditText etBusinessName, etInstagramID, etSlug, etPhoneNumber, etShopInfo,
            etDispatchTime, etShippingCharge, etMinOrderValue, etContactInfo,
            etPaymentSettings, etDiscountCode;
    private TextView tvBaseUrl, tvFullLink;
    private Button btnSave, btnDeleteAccount, btnLogout;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    // allow only letters A-Z, a-z
    private static final Pattern SLUG_PATTERN = Pattern.compile("^[A-Za-z]+$");
    private boolean isUpdatingSlugText = false; // to avoid recursion in textwatcher

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profilesettings);

        // Views
        etBusinessName = findViewById(R.id.etBusinessName);
        etInstagramID = findViewById(R.id.etInstagramID);
        etSlug = findViewById(R.id.etSlug);
        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        etShopInfo = findViewById(R.id.etShopInfo);
        etDispatchTime = findViewById(R.id.etDispatchTime);
        etShippingCharge = findViewById(R.id.etShippingCharge);
        etMinOrderValue = findViewById(R.id.etMinOrderValue);
        etContactInfo = findViewById(R.id.etContactInfo);
        etPaymentSettings = findViewById(R.id.etPaymentSettings);
        etDiscountCode = findViewById(R.id.etDiscountCode);

        tvBaseUrl = findViewById(R.id.tvBaseUrl);
        tvFullLink = findViewById(R.id.tvFullLink); // new text view for full link

        btnSave = findViewById(R.id.btnSave);
        btnDeleteAccount = findViewById(R.id.btnDeleteAccount);
        btnLogout = findViewById(R.id.btnLogout);

        // Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // set base url display
        tvBaseUrl.setText(BASE_URL);
        tvFullLink.setText(BASE_URL); // initial value

        // restrict slug input to letters only (A-Z, a-z) & update full link live
        etSlug.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                String base = tvBaseUrl.getText().toString();
                String slug = s.toString().trim();
                tvFullLink.setText(base + slug);
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (isUpdatingSlugText) return;
                String original = s.toString();
                String filtered = original.replaceAll("[^A-Za-z]", "");
                if (!original.equals(filtered)) {
                    isUpdatingSlugText = true;
                    etSlug.setText(filtered);
                    etSlug.setSelection(filtered.length());
                    isUpdatingSlugText = false;
                }
            }
        });

        // load existing profile data
        loadProfileFromFirestore();

        // Save
        btnSave.setOnClickListener(v -> saveProfile());

        // Logout
        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(ProfileSettingsActivity.this, LoginActivity.class));
            finishAffinity();
        });

        // Delete account (confirmation)
        btnDeleteAccount.setOnClickListener(v -> {
            new AlertDialog.Builder(ProfileSettingsActivity.this)
                    .setTitle("Delete account")
                    .setMessage("Are you sure? This will delete your account and profile data.")
                    .setPositiveButton("Delete", (dialog, which) -> deleteAccount())
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void loadProfileFromFirestore() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        String uid = user.getUid();
        db.collection("users").document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        etBusinessName.setText(documentSnapshot.getString("businessName"));
                        etInstagramID.setText(documentSnapshot.getString("instagramID"));
                        String slug = documentSnapshot.getString("slug");
                        if (slug != null) {
                            etSlug.setText(slug);
                            tvFullLink.setText(BASE_URL + slug);
                        }
                        etPhoneNumber.setText(documentSnapshot.getString("phoneNumber"));
                        etShopInfo.setText(documentSnapshot.getString("shopInfo"));
                        etDispatchTime.setText(documentSnapshot.getString("dispatchTime"));
                        etShippingCharge.setText(documentSnapshot.getString("shippingCharge"));
                        etMinOrderValue.setText(documentSnapshot.getString("minOrderValue"));
                        etContactInfo.setText(documentSnapshot.getString("contactInfo"));
                        etPaymentSettings.setText(documentSnapshot.getString("paymentSettings"));
                        etDiscountCode.setText(documentSnapshot.getString("discountCode"));
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to load profile: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    private void saveProfile() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Not logged in", Toast.LENGTH_SHORT).show();
            return;
        }
        final String uid = user.getUid();

        String businessName = etBusinessName.getText().toString().trim();
        String instagramID = etInstagramID.getText().toString().trim();
        String slug = etSlug.getText().toString().trim();
        String phoneNumber = etPhoneNumber.getText().toString().trim();
        String shopInfo = etShopInfo.getText().toString().trim();
        String dispatchTime = etDispatchTime.getText().toString().trim();
        String shippingCharge = etShippingCharge.getText().toString().trim();
        String minOrderValue = etMinOrderValue.getText().toString().trim();
        String contactInfo = etContactInfo.getText().toString().trim();
        String paymentSettings = etPaymentSettings.getText().toString().trim();
        String discountCode = etDiscountCode.getText().toString().trim();

        // Validate slug
        if (slug.isEmpty()) {
            etSlug.setError("Slug required");
            etSlug.requestFocus();
            return;
        }
        if (!SLUG_PATTERN.matcher(slug).matches()) {
            etSlug.setError("Only letters allowed (A–Z)");
            etSlug.requestFocus();
            return;
        }

        // ✅ Validate phone number (India only, 10 digits)
        if (!phoneNumber.matches("^[0-9]{10}$")) {
            etPhoneNumber.setError("Enter valid 10-digit Indian number");
            etPhoneNumber.requestFocus();
            return;
        }
        phoneNumber = "+91" + phoneNumber; // store with +91 prefix

        // ✅ Validate Gmail
        if (!contactInfo.matches("^[A-Za-z0-9._%+-]+@gmail\\.com$")) {
            etContactInfo.setError("Enter a valid Gmail address");
            etContactInfo.requestFocus();
            return;
        }

        // ✅ (Optional) Validate Instagram ID (no spaces)
        if (!instagramID.isEmpty() && instagramID.contains(" ")) {
            etInstagramID.setError("Instagram ID should not contain spaces");
            etInstagramID.requestFocus();
            return;
        }

        // Check if slug already exists
        String finalPhoneNumber = phoneNumber;
        db.collection("users")
                .whereEqualTo("slug", slug)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    boolean takenByOther = false;
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        if (!doc.getId().equals(uid)) {
                            takenByOther = true;
                            break;
                        }
                    }
                    if (takenByOther) {
                        Toast.makeText(ProfileSettingsActivity.this, "Slug already taken. Choose another.", Toast.LENGTH_SHORT).show();
                    } else {
                        String shopUrl = BASE_URL + slug;
                        Map<String, Object> data = new HashMap<>();
                        data.put("businessName", businessName);
                        data.put("instagramID", instagramID);
                        data.put("slug", slug);
                        data.put("shopUrl", shopUrl);
                        data.put("phoneNumber", finalPhoneNumber); // stored with +91
                        data.put("shopInfo", shopInfo);
                        data.put("dispatchTime", dispatchTime);
                        data.put("shippingCharge", shippingCharge);
                        data.put("minOrderValue", minOrderValue);
                        data.put("contactInfo", contactInfo); // gmail
                        data.put("paymentSettings", paymentSettings);
                        data.put("discountCode", discountCode);

                        db.collection("users").document(uid)
                                .set(data, SetOptions.merge())
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(ProfileSettingsActivity.this, "Profile saved successfully", Toast.LENGTH_SHORT).show();
                                    SharedPreferences prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE);
                                    SharedPreferences.Editor editor = prefs.edit();
                                    editor.putString("business_name", businessName);
                                    editor.apply();
                                })

                                .addOnFailureListener(e ->
                                        Toast.makeText(ProfileSettingsActivity.this, "Save failed: " + e.getMessage(), Toast.LENGTH_LONG).show()
                                );
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(ProfileSettingsActivity.this, "Error checking slug: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    private void deleteAccount() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "No user signed in", Toast.LENGTH_SHORT).show();
            return;
        }
        String uid = user.getUid();

        db.collection("users").document(uid)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    user.delete().addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(ProfileSettingsActivity.this, "Account deleted successfully", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(ProfileSettingsActivity.this, LoginActivity.class));
                            finishAffinity();
                        } else {
                            Toast.makeText(ProfileSettingsActivity.this, "Deleted profile data but failed to delete auth user. Re-login required to delete account.", Toast.LENGTH_LONG).show();
                            startActivity(new Intent(ProfileSettingsActivity.this, LoginActivity.class));
                            finishAffinity();
                        }
                    });
                })
                .addOnFailureListener(e ->
                        Toast.makeText(ProfileSettingsActivity.this, "Failed to delete profile data: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}
