import java.sql.SQLException;
import java.time.LocalDate;

public class LostFoundSystem {
    private final BST items = new BST();
    private final ClaimQueue pendingClaims = new ClaimQueue();
    private final MissingReportList missingReports = new MissingReportList();
    private final DatabaseManager database;
    private int nextClaimId = 1;
    private int nextReportId = 1;

    public LostFoundSystem(DatabaseManager database) throws SQLException {
        this.database = database;
        loadSavedData();
    }

    private void loadSavedData() throws SQLException {
        database.loadItems(items::insert);
        database.loadHistory((itemId, entry) -> {
            Item item = items.search(itemId);
            if (item != null) item.getHistory().addStored(entry);
        });
        database.loadClaims(claim -> {
            if (claim.getStatus() == ClaimStatus.PENDING) pendingClaims.enqueue(claim);
            if (claim.getClaimId() >= nextClaimId) nextClaimId = claim.getClaimId() + 1;
        });
        database.loadMissingReports(report -> {
            missingReports.addLast(report);
            if (report.getReportId() >= nextReportId) nextReportId = report.getReportId() + 1;
        });
    }

    private void saveHistory(Item item, String action) {
        String entry = item.getHistory().add(action);
        try {
            database.saveItemAndHistory(item, entry);
        } catch (SQLException e) {
            item.getHistory().removeLast();
            throw new IllegalStateException("Could not save the change to SQLite: " + e.getMessage(), e);
        }
    }

    public boolean addItem(Item item) {
        if (items.search(item.getId()) != null) return false;
        saveHistory(item, "Item added. Status: STORED");
        return items.insert(item);
    }

    public Item searchItem(int id) { return items.search(id); }

    public ItemLinkedList getAllItems() {
        ItemLinkedList result = new ItemLinkedList();
        items.collectAll(result);
        return result;
    }

    public ItemLinkedList searchByCategory(String category) { return items.findByCategory(category); }
    public ItemLinkedList searchByLocation(String location) { return items.findByLocation(location); }
    public ItemLinkedList searchByDate(LocalDate date) { return items.findByDate(date); }

    public MissingReport addMissingReport(String name, String description, LocalDate date,
                                          String location, String details) {
        MissingReport report = new MissingReport(nextReportId++, name, description, date, location, details);
        try {
            database.saveMissingReport(report);
        } catch (SQLException e) {
            nextReportId--;
            throw new IllegalStateException("Could not save the missing report: " + e.getMessage(), e);
        }
        missingReports.addLast(report);
        return report;
    }

    public MissingReportList getMissingReports() { return missingReports; }

    public boolean addClaim(int itemId, String claimantName) {
        Item item = items.search(itemId);
        if (item == null || item.getStatus() != ItemStatus.STORED) return false;

        Claim claim = new Claim(nextClaimId, itemId, claimantName);
        item.setStatus(ItemStatus.CLAIMED);
        String entry = item.getHistory().add("Claim #" + claim.getClaimId()
                + " submitted by " + claimantName + ". Status: CLAIMED");
        try {
            database.saveClaimChange(item, claim, entry);
        } catch (SQLException e) {
            item.setStatus(ItemStatus.STORED);
            item.getHistory().removeLast();
            throw new IllegalStateException("Could not save the claim: " + e.getMessage(), e);
        }
        nextClaimId++;
        pendingClaims.enqueue(claim);
        return true;
    }

    public ClaimQueue getPendingClaims() { return pendingClaims; }

    public boolean processNextClaim(boolean verified) {
        Claim claim = pendingClaims.peek();
        if (claim == null) return false;
        Item item = items.search(claim.getItemId());
        if (item == null) return false;

        claim.setStatus(verified ? ClaimStatus.VERIFIED : ClaimStatus.REJECTED);
        item.setStatus(verified ? ItemStatus.RETURNED : ItemStatus.STORED);
        String action = verified
                ? "Claim #" + claim.getClaimId() + " verified. Item returned to claimant."
                : "Claim #" + claim.getClaimId() + " rejected. Item status back to STORED.";
        String entry = item.getHistory().add(action);
        try {
            database.saveClaimChange(item, claim, entry);
        } catch (SQLException e) {
            claim.setStatus(ClaimStatus.PENDING);
            item.setStatus(ItemStatus.CLAIMED);
            item.getHistory().removeLast();
            throw new IllegalStateException("Could not process the claim: " + e.getMessage(), e);
        }
        pendingClaims.dequeue();
        return true;
    }

    public boolean markDisposed(int itemId) {
        Item item = items.search(itemId);
        if (item == null || item.getStatus() != ItemStatus.STORED) return false;
        item.setStatus(ItemStatus.DISPOSED);
        try {
            saveHistory(item, "Item marked as DISPOSED.");
        } catch (IllegalStateException e) {
            item.setStatus(ItemStatus.STORED);
            throw e;
        }
        return true;
    }

    public Item getItemForHistory(int itemId) { return items.search(itemId); }

    public ItemLinkedList getUnresolvedItems() {
        ItemLinkedList unresolved = new ItemLinkedList();
        items.collectUnresolved(unresolved);
        unresolved.sortByDate();
        return unresolved;
    }

    public int getItemCount() { return getAllItems().size(); }
    public int getPendingClaimCount() { return pendingClaims.size(); }
    public int getMissingReportCount() { return missingReports.size(); }

    // Console compatibility helpers. The Swing interface uses the collection methods above.
    public void displayAllItems() { getAllItems().display(); }
    public void displayMissingReports() { missingReports.display(); }
    public void displayPendingClaims() { pendingClaims.display(); }
    public void displayUnresolvedItems() { getUnresolvedItems().display(); }
    public void displayItemHistory(int itemId) {
        Item item = items.search(itemId);
        if (item == null) System.out.println("Item not found.");
        else item.getHistory().display();
    }
}
