public class Claim {
    private final int claimId;
    private final int itemId;
    private final String claimantName;
    private ClaimStatus status;

    public Claim(int claimId, int itemId, String claimantName) {
        this(claimId, itemId, claimantName, ClaimStatus.PENDING);
    }

    public Claim(int claimId, int itemId, String claimantName, ClaimStatus status) {
        this.claimId = claimId;
        this.itemId = itemId;
        this.claimantName = claimantName;
        this.status = status;
    }

    public int getClaimId() { return claimId; }
    public int getItemId() { return itemId; }
    public String getClaimantName() { return claimantName; }
    public ClaimStatus getStatus() { return status; }

    public void setStatus(ClaimStatus status) {
        this.status = status;
    }

    public void display() {
        System.out.println("Claim ID: " + claimId + " | Item ID: " + itemId
                + " | Claimant: " + claimantName + " | Status: " + status);
    }
}
