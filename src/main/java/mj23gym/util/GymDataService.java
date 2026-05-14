package mj23gym.util;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class GymDataService {
    private GymDataService() {
    }

    public record MemberPaymentInfo(
        int memberId,
        String memberCode,
        String fullName,
        String plan,
        String status,
        LocalDate dueDate,
        BigDecimal amountDue
    ) {
    }

    public record Product(
        int inventoryId,
        String code,
        String name,
        String category,
        int quantity,
        BigDecimal price
    ) {
    }

    public record SaleItem(
        int inventoryId,
        String itemName,
        int quantity,
        BigDecimal unitPrice
    ) {
        public BigDecimal subtotal() {
            return unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }

    private static final List<String[]> SAMPLE_MEMBERS = List.of(
        new String[] {"Alex", "Garcia", "09170100001", "alex.garcia@email.com", "San Juan", "1990-05-12", "Monthly", "M"},
        new String[] {"Bella", "Lopez", "09170100002", "bella.lopez@email.com", "Mandaluyong", "1992-08-23", "Yearly", "F"},
        new String[] {"Carl", "Reyes", "09170100003", "carl.reyes@email.com", "Quezon City", "1988-02-07", "Quarterly", "M"},
        new String[] {"Dana", "Cruz", "09170100004", "dana.cruz@email.com", "Taguig", "1995-11-19", "Monthly", "F"},
        new String[] {"Elias", "Morales", "09170100005", "elias.morales@email.com", "Makati", "1991-03-15", "Per Session", "M"},
        new String[] {"Fiona", "Santos", "09170100006", "fiona.santos@email.com", "Pasig", "1993-06-04", "Monthly", "F"},
        new String[] {"Gabe", "Delacruz", "09170100007", "gabe.delacruz@email.com", "Las Pinas", "1987-09-28", "Yearly", "M"},
        new String[] {"Hana", "Torres", "09170100008", "hana.torres@email.com", "Paranaque", "1996-12-02", "Quarterly", "F"},
        new String[] {"Ian", "Flores", "09170100009", "ian.flores@email.com", "Bacoor", "1989-04-21", "Monthly", "M"},
        new String[] {"Jade", "Luna", "09170100010", "jade.luna@email.com", "Baguio", "1994-10-08", "Monthly", "F"},
        new String[] {"Ken", "Vargas", "09170100011", "ken.vargas@email.com", "Iloilo", "1992-01-16", "Per Session", "M"},
        new String[] {"Liza", "Navarro", "09170100012", "liza.navarro@email.com", "Cebu", "1991-07-30", "Yearly", "F"},
        new String[] {"Milo", "Castro", "09170100013", "milo.castro@email.com", "Davao", "1986-05-05", "Monthly", "M"},
        new String[] {"Nina", "Mendoza", "09170100014", "nina.mendoza@email.com", "Iloilo", "1997-02-14", "Quarterly", "F"},
        new String[] {"Owen", "Ramos", "09170100015", "owen.ramos@email.com", "Cebu", "1990-12-01", "Monthly", "M"},
        new String[] {"Paula", "Rivera", "09170100016", "paula.rivera@email.com", "Mandaue", "1993-09-20", "Monthly", "F"},
        new String[] {"Quinn", "Paredes", "09170100017", "quinn.paredes@email.com", "Zamboanga", "1994-11-11", "Per Session", "Other"},
        new String[] {"Rhea", "Gonzales", "09170100018", "rhea.gonzales@email.com", "Bacolod", "1988-03-09", "Yearly", "F"},
        new String[] {"Sean", "Dela Vega", "09170100019", "sean.delavega@email.com", "Tacloban", "1990-07-27", "Quarterly", "M"},
        new String[] {"Tara", "Lopes", "09170100020", "tara.lopes@email.com", "Cagayan De Oro", "1992-10-02", "Monthly", "F"},
        new String[] {"Uly", "Martinez", "09170100021", "uly.martinez@email.com", "Iligan", "1989-01-30", "Monthly", "M"},
        new String[] {"Vera", "Silva", "09170100022", "vera.silva@email.com", "Batangas", "1995-05-17", "Yearly", "F"},
        new String[] {"Wes", "Noble", "09170100023", "wes.noble@email.com", "Makati", "1987-08-08", "Quarterly", "M"},
        new String[] {"Xena", "Alvez", "09170100024", "xena.alvez@email.com", "Calamba", "1996-04-24", "Monthly", "F"},
        new String[] {"Yuri", "Cruzado", "09170100025", "yuri.cruzado@email.com", "Lucena", "1991-11-19", "Per Session", "M"},
        new String[] {"Zara", "Mendoza", "09170100026", "zara.mendoza@email.com", "Dasmarinas", "1993-03-13", "Monthly", "F"},
        new String[] {"Ava", "Lorenzo", "09170100027", "ava.lorenzo@email.com", "San Pablo", "1994-06-01", "Yearly", "F"},
        new String[] {"Ben", "Estrada", "09170100028", "ben.estrada@email.com", "Antipolo", "1988-02-19", "Quarterly", "M"},
        new String[] {"Cindy", "Torres", "09170100029", "cindy.torres@email.com", "Palawan", "1997-09-07", "Monthly", "F"},
        new String[] {"Derek", "Ruiz", "09170100030", "derek.ruiz@email.com", "Butuan", "1989-12-16", "Monthly", "M"}
    );

    public static void seedSampleMembers(int targetCount) throws SQLException {
        long currentCount = count("SELECT COUNT(*) FROM members");
        if (currentCount >= targetCount) {
            return;
        }

        int index = 0;
        while (currentCount < targetCount && index < SAMPLE_MEMBERS.size()) {
            String[] member = SAMPLE_MEMBERS.get(index++);
            addMember(member[0], member[1], member[2], member[3], member[4], member[5], member[6], member[7]);
            currentCount++;
        }

        while (currentCount < targetCount) {
            int nextIndex = (int) currentCount + 1;
            String phone = String.format("09170100%03d", nextIndex);
            String email = String.format("guest%02d@mj23gym.com", nextIndex);
            addMember("Guest", "Member" + nextIndex, phone, email, "Sample Address", "1990-01-01", "Monthly", "Other");
            currentCount++;
        }
    }

    private static final List<String[]> SAMPLE_INVENTORY_ITEMS = List.of(
        new String[] {"Whey Protein (Vanilla)", "Supplements", "420", "25", "10", "Health Supplements"},
        new String[] {"Creatine Monohydrate", "Supplements", "380", "30", "10", "Health Supplements"},
        new String[] {"BCAA Powder", "Supplements", "250", "20", "8", "Health Supplements"},
        new String[] {"Pre-Workout Boost", "Supplements", "300", "15", "8", "Health Supplements"},
        new String[] {"Nature Spring Water", "Drinks", "25", "100", "15", "Bottled Water Co."},
        new String[] {"Electrolyte Drink", "Drinks", "55", "80", "12", "Sports Drinks Inc."},
        new String[] {"Energy Bar", "Snacks", "65", "40", "10", "Nutrition Snacks"},
        new String[] {"Protein Cookie", "Snacks", "75", "35", "10", "Nutrition Snacks"},
        new String[] {"Gym Gloves (M)", "Accessories", "350", "18", "8", "Fit Gear"},
        new String[] {"Resistance Band", "Equipment", "180", "12", "6", "Fit Gear"},
        new String[] {"Yoga Mat", "Equipment", "450", "10", "6", "Fit Gear"},
        new String[] {"Gym Towel", "Accessories", "120", "24", "10", "Fit Gear"},
        new String[] {"Wrist Wraps", "Accessories", "150", "20", "10", "Fit Gear"},
        new String[] {"Water Bottle", "Accessories", "99", "30", "10", "Fit Gear"},
        new String[] {"Fitness Shake (Ready-to-Drink)", "Drinks", "115", "50", "15", "ReadyMix"}
    );

    public static void seedSampleInventory(int targetCount) throws SQLException {
        long currentCount = count("SELECT COUNT(*) FROM inventory WHERE quantity > 0");
        if (currentCount >= targetCount) {
            return;
        }

        int index = 0;
        while (currentCount < targetCount && index < SAMPLE_INVENTORY_ITEMS.size()) {
            String[] item = SAMPLE_INVENTORY_ITEMS.get(index++);
            addInventoryItem(item[0], item[1], item[2], item[3], item[4], item[5], "");
            currentCount++;
        }
    }

    private static final List<String[]> SAMPLE_EQUIPMENT = List.of(
        new String[] {"Treadmill",          "Cardio",     "2", "Good",        "2025-07-01", "2025-10-01", "High-performance treadmill"},
        new String[] {"Cable Machine",      "Strength",   "1", "Maintenance", "2024-12-15", "2025-06-15", "Full-body pulley cable station"},
        new String[] {"Barbell Set",        "Strength",   "4", "Good",        "2025-01-10", "2025-08-01", "Olympic barbell and plates"},
        new String[] {"Dumbbell Rack",      "Strength",   "1", "Good",        "2025-02-05", "2025-09-01", "Adjustable dumbbells rack"},
        new String[] {"Bench Press",        "Strength",   "2", "Good",        "2025-03-12", "2025-07-15", "Flat/incline bench press"},
        new String[] {"Stationary Bike",    "Cardio",     "2", "Good",        "2025-04-08", "2025-08-01", "Indoor spin bike"},
        new String[] {"Pull-Up Bar",        "Bodyweight", "3", "Good",        "2025-05-20", "2025-10-01", "Sturdy wall-mounted pull-up bar"},
        new String[] {"Leg Press Machine",  "Strength",   "1", "Fair",        "2024-11-15", "2025-06-20", "45-degree leg press"},
        new String[] {"Smith Machine",      "Strength",   "1", "Good",        "2025-03-20", "2025-08-12", "Multipurpose smith machine"},
        new String[] {"Elliptical Trainer", "Cardio",    "1", "Good",        "2025-04-25", "2025-08-15", "Low-impact elliptical"},
        new String[] {"Medicine Ball Set",  "Bodyweight", "5", "Good",        "2025-05-10", "2025-09-01", "Various weighted medicine balls"},
        new String[] {"Rowing Machine",     "Cardio",     "1", "Fair",        "2024-12-05", "2025-06-25", "Water resistance rowing machine"},
        new String[] {"Kettlebell Set",     "Strength",   "6", "Good",        "2025-03-30", "2025-09-12", "Assorted kettlebells"}
    );

    public static void seedSampleEquipment(int targetCount) throws SQLException {
        long currentCount = count("SELECT COUNT(*) FROM equipment");
        if (currentCount >= targetCount) {
            return;
        }

        int index = 0;
        while (currentCount < targetCount && index < SAMPLE_EQUIPMENT.size()) {
            String[] item = SAMPLE_EQUIPMENT.get(index++);
            addEquipment(item[0], item[1], item[2], item[3], item[4], item[5], item[6]);
            currentCount++;
        }

        while (currentCount < targetCount) {
            int nextIndex = (int) currentCount + 1;
            addEquipment("Sample Equipment " + nextIndex, "Other", "1", "Good", "2025-01-01", "2025-12-31", "Auto seeded sample equipment");
            currentCount++;
        }
    }

    @FunctionalInterface
    private interface RowReader {
        String[] read(ResultSet resultSet) throws SQLException;
    }

    @FunctionalInterface
    private interface ParameterSetter {
        void setParameters(PreparedStatement statement) throws SQLException;
    }

    public static String[][] getMemberRows() throws SQLException {
        return getMemberRows("", "All Plans", "All Status", 1, 100);
    }

    public static String[][] getMemberRows(String search, String plan, String status, int page, int pageSize) throws SQLException {
        refreshExpiredMembers();

        StringBuilder sql = new StringBuilder(
            "SELECT member_code,"
          + " CONCAT(first_name, ' ', last_name) AS full_name,"
          + " gender,"
          + " phone,"
          + " membership_type,"
          + " membership_start_date,"
          + " status"
          + " FROM members"
          + " WHERE 1=1"
        );
        List<String> params = new ArrayList<>();

        if (search != null && !search.isBlank()) {
            sql.append(" AND (LOWER(member_code) LIKE ? OR LOWER(CONCAT(first_name, ' ', last_name)) LIKE ? OR LOWER(phone) LIKE ? OR LOWER(email) LIKE ?)");
            String like = "%" + search.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (plan != null && !plan.isBlank() && !"All Plans".equalsIgnoreCase(plan)) {
            sql.append(" AND LOWER(membership_type) = LOWER(?)");
            params.add(plan);
        }
        if (status != null && !status.isBlank() && !"All Status".equalsIgnoreCase(status)) {
            sql.append(" AND LOWER(status) = LOWER(?)");
            params.add(status);
        }
        sql.append(" ORDER BY member_id DESC LIMIT ? OFFSET ?");

        int offset = Math.max(0, (page - 1) * pageSize);
        return queryRows(sql.toString(), statement -> {
            int index = 1;
            for (String param : params) {
                statement.setString(index++, param);
            }
            statement.setInt(index++, pageSize);
            statement.setInt(index, offset);
        }, resultSet -> new String[] {
            resultSet.getString("member_code"),
            resultSet.getString("full_name"),
            resultSet.getString("gender"),
            resultSet.getString("phone"),
            resultSet.getString("membership_type"),
            String.valueOf(resultSet.getDate("membership_start_date")),
            resultSet.getString("status")
        });
    }

    public static long getMemberCount(String search, String plan, String status) throws SQLException {
        refreshExpiredMembers();

        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM members WHERE 1=1");
        List<String> params = new ArrayList<>();

        if (search != null && !search.isBlank()) {
            sql.append(" AND (LOWER(member_code) LIKE ? OR LOWER(CONCAT(first_name, ' ', last_name)) LIKE ? OR LOWER(phone) LIKE ? OR LOWER(email) LIKE ?)");
            String like = "%" + search.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (plan != null && !plan.isBlank() && !"All Plans".equalsIgnoreCase(plan)) {
            sql.append(" AND LOWER(membership_type) = LOWER(?)");
            params.add(plan);
        }
        if (status != null && !status.isBlank() && !"All Status".equalsIgnoreCase(status)) {
            sql.append(" AND LOWER(status) = LOWER(?)");
            params.add(status);
        }

        return count(sql.toString(), statement -> {
            int index = 1;
            for (String param : params) {
                statement.setString(index++, param);
            }
        });
    }

    public static void renewMember(String memberCode) throws SQLException {
        String sql = """
            UPDATE members
            SET membership_end_date = CASE membership_type
                WHEN 'Daily' THEN DATE_ADD(GREATEST(COALESCE(membership_end_date, CURDATE()), CURDATE()), INTERVAL 1 DAY)
                WHEN 'Monthly' THEN DATE_ADD(GREATEST(COALESCE(membership_end_date, CURDATE()), CURDATE()), INTERVAL 1 MONTH)
                WHEN 'Quarterly' THEN DATE_ADD(GREATEST(COALESCE(membership_end_date, CURDATE()), CURDATE()), INTERVAL 3 MONTH)
                WHEN 'Yearly' THEN DATE_ADD(GREATEST(COALESCE(membership_end_date, CURDATE()), CURDATE()), INTERVAL 1 YEAR)
                ELSE DATE_ADD(GREATEST(COALESCE(membership_end_date, CURDATE()), CURDATE()), INTERVAL 1 DAY)
            END,
            status = 'Active',
            updated_at = CURRENT_TIMESTAMP
            WHERE member_code = ?
            """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, required(memberCode, "Member code"));
            if (statement.executeUpdate() == 0) {
                throw new SQLException("Member not found: " + memberCode);
            }
        }
    }

    private static void refreshExpiredMembers() throws SQLException {
        String sql = "UPDATE members SET status = 'Expired' WHERE status = 'Active' AND membership_end_date < CURDATE()";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.executeUpdate();
        }
    }

    public static String[] getMemberStats() throws SQLException {
        return new String[] {
            String.valueOf(count("SELECT COUNT(*) FROM members")),
            String.valueOf(count("SELECT COUNT(*) FROM members WHERE status = 'Active'")),
            String.valueOf(count("SELECT COUNT(*) FROM members WHERE status = 'Expired' OR membership_end_date < CURDATE()")),
            String.valueOf(count("SELECT COUNT(*) FROM members WHERE membership_end_date = CURDATE()"))
        };
    }

    public static String[] getProfileActivityStats() throws SQLException {
        return new String[] {
            String.valueOf(count("SELECT COUNT(*) FROM members WHERE membership_start_date = CURDATE()")),
            String.valueOf(count("SELECT COUNT(*) FROM members WHERE status = 'Active'")),
            String.valueOf(count("SELECT COUNT(*) FROM payments WHERE payment_date = CURDATE() AND status = 'Completed'")),
            String.valueOf(count("SELECT COUNT(*) FROM members WHERE status = 'Expired' OR membership_end_date < CURDATE()"))
        };
    }

    public static void addMember(
        String firstName,
        String lastName,
        String phone,
        String email,
        String address,
        String birthDate,
        String plan,
        String gender
    ) throws SQLException {
        String memberCode = nextCode("members", "member_code", "#M-", 3);
        LocalDate startDate = LocalDate.now();
        String normalizedPlan = normalizeMembershipPlan(plan);
        LocalDate endDate = membershipEndDate(startDate, normalizedPlan);

        String sql = """
            INSERT INTO members (
                member_code, first_name, last_name, email, phone, gender,
                date_of_birth, membership_type, membership_start_date,
                membership_end_date, status, address
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'Active', ?)
            """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, memberCode);
            statement.setString(2, required(firstName, "First name"));
            statement.setString(3, required(lastName, "Last name"));
            statement.setString(4, emptyToNull(email));
            statement.setString(5, required(phone, "Phone"));
            statement.setString(6, normalizeGender(gender));
            setOptionalDate(statement, 7, birthDate);
            statement.setString(8, normalizedPlan);
            statement.setDate(9, Date.valueOf(startDate));
            statement.setDate(10, Date.valueOf(endDate));
            statement.setString(11, emptyToNull(address));
            statement.executeUpdate();
        }
    }

    public static void deleteMember(String memberCode) throws SQLException {
        deleteByCode("members", "member_code", memberCode);
    }

    public static String[][] getInventoryRows() throws SQLException {
        return getInventoryRows("", "All Categories", "All Stock", 1, 100);
    }

    public static String[][] getInventoryRows(String search, String category, String stock, int page, int pageSize) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT item_code,"
          + " item_name,"
          + " category,"
          + " quantity,"
          + " unit_price,"
          + " CASE"
          + " WHEN quantity <= 0 THEN 'Out of Stock'"
          + " WHEN quantity <= reorder_level THEN 'Low Stock'"
          + " ELSE 'In Stock'"
          + " END AS stock_status"
          + " FROM inventory"
          + " WHERE 1=1"
        );
        List<String> params = new ArrayList<>();

        if (search != null && !search.isBlank()) {
            sql.append(" AND (LOWER(item_code) LIKE ? OR LOWER(item_name) LIKE ? OR LOWER(category) LIKE ? OR LOWER(supplier) LIKE ?)");
            String like = "%" + search.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (category != null && !category.isBlank() && !"All Categories".equalsIgnoreCase(category)) {
            sql.append(" AND LOWER(category) = LOWER(?)");
            params.add(category);
        }
        if (stock != null && !stock.isBlank() && !"All Stock".equalsIgnoreCase(stock)) {
            sql.append(" AND CASE WHEN quantity <= 0 THEN 'Out of Stock' WHEN quantity <= reorder_level THEN 'Low Stock' ELSE 'In Stock' END = ?");
            params.add(stock);
        }

        sql.append(" ORDER BY inventory_id DESC LIMIT ? OFFSET ?");
        int offset = Math.max(0, (page - 1) * pageSize);

        return queryRows(sql.toString(), statement -> {
            int index = 1;
            for (String param : params) {
                statement.setString(index++, param);
            }
            statement.setInt(index++, pageSize);
            statement.setInt(index, offset);
        }, resultSet -> new String[] {
            resultSet.getString("item_code"),
            resultSet.getString("item_name"),
            resultSet.getString("category"),
            String.valueOf(resultSet.getInt("quantity")),
            money(resultSet.getBigDecimal("unit_price")),
            resultSet.getString("stock_status")
        });
    }

    public static long getInventoryCount(String search, String category, String stock) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM inventory WHERE 1=1");
        List<String> params = new ArrayList<>();

        if (search != null && !search.isBlank()) {
            sql.append(" AND (LOWER(item_code) LIKE ? OR LOWER(item_name) LIKE ? OR LOWER(category) LIKE ? OR LOWER(supplier) LIKE ?)");
            String like = "%" + search.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (category != null && !category.isBlank() && !"All Categories".equalsIgnoreCase(category)) {
            sql.append(" AND LOWER(category) = LOWER(?)");
            params.add(category);
        }
        if (stock != null && !stock.isBlank() && !"All Stock".equalsIgnoreCase(stock)) {
            sql.append(" AND CASE WHEN quantity <= 0 THEN 'Out of Stock' WHEN quantity <= reorder_level THEN 'Low Stock' ELSE 'In Stock' END = ?");
            params.add(stock);
        }

        return count(sql.toString(), statement -> {
            int index = 1;
            for (String param : params) {
                statement.setString(index++, param);
            }
        });
    }

    public static String[] getInventoryStats() throws SQLException {
        return new String[] {
            String.valueOf(count("SELECT COUNT(*) FROM inventory")),
            String.valueOf(count("SELECT COUNT(*) FROM inventory WHERE quantity > reorder_level")),
            String.valueOf(count("SELECT COUNT(*) FROM inventory WHERE quantity > 0 AND quantity <= reorder_level")),
            String.valueOf(count("SELECT COUNT(*) FROM inventory WHERE quantity <= 0"))
        };
    }

    public static void addInventoryItem(
        String itemName,
        String category,
        String unitPrice,
        String quantity,
        String reorderLevel,
        String supplier,
        String notes
    ) throws SQLException {
        int parsedQuantity = parseInt(quantity, "Quantity");
        int parsedReorderLevel = parseOptionalInt(reorderLevel, 10);
        BigDecimal parsedUnitPrice = parseMoney(unitPrice);
        String status = stockStatus(parsedQuantity, parsedReorderLevel);
        String itemCode = nextCode("inventory", "item_code", "#INV-", 3);

        String sql = """
            INSERT INTO inventory (
                item_code, item_name, category, quantity, unit_price,
                reorder_level, supplier, status, notes
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, itemCode);
            statement.setString(2, required(itemName, "Item name"));
            statement.setString(3, normalizeInventoryCategory(category));
            statement.setInt(4, parsedQuantity);
            statement.setBigDecimal(5, parsedUnitPrice);
            statement.setInt(6, parsedReorderLevel);
            statement.setString(7, emptyToNull(supplier));
            statement.setString(8, status);
            statement.setString(9, emptyToNull(notes));
            statement.executeUpdate();
        }
    }

    public static void deleteInventoryItem(String itemCode) throws SQLException {
        deleteByCode("inventory", "item_code", itemCode);
    }

    public static String[][] getEquipmentRows() throws SQLException {
        String sql = """
            SELECT equipment_code,
                   equipment_name,
                   category,
                   quantity,
                   `condition`,
                   next_maintenance
            FROM equipment
            ORDER BY equipment_id DESC
            LIMIT 100
            """;
        return queryRows(sql, resultSet -> new String[] {
            resultSet.getString("equipment_code"),
            resultSet.getString("equipment_name"),
            resultSet.getString("category"),
            String.valueOf(resultSet.getInt("quantity")),
            resultSet.getString("condition"),
            resultSet.getDate("next_maintenance") == null ? "" : String.valueOf(resultSet.getDate("next_maintenance"))
        });
    }

    public static String[] getEquipmentStats() throws SQLException {
        return new String[] {
            String.valueOf(count("SELECT COUNT(*) FROM equipment")),
            String.valueOf(count("SELECT COUNT(*) FROM equipment WHERE `condition` = 'Good'")),
            String.valueOf(count("SELECT COUNT(*) FROM equipment WHERE `condition` = 'Maintenance'")),
            String.valueOf(count("SELECT COUNT(*) FROM equipment WHERE `condition` = 'Fair'"))
        };
    }

    public static void addEquipment(
        String equipmentName,
        String category,
        String quantity,
        String condition,
        String purchaseDate,
        String nextMaintenance,
        String notes
    ) throws SQLException {
        String equipmentCode = nextCode("equipment", "equipment_code", "#EQ-", 3);
        String sql = """
            INSERT INTO equipment (
                equipment_code, equipment_name, category, quantity,
                `condition`, purchase_date, next_maintenance, notes
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, equipmentCode);
            statement.setString(2, required(equipmentName, "Equipment name"));
            statement.setString(3, normalizeEquipmentCategory(category));
            statement.setInt(4, parseInt(quantity, "Quantity"));
            statement.setString(5, normalizeEquipmentCondition(condition));
            setOptionalDate(statement, 6, purchaseDate);
            setOptionalDate(statement, 7, nextMaintenance);
            statement.setString(8, emptyToNull(notes));
            statement.executeUpdate();
        }
    }

    public static void deleteEquipment(String equipmentCode) throws SQLException {
        deleteByCode("equipment", "equipment_code", equipmentCode);
    }

    public static String[][] getEquipmentRows(String search, String category, String condition, int page, int pageSize) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT equipment_code,"
          + " equipment_name,"
          + " category,"
          + " quantity,"
          + " `condition`,"
          + " next_maintenance"
          + " FROM equipment"
          + " WHERE 1=1"
        );
        List<String> params = new ArrayList<>();

        if (search != null && !search.isBlank()) {
            sql.append(" AND (LOWER(equipment_code) LIKE ? OR LOWER(equipment_name) LIKE ? OR LOWER(category) LIKE ?)");
            String like = "%" + search.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (category != null && !category.isBlank() && !"All Types".equalsIgnoreCase(category)) {
            sql.append(" AND LOWER(category) = LOWER(?)");
            params.add(category);
        }
        if (condition != null && !condition.isBlank() && !"All Conditions".equalsIgnoreCase(condition)) {
            sql.append(" AND LOWER(`condition`) = LOWER(?)");
            params.add(condition);
        }

        sql.append(" ORDER BY equipment_id DESC LIMIT ? OFFSET ?");
        int offset = Math.max(0, (page - 1) * pageSize);

        return queryRows(sql.toString(), statement -> {
            int index = 1;
            for (String param : params) {
                statement.setString(index++, param);
            }
            statement.setInt(index++, pageSize);
            statement.setInt(index, offset);
        }, resultSet -> new String[] {
            resultSet.getString("equipment_code"),
            resultSet.getString("equipment_name"),
            resultSet.getString("category"),
            String.valueOf(resultSet.getInt("quantity")),
            resultSet.getString("condition"),
            resultSet.getDate("next_maintenance") == null ? "" : String.valueOf(resultSet.getDate("next_maintenance"))
        });
    }

    public static long getEquipmentCount(String search, String category, String condition) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM equipment WHERE 1=1");
        List<String> params = new ArrayList<>();

        if (search != null && !search.isBlank()) {
            sql.append(" AND (LOWER(equipment_code) LIKE ? OR LOWER(equipment_name) LIKE ? OR LOWER(category) LIKE ?)");
            String like = "%" + search.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (category != null && !category.isBlank() && !"All Types".equalsIgnoreCase(category)) {
            sql.append(" AND LOWER(category) = LOWER(?)");
            params.add(category);
        }
        if (condition != null && !condition.isBlank() && !"All Conditions".equalsIgnoreCase(condition)) {
            sql.append(" AND LOWER(`condition`) = LOWER(?)");
            params.add(condition);
        }

        return count(sql.toString(), statement -> {
            int index = 1;
            for (String param : params) {
                statement.setString(index++, param);
            }
        });
    }

    public static MemberPaymentInfo findMemberForPayment(String query) throws SQLException {
        String sql = """
            SELECT member_id,
                   member_code,
                   CONCAT(first_name, ' ', last_name) AS full_name,
                   membership_type,
                   status,
                   membership_end_date
            FROM members
            WHERE member_code = ?
               OR CONCAT(first_name, ' ', last_name) LIKE ?
               OR first_name LIKE ?
               OR last_name LIKE ?
            ORDER BY member_id DESC
            LIMIT 1
            """;
        String value = required(query, "Member search");
        String likeValue = "%" + value + "%";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, value);
            statement.setString(2, likeValue);
            statement.setString(3, likeValue);
            statement.setString(4, likeValue);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new SQLException("Member not found.");
                }
                String plan = resultSet.getString("membership_type");
                Date dueDate = resultSet.getDate("membership_end_date");
                return new MemberPaymentInfo(
                    resultSet.getInt("member_id"),
                    resultSet.getString("member_code"),
                    resultSet.getString("full_name"),
                    plan,
                    resultSet.getString("status"),
                    dueDate == null ? null : dueDate.toLocalDate(),
                    membershipAmount(plan)
                );
            }
        }
    }

    public static void recordPayment(
        String memberQuery,
        String amount,
        String method,
        String reference,
        String notes
    ) throws SQLException {
        MemberPaymentInfo member = findMemberForPayment(memberQuery);
        String sql = """
            INSERT INTO payments (
                member_id, payment_date, amount, payment_method,
                transaction_ref, description, status, notes
            )
            VALUES (?, CURDATE(), ?, ?, ?, ?, 'Completed', ?)
            """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, member.memberId());
            statement.setBigDecimal(2, parseMoney(amount));
            statement.setString(3, normalizePaymentMethod(method));
            statement.setString(4, emptyToNull(reference));
            statement.setString(5, "Membership payment for " + member.plan());
            statement.setString(6, emptyToNull(notes));
            statement.executeUpdate();
        }
    }

    public static String[][] getPaymentRows() throws SQLException {
        String sql = """
            SELECT CONCAT(m.first_name, ' ', m.last_name) AS member_name,
                   p.amount,
                   p.payment_method,
                   p.payment_date,
                   p.status
            FROM payments p
            JOIN members m ON m.member_id = p.member_id
            ORDER BY p.payment_date DESC, p.payment_id DESC
            LIMIT 100
            """;
        return queryRows(sql, resultSet -> new String[] {
            resultSet.getString("member_name"),
            money(resultSet.getBigDecimal("amount")),
            resultSet.getString("payment_method"),
            String.valueOf(resultSet.getDate("payment_date")),
            paymentStatusLabel(resultSet.getString("status"))
        });
    }

    public static String[] getPaymentStats() throws SQLException {
        return new String[] {
            money(sum("SELECT COALESCE(SUM(amount), 0) FROM payments WHERE payment_date = CURDATE() AND status = 'Completed'")),
            String.valueOf(count("SELECT COUNT(*) FROM members WHERE status = 'Expired' OR membership_end_date < CURDATE()")),
            String.valueOf(count("SELECT COUNT(*) FROM payments WHERE status = 'Pending'")),
            String.valueOf(count("SELECT COUNT(*) FROM payments WHERE status = 'Completed' AND YEAR(payment_date) = YEAR(CURDATE()) AND MONTH(payment_date) = MONTH(CURDATE())"))
        };
    }

    public static List<Product> getPOSProducts() throws SQLException {
        String sql = """
            SELECT inventory_id, item_code, item_name, category, quantity, unit_price
            FROM inventory
            WHERE quantity > 0
            ORDER BY item_name
            """;
        List<Product> products = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                products.add(new Product(
                    resultSet.getInt("inventory_id"),
                    resultSet.getString("item_code"),
                    resultSet.getString("item_name"),
                    resultSet.getString("category"),
                    resultSet.getInt("quantity"),
                    resultSet.getBigDecimal("unit_price")
                ));
            }
        }
        return products;
    }

    public static void processSale(List<SaleItem> items, String paymentMethod) throws SQLException {
        if (items == null || items.isEmpty()) {
            throw new SQLException("Cart is empty.");
        }

        BigDecimal total = BigDecimal.ZERO;
        for (SaleItem item : items) {
            total = total.add(item.subtotal());
        }

        String transactionSql = """
            INSERT INTO pos_transactions (
                total_amount, discount, final_amount, payment_method, status
            )
            VALUES (?, 0, ?, ?, 'Completed')
            """;
        String itemSql = """
            INSERT INTO pos_transaction_items (
                transaction_id, inventory_id, item_name, quantity, unit_price, subtotal
            )
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        String stockSql = """
            UPDATE inventory
            SET quantity = quantity - ?,
                status = CASE
                    WHEN quantity - ? <= 0 THEN 'Out of Stock'
                    WHEN quantity - ? <= reorder_level THEN 'Low Stock'
                    ELSE 'In Stock'
                END
            WHERE inventory_id = ? AND quantity >= ?
            """;

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement transaction = connection.prepareStatement(transactionSql, Statement.RETURN_GENERATED_KEYS)) {
                transaction.setBigDecimal(1, total);
                transaction.setBigDecimal(2, total);
                transaction.setString(3, normalizePaymentMethod(paymentMethod));
                transaction.executeUpdate();

                int transactionId;
                try (ResultSet keys = transaction.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Could not create sale transaction.");
                    }
                    transactionId = keys.getInt(1);
                }

                try (PreparedStatement itemStatement = connection.prepareStatement(itemSql);
                     PreparedStatement stockStatement = connection.prepareStatement(stockSql)) {
                    for (SaleItem item : items) {
                        itemStatement.setInt(1, transactionId);
                        itemStatement.setInt(2, item.inventoryId());
                        itemStatement.setString(3, item.itemName());
                        itemStatement.setInt(4, item.quantity());
                        itemStatement.setBigDecimal(5, item.unitPrice());
                        itemStatement.setBigDecimal(6, item.subtotal());
                        itemStatement.addBatch();

                        stockStatement.setInt(1, item.quantity());
                        stockStatement.setInt(2, item.quantity());
                        stockStatement.setInt(3, item.quantity());
                        stockStatement.setInt(4, item.inventoryId());
                        stockStatement.setInt(5, item.quantity());
                        int updated = stockStatement.executeUpdate();
                        if (updated == 0) {
                            throw new SQLException("Not enough stock for " + item.itemName() + ".");
                        }
                    }
                    itemStatement.executeBatch();
                }

                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public static String[] getDashboardStats() throws SQLException {
        BigDecimal revenueToday = sum("""
            SELECT COALESCE((SELECT SUM(amount) FROM payments WHERE payment_date = CURDATE() AND status = 'Completed'), 0)
                 + COALESCE((SELECT SUM(final_amount) FROM pos_transactions WHERE DATE(transaction_date) = CURDATE() AND status = 'Completed'), 0)
            """);
        return new String[] {
            String.valueOf(count("SELECT COUNT(*) FROM members")),
            money(revenueToday),
            String.valueOf(count("SELECT COUNT(*) FROM inventory WHERE quantity <= reorder_level")),
            String.valueOf(count("SELECT COUNT(*) FROM equipment WHERE `condition` IN ('Maintenance', 'Broken', 'Fair')"))
        };
    }

    public static String[][] getRecentMembers() throws SQLException {
        String sql = """
            SELECT member_code,
                   CONCAT(first_name, ' ', last_name) AS full_name,
                   membership_type,
                   status
            FROM members
            ORDER BY created_at DESC, member_id DESC
            LIMIT 5
            """;
        return queryRows(sql, resultSet -> new String[] {
            resultSet.getString("member_code"),
            resultSet.getString("full_name"),
            resultSet.getString("membership_type"),
            resultSet.getString("status")
        });
    }

    public static String[][] getRecentPayments() throws SQLException {
        String sql = """
            SELECT CONCAT(m.first_name, ' ', m.last_name) AS member_name,
                   p.amount,
                   p.payment_method,
                   p.payment_date,
                   p.status
            FROM payments p
            JOIN members m ON m.member_id = p.member_id
            ORDER BY p.created_at DESC, p.payment_id DESC
            LIMIT 5
            """;
        return queryRows(sql, resultSet -> new String[] {
            resultSet.getString("member_name"),
            money(resultSet.getBigDecimal("amount")),
            resultSet.getString("payment_method"),
            String.valueOf(resultSet.getDate("payment_date")),
            paymentStatusLabel(resultSet.getString("status"))
        });
    }

    public static String[][] getQuickStats() throws SQLException {
        return new String[][] {
            {"Active Members", String.valueOf(count("SELECT COUNT(*) FROM members WHERE status = 'Active'")), "#e63946"},
            {"Expired Members", String.valueOf(count("SELECT COUNT(*) FROM members WHERE status = 'Expired' OR membership_end_date < CURDATE()")), "#ff9800"},
            {"POS Sales Today", money(sum("SELECT COALESCE(SUM(final_amount), 0) FROM pos_transactions WHERE DATE(transaction_date) = CURDATE()")), "#4caf50"},
            {"Equipment OK", String.valueOf(count("SELECT COUNT(*) FROM equipment WHERE `condition` = 'Good'")), "#4caf50"},
            {"Under Maintenance", String.valueOf(count("SELECT COUNT(*) FROM equipment WHERE `condition` = 'Maintenance'")), "#ff9800"},
            {"Low Stock Alerts", String.valueOf(count("SELECT COUNT(*) FROM inventory WHERE quantity <= reorder_level")), "#e63946"}
        };
    }

    public static String[][] getSalesReportRows() throws SQLException {
        String sql = """
            SELECT DATE(t.transaction_date) AS sale_date,
                   i.item_name,
                   i.quantity,
                   i.unit_price,
                   i.subtotal,
                   t.payment_method
            FROM pos_transaction_items i
            JOIN pos_transactions t ON t.transaction_id = i.transaction_id
            ORDER BY t.transaction_date DESC, i.transaction_item_id DESC
            LIMIT 100
            """;
        return queryRows(sql, resultSet -> new String[] {
            String.valueOf(resultSet.getDate("sale_date")),
            resultSet.getString("item_name"),
            String.valueOf(resultSet.getInt("quantity")),
            money(resultSet.getBigDecimal("unit_price")),
            money(resultSet.getBigDecimal("subtotal")),
            resultSet.getString("payment_method")
        });
    }

    public static String[] getSalesReportStats() throws SQLException {
        String topProduct = scalar("""
            SELECT item_name
            FROM pos_transaction_items
            GROUP BY item_name
            ORDER BY SUM(quantity) DESC
            LIMIT 1
            """, "N/A");
        return new String[] {
            money(sum("SELECT COALESCE(SUM(final_amount), 0) FROM pos_transactions WHERE status = 'Completed'")),
            String.valueOf(count("SELECT COUNT(*) FROM pos_transactions WHERE status = 'Completed'")),
            topProduct,
            money(sum("SELECT COALESCE(AVG(daily_total), 0) FROM (SELECT DATE(transaction_date), SUM(final_amount) AS daily_total FROM pos_transactions WHERE status = 'Completed' GROUP BY DATE(transaction_date)) daily_sales"))
        };
    }

    public static String[][] getPaymentReportRows() throws SQLException {
        String sql = """
            SELECT CONCAT(m.first_name, ' ', m.last_name) AS member_name,
                   m.membership_type,
                   p.amount,
                   p.payment_method,
                   p.payment_date,
                   p.status
            FROM payments p
            JOIN members m ON m.member_id = p.member_id
            ORDER BY p.payment_date DESC, p.payment_id DESC
            LIMIT 100
            """;
        return queryRows(sql, resultSet -> new String[] {
            resultSet.getString("member_name"),
            resultSet.getString("membership_type"),
            money(resultSet.getBigDecimal("amount")),
            resultSet.getString("payment_method"),
            String.valueOf(resultSet.getDate("payment_date")),
            paymentStatusLabel(resultSet.getString("status"))
        });
    }

    public static void updateUserProfile(
        String username,
        String firstName,
        String lastName,
        String email,
        String phone,
        String role
    ) throws SQLException {
        String sql = """
            UPDATE users
            SET first_name = ?,
                last_name = ?,
                email = ?,
                phone = ?,
                role = ?
            WHERE username = ?
            """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, required(firstName, "First name"));
            statement.setString(2, required(lastName, "Last name"));
            statement.setString(3, emptyToNull(email));
            statement.setString(4, emptyToNull(phone));
            statement.setString(5, normalizeUserRole(role));
            statement.setString(6, required(username, "Username"));
            if (statement.executeUpdate() == 0) {
                throw new SQLException("User not found.");
            }
        }
    }

    public static void changePassword(String username, String currentPassword, String newPassword) throws SQLException {
        if (!newPassword.equals(required(newPassword, "New password"))) {
            throw new SQLException("New password is required.");
        }
        String sql = "UPDATE users SET password = ? WHERE username = ? AND password = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, newPassword);
            statement.setString(2, required(username, "Username"));
            statement.setString(3, required(currentPassword, "Current password"));
            if (statement.executeUpdate() == 0) {
                throw new SQLException("Current password is incorrect.");
            }
        }
    }

    public static String money(BigDecimal value) {
        BigDecimal safeValue = value == null ? BigDecimal.ZERO : value;
        return "\u20B1" + safeValue.stripTrailingZeros().toPlainString();
    }

    public static BigDecimal parseMoney(String value) throws SQLException {
        if (value == null || value.isBlank()) {
            throw new SQLException("Amount is required.");
        }
        String normalized = value.replace("\u20B1", "")
            .replace("PHP", "")
            .replace(",", "")
            .trim();
        try {
            return new BigDecimal(normalized);
        } catch (NumberFormatException e) {
            throw new SQLException("Invalid amount: " + value);
        }
    }

    private static String[][] queryRows(String sql, RowReader reader) throws SQLException {
        List<String[]> rows = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                rows.add(reader.read(resultSet));
            }
        }
        return rows.toArray(String[][]::new);
    }

    private static String[][] queryRows(String sql, ParameterSetter setter, RowReader reader) throws SQLException {
        List<String[]> rows = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setter.setParameters(statement);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    rows.add(reader.read(resultSet));
                }
            }
        }
        return rows.toArray(String[][]::new);
    }

    private static long count(String sql) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? resultSet.getLong(1) : 0;
        }
    }

    private static long count(String sql, ParameterSetter setter) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setter.setParameters(statement);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getLong(1) : 0;
            }
        }
    }

    private static BigDecimal sum(String sql) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? resultSet.getBigDecimal(1) : BigDecimal.ZERO;
        }
    }

    private static String scalar(String sql, String fallback) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                String value = resultSet.getString(1);
                return value == null || value.isBlank() ? fallback : value;
            }
            return fallback;
        }
    }

    private static String nextCode(String table, String column, String prefix, int width) throws SQLException {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(" + column + ", ?) AS UNSIGNED)), 0) + 1 FROM " + table + " WHERE " + column + " LIKE ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, prefix.length() + 1);
            statement.setString(2, prefix + "%");
            try (ResultSet resultSet = statement.executeQuery()) {
                int nextNumber = resultSet.next() ? resultSet.getInt(1) : 1;
                return prefix + String.format("%0" + width + "d", nextNumber);
            }
        }
    }

    private static void deleteByCode(String table, String column, String code) throws SQLException {
        String sql = "DELETE FROM " + table + " WHERE " + column + " = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, code);
            statement.executeUpdate();
        }
    }

    private static String required(String value, String fieldName) throws SQLException {
        if (value == null || value.isBlank()) {
            throw new SQLException(fieldName + " is required.");
        }
        return value.trim();
    }

    private static String emptyToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static int parseInt(String value, String fieldName) throws SQLException {
        try {
            return Integer.parseInt(required(value, fieldName));
        } catch (NumberFormatException e) {
            throw new SQLException(fieldName + " must be a whole number.");
        }
    }

    private static int parseOptionalInt(String value, int fallback) throws SQLException {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return parseInt(value, "Reorder level");
    }

    private static void setOptionalDate(PreparedStatement statement, int index, String value) throws SQLException {
        if (value == null || value.isBlank()) {
            statement.setDate(index, null);
            return;
        }
        try {
            statement.setDate(index, Date.valueOf(LocalDate.parse(value.trim())));
        } catch (RuntimeException e) {
            throw new SQLException("Invalid date. Use YYYY-MM-DD.");
        }
    }

    private static String normalizeGender(String value) {
        if (value == null) {
            return "M";
        }
        String normalized = value.trim().toLowerCase();
        if (normalized.startsWith("f")) {
            return "F";
        }
        if (normalized.startsWith("o")) {
            return "Other";
        }
        return "M";
    }

    private static String normalizeMembershipPlan(String value) {
        if (value == null || value.isBlank()) {
            return "Monthly";
        }
        return switch (value.trim().toLowerCase()) {
            case "daily" -> "Daily";
            case "quarterly" -> "Quarterly";
            case "yearly" -> "Yearly";
            case "per session", "per-session", "session" -> "Per Session";
            default -> "Monthly";
        };
    }

    private static LocalDate membershipEndDate(LocalDate startDate, String plan) {
        return switch (plan) {
            case "Daily" -> startDate.plusDays(1);
            case "Quarterly" -> startDate.plusMonths(3);
            case "Yearly" -> startDate.plusYears(1);
            case "Per Session" -> startDate;
            default -> startDate.plusMonths(1);
        };
    }

    private static BigDecimal membershipAmount(String plan) {
        return switch (normalizeMembershipPlan(plan)) {
            case "Daily" -> BigDecimal.valueOf(100);
            case "Quarterly" -> BigDecimal.valueOf(2200);
            case "Yearly" -> BigDecimal.valueOf(8000);
            case "Per Session" -> BigDecimal.valueOf(50);
            default -> BigDecimal.valueOf(800);
        };
    }

    private static String normalizeInventoryCategory(String value) {
        if (value == null || value.isBlank()) {
            return "Other";
        }
        return switch (value.trim().toLowerCase()) {
            case "supplements" -> "Supplements";
            case "drinks" -> "Drinks";
            case "accessories" -> "Accessories";
            case "equipment" -> "Equipment";
            case "snacks" -> "Snacks";
            default -> "Other";
        };
    }

    private static String normalizeEquipmentCategory(String value) {
        if (value == null || value.isBlank()) {
            return "Other";
        }
        return switch (value.trim().toLowerCase()) {
            case "cardio" -> "Cardio";
            case "strength" -> "Strength";
            case "bodyweight" -> "Bodyweight";
            case "flexibility" -> "Flexibility";
            default -> "Other";
        };
    }

    private static String normalizeEquipmentCondition(String value) {
        if (value == null || value.isBlank()) {
            return "Good";
        }
        return switch (value.trim().toLowerCase()) {
            case "fair", "poor" -> "Fair";
            case "maintenance" -> "Maintenance";
            case "broken" -> "Broken";
            default -> "Good";
        };
    }

    private static String stockStatus(int quantity, int reorderLevel) {
        if (quantity <= 0) {
            return "Out of Stock";
        }
        if (quantity <= reorderLevel) {
            return "Low Stock";
        }
        return "In Stock";
    }

    private static String normalizePaymentMethod(String value) {
        if (value == null || value.isBlank()) {
            return "Cash";
        }
        String normalized = value.trim().toLowerCase();
        if (normalized.contains("gcash")) {
            return "GCash";
        }
        if (normalized.contains("bank")) {
            return "Bank Transfer";
        }
        if (normalized.contains("credit")) {
            return "Credit Card";
        }
        return "Cash";
    }

    private static String normalizeUserRole(String value) {
        if (value == null || value.isBlank()) {
            return "staff";
        }
        return switch (value.trim().toLowerCase()) {
            case "admin", "administrator", "system administrator" -> "admin";
            case "trainer" -> "trainer";
            default -> "staff";
        };
    }

    private static String paymentStatusLabel(String status) {
        if ("Completed".equalsIgnoreCase(status)) {
            return "Paid";
        }
        return status == null || status.isBlank() ? "Pending" : status;
    }
}
