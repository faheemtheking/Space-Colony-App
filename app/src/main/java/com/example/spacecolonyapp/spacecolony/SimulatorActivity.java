package com.example.spacecolonyapp.spacecolony;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spacecolonyapp.R;

import java.util.List;

public class SimulatorActivity extends AppCompatActivity {
    private CrewSelectionAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crew_list);

        TextView title = findViewById(R.id.screenTitle);
        RecyclerView recycler = findViewById(R.id.crewRecycler);
        Button primary = findViewById(R.id.primaryButton);
        Button secondary = findViewById(R.id.secondaryButton);

        title.setText("Simulator");
        primary.setText("Train Selected (+1 XP)");
        secondary.setText("Send Selected to Quarters");

        adapter = new CrewSelectionAdapter(50);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        primary.setOnClickListener(v -> {
            List<Integer> ids = adapter.getSelectedIds();
            if (ids.isEmpty()) {
                Toast.makeText(this, "Select crew to train", Toast.LENGTH_SHORT).show();
                return;
            }
            ColonyStorage.getInstance().trainCrew(ids);
            refreshList();
        });

        secondary.setOnClickListener(v -> {
            List<Integer> ids = adapter.getSelectedIds();
            if (ids.isEmpty()) {
                Toast.makeText(this, "Select crew to send home", Toast.LENGTH_SHORT).show();
                return;
            }
            ColonyStorage.getInstance().moveCrew(ids, Location.QUARTERS);
            refreshList();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }

    private void refreshList() {
        adapter.setItems(ColonyStorage.getInstance().listByLocation(Location.SIMULATOR));
    }
}
