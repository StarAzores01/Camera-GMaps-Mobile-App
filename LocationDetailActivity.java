package com.example.pincam;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.pincam.R;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.ArrayList;
import java.util.List;

/**
 * LocationDetailActivity
 * Shows detailed information about a selected cultural heritage site:
 *  - Mini embedded map pinpointing the location
 *  - Site name and full parish name
 *  - Description paragraph
 *  - Facts list (bullet points)
 *  - Photo gallery of pictures taken by the user
 *  - "Add Picture" button that opens CameraActivity
 *
 * Back button is in the top-left of the toolbar.
 */
public class LocationDetailActivity extends AppCompatActivity implements OnMapReadyCallback {

    // Intent extras keys (used by MapsActivity when starting this activity)
    public static final String EXTRA_NAME      = "extra_name";
    public static final String EXTRA_FULL_NAME = "extra_full_name";
    public static final String EXTRA_LATITUDE  = "extra_latitude";
    public static final String EXTRA_LONGITUDE = "extra_longitude";
    public static final String EXTRA_DESCRIPTION = "extra_description";
    public static final String EXTRA_FACTS     = "extra_facts";

    private static final int REQUEST_CAMERA_PERMISSION = 101;
    public  static final int REQUEST_TAKE_PHOTO        = 102;

    private MapView mMapView;
    private double mLatitude;
    private double mLongitude;

    // Stores URIs of photos taken for this session
    private final List<Uri> photoUris = new ArrayList<>();
    private LinearLayout photoGallery;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_location_detail);

        // ---- Toolbar / back button ----
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        ImageButton backBtn = findViewById(R.id.btn_back);
        backBtn.setOnClickListener(v -> onBackPressed());

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
        }

        // ---- Read intent data ----
        String name        = getIntent().getStringExtra(EXTRA_NAME);
        String fullName    = getIntent().getStringExtra(EXTRA_FULL_NAME);
        mLatitude          = getIntent().getDoubleExtra(EXTRA_LATITUDE, 0);
        mLongitude         = getIntent().getDoubleExtra(EXTRA_LONGITUDE, 0);
        String description = getIntent().getStringExtra(EXTRA_DESCRIPTION);
        String[] facts     = getIntent().getStringArrayExtra(EXTRA_FACTS);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(name != null ? name : "Heritage Site");
        }

        // ---- Bind views ----
        TextView tvName        = findViewById(R.id.tv_location_name);
        TextView tvFullName    = findViewById(R.id.tv_full_name);
        TextView tvDescription = findViewById(R.id.tv_description);
        LinearLayout factsContainer = findViewById(R.id.facts_container);
        photoGallery           = findViewById(R.id.photo_gallery);
        Button btnAddPicture   = findViewById(R.id.btn_add_picture);

        tvName.setText(name);
        tvFullName.setText(fullName);
        tvDescription.setText(description);

        // Build facts list
        if (facts != null) {
            for (String fact : facts) {
                TextView factView = new TextView(this);
                factView.setText("• " + fact);
                factView.setTextSize(14f);
                factView.setPadding(0, 4, 0, 4);
                factView.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
                factsContainer.addView(factView);
            }
        }

        // ---- Mini map ----
        mMapView = findViewById(R.id.mini_map);
        mMapView.onCreate(savedInstanceState);
        mMapView.getMapAsync(this);

        // ---- Add Picture button ----
        btnAddPicture.setOnClickListener(v -> requestCameraAndOpen());
    }

    // ---- Mini map callback ----
    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        googleMap.setMapType(GoogleMap.MAP_TYPE_SATELLITE);
        LatLng position = new LatLng(mLatitude, mLongitude);

        BitmapDrawable bitmapdraw = (BitmapDrawable) getResources().getDrawable(R.drawable.pin);
        Bitmap b = bitmapdraw.getBitmap();
        Bitmap smallMarker = Bitmap.createScaledBitmap(b, 80, 80, false);

        googleMap.addMarker(new MarkerOptions()
                .position(position)
                .icon(BitmapDescriptorFactory.fromBitmap(smallMarker))
        );


        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 15));
        googleMap.getUiSettings().setAllGesturesEnabled(false);
        googleMap.getUiSettings().setZoomControlsEnabled(false);
    }

    // ---- Camera permission + launch ----
    private void requestCameraAndOpen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    REQUEST_CAMERA_PERMISSION);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(this, "Camera permission is required to take photos.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void openCamera() {
        Intent intent = new Intent(this, CameraActivity.class);
        startActivityForResult(intent, REQUEST_TAKE_PHOTO);
    }

    // ---- Receive photo back from CameraActivity ----
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_TAKE_PHOTO && resultCode == RESULT_OK && data != null) {
            String uriString = data.getStringExtra(CameraActivity.RESULT_PHOTO_URI);
            if (uriString != null) {
                Uri photoUri = Uri.parse(uriString);
                photoUris.add(photoUri);
                addPhotoToGallery(photoUri);
            }
        }
    }

    /**
     * Adds a thumbnail ImageView to the horizontal photo gallery strip.
     */
    private void addPhotoToGallery(Uri uri) {
        int size = (int) (120 * getResources().getDisplayMetrics().density); // 120dp
        int margin = (int) (8 * getResources().getDisplayMetrics().density);  // 8dp

        ImageView imageView = new ImageView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
        params.setMargins(0, 0, margin, 0);
        imageView.setLayoutParams(params);
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imageView.setImageURI(uri);

        // Add rounded corners via shape background
        imageView.setBackgroundResource(R.drawable.photo_thumbnail_bg);
        imageView.setClipToOutline(true);

        photoGallery.addView(imageView);

        // Make gallery visible once there is at least one photo
        photoGallery.setVisibility(View.VISIBLE);
    }

    // ---- Toolbar back button ----
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    // ---- MapView lifecycle forwarding (required) ----
    @Override
    protected void onResume()  { super.onResume();  mMapView.onResume(); }
    @Override
    protected void onPause()   { super.onPause();   mMapView.onPause(); }
    @Override
    protected void onDestroy() { super.onDestroy(); mMapView.onDestroy(); }
    @Override
    public void onLowMemory()  { super.onLowMemory(); mMapView.onLowMemory(); }
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        mMapView.onSaveInstanceState(outState);
    }
}