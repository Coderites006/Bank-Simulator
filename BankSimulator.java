import java.util.Random;

// 1. Abstract Base Class: Account
abstract class Account {
    // Encapsulation: Private fields for data integrity
    private String accountNumber;
    private double balance;

    // Static member for generating unique account numbers
    private static int nextAccountId = 1001;

    // Constructor
    public Account(double initialBalance) {
        // Automatically generate a sequential account number
        this.accountNumber = "ACC-" + nextAccountId++;
        this.balance = initialBalance;
        System.out.printf("New %s created with Account No: %s, Initial Balance: $%.2f%n", 
                          this.getClass().getSimpleName(), this.accountNumber, this.balance);
    }

    // Abstract methods for operations (Polymorphism)
    // Subclasses MUST implement these
    public abstract void deposit(double amount);
    public abstract void withdraw(double amount);
    
    // Concrete method
    public String getAccountSummary() {
        return String.format("[%s] Account No: %s | Current Balance: $%.2f", 
                             this.getClass().getSimpleName(), this.accountNumber, this.balance);
    }

    // Getters
    public String getAccountNumber() {
        return accountNumber;
    }

    public double getBalance() {
        return balance;
    }
    
    // Protected setter to allow subclasses to modify the balance
    protected void setBalance(double newBalance) {
        this.balance = newBalance;
    }
}

// 2. Concrete Subclass: SavingsAccount
class SavingsAccount extends Account {
    private final double interestRate; // 2.5% fixed

    public SavingsAccount(double initialBalance, double rate) {
        super(initialBalance);
        this.interestRate = rate;
    }

    // Implementation of deposit
    @Override
    public void deposit(double amount) {
        if (amount > 0) {
            setBalance(getBalance() + amount);
            System.out.printf("-> Deposit successful: $%.2f. New Balance: $%.2f%n", 
                              amount, getBalance());
        } else {
            System.out.println("-> Deposit failed: Amount must be positive.");
        }
    }

    // Implementation of withdraw
    @Override
    public void withdraw(double amount) {
        if (amount > 0) {
            if (getBalance() >= amount) {
                setBalance(getBalance() - amount);
                System.out.printf("-> Withdrawal successful: $%.2f. New Balance: $%.2f%n", 
                                  amount, getBalance());
            } else {
                System.out.printf("-> Withdrawal failed: Insufficient funds. Available: $%.2f%n", 
                                  getBalance());
            }
        } else {
            System.out.println("-> Withdrawal failed: Amount must be positive.");
        }
    }

    // Unique method for SavingsAccount
    public void applyInterest() {
        double interest = getBalance() * interestRate;
        setBalance(getBalance() + interest);
        System.out.printf("-> Interest applied (%.2f%%): $%.2f. New Balance: $%.2f%n", 
                          interestRate * 100, interest, getBalance());
    }
}

// 3. Concrete Subclass: CheckingAccount
class CheckingAccount extends Account {
    private final double overdraftLimit; // Example: $500 limit

    public CheckingAccount(double initialBalance, double limit) {
        super(initialBalance);
        this.overdraftLimit = limit;
    }

    // Implementation of deposit (same as Savings for simplicity)
    @Override
    public void deposit(double amount) {
        if (amount > 0) {
            setBalance(getBalance() + amount);
            System.out.printf("-> Deposit successful: $%.2f. New Balance: $%.2f%n", 
                              amount, getBalance());
        } else {
            System.out.println("-> Deposit failed: Amount must be positive.");
        }
    }
    
    // Implementation of withdraw with overdraft logic
    @Override
    public void withdraw(double amount) {
        if (amount > 0) {
            double netBalanceAfterWithdrawal = getBalance() - amount;
            
            // Check if the withdrawal exceeds the allowed limit (Current Balance + Overdraft Limit)
            if (netBalanceAfterWithdrawal >= -overdraftLimit) {
                setBalance(netBalanceAfterWithdrawal);
                
                String status = netBalanceAfterWithdrawal < 0 ? 
                                "(Overdraft used)" : "(Standard withdrawal)";
                                
                System.out.printf("-> Withdrawal successful: $%.2f %s. New Balance: $%.2f%n", 
                                  amount, status, getBalance());
            } else {
                System.out.printf("-> Withdrawal failed: Exceeds overdraft limit ($%.2f). Max withdrawable: $%.2f%n", 
                                  overdraftLimit, getBalance() + overdraftLimit);
            }
        } else {
            System.out.println("-> Withdrawal failed: Amount must be positive.");
        }
    }
    
    // Unique method for CheckingAccount
    public double getCurrentOverdraftUsed() {
        return getBalance() < 0 ? -getBalance() : 0.0;
    }
}


// 4. Main Driver Class: BankSimulator
public class BankSimulator {
    public static void main(String[] args) {
        System.out.println("--- Starting Bank Simulation ---");

        // 1. Create Accounts
        System.out.println("\n--- 1. Account Creation ---");
        
        // Polymorphism in action: Account references hold different concrete types
        Account aliceSavings = new SavingsAccount(1000.00, 0.025);
        Account bobChecking = new CheckingAccount(250.00, 500.00);

        System.out.println("\n--- 2. Savings Account (Alice) Operations ---");
        
        // Initial state
        System.out.println(aliceSavings.getAccountSummary());
        
        // Deposit operation (Polymorphic call)
        aliceSavings.deposit(500.00);
        
        // Withdrawal operation (Polymorphic call)
        aliceSavings.withdraw(200.00); 
        
        // Attempt failed withdrawal
        aliceSavings.withdraw(2000.00);

        // Call unique method (requires casting or checking instance type)
        if (aliceSavings instanceof SavingsAccount) {
            ((SavingsAccount) aliceSavings).applyInterest();
        }
        
        System.out.println(aliceSavings.getAccountSummary());


        System.out.println("\n--- 3. Checking Account (Bob) Operations ---");
        
        // Initial state
        System.out.println(bobChecking.getAccountSummary());
        
        // Standard withdrawal
        bobChecking.withdraw(100.00); // Balance: 250 - 100 = 150
        
        // Withdrawal requiring overdraft
        bobChecking.withdraw(300.00); // Balance: 150 - 300 = -150 (Overdraft used)
        
        // Attempt to exceed overdraft limit (Max withdrawal is 500 + 150 = 650)
        bobChecking.withdraw(600.00); // Should fail (net balance would be -750, > -500 limit)

        // Deposit to cover overdraft
        bobChecking.deposit(500.00); // Balance: -150 + 500 = 350

        // Call unique method (requires casting or checking instance type)
        if (bobChecking instanceof CheckingAccount) {
            double used = ((CheckingAccount) bobChecking).getCurrentOverdraftUsed();
            System.out.printf("-> Current Overdraft Used: $%.2f%n", used);
        }

        System.out.println(bobChecking.getAccountSummary());
        
        System.out.println("\n--- Simulation Complete ---");
    }
}
