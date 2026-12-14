
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class KU2636159FreshMartApp {

    private final Scanner in = new Scanner(System.in);

    private final KU2636159ProductCatalog catalog =
            new KU2636159ProductCatalog();

    private final KU2636159InventoryManager inventory =
            new KU2636159InventoryManager(catalog);

    private final KU2636159Administrator admin =
            new KU2636159Administrator(
                    "ADM001", "Aamina", "Aami123@", catalog, inventory);

    private final Map<String, KU2636159Customer> customers =
            new HashMap<>();

    private final Map<String, String> customerPasswords =
            new HashMap<>();

    private final List<KU2636159DeliveryOrder> allOrders =
            new ArrayList<>();

    public static void main(String[] args) {
        new KU2636159FreshMartApp().run();
    }

    // =========================================================
    // MAIN MENU
    // =========================================================

    private void run() {
        loadSampleProducts();

        System.out.println("==================================================");
        System.out.println("      FRESHMART GROCERY DELIVERY SYSTEM");
        System.out.println("      Fresh groceries, delivered to your door");
        System.out.println("==================================================");

        while (true) {
            printHeader("MAIN MENU");

            System.out.println(" 1. Administrator login");
            System.out.println(" 2. Register as customer");
            System.out.println(" 3. Customer login");
            System.out.println(" 4. Exit");

            int choice = readInt("Enter your Choice: ");

            switch (choice) {
                case 1 -> adminLogin();
                case 2 -> registerCustomer();
                case 3 -> customerLogin();
                case 4 -> {
                    System.out.println("Thank you for using FreshMart. Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid option, please try again.");
            }
        }
    }

    // =========================================================
    // SAMPLE PRODUCTS
    // =========================================================

    private void loadSampleProducts() {

        Object[][] data = {
            {"V001", "Carrot 1kg", 0, 180.0, 100},
            {"V002", "Tomato 1kg", 0, 250.0, 100},
            {"V003", "Potato 1kg", 0, 220.0, 100},
            {"V004", "Pumpkin 1kg", 0, 160.0, 8},

            {"F001", "Banana 1kg", 1, 300.0, 100},
            {"F002", "Apple 1kg", 1, 900.0, 50},
            {"F003", "Papaya 1kg", 1, 350.0, 100},
            {"F004", "Mango 1kg", 1, 600.0, 0},

            {"D001", "Fresh Milk 1L", 2, 450.0, 80},
            {"D002", "Cheddar Cheese 200g", 2, 1100.0, 40},
            {"D003", "Yoghurt 500g", 2, 380.0, 60},
            {"D004", "Butter 250g", 2, 950.0, 50},

            {"H001", "Dish Soap 500ml", 3, 520.0, 70},
            {"H002", "Laundry Detergent 1kg", 3, 1350.0, 50},
            {"H003", "Toilet Tissue 10 pack", 3, 1200.0, 60},
            {"H004", "Floor Cleaner 1L", 3, 780.0, 40}
        };

        for (Object[] row : data) {
            KU2636159ProductCategory category =
                    KU2636159ProductCategory.values()[(Integer) row[2]];

            catalog.addProduct(
                    new KU2636159Product(
                            (String) row[0],
                            (String) row[1],
                            category,
                            (Double) row[3],
                            (Integer) row[4]
                    )
            );
        }
    }

    // =========================================================
    // ADMINISTRATOR LOGIN
    // =========================================================

    private void adminLogin() {

        String user = readLine("Username: ");
        String pass = readLine("Password: ");

        if (!admin.authenticate(user, pass)) {
            System.out.println("Login failed. Wrong username or password.");
            return;
        }

        System.out.println("Welcome, administrator.");

        while (true) {
            printHeader("ADMIN MENU");

            System.out.println(" 1. Add product");
            System.out.println(" 2. Update product");
            System.out.println(" 3. Remove product");
            System.out.println(" 4. Update stock quantity");
            System.out.println(" 5. Update stock status");
            System.out.println(" 6. View inventory by category");
            System.out.println(" 7. Manage order status (dispatch / deliver)");
            System.out.println(" 8. Logout");

            int choice = readInt("Enter your Choice: ");

            try {
                switch (choice) {

                    case 1 -> {
                        String id = readLine("Product ID: ");
                        String name = readLine("Product name: ");
                        KU2636159ProductCategory category = readCategory();
                        double price = readDouble("Unit price in LKR: ");
                        int qty = readInt("Stock quantity: ");

                        admin.addProduct(
                                new KU2636159Product(
                                        id, name, category, price, qty));

                        System.out.println("Product added.");
                    }

                    case 2 -> {
                        String id = readLine("Product ID to update: ");

                        if (catalog.searchById(id) == null) {
                            throw new IllegalArgumentException(
                                    "No product with ID " + id);
                        }

                        String name = readLine("New name: ");
                        KU2636159ProductCategory category = readCategory();
                        double price = readDouble("New unit price: ");

                        admin.updateProduct(id, name, category, price);
                        System.out.println("Product updated.");
                    }

                    case 3 -> {
                        String id = readLine("Product ID to remove: ");

                        if (readLine("Remove " + id.toUpperCase()
                                + " permanently? (Y/N): ").equalsIgnoreCase("Y")) {

                            admin.removeProduct(id);
                            System.out.println("Product removed.");
                        } else {
                            System.out.println("Nothing was removed.");
                        }
                    }

                    case 4 -> {
                        String id = readLine("Product ID: ");
                        int qty = readInt("New stock quantity: ");

                        admin.updateStock(id, qty);
                        System.out.println("Stock updated.");
                    }

                    case 5 -> {
                        String id = readLine("Product ID: ");

                        System.out.println(" 1. In Stock");
                        System.out.println(" 2. Low Stock");
                        System.out.println(" 3. Out of Stock");

                        int s = readInt("Enter your Choice: ");

                        if (s < 1 || s > 3) {
                            throw new IllegalArgumentException(
                                    "Invalid status choice.");
                        }

                        admin.updateStockStatus(
                                id, KU2636159StockStatus.values()[s - 1]);

                        System.out.println("Stock status updated.");
                    }

                    case 6 -> viewInventory();
                    case 7 -> manageOrders();

                    case 8 -> {
                        return;
                    }

                    default -> System.out.println("Invalid option.");
                }

            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void viewInventory() {

        KU2636159ProductCategory[] categories =
                KU2636159ProductCategory.values();

        System.out.println(" 0. All categories");

        for (int i = 0; i < categories.length; i++) {
            System.out.println(" " + (i + 1) + ". " + categories[i]);
        }

        int s = readInt("Enter your Choice: ");

        if (s >= 1 && s <= categories.length) {
            admin.viewInventoryByCategory(categories[s - 1]);
        } else {
            admin.viewInventoryByCategory(null);
        }
    }

    // =========================================================
    // ADMINISTRATOR ORDER MANAGEMENT
    // =========================================================

    private void manageOrders() {

        if (allOrders.isEmpty()) {
            System.out.println("No orders in the system yet.");
            return;
        }

        System.out.printf(
                "%-10s %-20s %-18s %-12s %14s%n",
                "Order ID", "Customer", "Status", "Delivery", "Payable(LKR)");

        for (KU2636159DeliveryOrder o : allOrders) {

            System.out.printf(
                    "%-10s %-20s %-18s %-12s %,14.2f%n",
                    o.getOrderId(),
                    o.getCustomer().getFullName(),
                    o.getStatusName(),
                    o.getDeliveryDate(),
                    o.getInvoice().getFinalAmount());
        }

        String id = readLine("Order ID to update (leave blank to go back): ");

        if (id.isBlank()) {
            return;
        }

        KU2636159DeliveryOrder order = null;

        for (KU2636159DeliveryOrder o : allOrders) {
            if (o.getOrderId().equalsIgnoreCase(id)) {
                order = o;
                break;
            }
        }

        if (order == null) {
            System.out.println("Order not found.");
            return;
        }

        System.out.println(" 1. Dispatch (Out for Delivery)");
        System.out.println(" 2. Mark as Delivered");

        int action = readInt("Enter your Choice: ");

        if (action == 1) {
            order.dispatchOrder();
        } else if (action == 2) {
            order.deliverOrder();
        } else {
            System.out.println("Invalid option.");
        }
    }

    // =========================================================
    // CUSTOMER REGISTRATION
    // =========================================================

    private void registerCustomer() {

        printHeader("CUSTOMER REGISTRATION");

        String nic;

        while (true) {

            nic = readLine("NIC (9 digits + V/X, or 12 digits): ")
                    .toUpperCase();

            if (!KU2636159Customer.isValidNic(nic)) {
                System.out.println("Invalid NIC, please try again.");
            } else if (customers.containsKey(nic)) {
                System.out.println(
                        "This NIC is already registered. Please log in.");
                return;
            } else {
                break;
            }
        }

        String name = readNonEmpty("Full name: ");
        String contact = readPhone("Contact number: ");
        String address = readNonEmpty("Delivery address: ");
        String email = readEmail("Email address: ");

        String password;

        while (true) {

            password = readLine(
                    "Create password (minimum 8 characters): ");

            if (password.length() < 8) {
                System.out.println(
                        "Password must contain at least 8 characters.");
                continue;
            }

            String confirmPassword = readLine("Confirm password: ");

            if (!password.equals(confirmPassword)) {
                System.out.println("Passwords do not match. Try again.");
                continue;
            }

            break;
        }

        KU2636159Customer customer =
                new KU2636159Customer(
                        nic, name, contact, address, email);

        try {

            customer.registerAccount();

            customers.put(nic, customer);
            customerPasswords.put(nic, password);

            System.out.println("Registration successful!");
            System.out.println(
                    "You can now log in using your NIC and password.");

        } catch (IllegalArgumentException e) {
            System.out.println(
                    "Registration failed: " + e.getMessage());
        }
    }

    // =========================================================
    // CUSTOMER LOGIN
    // =========================================================

    private void customerLogin() {

        printHeader("CUSTOMER LOGIN");

        String nic = readLine("Enter your NIC: ").toUpperCase();

        KU2636159Customer customer = customers.get(nic);

        if (customer == null) {
            System.out.println(
                    "No customer found with that NIC. Please register first.");
            return;
        }

        String password = readLine("Enter your password: ");

        if (!password.equals(customerPasswords.get(nic))) {
            System.out.println(
                    "Login failed. Incorrect password.");
            return;
        }

        System.out.println("Welcome, " + customer.getFullName() + "!");

        while (true) {

            printHeader("CUSTOMER MENU");

            System.out.println(" 1. Browse products by category");
            System.out.println(" 2. Search products (name or ID)");
            System.out.println(" 3. Place delivery order");
            System.out.println(" 4. View order history");
            System.out.println(" 5. Cancel an order");
            System.out.println(" 6. View invoice of an order");
            System.out.println(" 7. Update my account");
            System.out.println(" 8. Logout");

            int choice = readInt("Enter your Choice: ");

            try {
                switch (choice) {

                    case 1 ->
                            customer.browseProducts(catalog, readCategory());

                    case 2 ->
                            customer.searchProducts(
                                    catalog,
                                    readLine("Search keyword or product ID: "));

                    case 3 -> placeOrder(customer);

                    case 4 -> customer.viewOrderHistory();

                    case 5 -> cancelOrder(customer);

                    case 6 -> {
                        KU2636159DeliveryOrder order =
                                customer.findOrder(readLine("Order ID: "));

                        if (order == null) {
                            throw new IllegalArgumentException(
                                    "Order not found.");
                        }

                        if (order.getInvoice() == null) {
                            throw new IllegalStateException(
                                    "Invoice has not been generated.");
                        }

                        order.getInvoice().displayInvoice();
                    }

                    case 7 -> {
                        String contact = readPhone("New contact number: ");
                        String address = readNonEmpty("New delivery address: ");
                        String email = readEmail("New email address: ");

                        customer.updateAccount(contact, address, email);

                        System.out.println("Account updated.");
                    }

                    case 8 -> {
                        System.out.println("Logged out successfully.");
                        return;
                    }

                    default ->
                            System.out.println("Invalid option, please try again.");
                }

            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // =========================================================
    // ORDER CANCELLATION
    // =========================================================

    private void cancelOrder(KU2636159Customer customer) {

        customer.viewOrderHistory();

        if (customer.getOrders().isEmpty()) {
            return;
        }

        String id = readLine("Order ID to cancel: ");

        KU2636159DeliveryOrder order = customer.findOrder(id);

        if (order == null) {
            throw new IllegalArgumentException(
                    "You have no order with ID " + id);
        }

        String confirm = readLine(
                "Cancel order " + order.getOrderId()
                + " (" + order.getStatusName() + ")? (Y/N): ");

        if (confirm.equalsIgnoreCase("Y")) {

            customer.cancelOrder(id);

            System.out.println(
                    "Order cancelled and the stock was returned.");

        } else {
            System.out.println("The order was not cancelled.");
        }
    }

    // =========================================================
    // MAIN ORDER PLACEMENT ALGORITHM
    // =========================================================

    private void placeOrder(KU2636159Customer customer) {

        KU2636159OrderBuilder builder =
                new KU2636159OrderBuilder().setCustomer(customer);

        printHeader("PLACE DELIVERY ORDER");

        System.out.println(
                "Type a product ID to add it. Other commands: CART, REMOVE, DONE");

        // STEP 1: ADD PRODUCTS TO CART

        while (true) {

            String input =
                    readLine("Product ID / CART / REMOVE / DONE: ");

            if (input.equalsIgnoreCase("DONE")) {
                break;
            }

            if (input.equalsIgnoreCase("CART")) {
                showCart(builder);
                continue;
            }

            if (input.equalsIgnoreCase("REMOVE")) {

                try {
                    builder.removeProduct(
                            readLine("Product ID to remove: "));

                    showCart(builder);

                } catch (IllegalArgumentException e) {
                    System.out.println("Error: " + e.getMessage());
                }

                continue;
            }

            KU2636159Product product = catalog.searchById(input);

            if (product == null) {
                System.out.println("Product not found.");
                continue;
            }

            System.out.println(product);

            int qty = readInt("Quantity: ");

            try {

                builder.addProduct(product, qty);

                System.out.printf(
                        "Added. Cart total: LKR %,.2f%n",
                        builder.getCurrentTotal());

            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        // STEP 2: SELECT DELIVERY DATE

        System.out.println(
                "Same-day delivery is not available. Earliest date: "
                + LocalDate.now().plusDays(1));

        builder.setDeliveryDate(
                readDate("Delivery date (yyyy-MM-dd): "));

        // STEP 3: SELECT DELIVERY TIME SLOT

        List<String> slots =
                KU2636159OrderBuilder.TIME_SLOTS;

        for (int i = 0; i < slots.size(); i++) {
            System.out.println(
                    " " + (i + 1) + ". " + slots.get(i));
        }

        int slotChoice = readInt("Enter your Choice: ");

        if (slotChoice >= 1 && slotChoice <= slots.size()) {
            builder.setDeliveryTimeSlot(
                    slots.get(slotChoice - 1));
        }

        builder.setInitialStatus(
                new KU2636159PlacedState());

        // STEP 4: VALIDATE ORDER

        List<String> errors = builder.getValidationErrors();

        if (!errors.isEmpty()) {

            System.out.println("\nOrder cannot be placed:");

            for (String e : errors) {
                System.out.println(" - " + e);
            }

            return;
        }

        // STEP 5: BUILD ORDER

        KU2636159DeliveryOrder order = builder.build();

        // STEP 6: CUSTOMER CONFIRMATION

        String confirm = readLine(
                "Confirm and place this order? (Y/N): ");

        if (!confirm.equalsIgnoreCase("Y")) {

            System.out.println(
                    "Order discarded. No invoice was generated.");

            return;
        }

        // STEP 7: PLACE ORDER AFTER CONFIRMATION

        customer.placeOrder(order);
        allOrders.add(order);

        // STEP 8: GENERATE INVOICE ONCE AFTER CONFIRMATION

        order.generateInvoice();

        System.out.println(
                "\nOrder " + order.getOrderId()
                + " placed successfully!");

        // STEP 9: DISPLAY THE GENERATED INVOICE

        order.getInvoice().displayInvoice();

    }

    // =========================================================
    // DISPLAY CART
    // =========================================================

    private void showCart(KU2636159OrderBuilder builder) {

        if (builder.getItems().isEmpty()) {
            System.out.println("Your cart is empty.");
            return;
        }

        System.out.printf(
                "%-6s %-24s %5s %12s%n",
                "ID", "Product", "Qty", "Subtotal");

        for (KU2636159OrderItem item : builder.getItems()) {

            System.out.printf(
                    "%-6s %-24s %5d %,12.2f%n",
                    item.getProduct().getProductId(),
                    item.getProduct().getProductName(),
                    item.getQuantity(),
                    item.getSubtotal());
        }

        System.out.printf(
                "Cart total: LKR %,.2f%n",
                builder.getCurrentTotal());
    }

    // =========================================================
    // INPUT VALIDATION HELPERS
    // =========================================================

    private void printHeader(String title) {

        System.out.println(
                "\n--------------------------------------------------");

        System.out.println(" " + title);

        System.out.println(
                "--------------------------------------------------");
    }

    private String readLine(String prompt) {

        System.out.print(prompt);

        if (in.hasNextLine()) {
            return in.nextLine().trim();
        }

        System.out.println("\n[input closed]");
        System.exit(0);

        return "";
    }

    private String readNonEmpty(String prompt) {

        while (true) {

            String value = readLine(prompt);

            if (!value.isBlank()) {
                return value;
            }

            System.out.println("This field cannot be empty.");
        }
    }

    private String readPhone(String prompt) {

        while (true) {

            String value = readLine(prompt);

            if (KU2636159Customer.isValidPhone(value)) {
                return value;
            }

            System.out.println(
                    "Invalid number. Use 10 digits starting with 0.");
        }
    }

    private String readEmail(String prompt) {

        while (true) {

            String value = readLine(prompt);

            if (KU2636159Customer.isValidEmail(value)) {
                return value;
            }

            System.out.println("Invalid email address.");
        }
    }

    private int readInt(String prompt) {

        while (true) {

            try {
                return Integer.parseInt(readLine(prompt));

            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private double readDouble(String prompt) {

        while (true) {

            try {
                double value =
                        Double.parseDouble(readLine(prompt));

                if (value < 0) {
                    throw new NumberFormatException();
                }

                return value;

            } catch (NumberFormatException e) {
                System.out.println(
                        "Please enter a valid non-negative number.");
            }
        }
    }

    private LocalDate readDate(String prompt) {

        while (true) {

            try {
                return LocalDate.parse(readLine(prompt));

            } catch (DateTimeParseException e) {
                System.out.println(
                        "Use yyyy-MM-dd format (e.g. 2026-12-20).");
            }
        }
    }

    private KU2636159ProductCategory readCategory() {

        KU2636159ProductCategory[] categories =
                KU2636159ProductCategory.values();

        while (true) {

            for (int i = 0; i < categories.length; i++) {
                System.out.println(
                        " " + (i + 1) + ". " + categories[i]);
            }

            int n = readInt("Enter your Choice: ");

            if (n >= 1 && n <= categories.length) {
                return categories[n - 1];
            }

            System.out.println(
                    "Invalid category, please try again.");
        }
    }
}
