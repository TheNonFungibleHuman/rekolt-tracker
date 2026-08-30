# Collections Rationale — REKOLT Tracker

## 1. Fixed Price List & Produce Codes (1D Array)
- **Chosen:** `String[] PRODUCE_CODES` and `double[] BASE_PRICES`.
- **Justification:** The cooperative tracks exactly four fixed crops throughout the season. Arrays offer O(1) indexed access with zero memory overhead.
- **Rejected Alternative:** `ArrayList<ProducePrice>` was rejected because dynamic resizing and wrapper boxing are unnecessary for a compile-time fixed set.

## 2. Weekly Volume Matrix (2D Array)
- **Chosen:** `double[20][4] weeklyVolume`.
- **Justification:** The season has a fixed 20-week duration and 4 crops. A 2D primitive array provides direct matrix indexing `[week - 1][cropIndex]` and minimal memory footprint.
- **Rejected Alternative:** `List<List<Double>>` was rejected due to nested pointer indirection and autoboxing overhead.

## 3. Season Delivery Log (ArrayList<Delivery>)
- **Chosen:** `ArrayList<Delivery>`.
- **Justification:** The total number of deliveries is unknown in advance. `ArrayList` provides dynamic resizing with O(1) amortized append time and fast indexed iteration.
- **Rejected Alternative:** `LinkedList<Delivery>` was rejected because it consumes higher memory per node and has poor cache locality for sequential report generation.

## 4. Payment Totals per Member (HashMap<String, Double>)
- **Chosen:** `HashMap<String, Double>`.
- **Justification:** Looking up a farmer's cumulative balance requires instant O(1) time by member ID.
- **Rejected Alternative:** `TreeMap` was rejected because O(log N) lookup is slower and alphabetical key ordering is not required during delivery entry.

## 5. Distinct Member Identifiers (HashSet<String>)
- **Chosen:** `HashSet<String>`.
- **Justification:** Guarantees uniqueness of member IDs in O(1) insertion time, telling the report generator exactly how many member sections to render.
- **Rejected Alternative:** `ArrayList<String>` with `.contains()` checks was rejected due to O(N) duplicate search cost on every entry.