// OrderItem - one line of an order (a product and how many of it were ordered).
// The unit price is copied when the item is created, so if the admin changes the
// product price later, old orders keep the price the customer actually agreed to.
public class KU2636159OrderItem {

    private final KU2636159Product product;
    private int quantity;
    private final double unitPrice;
    private double subtotal;

    public KU2636159OrderItem(KU2636159Product product, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = product.getUnitPrice();
        calculateSubtotal();
    }

    // subtotal = unit price x quantity
    public double calculateSubtotal() {
        subtotal = unitPrice * quantity;
        return subtotal;
    }

    // used when the customer adds the same product again
    public void addQuantity(int extra) {
        quantity += extra;
        calculateSubtotal();
    }

    public KU2636159Product getProduct() { return product; }

    public int getQuantity() { return quantity; }

    public double getUnitPrice() { return unitPrice; }

    public double getSubtotal() { return subtotal; }
}
