public class TeachingAssistant extends UniversityEntity {
        private static final double RATE_PER_UNIT = 2800.0;
        private static final double BASE_FEE = 6000.0;

        private final String assignedCourse;
        private double monthlyStipend = 18000.0; // was 0.0, so stipend credit did nothing
        private double discountRate = 0.0;       // tuition discount, kept across recalculation
        private double totalPaid = 0.0;          // payments, kept across recalculation

        public TeachingAssistant(String id, String fullName, String assignedCourse) {
                super(id, fullName);
                this.assignedCourse = assignedCourse;
        }

        public String getAssignedCourse() { return assignedCourse; }
        public double getTuitionBalance() { return calculateTuitionOrStipend(); }
        public double getMonthlyStipend() { return monthlyStipend; }
        public double getDiscountRate() { return discountRate; }

        @Override
        public void registerToSystem() {
                System.out.println("[REG] Teaching Assistant " + getFullName() + " assigned to assist " + assignedCourse);
        }

        @Override
        public void enrollCourse(String courseCode, int unit) {
                if (addCourse(courseCode, unit, 24)) {
                        System.out.println("[ENROLL] TA " + getFullName() + " enrolled in " + courseCode);
                }
        }

        @Override
        public void dropCourse(String courseCode) {
                if (removeCourse(courseCode)) {
                        System.out.println("[DROP] Dropped " + courseCode + " for " + getFullName());
                } else {
                        System.out.println("[WARN] Course not found.");
                }
        }

        // (tuition after discount) - stipend - payments. Negative = net payable to TA.
        @Override
        public double calculateTuitionOrStipend() {
                double grossTuition = (getTotalUnits() * RATE_PER_UNIT) + BASE_FEE;
                double discounted = grossTuition * (1 - discountRate);
                setBalance(discounted - monthlyStipend - totalPaid);
                return getBalance();
        }

        @Override
        public void processPayment(double amount) {
                if (processStandardPayment(amount)) {
                        totalPaid += amount;
                        System.out.println("[BILLING] TA Ledger adjusted by PHP " + amount
                                + ". Net Balance: PHP " + calculateTuitionOrStipend());
                }
        }

        // Now a real tuition discount, like the other student types.
        @Override
        public void applyScholarshipOrGrant(double percentage) {
                if (percentage < 0 || percentage > 1) {
                        System.out.println("[ERROR] Discount must be between 0 and 1 (e.g., 0.05 for 5%).");
                        return;
                }
                discountRate = percentage;
                System.out.println("[GRANT] Applied " + (percentage * 100) + "% tuition discount to TA " + getFullName());
        }

        @Override
        public void issueTranscriptOrRecord() {
                System.out.println("=== TA RECORD: " + getFullName() + " [" + getId() + "] (Assisting: " + assignedCourse + ") ===");
                System.out.println("Enrolled: " + coursesAsString() + " | Units: " + getTotalUnits());
                System.out.println("Stipend: PHP " + monthlyStipend + " | Discount: " + (discountRate * 100) + "%");
                System.out.println("Net Ledger: PHP " + calculateTuitionOrStipend());
        }

        @Override
        public void approveClearance() {
                double balance = calculateTuitionOrStipend();
                if (balance <= 0) {
                        setCleared(true);
                        System.out.println("[CLEARANCE] TA " + getFullName() + " cleared.");
                } else {
                        setCleared(false);
                        System.out.println("[CLEARANCE] HOLD: TA owes PHP " + balance);
                }
        }

        @Override
        public String getRecordSummary() {
                return "[TA] " + getId() + " - " + getFullName() + " (" + assignedCourse + ")";
        }

        @Override
        public String getSpecialUpdateMenu() {
                return "1. Update Stipend Amount";
        }

        @Override
        public void updateSpecialAttribute(String option, String value) {
                if (!"1".equals(option)) {
                        System.out.println("[ERROR] Invalid update option.");
                        return;
                }
                try {
                        double stipend = Double.parseDouble(value.trim());
                        if (stipend < 0) {
                                System.out.println("[ERROR] Stipend cannot be negative.");
                                return;
                        }
                        monthlyStipend = stipend;
                        System.out.println("Updated successfully. New stipend: PHP " + monthlyStipend);
                } catch (NumberFormatException e) {
                        System.out.println("[ERROR] Enter a valid number.");
                }
        }
}