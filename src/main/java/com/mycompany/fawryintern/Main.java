package com.mycompany.fawryintern;

import java.time.LocalDate;
import java.util.*;

enum CarType {
    PRIVATE,
    TRUCK,
    BUS
}

enum SeatbeltStatus {
    FASTENED,
    NOT_FASTENED
}

// 2. OBSERVATION
// Represents data received from the physical radar
class Observation {

    private final String plateNumber;
    private final LocalDate date;
    private final CarType carType;
    private final int speed;
    private final SeatbeltStatus seatbeltStatus;

    public Observation(
            String plateNumber,
            LocalDate date,
            CarType carType,
            int speed,
            SeatbeltStatus seatbeltStatus
    ) {
        this.plateNumber = plateNumber;
        this.date = date;
        this.carType = carType;
        this.speed = speed;
        this.seatbeltStatus = seatbeltStatus;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public LocalDate getDate() {
        return date;
    }

    public CarType getCarType() {
        return carType;
    }

    public int getSpeed() {
        return speed;
    }

    public SeatbeltStatus getSeatbeltStatus() {
        return seatbeltStatus;
    }
}

// 3. VIOLATION
// Represents one traffic violation
class Violation {

    private final String ruleName;
    private final String description;
    private final double fee;

    public Violation(
            String ruleName,
            String description,
            double fee
    ) {
        this.ruleName = ruleName;
        this.description = description;
        this.fee = fee;
    }

    public String getRuleName() {
        return ruleName;
    }

    public String getDescription() {
        return description;
    }

    public double getFee() {
        return fee;
    }
}

// 4. RULE INTERFACE
// Every traffic rule must implement this interface
interface Rule {

    String getName();

    Optional<Violation> check(Observation observation);
}

// 5. TRUCK SPEED RULE
// Truck maximum speed = 60
class TruckSpeedRule implements Rule {

    private static final int MAX_SPEED = 60;
    private static final double FINE = 300;

    @Override
    public String getName() {
        return "Truck Speed Rule";
    }

    @Override
    public Optional<Violation> check(Observation observation) {

        if (observation.getCarType() == CarType.TRUCK
                && observation.getSpeed() > MAX_SPEED) {

            String description
                    = "speed of " + observation.getSpeed()
                    + " exceeded max allowed " + MAX_SPEED;

            return Optional.of(
                    new Violation(
                            getName(),
                            description,
                            FINE
                    )
            );
        }

        return Optional.empty();
    }
}

// 6. PRIVATE CAR SPEED RULE
// Private car maximum speed = 80
class PrivateCarSpeedRule implements Rule {

    private static final int MAX_SPEED = 80;
    private static final double FINE = 300;

    @Override
    public String getName() {
        return "Private Car Speed Rule";
    }

    @Override
    public Optional<Violation> check(Observation observation) {

        if (observation.getCarType() == CarType.PRIVATE
                && observation.getSpeed() > MAX_SPEED) {

            String description
                    = "speed of " + observation.getSpeed()
                    + " exceeded max allowed " + MAX_SPEED;

            return Optional.of(
                    new Violation(
                            getName(),
                            description,
                            FINE
                    )
            );
        }

        return Optional.empty();
    }
}

// 7. SEATBELT RULE
// Seatbelt must be fastened
class SeatbeltRule implements Rule {

    private static final double FINE = 100;

    @Override
    public String getName() {
        return "Seatbelt Rule";
    }

    @Override
    public Optional<Violation> check(Observation observation) {

        if (observation.getSeatbeltStatus()
                == SeatbeltStatus.NOT_FASTENED) {

            return Optional.of(
                    new Violation(
                            getName(),
                            "Seatbelt not fastened",
                            FINE
                    )
            );
        }

        return Optional.empty();
    }
}

// 8. FINE
// Represents the complete fine for one car
class Fine {

    private final String plateNumber;
    private final List<Violation> violations;

    public Fine(
            String plateNumber,
            List<Violation> violations
    ) {
        this.plateNumber = plateNumber;

        // Defensive copy
        this.violations = new ArrayList<>(violations);
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public List<Violation> getViolations() {
        return Collections.unmodifiableList(violations);
    }

    public double getTotalAmount() {

        double total = 0;

        for (Violation violation : violations) {
            total += violation.getFee();
        }

        return total;
    }

    public void print() {

        System.out.println(
                "Traffic fine for car " + plateNumber
        );

        System.out.println(
                "Total amount: "
                + formatAmount(getTotalAmount())
                + " EGP"
        );

        System.out.println("Violations:");

        for (Violation violation : violations) {

            System.out.println(
                    "- "
                    + violation.getDescription()
                    + " : "
                    + formatAmount(violation.getFee())
                    + " EGP"
            );
        }

        System.out.println();
    }

    private String formatAmount(double amount) {

        if (amount == (long) amount) {
            return String.valueOf((long) amount);
        }

        return String.valueOf(amount);
    }
}

// 9. RADAR
// Main business logic
class Radar {

    private final List<Rule> rules;
    private final List<Fine> fines;

    public Radar() {

        this.rules = new ArrayList<>();
        this.fines = new ArrayList<>();
    }

    // Add a new rule without modifying Radar
    public void addRule(Rule rule) {

        rules.add(rule);
    }

    // Process one observation
    public Optional<Fine> processObservation(
            Observation observation
    ) {

        List<Violation> violations = new ArrayList<>();

        // Apply all available rules
        for (Rule rule : rules) {

            Optional<Violation> violation
                    = rule.check(observation);

            violation.ifPresent(violations::add);
        }

        // No violations
        if (violations.isEmpty()) {
            return Optional.empty();
        }

        // Create fine
        Fine fine
                = new Fine(
                        observation.getPlateNumber(),
                        violations
                );

        // Store fine
        fines.add(fine);

        return Optional.of(fine);
    }

    // Get all fines
    public List<Fine> getAllFines() {

        return Collections.unmodifiableList(fines);
    }

    // Get violated rules with count
    public Map<String, Integer> getViolatedRulesWithCount() {

        Map<String, Integer> result
                = new LinkedHashMap<>();

        for (Fine fine : fines) {

            for (Violation violation
                    : fine.getViolations()) {

                String ruleName
                        = violation.getRuleName();

                result.put(
                        ruleName,
                        result.getOrDefault(ruleName, 0) + 1
                );
            }
        }

        return result;
    }
}

// 10. MAIN
// Demonstrates the complete system
public class Main {

    public static void main(String[] args) {

        Radar radar = new Radar();

        radar.addRule(new TruckSpeedRule());

        radar.addRule(new PrivateCarSpeedRule());

        radar.addRule(new SeatbeltRule());

        // ----------------------------------------------------
        // Observation 1
        // Private car
        // Speed = 94 -> Violation
        // Seatbelt = NOT_FASTENED -> Violation
        //
        // Expected total = 300 + 100 = 400 EGP
        // ----------------------------------------------------
        Observation observation1
                = new Observation(
                        "ABC1234",
                        LocalDate.now(),
                        CarType.PRIVATE,
                        94,
                        SeatbeltStatus.NOT_FASTENED
                );

        // ----------------------------------------------------
        // Observation 2
        // Truck
        // Speed = 70 -> Violation
        // Seatbelt = FASTENED
        //
        // Expected total = 300 EGP
        // ----------------------------------------------------
        Observation observation2
                = new Observation(
                        "XYZ5678",
                        LocalDate.now(),
                        CarType.TRUCK,
                        70,
                        SeatbeltStatus.FASTENED
                );

        // ----------------------------------------------------
        // Observation 3
        // Private car
        // Speed = 70 -> Valid
        // Seatbelt = FASTENED -> Valid
        //
        // Expected: No violations
        // ----------------------------------------------------
        Observation observation3
                = new Observation(
                        "LMN9999",
                        LocalDate.now(),
                        CarType.PRIVATE,
                        70,
                        SeatbeltStatus.FASTENED
                );

        System.out.println("Processing observations...");
        System.out.println();

        radar.processObservation(observation1)
                .ifPresent(Fine::print);

        radar.processObservation(observation2)
                .ifPresent(Fine::print);

        Optional<Fine> fine3
                = radar.processObservation(observation3);

        if (fine3.isEmpty()) {

            System.out.println(
                    "No violations for car "
                    + observation3.getPlateNumber()
            );

            System.out.println();
        }

        // ----------------------------------------------------
        // Get all fines
        // ----------------------------------------------------
        System.out.println(
                "========================================"
        );

        System.out.println(
                "All Fines:"
        );

        System.out.println();

        for (Fine fine : radar.getAllFines()) {

            System.out.println(
                    "Plate Number: "
                    + fine.getPlateNumber()
                    + " | Total Amount: "
                    + fine.getTotalAmount()
                    + " EGP"
            );
        }

        // ----------------------------------------------------
        // Get violated rules with count
        // ----------------------------------------------------
        System.out.println();

        System.out.println("========================================");

        System.out.println(
                "Violated Rules Count:"
        );

        System.out.println();

        Map<String, Integer> violatedRules
                = radar.getViolatedRulesWithCount();

        for (Map.Entry<String, Integer> entry
                : violatedRules.entrySet()) {

            System.out.println(
                    entry.getKey()
                    + " -> "
                    + entry.getValue()
                    + " violation(s)"
            );
        }
    }
}
