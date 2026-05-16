package com.example.tool.tools.converters;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.multitool.R;
import com.example.tool.tools.converters.CurrencyConverter;
import com.example.tool.tools.converters.FileConverter;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class UnitConverterActivity extends AppCompatActivity {
    
    private Spinner spinnerCategory;
    private Spinner spinnerFrom, spinnerTo;
    private EditText editValue;
    private TextView txtResult, txtFormula;
    
    private String[] categories = {
        "Length", "Area", "Volume", "Weight", "Temperature", 
        "Speed", "Time", "Data", "Currency", "Pressure"
    };
    
    // Length units
    private String[] lengthUnits = {
        "Meter (m)", "Kilometer (km)", "Centimeter (cm)", "Millimeter (mm)",
        "Mile (mi)", "Yard (yd)", "Foot (ft)", "Inch (in)", "Nautical Mile (nmi)"
    };
    private double[] lengthFactors = {
        1.0, 0.001, 100.0, 1000.0,
        0.000621371, 1.09361, 3.28084, 39.3701, 0.000539957
    };
    
    // Weight units
    private String[] weightUnits = {
        "Kilogram (kg)", "Gram (g)", "Milligram (mg)", "Metric Ton (t)",
        "Pound (lb)", "Ounce (oz)", "Stone (st)", "US Ton", "UK Ton"
    };
    private double[] weightFactors = {
        1.0, 1000.0, 1000000.0, 0.001,
        2.20462, 35.274, 0.157473, 0.00110231, 0.000984207
    };
    
    // Temperature units
    private String[] temperatureUnits = {
        "Celsius (°C)", "Fahrenheit (°F)", "Kelvin (K)"
    };
    
    private ArrayAdapter<String> categoryAdapter;
    private ArrayAdapter<String> unitAdapter;
    private CurrencyConverter currencyConverter;
    private FileConverter fileConverter;
    private DecimalFormat decimalFormat;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_unit_converter);
        
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerFrom = findViewById(R.id.spinnerFrom);
        spinnerTo = findViewById(R.id.spinnerTo);
        editValue = findViewById(R.id.editValue);
        txtResult = findViewById(R.id.txtResult);
        txtFormula = findViewById(R.id.txtFormula);
        
        currencyConverter = new CurrencyConverter(this);
        fileConverter = new FileConverter(this);
        decimalFormat = new DecimalFormat("#,###.######");
        
        setupCategorySpinner();
        setupValueListener();
    }
    
    private void setupCategorySpinner() {
        categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);
        
        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateUnitSpinners(position);
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }
    
    private void updateUnitSpinners(int categoryIndex) {
        String[] units = getUnitsForCategory(categoryIndex);
        
        unitAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, units);
        unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFrom.setAdapter(unitAdapter);
        spinnerTo.setAdapter(unitAdapter);
        
        spinnerFrom.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                performConversion();
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        
        spinnerTo.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                performConversion();
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }
    
    private void setupValueListener() {
        editValue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                performConversion();
            }
            
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }
    
    private void performConversion() {
        String valueStr = editValue.getText().toString();
        if (valueStr.isEmpty()) {
            txtResult.setText("0");
            return;
        }
        
        try {
            double value = Double.parseDouble(valueStr);
            int category = spinnerCategory.getSelectedItemPosition();
            int fromIndex = spinnerFrom.getSelectedItemPosition();
            int toIndex = spinnerTo.getSelectedItemPosition();
            
            double result = convert(category, value, fromIndex, toIndex);
            txtResult.setText(decimalFormat.format(result));
            
            // Show formula
            String formula = getFormula(category, value, fromIndex, toIndex);
            txtFormula.setText(formula);
            
        } catch (NumberFormatException e) {
            txtResult.setText("Invalid number");
        }
    }
    
    private double convert(int category, double value, int fromIndex, int toIndex) {
        switch (category) {
            case 0: // Length
                return convertLength(value, fromIndex, toIndex);
            case 1: // Area
                return convertArea(value, fromIndex, toIndex);
            case 2: // Volume
                return convertVolume(value, fromIndex, toIndex);
            case 3: // Weight
                return convertWeight(value, fromIndex, toIndex);
            case 4: // Temperature
                return convertTemperature(value, fromIndex, toIndex);
            case 5: // Speed
                return convertSpeed(value, fromIndex, toIndex);
            case 6: // Time
                return convertTime(value, fromIndex, toIndex);
            case 7: // Data
                return convertData(value, fromIndex, toIndex);
            case 8: // Currency
                return currencyConverter.convert(value, fromIndex, toIndex);
            case 9: // Pressure
                return convertPressure(value, fromIndex, toIndex);
            default:
                return value;
        }
    }
    
    private double convertLength(double value, int from, int to) {
        double meters = value / lengthFactors[from];
        return meters * lengthFactors[to];
    }
    
    private double convertWeight(double value, int from, int to) {
        double kg = value / weightFactors[from];
        return kg * weightFactors[to];
    }
    
    private double convertTemperature(double value, int from, int to) {
        // Convert to Celsius first
        double celsius;
        switch (from) {
            case 0: // Celsius
                celsius = value;
                break;
            case 1: // Fahrenheit
                celsius = (value - 32) * 5 / 9;
                break;
            case 2: // Kelvin
                celsius = value - 273.15;
                break;
            default:
                celsius = value;
        }
        
        // Convert from Celsius to target
        switch (to) {
            case 0: // Celsius
                return celsius;
            case 1: // Fahrenheit
                return celsius * 9 / 5 + 32;
            case 2: // Kelvin
                return celsius + 273.15;
            default:
                return celsius;
        }
    }
    
    private double convertArea(double value, int from, int to) {
        // Simplified area conversion
        return value; // TODO: Implement
    }
    
    private double convertVolume(double value, int from, int to) {
        // Simplified volume conversion
        return value; // TODO: Implement
    }
    
    private double convertSpeed(double value, int from, int to) {
        // Simplified speed conversion
        return value; // TODO: Implement
    }
    
    private double convertTime(double value, int from, int to) {
        // Simplified time conversion
        return value; // TODO: Implement
    }
    
    private double convertData(double value, int from, int to) {
        // Simplified data conversion
        return value; // TODO: Implement
    }
    
    private double convertPressure(double value, int from, int to) {
        // Simplified pressure conversion
        return value; // TODO: Implement
    }
    
    private String[] getUnitsForCategory(int category) {
        switch (category) {
            case 0: return lengthUnits;
            case 1: return new String[]{"Square Meter", "Square Kilometer", "Hectare", "Acre"};
            case 2: return new String[]{"Liter", "Milliliter", "Cubic Meter", "Gallon", "Quart"};
            case 3: return weightUnits;
            case 4: return temperatureUnits;
            case 5: return new String[]{"m/s", "km/h", "mph", "knot"};
            case 6: return new String[]{"Second", "Minute", "Hour", "Day", "Week", "Month", "Year"};
            case 7: return new String[]{"Byte", "KB", "MB", "GB", "TB", "PB"};
            case 8: return currencyConverter.getCurrencyNames();
            case 9: return new String[]{"Pascal", "Bar", "PSI", "Atm", "Torr"};
            default: return new String[]{"Unit"};
        }
    }
    
    private String getFormula(int category, double value, int from, int to) {
        if (category == 4) { // Temperature
            String fromUnit = temperatureUnits[from];
            String toUnit = temperatureUnits[to];
            
            if (from == 0 && to == 1) {
                return String.format("%.2f°C × 9/5 + 32 = %.2f°F", value, 
                    convertTemperature(value, from, to));
            } else if (from == 1 && to == 0) {
                return String.format("(%.2f°F - 32) × 5/9 = %.2f°C", value,
                    convertTemperature(value, from, to));
            }
        }
        
        return String.format("%.2f %s = %.2f %s",
            value, spinnerFrom.getSelectedItem(),
            convert(category, value, from, to), spinnerTo.getSelectedItem());
    }
}









