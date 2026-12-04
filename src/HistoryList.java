import java.time.LocalDateTime;
import java.util.function.Consumer;

public class HistoryList {
    private static class Node {
        String action;
        Node next;

        Node(String action) {
            this.action = action;
        }
    }

    private Node head;
    private Node tail;

    // Returns the exact entry so the same text can be saved in SQLite.
    public String add(String action) {
        String entry = LocalDateTime.now().toString().replace('T', ' ') + " - " + action;
        addStored(entry);
        return entry;
    }

    // Restores an existing history entry without changing its original timestamp.
    public void addStored(String entry) {
        Node newNode = new Node(entry);
        if (head == null) {
            head = tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
    }

    public void removeLast() {
        if (head == null) return;
        if (head == tail) {
            head = tail = null;
            return;
        }
        Node current = head;
        while (current.next != tail) current = current.next;
        current.next = null;
        tail = current;
    }

    public void forEach(Consumer<String> action) {
        Node current = head;
        while (current != null) {
            action.accept(current.action);
            current = current.next;
        }
    }

    public void display() {
        if (head == null) {
            System.out.println("No history found.");
            return;
        }
        forEach(entry -> System.out.println("- " + entry));
    }
}
