package com.example.diastermanagementapp;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import androidx.fragment.app.Fragment;

import com.aniketjain.weatherapp.R;

public class DisasterPredictFragment extends Fragment {

    private EditText inputPressure, inputWindSpeed, inputHumidity, inputRainfall;
    private Button btnAnalyze;

    public DisasterPredictFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View rootView = inflater.inflate(R.layout.fragment_disaster_predict, container, false);

        // Initializing views
        inputPressure = rootView.findViewById(R.id.input_pressure);
        inputWindSpeed = rootView.findViewById(R.id.input_wind_speed);
        inputHumidity = rootView.findViewById(R.id.input_humidity);
        inputRainfall = rootView.findViewById(R.id.input_rainfall);
        btnAnalyze = rootView.findViewById(R.id.btn_analyze);

        // Set up button click listener
        btnAnalyze.setOnClickListener(v -> analyzeDisaster());

        return rootView;
    }

    private void analyzeDisaster() {
        try {
            // Retrieve input values
            float pressure = Float.parseFloat(inputPressure.getText().toString());
            float windSpeed = Float.parseFloat(inputWindSpeed.getText().toString());
            float humidity = Float.parseFloat(inputHumidity.getText().toString());
            float rainfall = Float.parseFloat(inputRainfall.getText().toString());

            // Call the disaster prediction method
            String disasterType = predictDisaster(pressure, windSpeed, humidity, rainfall);

            // Show the detailed result in an AlertDialog
            showResultDialog(disasterType, pressure, windSpeed, humidity, rainfall);

        } catch (NumberFormatException e) {
            showResultDialog("Invalid Input", 0, 0, 0, 0);
        }
    }

    private String predictDisaster(float pressure, float windSpeed, float humidity, float rainfall) {
        // Detailed prediction logic based on input values
        String disasterType = "No disaster detected";
        String severity = "Low";
        String solution = "No immediate actions required.";

        if (windSpeed >= 119 && pressure < 1000 && humidity >= 70) {
            disasterType = "Cyclone/Typhoon/Hurricane";
            severity = "High";
            solution = "Evacuate immediately, secure property, and follow local authorities’ guidance.";
        } else if (windSpeed >= 70 && humidity >= 60 && rainfall > 10) {
            disasterType = "Thunderstorm";
            severity = "Moderate";
            solution = "Seek shelter indoors, avoid driving, and stay away from windows.";
        } else if (rainfall > 50) {
            disasterType = "Flooding";
            severity = "High";
            solution = "Avoid flood-prone areas, prepare for evacuation if necessary, and monitor emergency updates.";
        } else if (humidity < 30 && rainfall < 10) {
            disasterType = "Drought";
            severity = "Moderate";
            solution = "Conserve water, avoid outdoor activities during peak sun hours, and monitor local drought response measures.";
        } else if (windSpeed >= 180 && pressure < 990) {
            disasterType = "Tornado";
            severity = "High";
            solution = "Take shelter in a basement or interior room, away from windows. Monitor local warnings.";
        }

        return disasterType + "\nSeverity: " + severity + "\nSolution: " + solution;
    }

    private void showResultDialog(String disasterType, float pressure, float windSpeed, float humidity, float rainfall) {
        String detailedAnalysis = "Detailed Analysis:\n" +
                "Pressure: " + pressure + " hPa\n" +
                "Wind Speed: " + windSpeed + " km/h\n" +
                "Humidity: " + humidity + "%\n" +
                "Rainfall: " + rainfall + " mm\n\n" +
                "Prediction: " + disasterType;

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Disaster Prediction Result")
                .setMessage(detailedAnalysis)
                .setPositiveButton("OK", (dialog, id) -> dialog.dismiss())
                .setNegativeButton("More Info", (dialog, id) -> {
                    // Provide additional info, you can launch a new activity or show more info in a dialog.
                    showMoreInfo();
                })
                .create()
                .show();
    }

    private void showMoreInfo() {
        // This could show additional information, such as more detailed descriptions of each disaster.
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("More Information")
                .setMessage("Cyclone: A powerful tropical storm with wind speeds greater than 119 km/h. Severe damage can occur, including flooding and storm surges.\n\n" +
                        "Thunderstorm: Characterized by heavy rainfall, strong winds, and possible hail. Seek shelter to stay safe.\n\n" +
                        "Flooding: Can be caused by heavy rainfall, snowmelt, or coastal surges. Always avoid flood-prone areas during extreme weather.\n\n" +
                        "Drought: Prolonged dry conditions that can affect agriculture and water resources. Water conservation is crucial.\n\n" +
                        "Tornado: A violently rotating column of air in contact with the ground. Seek immediate shelter and avoid windows.")
                .setPositiveButton("OK", (dialog, id) -> dialog.dismiss())
                .create()
                .show();
    }
}
