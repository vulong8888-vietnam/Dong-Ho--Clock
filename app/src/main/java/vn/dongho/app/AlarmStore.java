package vn.dongho.app;

import android.content.Context;
import android.content.SharedPreferences;

/** Lưu danh sách báo thức, báo lại và hẹn giờ để vẫn còn sau khi tắt app hoặc khởi động lại máy. */
final class AlarmStore {
    private final SharedPreferences p;

    AlarmStore(Context c) {
        p = c.getApplicationContext().getSharedPreferences("dongho_alarms", Context.MODE_PRIVATE);
    }

    /** Chuỗi JSON của danh sách báo thức, hoặc rỗng nếu chưa có. */
    String getAlarms() {
        return p.getString("alarms", "");
    }

    void setAlarms(String json) {
        p.edit().putString("alarms", json).commit();
    }

    long getTimerAt() {
        return p.getLong("timerAt", 0);
    }

    void setTimerAt(long at) {
        p.edit().putLong("timerAt", at).commit();
    }

    long getSnoozeAt() {
        return p.getLong("snoozeAt", 0);
    }

    String getSnoozeLabel() {
        return p.getString("snoozeLabel", "");
    }

    void setSnooze(long at, String label) {
        p.edit().putLong("snoozeAt", at).putString("snoozeLabel", label).commit();
    }

    void clearSnooze() {
        p.edit().remove("snoozeAt").remove("snoozeLabel").commit();
    }
}
