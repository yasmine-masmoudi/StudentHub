package com.example.studenthub;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        TextView message = new TextView(this);
        message.setText("REGISTER PAGE - SUCCESS!");
        message.setTextSize(25);
        message.setPadding(30, 100, 30, 30);

        setContentView(message);
    }
}