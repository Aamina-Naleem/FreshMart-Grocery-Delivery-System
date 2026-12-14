import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Simple test class for FreshMart. It has its own main() so no extra library (JUnit) is needed.
// Each check() prints PASS or FAIL. Run it with:  java -cp out KU2636159TestRunner
// The checks cover normal, boundary and invalid cases for every module and design pattern.
public class KU2636159TestRunner {

    private static int passed = 0;
    private static int failed = 0;
    private static final LocalDate TOMORROW = LocalDate.now().plusDays(1);
    private static final String SLOT = KU2636159OrderBuilder.TIME_SLOTS.get(0);

    public static void main(String[] args) {
        System.out.println("===== FRESHMART TEST RUN =====");
        customerTests();
        productTests();
        builderTests();
        strategyTests();
        billTests();
        stateTests();
        observerTests();
        System.out.println("==============================");
        System.out.println("Passed: " + passed + "   Failed: " + failed);
    }

    // ---------- helpers ----------
    private static void check(String name, boolean ok) {
        if (ok) { passed++; } else { failed++; }
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
    }

    // true if the code throws one of our validation exceptions
    private static boolean rejects(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalArgumentException | IllegalStateException e) {
            return true;
        }
    }

    private static boolean near(double a, double b) {
        return Math.abs(a - b) < 0.01;
    }

    private static KU2636159Customer sampleCustomer() {
        return new KU2636159Customer("199012345678", "Test User", "0771234567", "Colombo", "test@mail.com");
    }

    private static KU2636159Product product(String id, KU2636159ProductCategory cat, double price, int stock) {
        return new KU2636159Product(id, "Test " + id, cat, price, stock);
    }

    // builds a valid order of one product (date tomorrow, first slot)
    private static KU2636159DeliveryOrder order(KU2636159Product p, int qty) {
        return new KU2636159OrderBuilder().setCustomer(sampleCustomer()).addProduct(p, qty)
                .setDeliveryDate(TOMORROW).setDeliveryTimeSlot(SLOT).build();
    }

    // ---------- customer registration ----------
    private static void customerTests() {
        System.out.println("\n-- Customer registration --");
        check("Valid registration accepted", !rejects(() -> sampleCustomer().registerAccount()));
        check("Old style NIC (9 digits + V) accepted", KU2636159Customer.isValidNic("901234567V"));
        check("Invalid NIC rejected", !KU2636159Customer.isValidNic("12345"));
        check("Invalid phone rejected", !KU2636159Customer.isValidPhone("12345"));
        check("Phone not starting with 0 rejected", !KU2636159Customer.isValidPhone("7712345678"));
        check("Invalid email rejected", !KU2636159Customer.isValidEmail("not-an-email"));
        check("Blank name rejected", rejects(() ->
                new KU2636159Customer("199012345678", " ", "0771234567", "Colombo", "a@b.com").registerAccount()));
        check("Blank address rejected", rejects(() ->
                new KU2636159Customer("199012345678", "A", "0771234567", " ", "a@b.com").registerAccount()));
        check("Account update with bad email rejected", rejects(() ->
                sampleCustomer().updateAccount("0771234567", "Kandy", "bad")));
    }

    // ---------- product, catalog and stock ----------
    private static void productTests() {
        System.out.println("\n-- Products, catalog and stock --");
        check("Price of 0 rejected", rejects(() -> product("T1", KU2636159ProductCategory.DAIRY, 0, 10)));
        check("Negative stock rejected", rejects(() -> product("T1", KU2636159ProductCategory.DAIRY, 10, -1)));
        check("Stock 0 -> Out of Stock", product("T1", KU2636159ProductCategory.DAIRY, 10, 0).getStockStatus() == KU2636159StockStatus.OUT_OF_STOCK);
        check("Stock 10 (boundary) -> Low Stock", product("T1", KU2636159ProductCategory.DAIRY, 10, 10).getStockStatus() == KU2636159StockStatus.LOW_STOCK);
        check("Stock 11 -> In Stock", product("T1", KU2636159ProductCategory.DAIRY, 10, 11).getStockStatus() == KU2636159StockStatus.IN_STOCK);
        check("Low Stock product is not available to order", !product("T1", KU2636159ProductCategory.DAIRY, 10, 5).checkAvailability());

        KU2636159ProductCatalog catalog = new KU2636159ProductCatalog();
        catalog.addProduct(new KU2636159Product("P001", "Fresh Milk 1L", KU2636159ProductCategory.DAIRY, 450, 50));
        catalog.addProduct(new KU2636159Product("P002", "Carrot 1kg", KU2636159ProductCategory.VEGETABLES, 180, 50));
        check("Duplicate product ID rejected", rejects(() ->
                catalog.addProduct(new KU2636159Product("p001", "Other", KU2636159ProductCategory.DAIRY, 10, 10))));
        check("Search by ID (not case sensitive)", catalog.searchById("p002") != null);
        check("Search by part of the name", catalog.searchByName("milk").size() == 1);
        check("Search with no match gives empty list", catalog.searchByNameOrId("zzz").isEmpty());
        check("Browse by category", catalog.getProductsByCategory(KU2636159ProductCategory.DAIRY).size() == 1);
        catalog.removeProduct("P001");
        check("Remove product", catalog.searchById("P001") == null);
        check("Remove unknown product rejected", rejects(() -> catalog.removeProduct("P999")));
    }

    // ---------- Builder pattern and the order rules ----------
    private static void builderTests() {
        System.out.println("\n-- Builder pattern / order rules --");
        KU2636159Product fruit = product("B1", KU2636159ProductCategory.FRUITS, 1000, 100);

        check("Order with no products rejected", rejects(() -> new KU2636159OrderBuilder().setCustomer(sampleCustomer())
                .setDeliveryDate(TOMORROW).setDeliveryTimeSlot(SLOT).build()));
        check("Same-day delivery rejected", rejects(() -> new KU2636159OrderBuilder().setCustomer(sampleCustomer())
                .addProduct(fruit, 3).setDeliveryDate(LocalDate.now()).setDeliveryTimeSlot(SLOT).build()));
        check("Past delivery date rejected", rejects(() -> new KU2636159OrderBuilder().setCustomer(sampleCustomer())
                .addProduct(fruit, 3).setDeliveryDate(LocalDate.now().minusDays(1)).setDeliveryTimeSlot(SLOT).build()));
        check("Missing delivery date rejected", rejects(() -> new KU2636159OrderBuilder().setCustomer(sampleCustomer())
                .addProduct(fruit, 3).setDeliveryTimeSlot(SLOT).build()));
        check("Missing time slot rejected", rejects(() -> new KU2636159OrderBuilder().setCustomer(sampleCustomer())
                .addProduct(fruit, 3).setDeliveryDate(TOMORROW).build()));
        check("Quantity 0 rejected", rejects(() -> new KU2636159OrderBuilder().addProduct(fruit, 0)));
        check("Out of Stock product rejected", rejects(() -> order(product("B2", KU2636159ProductCategory.FRUITS, 1000, 0), 3)));
        check("Low Stock product rejected", rejects(() -> order(product("B3", KU2636159ProductCategory.FRUITS, 1000, 5), 3)));
        check("Quantity above available stock rejected", rejects(() -> order(product("B4", KU2636159ProductCategory.FRUITS, 1000, 20), 25)));
        check("Fruits below minimum (2,499.99) rejected", rejects(() -> order(product("B5", KU2636159ProductCategory.FRUITS, 2499.99, 50), 1)));
        check("Fruits at minimum (2,500) accepted", !rejects(() -> order(product("B6", KU2636159ProductCategory.FRUITS, 2500, 50), 1)));
        check("Household below minimum (3,999) rejected", rejects(() -> order(product("B7", KU2636159ProductCategory.HOUSEHOLD_ESSENTIALS, 3999, 50), 1)));
        check("Dairy at minimum (3,000) accepted", !rejects(() -> order(product("B8", KU2636159ProductCategory.DAIRY, 3000, 50), 1)));
        check("Same product added twice is merged into one line", new KU2636159OrderBuilder()
                .addProduct(fruit, 1).addProduct(fruit, 2).getItems().size() == 1);

        // several errors at once
        List<String> errors = new KU2636159OrderBuilder().getValidationErrors();
        check("All errors are reported together (" + errors.size() + " found)", errors.size() >= 4);
    }

    // ---------- Strategy pattern ----------
    private static void strategyTests() {
        System.out.println("\n-- Strategy pattern (Table 1 values) --");
        KU2636159PricingStrategy veg = KU2636159PricingStrategy.forCategory(KU2636159ProductCategory.VEGETABLES);
        KU2636159PricingStrategy fru = KU2636159PricingStrategy.forCategory(KU2636159ProductCategory.FRUITS);
        KU2636159PricingStrategy dai = KU2636159PricingStrategy.forCategory(KU2636159ProductCategory.DAIRY);
        KU2636159PricingStrategy hou = KU2636159PricingStrategy.forCategory(KU2636159ProductCategory.HOUSEHOLD_ESSENTIALS);

        check("Delivery fees 300 / 350 / 400 / 500", veg.calculateDeliveryFee() == 300 && fru.calculateDeliveryFee() == 350
                && dai.calculateDeliveryFee() == 400 && hou.calculateDeliveryFee() == 500);
        check("Minimum order values 2000 / 2500 / 3000 / 4000", veg.getMinimumOrderValue() == 2000 && fru.getMinimumOrderValue() == 2500
                && dai.getMinimumOrderValue() == 3000 && hou.getMinimumOrderValue() == 4000);
        check("Tax rates 5% / 5% / 8% / 10% on 1000", near(veg.calculateTax(1000), 50) && near(fru.calculateTax(1000), 50)
                && near(dai.calculateTax(1000), 80) && near(hou.calculateTax(1000), 100));
        check("Discount rates 5% / 5% / 8% / 10% on 1000 (order 20,000)", near(veg.calculateDiscount(1000, 20000), 50)
                && near(fru.calculateDiscount(1000, 20000), 50) && near(dai.calculateDiscount(1000, 20000), 80)
                && near(hou.calculateDiscount(1000, 20000), 100));
        check("No discount when order value is exactly 10,000", hou.calculateDiscount(1000, 10000) == 0);
        check("Discount given when order value is 10,000.01", near(hou.calculateDiscount(1000, 10000.01), 100));
    }

    // ---------- Decorator pattern and the final bill ----------
    private static void billTests() {
        System.out.println("\n-- Decorator pattern / bill calculation --");

        // small vegetable order: 2000 + fee 300 + tax 100 = 2400 (no discount)
        KU2636159Invoice small = order(product("C1", KU2636159ProductCategory.VEGETABLES, 1000, 50), 2).generateInvoice();
        check("Small order: no discount, final 2,400.00", small.getDiscount() == 0 && near(small.getFinalAmount(), 2400));

        // boundary: exactly 10,000 -> NO discount. 10,000 + 350 fee + 500 tax = 10,850
        KU2636159Invoice exact = order(product("C2", KU2636159ProductCategory.FRUITS, 2500, 50), 4).generateInvoice();
        check("Order of exactly 10,000: no discount, final 10,850.00", exact.getDiscount() == 0 && near(exact.getFinalAmount(), 10850));

        // boundary: 10,000.04 -> discount applies
        double total = 10000.04;
        double discount = total * 0.05;
        double expected = (total - discount) + 350 + (total - discount) * 0.05;
        KU2636159Invoice above = order(product("C3", KU2636159ProductCategory.FRUITS, 2500.01, 50), 4).generateInvoice();
        check("Order just above 10,000: discount applied, final " + String.format("%.2f", expected),
                above.getDiscount() > 0 && near(above.getFinalAmount(), expected));

        // mixed order: Household 6750 + Dairy 3300 + Vegetables 1000 = 11,050
        KU2636159Product h = product("C4", KU2636159ProductCategory.HOUSEHOLD_ESSENTIALS, 1350, 50);
        KU2636159Product d = product("C5", KU2636159ProductCategory.DAIRY, 1100, 50);
        KU2636159Product v = product("C6", KU2636159ProductCategory.VEGETABLES, 250, 50);
        KU2636159DeliveryOrder mixed = new KU2636159OrderBuilder().setCustomer(sampleCustomer())
                .addProduct(h, 5).addProduct(d, 3).addProduct(v, 4)
                .setDeliveryDate(TOMORROW).setDeliveryTimeSlot(SLOT).build();
        KU2636159Invoice inv = mixed.generateInvoice();
        check("Mixed order: product total 11,050.00", near(inv.getProductTotal(), 11050));
        check("Mixed order: discount 989.00 (675 + 264 + 50)", near(inv.getDiscount(), 989));
        check("Mixed order: delivery fee 500.00 (highest category fee, charged once)", near(inv.getDeliveryFee(), 500));
        check("Mixed order: tax 897.88", near(inv.getTax(), 897.88));
        check("Mixed order: final payable 11,458.88", near(inv.getFinalAmount(), 11458.88));
        check("Same invoice object is reused", mixed.generateInvoice() == inv);

        KU2636159BillComponent chain = new KU2636159TaxDecorator(new KU2636159DeliveryFeeDecorator(
                new KU2636159DiscountDecorator(new KU2636159ProductTotal(mixed), mixed), mixed), mixed);
        check("Layers wrapped in the order of the brief", chain.getDescription().equals("Product Total -> Discount -> Delivery Fee -> Tax"));
    }

    // ---------- State pattern ----------
    private static void stateTests() {
        System.out.println("\n-- State pattern / cancellation rule --");
        KU2636159Product p = product("S1", KU2636159ProductCategory.FRUITS, 2500, 100);

        KU2636159DeliveryOrder o1 = order(p, 1);
        check("New order starts as Placed", o1.getStatusName().equals("Placed"));
        o1.dispatchOrder();
        check("Placed -> Out for Delivery", o1.getStatusName().equals("Out for Delivery"));
        check("Cancel after Out for Delivery rejected", rejects(o1::cancelOrder));
        o1.deliverOrder();
        check("Out for Delivery -> Delivered", o1.getStatusName().equals("Delivered"));
        check("Cancel after Delivered rejected", rejects(o1::cancelOrder));
        check("Dispatch after Delivered rejected", rejects(o1::dispatchOrder));

        KU2636159DeliveryOrder o2 = order(p, 1);
        check("Deliver before dispatch rejected", rejects(o2::deliverOrder));

        // cancelling while Placed is allowed and the stock must come back
        KU2636159Customer c = sampleCustomer();
        KU2636159Product tracked = product("S2", KU2636159ProductCategory.FRUITS, 2500, 100);
        KU2636159DeliveryOrder o3 = new KU2636159OrderBuilder().setCustomer(c).addProduct(tracked, 5)
                .setDeliveryDate(TOMORROW).setDeliveryTimeSlot(SLOT).build();
        c.placeOrder(o3);
        check("Stock reduced when the order is placed (100 -> 95)", tracked.getStockQuantity() == 95);
        o3.cancelOrder();
        check("Cancel while Placed -> Cancelled", o3.getStatusName().equals("Cancelled"));
        check("Stock restored after cancellation (back to 100)", tracked.getStockQuantity() == 100);
        check("Cancelling twice rejected", rejects(o3::cancelOrder));
        check("Customer cannot cancel an unknown order id", rejects(() -> c.cancelOrder("ORD-0000")));
    }

    // ---------- Observer pattern ----------
    private static void observerTests() {
        System.out.println("\n-- Observer pattern / notifications --");
        KU2636159Product p = product("O1", KU2636159ProductCategory.FRUITS, 2500, 100);
        KU2636159DeliveryOrder o = order(p, 1);

        List<String> received = new ArrayList<>();
        KU2636159OrderObserver listener = (ord, msg) -> received.add(msg);   // counts the notifications
        o.attachObserver(listener);
        o.dispatchOrder();
        o.deliverOrder();
        check("Observer told on each status change (2 changes)", received.size() == 2);
        check("Notification text shows old and new status", received.get(0).contains("Placed") && received.get(0).contains("Out for Delivery"));

        KU2636159DeliveryOrder o2 = order(p, 1);
        List<String> received2 = new ArrayList<>();
        KU2636159OrderObserver listener2 = (ord, msg) -> received2.add(msg);
        o2.attachObserver(listener2);
        o2.cancelOrder();
        check("Observer told when the order is cancelled", received2.size() == 1);

        KU2636159DeliveryOrder o3 = order(p, 1);
        List<String> received3 = new ArrayList<>();
        KU2636159OrderObserver listener3 = (ord, msg) -> received3.add(msg);
        o3.attachObserver(listener3);
        o3.detachObserver(listener3);
        o3.dispatchOrder();
        check("Detached observer gets nothing", received3.isEmpty());
    }
}
