package vn.dongho.app;

import android.app.Activity;
import android.app.NotificationManager;
import android.webkit.JavascriptInterface;

import org.json.JSONArray;
import org.json.JSONException;

/** Cầu nối cho trang web: trang gọi window.AndroidAlarm.* để đặt báo thức và hẹn giờ của hệ thống. */
final class AlarmBridge {
    private final Activity act;
    private final AlarmStore store;

    AlarmBridge(Activity activity) {
        act = activity;
        store = new AlarmStore(activity);
    }

    /** Danh sách báo thức đã lưu (JSON), hoặc rỗng nếu chưa có. */
    @JavascriptInterface
    public String getAlarms() {
        return store.getAlarms();
    }

    @JavascriptInterface
    public void setAlarms(String json) {
        try {
            new JSONArray(json);
        } catch (JSONException | NullPointerException e) {
            return;
        }
        store.setAlarms(json);
        AlarmScheduler.schedule(act);
        askNotificationsOnUiThread();
    }

    /** Đặt giờ kết thúc hẹn giờ (mili giây kể từ 1/1/1970). Truyền 0 để hủy. */
    @JavascriptInterface
    public void setTimer(String endAtMillis) {
        long at;
        try {
            at = Long.parseLong(endAtMillis);
        } catch (NumberFormatException e) {
            at = 0;
        }
        store.setTimerAt(at);
        AlarmScheduler.schedule(act);
        if (at > 0) askNotificationsOnUiThread();
    }

    /** Thông báo đang được bật hay không. Nếu tắt thì báo thức sẽ không kêu. */
    @JavascriptInterface
    public boolean canNotify() {
        NotificationManager nm = act.getSystemService(NotificationManager.class);
        return nm == null || nm.areNotificationsEnabled();
    }

    private void askNotificationsOnUiThread() {
        act.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                MainActivity.askNotifications(act);
            }
        });
    }
}
