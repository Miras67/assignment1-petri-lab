public class PetriDish {
    private final String label;
    private final Microbe[] slots;
    private int count;
    private int tickNumber;

    public PetriDish(String label, int capacity) {
        this.label = (label == null || label.isBlank()) ? "dish" : label;
        int validCapacity = (capacity >= 1 && capacity <= 100) ? capacity : 10;
        this.slots = new Microbe[validCapacity];
        this.count = 0;
        this.tickNumber = 0;
    }

    public String getLabel() {
        return label;
    }

    public int getCount() {
        return count;
    }

    public int getTickNumber() {
        return tickNumber;
    }

    public int getCapacity() {
        return slots.length;
    }

    public boolean add(Microbe m) {
        if (m == null || count >= slots.length) {
            return false;
        }
        slots[count] = m;
        count++;
        return true;
    }

    public Microbe get(int index) {
        if (index >= 0 && index < count) {
            return slots[index];
        }
        return null;
    }

    public void feedAll(int portion) {
        for (int i = 0; i < count; i++) {
            slots[i].eat(portion);
        }
    }

    public int tick() {
        tickNumber++;
        int before = count;

        for (int i = 0; i < before; i++) {
            slots[i].live();
        }

        int addedDaughters = 0;
        for (int i = 0; i < before; i++) {
            Microbe daughter = slots[i].divide();
            if (daughter != null) {
                if (add(daughter)) {
                    addedDaughters++;
                }
            }
        }
        return addedDaughters;
    }

    public int countAlive() {
        int aliveCount = 0;
        for (int i = 0; i < count; i++) {
            if (slots[i].isAlive()) {
                aliveCount++;
            }
        }
        return aliveCount;
    }

    public Microbe strongest() {
        Microbe best = null;
        for (int i = 0; i < count; i++) {
            if (slots[i].isAlive()) {
                if (best == null || slots[i].getEnergy() > best.getEnergy()) {
                    best = slots[i];
                }
            }
        }
        return best;
    }

    public double averageEnergy() {
        int aliveCount = 0;
        int totalEnergy = 0;
        for (int i = 0; i < count; i++) {
            if (slots[i].isAlive()) {
                aliveCount++;
                totalEnergy += slots[i].getEnergy();
            }
        }
        if (aliveCount == 0) {
            return 0.0;
        }
        return (double) totalEnergy / aliveCount;
    }

    public int removeDead() {
        int writeIndex = 0;
        int removed = 0;
        for (int i = 0; i < count; i++) {
            if (slots[i].isAlive()) {
                slots[writeIndex] = slots[i];
                writeIndex++;
            } else {
                removed++;
            }
        }
        for (int i = writeIndex; i < count; i++) {
            slots[i] = null;
        }
        count = writeIndex;
        return removed;
    }

    public void printReport() {
        System.out.printf("%s tick %d | %d alive / %d in dish (capacity %d)%n",
                label, tickNumber, countAlive(), count, getCapacity());
        for (int i = 0; i < count; i++) {
            System.out.println("  " + slots[i]);
        }
    }

    @Override
    public String toString() {
        return String.format("%s: %d/%d microbes, %d alive, avg energy %.1f",
                label, count, getCapacity(), countAlive(), averageEnergy());
    }
}
