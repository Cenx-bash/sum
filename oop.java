import java.util.ArrayList;

class ExternalAuditor extends UniversityEntity {
    private static final double FEE_PER_COURSE = 2000.0;

    private final String organization;
    private final ArrayList<String> auditedCourses = new ArrayList<>();
    private double discountRate = 0.0;   // stored, so recalculating keeps it
    private double totalPaid = 0.0;      // stored, so recalculating keeps payments

    public ExternalAuditor(String id, String fullName, String organization) {
        super(id, fullName);
        this.organization = organization;
    }

    public String getOrganization() { return organization; }
    public ArrayList<String> getAudits() { return new ArrayList<>(auditedCourses); } // copy: protects the list
    public double getFlatFeeBalance() { return getBalance(); }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] External Auditor " + getFullName() + " from " + organization);
    }

    // Auditors take courses for no credit, so units are ignored.
    @Override
    public void enrollCourse(String courseCode, int units) {
        String code = courseCode == null ? "" : courseCode.trim().toUpperCase();
        if (code.isEmpty()) {
            System.out.println("[ERROR] Course code is required.");
            return;
        }
        if (auditedCourses.contains(code)) {
            System.out.println("[ERROR] " + code + " is already on the audit list.");
            return;
        }
        auditedCourses.add(code);
        System.out.println("[AUDIT] Added " + code + " to audit list.");
    }

    // Removes from THIS class's list (the base removeCourse() looks at a different list).
    @Override
    public void dropCourse(String courseCode) {
        String code = courseCode == null ? "" : courseCode.trim().toUpperCase();
        if (auditedCourses.remove(code)) {
            System.out.println("[AUDIT] Removed " + code);
        } else {
            System.out.println("[WARN] Course not found.");
        }
    }

    // Charges after discount, minus everything already paid.
    @Override
    public double calculateTuitionOrStipend() {
        double charges = auditedCourses.size() * FEE_PER_COURSE * (1 - discountRate);
        setBalance(charges - totalPaid);
        return getBalance();
    }

    @Override
    public void processPayment(double amount) {
        if (processStandardPayment(amount)) {
            totalPaid += amount;
            System.out.println("[BILLING] Audit fee paid: PHP " + amount
                    + ". Remaining: PHP " + calculateTuitionOrStipend());
        }
    }

    // Stores the rate instead of editing the balance directly.
    @Override
    public void applyScholarshipOrGrant(double percentage) {
        if (percentage < 0 || percentage > 1) {
            System.out.println("[ERROR] Discount must be between 0 and 1 (e.g., 0.05 for 5%).");
            return;
        }
        discountRate = percentage;
        System.out.println("[BILLING] Corporate partner discount of " + (percentage * 100) + "% applied.");
    }

    @Override
    public void issueTranscriptOrRecord() {
        System.out.println("=== CERTIFICATE OF ATTENDANCE (NO CREDIT): " + getFullName() + " [" + getId() + "] ===");
        System.out.println("Organization: " + organization);
        System.out.println("Audited Courses: " + formattedCourses());
        System.out.println("Current Balance: PHP " + calculateTuitionOrStipend());
    }

    @Override
    public void approveClearance() {
        boolean active = calculateTuitionOrStipend() <= 0;
        System.out.println("[CLEARANCE] Library/Campus pass " + (active ? "ACTIVE" : "SUSPENDED"));
    }

    @Override
    public String getRecordSummary() {
        return "[AUDITOR] " + getId() + " - " + getFullName()
                + " (" + organization + ") | Audits: " + auditedCourses.size();
    }

    @Override
    public String getSpecialUpdateMenu() {
        return "1. Add Audited Course\n2. Remove Audited Course";
    }

    // enrollCourse/dropCourse already print the result, so no duplicate messages here.
    @Override
    public void updateSpecialAttribute(String option, String value) {
        if ("1".equals(option)) {
            enrollCourse(value, 0);
        } else if ("2".equals(option)) {
            dropCourse(value);
        } else {
            System.out.println("[ERROR] Invalid update option.");
        }
    }

    private ArrayList<String> formattedCourses() {
        ArrayList<String> list = new ArrayList<>();
        for (String c : auditedCourses) list.add(c + " [AUDIT]");
        return list;
    }
}