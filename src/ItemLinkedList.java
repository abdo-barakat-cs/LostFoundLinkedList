import java.util.function.Consumer;

public class ItemLinkedList {
    static class Node {
        Item item;
        Node next;

        Node(Item item) {
            this.item = item;
        }
    }

    private Node head;
    private Node tail;

    public void addLast(Item item) {
        Node newNode = new Node(item);
        if (head == null) {
            head = tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
    }

    public boolean isEmpty() {
        return head == null;
    }

    public int size() {
        int count = 0;
        Node current = head;
        while (current != null) {
            count++;
            current = current.next;
        }
        return count;
    }

    public void forEach(Consumer<Item> action) {
        Node current = head;
        while (current != null) {
            action.accept(current.item);
            current = current.next;
        }
    }

    // Merge Sort works directly on linked-list nodes; no array is created.
    public void sortByDate() {
        head = mergeSort(head);
        tail = head;
        if (tail != null) {
            while (tail.next != null) tail = tail.next;
        }
    }

    private Node mergeSort(Node first) {
        if (first == null || first.next == null) return first;

        Node middle = getMiddle(first);
        Node secondHalf = middle.next;
        middle.next = null;

        Node left = mergeSort(first);
        Node right = mergeSort(secondHalf);
        return merge(left, right);
    }

    private Node getMiddle(Node first) {
        Node slow = first;
        Node fast = first.next;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }
        return slow;
    }

    private Node merge(Node left, Node right) {
        Node dummy = new Node(null);
        Node current = dummy;

        while (left != null && right != null) {
            if (!left.item.getDateFound().isAfter(right.item.getDateFound())) {
                current.next = left;
                left = left.next;
            } else {
                current.next = right;
                right = right.next;
            }
            current = current.next;
        }

        current.next = (left != null) ? left : right;
        return dummy.next;
    }

    public void display() {
        if (head == null) {
            System.out.println("No unresolved items.");
            return;
        }
        forEach(Item::display);
    }
}
