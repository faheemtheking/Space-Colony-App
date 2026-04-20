package com.example.spacecolonyapp.spacecolony;

import android.os.Bundle;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spacecolonyapp.R;

import java.util.ArrayList;
import java.util.List;
import android.os.Handler;
import android.os.Looper;

public class MissionControlActivity extends AppCompatActivity {
    private CrewSelectionAdapter adapter;
    private FrameLayout gameArea;
    private View shipView;
    private View enemyView;
    private ProgressBar threatBar;
    private ProgressBar crewABar;
    private ProgressBar crewBBar;
    private TextView logText;
    private TextView battleStatusText;
    private Button fireButton;
    private Button leftButton;
    private Button rightButton;
    private CrewMember crewA;
    private CrewMember crewB;
    private Threat threat;
    private int shooterIndex = 0;
    private int defenderIndex = 0;
    private boolean battleActive = false;
    private final ArrayList<Shot> playerShots = new ArrayList<>();
    private final ArrayList<Shot> enemyShots = new ArrayList<>();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private long lastEnemyShot = 0L;
    private final Runnable gameLoop = new Runnable() {
        @Override
        public void run() {
            if (!battleActive) {
                return;
            }
            updateShots();
            spawnEnemyShotIfNeeded();
            handler.postDelayed(this, 30);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mission_control);

        RecyclerView recycler = findViewById(R.id.crewRecycler);
        Button launchButton = findViewById(R.id.launchButton);
        gameArea = findViewById(R.id.gameArea);
        shipView = findViewById(R.id.shipView);
        enemyView = findViewById(R.id.enemyView);
        fireButton = findViewById(R.id.fireButton);
        leftButton = findViewById(R.id.leftButton);
        rightButton = findViewById(R.id.rightButton);
        battleStatusText = findViewById(R.id.battleStatusText);
        threatBar = findViewById(R.id.threatBar);
        crewABar = findViewById(R.id.crewABar);
        crewBBar = findViewById(R.id.crewBBar);
        logText = findViewById(R.id.logText);

        adapter = new CrewSelectionAdapter(2);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        launchButton.setOnClickListener(v -> launchMission());
        fireButton.setOnClickListener(v -> firePlayerShot());
        leftButton.setOnClickListener(v -> moveShip(-35f));
        rightButton.setOnClickListener(v -> moveShip(35f));
    }

    @Override
    protected void onResume() {
        super.onResume();
        adapter.setItems(ColonyStorage.getInstance().listByLocation(Location.MISSION_CONTROL));
        if (!battleActive) {
            logText.setText("Pick 2 crew and press Start Battle.");
            battleStatusText.setText("No active battle");
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopGameLoop();
    }

    private void launchMission() {
        List<Integer> ids = adapter.getSelectedIds();
        if (ids.size() != 2) {
            Toast.makeText(this, "Please select exactly two crew members", Toast.LENGTH_SHORT).show();
            return;
        }
        ArrayList<CrewMember> selected = new ArrayList<>();
        for (CrewMember cm : ColonyStorage.getInstance().listByLocation(Location.MISSION_CONTROL)) {
            if (ids.contains(cm.getId())) {
                selected.add(cm);
            }
        }
        if (selected.size() != 2) {
            Toast.makeText(this, "Could not load selected crew", Toast.LENGTH_SHORT).show();
            return;
        }

        crewA = selected.get(0);
        crewB = selected.get(1);
        threat = ColonyStorage.getInstance().startMissionThreat();
        shooterIndex = 0;
        defenderIndex = 0;
        battleActive = true;
        lastEnemyShot = System.currentTimeMillis();
        fireButton.setEnabled(true);
        leftButton.setEnabled(true);
        rightButton.setEnabled(true);
        battleStatusText.setText("Battle running. Move and fire!");
        clearShots();

        threatBar.setMax(threat.getMaxEnergy());
        threatBar.setProgress(threat.getEnergy());
        crewABar.setMax(crewA.getMaxEnergy());
        crewABar.setProgress(crewA.getEnergy());
        crewBBar.setMax(crewB.getMaxEnergy());
        crewBBar.setProgress(crewB.getEnergy());

        centerShip();
        logText.setText("Battle started!\nThreat: " + threat.getName() + "\n");
        startGameLoop();
    }

    private void firePlayerShot() {
        if (!battleActive || threat == null) {
            return;
        }
        CrewMember shooter = shooterIndex == 0 ? crewA : crewB;
        if (!shooter.isAlive()) {
            shooter = shooterIndex == 0 ? crewB : crewA;
            if (!shooter.isAlive()) {
                finishBattle(false);
                return;
            }
        }
        int damage = Math.max(1, shooter.act() - threat.getResilience());
        View bullet = new View(this);
        bullet.setBackgroundColor(0xFF00E5FF);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(8, 20);
        gameArea.addView(bullet, params);
        float x = shipView.getX() + (shipView.getWidth() / 2f) - 4f;
        float y = shipView.getY() - 24f;
        bullet.setX(x);
        bullet.setY(y);
        playerShots.add(new Shot(bullet, -18f, damage, shooter));
        shooterIndex = shooterIndex == 0 ? 1 : 0;
    }

    private void moveShip(float dx) {
        if (!battleActive) {
            return;
        }
        float nextX = shipView.getX() + dx;
        float minX = 0f;
        float maxX = gameArea.getWidth() - shipView.getWidth();
        if (nextX < minX) nextX = minX;
        if (nextX > maxX) nextX = maxX;
        shipView.setX(nextX);
    }

    private void updateShots() {
        for (int i = playerShots.size() - 1; i >= 0; i--) {
            Shot shot = playerShots.get(i);
            shot.view.setY(shot.view.getY() + shot.dy);
            if (isHit(shot.view, enemyView)) {
                threat.defend(shot.damage);
                shot.owner.gainExperience(1);
                logText.append(shot.owner.getName() + " hit threat for " + shot.damage + "\n");
                removeShot(playerShots, i);
                updateBars();
                if (threat.isDefeated()) {
                    finishBattle(true);
                    return;
                }
            } else if (shot.view.getY() < -30) {
                removeShot(playerShots, i);
            }
        }

        for (int i = enemyShots.size() - 1; i >= 0; i--) {
            Shot shot = enemyShots.get(i);
            shot.view.setY(shot.view.getY() + shot.dy);
            if (isHit(shot.view, shipView)) {
                CrewMember defender = defenderIndex == 0 ? crewA : crewB;
                if (!defender.isAlive()) {
                    defender = defenderIndex == 0 ? crewB : crewA;
                }
                int before = defender.getEnergy();
                defender.defend(shot.damage);
                int taken = before - defender.getEnergy();
                logText.append("Ship was hit! " + defender.getName() + " took " + taken + " damage\n");
                defenderIndex = defenderIndex == 0 ? 1 : 0;
                removeShot(enemyShots, i);
                updateBars();
                if (!crewA.isAlive() && !crewB.isAlive()) {
                    finishBattle(false);
                    return;
                }
            } else if (shot.view.getY() > gameArea.getHeight() + 30) {
                removeShot(enemyShots, i);
            }
        }
    }

    private void finishBattle(boolean victory) {
        battleActive = false;
        fireButton.setEnabled(false);
        leftButton.setEnabled(false);
        rightButton.setEnabled(false);
        stopGameLoop();
        clearShots();
        ColonyStorage.getInstance().finishMission(crewA, crewB, victory);

        if (victory) {
            logText.append("\nVictory! Threat neutralized.\n");
            battleStatusText.setText("Victory");
        } else {
            logText.append("\nDefeat. Crew lost.\n");
            battleStatusText.setText("Defeat");
        }
        updateBars();
        adapter.setItems(ColonyStorage.getInstance().listByLocation(Location.MISSION_CONTROL));
    }

    private void spawnEnemyShotIfNeeded() {
        long now = System.currentTimeMillis();
        if (now - lastEnemyShot < 650) {
            return;
        }
        lastEnemyShot = now;
        if (threat == null || threat.isDefeated()) {
            return;
        }
        View bullet = new View(this);
        bullet.setBackgroundColor(0xFFFF7043);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(8, 20);
        gameArea.addView(bullet, params);
        float x = enemyView.getX() + (enemyView.getWidth() / 2f) - 4f;
        float y = enemyView.getY() + enemyView.getHeight() + 6f;
        bullet.setX(x);
        bullet.setY(y);
        int damage = Math.max(1, threat.attack());
        enemyShots.add(new Shot(bullet, 12f, damage, null));
    }

    private boolean isHit(View a, View b) {
        return a.getX() < b.getX() + b.getWidth()
                && a.getX() + a.getWidth() > b.getX()
                && a.getY() < b.getY() + b.getHeight()
                && a.getY() + a.getHeight() > b.getY();
    }

    private void removeShot(ArrayList<Shot> list, int index) {
        Shot shot = list.remove(index);
        gameArea.removeView(shot.view);
    }

    private void clearShots() {
        for (Shot shot : playerShots) {
            gameArea.removeView(shot.view);
        }
        for (Shot shot : enemyShots) {
            gameArea.removeView(shot.view);
        }
        playerShots.clear();
        enemyShots.clear();
    }

    private void centerShip() {
        shipView.post(() -> {
            float x = (gameArea.getWidth() / 2f) - (shipView.getWidth() / 2f);
            shipView.setX(x);
        });
    }

    private void startGameLoop() {
        stopGameLoop();
        handler.post(gameLoop);
    }

    private void stopGameLoop() {
        handler.removeCallbacks(gameLoop);
    }

    private void updateBars() {
        if (threat != null) {
            threatBar.setMax(threat.getMaxEnergy());
            threatBar.setProgress(threat.getEnergy());
        }
        if (crewA != null) {
            crewABar.setMax(crewA.getMaxEnergy());
            crewABar.setProgress(crewA.getEnergy());
        }
        if (crewB != null) {
            crewBBar.setMax(crewB.getMaxEnergy());
            crewBBar.setProgress(crewB.getEnergy());
        }
    }

    private static class Shot {
        View view;
        float dy;
        int damage;
        CrewMember owner;

        Shot(View view, float dy, int damage, CrewMember owner) {
            this.view = view;
            this.dy = dy;
            this.damage = damage;
            this.owner = owner;
        }
    }
}
