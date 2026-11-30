package vn.dongho.app;

import android.content.Context;

/** Hai thao tác khi báo thức đang kêu: tắt và báo lại. */
final class AlarmActions {
    static final long SNOOZE_MS = 5 * 60 * 1000L;

    private AlarmActions() {
    }

    static void stop(Context ctx) {
        AlarmNotifier.cancel(ctx);
    }

    static void snooze(Context ctx, String label) {
        AlarmNotifier.cancel(ctx);
        new AlarmStore(ctx).setSnooze(System.currentTimeMillis() + SNOOZE_MS, label == null ? "" : label);
        AlarmScheduler.schedule(ctx);
    }
}
