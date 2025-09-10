package model;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;

public class BasketballMachine implements Serializable {
    private int id;
    private String model;
    private boolean isAvailable;
    private double pricePerHour;
    private Date lastMaintenanceDate;
    private int usageCount;

    public BasketballMachine() {}

    public BasketballMachine(String model, double pricePerHour) {
        this.model = model;
        this.pricePerHour = pricePerHour;
        this.isAvailable = true;
        this.lastMaintenanceDate = new Date();
        this.usageCount = 0;
    }

    // Getter和Setter方法
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }

    public double getPricePerHour() { return pricePerHour; }
    public void setPricePerHour(double pricePerHour) { this.pricePerHour = pricePerHour; }

    public Date getLastMaintenanceDate() { return lastMaintenanceDate; }
    public void setLastMaintenanceDate(Date lastMaintenanceDate) { this.lastMaintenanceDate = lastMaintenanceDate; }

    public int getUsageCount() { return usageCount; }
    public void setUsageCount(int usageCount) { this.usageCount = usageCount; }

    public void incrementUsageCount() { this.usageCount++; }

    @Override
    public String toString() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        return String.format("篮球机ID: %d, 型号: %s, 状态: %s, 价格: %.2f/小时, 上次维护: %s, 使用次数: %d",
                id, model, isAvailable ? "可用" : "已租出", pricePerHour,
                sdf.format(lastMaintenanceDate), usageCount);
    }
}