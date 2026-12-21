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
            trace.add("Enter a dish name or category (e.g. Paneer, Italian) to run Linear Search.");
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
            trace.add("Please enter a valid whole number for Binary Search.");
            return new SearchResult("Binary Search", "O(log n)", new ArrayList<>(), 0, trace);
        }

        List<Dish> sorted = mergeSort(dishes, key, "asc").sorted;
        trace.add("Sorted " + sorted.size() + " dishes by " + key.toUpperCase() + " ascending before Binary Search.");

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
        System.out.println("\n=== CUSTOMER ORDER BILL ===");
        if (cart.isEmpty()) {
            System.out.println("  Bill is empty.");
            return;
        }
        int total = 0;
        for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
            int dishId = entry.getKey();
            int qty = entry.getValue();
            Dish dish = allDishes.stream().filter(d -> d.id == dishId).findFirst().orElse(null);
            if (dish != null) {
                int sub = dish.price * qty;
                total += sub;
                System.out.printf("  #%d %-22s x%-3d = Rs.%d%n", dishId, dish.name, qty, sub);
            }
        }
        System.out.println("  ------------------------------------------");
        System.out.println("  TOTAL PAYABLE: Rs." + total);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        List<Dish> allDishes = createInitialMenu();
        List<Dish> menu = createInitialMenu();
        Map<Integer, Integer> cart = new LinkedHashMap<>();

        System.out.println("============================================================");
        System.out.println("  SPICE & LEDGER - RESTAURANT MENU FINDER (JAVA CMD)");
        System.out.println("  Demonstrating Searching & Sorting Algorithms in Java");
        System.out.println("============================================================");

        while (true) {
            System.out.println("\nChoose an option:");
            System.out.println("  1. View Restaurant Menu");
            System.out.println("  2. Linear Search (by Name or Category)");
            System.out.println("  3. Binary Search (by Exact Dish ID or Price)");
            System.out.println("  4. Sort Menu (Bubble / Selection / Merge Sort)");
            System.out.println("  5. Reset Menu to Original Unsorted Order");
            System.out.println("  6. Add Dish to Order Bill / View Bill");
            System.out.println("  7. Exit");
            System.out.print("Enter choice (1-7): ");

            if (!scanner.hasNextLine()) {
                System.out.println("\nExiting.");
                break;
            }
            String choice = scanner.nextLine().trim();

            if ("1".equals(choice)) {
                printMenuTable(menu, "RESTAURANT MENU");

            } else if ("2".equals(choice)) {
                System.out.print("Enter dish name or category (e.g. Paneer, Italian): ");
                if (!scanner.hasNextLine()) break;
                String query = scanner.nextLine().trim();
                SearchResult res = linearSearch(menu, query);
                System.out.println("\n--- Linear Search Trace (O(n)) ---");
                for (String line : res.trace) {
                    System.out.println("  " + line);
                }
                System.out.println("Summary: Checked " + res.comparisons + " dishes, found " + res.matches.size() + " match(es).");
                printMenuTable(res.matches, "LINEAR SEARCH RESULTS");

            } else if ("3".equals(choice)) {
                System.out.println("  Search by: [1] Exact Dish ID (101-114)   [2] Exact Price (Rs.)");
                System.out.print("  Pick 1 or 2: ");
                if (!scanner.hasNextLine()) break;
                String sub = scanner.nextLine().trim();
                String key = "1".equals(sub) ? "id" : "2".equals(sub) ? "price" : null;
                if (key == null) {
                    System.out.println("  Invalid search key.");
                    continue;
                }
                System.out.print("  Enter exact " + key + ": ");
                if (!scanner.hasNextLine()) break;
                String rawVal = scanner.nextLine().trim();

                SearchResult res = binarySearch(menu, key, rawVal);
                System.out.println("\n--- Binary Search Trace on '" + key.toUpperCase() + "' (O(log n)) ---");
                for (String line : res.trace) {
                    System.out.println("  " + line);
                }
                System.out.println("Summary: Found " + res.matches.size() + " match(es) in " + res.comparisons + " comparison(s).");
                printMenuTable(res.matches, "BINARY SEARCH RESULTS");

            } else if ("4".equals(choice)) {
                System.out.println("  Algorithm: [1] Bubble Sort   [2] Selection Sort   [3] Merge Sort");
                System.out.print("  Pick algorithm (1-3): ");
                if (!scanner.hasNextLine()) break;
                String algoPick = scanner.nextLine().trim();

                System.out.println("  Sort by:   [1] Price Low->High  [2] Price High->Low  [3] Rating High->Low  [4] Prep Fast->Slow  [5] Dish ID");
                System.out.print("  Pick field (1-5): ");
                if (!scanner.hasNextLine()) break;
                String keyPick = scanner.nextLine().trim();

                String key;
                String order;
                switch (keyPick) {
                    case "1": key = "price"; order = "asc"; break;
                    case "2": key = "price"; order = "desc"; break;
                    case "3": key = "rating"; order = "desc"; break;
                    case "4": key = "prep"; order = "asc"; break;
                    case "5": key = "id"; order = "asc"; break;
                    default:
                        System.out.println("  Invalid sort field.");
                        continue;
                }

                String algo;
                if ("1".equals(algoPick)) algo = "bubble";
                else if ("2".equals(algoPick)) algo = "selection";
                else if ("3".equals(algoPick)) algo = "merge";
                else {
                    System.out.println("  Invalid algorithm.");
                    continue;
                }

                SortResult res = sortDishes(menu, algo, key, order);
                menu = res.sorted;

                System.out.printf("%nSorted using %s (%s): %d comparisons, %d %s.%n",
                    res.algorithm, res.complexity, res.comparisons, res.moves, res.moveLabel);
                printMenuTable(menu, "MENU SORTED BY " + key.toUpperCase() + " (" + order.toUpperCase() + ")");

            } else if ("5".equals(choice)) {
                menu = createInitialMenu();
                System.out.println("Menu reset to original unsorted order.");

            } else if ("6".equals(choice)) {
                printMenuTable(menu, "RESTAURANT MENU");
                System.out.print("Enter Dish ID to add (or press Enter just to view bill): ");
                if (!scanner.hasNextLine()) break;
                String rawId = scanner.nextLine().trim();
                if (!rawId.isEmpty()) {
                    try {
                        int dishId = Integer.parseInt(rawId);
                        Dish found = allDishes.stream().filter(d -> d.id == dishId).findFirst().orElse(null);
                        if (found != null) {
                            cart.put(dishId, cart.getOrDefault(dishId, 0) + 1);
                            System.out.println("Added #" + dishId + " " + found.name + " to bill.");
                        } else {
                            System.out.println("Dish ID #" + dishId + " not found.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid Dish ID.");
                    }
                }
                printBill(cart, allDishes);

            } else if ("7".equals(choice)) {
                System.out.println("Goodbye!");
                break;

            } else {
                System.out.println("Invalid choice. Please enter 1 to 7.");
            }
        }
        scanner.close();
    }
}
