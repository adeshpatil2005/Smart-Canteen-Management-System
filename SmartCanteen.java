import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// ----- Class for Item -----
class Item {
    private String name;
    private double price;

    Item(String name, double price) {
        this.name = name;
        this.price = price;
    }

    public String getName() { return name; }
    public double getPrice() { return price; }
}

// ----- Class for Order -----
class Order {
    private Item item;
    private int quantity;
    private int waitingTime;

    Order(Item item, int quantity, int waitingTime) {
        this.item = item;
        this.quantity = quantity;
        this.waitingTime = waitingTime;
    }
    public double getTotal() {
        return item.getPrice() * quantity;
    }
    public int getWaitingTime() {
        return waitingTime;
    }
    public String getItemName() {
        return item.getName();
    }
    public void setQuantity(int newQty) { // 🔹 NEW
        this.quantity = newQty;
    }
    public void showOrder() {
        System.out.println(item.getName() + " x" + quantity + " = Rs." + getTotal() +
                           " | Waiting: " + waitingTime + " mins");
    }
    public void prepareAndServe() {
        System.out.print("Preparing " + item.getName() + "...");
        try { Thread.sleep(700); } catch (InterruptedException e) {}
        System.out.print(" Done\nServing " + item.getName() + "...");
        try { Thread.sleep(500); } catch (InterruptedException e) {}
        System.out.println(" Served\n");
    }
}

// ----- Bill Class -----
class Bill {
    private static int tokenCounter = 1000;
    private static int totalCustomers = 0;
    private static final int MAX_CAPACITY = 50;

    private ArrayList<Order> orders = new ArrayList<>();
    private String customerName;
    private String billID;
    private int tokenNumber;
    private String dateTime;
    private String paymentMethod;

    Bill(String customerName) {
        this.customerName = customerName;
        this.tokenNumber = ++tokenCounter;
        this.billID = "BILL" + System.currentTimeMillis() % 1000000;
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        this.dateTime = LocalDateTime.now().format(dtf);
        totalCustomers++;
    }

    public static boolean canAcceptCustomer() {
        return totalCustomers < MAX_CAPACITY;
    }

    public static void resetCapacity() {
        totalCustomers = 0;
    }

    public void addOrder(Order o) {
        orders.add(o);
    }

    // 🔹 View current orders
    public void viewOrders() {
        if (orders.isEmpty()) {
            System.out.println("\nNo orders yet.");
            return;
        }
        System.out.println("\n------ CURRENT ORDERS ------");
        for (int i = 0; i < orders.size(); i++) {
            System.out.print((i + 1) + ". ");
            orders.get(i).showOrder();
        }
        System.out.println("----------------------------");
    }

    // 🔹 Cancel an order
    public void cancelOrder(int index) {
        if (index >= 0 && index < orders.size()) {
            System.out.println("Cancelled: " + orders.get(index).getItemName());
            orders.remove(index);
        } else {
            System.out.println("Invalid order number!");
        }
    }

    // 🔹 Update quantity of an order
    public void updateOrderQuantity(int index, int newQty) {
        if (index >= 0 && index < orders.size()) {
            if (newQty <= 0) {
                System.out.println("Quantity must be at least 1!");
                return;
            }
            orders.get(index).setQuantity(newQty);
            System.out.println("Updated quantity for " + orders.get(index).getItemName() + " to " + newQty);
        } else {
            System.out.println("Invalid order number!");
        }
    }

    public double calculateTotal() {
        double sum = 0;
        for (Order o : orders)
            sum += o.getTotal();
        return sum;
    }

    public int calculateTotalWaiting() {
        int totalWait = 0;
        for (Order o : orders)
            totalWait += o.getWaitingTime();
        return totalWait;
    }

    public void setPaymentMethod(String method) {
        this.paymentMethod = method;
    }

    public void printBill() {
        System.out.println("\n=========== SMART CANTEEN BILL ===========");
        System.out.println("Customer Name: " + customerName);
        System.out.println("Bill ID: " + billID);
        System.out.println("Token Number: " + tokenNumber);
        System.out.println("Date & Time: " + dateTime);
        System.out.println("Payment Mode: " + paymentMethod);
        System.out.println("------------------------------------------");

        for (Order o : orders)
            o.showOrder();

        double subtotal = calculateTotal();
        double tax = subtotal * 0.05;
        double finalTotal = subtotal + tax;
        int totalWait = calculateTotalWaiting();

        System.out.println("------------------------------------------");
        System.out.println("Subtotal: Rs." + subtotal);
        System.out.println("Tax (5%): Rs." + tax);
        System.out.println("Total: Rs." + finalTotal);
        System.out.println("Estimated Total Waiting Time: " + totalWait + " mins");
        System.out.println("------------------------------------------");
        System.out.println("Thank you for visiting, " + customerName + "!");
        System.out.println("==========================================\n");
    }
}

// ----- Main Class -----
public class SmartCanteen {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Random rand = new Random();

        Item[] menu = {
            new Item("Burger", 80),
            new Item("Pizza", 150),
            new Item("Coffee", 50),
            new Item("Sandwich", 60),
            new Item("Tea", 20),
            new Item("Cold Drink", 40),
            new Item("Pasta", 120),
            new Item("Momos", 90),
            new Item("Juice", 70),
            new Item("Ice Cream", 60)
        };

        while (true) {
            if (!Bill.canAcceptCustomer()) {
                System.out.println("\nCANTEEN FULL! Please wait for 5 minutes.");
                try { Thread.sleep(5000); } catch (InterruptedException e) {}
                Bill.resetCapacity();
                continue;
            }

            System.out.println("\nWelcome to Smart Canteen");
            System.out.print("Enter your name: ");
            String name = sc.nextLine();

            System.out.println("\n----------- MENU -----------");
            for (int i = 0; i < menu.length; i++) {
                System.out.println((i + 1) + ". " + menu[i].getName() + " - Rs." + menu[i].getPrice());
            }

            Bill bill = new Bill(name);

            // 🔹 Enhanced ordering system
            while (true) {
                System.out.println("\nOptions:");
                System.out.println("1. Add item");
                System.out.println("2. View current orders");
                System.out.println("3. Cancel an order");
                System.out.println("4. Update order quantity");
                System.out.println("0. Finish ordering");
                System.out.print("Enter your choice: ");
                int choice = sc.nextInt();

                if (choice == 0) break;

                switch (choice) {
                    case 1 -> {
                        System.out.print("Enter item number (1-" + menu.length + "): ");
                        int n = sc.nextInt();
                        if (n > 0 && n <= menu.length) {
                            System.out.print("Enter quantity: ");
                            int q = sc.nextInt();
                            int waiting = 2 + rand.nextInt(5);
                            System.out.println("Estimated waiting time for " + menu[n - 1].getName() + ": " + waiting + " mins\n");
                            Order o = new Order(menu[n - 1], q, waiting);
                            bill.addOrder(o);
                            o.prepareAndServe();
                        } else {
                            System.out.println("Invalid item number!");
                        }
                    }
                    case 2 -> bill.viewOrders();
                    case 3 -> {
                        bill.viewOrders();
                        System.out.print("Enter order number to cancel: ");
                        int cancelIndex = sc.nextInt();
                        bill.cancelOrder(cancelIndex - 1);
                    }
                    case 4 -> { // 🔹 NEW
                        bill.viewOrders();
                        System.out.print("Enter order number to update: ");
                        int updateIndex = sc.nextInt();
                        System.out.print("Enter new quantity: ");
                        int newQty = sc.nextInt();
                        bill.updateOrderQuantity(updateIndex - 1, newQty);
                    }
                    default -> System.out.println("Invalid choice!");
                }
            }
            sc.nextLine(); // consume newline

            // Payment method
            System.out.println("\n1. Cash\n2. Card\n3. UPI");
            System.out.print("Select Payment Method: ");
            int payChoice = sc.nextInt();
            sc.nextLine();
            String paymentMethod = switch (payChoice) {
                case 1 -> "Cash";
                case 2 -> "Card";
                case 3 -> "UPI";
                default -> "Unknown";
            };
            bill.setPaymentMethod(paymentMethod);

            System.out.print("Processing " + paymentMethod + " payment");
            for (int i = 0; i < 3; i++) {
                System.out.print(".");
                try { Thread.sleep(500); } catch (InterruptedException e) {}
            }
            System.out.println(" Done");

            bill.printBill();

            System.out.print("Next customer? (y/n): ");
            String next = sc.nextLine();
            if (next.equalsIgnoreCase("n")) {
                System.out.println("Canteen closing! Have a nice day.");
                break;
            }
        }
        sc.close();
    }
}