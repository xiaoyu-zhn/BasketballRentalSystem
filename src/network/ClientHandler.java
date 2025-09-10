package network;
import model.BasketballMachine;
import model.RentalRecord;
import model.User;
import service.RentalService;
import service.UserService;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;

public class ClientHandler implements Runnable {
    private Socket socket;
    private ObjectInputStream input;
    private ObjectOutputStream output;
    private RentalService rentalService;
    private UserService userService;
    private User currentUser;

    public ClientHandler(Socket socket, RentalService rentalService, UserService userService) {
        this.socket = socket;
        this.rentalService = rentalService;
        this.userService = userService;
    }

    @Override
    public void run() {
        try {
            output = new ObjectOutputStream(socket.getOutputStream());
            input = new ObjectInputStream(socket.getInputStream());

            while (true) {
                String command = (String) input.readObject();
                switch (command) {
                    case "REGISTER":
                        handleRegister();
                        break;
                    case "LOGIN":
                        handleLogin();
                        break;
                    case "GET_AVAILABLE_MACHINES":
                        List<BasketballMachine> machines = rentalService.getAvailableMachines();
                        output.writeObject(machines);
                        break;
                    case "RENT_MACHINE":
                        handleRentMachine();
                        break;
                    case "RETURN_MACHINE":
                        handleReturnMachine();
                        break;
                    case "PAY_FOR_RENTAL":
                        handlePayForRental();
                        break;
                    case "GET_USER_RECORDS":
                        handleGetUserRecords();
                        break;
                    case "RECHARGE":
                        handleRecharge();
                        break;
                    case "LOGOUT":
                        currentUser = null;
                        output.writeObject("登出成功");
                        break;
                    case "EXIT":
                        return;
                    default:
                        output.writeObject("未知命令");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeResources();
        }
    }

    private void handleRegister() throws IOException, ClassNotFoundException {
        String name = (String) input.readObject();
        String phone = (String) input.readObject();
        String password = (String) input.readObject();

        User user = userService.registerUser(name, phone, password);
        if (user != null) {
            output.writeObject("注册成功");
            output.writeObject(user);
        } else {
            output.writeObject("注册失败");
        }
    }

    private void handleLogin() throws IOException, ClassNotFoundException {
        String phone = (String) input.readObject();
        String password = (String) input.readObject();

        currentUser = userService.login(phone, password);
        if (currentUser != null) {
            output.writeObject("登录成功");
            output.writeObject(currentUser);
        } else {
            output.writeObject("登录失败");
        }
    }

    private void handleRentMachine() throws IOException, ClassNotFoundException {
        if (currentUser == null) {
            output.writeObject("请先登录");
            return;
        }

        int machineId = (Integer) input.readObject();
        boolean success = rentalService.rentMachine(currentUser.getId(), machineId);
        output.writeObject(success ? "租借成功" : "租借失败");
    }

    private void handleReturnMachine() throws IOException, ClassNotFoundException {
        if (currentUser == null) {
            output.writeObject("请先登录");
            return;
        }

        int recordId = (Integer) input.readObject();
        boolean success = rentalService.returnMachine(recordId);
        output.writeObject(success ? "归还成功" : "归还失败");
    }

    private void handlePayForRental() throws IOException, ClassNotFoundException {
        if (currentUser == null) {
            output.writeObject("请先登录");
            return;
        }

        int recordId = (Integer) input.readObject();
        boolean success = rentalService.payForRental(recordId);
        output.writeObject(success ? "支付成功" : "支付失败");
    }

    private void handleGetUserRecords() throws IOException {
        if (currentUser == null) {
            output.writeObject("请先登录");
            return;
        }

        List<RentalRecord> records = rentalService.getUserRecords(currentUser.getId());
        output.writeObject(records);
    }

    private void handleRecharge() throws IOException, ClassNotFoundException {
        if (currentUser == null) {
            output.writeObject("请先登录");
            return;
        }

        double amount = (Double) input.readObject();
        boolean success = userService.recharge(currentUser.getId(), amount);
        if (success) {
            currentUser = userService.getUserById(currentUser.getId());
        }
        output.writeObject(success ? "充值成功" : "充值失败");
        output.writeObject(currentUser);
    }

    private void closeResources() {
        try {
            if (input != null) {
                input.close();
            }
            if (output != null) {
                output.close();
            }
            if (socket != null) {
                socket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}