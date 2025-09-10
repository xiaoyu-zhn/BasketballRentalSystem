package service;
import dao.UserDao;
import model.User;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserService {
    private UserDao userDao;

    public UserService() {
        this.userDao = new UserDao();
    }

    public User registerUser(String name, String phone, String password) {
        try {
            // 检查手机号是否已注册
            if (userDao.phoneExists(phone)) {
                System.out.println("该手机号已注册");
                return null;
            }

            // 创建新用户
            User user = new User(name, phone, password);
            userDao.add(user);
            return user;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public User login(String phone, String password) {
        try {
            User user = userDao.getUserByPhone(phone);
            if (user == null) {
                System.out.println("用户不存在");
                return null;
            }
            if (!user.checkPassword(password)) {
                System.out.println("密码错误");
                return null;
            }
            return user;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean recharge(int userId, double amount) {
        try {
            User user = userDao.getById(userId);
            if (user == null) {
                System.out.println("用户不存在");
                return false;
            }
            if (amount <= 0) {
                System.out.println("充值金额必须大于0");
                return false;
            }

            user.recharge(amount);
            userDao.update(user);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public User getUserById(int userId) {
        try {
            return userDao.getById(userId);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<User> getAllUsers() {
        try {
            return userDao.getAll();
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}