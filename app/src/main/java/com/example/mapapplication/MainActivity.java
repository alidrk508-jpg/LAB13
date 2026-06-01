package com.example.mapapplication;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private Button drk_btnMap;
    private double drk_latitude;
    private double drk_longitude;
    private double drk_altitude;
    private float drk_accuracy;
    RequestQueue drk_requestQueue;
    String drk_insertUrl = "http://10.0.2.2/map_project/createPosition.php";
    LocationManager drk_locationManager;

    private static final int drk_PERMISSION_REQUEST_CODE = 100;

    @Override
    protected void onCreate(Bundle drk_savedInstanceState) {
        super.onCreate(drk_savedInstanceState);
        setContentView(R.layout.activity_main);
        drk_requestQueue = Volley.newRequestQueue(getApplicationContext());
        drk_locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        drk_btnMap = findViewById(R.id.drk_btnMap);
        drk_btnMap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, GoogleMapActivity.class));
            }
        });

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION,
                            Manifest.permission.READ_PHONE_STATE
                    }, drk_PERMISSION_REQUEST_CODE);
        } else {
            drk_startLocationUpdates();
        }
    }

    private void drk_startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        drk_locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 60000, 150, new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location drk_location) {
                drk_latitude = drk_location.getLatitude();
                drk_longitude = drk_location.getLongitude();
                drk_altitude = drk_location.getAltitude();
                drk_accuracy = drk_location.getAccuracy();

                String drk_msg = String.format(
                        getResources().getString(R.string.new_location), drk_latitude,
                        drk_longitude, drk_altitude, drk_accuracy);

                drk_addPosition(drk_latitude, drk_longitude);

                Toast.makeText(getApplicationContext(), drk_msg, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onStatusChanged(String drk_provider, int drk_status, Bundle drk_extras) {
            }

            @Override
            public void onProviderEnabled(@NonNull String drk_provider) {
            }

            @Override
            public void onProviderDisabled(@NonNull String drk_provider) {
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int drk_requestCode, @NonNull String[] drk_permissions, @NonNull int[] drk_grantResults) {
        super.onRequestPermissionsResult(drk_requestCode, drk_permissions, drk_grantResults);
        if (drk_requestCode == drk_PERMISSION_REQUEST_CODE) {
            if (drk_grantResults.length > 0 && drk_grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                drk_startLocationUpdates();
            } else {
                Toast.makeText(this, "Permission refusée. L'application ne peut pas fonctionner.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    void drk_addPosition(final double drk_lat, final double drk_lon) {
        StringRequest drk_request = new StringRequest(Request.Method.POST,
                drk_insertUrl, new Response.Listener<String>() {
            @Override
            public void onResponse(String drk_response) {
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError drk_error) {
            }
        }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> drk_params = new HashMap<>();
                SimpleDateFormat drk_sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

                drk_params.put("latitude", drk_lat + "");
                drk_params.put("longitude", drk_lon + "");
                drk_params.put("date", drk_sdf.format(new Date()));

                String drk_androidId = Settings.Secure.getString(
                        getContentResolver(),
                        Settings.Secure.ANDROID_ID
                );

                drk_params.put("imei", drk_androidId);

                return drk_params;
            }
        };
        drk_requestQueue.add(drk_request);
    }
}