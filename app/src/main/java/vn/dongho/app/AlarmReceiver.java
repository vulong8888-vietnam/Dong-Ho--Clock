package vn.dongho.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Nhận lệnh từ báo thức hệ thống (đến giờ) và từ các nút trên thông báo (tắt, báo lại). */
public class AlarmReceiver extends BroadcastReceiver {
    static final String ACTION_STOP = "vn.dongho.app.ALARM_STOP";
    static final String ACTION_SNOOZE = "vn.dongho.app.ALARM_SNOOZE";

    @Override
    public void onReceive(Context ctx, Intent in) {
        String action = in.getAction();
        if (AlarmScheduler.ACTION_FIRE.equals(action)) {
            fire(ctx, in);
        } else if (ACTION_STOP.equals(action)) {
            AlarmActions.stop(ctx);
        } else if (ACTION_SNOOZE.equals(action)) {
            AlarmActions.snooze(ctx, in.getStringExtra("label"));
        }
    }

    private void fire(Context ctx, Intent in) {
        String kind = in.getStringExtra("kind");
        String time = in.getStringExtra("time");
        String label = in.getStringExtra("label");
        String[] ids = in.getStringArrayExtra("ids");
        AlarmStore st = new AlarmStore(ctx);

        if ("snooze".equals(kind)) {
            st.clearSnooze();
        } else if ("timer".equals(kind)) {
            st.setTimerAt(0);
        } else {
            turnOffOneShots(st, ids);
        }

        AlarmNotifier.show(ctx, kind, time == null ? "" : time, label);
        // Đặt tiếp mốc kế tiếp (ví dụ báo thức ngày mai).
        AlarmScheduler.schedule(ctx);
    }

    /** Báo thức chỉ kêu một lần sẽ tự tắt sau khi kêu. */
    private void turnOffOneShots(AlarmStore st, String[] ids) {
        if (ids == null || ids.length == 0) return;
        try {
            String json = st.getAlarms();
            if (json == null || json.isEmpty()) return;
            JSONArray arr = new JSONArray(json);
            boolean changed = false;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                JSONArray days = o.optJSONArray("days");
                boolean oneShot = days == null || days.length() == 0;
                if (!oneShot) continue;
                String id = o.optString("id", "");
                for (String x : ids) {
                    if (x.equals(id)) {
                        o.put("on", false);
                        changed = true;
                        break;
                    }
                }
            }
            if (changed) st.setAlarms(arr.toString());
        } catch (JSONException ignored) {
        }
    }
}
