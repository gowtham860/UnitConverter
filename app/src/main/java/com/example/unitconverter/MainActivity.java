package com.example.unitconverter;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // Declare UI components
    Spinner categorySpinner, fromSpinner, toSpinner;
    EditText inputValue;
    Button convertButton;
    TextView resultText;

    // Measurement categories
    String[] categories = {
            "Length",
            "Weight",
            "Volume",
            "Temperature"
    };

    // Units for each category
    String[][] units = {
            {"Centimeter", "Meter", "Kilometer", "Inch", "Foot"},
            {"Gram", "Kilogram", "Milligram", "Pound"},
            {"Liter", "Milliliter", "Gallon"},
            {"Celsius", "Fahrenheit", "Kelvin"}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Connect XML components with Java
        categorySpinner = findViewById(R.id.categorySpinner);
        fromSpinner = findViewById(R.id.fromSpinner);
        toSpinner = findViewById(R.id.toSpinner);
        inputValue = findViewById(R.id.inputValue);
        convertButton = findViewById(R.id.convertButton);
        resultText = findViewById(R.id.resultText);

        // Category dropdown adapter
        ArrayAdapter<String> categoryAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        categories
                );

        categoryAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        categorySpinner.setAdapter(categoryAdapter);

        // Load default units
        updateUnits(0);

        // Category selection listener
        categorySpinner.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        updateUnits(position);
                        resultText.setText(R.string.result_placeholder);
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent) {
                    }
                });

        // Convert button click
        convertButton.setOnClickListener(v -> convert());
    }

    // Update unit dropdowns
    private void updateUnits(int category) {

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        units[category]
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        fromSpinner.setAdapter(adapter);
        toSpinner.setAdapter(adapter);

        fromSpinner.setSelection(0);
        toSpinner.setSelection(1);
    }

    // Main conversion function
    private void convert() {

        String valueText =
                inputValue.getText().toString().trim();

        // Empty input validation
        if (valueText.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please enter a value",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        double value;

        // Numeric input validation
        try {
            value = Double.parseDouble(valueText);

            if (!Double.isFinite(value)) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            Toast.makeText(
                    this,
                    "Please enter a valid number",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        int category =
                categorySpinner.getSelectedItemPosition();

        int from =
                fromSpinner.getSelectedItemPosition();

        int to =
                toSpinner.getSelectedItemPosition();

        double result;

        // Select conversion category
        switch (category) {

            case 0:
                result = convertLength(value, from, to);
                break;

            case 1:
                result = convertWeight(value, from, to);
                break;

            case 2:
                result = convertVolume(value, from, to);
                break;

            case 3:
                result = convertTemperature(value, from, to);
                break;

            default:
                return;
        }

        // Display result
        resultText.setText(
                String.format(
                        Locale.US,
                        "%.4f %s",
                        result,
                        units[category][to]
                )
        );
    }

    // LENGTH CONVERSION
    private double convertLength(
            double value, int from, int to) {

        double[] factors = {
                0.01,
                1.0,
                1000.0,
                0.0254,
                0.3048
        };

        return value * factors[from] / factors[to];
    }

    // WEIGHT CONVERSION
    private double convertWeight(
            double value, int from, int to) {

        double[] factors = {
                1.0,
                1000.0,
                0.001,
                453.59237
        };

        return value * factors[from] / factors[to];
    }

    // VOLUME CONVERSION
    private double convertVolume(
            double value, int from, int to) {

        double[] factors = {
                1.0,
                0.001,
                3.785411784
        };

        return value * factors[from] / factors[to];
    }

    // TEMPERATURE CONVERSION
    private double convertTemperature(
            double value, int from, int to) {

        double celsius;

        // Convert source unit to Celsius
        if (from == 0) {
            celsius = value;
        } else if (from == 1) {
            celsius = (value - 32) * 5 / 9;
        } else {
            celsius = value - 273.15;
        }

        // Convert Celsius to target unit
        if (to == 0) {
            return celsius;
        } else if (to == 1) {
            return (celsius * 9 / 5) + 32;
        } else {
            return celsius + 273.15;
        }
    }
}
