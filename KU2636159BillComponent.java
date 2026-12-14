// DECORATOR PATTERN - the component interface.
// The plain product total and every decorator (discount, delivery fee, tax) all
// implement this, so they can be wrapped inside each other like layers.
public interface KU2636159BillComponent {

    double calculateAmount();

    String getDescription();
}
