# DCIT 201: Programming I - Object-Oriented Programming Principles in Java

- **Name:** Sampana Ebenezer Kwabena
- **Student ID:** 22457035
- **Repository:** <PASTE YOUR PUBLIC GITHUB REPOSITORY LINK HERE>

## How to run each question

Each question is in its own folder, has no `package` statements, and compiles on its own (tested with JDK 21; the `instanceof` pattern matching in Q3 and Q4 needs Java 16 or later).

| Question | Commands |
|---|---|
| Q1 Encapsulation | `cd q1-encapsulation` then `javac *.java` then `java WalletTest` |
| Q2 Inheritance | `cd q2-inheritance` then `javac *.java` then `java VehicleTest` |
| Q3 Polymorphism | `cd q3-polymorphism` then `javac *.java` then `java PayrollTest` |
| Q4 Abstraction | `cd q4-abstraction` then `javac *.java` then `java NotificationTest` |

---

## Question 1: Encapsulation (Mobile Money Wallet)

### Output

```text
Created: Ama Mensah (024****567): GHS 0.00
Created: Kofi Boateng (055****543): GHS 0.00

--- Deposits ---
Deposit 8000 into Ama (valid): true
Deposit -50 into Ama (invalid): false
Deposit 0 into Ama (invalid): false
Ama balance: 8000.0

--- Withdrawals ---
Withdraw 100 with wrong PIN: false
Withdraw 500 with correct PIN: true
Withdraw 0 with correct PIN: false
Ama balance: 7500.0

--- Transfer ---
Ama -> Kofi 1000 (valid): true
Ama -> Kofi 100 with wrong PIN: false
Ama -> null: false
Ama -> Ama (same wallet): false
Ama: Ama Mensah (024****567): GHS 6500.00
Kofi: Kofi Boateng (055****543): GHS 1000.00

--- Larger than balance ---
Kofi withdraws 5000 (balance is 1000): false

--- Daily limit (GHS 5000.0) ---
Withdraw 3000 (total 4500, allowed): true
Withdraw 600 (total 5100, breaks limit): false
Withdraw 500 (total 5000, exactly the limit): true
Withdraw 1 more (over the limit): false
Ama balance: 3000.0

--- PIN change ---
Change PIN with wrong old PIN: false
Change PIN to 'abcd' (not digits): false
Change PIN to '12' (too short): false
Change PIN 1234 -> 5678: true
Ama withdraws 10 with old PIN 1234: false
Ama transfers 10 to Kofi with old PIN: false
Ama transfers 10 to Kofi with new PIN: false (daily limit already used, so it fails)

--- Invalid wallets are rejected ---
Caught (phone=12345, pin=1234): Phone number must be 10 digits starting with 0.
Caught (phone=1234567890, pin=1234): Phone number must be 10 digits starting with 0.
Caught (phone=02412345ab, pin=1234): Phone number must be 10 digits starting with 0.
Caught (phone=0241234567, pin=12345): PIN must be exactly 4 digits.
Caught (phone=0241234567, pin=12a4): PIN must be exactly 4 digits.

--- Final state ---
Ama Mensah (024****567): GHS 3000.00  | transactions: 5
Kofi Boateng (055****543): GHS 1000.00  | transactions: 1
```

### In your README: why no `setBalance()` and no `getPin()`?

The balance is money, and the PIN is a secret. If the class had `setBalance()`, any code could write `wallet.setBalance(1000000)` and create money from nothing, skipping every rule (positive amounts, correct PIN, enough funds, daily limit, transaction count). If it had `getPin()`, any other class could read the PIN and then withdraw or change it. The only way to change the balance is through `deposit`, `withdraw` and `transfer`, and each of them checks the rules first. The PIN is only ever compared inside the class (`pinMatches`), and it is never returned.

If `balance` were `public`, anyone could do `wallet.balance = 999999;` or `wallet.balance = -50;`. That would bypass the PIN check, the daily limit and the transaction count, so the transaction count would no longer match the real history. It would also be impossible to change the rules later (for example, to add a fee), because outside code would depend on touching the field directly. With `private` fields, the class keeps its own data valid.

---

## Question 2: Inheritance (Transport Fares)

### Output

```text
Trip distance: 20.0 km

Vehicle
  Reg: GR-1234-24 | Capacity: 15
  Fare for 20 km: GHS 35.00

Trotro
  Reg: GW-5521-23 | Capacity: 18 | Route: Circle - Madina
  Fare for 20 km: GHS 19.00

Taxi
  Reg: GT-9087-22 | Capacity: 4 | A/C: No
  Fare for 20 km: GHS 40.00

Taxi
  Reg: GE-4410-25 | Capacity: 4 | A/C: Yes
  Fare for 20 km: GHS 48.00

IntercityBus
  Reg: AS-2210-24 | Capacity: 60 | Company: OA Travel
  Fare for 20 km: GHS 50.00

VipBus
  Reg: GN-7700-25 | Capacity: 45 | Company: VIP Jeoun | Wi-Fi: Yes
  Fare for 20 km: GHS 75.00

```

### In your README: class hierarchy

```text
Vehicle
|-- Trotro
|-- Taxi
`-- IntercityBus
    `-- VipBus
```

### In your README: overriding `getRegistrationNumber()` in `Taxi`

I added this to `Taxi` (in a temporary copy, not in the submitted code):

```java
@Override
public String getRegistrationNumber() {
    return "FAKE";
}
```

Compiler error:

```text
Taxi.java:19: error: getRegistrationNumber() in Taxi cannot override getRegistrationNumber() in Vehicle
    public String getRegistrationNumber() {
                  ^
  overridden method is final
1 error
```

**Explanation:** In `Vehicle`, the method is declared `public final String getRegistrationNumber()`. The `final` keyword on a method means "this method cannot be overridden in any subclass". The registration number identifies a vehicle, so no subclass should be able to change how it is reported. The compiler enforces this, which is why `Taxi` is rejected. (The field itself is also `private final`, so it is set once in the constructor and never changes.)

---

## Question 3: Polymorphism (Staff Payroll)

### Output

```text
=== Staff ===
[S001] Dr. Esi Owusu | Role: Salaried | Pay: GHS 6000.00
[H002] Kwame Asante | Role: Hourly | Pay: GHS 4750.00
[C003] Akosua Darko | Role: Commission | Pay: GHS 4500.00
[I004] Yaw Frimpong | Role: Intern | Pay: GHS 1200.00

=== Total payroll: GHS 16450.00 ===

=== Bonus for Kwame Asante ===
Default bonus (10%): GHS 475.00
Bonus at 15%:        GHS 712.50

=== describe() ===
Dr. Esi Owusu is on a fixed amount.
Kwame Asante worked 180.0 hours.
Akosua Darko sold GHS 50000.00.
Yaw Frimpong is on a fixed amount.

=== Extra check: exactly 160 hours ===
[H099] Boundary Case | Role: Hourly | Pay: GHS 4000.00
```

### In your README: compile-time vs run-time polymorphism

**Compile-time polymorphism (method overloading):** the two `Payroll.calculateBonus` methods, `calculateBonus(Employee e)` and `calculateBonus(Employee e, double percent)`. They have the same name but different parameter lists, and the compiler chooses which one to call from the arguments written in the code. (The one-argument version simply calls the two-argument version with 10.)

**Run-time polymorphism (method overriding):** `calculatePay()` and `getRole()` are overridden in `HourlyEmployee`, `CommissionEmployee` and `Intern` (only `getRole()` for `Intern`). The call `e.calculatePay()` inside `Payroll.totalPayroll` and `Employee.toString()` is decided while the program runs, from the real object. `describe()` is not polymorphism itself; it is an explicit type check with `instanceof` for when the extra data of a subclass is needed.

**Why each employee prints the correct role even though the array type is `Employee[]`:** The array type only decides which methods can be called (those declared in `Employee`). Which version actually runs is decided by dynamic dispatch, using the real class of the object stored in the array. For example, `staff[1]` is declared as `Employee` but really holds a `HourlyEmployee`, so `getRole()` runs the `HourlyEmployee` version and returns `"Hourly"`. `Employee.toString()` calls `getRole()` and `calculatePay()` instead of reading its own fields, so the right subclass version is used there as well.

---

## Question 4: Abstraction (Student Notification Service)

### Output

```text
Long SMS length: 321 characters

=== sendAll() ===
SENT [SMS] to 0241234567 | "Lectures resume on Monday." | Cost: GHS 0.05
SENT [SMS] to 0551112222 | "Dear student, the end of semes..." | Cost: GHS 0.15
FAILED [SMS]: invalid recipient '12345'
SENT [Email] to student@ug.edu.gh | "Your results are ready." | Cost: GHS 0.00
FAILED [Email]: invalid recipient 'student-at-ug'
SENT [Push] to tok_abc123xyz789 | "Class moved to Room 4." | Cost: GHS 0.00
FAILED [Push]: invalid recipient 'tok_short'

Total cost of valid notifications: GHS 0.20

=== scheduleAll("2026-12-22 08:00") ===
SMS to 0241234567 scheduled for 2026-12-22 08:00
SMS to 0551112222 scheduled for 2026-12-22 08:00
Skipped SMS to 12345 (invalid recipient)
Email to student@ug.edu.gh scheduled for 2026-12-22 08:00
Skipped Email to student-at-ug (invalid recipient)
Skipped Push to tok_abc123xyz789 (not schedulable)
Skipped Push to tok_short (invalid recipient)
Scheduled: 3
```

### In your README: `new Notification(...)`

I wrote this in `main` (in a temporary test file, not in the submitted code):

```java
Notification n = new Notification("0241234567", "Hello");
```

Compiler error:

```text
BadTest.java:3: error: Notification is abstract; cannot be instantiated
        Notification n = new Notification("0241234567", "Hello");
                         ^
1 error
```

**Explanation:** `Notification` is declared `abstract` and has abstract methods (`getChannel()`, `isValidRecipient()`, `getCost()`) with no body. An object of it would not know how to do those things, so Java does not allow you to create one. You can only create objects of concrete subclasses (`SmsNotification`, `EmailNotification`, `PushNotification`), but you can still use `Notification` as a variable or list type, which is exactly what `NotificationService` does.

### In your README: why is `Notification` an abstract class and `Schedulable` an interface?

`Notification` is a real "is-a" parent: every notification has a recipient and a message (shared state), and shares the same `send()` logic. An abstract class can hold fields, a constructor and a `final` method like `send()`, and it leaves only the channel-specific parts abstract. `Schedulable` is only a *capability*: "this thing can be scheduled". It has no state and no shared code, and it can apply to a class regardless of where it sits in the hierarchy. A class can extend only one class but implement many interfaces, so using an interface lets `SmsNotification` and `EmailNotification` have the scheduling ability while `PushNotification` does not, without forcing every notification to be schedulable. `NotificationService.scheduleAll` uses `instanceof Schedulable` to pick out only those that can be scheduled.

---

## Use of AI tools

I used an AI tool, **Claude Code (Anthropic)**, to help with this assignment. It wrote the Java classes, the four test programs and the draft of this README from the assignment sheet. It compiled and ran each program, and the outputs and compiler errors above are the real results of those runs. I (Sampana Ebenezer Kwabena) supplied the assignment, my name and student ID, and I am responsible for the submission.
