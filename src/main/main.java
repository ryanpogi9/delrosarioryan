package main;

import config.config;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class main {

    public static Scanner sc = new Scanner(System.in);
    public static config db = new config();

    // === VIEW METHODS ===
    public static void viewUsers() {
        String query = "SELECT * FROM tbl_users";
        String[] headers = {"ID", "Contact", "Gender", "Name", "Email", "Type", "Status"};
        String[] columns = {"u_id", "u_contactN", "u_gender", "u_name", "u_email", "u_type", "u_status"};
        db.viewRecords(query, headers, columns);
    }

    public static void viewProducts() {
        String query = "SELECT * FROM tbl_items";
        String[] headers = {"ID", "Product Name", "Description"};
        String[] columns = {"i_id", "i_name", "i_description"};
        db.viewRecords(query, headers, columns);
    }

    public static void viewStocks() {
        String query = "SELECT * FROM tbl_stocks";
        String[] headers = {"Stock ID", "Item ID", "Quantity", "Date Added"};
        String[] columns = {"s_id", "i_id", "s_quantity", "s_date"};
        db.viewRecords(query, headers, columns);
    }

    // === MAIN ENTRY ===
    public static void main(String[] args) {
        firstMenu();
    }

    public static void firstMenu() {
        int choice;
        char cont;

        do {
            System.out.println("\n===== MAIN MENU =====");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");
            while (!sc.hasNextInt()) {
                System.out.print("Invalid input. Enter number: ");
                sc.next();
            }
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    login();
                    break;
                case 2:
                    register();
                    break;
                case 3:
                    System.out.println("Thank you. Goodbye!");
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid choice.");
            }

            System.out.print("Do you want to continue? (Y/N): ");
            cont = sc.next().charAt(0);

        } while (cont == 'Y' || cont == 'y');
    }

    // === LOGIN ===
    public static void login() {
        System.out.print("Enter email: ");
        String email = sc.next();
        System.out.print("Enter password: ");
        String pw = sc.next();
        String hashed = db.hashPassword(pw);

        String query = "SELECT * FROM tbl_users WHERE u_email = ? AND u_pass = ?";
        List<Map<String, Object>> res = db.fetchRecords(query, email, hashed);

        if (res.isEmpty()) {
            System.out.println("❌ Invalid credentials!");
        } else {
            Map<String, Object> user = res.get(0);
            String status = user.get("u_status").toString();
            String type = user.get("u_type").toString();

            if (status.equalsIgnoreCase("Pending")) {
                System.out.println(⚠️ Account is still pending approval. Contact admin: 09318527966");
            } else {
                System.out.println("✅ Login successful!");
                if (type.equalsIgnoreCase("Admin")) {
                    adminDashboard();
                } else if (type.equalsIgnoreCase("Staff")) {
                    staffDashboard();
                } else {
                    System.out.println("Unknown user type!");
                }
            }
        }
    }

    // === REGISTER ===
    public static void register() {
        System.out.print("Enter Contact Number: ");
        String num = sc.next();
        System.out.print("Enter Gender: ");
        String gen = sc.next();
        System.out.print("Enter Name: ");
        String name = sc.next();
        System.out.print("Enter Email: ");
        String email = sc.next();

        // Check for duplicate email
        while (true) {
            String checkQuery = "SELECT * FROM tbl_users WHERE u_email = ?";
            List<Map<String, Object>> result = db.fetchRecords(checkQuery, email);
            if (result.isEmpty()) {
                break;
            } else {
                System.out.print("Email already exists. Enter another Email: ");
                email = sc.next();
            }
        }

        System.out.print("Enter User Type (1 - Admin / 2 - Staff): ");
        int type = sc.nextInt();
        while (type < 1 || type > 2) {
            System.out.print("Invalid. Choose between 1 and 2 only: ");
            type = sc.nextInt();
        }

        String role = (type == 1) ? "Admin" : "Staff";
        System.out.print("Enter Password: ");
        String pass = sc.next();
        String hashedPass = db.hashPassword(pass);

        String sql = "INSERT INTO tbl_users(u_contactN, u_gender, u_name, u_email, u_pass, u_type, u_status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        db.addRecord(sql, num, gen, name, email, hashedPass, role, "Pending");

        System.out.println("✅ Registration successful! Wait for admin approval.");
    }

    // === ADMIN DASHBOARD ===
    public static void adminDashboard() {
        int choice;
        do {
            System.out.println("\n===== ADMIN DASHBOARD =====");
            System.out.println("1. Approve Accounts");
            System.out.println("2. View All Users");
            System.out.println("3. Logout");
            System.out.print("Enter choice: ");
            while (!sc.hasNextInt()) {
                System.out.print("Invalid input. Enter number: ");
                sc.next();
            }
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    viewUsers();
                    System.out.print("Enter ID to approve: ");
                    int id = sc.nextInt();
                    String sql = "UPDATE tbl_users SET u_status = ? WHERE u_id = ?";
                    db.updateRecord(sql, "Approved", id);
                    break;
                case 2:
                    viewUsers();
                    break;
                case 3:
                    System.out.println("Logging out...");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        } while (choice != 3);
    }

    // === STAFF DASHBOARD ===
    public static void staffDashboard() {
        int choice;
        do {
            System.out.println("\n===== STAFF DASHBOARD =====");
            System.out.println("1. Manage Items");
            System.out.println("2. Manage Stocks");
            System.out.println("3. Logout");
            System.out.print("Enter choice: ");
            while (!sc.hasNextInt()) {
                System.out.print("Invalid input. Enter number: ");
                sc.next();
            }
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    manageItems();
                    break;
                case 2:
                    manageStocks();
                    break;
                case 3:
                    System.out.println("Logging out...");
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        } while (choice != 3);
    }

    // === ITEM MANAGEMENT ===
    public static void manageItems() {
        int action;
        do {
            System.out.println("\n===== ITEM MANAGEMENT =====");
            System.out.println("1. Add Item");
            System.out.println("2. Update Item");
            System.out.println("3. Delete Item");
            System.out.println("4. View Items");
            System.out.println("5. Back");
            System.out.print("Enter choice: ");
            while (!sc.hasNextInt()) {
                System.out.print("Invalid input. Enter number: ");
                sc.next();
            }
            action = sc.nextInt();

            switch (action) {
                case 1:
                    System.out.print("Enter Item Name: ");
                    String name = sc.next();
                    System.out.print("Enter Description: ");
                    String desc = sc.next();
                    db.addRecord("INSERT INTO tbl_items(i_name, i_description) VALUES(?, ?)", name, desc);
                    break;
                case 2:
                    viewProducts();
                    System.out.print("Enter Item ID to Update: ");
                    int id = sc.nextInt();
                    System.out.print("Enter New Name: ");
                    String newName = sc.next();
                    System.out.print("Enter New Description: ");
                    String newDesc = sc.next();
                    db.updateRecord("UPDATE tbl_items SET i_name = ?, i_description = ? WHERE i_id = ?", newName, newDesc, id);
                    break;
                case 3:
                    viewProducts();
                    System.out.print("Enter Item ID to Delete: ");
                    int delId = sc.nextInt();
                    db.deleteRecord("DELETE FROM tbl_items WHERE i_id = ?", delId);
                    break;
                case 4:
                    viewProducts();
                    break;
                case 5:
                    System.out.println("Returning to dashboard...");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        } while (action != 5);
    }

    // === STOCK MANAGEMENT ===
    public static void manageStocks() {
        int choice;
        do {
            System.out.println("\n===== STOCK MANAGEMENT =====");
            System.out.println("1. Add Stock");
            System.out.println("2. View Stocks");
            System.out.println("3. Back");
            System.out.print("Enter choice: ");
            while (!sc.hasNextInt()) {
                System.out.print("Invalid input. Enter number: ");
                sc.next();
            }
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    viewProducts();
                    System.out.print("Enter Item ID: ");
                    int itemId = sc.nextInt();
                    System.out.print("Enter Quantity: ");
                    int qty = sc.nextInt();
                    db.addRecord("INSERT INTO tbl_stocks(i_id, s_quantity, s_date) VALUES (?, ?, datetime('now'))", itemId, qty);
                    break;
                case 2:
                    viewStocks();
                    break;
                case 3:
                    System.out.println("Returning...");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        } while (choice != 3);
    }
}
