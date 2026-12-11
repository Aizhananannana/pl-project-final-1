import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {
//1
    public static double getRate(String currency) {
        if (currency.equals("USD")) return 87.0;
        if (currency.equals("EUR")) return 95.0;
        if (currency.equals("RUB")) return 0.95;
        if (currency.equals("KGS")) return 1.0;
        return -1;
    }
//2
    public static double toKGS(double amount, String currency) {
        double rate = getRate(currency);
        if (amount < 0 || rate < 0) {
            return -1;
        }
        return amount * rate;
    }
//3
    public static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
//4
    public static String findCurrency(String line) {
        String text = line.toLowerCase();
        if (text.contains("$") || text.contains("usd")) return "USD";
        if (text.contains("€") || text.contains("eur")) return "EUR";
        if (text.contains("₽") || text.contains("rub") || text.contains("руб")) return "RUB";
        if (text.contains("kgs") || text.contains("som") || text.contains("сом") || text.contains("с.")) return "KGS";
        return "???";
    }
    //5
    public static double findAmount(String line) {
        String number = "";

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (Character.isDigit(c) || c == '.') {
                number = number + c;
            } else if (number.length() > 0) {
                break;
            }
        }
        if (number.length() == 0 || number.equals(".")) {
            return -1;
        }
        return Double.parseDouble(number);
    }
    //6
    public static String findType(String line) {
        String text = line.toLowerCase();
        if (text.contains("+") || text.contains("received") || text.contains("salary")
                || text.contains("bonus") || text.contains("freelance")) {
            return "INCOME";
        }
        if (text.contains("-") || text.contains("paid") || text.contains("spent") || text.contains("bought")) {
            return "EXPENSE";
        }
        return "UNKNOWN";
    }
    //7
    public static boolean skipWord(String word) {
        String w = word.toLowerCase();
        return w.equals("received") || w.equals("paid") || w.equals("spent")
                || w.equals("bought") || w.equals("for") || w.equals("from")
                || w.equals("usd") || w.equals("eur") || w.equals("rub")
                || w.equals("kgs") || w.equals("som") || w.equals("сом") || w.equals("с.");
    }
    //8
    public static String findNote(String line) {
        String[] words = line.split(" ");
        ArrayList<String> noteWords = new ArrayList<>();

        for (int i = 0; i < words.length; i++) {
            String w = words[i];
            if (findAmount(w) < 0 && !skipWord(w) && !w.equals("")) {
                noteWords.add(w);
            }
        }

        if (noteWords.isEmpty()) {
            return "Uncategorized";
        }
        return String.join(" ", noteWords);
    }
    //9
    public static String detectCategory(String note, String type) {
        String text = note.toLowerCase();
        if (type.equals("INCOME")) {
            if (text.contains("salary") || text.contains("freelance")) return "[Work/Salary]";
            if (text.contains("bonus")) return "[Bonus]";
            return "[Other Income]";
        }
        if (text.contains("coffee") || text.contains("lunch") || text.contains("groceries") || text.contains("food")) {
            return "[Food & Drinks]";
        }
        if (text.contains("internet") || text.contains("bill") || text.contains("rent") || text.contains("electricity")) {
            return "[Bills & Utilities]";
        }
        if (text.contains("taxi") || text.contains("bus") || text.contains("fuel")) {
            return "[Transport]";
        }
        return "[General]";
    }
    //10
    public static String getFinancialAdvice(double income, double expense) {
        if (income == 0 && expense == 0) {
            return "Tip: No valid transactions found yet. Add more records to track your budget!";
        }
        if (expense > income) {
            return "Tip: Warning! You spent more than you earned. Try cutting down on non-essential expenses.";
        }
        double savingsRate = ((income - expense) / income) * 100;
        if (savingsRate >= 50) {
            return "Tip: Great job! You saved " + round2(savingsRate) + "% of your income. Keep it up!";
        } else if (savingsRate >= 20) {
            return "Tip: Good balance! You saved " + round2(savingsRate) + "% of your income.";
        } else {
            return "Tip: Your savings rate is low (" + round2(savingsRate) + "%). Try to save at least 20%.";
        }
    }
    //11
    //формирует готовый файл для ввода текста
    public static String makeLine(int num, String type, double amount, String currency, String note) {
        double kgs = toKGS(amount, currency);
        String amountStr = (amount >= 0) ? "" + round2(amount) : "INVALID";
        String kgsStr = (kgs >= 0 && !type.equals("UNKNOWN")) ? round2(kgs) + " KGS" : "INVALID";
        String category = detectCategory(note, type);

        String warning = "";
        if (currency.equals("???") && type.equals("UNKNOWN")) {
            warning = " [Warning: Missing currency & type]";
        } else if (currency.equals("???")) {
            warning = " [Warning: Missing currency]";
        } else if (type.equals("UNKNOWN")) {
            warning = " [Warning: Missing type]";
        } else if (amount < 0) {
            warning = " [Warning: Missing amount]";
        }

        return num + ". [" + type + "] | Amount: " + amountStr + " " + currency
                + " (" + kgsStr + ") | Category: " + category + " | Note: " + note + warning;
    }
    //12
    //читает входной файл, парсит транзакции, считает итоги и сохраняет отчёт
    public static void runParser(String inputFile, String outputFile) {
        ArrayList<String> inputLines = new ArrayList<>();
        ArrayList<String> outputLines = new ArrayList<>();

        try {
            Scanner scanner = new Scanner(new File(inputFile));
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (!line.equals("")) {
                    inputLines.add(line);
                }
            }
            scanner.close();

            outputLines.add("=== PARSED TRANSACTIONS ===");
            double totalIncome = 0;
            double totalOutcome = 0;
            int flagged = 0;
            boolean hasTemplate = false;
            int num = 1;

            for (int i = 0; i < inputLines.size(); i++) {
                String line = inputLines.get(i);

                if (i == 0 && line.startsWith("TEMPLATE:")) {
                    hasTemplate = true;
                    continue;
                }

                String type;
                double amount;
                String currency;
                String note;

                if (hasTemplate) {
                    String[] parts = line.split(" ");
                    type = (parts.length > 0) ? findType(parts[0]) : "UNKNOWN";
                    amount = (parts.length > 1) ? findAmount(parts[1]) : -1;
                    currency = (parts.length > 2) ? findCurrency(parts[2]) : "???";
                    note = line.contains("-") ? line.substring(line.indexOf("-") + 1).trim() : "Uncategorized";
                } else {
                    type = findType(line);
                    amount = findAmount(line);
                    currency = findCurrency(line);
                    note = findNote(line);
                }

                double kgs = toKGS(amount, currency);
                if (kgs >= 0 && type.equals("INCOME")) {
                    totalIncome = totalIncome + kgs;
                } else if (kgs >= 0 && type.equals("EXPENSE")) {
                    totalOutcome = totalOutcome + kgs;
                } else {
                    flagged++;
                }

                outputLines.add(makeLine(num, type, amount, currency, note));
                num++;
            }

            double balance = totalIncome - totalOutcome;
            outputLines.add("");
            outputLines.add("=== FINANCIAL SUMMARY (Base: KGS) ===");
            outputLines.add("Total Income:   " + round2(totalIncome) + " KGS");
            outputLines.add("Total Outcome:  " + round2(totalOutcome) + " KGS");
            outputLines.add("Net Balance:    " + round2(balance) + " KGS");
            outputLines.add("Skipped/Flagged Entries: " + flagged);
            outputLines.add(getFinancialAdvice(totalIncome, totalOutcome));

            FileWriter writer = new FileWriter(outputFile);
            for (int i = 0; i < outputLines.size(); i++) {
                writer.write(outputLines.get(i) + "\n");
            }
            writer.close();

        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
        }
    }
    //13
    //Автоматически создаёт 5 тестовых входных файлов
    public static void generateTestFiles() {
        try {
            FileWriter w1 = new FileWriter("input_1.txt");
            w1.write("Received +1500 USD salary from TechCorp\nCoffee -4.50$\nPaid 3500 KGS for internet bill\nBonus 200 EUR\n2500 som spent groceries\nTransfer 100\nFreelance payment +8500 с.\n");
            w1.close();

            FileWriter w2 = new FileWriter("input_2.txt");
            w2.write("50 USD paid lunch\nLunch paid 50 USD\nPaid lunch 50 USD\n+1000 EUR received bonus\n");
            w2.close();

            FileWriter w3 = new FileWriter("input_3.txt");
            w3.write("Salary +1000$\nBought ticket -150€\nPaid 5000₽ rent\nFreelance +12000 с.\n");
            w3.close();

            FileWriter w4 = new FileWriter("input_4.txt");
            w4.write("+500 USD\n-1200 KGS\n+50 EUR\n");
            w4.close();

            FileWriter w5 = new FileWriter("input_5.txt");
            w5.write("Taxi 350 KGS\nBook 15 USD\nInternet 1200 som\n");
            w5.close();
        } catch (IOException e) {
            System.out.println("Error generating test files: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        generateTestFiles();

        for (int i = 1; i <= 10; i++) {
            String inFile = "input_" + i + ".txt";
            String outFile = "output_" + i + ".txt";
            runParser(inFile, outFile);
            System.out.println("Done: " + inFile + " -> " + outFile);
        }
    }
}
