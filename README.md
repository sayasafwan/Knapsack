# Branch and Bound — 0-1 Knapsack Problem

CSCI 4300 · JomHantar Logistics — Optimal Package Loading System

---

## Prerequisites

- Java JDK 8 or higher

Verify:

```
java -version
javac -version
```

---

## Compile

```
javac BranchAndBoundKnapsack.java
```

---

## Run

```
java BranchAndBoundKnapsack
```

---

## Input Modes

```
[1]  Default dataset — JomHantar Logistics (10 packages, W = 15 kg)
[2]  Custom dataset  — enter your own packages
```

---

## Option 1 — Default Dataset

At the prompt, type `1` and press Enter. No further input required.

Runs the built-in JomHantar Logistics dataset (10 packages, 15 kg capacity) through both Branch & Bound and Brute Force, then prints a side-by-side comparison.

---

## Option 2 — Custom Dataset (Example)

**Scenario:** IT Lab Equipment Restocking — pick highest-priority gear within a 10 kg courier limit.

At the prompt type `2` and press Enter. Then enter the values below exactly as shown.

```
Choice [1/2]: 2

Number of packages: 7

-- Package 1 of 7 --
Package ID     : ITEM-01
Description    : Laptop computer
Weight (kg)    : 2.5
Priority Score : 95

-- Package 2 of 7 --
Package ID     : ITEM-02
Description    : External SSD 1TB
Weight (kg)    : 0.5
Priority Score : 80

-- Package 3 of 7 --
Package ID     : ITEM-03
Description    : Mechanical keyboard
Weight (kg)    : 1.2
Priority Score : 60

-- Package 4 of 7 --
Package ID     : ITEM-04
Description    : Gaming monitor
Weight (kg)    : 5.0
Priority Score : 85

-- Package 5 of 7 --
Package ID     : ITEM-05
Description    : HD webcam
Weight (kg)    : 0.8
Priority Score : 70

-- Package 6 of 7 --
Package ID     : ITEM-06
Description    : UPS battery backup
Weight (kg)    : 8.0
Priority Score : 75

-- Package 7 of 7 --
Package ID     : ITEM-07
Description    : Network switch
Weight (kg)    : 3.5
Priority Score : 90

Van capacity (kg): 10
```

### Package Summary

| Package ID | Description         | Weight (kg) | Priority Score |
|------------|---------------------|-------------|----------------|
| ITEM-01    | Laptop computer     | 2.5         | 95             |
| ITEM-02    | External SSD 1TB    | 0.5         | 80             |
| ITEM-03    | Mechanical keyboard | 1.2         | 60             |
| ITEM-04    | Gaming monitor      | 5.0         | 85             |
| ITEM-05    | HD webcam           | 0.8         | 70             |
| ITEM-06    | UPS battery backup  | 8.0         | 75             |
| ITEM-07    | Network switch      | 3.5         | 90             |

### Expected Output

Optimal selection: **ITEM-01, ITEM-02, ITEM-03, ITEM-05, ITEM-07**

| Metric              | Value          |
|---------------------|----------------|
| Total weight        | 8.5 kg / 10 kg |
| Total priority score| 395            |
| Total subsets (2^7) | 128            |
| B&B nodes explored  | < 128          |

Branch and Bound prunes unpromising branches early, so it explores significantly fewer than all 128 subsets while still guaranteeing the optimal solution. Brute Force must enumerate all 128 subsets for comparison.

---

## Output Sections

1. **INPUT** — table of all packages with weight, score, and score/weight ratio
2. **BRANCH AND BOUND** — optimal selection, nodes explored, nodes pruned, pruning efficiency, execution time
3. **BRUTE FORCE** — same selection via exhaustive search (runs only when n ≤ 25)
4. **COMPARISON** — side-by-side node count and time reduction achieved by B&B
