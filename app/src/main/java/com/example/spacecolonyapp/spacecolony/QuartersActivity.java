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

public class QuartersActivity extends AppCompatActivity {
    private CrewSelectionAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crew_list);

        TextView title = findViewById(R.id.screenTitle);
        RecyclerView recycler = findViewById(R.id.crewRecycler);
        Button primary = findViewById(R.id.primaryButton);
        Button secondary = findViewById(R.id.secondaryButton);

        title.setText("Quarters");
        primary.setText("Move Selected to Simulator");
        secondary.setText("Move Selected to Mission Control");

        adapter = new CrewSelectionAdapter(50);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        primary.setOnClickListener(v -> moveSelected(Location.SIMULATOR));
        secondary.setOnClickListener(v -> moveSelected(Location.MISSION_CONTROL));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }

    private void moveSelected(Location target) {
        List<Integer> ids = adapter.getSelectedIds();
        if (ids.isEmpty()) {
            Toast.makeText(this, "Select at least one crew member", Toast.LENGTH_SHORT).show();
            return;
        }
        ColonyStorage.getInstance().moveCrew(ids, target);
        refreshList();
    }

    private void refreshList() {
        adapter.setItems(ColonyStorage.getInstance().listByLocation(Location.QUARTERS));
    }
}
