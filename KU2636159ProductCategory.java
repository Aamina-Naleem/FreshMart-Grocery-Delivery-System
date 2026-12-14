// The four product categories from Table 1 of the coursework brief.
// Each one has a readable name that is shown in menus and on the invoice.
public enum KU2636159ProductCategory {
    VEGETABLES("Vegetables"),
    FRUITS("Fruits"),
    DAIRY("Dairy"),
    HOUSEHOLD_ESSENTIALS("Household Essentials");

    private final String displayName;

    KU2636159ProductCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    // so that printing a category shows "Dairy" instead of "DAIRY"
    @Override
    public String toString() {
        return displayName;
    }
}
