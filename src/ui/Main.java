package ui;

import java.sql.SQLException;
import java.util.*;
import bank.*;
import service.*;
import dao.*;

public class Main {
    static Scanner sc = new Scanner(System.in);
    static client_service clients = new client_service();
    static AccountService accounts = new AccountService();
    static BankService bank = new BankService();
    static ClientDAO clientDAO = new ClientDAO();
    static AccountDAO accountDAO = new AccountDAO();
    static TransactionDAO transactionDAO = new TransactionDAO();
    static void deleteClient() throws SQLException {
        String id = ask("Client id");
        if (clients.find(id) == null)
            throw new IllegalArgumentException("Client not found.");
        if (accounts.hasAccounts(id))
            throw new IllegalArgumentException("This client still has accounts.");
        clientDAO.delete(id);
        clients.remove(id);
        System.out.println("Client deleted.");
    }
    static void updateClient() throws exceptionid, exceptionphone, exceptionmail, formatexception, SQLException {
        Client old = clients.find(ask("Client id"));
        if (old == null) throw new IllegalArgumentException("Client not found.");

        // creating a new Client checks all the values first
        Client checked = new Client(old.getId(), old.getLast_name(), old.getFirst_name(),
                ask("New phone"), ask("New address"), ask("New email"));
        clientDAO.update(checked);

        old.setPhone(checked.getPhone());
        old.setAddress(checked.getAddress());
        old.setEmail(checked.getEmail());
        System.out.println("Client updated.");
    }
    static void deleteAccount() throws SQLException {
        account a = findAccount();
        if (a.getBalance() != 0)
            throw new IllegalArgumentException("The balance must be 0. Withdraw or transfer the money first.");
        accountDAO.delete(a.getAccountnumber());
        accounts.remove(a.getAccountnumber());
        System.out.println("Account deleted.");
    }
    public static void main(String[] args) {
        try {
            for (Client c : clientDAO.findAll()) clients.add(c);
            accountDAO.loadInto(accounts, clients);
            bank.getHistory().addAll(transactionDAO.findAll());
        } catch (SQLException | exceptionid | exceptionphone | exceptionmail | formatexception e) {
            System.out.println("Loading failed: " + e.getMessage());
            return;
        }

        String choice;
        do {
        	System.out.println("\n1. Add client\n2. List clients\n3. Create account\n4. Deposit\n5. Withdraw\n6. Transfer\n7. History\n8. Delete client\n9. Update client\n10. Delete account\n0. Exit");
            choice = ask("Choice");

            try {
                if (choice.equals("1")) addClient();
                else if (choice.equals("2")) clients.getAll().forEach(System.out::println);
                else if (choice.equals("3")) createAccount();
                else if (choice.equals("4")) deposit();
                else if (choice.equals("5")) withdraw();
                else if (choice.equals("6")) transfer();
                else if (choice.equals("7")) bank.getHistory().forEach(System.out::println);
                else if (choice.equals("8")) deleteClient();
                else if (choice.equals("9")) updateClient();
                else if (choice.equals("10")) deleteAccount();
            } catch (SQLException e) {
                System.out.println("Database error, restart the program: " + e.getMessage());
            } catch (exceptionid | exceptionphone | exceptionmail | formatexception
                     | IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        } while (!choice.equals("0"));
    }

    static String ask(String label) {
        System.out.print(label + ": ");
        return sc.nextLine();
    }

    static void addClient() throws exceptionid, exceptionphone, exceptionmail, formatexception, SQLException {
        Client c = new Client(ask("Id"), ask("Last name"), ask("First name"),
                ask("Phone"), ask("Address"), ask("Email"));
        if (clients.find(c.getId()) != null)
            throw new IllegalArgumentException("This client already exists!");
        clientDAO.save(c);
        clients.add(c);
        System.out.println("Client added.");
    }

    static void createAccount() throws SQLException {
        Client owner = clients.find(ask("Client id"));
        if (owner == null) throw new IllegalArgumentException("Client not found.");
        String number = ask("Account number");
        if (accounts.find(number) != null) throw new IllegalArgumentException("Account already exists.");
        account a = new account(accounts.nextId(), number, 0, ask("Account type"), owner);
        accountDAO.save(a);
        accounts.add(a);
        System.out.println("Account created.");
    }

    static account findAccount() {
        account a = accounts.find(ask("Account number"));
        if (a == null) throw new IllegalArgumentException("Account not found.");
        return a;
    }

    static void deposit() throws SQLException {
        account a = findAccount();
        bank.deposit(a, Double.parseDouble(ask("Amount")));
        saveOperation(a);
        System.out.println("New balance: " + a.getBalance());
    }

    static void withdraw() throws SQLException {
        account a = findAccount();
        bank.withdraw(a, Double.parseDouble(ask("Amount")));
        saveOperation(a);
        System.out.println("New balance: " + a.getBalance());
    }

    static void transfer() throws SQLException {
        System.out.println("From:");
        account from = findAccount();
        System.out.println("To:");
        account to = findAccount();
        bank.transfer(from, to, Double.parseDouble(ask("Amount")));
        saveOperation(from, to);
        System.out.println("Transfer done.");
    }

    static void saveOperation(account... list) throws SQLException {
        List<transaction> history = bank.getHistory();
        accountDAO.saveOperation(history.get(history.size() - 1), list);
    }
}