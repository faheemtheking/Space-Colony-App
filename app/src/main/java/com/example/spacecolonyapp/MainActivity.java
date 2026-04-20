package com.example.spacecolonyapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.spacecolonyapp.spacecolony.ColonyStorage;
import com.example.spacecolonyapp.spacecolony.Location;
import com.example.spacecolonyapp.spacecolony.MissionControlActivity;
import com.example.spacecolonyapp.spacecolony.QuartersActivity;
import com.example.spacecolonyapp.spacecolony.RecruitActivity;
import com.example.spacecolonyapp.spacecolony.SimulatorActivity;
import com.example.spacecolonyapp.spacecolony.StatisticsActivity;

public class MainActivity extends AppCompatActivity {
    private TextView summaryText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        summaryText = findViewById(R.id.summaryText);
        Button recruitButton = findViewById(R.id.recruitButton);
        Button quartersButton = findViewById(R.id.quartersButton);
        Button simulatorButton = findViewById(R.id.simulatorButton);
        Button missionButton = findViewById(R.id.missionButton);
        Button statisticsButton = findViewById(R.id.statisticsButton);

        recruitButton.setOnClickListener(v -> startActivity(new Intent(this, RecruitActivity.class)));
        quartersButton.setOnClickListener(v -> startActivity(new Intent(this, QuartersActivity.class)));
        simulatorButton.setOnClickListener(v -> startActivity(new Intent(this, SimulatorActivity.class)));
        missionButton.setOnClickListener(v -> startActivity(new Intent(this, MissionControlActivity.class)));
        statisticsButton.setOnClickListener(v -> startActivity(new Intent(this, StatisticsActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        ColonyStorage storage = ColonyStorage.getInstance();
        String summary = "Quarters: " + storage.getCount(Location.QUARTERS) +
                "\nSimulator: " + storage.getCount(Location.SIMULATOR) +
                "\nMission Control: " + storage.getCount(Location.MISSION_CONTROL) +
                "\nTotal Active Crew: " + storage.getCrewMap().size();
        summaryText.setText(summary);
    }
}