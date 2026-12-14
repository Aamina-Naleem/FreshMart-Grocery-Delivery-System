// Step 3 of the bill: add the delivery fee.
// Assumption: an order is delivered in one trip, so if it has products from several
// categories we charge the highest delivery fee once (not one fee per category).
public class KU2636159DeliveryFeeDecorator extends KU2636159BillDecorator {

    private final KU2636159DeliveryOrder order;

    public KU2636159DeliveryFeeDecorator(KU2636159BillComponent component, KU2636159DeliveryOrder order) {
        super(component);
        this.order = order;
    }

    @Override
    public double calculateAmount() {
        double fee = 0;
        // find the highest fee among the categories in this order
        for (KU2636159ProductCategory c : order.getCategorySubtotals().keySet()) {
            fee = Math.max(fee, KU2636159PricingStrategy.forCategory(c).calculateDeliveryFee());
        }
        return component.calculateAmount() + fee;
    }

    @Override
    public String getDescription() {
        return component.getDescription() + " -> Delivery Fee";
    }
}
