import java.time.LocalDate;

// Invoice - the final bill for an order.
// The amounts are calculated with the Decorator pattern: the product total is
// wrapped by the discount, then the delivery fee, then the tax (same order as the brief).
public class KU2636159Invoice {

    private static int counter = 5000;   // for invoice ids like INV-5001

    private final String invoiceId;
    private final LocalDate invoiceDate;
    private final KU2636159DeliveryOrder order;
    private double productTotal;
    private double discount;
    private double deliveryFee;
    private double tax;
    private double finalAmount;
    private String billLayers;           // text showing which layers were used

    public KU2636159Invoice(KU2636159DeliveryOrder order) {
        counter++;
        this.invoiceId = "INV-" + counter;
        this.invoiceDate = LocalDate.now();
        this.order = order;
        generateInvoice();
    }

    // Builds the layers one by one and works out each amount.
    // Each layer's amount minus the layer before it gives that step's value.
    public void generateInvoice() {
        KU2636159BillComponent base = new KU2636159ProductTotal(order);                         // step 1
        KU2636159BillComponent afterDiscount = new KU2636159DiscountDecorator(base, order);     // step 2
        KU2636159BillComponent afterFee = new KU2636159DeliveryFeeDecorator(afterDiscount, order); // step 3
        KU2636159BillComponent afterTax = new KU2636159TaxDecorator(afterFee, order);           // step 4

        productTotal = round(base.calculateAmount());
        discount = round(base.calculateAmount() - afterDiscount.calculateAmount());
        deliveryFee = round(afterFee.calculateAmount() - afterDiscount.calculateAmount());
        tax = round(afterTax.calculateAmount() - afterFee.calculateAmount());
        finalAmount = round(afterTax.calculateAmount());   // step 5: final payable amount
        billLayers = afterTax.getDescription();
    }

    // rounds to 2 decimal places (money)
    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    // prints the invoice with everything the brief asks for:
    // customer details, product details, product total, discount, delivery fee, tax, final amount
    public void displayInvoice() {
        KU2636159Customer c = order.getCustomer();
        String line = "=".repeat(86);

        System.out.println("\n" + line);
        System.out.println("                         FRESHMART GROCERY DELIVERY - INVOICE");
        System.out.println(line);
        System.out.printf("Invoice ID : %-12s Invoice Date : %s%n", invoiceId, invoiceDate);
        System.out.printf("Order ID   : %-12s Status       : %s%n", order.getOrderId(), order.getStatusName());
        System.out.println("-".repeat(86));

        // customer details
        System.out.println("CUSTOMER DETAILS");
        System.out.println("  Name     : " + c.getFullName() + "   (NIC " + c.getNic() + ")");
        System.out.println("  Contact  : " + c.getContactNumber() + "   Email: " + c.getEmail());
        System.out.println("  Address  : " + c.getDeliveryAddress());
        System.out.println("  Delivery : " + order.getDeliveryDate() + ", " + order.getDeliveryTimeSlot());
        System.out.println("-".repeat(86));

        // product details
        System.out.printf("%-6s %-24s %-21s %12s %5s %14s%n", "ID", "Product", "Category", "Unit Price", "Qty", "Subtotal");
        for (KU2636159OrderItem item : order.getItems()) {
            KU2636159Product p = item.getProduct();
            System.out.printf("%-6s %-24s %-21s %,12.2f %5d %,14.2f%n", p.getProductId(), p.getProductName(),
                    p.getCategory(), item.getUnitPrice(), item.getQuantity(), item.getSubtotal());
        }
        System.out.println("-".repeat(86));

        // bill calculation
        System.out.printf("%-60s LKR %,15.2f%n", "Product total", productTotal);
        String discountText = (discount > 0) ? "Discount applied (order > LKR 10,000)"
                                             : "Discount (order not above LKR 10,000)";
        System.out.printf("%-60s LKR %,15.2f%n", discountText, -discount);
        System.out.printf("%-60s LKR %,15.2f%n", "Delivery fee", deliveryFee);
        System.out.printf("%-60s LKR %,15.2f%n", "Tax added", tax);
        System.out.println("-".repeat(86));
        System.out.printf("%-60s LKR %,15.2f%n", "FINAL PAYABLE AMOUNT", finalAmount);
        System.out.println(line);
        System.out.println("Bill layers: " + billLayers);
    }

    public String getInvoiceId() { return invoiceId; }

    public LocalDate getInvoiceDate() { return invoiceDate; }

    public double getProductTotal() { return productTotal; }

    public double getDiscount() { return discount; }

    public double getDeliveryFee() { return deliveryFee; }

    public double getTax() { return tax; }

    public double getFinalAmount() { return finalAmount; }
}
