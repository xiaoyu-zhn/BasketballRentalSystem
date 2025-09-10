package model;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class RentalRecord implements Serializable {
    private int id;
    private int userId;
    private int machineId;
    private Date startTime;
    private Date endTime;
    private double totalCost;
    private boolean isPaid;

    public RentalRecord() {}

    public RentalRecord(int userId, int machineId) {
        this.userId = userId;
        this.machineId = machineId;
        this.startTime = new Date();
        this.isPaid = false;
    }

    // Getter和Setter方法
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getMachineId() { return machineId; }
    public void setMachineId(int machineId) { this.machineId = machineId; }

    public Date getStartTime() { return startTime; }
    public void setStartTime(Date startTime) { this.startTime = startTime; }

    public Date getEndTime() { return endTime; }
    public void setEndTime(Date endTime) { this.endTime = endTime; }

    public double getTotalCost() { return totalCost; }
    public void setTotalCost(double totalCost) { this.totalCost = totalCost; }

    public boolean isPaid() { return isPaid; }
    public void setPaid(boolean paid) { isPaid = paid; }

    /**
     * 计算租借时长（小时）
     */
    public long getDurationInHours() {
        if (endTime == null) {
            return 0;
        }
        long diff = endTime.getTime() - startTime.getTime();
        return TimeUnit.MILLISECONDS.toHours(diff);
    }

    @Override
    public String toString() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String endTimeStr = endTime != null ? sdf.format(endTime) : "未归还";
        return String.format("租借记录ID: %d, 用户ID: %d, 篮球机ID: %d, 开始时间: %s, 结束时间: %s, 费用: %.2f, 支付状态: %s",
                id, userId, machineId, sdf.format(startTime), endTimeStr, totalCost, isPaid ? "已支付" : "未支付");
    }
}