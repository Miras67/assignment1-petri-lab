# Assignment 1: Petri Lab — Grow Your First Colony

## 1. Project Overview
Petri Lab is a discrete-time biological colony simulation written in Java using object-oriented programming principles. The `Microbe` class models individual organisms with encapsulated state (`name`, `species`, `energy`, `size`, `generation`, and `alive`), enforcing strict validation rules so invalid parameters never corrupt an object. Each tick, living microbes burn energy proportional to their size (`metabolism()`), starve if energy reaches zero, or divide into a new generation when energy reaches at least 80. The `PetriDish` class manages a fixed-capacity array of microbes, advancing simulation time tick by tick, feeding the colony, compacting dead cells, and reporting population statistics.

---

## 2. How to Compile and Run
Make sure Java 17 or newer (e.g., JDK 21) is installed and run the following commands from the repository root:

```bash
# Compile all source files into the out/ directory
javac -d out src/*.java

# Run the main 8-tick colony simulation
java -cp out Main

# Run the unit test suite
java -cp out PetriTests
```

---

## 3. Execution Screenshots & Class Diagram

### Main Simulation Output
![Main Simulation Output](docs/screenshots/Снимок%20экрана%202026-12-16%20224406.png)

### Unit Tests Output (`PetriTests`)
![PetriTests Output](docs/screenshots/Снимок%20экрана%202026-12-16%20224702.png)

### UML Class Diagram
![UML Class Diagram](docs/classes.png)

---

## 4. Design & Reflection Questions

* **Why is there no setter for `species`, `energy`, and `generation`?**
  Encapsulation protects the biological rules of the simulation from arbitrary external modification. A microbe's `species` is a fixed genetic identity set at creation (`final`), while `energy` and `generation` must only change through controlled lifecycle transitions (`eat()`, `live()`, and `divide()`). Allowing public setters would let external code bypass metabolic costs, resurrect dead microbes, or forge generation numbers.

* **Why does `tick()` save `before`, even though a daughter (`energy <= 50`) could not divide in its first tick anyway?**
  Saving `int before = count;` freezes the snapshot of microbes that existed at the start of the tick and guarantees two critical invariants:
  1. Newborn daughters appended at indices `>= before` do not act (`live()` or `divide()`) during the same tick in which they were born.
  2. Even if `divide()` logic or energy thresholds were ever modified in the future, iterating strictly up to `before` prevents an infinite or cascading chain-division loop within a single tick.

* **One bug encountered and how it was fixed:**
  When writing the boundary test for `tick()` in a full dish (`capacity = 1`) with a microbe starting at `90` energy, the test initially expected the parent's remaining energy to be `45` (`90 / 2`). Running `PetriTests` caught a failure because `tick()` executes `live()` *before* `divide()`: the microbe first burned `3` energy for metabolism (`90 - 3 = 87`), and then integer division split `87 / 2` into `43`. Updating the expected assertion to `43` confirmed that the tick order matched the specification.

---

## 5. AI Use Disclosure
* **Tool used:** Gemini
* **Purpose & scope:** Used to clarify specification edge cases (such as integer overflow protection in `eat()` and tick execution order) and verify test assertions. IDE AI code completion (Copilot / JetBrains AI) was kept turned off.
