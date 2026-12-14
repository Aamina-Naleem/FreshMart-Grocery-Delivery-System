// Strategy for the Fruits category. Values come from Table 1 in the brief:
// delivery fee LKR 350.0, minimum order LKR 2500.0, discount 5%, tax 5%.
public class KU2636159FruitsPricing implements KU2636159PricingStrategy {

    private final double deliveryFee = 350.0;
    private final double minimumOrderValue = 2500.0;
    private final double discountRate = 0.05;
    private final double taxRate = 0.05;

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
