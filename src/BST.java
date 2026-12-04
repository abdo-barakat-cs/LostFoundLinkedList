import java.time.LocalDate;
import java.util.function.Consumer;

public class BST {
    private Node root;

    public boolean insert(Item item) {
        if (search(item.getId()) != null) return false;
        root = insert(root, item);
        return true;
    }

    private Node insert(Node current, Item item) {
        if (current == null) return new Node(item);
        if (item.getId() < current.item.getId()) current.left = insert(current.left, item);
        else current.right = insert(current.right, item);
        return current;
    }

    public Item search(int id) {
        Node current = root;
        while (current != null) {
            if (id == current.item.getId()) return current.item;
            current = id < current.item.getId() ? current.left : current.right;
        }
        return null;
    }

    public void forEachInOrder(Consumer<Item> action) {
        traverse(root, action);
    }

    private void traverse(Node current, Consumer<Item> action) {
        if (current == null) return;
        traverse(current.left, action);
        action.accept(current.item);
        traverse(current.right, action);
    }

    public void collectAll(ItemLinkedList list) {
        forEachInOrder(list::addLast);
    }

    public ItemLinkedList findByCategory(String category) {
        ItemLinkedList result = new ItemLinkedList();
        forEachInOrder(item -> {
            if (item.getCategory().equalsIgnoreCase(category)) result.addLast(item);
        });
        return result;
    }

    public ItemLinkedList findByLocation(String location) {
        ItemLinkedList result = new ItemLinkedList();
        forEachInOrder(item -> {
            if (item.getLocationFound().equalsIgnoreCase(location)) result.addLast(item);
        });
        return result;
    }

    public ItemLinkedList findByDate(LocalDate date) {
        ItemLinkedList result = new ItemLinkedList();
        forEachInOrder(item -> {
            if (item.getDateFound().equals(date)) result.addLast(item);
        });
        return result;
    }

    public void collectUnresolved(ItemLinkedList list) {
        forEachInOrder(item -> {
            ItemStatus status = item.getStatus();
            if (status == ItemStatus.STORED || status == ItemStatus.CLAIMED) list.addLast(item);
        });
    }
}
