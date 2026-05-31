import java.util.*;

/**
 * CSCI 4300 - Computation and Complexity
 * Branch and Bound: 0-1 Knapsack Problem
 * JomHantar Logistics - Optimal Package Loading System
 */
public class BranchAndBoundKnapsack {

    // -------------------------------------------------------------------------
    //  Package - represents one delivery item
    // -------------------------------------------------------------------------

    static class Package {
        String id;
        String description;
        double weight;
        double score;
        double ratio;

        Package(String id, String description, double weight, double score) {
            this.id          = id;
            this.description = description;
            this.weight      = weight;
            this.score       = score;
            this.ratio       = score / weight;
        }
    }

    // -------------------------------------------------------------------------
    //  Node - state space tree node for Branch and Bound
    // -------------------------------------------------------------------------

    static class Node implements Comparable<Node> {
        int      level;       // index of the last item decided
        double   weight;      // cumulative weight of included items
        double   value;       // cumulative priority score
        double   upperBound;  // fractional relaxation upper bound
        boolean[] included;   // selection path from root to this node

        Node(int n) {
            included = new boolean[n];
        }

        @Override
        public int compareTo(Node other) {
            // max-heap: node with highest upper bound dequeued first
            return Double.compare(other.upperBound, this.upperBound);
        }
    }

    // -------------------------------------------------------------------------
    //  Result - holds the optimal value and item selection
    // -------------------------------------------------------------------------

    static class Result {
        double   maxProfit;
        boolean[] selection;

        Result(double maxProfit, boolean[] selection) {
            this.maxProfit = maxProfit;
            this.selection = selection;
        }
    }

    // -------------------------------------------------------------------------
    //  Upper Bound - fractional knapsack relaxation (Dantzig 1957)
    //  Allows the next item to be fractionally included to fill remaining
    //  capacity, giving an optimistic (never underestimated) bound.
    // -------------------------------------------------------------------------

    static double computeUpperBound(Node node, int level, double capacity, Package[] pkgs) {
        double remWeight = capacity - node.weight;
        double bound     = node.value;
        int i = level + 1;

        while (i < pkgs.length && pkgs[i].weight <= remWeight) {
            bound     += pkgs[i].score;
            remWeight -= pkgs[i].weight;
            i++;
        }
        if (i < pkgs.length && remWeight > 0) {
            bound += (remWeight / pkgs[i].weight) * pkgs[i].score;
        }
        return bound;
    }

    // -------------------------------------------------------------------------
    //  Branch and Bound - best-first search with max-heap priority queue
    // -------------------------------------------------------------------------

    static int bbNodesExplored;
    static int bbNodesPruned;

    static Result branchAndBound(Package[] pkgs, double capacity) {
        bbNodesExplored = 0;
        bbNodesPruned   = 0;
        int n = pkgs.length;

        // Pre-sort descending by value-to-weight ratio for tighter bounds
        Arrays.sort(pkgs, (a, b) -> Double.compare(b.ratio, a.ratio));

        PriorityQueue<Node> pq = new PriorityQueue<>();

        Node root       = new Node(n);
        root.level      = -1;
        root.weight     = 0;
        root.value      = 0;
        root.upperBound = computeUpperBound(root, -1, capacity, pkgs);
        pq.add(root);

        double    maxProfit     = 0;
        boolean[] bestSelection = new boolean[n];

        while (!pq.isEmpty()) {
            Node node = pq.poll();
            bbNodesExplored++;

            if (node.upperBound <= maxProfit) {
                bbNodesPruned++;
                continue;
            }

            int lvl = node.level + 1;
            if (lvl >= n) continue;

            // Left child: include pkgs[lvl]
            Node left   = new Node(n);
            left.level  = lvl;
            left.weight = node.weight + pkgs[lvl].weight;
            left.value  = node.value  + pkgs[lvl].score;
            System.arraycopy(node.included, 0, left.included, 0, n);
            left.included[lvl] = true;

            if (left.weight <= capacity) {
                if (left.value > maxProfit) {
                    maxProfit      = left.value;
                    bestSelection  = left.included.clone();
                }
                left.upperBound = computeUpperBound(left, lvl, capacity, pkgs);
                if (left.upperBound > maxProfit) {
                    pq.add(left);
                } else {
                    bbNodesPruned++;
                }
            }

            // Right child: exclude pkgs[lvl]
            Node right   = new Node(n);
            right.level  = lvl;
            right.weight = node.weight;
            right.value  = node.value;
            System.arraycopy(node.included, 0, right.included, 0, n);
            right.upperBound = computeUpperBound(right, lvl, capacity, pkgs);
            if (right.upperBound > maxProfit) {
                pq.add(right);
            } else {
                bbNodesPruned++;
            }
        }

        return new Result(maxProfit, bestSelection);
    }

    // -------------------------------------------------------------------------
    //  Brute Force - enumerate all 2^n subsets (comparison only)
    // -------------------------------------------------------------------------

    static int bfNodesExplored;

    static Result bruteForce(Package[] pkgs, double capacity) {
        bfNodesExplored = 0;
        int n = pkgs.length;
        double    maxProfit     = 0;
        boolean[] bestSelection = new boolean[n];

        int totalSubsets = 1 << n; // 2^n
        for (int mask = 0; mask < totalSubsets; mask++) {
            bfNodesExplored++;
            double    totalWeight = 0;
            double    totalScore  = 0;
            boolean[] selection   = new boolean[n];
            for (int i = 0; i < n; i++) {
                if ((mask & (1 << i)) != 0) {
                    totalWeight   += pkgs[i].weight;
                    totalScore    += pkgs[i].score;
                    selection[i]   = true;
                }
            }
            if (totalWeight <= capacity && totalScore > maxProfit) {
                maxProfit     = totalScore;
                bestSelection = selection.clone();
            }
        }
        return new Result(maxProfit, bestSelection);
    }

    // -------------------------------------------------------------------------
    //  Output helpers
    // -------------------------------------------------------------------------

    static final int W = 68;

    static void sep(char c) {
        for (int i = 0; i < W; i++) System.out.print(c);
        System.out.println();
    }

    static void header(String title) {
        System.out.println();
        sep('=');
        System.out.println("  " + title);
        sep('=');
    }

    static String fit(String s, int maxLen) {
        return s.length() <= maxLen ? s : s.substring(0, maxLen - 2) + "..";
    }

    static void printResult(Package[] pkgs, Result result, double capacity,
                             long execNs, int nodesExplored, int nodesPruned,
                             boolean showPruning) {
        int n = pkgs.length;
        System.out.printf("  %-10s %-26s %8s %8s%n",
                "Package", "Description", "Wt(kg)", "Score");
        sep('-');

        double totalWeight = 0, totalScore = 0;
        int    count       = 0;
        for (int i = 0; i < n; i++) {
            if (result.selection[i]) {
                System.out.printf("  %-10s %-26s %8.1f %8.0f%n",
                        pkgs[i].id, fit(pkgs[i].description, 26),
                        pkgs[i].weight, pkgs[i].score);
                totalWeight += pkgs[i].weight;
                totalScore  += pkgs[i].score;
                count++;
            }
        }
        sep('-');
        System.out.printf("  %-37s %8.1f %8.0f%n",
                "TOTAL (" + count + " packages selected)", totalWeight, totalScore);
        sep('-');
        System.out.printf("  %-35s : %.0f%n",          "Maximum Priority Score", result.maxProfit);
        System.out.printf("  %-35s : %.1f / %.1f kg%n","Weight Used",            totalWeight, capacity);
        System.out.printf("  %-35s : %,d%n",           "Nodes Explored",         nodesExplored);
        if (showPruning) {
            System.out.printf("  %-35s : %,d%n", "Nodes Pruned", nodesPruned);
            double eff = (1.0 - (double) nodesExplored / Math.pow(2, n)) * 100;
            System.out.printf("  %-35s : %.4f%%%n", "Pruning Efficiency", eff);
        }
        System.out.printf("  %-35s : %,d ns  (%.4f ms)%n",
                "Execution Time", execNs, execNs / 1_000_000.0);
    }

    static void printComparison(int n, long bbTime, long bfTime,
                                 int bbNodes, int bfNodes) {
        header("COMPARISON: Branch and Bound vs. Brute Force");
        System.out.printf("  %-32s %-18s %s%n", "Metric", "Branch & Bound", "Brute Force");
        sep('-');
        System.out.printf("  %-32s %-18s %s%n", "Strategy",
                "B&B + Pruning", "Enumerate All");
        System.out.printf("  %-32s %-18s %s%n", "Worst-case Time",
                "O(2^n)", "O(2^n)");
        System.out.printf("  %-32s %-18s %s%n", "Optimality Guaranteed",
                "Yes", "Yes");
        System.out.printf("  %-32s %-18s %s%n", "Total Possible Subsets (2^n)",
                String.format("%,d", (int) Math.pow(2, n)),
                String.format("%,d", (int) Math.pow(2, n)));
        System.out.printf("  %-32s %-18s %s%n", "Nodes Explored",
                String.format("%,d", bbNodes),
                String.format("%,d", bfNodes));
        double reduction = (1.0 - (double) bbNodes / bfNodes) * 100.0;
        System.out.printf("  %-32s %.2f%%  (B&B explored %.1fx fewer nodes)%n",
                "Node Reduction by B&B", reduction, (double) bfNodes / bbNodes);
        System.out.printf("  %-32s %-18s %s%n", "Execution Time (ns)",
                String.format("%,d", bbTime),
                String.format("%,d", bfTime));
        sep('=');
    }

    // -------------------------------------------------------------------------
    //  Default dataset - JomHantar Logistics (Table 2 from report, W = 15 kg)
    // -------------------------------------------------------------------------

    static Package[] defaultPackages() {
        return new Package[]{
            new Package("PKG-01", "Electronic component (urgent)", 2.0, 90),
            new Package("PKG-02", "Medical supply",                3.5, 140),
            new Package("PKG-03", "Legal document",                1.0, 60),
            new Package("PKG-04", "Retail fashion item",           4.0, 120),
            new Package("PKG-05", "Spare parts",                   2.5, 75),
            new Package("PKG-06", "Fragile glassware",             3.0, 80),
            new Package("PKG-07", "Priority e-commerce order",     1.5, 65),
            new Package("PKG-08", "Wholesale groceries",           5.0, 100),
            new Package("PKG-09", "Government mail",               2.0, 85),
            new Package("PKG-10", "Standard parcel",               3.5, 70)
        };
    }

    // -------------------------------------------------------------------------
    //  Custom input helpers
    // -------------------------------------------------------------------------

    static Package[] readPackages(Scanner sc) {
        int n = 0;
        while (n <= 0) {
            System.out.print("\n  Number of packages: ");
            try {
                n = Integer.parseInt(sc.nextLine().trim());
                if (n <= 0) System.out.println("  [!] Must be > 0.");
            } catch (NumberFormatException e) {
                System.out.println("  [!] Invalid number. Try again.");
            }
        }

        Package[] pkgs = new Package[n];
        System.out.println("\n  Enter details for each package:");
        System.out.println("  (Score/Weight ratio is computed automatically)\n");

        for (int i = 0; i < n; i++) {
            System.out.printf("  -- Package %d of %d --%n", i + 1, n);

            System.out.print("  Package ID     : ");
            String id = sc.nextLine().trim();

            System.out.print("  Description    : ");
            String desc = sc.nextLine().trim();

            double weight = readPositiveDouble(sc, "  Weight (kg)    : ");
            double score  = readPositiveDouble(sc, "  Priority Score : ");

            pkgs[i] = new Package(id, desc, weight, score);
            System.out.printf("  -> Ratio: %.2f%n%n", score / weight);
        }
        return pkgs;
    }

    static double readPositiveDouble(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double val = Double.parseDouble(sc.nextLine().trim());
                if (val > 0) return val;
                System.out.println("  [!] Value must be > 0.");
            } catch (NumberFormatException e) {
                System.out.println("  [!] Invalid number. Try again.");
            }
        }
    }

    // -------------------------------------------------------------------------
    //  Main
    // -------------------------------------------------------------------------

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        header("CSCI 4300 - Branch and Bound: 0-1 Knapsack Problem");
        System.out.println("  JomHantar Logistics - Optimal Package Loading System");
        sep('-');

        System.out.println("\n  SELECT INPUT MODE:");
        System.out.println("  [1]  Default dataset - JomHantar Logistics (10 packages, W = 15 kg)");
        System.out.println("  [2]  Custom dataset  - enter your own packages");
        System.out.print("\n  Choice [1/2]: ");

        String choice = sc.nextLine().trim();

        Package[] packages;
        double    capacity;

        if (choice.equals("1")) {
            packages = defaultPackages();
            capacity = 15.0;
            System.out.println("\n  Loaded: JomHantar Logistics dataset (n=10, W=15.0 kg)");
        } else if (choice.equals("2")) {
            packages = readPackages(sc);
            capacity = readPositiveDouble(sc, "\n  Van capacity (kg): ");
        } else {
            System.out.println("\n  [!] Invalid choice. Exiting.");
            sc.close();
            return;
        }

        int n = packages.length;

        // Display input table
        header("INPUT - PACKAGES AVAILABLE FOR DISPATCH");
        System.out.printf("  %-10s %-26s %8s %8s %10s%n",
                "Package", "Description", "Wt(kg)", "Score", "Ratio");
        sep('-');
        double totalInputWeight = 0;
        for (Package p : packages) {
            System.out.printf("  %-10s %-26s %8.1f %8.0f %10.2f%n",
                    p.id, fit(p.description, 26), p.weight, p.score, p.ratio);
            totalInputWeight += p.weight;
        }
        sep('-');
        System.out.printf("  Total weight of all packages  : %.1f kg%n", totalInputWeight);
        System.out.printf("  Van capacity (W)              : %.1f kg%n", capacity);
        System.out.printf("  Overload to exclude           : %.1f kg%n",
                Math.max(0.0, totalInputWeight - capacity));

        // Branch and Bound on a copy (B&B sorts the array in place)
        Package[] bbCopy = Arrays.copyOf(packages, n);

        header("BRANCH AND BOUND - OPTIMAL LOADING RESULT");
        long   bbStart  = System.nanoTime();
        Result bbResult = branchAndBound(bbCopy, capacity);
        long   bbTime   = System.nanoTime() - bbStart;

        int savedBBNodes  = bbNodesExplored;
        int savedBBPruned = bbNodesPruned;

        printResult(bbCopy, bbResult, capacity, bbTime, savedBBNodes, savedBBPruned, true);

        // Brute force comparison (skipped for large n to avoid excessive runtime)
        if (n <= 25) {
            header("BRUTE FORCE - RESULT (comparison only)");
            long   bfStart  = System.nanoTime();
            Result bfResult = bruteForce(packages, capacity);
            long   bfTime   = System.nanoTime() - bfStart;

            int savedBFNodes = bfNodesExplored;

            printResult(packages, bfResult, capacity, bfTime, savedBFNodes, 0, false);

            printComparison(n, bbTime, bfTime, savedBBNodes, savedBFNodes);
        } else {
            System.out.println();
            sep('-');
            System.out.printf(
                "  [!] Brute force skipped: n=%d means 2^n = %,.0f subsets (too large).%n",
                n, Math.pow(2, n));
            sep('-');
        }

        sc.close();
    }
}
