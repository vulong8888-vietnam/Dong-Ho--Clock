package vn.dongho.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Đặt lại báo thức sau khi khởi động máy, đổi giờ, đổi múi giờ hoặc cập nhật app. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context ctx, Intent in) {
        AlarmScheduler.schedule(ctx);
    }
}
