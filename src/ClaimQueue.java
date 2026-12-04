import java.util.function.Consumer;

public class ClaimQueue {
    private static class Node {
        Claim claim;
        Node next;

        Node(Claim claim) {
            this.claim = claim;
        }
    }

    private Node front;
    private Node rear;
    private int size;

    public boolean isEmpty() { return front == null; }
    public int size() { return size; }

    public void enqueue(Claim claim) {
        Node newNode = new Node(claim);
        if (isEmpty()) {
            front = rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
        size++;
    }

    public Claim peek() {
        return isEmpty() ? null : front.claim;
    }

    public Claim dequeue() {
        if (isEmpty()) return null;
        Claim first = front.claim;
        front = front.next;
        if (front == null) rear = null;
        size--;
        return first;
    }

    public void forEach(Consumer<Claim> action) {
        Node current = front;
        while (current != null) {
            action.accept(current.claim);
            current = current.next;
        }
    }

    public void display() {
        if (isEmpty()) {
            System.out.println("No pending claims.");
            return;
        }
        forEach(Claim::display);
    }
}
