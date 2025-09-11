package dao;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public abstract class BaseDao<T> {
    protected Connection connection;
    private Class<T> entityClass;

    public BaseDao(Class<T> entityClass) {
        this.entityClass = entityClass;
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection("jdbc:sqlite:basketball_rental.db");
            createTableIfNotExists();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected abstract void createTableIfNotExists() throws SQLException;
    public abstract void add(T entity) throws SQLException;
    public abstract void update(T entity) throws SQLException;
    public abstract void delete(int id) throws SQLException;
    public abstract T getById(int id) throws SQLException;
    public abstract List<T> getAll() throws SQLException;

    protected void closeResources(ResultSet rs, PreparedStatement stmt) {
        try {
            if (rs != null) {
                rs.close();
            }
            if (stmt != null) {
                stmt.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 修复：正确的日期转换方法
    protected Date sqlDateToUtilDate(java.sql.Date sqlDate) {
        return sqlDate != null ? new Date(sqlDate.getTime()) : null;
    }

    protected java.sql.Date utilDateToSqlDate(Date utilDate) {
        return utilDate != null ? new java.sql.Date(utilDate.getTime()) : null;
    }

    // 新增：处理 Timestamp 转换（用于包含时间的字段）
    protected Timestamp utilDateToTimestamp(Date utilDate) {
        return utilDate != null ? new Timestamp(utilDate.getTime()) : null;
    }

    protected Date timestampToUtilDate(Timestamp timestamp) {
        return timestamp != null ? new Date(timestamp.getTime()) : null;
    }

}
