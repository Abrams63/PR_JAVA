import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final List<Product> catalog = new ArrayList<>();
    private static final List<Order> orderHistory = new ArrayList<>();
    private static final Cart cart = new Cart();

    public static void main(String[] args) {
        Category electronics = new Category(1, "Електроніка");
        Category smartphones = new Category(2, "Смартфони");
        Category accessories = new Category(3, "Аксесуари");

        catalog.add(new Product(1, "Ноутбук", 19999.99, "Високопродуктивний ноутбук для роботи та ігор", electronics));
        catalog.add(new Product(2, "Смартфон", 12999.50, "Смартфон з великим екраном та високою автономністю", smartphones));
        catalog.add(new Product(3, "Навушники", 2499.00, "Бездротові навушники з шумозаглушенням", accessories));
        catalog.add(new Product(4, "Планшет", 9999.00, "Планшет для навчання та розваг", electronics));
        catalog.add(new Product(5, "Чохол для смартфона", 399.00, "Силіконовий чохол", accessories));

        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\nВиберіть опцію:");
            System.out.println("1 - Переглянути список товарів");
            System.out.println("2 - Додати товар до кошика");
            System.out.println("3 - Переглянути кошик");
            System.out.println("4 - Видалити товар з кошика");
            System.out.println("5 - Зробити замовлення");
            System.out.println("6 - Історія замовлень");
            System.out.println("7 - Пошук товарів за назвою або категорією");
            System.out.println("0 - Вийти");

            int choice = readInt(scanner);

            switch (choice) {
                case 1:
                    printProducts(catalog);
                    break;
                case 2: {
                    System.out.println("Введіть ID товару для додавання до кошика:");
                    Product product = findById(readInt(scanner));
                    if (product != null) {
                        cart.addProduct(product);
                        System.out.println("Додано до кошика: " + product.getName());
                    } else {
                        System.out.println("Товар з таким ID не знайдено");
                    }
                    break;
                }
                case 3:
                    System.out.println(cart);
                    break;
                case 4: {
                    if (cart.isEmpty()) {
                        System.out.println("Кошик порожній.");
                        break;
                    }
                    System.out.println(cart);
                    System.out.println("Введіть ID товару для видалення з кошика:");
                    if (cart.removeProductById(readInt(scanner))) {
                        System.out.println("Товар видалено з кошика.");
                    } else {
                        System.out.println("Такого товару немає в кошику.");
                    }
                    break;
                }
                case 5:
                    if (cart.isEmpty()) {
                        System.out.println("Кошик порожній. Додайте товари перед оформленням замовлення.");
                    } else {
                        Order order = new Order(cart);
                        orderHistory.add(order);
                        System.out.println("Замовлення оформлено:");
                        System.out.println(order);
                        cart.clear();
                    }
                    break;
                case 6:
                    if (orderHistory.isEmpty()) {
                        System.out.println("Історія замовлень порожня.");
                    } else {
                        for (Order order : orderHistory) {
                            System.out.println(order);
                            System.out.println();
                        }
                    }
                    break;
                case 7: {
                    System.out.println("Введіть назву товару або категорії:");
                    String query = scanner.nextLine().trim();
                    List<Product> found = search(query);
                    if (found.isEmpty()) {
                        System.out.println("Нічого не знайдено.");
                    } else {
                        printProducts(found);
                    }
                    break;
                }
                case 0:
                    System.out.println("Дякуємо, що використовували наш магазин!");
                    return;
                default:
                    System.out.println("Невідома опція. Спробуйте ще раз.");
                    break;
            }
        }
    }

    private static List<Product> search(String query) {
        List<Product> result = new ArrayList<>();
        String q = query.toLowerCase();
        if (q.isEmpty()) {
            return result;
        }
        for (Product product : catalog) {
            if (product.getName().toLowerCase().contains(q)
                    || product.getCategory().getName().toLowerCase().contains(q)) {
                result.add(product);
            }
        }
        return result;
    }

    private static Product findById(int id) {
        for (Product product : catalog) {
            if (product.getId() == id) {
                return product;
            }
        }
        return null;
    }

    private static void printProducts(List<Product> products) {
        for (Product product : products) {
            System.out.println(product);
        }
    }

    private static int readInt(Scanner scanner) {
        while (true) {
            if (!scanner.hasNextLine()) {
                return 0;
            }
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Введіть число:");
            }
        }
    }
}
