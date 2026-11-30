package vn.dongho.app;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.SystemClock;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.appopen.AppOpenAd;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.UserMessagingPlatform;

import java.time.LocalDate;

/**
 * Quảng cáo toàn màn hình khi mở app, tối đa một lần mỗi ngày (theo ngày trên đồng hồ của điện thoại).
 *
 * Nguyên tắc: quảng cáo không bao giờ được làm chậm hay chặn app. Nếu quảng cáo chưa tải xong sau
 * {@link #MAX_WAIT_MS} thì bỏ qua và thử lại ở lần mở app sau. Ngày chỉ được tính là "đã xem"
 * khi quảng cáo thật sự hiện lên.
 */
final class DailyAd {
    private static final String PREFS = "dongho_ads";
    private static final String KEY_DAY = "lastShownDay";
    private static final String KEY_SEEN = "seenBefore";
    private static final long MAX_WAIT_MS = 6000;

    private final Activity act;
    private final SharedPreferences prefs;
    private ConsentInformation consent;
    private long requestedAt;
    private boolean requested;
    private boolean cancelled;
    private boolean resumed;

    DailyAd(Activity activity) {
        act = activity;
        prefs = activity.getSharedPreferences(PREFS, Activity.MODE_PRIVATE);
    }

    private static String today() {
        return LocalDate.now().toString();
    }

    private boolean shownToday() {
        return today().equals(prefs.getString(KEY_DAY, ""));
    }

    /** Gọi một lần khi mở app (không gọi khi xoay màn hình hay quay lại từ nền). */
    void start() {
        // Lần mở app đầu tiên: để người dùng làm quen và cấp quyền thông báo, chưa hiện quảng cáo.
        if (!prefs.getBoolean(KEY_SEEN, false)) {
            prefs.edit().putBoolean(KEY_SEEN, true).apply();
            return;
        }
        if (shownToday()) return;

        // Xin ý kiến người dùng ở các khu vực yêu cầu (ví dụ châu Âu) trước khi tải quảng cáo.
        consent = UserMessagingPlatform.getConsentInformation(act);
        ConsentRequestParameters params = new ConsentRequestParameters.Builder().build();
        consent.requestConsentInfoUpdate(
                act,
                params,
                () -> UserMessagingPlatform.loadAndShowConsentFormIfRequired(
                        act, formError -> requestAdIfAllowed()),
                requestConsentError -> requestAdIfAllowed());
    }

    void onResume() {
        resumed = true;
    }

    void onPause() {
        resumed = false;
    }

    void cancel() {
        cancelled = true;
    }

    private void requestAdIfAllowed() {
        if (cancelled || requested || consent == null || !consent.canRequestAds()) return;
        requested = true;
        requestedAt = SystemClock.elapsedRealtime();
        // Khởi tạo SDK ở luồng nền để không làm đơ màn hình.
        new Thread(() -> MobileAds.initialize(act, status -> act.runOnUiThread(this::load))).start();
    }

    private void load() {
        if (cancelled || act.isFinishing() || act.isDestroyed()) return;
        AppOpenAd.load(
                act,
                act.getString(R.string.admob_app_open_unit_id),
                new AdRequest.Builder().build(),
                new AppOpenAd.AppOpenAdLoadCallback() {
                    @Override
                    public void onAdLoaded(AppOpenAd ad) {
                        if (cancelled || !resumed || act.isFinishing() || act.isDestroyed()) return;
                        if (shownToday()) return;
                        if (SystemClock.elapsedRealtime() - requestedAt > MAX_WAIT_MS) return;
                        ad.setFullScreenContentCallback(new FullScreenContentCallback() {
                            @Override
                            public void onAdShowedFullScreenContent() {
                                prefs.edit().putString(KEY_DAY, today()).apply();
                            }
                        });
                        ad.show(act);
                    }

                    @Override
                    public void onAdFailedToLoad(LoadAdError error) {
                        // Không có quảng cáo phù hợp: bỏ qua, lần mở app sau sẽ thử lại.
                    }
                });
    }
}
