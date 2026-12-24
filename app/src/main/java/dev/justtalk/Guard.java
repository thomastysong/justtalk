package dev.justtalk;

import java.util.Locale;

/** Pure policy so critical insertion behavior can be tested without an emulator. */
public final class Guard {
    private Guard() {}
    public static boolean restricted(String id) {
        if (id == null || id.isBlank()) return true;
        String p = id.toLowerCase(Locale.ROOT);
        return p.matches(".*(bank|wallet|payment|paypal|paytm|venmo|zelle|cashapp|bhim|gpay|bitwarden|passwor[d]|lastpass|dashlane|keepass|authenticator|keychain|1pass|finance|chase|wellsfargo|capitalone|robinhood|coinbase|square\\.cash|paisa|keyguard).*")
            || p.startsWith("com.android.systemui") || p.equals("dev.justtalk");
    }

    public static boolean eligible(String app, boolean optedIn, boolean ordinaryText,
                                   boolean noPersonalization, boolean locked) {
        return optedIn && !restricted(app) && ordinaryText && !noPersonalization && !locked;
    }

    private long generation;
    private long ticket = -1;
    private boolean spent = true;
    private String owner;
    public void focusChanged() { generation++; }
    public void begin(String app) { owner = app; ticket = generation; spent = false; }
    public void cancel() { spent = true; }

    /** Exactly one attempt, only against the input that owned this session. */
    public boolean take(String currentApp, boolean stillSafe, boolean hasConnection) {
        boolean ok = !spent && stillSafe && hasConnection && owner != null &&
                owner.equals(currentApp) && ticket == generation;
        spent = true;
        return ok;
    }
}
