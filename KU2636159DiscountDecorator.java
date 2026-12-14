import java.util.Map;

// Step 2 of the bill: take off the category discount.
// Discount is only given if the order value is more than LKR 10,000.
public class KU2636159DiscountDecorator extends KU2636159BillDecorator {

    private final KU2636159DeliveryOrder order;

    public KU2636159DiscountDecorator(KU2636159BillComponent component, KU2636159DeliveryOrder order) {
        super(component);
        this.order = order;
    }

    @Override
    public double calculateAmount() {
        return component.calculateAmount() - totalDiscount(order);
    }

    @Override
    public String getDescription() {
        return component.getDescription() + " -> Discount";
    }

    // discount for ONE category. The tax decorator also needs this, so it is
    // static and shared - that way both layers always use the same discount rule.
    static double categoryDiscount(KU2636159DeliveryOrder order, KU2636159ProductCategory cat, double catSubtotal) {
        return KU2636159PricingStrategy.forCategory(cat).calculateDiscount(catSubtotal, order.calculateTotal());
    }

    // adds up the discount of every category in the order
    static double totalDiscount(KU2636159DeliveryOrder order) {
        double discount = 0;
        for (Map.Entry<KU2636159ProductCategory, Double> e : order.getCategorySubtotals().entrySet()) {
            discount += categoryDiscount(order, e.getKey(), e.getValue());
        }
        return discount;
    }
}
