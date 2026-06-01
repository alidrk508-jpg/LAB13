package com.example.mapapplication;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.Locale;

public class GoogleMapActivity extends AppCompatActivity {

    private MapView drk_map;
    private RequestQueue drk_requestQueue;
    private final String drk_showUrl = "http://10.0.2.2/map_project/getPosition.php";

    @Override
    protected void onCreate(Bundle drk_savedInstanceState) {
        super.onCreate(drk_savedInstanceState);

        Configuration.getInstance().setUserAgentValue(getPackageName());
        Configuration.getInstance().load(getApplicationContext(), getSharedPreferences("osmdroid", MODE_PRIVATE));

        setContentView(R.layout.activity_google_map);

        drk_map = findViewById(R.id.drk_map);
        drk_map.setTileSource(TileSourceFactory.MAPNIK);
        drk_map.setMultiTouchControls(true);

        drk_map.getController().setZoom(15.0);
        drk_map.getController().setCenter(new GeoPoint(48.8584, 2.2945));

        drk_requestQueue = Volley.newRequestQueue(getApplicationContext());

        drk_loadPositions();
    }

    private void drk_loadPositions() {
        JsonObjectRequest drk_jsonObjectRequest = new JsonObjectRequest(
                Request.Method.POST,
                drk_showUrl,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject drk_response) {
                        try {
                            JSONArray drk_positions = drk_response.getJSONArray("positions");
                            if (drk_positions.length() > 0) {
                                for (int drk_i = 0; drk_i < drk_positions.length(); drk_i++) {
                                    JSONObject drk_position = drk_positions.getJSONObject(drk_i);
                                    double drk_lat = drk_position.getDouble("latitude");
                                    double drk_lng = drk_position.getDouble("longitude");

                                    Marker drk_marker = new Marker(drk_map);
                                    GeoPoint drk_point = new GeoPoint(drk_lat, drk_lng);
                                    drk_marker.setPosition(drk_point);
                                    drk_marker.setTitle("Position " + (drk_i + 1));

                                    Drawable drk_drawable = ResourcesCompat.getDrawable(getResources(), R.drawable.marker, null);
                                    if (drk_drawable != null) {
                                        Bitmap drk_bitmap;
                                        if (drk_drawable instanceof BitmapDrawable) {
                                            drk_bitmap = ((BitmapDrawable) drk_drawable).getBitmap();
                                        } else {
                                            drk_bitmap = Bitmap.createBitmap(drk_drawable.getIntrinsicWidth(),
                                                    drk_drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
                                            Canvas drk_canvas = new Canvas(drk_bitmap);
                                            drk_drawable.setBounds(0, 0, drk_canvas.getWidth(), drk_canvas.getHeight());
                                            drk_drawable.draw(drk_canvas);
                                        }
                                        Bitmap drk_scaledBitmap = Bitmap.createScaledBitmap(drk_bitmap, 80, 80, false);
                                        drk_marker.setIcon(new BitmapDrawable(getResources(), drk_scaledBitmap));
                                    }

                                    drk_marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                                    drk_map.getOverlays().add(drk_marker);
                                    
                                    if (drk_i == drk_positions.length() - 1) {
                                        drk_map.getController().animateTo(drk_point);
                                    }
                                }
                                drk_map.invalidate();
                            }
                        } catch (JSONException drk_e) {
                            drk_e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError drk_error) {
                        Toast.makeText(GoogleMapActivity.this, "Erreur serveur : " + drk_error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
        );

        drk_requestQueue.add(drk_jsonObjectRequest);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (drk_map != null) drk_map.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (drk_map != null) drk_map.onPause();
    }
}
