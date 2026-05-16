package com.example.tool.tools.maps;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import com.example.multitool.R;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class MapToolActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private EditText editSearch;
    private Button btnSearch, btnMyLocation, btnDirections, btnTraffic, btnNearby;
    private TextView txtLocationInfo;
    private FusedLocationProviderClient fusedLocationClient;
    private boolean trafficEnabled = false;
    private LatLng currentLatLng;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map_tool);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        initViews();

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapFragment);
        if (mapFragment != null) mapFragment.getMapAsync(this);
    }

    private void initViews() {
        editSearch = findViewById(R.id.editSearch);
        btnSearch = findViewById(R.id.btnSearch);
        btnMyLocation = findViewById(R.id.btnMyLocation);
        btnDirections = findViewById(R.id.btnDirections);
        btnTraffic = findViewById(R.id.btnTraffic);
        btnNearby = findViewById(R.id.btnNearby);
        txtLocationInfo = findViewById(R.id.txtLocationInfo);

        if (btnSearch != null) btnSearch.setOnClickListener(v -> searchLocation());
        if (btnMyLocation != null) btnMyLocation.setOnClickListener(v -> goToMyLocation());
        if (btnDirections != null) btnDirections.setOnClickListener(v -> openDirections());
        if (btnTraffic != null) btnTraffic.setOnClickListener(v -> toggleTraffic());
        if (btnNearby != null) btnNearby.setOnClickListener(v -> searchNearby());

        if (editSearch != null) {
            editSearch.setOnEditorActionListener((v, actionId, event) -> { searchLocation(); return true; });
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(true);

        mMap.setOnMapClickListener(latLng -> {
            currentLatLng = latLng;
            if (txtLocationInfo != null) txtLocationInfo.setText(String.format("Lat: %.6f, Lng: %.6f", latLng.latitude, latLng.longitude));
            mMap.addMarker(new MarkerOptions().position(latLng).title("Selected Location"));
        });

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
            goToMyLocation();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 4001);
            LatLng defaultLoc = new LatLng(23.8103, 90.4125); // Dhaka
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLoc, 12));
        }
    }

    private void searchLocation() {
        if (editSearch == null) return;
        String query = editSearch.getText().toString().trim();
        if (query.isEmpty()) return;
        try {
            Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(query));
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");
            if (mapIntent.resolveActivity(getPackageManager()) != null) startActivity(mapIntent);
            else {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=" + Uri.encode(query)));
                startActivity(browserIntent);
            }
        } catch (Exception e) {
            android.location.Geocoder geocoder = new android.location.Geocoder(this);
            try {
                java.util.List<android.location.Address> addresses = geocoder.getFromLocationName(query, 1);
                if (addresses != null && !addresses.isEmpty()) {
                    android.location.Address addr = addresses.get(0);
                    LatLng latLng = new LatLng(addr.getLatitude(), addr.getLongitude());
                    mMap.clear();
                    mMap.addMarker(new MarkerOptions().position(latLng).title(query));
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 14));
                    if (txtLocationInfo != null) txtLocationInfo.setText(addr.getAddressLine(0));
                } else Toast.makeText(this, "Location not found", Toast.LENGTH_SHORT).show();
            } catch (Exception ex) { Toast.makeText(this, "Search error: " + ex.getMessage(), Toast.LENGTH_SHORT).show(); }
        }
    }

    private void goToMyLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 4001);
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null && mMap != null) {
                currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15));
                if (txtLocationInfo != null) txtLocationInfo.setText(String.format("My Location: %.6f, %.6f", location.getLatitude(), location.getLongitude()));
            }
        });
    }

    private void openDirections() {
        String query = editSearch != null ? editSearch.getText().toString().trim() : "";
        Uri uri = query.isEmpty() ? Uri.parse("google.navigation:") : Uri.parse("google.navigation:q=" + Uri.encode(query));
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        intent.setPackage("com.google.android.apps.maps");
        try { startActivity(intent); }
        catch (Exception e) { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/maps?daddr=" + Uri.encode(query)))); }
    }

    private void toggleTraffic() {
        if (mMap != null) {
            trafficEnabled = !trafficEnabled;
            mMap.setTrafficEnabled(trafficEnabled);
            Toast.makeText(this, "Traffic " + (trafficEnabled ? "On" : "Off"), Toast.LENGTH_SHORT).show();
        }
    }

    private void searchNearby() {
        String[] options = {"Restaurants", "Hospitals", "Gas Stations", "ATMs", "Hotels", "Pharmacies", "Shopping"};
        new android.app.AlertDialog.Builder(this).setTitle("Find Nearby")
            .setItems(options, (d, w) -> {
                String query = options[w];
                if (currentLatLng != null) {
                    Uri uri = Uri.parse("geo:" + currentLatLng.latitude + "," + currentLatLng.longitude + "?q=" + Uri.encode(query));
                    Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                    intent.setPackage("com.google.android.apps.maps");
                    try { startActivity(intent); }
                    catch (Exception e) { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=" + Uri.encode(query)))); }
                } else {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=" + Uri.encode(query))));
                }
            }).show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == 4001 && results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) goToMyLocation();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
