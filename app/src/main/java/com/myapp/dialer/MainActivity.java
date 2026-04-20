package com.myapp.dialer;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    private TextView tvPhoneNumber;
    private static final int REQUEST_CALL_PERMISSION = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvPhoneNumber = findViewById(R.id.tvPhoneNumber);
        ImageButton btnCall = findViewById(R.id.btnCall);
        ImageButton btnBackspace = findViewById(R.id.btnBackspace);

        // Backspace functionality
        btnBackspace.setOnClickListener(v -> {
            String currentText = tvPhoneNumber.getText().toString();
            if (currentText.length() > 0) {
                tvPhoneNumber.setText(currentText.substring(0, currentText.length() - 1));
            }
        });

        // Long press backspace to clear all
        btnBackspace.setOnLongClickListener(v -> {
            tvPhoneNumber.setText("");
            return true;
        });

        // Call button functionality
        btnCall.setOnClickListener(v -> makeCall());
    }

    // Har number button click hone par ye method chalega (XML mein onDigitClick defined hai)
    public void onDigitClick(View view) {
        Button b = (Button) view;
        tvPhoneNumber.append(b.getText().toString());
    }

    private void makeCall() {
        String number = tvPhoneNumber.getText().toString().trim();

        if (number.isEmpty()) {
            Toast.makeText(this, "Please enter a number", Toast.LENGTH_SHORT).show();
            return;
        }

        // Permission check karna
        if (ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            // Agar permission nahi hai, toh request karo (Ye bas pehli baar hoga)
            ActivityCompat.requestPermissions(MainActivity.this, new String[]{Manifest.permission.CALL_PHONE}, REQUEST_CALL_PERMISSION);
        } else {
            // Permission already granted hai, direct call lagao
            executeCall(number);
        }
    }

    private void executeCall(String number) {
        // ACTION_CALL direct call karta hai. ACTION_DIAL system dialer kholta hai.
        Intent callIntent = new Intent(Intent.ACTION_CALL);
        callIntent.setData(Uri.parse("tel:" + number));
        startActivity(callIntent);
    }

    // Jab user Allow ya Deny pe click karta hai, toh ye method trigger hota hai
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CALL_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // User ne permission de di, ab turant call laga do
                makeCall();
            } else {
                Toast.makeText(this, "Permission DENIED! Cannot make a call.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
