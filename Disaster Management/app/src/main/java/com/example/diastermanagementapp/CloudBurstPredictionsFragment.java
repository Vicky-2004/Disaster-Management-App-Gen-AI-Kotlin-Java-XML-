package com.example.diastermanagementapp;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import android.os.Handler;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.aniketjain.weatherapp.R;


public class CloudBurstPredictionsFragment extends Fragment {

    private EditText cityName, pressure, windSpeed, humidity, rainfall;
    private Button checkConditionsButton;

    public CloudBurstPredictionsFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_cloud_burst_predictions, container, false);


        // Initialize UI elements
        cityName = view.findViewById(R.id.editTextCityName);
        pressure = view.findViewById(R.id.editTextPressure);
        windSpeed = view.findViewById(R.id.editTextWindSpeed);
        humidity = view.findViewById(R.id.editTextHumidity);
        rainfall = view.findViewById(R.id.editTextRainfall);
        checkConditionsButton = view.findViewById(R.id.buttonCheckConditions);

        // Set button listener
        checkConditionsButton.setOnClickListener(v -> checkCloudBurstConditions());


        return view;
    }

    private void checkCloudBurstConditions() {
        String city = cityName.getText().toString().trim();
        String pressureValue = pressure.getText().toString().trim();
        String windSpeedValue = windSpeed.getText().toString().trim();
        String humidityValue = humidity.getText().toString().trim();
        String rainfallValue = rainfall.getText().toString().trim();

        // Validation: Ensure all fields are filled
        if (TextUtils.isEmpty(city) || TextUtils.isEmpty(pressureValue) || TextUtils.isEmpty(windSpeedValue) ||
                TextUtils.isEmpty(humidityValue) || TextUtils.isEmpty(rainfallValue)) {
            Toast.makeText(getContext(), "All fields must be filled", Toast.LENGTH_SHORT).show();
            return;
        }

        // Parse the input values
        double pressure = Double.parseDouble(pressureValue);
        double windSpeed = Double.parseDouble(windSpeedValue);
        double humidity = Double.parseDouble(humidityValue);
        double rainfall = Double.parseDouble(rainfallValue);

        // Show progress dialog for 3 seconds
        ProgressDialog progressDialog = new ProgressDialog(getContext());
        progressDialog.setMessage("Checking cloud burst conditions...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        new Handler().postDelayed(() -> {
            progressDialog.dismiss();
            showResultDialog(pressure, windSpeed, humidity, rainfall);
        }, 3000);
    }

    private void showResultDialog(double pressure, double windSpeed, double humidity, double rainfall) {
        boolean cloudBurst = checkIfCloudBurst(pressure, windSpeed, humidity, rainfall);

        // Inflate custom alert layout
        LayoutInflater inflater = getLayoutInflater();
        View alertLayout = inflater.inflate(R.layout.alert_cloud_burst, null);

        // Set up the image and message in the custom alert layout
        ImageView alertImage = alertLayout.findViewById(R.id.alertImage);
        TextView alertMessage = alertLayout.findViewById(R.id.alertMessage);

        if (cloudBurst) {
            alertMessage.setText("Conditions indicate a possible Cloud Burst.");
            alertImage.setImageResource(R.drawable.cloudburstyes);  // Replace with your image
        } else {
            alertMessage.setText("Wow! No Cloud Burst detected.");
            alertImage.setImageResource(R.drawable.cloudburstno);  // Replace with another image if desired
        }

        // Build and show the alert dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setView(alertLayout);
        builder.setCancelable(false);

        // If cloud burst is detected, show the "Inform Cloud Burst Team" button
        if (cloudBurst) {
            builder.setPositiveButton("Inform Cloud Burst Team", (dialog, which) -> {
                Intent dialIntent = new Intent(Intent.ACTION_DIAL);
                dialIntent.setData(Uri.parse("tel:100"));
                startActivity(dialIntent);
            });
        }

        // Add "Close" button
        builder.setNegativeButton("Close", (dialog, which) -> dialog.dismiss());

        AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }

    private boolean checkIfCloudBurst(double pressure, double windSpeed, double humidity, double rainfall) {
        // Cloud burst condition check based on threshold values
        return pressure < 1000 && windSpeed >= 10 && humidity >= 80 && rainfall >= 100;
    }

}