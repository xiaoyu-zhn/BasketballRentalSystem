package model;
import java.io.Serializable;

public class User implements Serializable {
    private int id;
    private String name;
    private String phone;
    private double balance;
    private String password;

    public User() {}

    public User(String name, String phone, String password) {
        this.name = name;
        this.phone = phone;
        this.password = password;
        this.balance = 0.0;
    }

    // Getter和Setter方法
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public boolean checkPassword(String inputPassword) {
        return this.password.equals(inputPassword);
    }

    public void recharge(double amount) {
        if (amount > 0) {
            this.balance += amount;
        }
    }

    public boolean deductBalance(double amount) {
        if (balance >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return String.format("用户ID: %d, 姓名: %s, 电话: %s, 余额: %.2f", id, name, phone, balance);
    }
}