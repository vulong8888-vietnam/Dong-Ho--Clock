package vn.dongho.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Màn hình hiện lên khi báo thức hoặc hẹn giờ kêu, kể cả lúc máy đang khóa. */
public class AlarmActivity extends Activity {
    private static final int BG = 0xFF0B1013;
    private static final int ACCENT = 0xFF3CC9BF;
    private static final int MUTED = 0xFF8E9CA6;
    private static final int SURFACE = 0xFF1E282E;

    private TextView title;
    private TextView time;
    private TextView label;
    private Button snoozeBtn;
    private String curLabel = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                    | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(BG);
        root.setPadding(dp(24), dp(48), dp(24), dp(48));

        title = text(22, MUTED, Typeface.DEFAULT);
        time = text(88, ACCENT, Typeface.create("sans-serif-medium", Typeface.NORMAL));
        label = text(26, Color.WHITE, Typeface.DEFAULT_BOLD);
        label.setPadding(0, dp(8), 0, dp(40));
        root.addView(title);
        root.addView(time);
        root.addView(label);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        snoozeBtn = button("Báo lại 5 phút", SURFACE, Color.WHITE);
        Button stopBtn = button("Tắt", ACCENT, BG);
        row.addView(snoozeBtn, rowParams());
        row.addView(stopBtn, rowParams());
        root.addView(row, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        snoozeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlarmActions.snooze(AlarmActivity.this, curLabel);
                finish();
            }
        });
        stopBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlarmActions.stop(AlarmActivity.this);
                finish();
            }
        });

        setContentView(root);
        bind(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        bind(intent);
    }

    private void bind(Intent i) {
        boolean timer = "timer".equals(i.getStringExtra("kind"));
        String t = i.getStringExtra("time");
        String l = i.getStringExtra("label");
        curLabel = l == null ? "" : l;
        title.setText(timer ? "Hẹn giờ" : "Báo thức");
        time.setText(t == null ? "" : t);
        label.setText(!curLabel.isEmpty() ? curLabel : (timer ? "Đã hết giờ" : "Đến giờ rồi"));
        snoozeBtn.setVisibility(timer ? View.GONE : View.VISIBLE);
    }

    private TextView text(int sp, int color, Typeface face) {
        TextView tv = new TextView(this);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(color);
        tv.setTypeface(face);
        tv.setGravity(Gravity.CENTER);
        return tv;
    }

    private Button button(String text, int bg, int fg) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        b.setTextColor(fg);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable g = new GradientDrawable();
        g.setColor(bg);
        g.setCornerRadius(dp(14));
        b.setBackground(g);
        b.setMinHeight(dp(60));
        return b;
    }

    private LinearLayout.LayoutParams rowParams() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        p.setMargins(dp(6), 0, dp(6), 0);
        return p;
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }
}
