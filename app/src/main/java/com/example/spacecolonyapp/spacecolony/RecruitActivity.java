package com.example.spacecolonyapp.spacecolony;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.spacecolonyapp.R;

import java.util.ArrayList;
import java.util.List;

public class RecruitActivity extends AppCompatActivity {
    private final List<Specialization> specs = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recruit);

        EditText nameInput = findViewById(R.id.nameInput);
        Spinner spinner = findViewById(R.id.specSpinner);
        TextView info = findViewById(R.id.specInfoText);
        Button create = findViewById(R.id.createButton);

        for (Specialization s : Specialization.values()) {
            specs.add(s);
        }

        List<String> names = new ArrayList<>();
        for (Specialization s : specs) {
            names.add(s.label);
        }
        spinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names));

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                Specialization s = specs.get(position);
                info.setText("Skill " + s.skill + ", Resilience " + s.resilience + ", Max Energy " + s.maxEnergy);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Nothing needed here
            }
        });
        info.setText("Skill 5, Resilience 4, Max Energy 20");

        create.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(this, "Please enter a name", Toast.LENGTH_SHORT).show();
                return;
            }
            Specialization s = specs.get(spinner.getSelectedItemPosition());
            ColonyStorage.getInstance().recruit(name, s);
            Toast.makeText(this, "Crew member created", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
