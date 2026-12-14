import java.util.List;

// InventoryManager - handles the stock side of things for the administrator
// (updating stock, checking stock and showing inventory by category).
public class KU2636159InventoryManager {

    private final KU2636159ProductCatalog productCatalog;

    public KU2636159InventoryManager(KU2636159ProductCatalog productCatalog) {
        this.productCatalog = productCatalog;
    }

    // small helper so I don't repeat the "not found" check in every method
    private KU2636159Product find(String id) {
        KU2636159Product p = productCatalog.searchById(id);
        if (p == null) {
            throw new IllegalArgumentException("No product with ID " + id);
        }
        return p;
    }

    // changes the stock quantity (status is updated automatically inside Product)
    public void updateStock(String productId, int quantity) {
        find(productId).updateStock(quantity);
    }

    // changes the stock status manually
    public void updateStockStatus(String productId, KU2636159StockStatus status) {
        find(productId).setStockStatus(status);
    }

    // true if the product can currently be ordered
    public boolean checkStock(String productId) {
        return find(productId).checkAvailability();
    }

    // prints the inventory of one category. If category is null it prints every category.
    public void viewInventoryByCategory(KU2636159ProductCategory category) {
        for (KU2636159ProductCategory c : KU2636159ProductCategory.values()) {
            if (category != null && c != category) {
                continue; // skip the categories that were not asked for
            }
            List<KU2636159Product> list = productCatalog.getProductsByCategory(c);
            System.out.println("\n--- " + c + " (" + list.size() + " products) ---");
            if (list.isEmpty()) {
                System.out.println("No products in this category.");
                continue;
            }
            System.out.println(KU2636159Product.header());
            for (KU2636159Product p : list) {
                System.out.println(p);
            }
        }
    }
}
