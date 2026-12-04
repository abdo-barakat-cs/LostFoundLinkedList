import java.util.function.Consumer;

public class MissingReportList {
    private static class Node {
        MissingReport report;
        Node next;

        Node(MissingReport report) {
            this.report = report;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    public void addLast(MissingReport report) {
        Node newNode = new Node(report);
        if (head == null) {
            head = tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        size++;
    }

    public int size() { return size; }

    public void forEach(Consumer<MissingReport> action) {
        Node current = head;
        while (current != null) {
            action.accept(current.report);
            current = current.next;
        }
    }

    public void display() {
        if (head == null) {
            System.out.println("No missing reports.");
            return;
        }
        forEach(MissingReport::display);
    }
}
