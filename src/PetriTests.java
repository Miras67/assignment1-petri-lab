public class PetriTests {
    private static int passed = 0, failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }

    public static void main(String[] args) {
        // Normal cases
        Microbe m1 = new Microbe("Bob", "E.coli", 60, 1.5);
        check("normal constructor sets fields",
                "Bob".equals(m1.getName()) && "E.coli".equals(m1.getSpecies())
                        && m1.getEnergy() == 60 && m1.getSize() == 1.5
                        && m1.getGeneration() == 1 && m1.isAlive());

        check("metabolism rounds up size * 3", m1.metabolism() == 5);

        m1.eat(20);
        check("eat increases energy normally", m1.getEnergy() == 80);

        Microbe parent = new Microbe("Parent", "Bacillus", 81, 2.0);
        Microbe daughter = parent.divide();
        check("divide splits odd energy and increments generation",
                daughter != null && parent.getEnergy() == 40 && daughter.getEnergy() == 40
                        && "Parent-g2".equals(daughter.getName()) && daughter.getGeneration() == 2);

        PetriDish dish = new PetriDish("Lab", 5);
        dish.add(new Microbe("A", "E.coli", 40, 1.0));
        dish.add(new Microbe("B", "E.coli", 90, 1.0));
        dish.add(new Microbe("C", "E.coli", 90, 1.0));
        check("strongest returns first microbe on tie",
                dish.strongest() != null && "B".equals(dish.strongest().getName()));

        // Boundary cases
        Microbe zeroEnergy = new Microbe("Zero", "Staph", 0, 0.5);
        check("energy 0 is valid and alive before live()",
                zeroEnergy.getEnergy() == 0 && zeroEnergy.isAlive() && zeroEnergy.getSize() == 0.5);

        zeroEnergy.live();
        check("live() kills microbe when energy drops to 0",
                zeroEnergy.getEnergy() == 0 && !zeroEnergy.isAlive());

        Microbe maxSize = new Microbe("Big", "E.coli", 79, 10.0);
        check("energy 79 cannot divide, size 10.0 valid",
                !maxSize.canDivide() && maxSize.getSize() == 10.0);

        maxSize.eat(1);
        check("energy 80 can divide", maxSize.canDivide());

        maxSize.eat(Integer.MAX_VALUE);
        check("eat caps at 100 without integer overflow", maxSize.getEnergy() == 100);

        PetriDish minDish = new PetriDish("TinyDish", 1);
        minDish.add(new Microbe("Only", "E.coli", 90, 1.0));
        int addedInFull = minDish.tick();
        check("tick in full dish loses daughter but halves parent energy",
                addedInFull == 0 && minDish.getCount() == 1 && minDish.get(0).getEnergy() == 43);

        // Invalid cases
        Microbe invalid = new Microbe("   ", null, -10, Double.NaN);
        check("invalid constructor args replaced with defaults",
                "microbe".equals(invalid.getName()) && "unknown".equals(invalid.getSpecies())
                        && invalid.getEnergy() == 50 && invalid.getSize() == 1.0);

        check("setName rejects null and blank",
                !invalid.setName(null) && !invalid.setName("  ") && "microbe".equals(invalid.getName()));

        check("setSize rejects out of range and NaN",
                !invalid.setSize(0.4) && !invalid.setSize(10.1) && !invalid.setSize(Double.NaN)
                        && invalid.getSize() == 1.0);

        check("eat rejects negative food and dead microbe",
                !invalid.eat(0) && !invalid.eat(-5) && !zeroEnergy.eat(10));

        PetriDish invalidDish = new PetriDish("", 0);
        check("invalid dish label and capacity default to dish and 10",
                "dish".equals(invalidDish.getLabel()) && invalidDish.getCapacity() == 10);

        check("dish rejects null add and out-of-bounds get",
                !invalidDish.add(null) && invalidDish.get(-1) == null && invalidDish.get(0) == null);

        // removeDead order preservation check
        PetriDish cleanupDish = new PetriDish("Clean", 5);
        Microbe alive1 = new Microbe("First", "E.coli", 50, 1.0);
        Microbe deadMid = new Microbe("Dead", "E.coli", 1, 1.0);
        Microbe alive2 = new Microbe("Second", "E.coli", 50, 1.0);
        cleanupDish.add(alive1);
        cleanupDish.add(deadMid);
        cleanupDish.add(alive2);
        cleanupDish.tick();
        int removed = cleanupDish.removeDead();
        check("removeDead shifts living microbes left and nulls freed cells",
                removed == 1 && cleanupDish.getCount() == 2
                        && cleanupDish.get(0) == alive1 && cleanupDish.get(1) == alive2
                        && cleanupDish.get(2) == null);

        System.out.println("\nPassed: " + passed + ", Failed: " + failed);
    }
}  
