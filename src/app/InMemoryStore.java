package app;

import java.util.*;
import java.io.Serializable;

public class InMemoryStore implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Map<String, ShortLink> linksByCode = new HashMap<>();
    private final Map<UUID, User> usersById = new HashMap<>();

    public void ensureUser(UUID userId) {
        usersById.computeIfAbsent(userId, User::new);
    }

    public void saveLink(ShortLink link) {
        linksByCode.put(link.code(), link);
    }

    public ShortLink findLink(String code) {
        return linksByCode.get(code);
    }

    public boolean linkExists(String code) {
        return linksByCode.containsKey(code);
    }

    public void deleteLink(String code) {
        linksByCode.remove(code);
    }

    public Collection<ShortLink> allLinks() {
        return new ArrayList<>(linksByCode.values());
    }

    public void addNotification(UUID userId, Notification n) {
        ensureUser(userId);
        usersById.get(userId).notifications().add(n);
    }

    public void printAndClearNotifications(UUID userId) {
        ensureUser(userId);
        List<Notification> list = usersById.get(userId).notifications();
        if (list.isEmpty()) {
            System.out.println("No notifications.");
            return;
        }
        System.out.println("Notifications:");
        for (Notification n : list) {
            System.out.println("- [" + n.time() + "] " + n.reason() + " (" + n.linkCode() + "): " + n.message());
        }
        list.clear();
    }

    public void printLinksByOwner(UUID ownerId) {
        boolean found = false;
        for (ShortLink link : linksByCode.values()) {
            if (link.ownerId().equals(ownerId)) {
                found = true;
                System.out.println(link.pretty());
            }
        }
        if (!found) {
            System.out.println("You have no links.");
        }
    }
}
