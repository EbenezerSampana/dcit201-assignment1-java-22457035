/*
 * Name: Sampana Ebenezer Kwabena
 * Student ID: 22457035
 * Question 3: Polymorphism (Staff Payroll)
 */
public class Intern extends Employee {

    public static final double STIPEND = 1200.0;

    public Intern(String name, String staffId) {
        super(name, staffId, STIPEND); // fixed stipend passed to the parent
    }

    // Only getRole() is overridden; calculatePay() is inherited and returns the stipend.
    @Override
    public String getRole() {
        return "Intern";
    }
}
