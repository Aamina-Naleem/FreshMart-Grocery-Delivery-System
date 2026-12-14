// The base layer of the bill - step 1: product total = sum of (unit price x quantity).
// The other layers get wrapped around this one.
public class KU2636159ProductTotal implements KU2636159BillComponent {

    private final KU2636159DeliveryOrder order;

    public KU2636159ProductTotal(KU2636159DeliveryOrder order) {
        this.order = order;
    }

    @Override
    public double calculateAmount() {
        return order.calculateTotal();
    }

    @Override
    public String getDescription() {
        return "Product Total";
    }
}
