import dao.BasketballMachineDao;
import dao.UserDao;
import dao.RentalRecordDao;
import service.RentalService;
import service.UserService;
import util.DatabaseResetInitializer;
import model.User;
import java.util.Scanner;

public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static RentalService rentalService;
    private static UserService userService;
    private static User currentUser = null;

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("       篮球机租借系统 - 启动中");
        System.out.println("==========================================");

        // 1. 检查数据库驱动
        checkDatabaseDriver();

        // 2. 重置并初始化数据库（关键步骤！）
        DatabaseResetInitializer.resetAndInitializeDatabase();

        // 3. 初始化服务
        initializeServices();

        // 4. 显示主菜单
        showMainMenu();
    }

    /**
     * 检查SQLite JDBC驱动是否可用
     */
    private static void checkDatabaseDriver() {
        try {
            Class.forName("org.sqlite.JDBC");
            System.out.println("✅ SQLite JDBC驱动加载成功");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ 错误：找不到SQLite JDBC驱动");
            System.err.println("💡 请从以下地址下载sqlite-jdbc.jar：");
            System.err.println("   https://github.com/xerial/sqlite-jdbc");
            System.err.println("📥 下载后添加到项目的classpath中");
            System.exit(1);
        }
    }

    /**
     * 初始化服务对象
     */
    private static void initializeServices() {
        try {
            rentalService = new RentalService();
            userService = new UserService();
            System.out.println("✅ 服务初始化成功");
        } catch (Exception e) {
            System.err.println("❌ 服务初始化失败: " + e.getMessage());
            System.exit(1);
        }
    }

    /**
     * 显示主菜单
     */
    private static void showMainMenu() {
        while (true) {
            if (currentUser == null) {
                showGuestMenu();
            } else {
                showUserMenu();
            }
        }
    }

    /**
     * 游客菜单（未登录状态）
     */
    private static void showGuestMenu() {
        System.out.println("\n===== 篮球机租借系统 =====");
        System.out.println("1. 用户注册");
        System.out.println("2. 用户登录");
        System.out.println("3. 查看可用篮球机");
        System.out.println("4. 重置数据库（管理员）");
        System.out.println("0. 退出系统");
        System.out.print("请选择: ");

        int choice = getIntInput();

        switch (choice) {
            case 1:
                registerUser();
                break;
            case 2:
                loginUser();
                break;
            case 3:
                showAvailableMachines();
                break;
            case 4:
                resetDatabase();
                break;
            case 0:
                exitSystem();
                break;
            default:
                System.out.println("无效选择，请重新输入！");
        }
    }

    /**
     * 用户菜单（登录状态）
     */
    private static void showUserMenu() {
        System.out.println("\n===== 欢迎, " + currentUser.getName() + " =====");
        System.out.println("1. 查看可用篮球机");
        System.out.println("2. 租借篮球机");
        System.out.println("3. 归还篮球机");
        System.out.println("4. 支付租借费用");
        System.out.println("5. 查看我的租借记录");
        System.out.println("6. 账户充值");
        System.out.println("7. 用户登出");
        System.out.println("0. 退出系统");
        System.out.print("请选择: ");

        int choice = getIntInput();

        switch (choice) {
            case 1:
                showAvailableMachines();
                break;
            case 2:
                rentMachine();
                break;
            case 3:
                returnMachine();
                break;
            case 4:
                payForRental();
                break;
            case 5:
                showUserRecords();
                break;
            case 6:
                rechargeAccount();
                break;
            case 7:
                logoutUser();
                break;
            case 0:
                exitSystem();
                break;
            default:
                System.out.println("无效选择，请重新输入！");
        }
    }

    // ==================== 具体功能实现 ====================

    /**
     * 用户注册
     */
    private static void registerUser() {
        System.out.println("\n===== 用户注册 =====");
        System.out.print("请输入姓名: ");
        String name = scanner.nextLine();

        System.out.print("请输入手机号: ");
        String phone = scanner.nextLine();

        System.out.print("请输入密码: ");
        String password = scanner.nextLine();

        User user = userService.registerUser(name, phone, password);
        if (user != null) {
            System.out.println("✅ 注册成功！");
            System.out.println("您的用户ID是: " + user.getId());
        } else {
            System.out.println("❌ 注册失败，请重试！");
        }
    }

    /**
     * 用户登录
     */
    private static void loginUser() {
        System.out.println("\n===== 用户登录 =====");
        System.out.print("请输入手机号: ");
        String phone = scanner.nextLine();

        System.out.print("请输入密码: ");
        String password = scanner.nextLine();

        currentUser = userService.login(phone, password);
        if (currentUser != null) {
            System.out.println("✅ 登录成功！欢迎, " + currentUser.getName());
        } else {
            System.out.println("❌ 登录失败，请检查手机号和密码！");
        }
    }

    /**
     * 查看可用篮球机
     */
    private static void showAvailableMachines() {
        System.out.println("\n===== 可用篮球机 =====");
        var machines = rentalService.getAvailableMachines();
        if (machines.isEmpty()) {
            System.out.println("当前没有可用的篮球机");
        } else {
            System.out.println("找到 " + machines.size() + " 台可用篮球机:");
            for (int i = 0; i < machines.size(); i++) {
                System.out.println((i + 1) + ". " + machines.get(i));
            }
        }
    }

    /**
     * 租借篮球机
     */
    private static void rentMachine() {
        System.out.println("\n===== 租借篮球机 =====");
        showAvailableMachines();

        System.out.print("请输入要租借的篮球机ID: ");
        int machineId = getIntInput();

        boolean success = rentalService.rentMachine(currentUser.getId(), machineId);
        System.out.println(success ? "✅ 租借成功！" : "❌ 租借失败，请重试！");
    }

    /**
     * 归还篮球机
     */
    private static void returnMachine() {
        System.out.println("\n===== 归还篮球机 =====");
        var records = rentalService.getUserRecords(currentUser.getId());

        if (records.isEmpty()) {
            System.out.println("您没有租借记录");
            return;
        }

        System.out.println("您的租借记录:");
        records.forEach(System.out::println);

        System.out.print("请输入要归还的记录ID: ");
        int recordId = getIntInput();

        boolean success = rentalService.returnMachine(recordId);
        System.out.println(success ? "✅ 归还成功！" : "❌ 归还失败，请重试！");
    }

    /**
     * 重置数据库（管理员功能）
     */
    private static void resetDatabase() {
        System.out.println("\n⚠️ 警告：这将清空所有数据！");
        System.out.print("确认要重置数据库吗？(y/N): ");
        String confirm = scanner.nextLine();

        if ("y".equalsIgnoreCase(confirm)) {
            DatabaseResetInitializer.resetAndInitializeDatabase();
            System.out.println("✅ 数据库已重置并重新初始化");
        } else {
            System.out.println("操作已取消");
        }
    }

    /**
     * 用户登出
     */
    private static void logoutUser() {
        currentUser = null;
        System.out.println("✅ 登出成功");
    }

    /**
     * 退出系统
     */
    private static void exitSystem() {
        System.out.println("感谢使用篮球机租借系统，再见！");
        System.exit(0);
    }

    /**
     * 获取整数输入
     */
    private static int getIntInput() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("请输入有效的数字！");
            return -1;
        }
    }

    private static void payForRental() {
        System.out.println("\n===== 支付租借费用 =====");

        // 获取用户未支付的租借记录
        var unpaidRecords = rentalService.getUserRecords(currentUser.getId()).stream()
                .filter(record -> !record.isPaid() && record.getEndTime() != null)
                .collect(java.util.stream.Collectors.toList());

        if (unpaidRecords.isEmpty()) {
            System.out.println("您没有待支付的租借记录");
            return;
        }

        System.out.println("您的待支付记录:");
        for (int i = 0; i < unpaidRecords.size(); i++) {
            var record = unpaidRecords.get(i);
            System.out.printf("%d. 记录ID: %d, 篮球机: %d, 费用: ¥%.2f\n",
                    i + 1, record.getId(), record.getMachineId(), record.getTotalCost());
        }

        System.out.print("请输入要支付的记录ID: ");
        int recordId = getIntInput();

        boolean success = rentalService.payForRental(recordId);
        if (success) {
            // 更新用户信息
            currentUser = userService.getUserById(currentUser.getId());
            System.out.println("✅ 支付成功！");
            System.out.println("当前余额: ¥" + currentUser.getBalance());
        } else {
            System.out.println("❌ 支付失败，请检查余额是否充足");
        }
    }

    private static void showUserRecords() {
        System.out.println("\n===== 我的租借记录 =====");

        var records = rentalService.getUserRecords(currentUser.getId());
        if (records.isEmpty()) {
            System.out.println("您还没有租借记录");
            return;
        }

        System.out.println("找到 " + records.size() + " 条租借记录:");
        System.out.println("==================================================================================");
        System.out.printf("%-4s %-8s %-8s %-20s %-20s %-8s %-8s\n",
                "ID", "篮球机", "用户", "开始时间", "结束时间", "费用", "状态");
        System.out.println("==================================================================================");

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm");

        for (var record : records) {
            String endTimeStr = record.getEndTime() != null ? sdf.format(record.getEndTime()) : "进行中";
            String status = record.isPaid() ? "已支付" : "未支付";

            System.out.printf("%-4d %-8d %-8d %-20s %-20s ¥%-7.2f %-8s\n",
                    record.getId(),
                    record.getMachineId(),
                    record.getUserId(),
                    sdf.format(record.getStartTime()),
                    endTimeStr,
                    record.getTotalCost(),
                    status);
        }
    }

    private static void rechargeAccount() {
        System.out.println("\n===== 账户充值 =====");
        System.out.println("当前余额: ¥" + currentUser.getBalance());

        System.out.print("请输入充值金额: ");
        double amount;
        try {
            amount = Double.parseDouble(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("❌ 请输入有效的金额数字");
            return;
        }

        if (amount <= 0) {
            System.out.println("❌ 充值金额必须大于0");
            return;
        }

        boolean success = userService.recharge(currentUser.getId(), amount);
        if (success) {
            // 更新当前用户信息
            currentUser = userService.getUserById(currentUser.getId());
            System.out.println("✅ 充值成功！");
            System.out.println("当前余额: ¥" + currentUser.getBalance());
        } else {
            System.out.println("❌ 充值失败，请重试");
        }
    }
}