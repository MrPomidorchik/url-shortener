package app;

import java.time.Instant;
import java.util.UUID;
import java.io.Serializable;

public class ShortLink implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String code;
    private final String originalUrl;
    private final UUID ownerId;
    private final Instant createdAt;
    private final Instant expiresAt;
    private final int maxClicks;

    private int clicksUsed;

    public ShortLink(String code, String originalUrl, UUID ownerId,
                     Instant createdAt, Instant expiresAt, int maxClicks) {
        this.code = code;
        this.originalUrl = originalUrl;
        this.ownerId = ownerId;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.maxClicks = maxClicks;
        this.clicksUsed = 0;
    }

    public String code() { return code; }
    public String originalUrl() { return originalUrl; }
    public UUID ownerId() { return ownerId; }
    public Instant createdAt() { return createdAt; }
    public Instant expiresAt() { return expiresAt; }
    public int maxClicks() { return maxClicks; }
    public int clicksUsed() { return clicksUsed; }

    public void incrementClicks() {
        clicksUsed++;
    }

    public String pretty() {
        return "code=" + code +
                " url=" + originalUrl +
                " clicks=" + clicksUsed + "/" + maxClicks +
                " expiresAt=" + expiresAt;
    }
}
