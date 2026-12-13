package com.hisabkitab.service;

import org.springframework.stereotype.Service;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class CsvService {
    private final Path dataDir = Paths.get("data");
    private final Path productsFile = dataDir.resolve("products.csv");
    private final Path khataFile = dataDir.resolve("khata.csv");
    private final Path accountsFile = dataDir.resolve("shopkeeper.csv");
    private final Path historyFile = dataDir.resolve("history.csv");

    public CsvService() { initialize(); }

    public synchronized void initialize() {
        try {
            Files.createDirectories(dataDir);
            if (!Files.exists(productsFile)) Files.createFile(productsFile);
            createWithHeader(khataFile, "CustomerID,CustomerName,Products,Total,Paid,Balance\n");
            createWithHeader(accountsFile, "OwnerName,ShopName,Username,Salt,PasswordHash\n");
            createWithHeader(historyFile, "DateTime,Action,Name,Details,Amount\n");
        } catch (IOException e) { throw new RuntimeException("Could not initialize CSV files: " + e.getMessage()); }
    }

    private void createWithHeader(Path path, String header) throws IOException {
        if (!Files.exists(path)) Files.writeString(path, header);
    }

    public synchronized List<Map<String,Object>> products() {
        List<Map<String,Object>> result = new ArrayList<>();
        try {
            int row = 0;
            for (String line : Files.readAllLines(productsFile)) {
                String[] d = line.split(",", -1);
                if (d.length != 4) continue;
                try {
                    result.add(map("id", Integer.parseInt(d[0]), "name", d[1], "price", Double.parseDouble(d[2]), "stock", Integer.parseInt(d[3])));
                    row++;
                } catch (NumberFormatException ignored) { }
            }
        } catch (IOException e) { throw new RuntimeException("Could not read products."); }
        return result;
    }

    public synchronized List<Map<String,Object>> customers() {
        List<Map<String,Object>> result = new ArrayList<>();
        try {
            for (String line : Files.readAllLines(khataFile)) {
                if (line.startsWith("CustomerID,")) continue;
                String[] d = line.split(",", -1);
                if (d.length != 6) continue;
                try { result.add(map("id", Integer.parseInt(d[0]), "name", d[1], "products", d[2], "total", Double.parseDouble(d[3]), "paid", Double.parseDouble(d[4]), "balance", Double.parseDouble(d[5]))); }
                catch (NumberFormatException ignored) { }
            }
        } catch (IOException e) { throw new RuntimeException("Could not read customers."); }
        return result;
    }

    public synchronized List<Map<String,Object>> history() {
        List<Map<String,Object>> result = new ArrayList<>();
        try {
            for (String line : Files.readAllLines(historyFile)) {
                String[] d = line.split(",", -1);
                if (d.length == 5 && !d[0].equals("DateTime")) result.add(map("dateTime",d[0],"action",d[1],"name",d[2],"details",d[3],"amount",number(d[4])));
            }
        } catch (IOException e) { throw new RuntimeException("Could not read history."); }
        Collections.reverse(result);
        return result;
    }

    public synchronized List<Map<String,String>> accounts() {
        List<Map<String,String>> result = new ArrayList<>();
        try {
            for (String line : Files.readAllLines(accountsFile)) {
                String[] d = line.split(",", -1);
                if (d.length == 5 && !d[0].equals("OwnerName")) result.add(Map.of("owner",d[0],"shop",d[1],"username",d[2],"password",d[4]));
                else if (d.length == 4 && !d[0].equals("OwnerName")) result.add(Map.of("owner",d[0],"shop",d[1],"username",d[2],"password",d[3]));
            }
        } catch (IOException e) { throw new RuntimeException("Could not read accounts."); }
        return result;
    }

    public synchronized void saveProducts(List<Map<String,Object>> rows) {
        List<String> lines = new ArrayList<>();
        for (Map<String,Object> p : rows) lines.add(p.get("id") + "," + clean(p.get("name")) + "," + p.get("price") + "," + p.get("stock"));
        write(productsFile, lines);
    }
    public synchronized void saveCustomers(List<Map<String,Object>> rows) {
        List<String> lines = new ArrayList<>(); lines.add("CustomerID,CustomerName,Products,Total,Paid,Balance");
        for (Map<String,Object> c : rows) lines.add(c.get("id") + "," + clean(c.get("name")) + "," + clean(c.get("products")) + "," + c.get("total") + "," + c.get("paid") + "," + c.get("balance"));
        write(khataFile, lines);
    }
    public synchronized void register(String owner, String shop, String username, String password) {
        try { Files.writeString(accountsFile, owner + "," + shop + "," + username + ",," + password + "\n", StandardOpenOption.APPEND); }
        catch (IOException e) { throw new RuntimeException("Could not save account."); }
    }
    public synchronized void log(String action, String name, String details, double amount) {
        String line = LocalDateTime.now() + "," + action + "," + clean(name) + "," + clean(details) + "," + amount + "\n";
        try { Files.writeString(historyFile, line, StandardOpenOption.APPEND); }
        catch (IOException e) { throw new RuntimeException("Could not save history."); }
    }
    private void write(Path file, List<String> lines) { try { Files.write(file, lines); } catch (IOException e) { throw new RuntimeException("Could not save CSV data."); } }
    private String clean(Object value) { return String.valueOf(value).replace(",", " ").replace("\n", " ").replace("\r", " "); }
    private double number(String s) { try { return Double.parseDouble(s); } catch (Exception e) { return 0; } }
    private Map<String,Object> map(Object... values) { Map<String,Object> m = new LinkedHashMap<>(); for(int i=0;i<values.length;i+=2)m.put((String)values[i],values[i+1]); return m; }
}
