package com.example.spacecolonyapp.spacecolony;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spacecolonyapp.R;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CrewSelectionAdapter extends RecyclerView.Adapter<CrewSelectionAdapter.CrewViewHolder> {
    private final List<CrewMember> items = new ArrayList<>();
    private final Set<Integer> selectedIds = new HashSet<>();
    private final int maxSelections;

    public CrewSelectionAdapter(int maxSelections) {
        this.maxSelections = maxSelections;
    }

    public void setItems(List<CrewMember> members) {
        items.clear();
        items.addAll(members);
        selectedIds.retainAll(getAllIds());
        notifyDataSetChanged();
    }

    public List<Integer> getSelectedIds() {
        return new ArrayList<>(selectedIds);
    }

    @NonNull
    @Override
    public CrewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_crew, parent, false);
        return new CrewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CrewViewHolder holder, int position) {
        CrewMember member = items.get(position);
        holder.name.setText(member.getName());
        holder.details.setText(member.getSummary());
        holder.icon.setText(member.getSpecialization().label.substring(0, 1));
        holder.icon.setBackgroundColor(member.getSpecialization().color);
        holder.icon.setTextColor(Color.WHITE);

        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(selectedIds.contains(member.getId()));
        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if (selectedIds.size() >= maxSelections) {
                    buttonView.setChecked(false);
                    return;
                }
                selectedIds.add(member.getId());
            } else {
                selectedIds.remove(member.getId());
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private Set<Integer> getAllIds() {
        Set<Integer> ids = new HashSet<>();
        for (CrewMember member : items) {
            ids.add(member.getId());
        }
        return ids;
    }

    static class CrewViewHolder extends RecyclerView.ViewHolder {
        TextView icon;
        TextView name;
        TextView details;
        CheckBox checkBox;

        CrewViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.iconText);
            name = itemView.findViewById(R.id.nameText);
            details = itemView.findViewById(R.id.detailsText);
            checkBox = itemView.findViewById(R.id.selectBox);
        }
    }
}
