// Administrator - the shop admin who manages products and stock.
// It uses the InventoryManager for stock work and the ProductCatalog for the product list.
public class KU2636159Administrator {

    private final String adminId;
    private final String username;
    private final String password;
    private final KU2636159ProductCatalog catalog;
    private final KU2636159InventoryManager inventoryManager;

    public KU2636159Administrator(String adminId, String username, String password,
                                  KU2636159ProductCatalog catalog, KU2636159InventoryManager inventoryManager) {
        this.adminId = adminId;
        this.username = username;
        this.password = password;
        this.catalog = catalog;
        this.inventoryManager = inventoryManager;
    }

    // checks the username and password typed at login
    public boolean authenticate(String user, String pass) {
        return username.equals(user) && password.equals(pass);
    }

    // ---------- product management ----------
    public void addProduct(KU2636159Product product) {
        catalog.addProduct(product);
    }

    public void updateProduct(String productId, String newName, KU2636159ProductCategory newCategory, double newPrice) {
        KU2636159Product p = catalog.searchById(productId);
        if (p == null) {
            throw new IllegalArgumentException("No product with ID " + productId);
        }
        // price goes first because it is the one that can fail validation,
        // that way the name/category don't get changed if the price is wrong
        p.updatePrice(newPrice);
        p.setProductName(newName);
        p.setCategory(newCategory);
    }

    public void removeProduct(String productId) {
        catalog.removeProduct(productId);
    }

    // ---------- stock management ----------
    public void updateStock(String productId, int qty) {
        inventoryManager.updateStock(productId, qty);
    }

    public void updateStockStatus(String productId, KU2636159StockStatus s) {
        inventoryManager.updateStockStatus(productId, s);
    }

    public void viewInventoryByCategory(KU2636159ProductCategory c) {
        inventoryManager.viewInventoryByCategory(c);
    }

    public String getAdminId() { return adminId; }

    public String getUsername() { return username; }
}
