public class Main {
    public static void main(String[] args) {
        Microbe invalidMicrobe = new Microbe("", "E.coli", 500, -3);
        System.out.println("Invalid input microbe:");
        System.out.println("  " + invalidMicrobe);
        System.out.println();

        PetriDish dish = new PetriDish("Dish A", 12);
        dish.add(new Microbe("Miras", "E.coli", 75, 1.0));
        dish.add(new Microbe("Zhanel", "E.coli", 60, 1.5));
        dish.add(new Microbe("Dimash", "Bacillus", 45, 4.0));
        dish.add(new Microbe("Nurtau", "Bacillus", 55, 2.0));
        dish.add(new Microbe("Sigmaboy", "Staph", 50, 0.5));
        dish.add(invalidMicrobe);

        dish.printReport();
        System.out.println();

        for (int t = 1; t <= 8; t++) {
            if (t <= 2) {
                System.out.println("--- Feeding all microbes (+15) ---");
                dish.feedAll(15);
            }
            int born = dish.tick();
            if (born > 0) {
                System.out.println("New daughters born: " + born);
            }
            dish.printReport();

            int cleaned = dish.removeDead();
            if (cleaned > 0) {
                System.out.println("Removed dead microbes: " + cleaned);
            }
            System.out.println();
        }

        System.out.println("=== Final Summary ===");
        System.out.println(dish);
        System.out.println("Strongest: " + dish.strongest());
        System.out.printf("Average energy: %.1f%n", dish.averageEnergy());
    }
}
