package dao;

import model.RentalRecord;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class RentalRecordDao extends BaseDao<RentalRecord> {
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public RentalRecordDao() {
        super(RentalRecord.class);
    }

    @Override
    protected void createTableIfNotExists() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS rental_record (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL, " +
                "machine_id INTEGER NOT NULL, " +
                "start_time TEXT NOT NULL, " +
                "end_time TEXT, " +
                "total_cost REAL, " +
                "is_paid INTEGER NOT NULL, " +
                "FOREIGN KEY(user_id) REFERENCES user(id), " +
                "FOREIGN KEY(machine_id) REFERENCES basketball_machine(id))";
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        }
    }

    @Override
    public void add(RentalRecord record) throws SQLException {
        String sql = "INSERT INTO rental_record (user_id, machine_id, start_time, end_time, total_cost, is_paid) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, record.getUserId());
            stmt.setInt(2, record.getMachineId());
            stmt.setString(3, DATE_FORMAT.format(record.getStartTime()));
            stmt.setString(4, record.getEndTime() != null ? DATE_FORMAT.format(record.getEndTime()) : null);
            stmt.setDouble(5, record.getTotalCost());
            stmt.setBoolean(6, record.isPaid());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    record.setId(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public void update(RentalRecord record) throws SQLException {
        String sql = "UPDATE rental_record SET user_id = ?, machine_id = ?, start_time = ?, " +
                "end_time = ?, total_cost = ?, is_paid = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, record.getUserId());
            stmt.setInt(2, record.getMachineId());
            stmt.setString(3, DATE_FORMAT.format(record.getStartTime()));
            stmt.setString(4, record.getEndTime() != null ? DATE_FORMAT.format(record.getEndTime()) : null);
            stmt.setDouble(5, record.getTotalCost());
            stmt.setBoolean(6, record.isPaid());
            stmt.setInt(7, record.getId());

            stmt.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM rental_record WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    @Override
    public RentalRecord getById(int id) throws SQLException {
        String sql = "SELECT * FROM rental_record WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return parseRentalRecord(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<RentalRecord> getAll() throws SQLException {
        List<RentalRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM rental_record";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                records.add(parseRentalRecord(rs));
            }
        }
        return records;
    }

    public List<RentalRecord> getRecordsByUserId(int userId) throws SQLException {
        List<RentalRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM rental_record WHERE user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    records.add(parseRentalRecord(rs));
                }
            }
        }
        return records;
    }

    public List<RentalRecord> getActiveRecords() throws SQLException {
        List<RentalRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM rental_record WHERE end_time IS NULL";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                records.add(parseRentalRecord(rs));
            }
        }
        return records;
    }

    private RentalRecord parseRentalRecord(ResultSet rs) throws SQLException {
        try {
            RentalRecord record = new RentalRecord();
            record.setId(rs.getInt("id"));
            record.setUserId(rs.getInt("user_id"));
            record.setMachineId(rs.getInt("machine_id"));

            // 解析时间
            String startTimeStr = rs.getString("start_time");
            if (startTimeStr != null) {
                record.setStartTime(DATE_FORMAT.parse(startTimeStr));
            }

            String endTimeStr = rs.getString("end_time");
            if (endTimeStr != null) {
                record.setEndTime(DATE_FORMAT.parse(endTimeStr));
            }

            record.setTotalCost(rs.getDouble("total_cost"));
            record.setPaid(rs.getBoolean("is_paid"));
            return record;
        } catch (Exception e) {
            throw new SQLException("解析租借记录时出错: " + e.getMessage());
        }
    }
}