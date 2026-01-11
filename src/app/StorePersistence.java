package app;

import java.io.*;

public class StorePersistence {
    private final File file;

    public StorePersistence(String filename) {
        this.file = new File(filename);
    }

    public InMemoryStore loadOrCreate() {
        if (!file.exists()) return new InMemoryStore();
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = in.readObject();
            return (InMemoryStore) obj;
        } catch (Exception e) {
            System.out.println("Warning: failed to load store, starting fresh. Reason: " + e.getMessage());
            return new InMemoryStore();
        }
    }

    public void save(InMemoryStore store) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(store);
        } catch (Exception e) {
            System.out.println("Warning: failed to save store. Reason: " + e.getMessage());
        }
    }
}
