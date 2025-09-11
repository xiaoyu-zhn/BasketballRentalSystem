package dao;
import model.BasketballMachine;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BasketballMachineDao extends BaseDao<BasketballMachine> {
    public BasketballMachineDao() {
        super(BasketballMachine.class);
    }

    @Override
    protected void createTableIfNotExists() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS basketball_machine (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "model TEXT NOT NULL, " +
                "is_available INTEGER NOT NULL, " +
                "price_per_hour REAL NOT NULL, " +
                "last_maintenance_date TEXT, " +
                "usage_count INTEGER NOT NULL)";
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        }
    }

    @Override
    public void add(BasketballMachine machine) throws SQLException {
        String sql = "INSERT INTO basketball_machine (model, is_available, price_per_hour, last_maintenance_date, usage_count) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, machine.getModel());
            stmt.setBoolean(2, machine.isAvailable());
            stmt.setDouble(3, machine.getPricePerHour());
            // 修复：正确处理日期字段
            if (machine.getLastMaintenanceDate() != null) {
                stmt.setString(4, new java.sql.Date(machine.getLastMaintenanceDate().getTime()).toString());
            } else {
                stmt.setNull(4, Types.VARCHAR);
            }

            stmt.setInt(5, machine.getUsageCount());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    machine.setId(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public void update(BasketballMachine machine) throws SQLException {
        String sql = "UPDATE basketball_machine SET model = ?, is_available = ?, price_per_hour = ?, " +
                "last_maintenance_date = ?, usage_count = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, machine.getModel());
            stmt.setBoolean(2, machine.isAvailable());
            stmt.setDouble(3, machine.getPricePerHour());
            // 修复：正确处理日期字段
            if (machine.getLastMaintenanceDate() != null) {
                stmt.setString(4, new java.sql.Date(machine.getLastMaintenanceDate().getTime()).toString());
            } else {
                stmt.setNull(4, Types.VARCHAR);
            }
            stmt.setInt(5, machine.getUsageCount());
            stmt.setInt(6, machine.getId());

            stmt.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM basketball_machine WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    @Override
    public BasketballMachine getById(int id) throws SQLException {
        String sql = "SELECT * FROM basketball_machine WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    BasketballMachine machine = new BasketballMachine();
                    machine.setId(rs.getInt("id"));
                    machine.setModel(rs.getString("model"));
                    machine.setAvailable(rs.getBoolean("is_available"));
                    machine.setPricePerHour(rs.getDouble("price_per_hour"));

                    // 修复：正确处理日期字段
                    String dateStr = rs.getString("last_maintenance_date");
                    if (dateStr != null && !dateStr.isEmpty()) {
                        machine.setLastMaintenanceDate(java.sql.Date.valueOf(dateStr));
                    }
                    machine.setUsageCount(rs.getInt("usage_count"));
                    return machine;
                }
            }
        }
        return null;
    }

    @Override
    public List<BasketballMachine> getAll() throws SQLException {
        List<BasketballMachine> machines = new ArrayList<>();
        String sql = "SELECT * FROM basketball_machine";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                BasketballMachine machine = new BasketballMachine();
                machine.setId(rs.getInt("id"));
                machine.setModel(rs.getString("model"));
                machine.setAvailable(rs.getBoolean("is_available"));
                machine.setPricePerHour(rs.getDouble("price_per_hour"));

                // 修复：正确处理日期字段
                String dateStr = rs.getString("last_maintenance_date");
                if (dateStr != null && !dateStr.isEmpty()) {
                    machine.setLastMaintenanceDate(java.sql.Date.valueOf(dateStr));
                }
                machine.setUsageCount(rs.getInt("usage_count"));
                machines.add(machine);
            }
        }
        return machines;
    }

    public List<BasketballMachine> getAvailableMachines() throws SQLException {
        List<BasketballMachine> machines = new ArrayList<>();
        String sql = "SELECT * FROM basketball_machine WHERE is_available = 1";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                BasketballMachine machine = new BasketballMachine();
                machine.setId(rs.getInt("id"));
                machine.setModel(rs.getString("model"));
                machine.setAvailable(rs.getBoolean("is_available"));
                machine.setPricePerHour(rs.getDouble("price_per_hour"));

                // 修复：正确处理日期字段123
                String dateStr = rs.getString("last_maintenance_date");
                if (dateStr != null && !dateStr.isEmpty()) {
                    machine.setLastMaintenanceDate(java.sql.Date.valueOf(dateStr));
                }
                machine.setUsageCount(rs.getInt("usage_count"));
                machines.add(machine);
            }
        }
        return machines;
    }
}


