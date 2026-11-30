package vn.dongho.app;

import java.util.Calendar;
import java.util.TimeZone;

/** Tính giờ báo thức kế tiếp. Không phụ thuộc Android nên kiểm tra được bằng Java thường. */
final class AlarmMath {
    private AlarmMath() {
    }

    /**
     * @param days các ngày lặp lại theo kiểu của trang web: 0 = Chủ nhật ... 6 = Thứ bảy.
     *             Mảng rỗng nghĩa là chỉ kêu một lần.
     * @return thời điểm kế tiếp (mili giây), hoặc -1 nếu không có trong 8 ngày tới
     */
    static long nextTime(int hour, int minute, int[] days, long now, TimeZone tz) {
        for (int i = 0; i < 8; i++) {
            Calendar c = Calendar.getInstance(tz);
            c.setTimeInMillis(now);
            c.add(Calendar.DAY_OF_YEAR, i);
            c.set(Calendar.HOUR_OF_DAY, hour);
            c.set(Calendar.MINUTE, minute);
            c.set(Calendar.SECOND, 0);
            c.set(Calendar.MILLISECOND, 0);
            long at = c.getTimeInMillis();
            if (at <= now + 1000) continue;
            if (days == null || days.length == 0) return at;
            int dow = c.get(Calendar.DAY_OF_WEEK) - 1;
            for (int d : days) {
                if (d == dow) return at;
            }
        }
        return -1;
    }

    /** Đọc "HH:mm". Trả về null nếu sai định dạng. */
    static int[] parseTime(String t) {
        if (t == null) return null;
        int k = t.indexOf(':');
        if (k < 1) return null;
        try {
            int h = Integer.parseInt(t.substring(0, k).trim());
            int m = Integer.parseInt(t.substring(k + 1).trim());
            if (h < 0 || h > 23 || m < 0 || m > 59) return null;
            return new int[]{h, m};
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
