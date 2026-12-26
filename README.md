# DCIT 201: Programming I - OOP in Java

- **Name:** Sampana Ebenezer Kwabena
- **Student ID:** 22457035
- **Repository:** https://github.com/EbenezerSampana/dcit201-assignment1-java-22457035

## How to run each question

Each question is in its own folder. There are no `package` statements, so you can compile and run each one separately. I used JDK 21 (the `instanceof` pattern matching in Q3 and Q4 needs Java 16+).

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

### Why no `setBalance()` and no `getPin()`?

The balance is the money in the wallet and the PIN is private. If there was a `setBalance()`, any other code could just do `wallet.setBalance(1000000)` and change the money without checking the PIN, the daily limit, or even whether the amount makes sense. If there was a `getPin()`, another class could read the PIN and use it to withdraw or change it.

That is why the balance only changes through `deposit()`, `withdraw()` and `transfer()`, and those methods check the rules first. The PIN is only checked inside the class with `pinMatches()` and it is never returned.

If `balance` was `public`, someone could write `wallet.balance = 999999;` or even `wallet.balance = -50;`. That would skip the PIN check, the daily limit and the transaction count, so the object could end up in a wrong state and the transaction count would not match what actually happened.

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

### Class hierarchy

```text
Vehicle
|-- Trotro
|-- Taxi
`-- IntercityBus
    `-- VipBus
```

### Overriding `getRegistrationNumber()` in `Taxi`

I added this to `Taxi` in a temporary copy (not in the submitted code):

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

**Explanation:** `getRegistrationNumber()` is declared as `final` in `Vehicle`, so subclasses are not allowed to override it. The registration number is meant to stay the same, and making the method `final` lets the compiler enforce that.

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

### Compile-time vs run-time polymorphism

**Compile-time polymorphism (overloading):** The two `calculateBonus` methods in `Payroll` have the same name but different parameters: `calculateBonus(Employee e)` and `calculateBonus(Employee e, double percent)`. The compiler decides which one to use based on the arguments passed.

**Run-time polymorphism (overriding):** `calculatePay()` and `getRole()` are overridden in the subclasses. When the program calls `e.calculatePay()` inside `totalPayroll()` or inside `toString()`, Java decides at run time which version to run based on the actual object.

`describe()` is not overriding. It uses `instanceof` pattern matching to check the actual type when it needs subclass-specific data like hours worked or sales total.

**Why each employee prints the correct role even though the array type is `Employee[]`:** The array is declared as `Employee[]`, but each element still holds a real object of a subclass (for example `HourlyEmployee` or `Intern`). When `getRole()` is called, Java uses the actual object’s class to pick the right method. That is why the roles come out as Salaried, Hourly, Commission and Intern.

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

### Trying `new Notification(...)`

I tried this in `main` in a temporary test file (not in the submitted code):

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

**Explanation:** `Notification` is abstract, and it also has abstract methods that do not have bodies. Java cannot create an object from it because it is incomplete on its own. We can only create objects of the concrete subclasses like `SmsNotification`, `EmailNotification` and `PushNotification`. But we can still use `Notification` as a type, which is why `NotificationService` can store different notification types in one list.

### Why `Notification` is an abstract class and `Schedulable` is an interface

`Notification` is an abstract class because all notifications share common data and common code. Every notification has a recipient and a message, and they all use the same `send()` method. So it makes sense for `Notification` to hold those fields and that shared method, while leaving `getChannel()`, `isValidRecipient()` and `getCost()` for the subclasses to define.

`Schedulable` is an interface because it only represents one ability: being able to be scheduled. It does not need fields or shared code. Also, a class can only extend one class but it can implement an interface, so using an interface lets `SmsNotification` and `EmailNotification` be schedulable while `PushNotification` is not.

---

## Use of AI tools

I used Claude to help me understand some errors, check my work against the assignment requirements, and simplify some parts of the code and README. I still reviewed the code and made sure I understood what it does before submitting it.
