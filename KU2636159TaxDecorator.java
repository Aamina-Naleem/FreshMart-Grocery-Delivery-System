import java.util.Map;

// Step 4 of the bill: add tax.
// Tax is worked out per category, on the value AFTER the discount
// (the brief says the discount is taken before tax).
public class KU2636159TaxDecorator extends KU2636159BillDecorator {

    private final KU2636159DeliveryOrder order;

    public KU2636159TaxDecorator(KU2636159BillComponent component, KU2636159DeliveryOrder order) {
        super(component);
        this.order = order;
    }

    @Override
    public double calculateAmount() {
        double tax = 0;
        for (Map.Entry<KU2636159ProductCategory, Double> e : order.getCategorySubtotals().entrySet()) {
            double discount = KU2636159DiscountDecorator.categoryDiscount(order, e.getKey(), e.getValue());
            double afterDiscount = e.getValue() - discount;
            tax += KU2636159PricingStrategy.forCategory(e.getKey()).calculateTax(afterDiscount);
        }
        return component.calculateAmount() + tax;
    }

    @Override
    public String getDescription() {
        return component.getDescription() + " -> Tax";
    }
}
