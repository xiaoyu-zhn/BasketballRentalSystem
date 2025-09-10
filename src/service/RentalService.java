package service;

import dao.BasketballMachineDao;
import dao.RentalRecordDao;
import dao.UserDao;
import model.BasketballMachine;
import model.RentalRecord;
import model.User;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class RentalService {
    private BasketballMachineDao machineDao;
    private RentalRecordDao recordDao;
    private UserDao userDao;

    public RentalService() {
        this.machineDao = new BasketballMachineDao();
        this.recordDao = new RentalRecordDao();
        this.userDao = new UserDao();
    }

    public List<BasketballMachine> getAvailableMachines() {
        try {
            return machineDao.getAvailableMachines();
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public boolean rentMachine(int userId, int machineId) {
        try {
            // 检查用户是否存在
            User user = userDao.getById(userId);
            if (user == null) {
                System.out.println("用户不存在");
                return false;
            }

            // 检查篮球机是否存在且可用
            BasketballMachine machine = machineDao.getById(machineId);
            if (machine == null) {
                System.out.println("篮球机不存在");
                return false;
            }
            if (!machine.isAvailable()) {
                System.out.println("篮球机已被租用");
                return false;
            }

            // 创建租借记录
            RentalRecord record = new RentalRecord(userId, machineId);
            recordDao.add(record);

            // 更新篮球机状态
            machine.setAvailable(false);
            machineDao.update(machine);

            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean returnMachine(int recordId) {
        try {
            // 获取租借记录
            RentalRecord record = recordDao.getById(recordId);
            if (record == null) {
                System.out.println("租借记录不存在");
                return false;
            }
            if (record.getEndTime() != null) {
                System.out.println("篮球机已归还");
                return false;
            }

            // 获取篮球机信息
            BasketballMachine machine = machineDao.getById(record.getMachineId());
            if (machine == null) {
                System.out.println("篮球机不存在");
                return false;
            }

            // 设置结束时间为当前时间
            record.setEndTime(new Date());

            // 计算费用（按小时计费）
            long durationMillis = record.getEndTime().getTime() - record.getStartTime().getTime();
            double hours = durationMillis / (1000.0 * 60 * 60);
            double cost = Math.ceil(hours) * machine.getPricePerHour(); // 不足1小时按1小时计算
            record.setTotalCost(cost);

            // 更新租借记录
            recordDao.update(record);

            // 更新篮球机状态和使用次数
            machine.setAvailable(true);
            machine.incrementUsageCount();
            machineDao.update(machine);

            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean payForRental(int recordId) {
        try {
            // 获取租借记录
            RentalRecord record = recordDao.getById(recordId);
            if (record == null) {
                System.out.println("租借记录不存在");
                return false;
            }
            if (record.getEndTime() == null) {
                System.out.println("请先归还篮球机");
                return false;
            }
            if (record.isPaid()) {
                System.out.println("该记录已支付");
                return false;
            }

            // 获取用户信息
            User user = userDao.getById(record.getUserId());
            if (user == null) {
                System.out.println("用户不存在");
                return false;
            }

            // 检查余额是否足够
            if (user.getBalance() < record.getTotalCost()) {
                System.out.println("余额不足，请充值");
                return false;
            }

            // 扣除余额
            user.setBalance(user.getBalance() - record.getTotalCost());
            userDao.update(user);

            // 更新支付状态
            record.setPaid(true);
            recordDao.update(record);

            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<RentalRecord> getUserRecords(int userId) {
        try {
            return recordDao.getRecordsByUserId(userId);
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public List<RentalRecord> getActiveRentals() {
        try {
            return recordDao.getActiveRecords();
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public boolean performMaintenance(int machineId) {
        try {
            BasketballMachine machine = machineDao.getById(machineId);
            if (machine == null) {
                System.out.println("篮球机不存在");
                return false;
            }
            if (!machine.isAvailable()) {
                System.out.println("篮球机正在使用中，无法维护");
                return false;
            }

            machine.setLastMaintenanceDate(new Date());
            machineDao.update(machine);

            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}