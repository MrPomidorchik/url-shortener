package app;

import java.awt.Desktop;
import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

public class LinkService {

    private static final Duration TTL = Duration.ofHours(24);

    private final InMemoryStore store;
    private final IdGenerator idGenerator = new IdGenerator();
    private final UrlValidator urlValidator = new UrlValidator();

    public LinkService(InMemoryStore store) {
        this.store = store;
    }

    public void ensureUserExists(UUID userId) {
        store.ensureUser(userId);
    }

    public String createShortLink(UUID userId, String originalUrl, int maxClicks) {
        if (!urlValidator.isValid(originalUrl)) {
            throw new IllegalArgumentException("Invalid URL. Use http:// or https://");
        }
        if (maxClicks < 1) {
            throw new IllegalArgumentException("Max clicks must be >= 1");
        }

        Instant now = Instant.now();
        Instant expiresAt = now.plus(TTL);

        String code;
        do {
            code = idGenerator.generateCode(7);
        } while (store.linkExists(code));

        ShortLink link = new ShortLink(code, originalUrl, userId, now, expiresAt, maxClicks);
        store.saveLink(link);
        return code;
    }

    public void openLink(String code) throws Exception {
        ShortLink link = store.findLink(code);
        if (link == null) {
            System.out.println("Link not found.");
            return;
        }

        if (Instant.now().isAfter(link.expiresAt())) {
            store.deleteLink(code);
            store.addNotification(link.ownerId(),
                    Notification.expired(link.code(), "Link expired. Create a new one."));
            System.out.println("Link expired and was removed.");
            return;
        }

        if (link.clicksUsed() >= link.maxClicks()) {
            store.addNotification(link.ownerId(),
                    Notification.limitReached(link.code(), "Click limit reached. Create a new link."));
            System.out.println("Link is unavailable: click limit reached.");
            return;
        }

        link.incrementClicks();

        if (!Desktop.isDesktopSupported()) {
            System.out.println("Desktop browse is not supported on this system.");
            System.out.println("Open manually: " + link.originalUrl());
            return;
        }

        Desktop.getDesktop().browse(new URI(link.originalUrl()));
        System.out.println("Opened: " + link.originalUrl());
    }

    public void deleteMyLink(UUID userId, String code) {
        ShortLink link = store.findLink(code);
        if (link == null) {
            System.out.println("Link not found.");
            return;
        }
        if (!link.ownerId().equals(userId)) {
            System.out.println("Access denied. You are not the owner of this link.");
            return;
        }
        store.deleteLink(code);
        System.out.println("Deleted: " + code);
    }

    public void printMyLinks(UUID userId) {
        store.printLinksByOwner(userId);
    }

    public void printNotifications(UUID userId) {
        store.printAndClearNotifications(userId);
    }

    public void cleanupExpired() {
        for (ShortLink link : store.allLinks()) {
            if (Instant.now().isAfter(link.expiresAt())) {
                store.deleteLink(link.code());
                store.addNotification(link.ownerId(),
                        Notification.expired(link.code(), "Link expired and was removed by system."));
            }
        }
    }
}
