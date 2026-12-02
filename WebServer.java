import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lightweight built-in HTTP server for the FinCore Web Application.
 * Uses JDK's built-in com.sun.net.httpserver.HttpServer (no external libraries required)
 * and delegates all banking operations to BankService.
 */
public class WebServer {

    private static final int PORT = 8080;
    private static final BankService bankService = new BankService();
    private static final Path WEB_DIR = Paths.get("web");

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // Static frontend files
        server.createContext("/", WebServer::handleStaticFiles);

        // REST API endpoints backed by BankService (Java OOP layer)
        server.createContext("/api/overview", WebServer::handleOverview);
        server.createContext("/api/customers", WebServer::handleCustomers);
        server.createContext("/api/accounts", WebServer::handleAccounts);
        server.createContext("/api/deposit", WebServer::handleDeposit);
        server.createContext("/api/withdraw", WebServer::handleWithdraw);
        server.createContext("/api/transfer", WebServer::handleTransfer);
        server.createContext("/api/transactions", WebServer::handleTransactions);
        server.createContext("/api/loans", WebServer::handleLoans);
        server.createContext("/api/emi", WebServer::handleEmi);

        server.setExecutor(null);
        server.start();

        System.out.println("========================================");
        System.out.println("  FinCore Web Server is running!");
        System.out.println("  Open: http://localhost:" + PORT);
        System.out.println("  Press Ctrl+C to stop.");
        System.out.println("========================================");
    }

    // ==================== STATIC FILE HANDLER ====================

    private static void handleStaticFiles(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        String path = exchange.getRequestURI().getPath();
        if ("/".equals(path)) {
            path = "/index.html";
        }

        // Prevent path traversal outside web/
        Path resolved = WEB_DIR.resolve(path.substring(1)).normalize();
        if (!resolved.startsWith(WEB_DIR) || !Files.exists(resolved) || Files.isDirectory(resolved)) {
            sendText(exchange, 404, "text/plain", "404 Not Found");
            return;
        }

        String contentType = getContentType(resolved.toString());
        byte[] bytes = Files.readAllBytes(resolved);
        exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String getContentType(String filename) {
        if (filename.endsWith(".html")) return "text/html";
        if (filename.endsWith(".css")) return "text/css";
        if (filename.endsWith(".js")) return "application/javascript";
        if (filename.endsWith(".svg")) return "image/svg+xml";
        if (filename.endsWith(".json")) return "application/json";
        return "application/octet-stream";
    }

    // ==================== API HANDLERS ====================

    private static void handleOverview(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, errorJson("Method not allowed"));
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"customers\":").append(customersToJson(bankService.getAllCustomers())).append(",");
        sb.append("\"accounts\":").append(accountsToJson(bankService.getAllAccounts())).append(",");
        sb.append("\"transactions\":").append(transactionsToJson(bankService.getAllTransactions())).append(",");
        sb.append("\"loans\":").append(loansToJson(bankService.getAllLoans()));
        sb.append("}");
        sendJson(exchange, 200, sb.toString());
    }

    private static void handleCustomers(HttpExchange exchange) throws IOException {
        try {
            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJson(exchange, 200, customersToJson(bankService.getAllCustomers()));
                return;
            }
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                Map<String, String> body = parseFlatJson(readBody(exchange));
                Customer customer = bankService.addCustomer(
                        requireString(body, "name", "Customer name"),
                        requireString(body, "phoneNumber", "Phone number")
                );
                sendJson(exchange, 201, customerToJson(customer));
                return;
            }
            sendJson(exchange, 405, errorJson("Method not allowed"));
        } catch (Exception e) {
            sendJson(exchange, 400, errorJson(e.getMessage()));
        }
    }

    private static void handleAccounts(HttpExchange exchange) throws IOException {
        try {
            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                String query = exchange.getRequestURI().getQuery();
                if (query != null && query.startsWith("accountNumber=")) {
                    String accNo = query.substring("accountNumber=".length());
                    BankAccount acc = bankService.findAccount(accNo);
                    sendJson(exchange, 200, accountToJson(acc));
                } else {
                    sendJson(exchange, 200, accountsToJson(bankService.getAllAccounts()));
                }
                return;
            }
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                Map<String, String> body = parseFlatJson(readBody(exchange));
                String customerId = requireString(body, "customerId", "Customer ID");
                int accountType = parseIntField(body, "accountType", "Account type");
                double initialDeposit = parseDoubleField(body, "initialDeposit", "Initial deposit");

                BankAccount account = bankService.createAccount(customerId, accountType, initialDeposit);
                sendJson(exchange, 201, accountToJson(account));
                return;
            }
            sendJson(exchange, 405, errorJson("Method not allowed"));
        } catch (Exception e) {
            sendJson(exchange, 400, errorJson(e.getMessage()));
        }
    }

    private static void handleDeposit(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, errorJson("Method not allowed"));
            return;
        }
        try {
            Map<String, String> body = parseFlatJson(readBody(exchange));
            String accountNumber = requireString(body, "accountNumber", "Account number");
            double amount = parseDoubleField(body, "amount", "Amount");

            bankService.deposit(accountNumber, amount);
            BankAccount updated = bankService.findAccount(accountNumber);
            sendJson(exchange, 200, accountToJson(updated));
        } catch (Exception e) {
            sendJson(exchange, 400, errorJson(e.getMessage()));
        }
    }

    private static void handleWithdraw(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, errorJson("Method not allowed"));
            return;
        }
        try {
            Map<String, String> body = parseFlatJson(readBody(exchange));
            String accountNumber = requireString(body, "accountNumber", "Account number");
            double amount = parseDoubleField(body, "amount", "Amount");

            bankService.withdraw(accountNumber, amount);
            BankAccount updated = bankService.findAccount(accountNumber);
            sendJson(exchange, 200, accountToJson(updated));
        } catch (InsufficientFundsException e) {
            sendJson(exchange, 400, errorJson(e.getMessage()));
        } catch (Exception e) {
            sendJson(exchange, 400, errorJson(e.getMessage()));
        }
    }

    private static void handleTransfer(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, errorJson("Method not allowed"));
            return;
        }
        try {
            Map<String, String> body = parseFlatJson(readBody(exchange));
            String fromAccount = requireString(body, "fromAccount", "Source account");
            String toAccount = requireString(body, "toAccount", "Destination account");
            double amount = parseDoubleField(body, "amount", "Amount");
            String remark = body.getOrDefault("remark", "");

            if (remark.trim().isEmpty()) {
                bankService.transferMoney(fromAccount, toAccount, amount);
            } else {
                bankService.transferMoney(fromAccount, toAccount, amount, remark);
            }

            BankAccount updatedFrom = bankService.findAccount(fromAccount);
            sendJson(exchange, 200, accountToJson(updatedFrom));
        } catch (InsufficientFundsException e) {
            sendJson(exchange, 400, errorJson(e.getMessage()));
        } catch (Exception e) {
            sendJson(exchange, 400, errorJson(e.getMessage()));
        }
    }

    private static void handleTransactions(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, errorJson("Method not allowed"));
            return;
        }
        try {
            String query = exchange.getRequestURI().getQuery();
            ArrayList<Transaction> list;
            if (query != null && query.startsWith("accountNumber=")) {
                String accNo = query.substring("accountNumber=".length()).trim();
                list = accNo.isEmpty() || "ALL".equalsIgnoreCase(accNo)
                        ? bankService.getAllTransactions()
                        : bankService.getTransactionsForAccount(accNo);
            } else {
                list = bankService.getAllTransactions();
            }
            sendJson(exchange, 200, transactionsToJson(list));
        } catch (Exception e) {
            sendJson(exchange, 400, errorJson(e.getMessage()));
        }
    }

    private static void handleLoans(HttpExchange exchange) throws IOException {
        try {
            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJson(exchange, 200, loansToJson(bankService.getAllLoans()));
                return;
            }
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                Map<String, String> body = parseFlatJson(readBody(exchange));
                String customerId = requireString(body, "customerId", "Customer ID");
                int loanType = parseIntField(body, "loanType", "Loan type");
                double principal = parseDoubleField(body, "principalAmount", "Principal amount");
                int tenureMonths = parseIntField(body, "tenureMonths", "Tenure (months)");

                Loan loan = bankService.applyForLoan(customerId, loanType, principal, tenureMonths);
                sendJson(exchange, 201, loanToJson(loan));
                return;
            }
            sendJson(exchange, 405, errorJson("Method not allowed"));
        } catch (Exception e) {
            sendJson(exchange, 400, errorJson(e.getMessage()));
        }
    }

    private static void handleEmi(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, errorJson("Method not allowed"));
            return;
        }
        try {
            Map<String, String> body = parseFlatJson(readBody(exchange));
            int loanType = parseIntField(body, "loanType", "Loan type");
            double principal = parseDoubleField(body, "principalAmount", "Principal amount");
            int tenureMonths = parseIntField(body, "tenureMonths", "Tenure (months)");

            double rate;
            String typeName;
            if (loanType == 1) {
                rate = PersonalLoan.DEFAULT_INTEREST_RATE;
                typeName = "Personal Loan";
            } else if (loanType == 2) {
                rate = HomeLoan.DEFAULT_INTEREST_RATE;
                typeName = "Home Loan";
            } else {
                throw new IllegalArgumentException("Invalid loan type! Choose 1 for Personal Loan or 2 for Home Loan.");
            }

            double emi = Loan.calculateEMI(principal, rate, tenureMonths);
            double totalPayable = emi * tenureMonths;
            double totalInterest = totalPayable - principal;

            String json = String.format(Locale.US,
                    "{\"loanType\":\"%s\",\"annualInterestRate\":%.2f,\"principalAmount\":%.2f,"
                            + "\"tenureMonths\":%d,\"monthlyEmi\":%.2f,\"totalInterest\":%.2f,\"totalPayable\":%.2f}",
                    escapeJson(typeName), rate, principal, tenureMonths, emi, totalInterest, totalPayable);
            sendJson(exchange, 200, json);
        } catch (Exception e) {
            sendJson(exchange, 400, errorJson(e.getMessage()));
        }
    }

    // ==================== JSON SERIALIZATION HELPERS ====================

    private static String customersToJson(ArrayList<Customer> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(customerToJson(list.get(i)));
        }
        return sb.append("]").toString();
    }

    private static String customerToJson(Customer c) {
        return String.format(
                "{\"customerId\":\"%s\",\"name\":\"%s\",\"phoneNumber\":\"%s\"}",
                escapeJson(c.getCustomerId()), escapeJson(c.getName()), escapeJson(c.getPhoneNumber()));
    }

    private static String accountsToJson(ArrayList<BankAccount> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(accountToJson(list.get(i)));
        }
        return sb.append("]").toString();
    }

    private static String accountToJson(BankAccount acc) {
        double overdraft = (acc instanceof CurrentAccount) ? ((CurrentAccount) acc).getOverdraftLimit() : 0.0;
        double minBalance = (acc instanceof SavingsAccount) ? SavingsAccount.getMinimumBalance() : 0.0;
        return String.format(Locale.US,
                "{\"accountNumber\":\"%s\",\"accountType\":\"%s\",\"customerId\":\"%s\","
                        + "\"customerName\":\"%s\",\"phoneNumber\":\"%s\",\"balance\":%.2f,"
                        + "\"annualInterest\":%.2f,\"overdraftLimit\":%.2f,\"minimumBalance\":%.2f}",
                escapeJson(acc.getAccountNumber()),
                escapeJson(acc.getAccountType()),
                escapeJson(acc.getCustomer().getCustomerId()),
                escapeJson(acc.getCustomer().getName()),
                escapeJson(acc.getCustomer().getPhoneNumber()),
                acc.getBalance(),
                acc.calculateInterest(),
                overdraft,
                minBalance);
    }

    private static String transactionsToJson(ArrayList<Transaction> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            Transaction t = list.get(i);
            sb.append(String.format(Locale.US,
                    "{\"transactionId\":\"%s\",\"accountNumber\":\"%s\",\"type\":\"%s\","
                            + "\"amount\":%.2f,\"timestamp\":\"%s\",\"description\":\"%s\"}",
                    escapeJson(t.getTransactionId()),
                    escapeJson(t.getAccountNumber()),
                    escapeJson(t.getType()),
                    t.getAmount(),
                    escapeJson(t.getTimestamp()),
                    escapeJson(t.getDescription())));
        }
        return sb.append("]").toString();
    }

    private static String loansToJson(ArrayList<Loan> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(loanToJson(list.get(i)));
        }
        return sb.append("]").toString();
    }

    private static String loanToJson(Loan loan) {
        double emi = loan.calculateEMI();
        return String.format(Locale.US,
                "{\"loanId\":\"%s\",\"loanType\":\"%s\",\"customerId\":\"%s\","
                        + "\"customerName\":\"%s\",\"principalAmount\":%.2f,\"annualInterestRate\":%.2f,"
                        + "\"tenureMonths\":%d,\"monthlyEmi\":%.2f,\"totalPayable\":%.2f}",
                escapeJson(loan.getLoanId()),
                escapeJson(loan.getLoanType()),
                escapeJson(loan.getCustomer().getCustomerId()),
                escapeJson(loan.getCustomer().getName()),
                loan.getPrincipalAmount(),
                loan.getAnnualInterestRate(),
                loan.getTenureMonths(),
                emi,
                loan.calculateTotalPayable());
    }

    // ==================== HTTP & PARSING HELPERS ====================

    private static String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static Map<String, String> parseFlatJson(String json) {
        Map<String, String> map = new HashMap<>();
        if (json == null || json.trim().isEmpty()) {
            return map;
        }
        Pattern pattern = Pattern.compile("\"([^\"]+)\"\\s*:\\s*(?:\"((?:\\\\.|[^\"])*)\"|([-+]?[0-9]*\\.?[0-9]+))");
        Matcher matcher = pattern.matcher(json);
        while (matcher.find()) {
            String key = matcher.group(1);
            String strVal = matcher.group(2);
            String numVal = matcher.group(3);
            if (strVal != null) {
                map.put(key, strVal.replace("\\\"", "\"").replace("\\\\", "\\"));
            } else if (numVal != null) {
                map.put(key, numVal);
            }
        }
        return map;
    }

    private static String requireString(Map<String, String> map, String key, String label) {
        String val = map.get(key);
        if (val == null || val.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        return val.trim();
    }

    private static int parseIntField(Map<String, String> map, String key, String label) {
        String val = requireString(map, key, label);
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " must be a valid whole number.");
        }
    }

    private static double parseDoubleField(Map<String, String> map, String key, String label) {
        String val = requireString(map, key, label);
        try {
            return Double.parseDouble(val);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " must be a valid number.");
        }
    }

    private static String errorJson(String message) {
        String safe = (message == null || message.trim().isEmpty()) ? "Invalid request." : message;
        return "{\"error\":\"" + escapeJson(safe) + "\"}";
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        sendText(exchange, status, "application/json", json);
    }

    private static void sendText(HttpExchange exchange, int status, String contentType, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
