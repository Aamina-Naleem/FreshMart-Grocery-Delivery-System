// Strategy for the Dairy category. Values come from Table 1 in the brief:
// delivery fee LKR 400.0, minimum order LKR 3000.0, discount 8%, tax 8%.
public class KU2636159DairyPricing implements KU2636159PricingStrategy {

    private final double deliveryFee = 400.0;
    private final double minimumOrderValue = 3000.0;
    private final double discountRate = 0.08;
    private final double taxRate = 0.08;

    @Override
    public double calculateDeliveryFee() {
        return deliveryFee;
    }

    // the discount is only given if the whole order is above LKR 10,000
    @Override
    public double calculateDiscount(double productTotal, double orderValue) {
        if (orderValue > DISCOUNT_THRESHOLD) {
            return productTotal * discountRate;
        }
        return 0.0;
    }

    @Override
    public double calculateTax(double categorySubtotal) {
        return categorySubtotal * taxRate;
    }

    @Override
    public double getMinimumOrderValue() {
        return minimumOrderValue;
    }
}
