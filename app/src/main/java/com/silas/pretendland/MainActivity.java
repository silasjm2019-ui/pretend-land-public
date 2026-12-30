package com.silas.pretendland;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MainActivity extends Activity {
    private static final int COLS = 8;
    private static final int ROWS = 6;
    private int playerX = 1, playerY = 4;
    private int stars = 0, coins = 0, best = 0;
    private String place = "Pretend Land";
    private int skyColor = Color.rgb(126, 214, 255);
    private int groundColor = Color.rgb(91, 203, 119);
    private final List<int[]> starCells = new ArrayList<>();
    private final List<int[]> coinCells = new ArrayList<>();
    private final Random random = new Random();
    private LandView land;
    private TextView scoreView, messageView;
    private SharedPreferences prefs;

    static class LandView extends View {
        MainActivity game;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        LandView(Context c, MainActivity g) { super(c); game = g; }
        @Override protected void onDraw(Canvas cv) {
            super.onDraw(cv);
            float w = getWidth(), h = getHeight();
            float cellW = w / COLS, cellH = h / ROWS;
            p.setColor(game.skyColor);
            cv.drawRect(0, 0, w, h, p);
            p.setColor(game.groundColor);
            cv.drawRect(0, h * 0.72f, w, h, p);
            // sun / moon smile
            p.setColor(Color.rgb(255, 217, 61));
            cv.drawCircle(w * 0.88f, h * 0.14f, Math.min(w, h) * 0.07f, p);
            // place scenery
            if (game.place.contains("New York")) {
                p.setColor(Color.rgb(90, 90, 160));
                cv.drawRect(w * 0.42f, h * 0.05f, w * 0.58f, h * 0.72f, p);
                p.setColor(Color.WHITE);
                p.setTextSize(28f);
                p.setTextAlign(Paint.Align.CENTER);
                cv.drawText("607", w * 0.5f, h * 0.18f, p);
            } else if (game.place.contains("Antarctica")) {
                p.setColor(Color.WHITE);
                cv.drawOval(new RectF(w*0.08f, h*0.55f, w*0.35f, h*0.78f), p);
                cv.drawOval(new RectF(w*0.62f, h*0.50f, w*0.92f, h*0.78f), p);
            } else if (game.place.contains("Happy")) {
                p.setColor(Color.WHITE);
                cv.drawRoundRect(new RectF(w*0.30f, h*0.08f, w*0.70f, h*0.55f), 36f, 36f, p);
                p.setColor(Color.rgb(40, 40, 90));
                cv.drawCircle(w*0.43f, h*0.28f, 12f, p);
                cv.drawCircle(w*0.57f, h*0.28f, 12f, p);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(8f);
                cv.drawArc(new RectF(w*0.42f, h*0.28f, w*0.58f, h*0.48f), 20, 140, false, p);
                p.setStyle(Paint.Style.FILL);
            }
            // stars
            p.setColor(Color.rgb(255, 190, 0));
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(Math.min(cellW, cellH) * 0.8f);
            for (int[] s : game.starCells) {
                cv.drawText("★", (s[0] + 0.5f) * cellW, (s[1] + 0.78f) * cellH, p);
            }
            // coins
            for (int[] c : game.coinCells) {
                float cx = (c[0] + 0.5f) * cellW, cy = (c[1] + 0.5f) * cellH;
                p.setColor(Color.rgb(255, 217, 61));
                cv.drawCircle(cx, cy, Math.min(cellW, cellH) * 0.30f, p);
                p.setColor(Color.rgb(180, 130, 0));
                p.setTextSize(Math.min(cellW, cellH) * 0.42f);
                cv.drawText("¢", cx, cy + Math.min(cellW, cellH) * 0.15f, p);
            }
            // player: happy round hero
            float px = (game.playerX + 0.5f) * cellW, py = (game.playerY + 0.5f) * cellH;
            float r = Math.min(cellW, cellH) * 0.38f;
            p.setColor(Color.rgb(255, 107, 157));
            cv.drawCircle(px, py, r, p);
            p.setColor(Color.WHITE);
            cv.drawCircle(px - r*0.35f, py - r*0.15f, r*0.18f, p);
            cv.drawCircle(px + r*0.35f, py - r*0.15f, r*0.18f, p);
            p.setColor(Color.rgb(40, 40, 90));
            cv.drawCircle(px - r*0.35f, py - r*0.15f, r*0.09f, p);
            cv.drawCircle(px + r*0.35f, py - r*0.15f, r*0.09f, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(5f);
            cv.drawArc(new RectF(px - r*0.4f, py - r*0.1f, px + r*0.4f, py + r*0.55f), 20, 140, false, p);
            p.setStyle(Paint.Style.FILL);
        }
    }

    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("pretendland", MODE_PRIVATE);
        best = prefs.getInt("best", 0);
        scatter();

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.rgb(255, 248, 220));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(18), dp(16), dp(18));
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("Pretend Land");
        title.setTextColor(Color.rgb(40, 40, 110));
        title.setTextSize(32);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("It is all pretend — your real tablet is safe!");
        sub.setTextColor(Color.rgb(90, 90, 140));
        sub.setTextSize(16);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, dp(2), 0, dp(8));
        root.addView(sub);

        Button home = makeButton("🏠 HOME — rescue button", Color.rgb(255, 107, 107));
        home.setOnClickListener(v -> goPlace("Pretend Land",
            Color.rgb(126, 214, 255), Color.rgb(91, 203, 119),
            "You are home safe in Pretend Land!"));
        root.addView(home);

        land = new LandView(this, this);
        land.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(320)));
        root.addView(land);

        scoreView = new TextView(this);
        scoreView.setTextColor(Color.rgb(40, 40, 110));
        scoreView.setTextSize(19);
        scoreView.setGravity(Gravity.CENTER);
        scoreView.setPadding(0, dp(8), 0, dp(2));
        root.addView(scoreView);

        messageView = new TextView(this);
        messageView.setTextColor(Color.rgb(70, 70, 120));
        messageView.setTextSize(17);
        messageView.setGravity(Gravity.CENTER);
        messageView.setPadding(dp(8), dp(2), dp(8), dp(8));
        root.addView(messageView);

        // movement pad
        root.addView(moveRow(null, "⬆ Up", 0, -1, null, 0, 0));
        root.addView(moveRow("⬅ Left", null, -1, 0, "➡ Right", 1, 0));
        root.addView(moveRow(null, "⬇ Down", 0, 1, null, 0, 0));

        TextView placesLabel = new TextView(this);
        placesLabel.setText("Visit a pretend place:");
        placesLabel.setTextColor(Color.rgb(40, 40, 110));
        placesLabel.setTextSize(18);
        placesLabel.setPadding(0, dp(14), 0, dp(4));
        root.addView(placesLabel);

        Button ny = makeButton("🏙 New York house — 607 floors!", Color.rgb(90, 90, 200));
        ny.setOnClickListener(v -> goPlace("New York house",
            Color.rgb(170, 200, 255), Color.rgb(150, 150, 190),
            "607 floors! Rooms on floor 3, helpers on floor 5, games at the top!"));
        root.addView(ny);

        Button ant = makeButton("🐧 Antarctica — chilly pretend snow", Color.rgb(80, 170, 220));
        ant.setOnClickListener(v -> goPlace("Antarctica",
            Color.rgb(200, 235, 255), Color.WHITE,
            "Brrr! Pretend snow. Nothing real is cold here."));
        root.addView(ant);

        Button happy = makeButton("😊 Happy Screen — sorry, rebooting!", Color.rgb(255, 170, 60));
        happy.setOnClickListener(v -> goPlace("Happy Screen",
            Color.rgb(255, 240, 200), Color.rgb(255, 205, 140),
            "The Happy Screen says sorry and reboots — pretend only!"));
        root.addView(happy);

        Button trophy = makeButton("🏆 Trophy Race — you win!", Color.rgb(240, 180, 0));
        trophy.setOnClickListener(v -> {
            coins += 10;
            messageView.setText("You won the pretend race! +10 coins. Trophy for you!");
            saveBest();
            updateScore();
            land.invalidate();
        });
        root.addView(trophy);

        Button again = makeButton("⭐ More stars and coins", Color.rgb(91, 180, 119));
        again.setOnClickListener(v -> {
            scatter();
            messageView.setText("New stars and coins scattered in " + place + "!");
            land.invalidate();
        });
        root.addView(again);

        messageView.setText("Use the arrow buttons to explore and collect stars!");
        updateScore();
        setContentView(scroll);
    }

    private LinearLayout moveRow(String leftText, String midText, int dx, int dy,
                                 String rightText, int rdx, int rdy) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        if (leftText != null) row.addView(moveButton(leftText, dx, dy));
        else row.addView(spacer());
        if (midText != null) row.addView(moveButton(midText, dx, dy));
        else if (leftText == null) row.addView(spacer());
        else row.addView(spacer());
        if (rightText != null) row.addView(moveButton(rightText, rdx, rdy));
        else row.addView(spacer());
        return row;
    }

    private View spacer() {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(0, dp(52), 1f));
        return v;
    }

    private Button moveButton(String text, final int dx, final int dy) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setTextSize(17);
        b.setBackgroundColor(Color.rgb(70, 140, 240));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(52), 1f);
        lp.setMargins(dp(4), dp(4), dp(4), dp(4));
        b.setLayoutParams(lp);
        b.setOnClickListener(v -> move(dx, dy));
        return b;
    }

    private Button makeButton(String text, int bg) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setTextSize(17);
        b.setBackgroundColor(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(5), 0, dp(5));
        b.setLayoutParams(lp);
        b.setPadding(dp(12), dp(12), dp(12), dp(12));
        return b;
    }

    private void scatter() {
        starCells.clear();
        coinCells.clear();
        for (int i = 0; i < 5; i++) starCells.add(new int[]{random.nextInt(COLS), random.nextInt(ROWS)});
        for (int i = 0; i < 5; i++) coinCells.add(new int[]{random.nextInt(COLS), random.nextInt(ROWS)});
    }

    private void goPlace(String name, int sky, int ground, String msg) {
        place = name;
        skyColor = sky;
        groundColor = ground;
        playerX = 1;
        playerY = 4;
        scatter();
        messageView.setText(msg);
        updateScore();
        land.invalidate();
    }

    private void move(int dx, int dy) {
        playerX = Math.max(0, Math.min(COLS - 1, playerX + dx));
        playerY = Math.max(0, Math.min(ROWS - 1, playerY + dy));
        for (int i = starCells.size() - 1; i >= 0; i--) {
            int[] s = starCells.get(i);
            if (s[0] == playerX && s[1] == playerY) {
                starCells.remove(i);
                stars++;
                messageView.setText("You collected a star! ⭐");
            }
        }
        for (int i = coinCells.size() - 1; i >= 0; i--) {
            int[] c = coinCells.get(i);
            if (c[0] == playerX && c[1] == playerY) {
                coinCells.remove(i);
                coins++;
                messageView.setText("You collected a coin! 🪙");
            }
        }
        if (starCells.isEmpty() && coinCells.isEmpty()) {
            messageView.setText("You collected everything here! Tap More stars, or visit a place!");
        }
        saveBest();
        updateScore();
        land.invalidate();
    }

    private void saveBest() {
        int total = stars + coins;
        if (total > best) {
            best = total;
            prefs.edit().putInt("best", best).apply();
        }
    }

    private void updateScore() {
        scoreView.setText(place + "  •  ⭐ " + stars + "  🪙 " + coins + "  •  Best: " + best);
    }
}
