package com.example.diastermanagementapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.gridlayout.widget.GridLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aniketjain.weatherapp.R;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.net.PlacesClient;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class SOSFragment extends Fragment implements OnMapReadyCallback {

    private GridLayout gridLayout;
    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;
    private LatLng currentLatLng;
    private Spinner categorySpinner;
    private RecyclerView recyclerView;
    private PlacesClient placesClient;
    private PlaceAdapter placeAdapter;
    private final List<Place> placeList = new ArrayList<>();
    private final String[] categories = {"hospital", "police", "ngo", "atm"};
    private static final int LOCATION_PERMISSION_CODE = 1001;
    private static final int SMS_PERMISSION_CODE = 2001;

    public SOSFragment() {}

    private static class SOS {
        int iconRes;
        String title;
        String number;

        public SOS(int iconRes, String title, String number) {
            this.iconRes = iconRes;
            this.title = title;
            this.number = number;
        }
    }

    private final SOS[] sosList = new SOS[]{
            new SOS(R.drawable.ic_police, "Police", "100"),
            new SOS(R.drawable.ic_fire, "Fire", "101"),
            new SOS(R.drawable.ic_women, "Women Helpline", "1091"),
            new SOS(R.drawable.ic_child, "Child Helpline", "1098"),
            new SOS(R.drawable.ic_ambulance, "Ambulance", "102"),
            new SOS(R.drawable.ic_disaster, "Disaster Mgmt", "108")
    };

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_s_o_s, container, false);

        gridLayout = view.findViewById(R.id.gridLayout);
        categorySpinner = view.findViewById(R.id.categorySpinner);
        recyclerView = view.findViewById(R.id.placesRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        placeAdapter = new PlaceAdapter(placeList, getContext());
        recyclerView.setAdapter(placeAdapter);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) mapFragment.getMapAsync(this);

        // Initialize Places API
        Places.initialize(requireContext(), "AIzaSyAfWwxNGWagAh8MHKezAouLu6n708DUb-Q");
        placesClient = Places.createClient(requireContext());

        // Add SOS cards
        for (SOS sos : sosList) {
            View card = LayoutInflater.from(getContext()).inflate(R.layout.item_sos_card, gridLayout, false);

            ImageView sosImage = card.findViewById(R.id.sosImage);
            TextView sosTitle = card.findViewById(R.id.sosTitle);

            sosImage.setImageResource(sos.iconRes);
            sosTitle.setText(sos.title);

            card.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + sos.number));
                startActivity(intent);
            });

            gridLayout.addView(card);
        }

        // Handle Spinner
        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (currentLatLng != null) {
                    fetchNearbyPlaces(categories[position]);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Alert Button Handler
        Button btnSendAlert = view.findViewById(R.id.btnSendAlert);
        btnSendAlert.setOnClickListener(v -> {
            if (currentLatLng != null) {
                String message = "Hey, I am in danger. I need help. My location: https://www.google.com/maps?q=" +
                        currentLatLng.latitude + "," + currentLatLng.longitude;

                if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.SEND_SMS)
                        != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(requireActivity(),
                            new String[]{Manifest.permission.SEND_SMS}, SMS_PERMISSION_CODE);
                } else {
                   // sendSMS("9028013976", message);
                    sendSMS("9172422245", message);
                }
            } else {
                Toast.makeText(getContext(), "Location not available yet.", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
            getCurrentLocation();
        } else {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_CODE);
        }
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) return;

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15));
            }
        });
    }

    private void fetchNearbyPlaces(String type) {
        if (mMap == null || currentLatLng == null) return;

        mMap.clear();
        placeList.clear();

        double lat = currentLatLng.latitude;
        double lng = currentLatLng.longitude;

        String url = "https://maps.googleapis.com/maps/api/place/nearbysearch/json" +
                "?location=" + lat + "," + lng +
                "&radius=2000" +
                "&type=" + type +
                "&key=AIzaSyAfWwxNGWagAh8MHKezAouLu6n708DUb-Q";

        RequestQueue queue = Volley.newRequestQueue(requireContext());

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray results = response.getJSONArray("results");

                        for (int i = 0; i < results.length(); i++) {
                            JSONObject placeObj = results.getJSONObject(i);
                            String name = placeObj.getString("name");
                            String address = placeObj.getString("vicinity");
                            JSONObject location = placeObj.getJSONObject("geometry").getJSONObject("location");
                            double lat1 = location.getDouble("lat");
                            double lng1 = location.getDouble("lng");
                            LatLng latLng = new LatLng(lat1, lng1);

                            mMap.addMarker(new MarkerOptions().position(latLng).title(name));
                            placeList.add(new Place(name, address, latLng));
                        }

                        placeAdapter.notifyDataSetChanged();
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }, Throwable::printStackTrace);

        queue.add(jsonObjectRequest);
    }

    private void sendSMS(String phoneNumber, String message) {
        try {
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(phoneNumber, null, message, null, null);
            Toast.makeText(getContext(), "Alert sent via SMS!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(getContext(), "Failed to send SMS: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        if (requestCode == LOCATION_PERMISSION_CODE && grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED) {
                mMap.setMyLocationEnabled(true);
                getCurrentLocation();
            }
        }
    }
}
