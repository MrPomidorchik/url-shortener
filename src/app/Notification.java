package app;

import java.time.Instant;
import java.io.Serializable;

public class Notification implements Serializable {
    private static final long serialVersionUID = 1L;
    public enum Reason { EXPIRED, LIMIT_REACHED }

    private final Instant time;
    private final Reason reason;
    private final String linkCode;
    private final String message;

    public Notification(Instant time, Reason reason, String linkCode, String message) {
        this.time = time;
        this.reason = reason;
        this.linkCode = linkCode;
        this.message = message;
    }

    public Instant time() { return time; }
    public Reason reason() { return reason; }
    public String linkCode() { return linkCode; }
    public String message() { return message; }

    public static Notification expired(String code, String msg) {
        return new Notification(Instant.now(), Reason.EXPIRED, code, msg);
    }

    public static Notification limitReached(String code, String msg) {
        return new Notification(Instant.now(), Reason.LIMIT_REACHED, code, msg);
    }
}
