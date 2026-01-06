package com.example.weatherinfoapp;

import androidx.appcompat.app.AppCompatActivity;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class WeatherDetailsActivity extends AppCompatActivity {

    TextView txtWeatherDetails;
    ImageView weatherIcon;
    Button btnBack;

    String API_KEY = "bbabb71a83d9d3e3680e357c5812734c";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather_details);

        txtWeatherDetails = findViewById(R.id.txtWeatherDetails);
        weatherIcon = findViewById(R.id.weatherIcon);
        btnBack = findViewById(R.id.btnBack);

        String city = getIntent().getStringExtra("city");

        getWeather(city);

        btnBack.setOnClickListener(v -> finish());
    }

    private void getWeather(String city) {

        new Thread(() -> {
            try {
                String urlString =
                        "https://api.openweathermap.org/data/2.5/weather?q="
                                + city + "&units=metric&appid=" + API_KEY;

                URL url = new URL(urlString);
                HttpURLConnection connection =
                        (HttpURLConnection) url.openConnection();

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream())
                );

                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                JSONObject json = new JSONObject(response.toString());

                String description =
                        json.getJSONArray("weather")
                                .getJSONObject(0)
                                .getString("description")
                                .toLowerCase();

                double temp =
                        json.getJSONObject("main")
                                .getDouble("temp");

                int humidity =
                        json.getJSONObject("main")
                                .getInt("humidity");

                runOnUiThread(() -> {

                    txtWeatherDetails.setText(
                            "City: " + city +
                                    "\nWeather: " + description +
                                    "\nTemperature: " + temp + " °C" +
                                    "\nHumidity: " + humidity + "%"
                    );

                    // ✅ ICON + COLOR LOGIC
                    if (description.contains("clear")) {
                        weatherIcon.setImageResource(R.drawable.ic_sunny);
                        weatherIcon.setColorFilter(Color.parseColor("#FFD740")); // yellow
                    } else if (description.contains("cloud")) {
                        weatherIcon.setImageResource(R.drawable.ic_cloudy);
                        weatherIcon.setColorFilter(Color.WHITE);
                    } else if (description.contains("rain")) {
                        weatherIcon.setImageResource(R.drawable.ic_rain);
                        weatherIcon.setColorFilter(Color.parseColor("#00E5FF")); // blue
                    } else if (description.contains("wind")) {
                        weatherIcon.setImageResource(R.drawable.ic_wind);
                        weatherIcon.setColorFilter(Color.parseColor("#81D4FA")); // light blue
                    } else {
                        weatherIcon.setImageResource(R.drawable.ic_cloudy);
                        weatherIcon.setColorFilter(Color.WHITE);
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() ->
                        txtWeatherDetails.setText("Error loading weather data")
                );
            }
        }).start();
    }
}
