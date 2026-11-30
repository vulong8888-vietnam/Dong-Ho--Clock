package vn.dongho.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Đặt một báo thức hệ thống cho mốc gần nhất trong danh sách báo thức, báo lại và hẹn giờ.
 * Dùng setAlarmClock nên kêu đúng giờ kể cả khi máy ở chế độ tiết kiệm pin và không cần quyền báo thức chính xác.
 */
final class AlarmScheduler {
    static final String ACTION_FIRE = "vn.dongho.app.ALARM_FIRE";
    private static final int REQ_FIRE = 1001;
    private static final int REQ_SHOW = 1002;

    private AlarmScheduler() {
    }

    static final class Next {
        long at;
        String kind = "alarm"; // "alarm", "snooze" hoặc "timer"
        String time = "";
        String label = "";
        String[] ids = new String[0];
    }

    static Next findNext(Context ctx, long now) {
        AlarmStore st = new AlarmStore(ctx);
        Next best = null;

        try {
            String json = st.getAlarms();
            if (json != null && !json.isEmpty()) {
                JSONArray arr = new JSONArray(json);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.optJSONObject(i);
                    if (o == null || !o.optBoolean("on", false)) continue;
                    String time = o.optString("time", "");
                    int[] hm = AlarmMath.parseTime(time);
                    if (hm == null) continue;
                    JSONArray d = o.optJSONArray("days");
                    int[] days = new int[d == null ? 0 : d.length()];
                    for (int j = 0; j < days.length; j++) days[j] = d.optInt(j, -1);
                    long at = AlarmMath.nextTime(hm[0], hm[1], days, now, TimeZone.getDefault());
                    if (at < 0) continue;
                    String label = o.optString("label", "").trim();
                    String id = o.optString("id", "");

                    if (best == null || at < best.at) {
                        best = new Next();
                        best.at = at;
                        best.kind = "alarm";
                        best.time = time;
                        best.label = label;
                        best.ids = new String[]{id};
                    } else if (at == best.at && "alarm".equals(best.kind)) {
                        // Hai báo thức cùng giờ thì kêu chung một lần.
                        String[] ids = new String[best.ids.length + 1];
                        System.arraycopy(best.ids, 0, ids, 0, best.ids.length);
                        ids[best.ids.length] = id;
                        best.ids = ids;
                        if (!label.isEmpty()) {
                            best.label = best.label.isEmpty() ? label : best.label + " · " + label;
                        }
                    }
                }
            }
        } catch (JSONException ignored) {
        }

        long snoozeAt = st.getSnoozeAt();
        if (snoozeAt > now && (best == null || snoozeAt < best.at)) {
            best = new Next();
            best.at = snoozeAt;
            best.kind = "snooze";
            best.time = format(snoozeAt);
            best.label = st.getSnoozeLabel();
        }

        long timerAt = st.getTimerAt();
        if (timerAt > now && (best == null || timerAt < best.at)) {
            best = new Next();
            best.at = timerAt;
            best.kind = "timer";
            best.time = format(timerAt);
            best.label = "";
        }
        return best;
    }

    static String format(long at) {
        return new SimpleDateFormat("HH:mm", Locale.US).format(new Date(at));
    }

    /** Tính lại mốc gần nhất và đặt (hoặc hủy) báo thức hệ thống. */
    static void schedule(Context ctx) {
        Context app = ctx.getApplicationContext();
        AlarmManager am = (AlarmManager) app.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        Intent base = new Intent(app, AlarmReceiver.class).setAction(ACTION_FIRE);
        Next n = findNext(app, System.currentTimeMillis());

        if (n == null) {
            PendingIntent old = PendingIntent.getBroadcast(app, REQ_FIRE, base,
                    PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
            if (old != null) {
                am.cancel(old);
                old.cancel();
            }
            return;
        }

        base.putExtra("kind", n.kind)
                .putExtra("time", n.time)
                .putExtra("label", n.label)
                .putExtra("ids", n.ids)
                .putExtra("at", n.at);
        PendingIntent fire = PendingIntent.getBroadcast(app, REQ_FIRE, base,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        PendingIntent show = PendingIntent.getActivity(app, REQ_SHOW,
                new Intent(app, MainActivity.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        try {
            am.setAlarmClock(new AlarmManager.AlarmClockInfo(n.at, show), fire);
        } catch (SecurityException ignored) {
        }
    }
}
