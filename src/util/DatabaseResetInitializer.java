package util;

import dao.BasketballMachineDao;
import dao.UserDao;
import dao.RentalRecordDao;
import model.BasketballMachine;
import model.User;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.Arrays;
import java.util.List;

public class DatabaseResetInitializer {

    /**
     * 完全重置数据库并初始化数据
     */
    public static void resetAndInitializeDatabase() {
        System.out.println("🚀 开始重置并初始化数据库...");

        try {
            // 1. 首先删除整个数据库文件
            deleteDatabaseFile();

            // 2. 重新创建数据库表结构
            createDatabaseTables();

            // 3. 初始化篮球机数据
            initializeBasketballMachines();

            // 4. 初始化演示用户（可选）
            initializeDemoUsers();

            System.out.println("✅ 数据库重置并初始化完成！");

        } catch (Exception e) {
            System.err.println("❌ 数据库重置失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 删除现有的数据库文件
     */
    private static void deleteDatabaseFile() {
        try {
            String dbPath = System.getProperty("user.dir") + "/basketball_rental.db";
            java.io.File dbFile = new java.io.File(dbPath);

            if (dbFile.exists()) {
                if (dbFile.delete()) {
                    System.out.println("🗑️ 已删除旧数据库文件: " + dbPath);
                } else {
                    System.out.println("⚠️ 无法删除数据库文件，可能正在被使用");
                }
            } else {
                System.out.println("📝 没有找到现有的数据库文件，将创建新数据库");
            }

        } catch (Exception e) {
            System.err.println("删除数据库文件时出错: " + e.getMessage());
        }
    }

    /**
     * 创建所有数据库表
     */
    private static void createDatabaseTables() {
        System.out.println("🛠️ 创建数据库表结构...");

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:basketball_rental.db");
             Statement stmt = conn.createStatement()) {

            // 创建用户表
            String createUserTable = "CREATE TABLE user (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL, " +
                    "phone TEXT NOT NULL UNIQUE, " +
                    "balance REAL NOT NULL DEFAULT 0.0, " +
                    "password TEXT NOT NULL" +
                    ")";
            stmt.execute(createUserTable);

            // 创建篮球机表
            String createMachineTable = "CREATE TABLE basketball_machine (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "model TEXT NOT NULL, " +
                    "is_available INTEGER NOT NULL DEFAULT 1, " +
                    "price_per_hour REAL NOT NULL, " +
                    "last_maintenance_date TEXT, " +
                    "usage_count INTEGER NOT NULL DEFAULT 0" +
                    ")";
            stmt.execute(createMachineTable);

            // 创建租借记录表
            String createRecordTable = "CREATE TABLE rental_record (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "user_id INTEGER NOT NULL, " +
                    "machine_id INTEGER NOT NULL, " +
                    "start_time TEXT NOT NULL, " +
                    "end_time TEXT, " +
                    "total_cost REAL, " +
                    "is_paid INTEGER NOT NULL DEFAULT 0, " +
                    "FOREIGN KEY(user_id) REFERENCES user(id), " +
                    "FOREIGN KEY(machine_id) REFERENCES basketball_machine(id)" +
                    ")";
            stmt.execute(createRecordTable);

            System.out.println("✅ 数据库表创建完成");

        } catch (Exception e) {
            System.err.println("创建数据库表时出错: " + e.getMessage());
            throw new RuntimeException("数据库表创建失败", e);
        }
    }

    /**
     * 初始化篮球机数据
     */
    private static void initializeBasketballMachines() {
        System.out.println("🏀 初始化篮球机数据...");

        BasketballMachineDao machineDao = new BasketballMachineDao();

        // 创建多种类型的篮球机
        List<BasketballMachine> machines = Arrays.asList(
                createBasketballMachine("NBA专业比赛款", 80.0, true),
                createBasketballMachine("CBA标准训练款", 60.0, true),
                createBasketballMachine("大学生练习款", 45.0, true),
                createBasketballMachine("青少年入门款", 35.0, true),
                createBasketballMachine("儿童娱乐款", 25.0, true),
                createBasketballMachine("VIP豪华款", 100.0, false),  // 暂不可用
                createBasketballMachine("国际比赛标准款", 90.0, true),
                createBasketballMachine("经济实惠款", 30.0, true)
        );

        int successCount = 0;
        for (BasketballMachine machine : machines) {
            try {
                machineDao.add(machine);
                successCount++;
                System.out.println("   ✅ 添加: " + machine.getModel() + " - ¥" + machine.getPricePerHour() + "/小时");
            } catch (Exception e) {
                System.err.println("   ❌ 添加失败: " + machine.getModel() + " - " + e.getMessage());
            }
        }

        System.out.println("✅ 篮球机初始化完成: " + successCount + "/" + machines.size() + " 台");
    }

    /**
     * 创建篮球机对象辅助方法
     */
    private static BasketballMachine createBasketballMachine(String model, double price, boolean available) {
        BasketballMachine machine = new BasketballMachine(model, price);
        machine.setAvailable(available);
        machine.setLastMaintenanceDate(new java.util.Date());
        return machine;
    }

    /**
     * 初始化演示用户数据（可选）
     */
    private static void initializeDemoUsers() {
        System.out.println("👥 初始化演示用户数据...");

        UserDao userDao = new UserDao();

        List<User> demoUsers = Arrays.asList(
                createUser("管理员", "admin@example.com", "admin123", 1000.0),
                createUser("测试用户1", "user1@example.com", "123456", 500.0),
                createUser("测试用户2", "user2@example.com", "123456", 300.0),
                createUser("VIP用户", "vip@example.com", "vip123", 2000.0)
        );

        int successCount = 0;
        for (User user : demoUsers) {
            try {
                userDao.add(user);
                successCount++;
                System.out.println("   ✅ 添加用户: " + user.getName() + " - 余额: ¥" + user.getBalance());
            } catch (Exception e) {
                System.err.println("   ❌ 添加用户失败: " + user.getName() + " - " + e.getMessage());
            }
        }

        System.out.println("✅ 用户初始化完成: " + successCount + "/" + demoUsers.size() + " 个用户");
    }

    /**
     * 创建用户对象辅助方法
     */
    private static User createUser(String name, String phone, String password, double balance) {
        User user = new User(name, phone, password);
        user.setBalance(balance);
        return user;
    }

    /**
     * 只重置篮球机数据（不删除用户和记录）
     */
    public static void resetOnlyBasketballMachines() {
        System.out.println("🔄 重置篮球机数据...");

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:basketball_rental.db");
             Statement stmt = conn.createStatement()) {

            // 清空篮球机表
            stmt.execute("DELETE FROM basketball_machine");
            stmt.execute("DELETE FROM sqlite_sequence WHERE name='basketball_machine'");

            System.out.println("✅ 已清空篮球机数据");

            // 重新初始化篮球机
            initializeBasketballMachines();

        } catch (Exception e) {
            System.err.println("重置篮球机数据时出错: " + e.getMessage());
        }
    }

    /**
     * 清空所有租借记录
     */
    public static void clearAllRentalRecords() {
        System.out.println("📋 清空所有租借记录...");

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:basketball_rental.db");
             Statement stmt = conn.createStatement()) {

            stmt.execute("DELETE FROM rental_record");
            stmt.execute("DELETE FROM sqlite_sequence WHERE name='rental_record'");

            System.out.println("✅ 所有租借记录已清空");

        } catch (Exception e) {
            System.err.println("清空租借记录时出错: " + e.getMessage());
        }
    }

    /**
     * 主方法 - 用于独立运行初始化
     */
    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("   篮球机租借系统 - 数据库初始化工具");
        System.out.println("==========================================");

        if (args.length > 0 && "reset-only".equals(args[0])) {
            resetOnlyBasketballMachines();
        } else if (args.length > 0 && "clear-records".equals(args[0])) {
            clearAllRentalRecords();
        } else {
            resetAndInitializeDatabase();
        }

        System.out.println("==========================================");
    }
}