package dev.justtalk;

import java.util.Locale;

/** Pure policy so critical insertion behavior can be tested without an emulator. */
public final class Guard {
    public Guard() {}
    public static boolean restricted(String id) {
        if (id == null || id.isBlank()) return true;
        String p = id.toLowerCase(Locale.ROOT);
        return BLOCKED.matcher(p.replaceAll("(?:food|blood|power|river|west|east|left|right)bank","")).find()
            || p.startsWith("com.android.systemui") || p.equals("dev.justtalk");
    }
    /** Package-name words for banking, payment, investing, password and sign-in apps. Deliberately errs towards blocking. */
    private static final java.util.regex.Pattern BLOCKED = java.util.regex.Pattern.compile(
        "bank|banco|banque|wallet|payment|pay(?:\\.|$|ments?)|\\.pay|paypal|paytm|phonepe|venmo|zelle|cashapp|squareup\\.cash|square\\.cash"
        + "|bhim|\\bupi\\b|gpay|mobikwik|freecharge|razorpay|klarna|affirm|revolut|transferwise|monzo|\\bn26\\b|chime|sofi\\."
        + "|bitwarden|password|passwd|lastpass|dashlane|keepass|enpass|nordpass|roboform|keepersecurity|callpod\\.android_apps\\.keeper"
        + "|proton\\.android\\.pass|protonpass|1pass|onepassword|authenticator|authy|\\.okta\\.|duosecurity|keychain|keyguard"
        + "|finance|(?:^|\\.)chase(?:\\.|$)|wellsfargo|capitalone|americanexpress|\\.amex|citi(?:\\.|$)|barclays|hsbc|santander"
        + "|schwab|fidelity|vanguard|etrade|robinhood|coinbase|binance|kraken|metamask|crypto|paisa|icici|hdfc|\\.sbi\\.");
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
