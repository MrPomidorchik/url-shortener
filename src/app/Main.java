package app;

import java.util.Scanner;
import java.util.UUID;

public class Main {
    public static void main(String[] args) {
        StorePersistence persistence = new StorePersistence("store.bin");
        InMemoryStore store = persistence.loadOrCreate();
        LinkService service = new LinkService(store);

        Scanner sc = new Scanner(System.in);

        System.out.println("=== URL Shortener ===");
        System.out.print("Enter your UUID (or press Enter to generate new): ");
        String uuidInput = sc.nextLine().trim();

        UUID userId;
        if (uuidInput.isEmpty()) {
            userId = UUID.randomUUID();
            service.ensureUserExists(userId);
            System.out.println("Your UUID: " + userId);
            System.out.println("Save it to manage your links later.");
        } else {
            userId = UUID.fromString(uuidInput);
            service.ensureUserExists(userId);
            System.out.println("Welcome back. UUID: " + userId);
        }

        printHelp();

        while (true) {
            System.out.print("\n> ");
            String line = sc.nextLine().trim();
            if (line.isEmpty()) continue;

            service.cleanupExpired();

            String[] parts = line.split("\\s+");
            String cmd = parts[0].toLowerCase();

            try {
                switch (cmd) {
                    case "create" -> {
                        System.out.print("Original URL: ");
                        String url = sc.nextLine().trim();
                        System.out.print("Max clicks (integer >= 1): ");
                        int maxClicks = Integer.parseInt(sc.nextLine().trim());

                        String code = service.createShortLink(userId, url, maxClicks);
                        System.out.println("Short code: " + code);
                        System.out.println("Use: open " + code);
                    }
                    case "open" -> {
                        if (parts.length < 2) {
                            System.out.println("Usage: open <code>");
                            break;
                        }
                        service.openLink(parts[1]);
                    }
                    case "links" -> service.printMyLinks(userId);
                    case "del" -> {
                        if (parts.length < 2) {
                            System.out.println("Usage: delete <code>");
                            break;
                        }
                        service.deleteMyLink(userId, parts[1]);
                    }
                    case "notifi" -> service.printNotifications(userId);
                    case "help" -> printHelp();
                    case "exit" -> {
                        return;
                    }
                    default -> System.out.println("Unknown command. Type: help");
                }

                persistence.save(store);

            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private static void printHelp() {
        System.out.println("""
                Commands:
                  create                 - create short link
                  open <code>            - open link in browser
                  links                  - list your links
                  del <code>             - delete your link
                  notifi                 - show your notifications
                  help                   - show help
                  exit                   - exit
                """);
    }
}

