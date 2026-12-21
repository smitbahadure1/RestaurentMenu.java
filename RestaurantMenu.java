import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Spice & Ledger - Restaurant Menu Finder (Single-File Java CMD Program)
 * Demonstrates Searching (Linear Search, Binary Search) and
 * Sorting (Bubble Sort, Selection Sort, Merge Sort) in one file.
 *
 * Compile & Run:
 *   javac RestaurantMenu.java
 *   java RestaurantMenu
 */
public class RestaurantMenu {

    static class Dish {
        final int id;
        final String name;
        final String category;
        final int price;
        final double rating;
        final int prep;

        Dish(int id, String name, String category, int price, double rating, int prep) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.price = price;
            this.rating = rating;
            this.prep = prep;
        }

        double getNumericField(String key) {
            switch (key) {
                case "id":
                    return id;
                case "price":
                    return price;
                case "rating":
                    return rating;
                case "prep":
                    return prep;
                default:
                    return id;
            }
        }
    }

    static class SearchResult {
        final String algorithm;
        final String complexity;
        final List<Dish> matches;
        final int comparisons;
        final List<String> trace;

        SearchResult(String algorithm, String complexity, List<Dish> matches, int comparisons, List<String> trace) {
            this.algorithm = algorithm;
            this.complexity = complexity;
            this.matches = matches;
            this.comparisons = comparisons;
            this.trace = trace;
        }
    }

    static class SortResult {
        final String algorithm;
        final String complexity;
        final List<Dish> sorted;
        final int comparisons;
        final int moves;
        final String moveLabel;

        SortResult(String algorithm, String complexity, List<Dish> sorted, int comparisons, int moves, String moveLabel) {
            this.algorithm = algorithm;
            this.complexity = complexity;
            this.sorted = sorted;
            this.comparisons = comparisons;
            this.moves = moves;
            this.moveLabel = moveLabel;
        }
    }

    static List<Dish> createInitialMenu() {
        List<Dish> menu = new ArrayList<>();
        menu.add(new Dish(107, "Margherita Pizza", "Italian", 240, 4.5, 18));
        menu.add(new Dish(102, "Paneer Tikka Masala", "Main Course", 280, 4.8, 22));
        menu.add(new Dish(112, "Cold Coffee", "Beverage", 110, 4.2, 6));
        menu.add(new Dish(104, "Veg Hakka Noodles", "Chinese", 190, 4.3, 14));
        menu.add(new Dish(109, "Chocolate Brownie", "Dessert", 150, 4.9, 8));
        menu.add(new Dish(101, "Tomato Basil Soup", "Starter", 130, 4.1, 10));
        menu.add(new Dish(114, "Mango Lassi", "Beverage", 95, 4.6, 5));
        menu.add(new Dish(106, "Butter Naan", "Bread", 60, 4.4, 7));
        menu.add(new Dish(111, "Pasta Alfredo", "Italian", 260, 4.5, 16));
        menu.add(new Dish(103, "Crispy Spring Rolls", "Starter", 160, 4.0, 12));
        menu.add(new Dish(113, "Gulab Jamun", "Dessert", 95, 4.7, 6));
        menu.add(new Dish(108, "Dal Makhani", "Main Course", 240, 4.8, 24));
        menu.add(new Dish(105, "Masala Dosa", "South Indian", 140, 4.6, 11));
        menu.add(new Dish(110, "Chilli Paneer", "Chinese", 220, 4.4, 15));
        return menu;
    }

    // ---------- SEARCHING ALGORITHMS ----------

    static SearchResult linearSearch(List<Dish> dishes, String query) {
        String term = query == null ? "" : query.trim().toLowerCase();
        List<Dish> matches = new ArrayList<>();
        List<String> trace = new ArrayList<>();
        int comparisons = 0;

        if (term.isEmpty()) {
            trace.add("Enter a dish name or category (e.g. Paneer, Italian).");
            return new SearchResult("Linear Search", "O(n)", new ArrayList<>(dishes), 0, trace);
        }

        for (Dish d : dishes) {
            comparisons++;
            boolean isMatch = d.name.toLowerCase().contains(term)
                || d.category.toLowerCase().contains(term)
                || String.valueOf(d.id).equals(term);

            trace.add(String.format("Step %d: Checked #%d \"%s\" (%s) -> %s",
                comparisons, d.id, d.name, d.category, isMatch ? "MATCH" : "skip"));

            if (isMatch) {
                matches.add(d);
            }
        }

        return new SearchResult("Linear Search", "O(n)", matches, comparisons, trace);
    }

    static SearchResult binarySearch(List<Dish> dishes, String key, String rawTarget) {
        List<String> trace = new ArrayList<>();
        int target;
        try {
            target = Integer.parseInt(rawTarget.trim());
        } catch (Exception e) {
            trace.add("Please enter a valid whole number.");
            return new SearchResult("Binary Search", "O(log n)", new ArrayList<>(), 0, trace);
        }

        List<Dish> sorted = mergeSort(dishes, key, "asc").sorted;
        trace.add("Prepared " + sorted.size() + " dishes by " + ("id".equals(key) ? "Dish Code" : "Price") + " for quick lookup.");

        int low = 0;
        int high = sorted.size() - 1;
        int comparisons = 0;
        int foundIndex = -1;

        while (low <= high) {
            int mid = (low + high) / 2;
            int midVal = (int) sorted.get(mid).getNumericField(key);
            comparisons++;

            if (midVal == target) {
                foundIndex = mid;
                trace.add(String.format("Check %d: range [%d..%d], mid=%d -> #%d \"%s\" (%s=%d) == %d (FOUND)",
                    comparisons, low, high, mid, sorted.get(mid).id, sorted.get(mid).name, key, midVal, target));
                break;
            } else if (midVal < target) {
                trace.add(String.format("Check %d: range [%d..%d], mid=%d -> %s=%d < %d (search right half)",
                    comparisons, low, high, mid, key, midVal, target));
                low = mid + 1;
            } else {
                trace.add(String.format("Check %d: range [%d..%d], mid=%d -> %s=%d > %d (search left half)",
                    comparisons, low, high, mid, key, midVal, target));
                high = mid - 1;
            }
        }

        List<Dish> matches = new ArrayList<>();
        if (foundIndex != -1) {
            int left = foundIndex;
            while (left - 1 >= 0 && (int) sorted.get(left - 1).getNumericField(key) == target) {
                left--;
            }
            int right = foundIndex;
            while (right + 1 < sorted.size() && (int) sorted.get(right + 1).getNumericField(key) == target) {
                right++;
            }
            for (int i = left; i <= right; i++) {
                matches.add(sorted.get(i));
            }
        } else {
            trace.add("Result: No dish found with " + key + "=" + target + " after " + comparisons + " check(s).");
        }

        return new SearchResult("Binary Search", "O(log n)", matches, comparisons, trace);
    }

    // ---------- SORTING ALGORITHMS ----------

    static int compareDishes(Dish a, Dish b, String key, String order) {
        int cmp = Double.compare(a.getNumericField(key), b.getNumericField(key));
        return "desc".equalsIgnoreCase(order) ? -cmp : cmp;
    }

    static SortResult bubbleSort(List<Dish> dishes, String key, String order) {
        List<Dish> arr = new ArrayList<>(dishes);
        int comparisons = 0;
        int swaps = 0;

        for (int i = 0; i < arr.size() - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < arr.size() - 1 - i; j++) {
                comparisons++;
                if (compareDishes(arr.get(j), arr.get(j + 1), key, order) > 0) {
                    Dish tmp = arr.get(j);
                    arr.set(j, arr.get(j + 1));
                    arr.set(j + 1, tmp);
                    swaps++;
                    swapped = true;
                }
            }
            if (!swapped) break;
        }

        return new SortResult("Bubble Sort", "O(n^2)", arr, comparisons, swaps, "swaps");
    }

    static SortResult selectionSort(List<Dish> dishes, String key, String order) {
        List<Dish> arr = new ArrayList<>(dishes);
        int comparisons = 0;
        int swaps = 0;

        for (int i = 0; i < arr.size() - 1; i++) {
            int bestIdx = i;
            for (int j = i + 1; j < arr.size(); j++) {
                comparisons++;
                if (compareDishes(arr.get(j), arr.get(bestIdx), key, order) < 0) {
                    bestIdx = j;
                }
            }
            if (bestIdx != i) {
                Dish tmp = arr.get(i);
                arr.set(i, arr.get(bestIdx));
                arr.set(bestIdx, tmp);
                swaps++;
            }
        }

        return new SortResult("Selection Sort", "O(n^2)", arr, comparisons, swaps, "swaps");
    }

    static SortResult mergeSort(List<Dish> dishes, String key, String order) {
        int[] counters = new int[2]; // [0] = comparisons, [1] = writes
        List<Dish> sorted = mergeSortDivide(new ArrayList<>(dishes), key, order, counters);
        return new SortResult("Merge Sort", "O(n log n)", sorted, counters[0], counters[1], "writes");
    }

    static List<Dish> mergeSortDivide(List<Dish> arr, String key, String order, int[] counters) {
        if (arr.size() <= 1) {
            return arr;
        }
        int mid = arr.size() / 2;
        List<Dish> left = mergeSortDivide(new ArrayList<>(arr.subList(0, mid)), key, order, counters);
        List<Dish> right = mergeSortDivide(new ArrayList<>(arr.subList(mid, arr.size())), key, order, counters);
        return merge(left, right, key, order, counters);
    }

    static List<Dish> merge(List<Dish> left, List<Dish> right, String key, String order, int[] counters) {
        List<Dish> merged = new ArrayList<>(left.size() + right.size());
        int i = 0;
        int j = 0;

        while (i < left.size() && j < right.size()) {
            counters[0]++;
            counters[1]++;
            if (compareDishes(left.get(i), right.get(j), key, order) <= 0) {
                merged.add(left.get(i++));
            } else {
                merged.add(right.get(j++));
            }
        }
        while (i < left.size()) {
            merged.add(left.get(i++));
            counters[1]++;
        }
        while (j < right.size()) {
            merged.add(right.get(j++));
            counters[1]++;
        }
        return merged;
    }

    static SortResult sortDishes(List<Dish> dishes, String algorithm, String key, String order) {
        if ("bubble".equalsIgnoreCase(algorithm)) {
            return bubbleSort(dishes, key, order);
        } else if ("selection".equalsIgnoreCase(algorithm)) {
            return selectionSort(dishes, key, order);
        }
        return mergeSort(dishes, key, order);
    }

    // ---------- CMD DISPLAY & MENU ----------

    static void printMenuTable(List<Dish> dishes, String title) {
        System.out.println("\n=== " + title + " (" + dishes.size() + " items) ===");
        if (dishes.isEmpty()) {
            System.out.println("  (No matching dishes)");
            return;
        }
        System.out.printf("  %-5s %-22s %-14s %-9s %-8s %s%n", "ID", "Dish Name", "Category", "Price", "Rating", "Prep");
        System.out.println("  --------------------------------------------------------------------");
        for (Dish d : dishes) {
            System.out.printf("  #%-4d %-22s %-14s Rs.%-6d %-8.1f %d min%n",
                d.id, d.name, d.category, d.price, d.rating, d.prep);
        }
    }

    static void printBill(Map<Integer, Integer> cart, List<Dish> allDishes) {
        System.out.println("\n====================================================");
        System.out.println("           SPICE & LEDGER - FINAL BILL              ");
        System.out.println("====================================================");
        if (cart.isEmpty()) {
            System.out.println("  Your order is empty.");
            System.out.println("====================================================");
            return;
        }
        System.out.printf("  %-5s %-20s %-5s %-8s %s%n", "Code", "Dish Name", "Qty", "Rate", "Amount");
        System.out.println("  --------------------------------------------------");
        int subtotal = 0;
        for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
            int dishId = entry.getKey();
            int qty = entry.getValue();
            Dish dish = allDishes.stream().filter(d -> d.id == dishId).findFirst().orElse(null);
            if (dish != null) {
                int amount = dish.price * qty;
                subtotal += amount;
                System.out.printf("  #%-4d %-20s %-5d Rs.%-5d Rs.%d%n",
                    dishId, dish.name, qty, dish.price, amount);
            }
        }
        double gst = subtotal * 0.05;
        double grandTotal = subtotal + gst;
        System.out.println("  --------------------------------------------------");
        System.out.printf("  %-39s Rs.%d%n", "Subtotal:", subtotal);
        System.out.printf("  %-39s Rs.%.2f%n", "GST (5%):", gst);
        System.out.printf("  %-39s Rs.%.2f%n", "GRAND TOTAL:", grandTotal);
        System.out.println("====================================================");
        System.out.println("        Thank you for dining with us!");
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        List<Dish> allDishes = createInitialMenu();
        List<Dish> menu = createInitialMenu();
        Map<Integer, Integer> cart = new LinkedHashMap<>();

        System.out.println("============================================================");
        System.out.println("  SPICE & LEDGER - RESTAURANT MENU & ORDER SYSTEM");
        System.out.println("  Browse Dishes, Find Favorites, and Place Your Order");
        System.out.println("============================================================");

        while (true) {
            System.out.println("\nChoose an option:");
            System.out.println("  1. View Full Menu");
            System.out.println("  2. Search Dish by Name or Category");
            System.out.println("  3. Find Dish by Dish Code or Price");
            System.out.println("  4. Order & Billing System");
            System.out.println("  5. Exit");
            System.out.print("Enter choice (1-5): ");

            if (!scanner.hasNextLine()) {
                System.out.println("\nExiting.");
                break;
            }
            String choice = scanner.nextLine().trim();

            if ("1".equals(choice)) {
                printMenuTable(menu, "FULL RESTAURANT MENU");

            } else if ("2".equals(choice)) {
                System.out.print("Enter dish name or category (e.g. Paneer, Italian): ");
                if (!scanner.hasNextLine()) break;
                String query = scanner.nextLine().trim();
                SearchResult res = linearSearch(menu, query);
                System.out.println("\n--- Searching Menu ---");
                for (String line : res.trace) {
                    System.out.println("  " + line);
                }
                System.out.println("Checked " + res.comparisons + " dishes, found " + res.matches.size() + " matching dish(es).");
                printMenuTable(res.matches, "MATCHING DISHES");

            } else if ("3".equals(choice)) {
                System.out.println("  Find by: [1] Dish Code (101-114)   [2] Exact Price (Rs.)");
                System.out.print("  Pick 1 or 2: ");
                if (!scanner.hasNextLine()) break;
                String sub = scanner.nextLine().trim();
                String key = "1".equals(sub) ? "id" : "2".equals(sub) ? "price" : null;
                if (key == null) {
                    System.out.println("  Invalid option.");
                    continue;
                }
                System.out.print("  Enter exact " + ("id".equals(key) ? "Dish Code" : "Price") + ": ");
                if (!scanner.hasNextLine()) break;
                String rawVal = scanner.nextLine().trim();

                SearchResult res = binarySearch(menu, key, rawVal);
                System.out.println("\n--- Quick Dish Lookup (" + ("id".equals(key) ? "Dish Code" : "Price") + ") ---");
                for (String line : res.trace) {
                    System.out.println("  " + line);
                }
                System.out.println("Found " + res.matches.size() + " dish(es) in " + res.comparisons + " step(s).");
                printMenuTable(res.matches, "FOUND DISHES");

            } else if ("4".equals(choice)) {
                while (true) {
                    System.out.println("\n--- ORDER & BILLING SYSTEM ---");
                    System.out.println("  1. Add Dish to Order (with Quantity)");
                    System.out.println("  2. Remove Dish from Order");
                    System.out.println("  3. View / Print Final Bill");
                    System.out.println("  4. Clear Current Order");
                    System.out.println("  5. Back to Main Menu");
                    System.out.print("  Enter billing option (1-5): ");
                    if (!scanner.hasNextLine()) break;
                    String billChoice = scanner.nextLine().trim();

                    if ("1".equals(billChoice)) {
                        printMenuTable(menu, "FULL RESTAURANT MENU");
                        System.out.print("  Enter Dish Code to add: ");
                        if (!scanner.hasNextLine()) break;
                        String rawId = scanner.nextLine().trim();
                        try {
                            int dishId = Integer.parseInt(rawId);
                            Dish found = allDishes.stream().filter(d -> d.id == dishId).findFirst().orElse(null);
                            if (found == null) {
                                System.out.println("  Dish Code #" + dishId + " not found.");
                                continue;
                            }
                            System.out.print("  Enter quantity for " + found.name + " (default 1): ");
                            if (!scanner.hasNextLine()) break;
                            String rawQty = scanner.nextLine().trim();
                            int qty = rawQty.isEmpty() ? 1 : Integer.parseInt(rawQty);
                            if (qty <= 0) {
                                System.out.println("  Quantity must be at least 1.");
                                continue;
                            }
                            cart.put(dishId, cart.getOrDefault(dishId, 0) + qty);
                            System.out.println("  Added " + qty + " x " + found.name + " to order.");
                        } catch (NumberFormatException e) {
                            System.out.println("  Please enter valid whole numbers.");
                        }

                    } else if ("2".equals(billChoice)) {
                        if (cart.isEmpty()) {
                            System.out.println("  Your order is already empty.");
                            continue;
                        }
                        printBill(cart, allDishes);
                        System.out.print("  Enter Dish Code to remove: ");
                        if (!scanner.hasNextLine()) break;
                        String rawId = scanner.nextLine().trim();
                        try {
                            int dishId = Integer.parseInt(rawId);
                            if (cart.remove(dishId) != null) {
                                System.out.println("  Removed Dish Code #" + dishId + " from order.");
                            } else {
                                System.out.println("  Dish Code #" + dishId + " is not in your order.");
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("  Invalid Dish Code.");
                        }

                    } else if ("3".equals(billChoice)) {
                        printBill(cart, allDishes);

                    } else if ("4".equals(billChoice)) {
                        cart.clear();
                        System.out.println("  Order cleared.");

                    } else if ("5".equals(billChoice)) {
                        break;

                    } else {
                        System.out.println("  Invalid option. Please enter 1 to 5.");
                    }
                }

            } else if ("5".equals(choice)) {
                System.out.println("Thank you for visiting Spice & Ledger!");
                break;

            } else {
                System.out.println("Invalid choice. Please enter 1 to 5.");
            }
        }
        scanner.close();
    }
}
