import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Handles SQLite persistence only. Searching and sorting stay in the handwritten structures. */
public class DatabaseManager implements AutoCloseable {
    private final Connection connection;

    public DatabaseManager(String databaseFile) throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC driver is missing. Run the project with Maven.", e);
        }
        connection = DriverManager.getConnection("jdbc:sqlite:" + databaseFile);
        createTables();
    }

    private void createTables() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            statement.execute("CREATE TABLE IF NOT EXISTS items ("
                    + "item_id INTEGER PRIMARY KEY, description TEXT NOT NULL, category TEXT NOT NULL, "
                    + "date_found TEXT NOT NULL, location_found TEXT NOT NULL, status TEXT NOT NULL)");
            statement.execute("CREATE TABLE IF NOT EXISTS missing_reports ("
                    + "report_id INTEGER PRIMARY KEY, reporter_name TEXT NOT NULL, description TEXT NOT NULL, "
                    + "approx_date TEXT NOT NULL, location TEXT NOT NULL, identifying_details TEXT NOT NULL)");
            statement.execute("CREATE TABLE IF NOT EXISTS claims ("
                    + "claim_id INTEGER PRIMARY KEY, item_id INTEGER NOT NULL, claimant_name TEXT NOT NULL, "
                    + "status TEXT NOT NULL, FOREIGN KEY(item_id) REFERENCES items(item_id))");
            statement.execute("CREATE TABLE IF NOT EXISTS history ("
                    + "history_id INTEGER PRIMARY KEY AUTOINCREMENT, item_id INTEGER NOT NULL, "
                    + "entry_text TEXT NOT NULL, FOREIGN KEY(item_id) REFERENCES items(item_id))");
        }
    }

    public void saveItem(Item item) throws SQLException {
        String sql = "INSERT INTO items(item_id, description, category, date_found, location_found, status) "
                + "VALUES(?, ?, ?, ?, ?, ?) ON CONFLICT(item_id) DO UPDATE SET "
                + "description=excluded.description, category=excluded.category, date_found=excluded.date_found, "
                + "location_found=excluded.location_found, status=excluded.status";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, item.getId());
            statement.setString(2, item.getDescription());
            statement.setString(3, item.getCategory());
            statement.setString(4, item.getDateFound().toString());
            statement.setString(5, item.getLocationFound());
            statement.setString(6, item.getStatus().name());
            statement.executeUpdate();
        }
    }

    public void saveItemAndHistory(Item item, String entry) throws SQLException {
        runInTransaction(() -> {
            saveItem(item);
            saveHistoryEntry(item.getId(), entry);
        });
    }

    public void saveClaimChange(Item item, Claim claim, String entry) throws SQLException {
        runInTransaction(() -> {
            saveItem(item);
            saveClaim(claim);
            saveHistoryEntry(item.getId(), entry);
        });
    }

    private void runInTransaction(SqlWork work) throws SQLException {
        boolean oldAutoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try {
            work.run();
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(oldAutoCommit);
        }
    }

    private interface SqlWork {
        void run() throws SQLException;
    }

    public void saveClaim(Claim claim) throws SQLException {
        String sql = "INSERT INTO claims(claim_id, item_id, claimant_name, status) VALUES(?, ?, ?, ?) "
                + "ON CONFLICT(claim_id) DO UPDATE SET status=excluded.status";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, claim.getClaimId());
            statement.setInt(2, claim.getItemId());
            statement.setString(3, claim.getClaimantName());
            statement.setString(4, claim.getStatus().name());
            statement.executeUpdate();
        }
    }

    public void saveMissingReport(MissingReport report) throws SQLException {
        String sql = "INSERT INTO missing_reports(report_id, reporter_name, description, approx_date, location, "
                + "identifying_details) VALUES(?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, report.getReportId());
            statement.setString(2, report.getReporterName());
            statement.setString(3, report.getDescription());
            statement.setString(4, report.getApproximateDate().toString());
            statement.setString(5, report.getLocation());
            statement.setString(6, report.getIdentifyingDetails());
            statement.executeUpdate();
        }
    }

    public void saveHistoryEntry(int itemId, String entry) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO history(item_id, entry_text) VALUES(?, ?)")) {
            statement.setInt(1, itemId);
            statement.setString(2, entry);
            statement.executeUpdate();
        }
    }

    public void loadItems(Consumer<Item> receiver) throws SQLException {
        String sql = "SELECT item_id, description, category, date_found, location_found, status "
                + "FROM items ORDER BY item_id";
        try (Statement statement = connection.createStatement(); ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                Item item = new Item(result.getInt("item_id"), result.getString("description"),
                        result.getString("category"), LocalDate.parse(result.getString("date_found")),
                        result.getString("location_found"));
                item.setStatus(ItemStatus.valueOf(result.getString("status")));
                receiver.accept(item);
            }
        }
    }

    public void loadClaims(Consumer<Claim> receiver) throws SQLException {
        String sql = "SELECT claim_id, item_id, claimant_name, status FROM claims ORDER BY claim_id";
        try (Statement statement = connection.createStatement(); ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                Claim claim = new Claim(result.getInt("claim_id"), result.getInt("item_id"),
                        result.getString("claimant_name"), ClaimStatus.valueOf(result.getString("status")));
                receiver.accept(claim);
            }
        }
    }

    public void loadMissingReports(Consumer<MissingReport> receiver) throws SQLException {
        String sql = "SELECT report_id, reporter_name, description, approx_date, location, identifying_details "
                + "FROM missing_reports ORDER BY report_id";
        try (Statement statement = connection.createStatement(); ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                MissingReport report = new MissingReport(result.getInt("report_id"),
                        result.getString("reporter_name"), result.getString("description"),
                        LocalDate.parse(result.getString("approx_date")), result.getString("location"),
                        result.getString("identifying_details"));
                receiver.accept(report);
            }
        }
    }

    public void loadHistory(BiConsumer<Integer, String> receiver) throws SQLException {
        String sql = "SELECT item_id, entry_text FROM history ORDER BY history_id";
        try (Statement statement = connection.createStatement(); ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) receiver.accept(result.getInt("item_id"), result.getString("entry_text"));
        }
    }

    @Override
    public void close() throws SQLException {
        connection.close();
    }
}
