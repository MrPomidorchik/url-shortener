package app;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.io.Serializable;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private final UUID id;
    private final List<Notification> notifications = new ArrayList<>();

    public User(UUID id) {
        this.id = id;
    }

    public UUID id() { return id; }
    public List<Notification> notifications() { return notifications; }
}
