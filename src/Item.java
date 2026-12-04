import java.time.LocalDate;

public class Item {
    private final int id;
    private final String description;
    private final String category;
    private final LocalDate dateFound;
    private final String locationFound;
    private ItemStatus status;
    private final HistoryList history;

    public Item(int id, String description, String category,
                LocalDate dateFound, String locationFound) {
        this.id = id;
        this.description = description;
        this.category = category;
        this.dateFound = dateFound;
        this.locationFound = locationFound;
        this.status = ItemStatus.STORED;
        this.history = new HistoryList();
    }

    public int getId() { return id; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public LocalDate getDateFound() { return dateFound; }
    public String getLocationFound() { return locationFound; }
    public ItemStatus getStatus() { return status; }
    public HistoryList getHistory() { return history; }

    public void setStatus(ItemStatus status) {
        this.status = status;
    }

    public void display() {
        System.out.println("ID: " + id
                + " | Description: " + description
                + " | Category: " + category
                + " | Date found: " + dateFound
                + " | Location: " + locationFound
                + " | Status: " + status);
    }
}
