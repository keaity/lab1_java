import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class lab1 {

    private static final String DATA_FILE = "bank_account.dat";

    static class Transaction {
        private final double amount;
        private final String type;
        private final String description;

        public Transaction(double amount, String type, String description) {
            this.amount = amount;
            this.type = type;
            this.description = description;
        }

        public double getAmount() {
            return amount;
        }

        public String getType() {
            return type;
        }

        public String getDescription() {
            return description;
        }

        @Override
        public String toString() {
            return type + ": " + amount + " рублей. (" + description + ")";
        }


        public String toFileString() {
            return type + "|" + amount + "|" + description;
        }

        public static Transaction fromFileString(String line) {
            String[] parts = line.split("\\|", 3);
            if (parts.length != 3) {
                throw new IllegalArgumentException("Неверный формат транзакции:" + line);
            }
            double amount = Double.parseDouble(parts[1]);
            return new Transaction(amount, parts[0], parts[2]);
        }
    }
    static class BankAccount{
        private double balance;
        private final List<Transaction> transactions;

        public BankAccount(){
            this.balance = 0.0;
            this.transactions = new ArrayList<>();

        }

        public void deposit(double amount, String description){
            if (amount <= 0){
                throw new IllegalArgumentException("Сумма может принимать только положительные значения");
            }
            balance += amount;
            transactions.add(new Transaction(amount, "Пополнение", description));
        }

        public void withdraw(double amount, String description){
            if (amount <= 0){
                throw new IllegalArgumentException("Сумма может принимать только положительные значения");

            }
            if (amount > balance){
                throw new IllegalArgumentException(
                        "На вашем счету недостаточно средств. Текущий баланс составляет: " + balance + "рублей"
                );
            }
            balance -= amount;
            transactions.add(new Transaction(amount, "Снятие", description));

        }

        public double getBalance(){
            return balance;
        }

        public List<Transaction> getTransactions(){
            return new ArrayList<>(transactions);
        }

        public List<Transaction> searchTransactions(String keyword){
            List<Transaction> result = new ArrayList<>(0);
            String lowerKeyword = keyword.toLowerCase();
            for (Transaction t : transactions){
                if (t.getType().toLowerCase().contains(lowerKeyword) ||
                t.getDescription().toLowerCase().contains(lowerKeyword) ||
                            String.valueOf(t.getAmount()).contains(keyword)) {
                    result.add(t);
                }
            }
            return result;
        }

        public void saveToFile(String filename) throws IOException{
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))){
                writer.write("Баланс:" + balance);
                writer.newLine();
                for (Transaction t : transactions){
                    writer.write("Транзакция:" + t.toFileString());
                    writer.newLine();
                }
            }
        }

        public static BankAccount loadFromFile(String filename) throws IOException{
            BankAccount account = new BankAccount();
            try (BufferedReader reader = new BufferedReader(new FileReader(filename))){
                String line;
                while ((line = reader.readLine()) != null){
                    if (line.startsWith("Баланс:")){
                        account.balance = Double.parseDouble(line.substring(8));
                    } else if (line.startsWith("Транзакция:")){
                        String txData = line.substring(3);
                        account.transactions.add(Transaction.fromFileString(txData));
                    }
                }
            }
            return account;
        }
    }
    public static void main(String[] args){
        Scanner scanner = new Scanner(System.in);
        BankAccount account;
        try{
            account = BankAccount.loadFromFile(DATA_FILE);
            System.out.println("Счет загружен успешно");
        } catch (IOException e){
            account = new BankAccount();
            System.out.println("Файл не найден. Создаем новый счет");
        }

        System.out.println("Добро пожаловать в банк!");

        while (true){
            printMenu();
            String choice = scanner.nextLine().trim();

            try{
                switch(choice) {
                    case "1":
                        handleDeposit(scanner, account);
                        break;
                    case "2":
                        handleWithdraw(scanner, account);
                        break;
                    case "3":
                        System.out.println("Текущий баланс: " + account.getBalance() + " рублей.\n");
                        break;
                    case "4":
                        showAllTransactions(account);
                        break;
                    case "5":
                        handleSearch(scanner, account);
                        break;
                    case "6":
                        account.saveToFile(DATA_FILE);
                        System.out.println("Данные сохранены.");
                        scanner.close();
                        return;
                    default:
                        System.out.println("Произошла ошибка при выборе! Попробуйте снова\n");
                }
            }catch (Exception e){
                System.out.println("Ошибка: " + e.getMessage() + "\n");
            }
        }
    }

    private static void printMenu(){
        System.out.println("Выберите действие: ");
        System.out.println("1- Положить деньги ");
        System.out.println("2- Снять деньги ");
        System.out.println("3- Показать баланс ");
        System.out.println("4- Показать все операции ");
        System.out.println("5 - Найти операцию по ключевому слову ");
        System.out.println("6- Выйти и сохранить изменения ");
        System.out.println("Введите ваш выбор - ");
    }

    private static void handleDeposit(Scanner scanner, BankAccount account ){
        System.out.print("Введите сумму, на которую хотели бы пополнить счет: ");
        String input = scanner.nextLine().trim();
        try{
            double amount = Double.parseDouble(input);
            System.out.print("Добавьте описание к операции: ");
            String desc = scanner.nextLine().trim();
            if (desc.isEmpty()) desc = "Пополнение";
            account.deposit(amount, desc);
            System.out.println("Счет пополнен на " + amount + " рублей\n");
        } catch (NumberFormatException e){
            System.out.println("Ошибка! Введите корректное число\n");
        }catch (IllegalArgumentException e){
            System.out.println("Ошибка: "+ e.getMessage() + "\n");
        }
    }

    private static void handleWithdraw(Scanner scanner, BankAccount account){
        System.out.print("Введите сумму, которую хотели бы снять: ");
        String input = scanner.nextLine().trim();
        try{
            double amount = Double.parseDouble(input);
            System.out.print("Добавьте описание к операции: ");
            String desc = scanner.nextLine().trim();
            if (desc.isEmpty()) desc = "Снятие";
            account.withdraw(amount, desc);
            System.out.println("Снято " + amount + " рублей\n");
        } catch (NumberFormatException e){
            System.out.println("Ошибка! ВВедите корректное число\n");
        }catch (IllegalArgumentException e){
            System.out.println("Ошибка: " + e.getMessage() + "\n");
        }
    }

    private static void showAllTransactions(BankAccount account){
        List<Transaction> transactions = account.getTransactions();
        if (transactions.isEmpty()){
            System.out.println("История операций пуста\n");
            return;
        }
        System.out.println("\n История операций ");
        for (int i = 0; i < transactions.size(); i++){
            System.out.println((i + 1) + ". " + transactions.get(i));
        }
        System.out.println("\n");
    }

    private static void handleSearch(Scanner scanner, BankAccount account){
        System.out.println("Введите ключевое слово или сумму для поиска: ");
        String keyword = scanner.nextLine().trim();
        if (keyword.isEmpty()){
            System.out.println("Вы ничего не ввели. Поиск не удался\n");
            return;
        }
        List<Transaction> results = account.searchTransactions(keyword);
        System.out.println("\n Результат поиска по ' " + keyword + "' ");
        if (results.isEmpty()){
            System.out.println("Ничего не найдено");
        } else {
            for (Transaction t : results){
                System.out.println(t);
            }
        }
        System.out.println("\n");
    }
}
