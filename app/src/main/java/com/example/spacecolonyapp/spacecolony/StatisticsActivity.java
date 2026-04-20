package com.example.spacecolonyapp.spacecolony;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.spacecolonyapp.R;

public class StatisticsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);
        TextView stats = findViewById(R.id.statisticsText);
        stats.setText(ColonyStorage.getInstance().getStatisticsText());
    }

    @Override
    protected void onResume() {
        super.onResume();
        TextView stats = findViewById(R.id.statisticsText);
        stats.setText(ColonyStorage.getInstance().getStatisticsText());
    }
}
