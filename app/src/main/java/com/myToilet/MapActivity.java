package com.myToilet;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final int LOCATION_PERMISSION_REQUEST = 1001;

    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;

    private ToiletDatabaseHelper dbHelper;
    private List<ToiletModel> toiletList = new ArrayList<>();

    private Location currentLocation;
    private ToiletModel nearestToilet;
    private Polyline currentPolyline;

    private Button btnFindToilet, btnShowPath;
    private BottomNavigationView bottomNavigationView;

    private final OkHttpClient client = new OkHttpClient();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);
        // DB
        dbHelper = new ToiletDatabaseHelper(this);
        toiletList = dbHelper.getAllToilets();

        // Map
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) mapFragment.getMapAsync(this);

        // Location
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // UI
        btnFindToilet = findViewById(R.id.btn_find_toilet);
        btnShowPath = findViewById(R.id.btn_show_path);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Ensure nav sits above map and gets clicks
        if (bottomNavigationView != null) bottomNavigationView.bringToFront();

        // Bottom nav listener
        if (bottomNavigationView != null) {
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.action_home) {
                    // Already here
                    return true;
                } else if (id == R.id.action_search) {
                    startActivity(new Intent(this, AddToiletActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                } else if (id == R.id.action_categories) {
                    startActivity(new Intent(this, RatePage.class));
                    overridePendingTransition(0, 0);
                    return true;
                } else if (id == R.id.action_account) {
                    startActivity(new Intent(this, UserAcc.class));
                    overridePendingTransition(0, 0);
                    return true;
                }
                return false;
            });
            // Highlight current tab
            bottomNavigationView.setSelectedItemId(R.id.action_home);
        }

        // Buttons
        btnFindToilet.setOnClickListener(v -> findNearestToiletAndFocus());
        btnShowPath.setOnClickListener(v -> drawRouteToNearest());
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        // Add markers for all toilets
        for (ToiletModel toilet : toiletList) {
            mMap.addMarker(new MarkerOptions()
                    .position(toilet.getLocation())
                    .title(toilet.getName() + " (" + toilet.getType() + ")"));
        }

        // Default view (Sri Lanka)
        LatLng sriLanka = new LatLng(7.8731, 80.7718);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(sriLanka, 7f));

        // Enable location
        enableUserLocation();
    }

    private void enableUserLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST);
            return;
        }
        if (mMap != null) mMap.setMyLocationEnabled(true);

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                currentLocation = location;
                LatLng here = new LatLng(location.getLatitude(), location.getLongitude());
                if (mMap != null) mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(here, 15f));
            }
        });
    }

    private void findNearestToiletAndFocus() {
        if (currentLocation == null) {
            Toast.makeText(this, "Current location not available yet.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (toiletList == null || toiletList.isEmpty()) {
            Toast.makeText(this, "No toilets in database.", Toast.LENGTH_SHORT).show();
            return;
        }

        ToiletModel nearest = null;
        float best = Float.MAX_VALUE;
        float[] dist = new float[1];

        for (ToiletModel t : toiletList) {
            Location.distanceBetween(
                    currentLocation.getLatitude(), currentLocation.getLongitude(),
                    t.getLocation().latitude, t.getLocation().longitude,
                    dist
            );
            if (dist[0] < best) {
                best = dist[0];
                nearest = t;
            }
        }

        if (nearest == null) {
            Toast.makeText(this, "Could not find nearest toilet.", Toast.LENGTH_SHORT).show();
            return;
        }

        nearestToilet = nearest;

        // Highlight nearest toilet
        mMap.addMarker(new MarkerOptions()
                .position(nearestToilet.getLocation())
                .title("Nearest: " + nearestToilet.getName())
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE)));

        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(nearestToilet.getLocation(), 16f));
        Toast.makeText(this, "Nearest toilet: " + nearestToilet.getName(), Toast.LENGTH_LONG).show();
    }

    private void drawRouteToNearest() {
        if (currentLocation == null) {
            Toast.makeText(this, "Current location not available.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (nearestToilet == null) {
            Toast.makeText(this, "Tap 'Find Nearest Toilet' first.", Toast.LENGTH_SHORT).show();
            return;
        }

        String apiKey = "AIzaSyAfPUP0qq--O33HTYqDlMVEAbzmBqkx-8E"; // <-- replace with your key
        String url = "https://maps.googleapis.com/maps/api/directions/json?"
                + "origin=" + currentLocation.getLatitude() + "," + currentLocation.getLongitude()
                + "&destination=" + nearestToilet.getLocation().latitude + "," + nearestToilet.getLocation().longitude
                + "&mode=walking"
                + "&key=" + apiKey;

        new FetchRouteTask().execute(url);
    }

    private class FetchRouteTask extends AsyncTask<String, Void, List<LatLng>> {
        @Override
        protected List<LatLng> doInBackground(String... urls) {
            List<LatLng> points = new ArrayList<>();
            try {
                Request request = new Request.Builder().url(urls[0]).build();
                Response response = client.newCall(request).execute();
                if (!response.isSuccessful() || response.body() == null) return points;

                String jsonData = response.body().string();
                JSONObject jsonObject = new JSONObject(jsonData);

                if (jsonObject.has("status") && !"OK".equals(jsonObject.getString("status"))) {
                    return points;
                }

                JSONArray routes = jsonObject.getJSONArray("routes");
                if (routes.length() > 0) {
                    // Use overview polyline for a clean single line
                    String overview = routes.getJSONObject(0)
                            .getJSONObject("overview_polyline")
                            .getString("points");
                    points.addAll(decodePolyline(overview));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return points;
        }

        @Override
        protected void onPostExecute(List<LatLng> points) {
            if (points.isEmpty()) {
                Toast.makeText(MapActivity.this, "Route not found.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (currentPolyline != null) currentPolyline.remove();

            PolylineOptions options = new PolylineOptions()
                    .addAll(points)
                    .width(10f)
                    .color(0xFF2755B0)
                    .geodesic(true);

            currentPolyline = mMap.addPolyline(options);
        }
    }

    private List<LatLng> decodePolyline(String encoded) {
        List<LatLng> poly = new ArrayList<>();
        int index = 0, len = encoded.length();
        int lat = 0, lng = 0;

        while (index < len) {
            int b, shift = 0, result = 0;
            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1f) << shift;
                shift += 5;
            } while (b >= 0x20);
            int dlat = ((result & 1) != 0) ? ~(result >> 1) : (result >> 1);
            lat += dlat;

            shift = 0;
            result = 0;
            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1f) << shift;
                shift += 5;
            } while (b >= 0x20);
            int dlng = ((result & 1) != 0) ? ~(result >> 1) : (result >> 1);
            lng += dlng;

            poly.add(new LatLng(lat / 1E5, lng / 1E5));
        }
        return poly;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableUserLocation();
            } else {
                Toast.makeText(this, "Location permission denied.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
