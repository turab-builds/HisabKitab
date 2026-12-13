package com.hisabkitab.api;

import com.hisabkitab.service.CsvService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class ApiController {
    private final CsvService csv;
    public ApiController(CsvService csv) { this.csv = csv; }

    @GetMapping("/health") public Map<String,Object> health() { return Map.of("status","ok","app","Hisab Kitab"); }

    @PostMapping("/auth/register") public Map<String,Object> register(@RequestBody Map<String,String> body) {
        String owner = required(body,"owner"), shop = required(body,"shop"), username = required(body,"username"), password = required(body,"password");
        if (!csv.accounts().isEmpty()) throw error(HttpStatus.CONFLICT,"An account already exists. Please log in.");
        if (username.length() < 8 || !username.matches("[A-Za-z0-9]+")) throw error(HttpStatus.BAD_REQUEST,"Username must be at least 8 letters or numbers.");
        if (password.length() < 8) throw error(HttpStatus.BAD_REQUEST,"Password must be at least 8 characters.");
        csv.register(owner,shop,username,password);
        return Map.of("message","Account created. Please log in.");
    }
    @PostMapping("/auth/login") public Map<String,Object> login(@RequestBody Map<String,String> body) {
        String username = required(body,"username"), password = required(body,"password");
        for (Map<String,String> a : csv.accounts()) if (a.get("username").equalsIgnoreCase(username) && a.get("password").equals(password))
            return Map.of("owner",a.get("owner"),"shop",a.get("shop"),"username",a.get("username"));
        throw error(HttpStatus.UNAUTHORIZED,"Incorrect username or password.");
    }

    @GetMapping("/dashboard") public Map<String,Object> dashboard() {
        List<Map<String,Object>> products = csv.products(), customers = csv.customers(), history = csv.history();
        int stock = products.stream().mapToInt(p -> integer(p.get("stock"))).sum();
        double outstanding = customers.stream().mapToDouble(c -> decimal(c.get("balance"))).sum();
        double purchases = history.stream().filter(h -> "PURCHASE".equals(h.get("action"))).mapToDouble(h -> decimal(h.get("amount"))).sum();
        double payments = history.stream().filter(h -> "PAYMENT".equals(h.get("action"))).mapToDouble(h -> decimal(h.get("amount"))).sum();
        long low = products.stream().filter(p -> integer(p.get("stock")) <= 5).count();
        Map<String,Object> highest = customers.stream().max(Comparator.comparingDouble(c -> decimal(c.get("balance")))).orElse(null);
        return map("productTypes",products.size(),"unitsInStock",stock,"customerCount",customers.size(),"outstandingCredit",outstanding,"lowStockCount",low,"recordedPurchases",purchases,"paymentsReceived",payments,"highestCreditCustomer",highest,"recentHistory",history.stream().limit(6).toList());
    }

    @GetMapping("/products") public List<Map<String,Object>> products() { return csv.products(); }
    @PostMapping("/products") public Map<String,Object> addProduct(@RequestBody Map<String,Object> b) {
        String name = required(b,"name"); double price = positive(b.get("price")); int stock = nonNegativeInt(b.get("stock"));
        List<Map<String,Object>> rows = csv.products();
        if (rows.size() >= 500) throw error(HttpStatus.BAD_REQUEST,"Product limit reached.");
        if (rows.stream().anyMatch(p -> p.get("name").toString().equalsIgnoreCase(name))) throw error(HttpStatus.CONFLICT,"Product already exists.");
        int id = rows.stream().mapToInt(p -> integer(p.get("id"))).max().orElse(0) + 1;
        Map<String,Object> p = map("id",id,"name",name,"price",price,"stock",stock); rows.add(p); csv.saveProducts(rows); csv.log("PRODUCT_ADDED",name,"Product added",0); return p;
    }
    @PutMapping("/products/{id}") public Map<String,Object> updateProduct(@PathVariable int id,@RequestBody Map<String,Object> b) {
        List<Map<String,Object>> rows=csv.products(); Map<String,Object> p=find(rows,id,"Product");
        String old=String.valueOf(p.get("name"));
        if(b.containsKey("name")){String n=required(b,"name"); if(rows.stream().anyMatch(x->integer(x.get("id"))!=id && x.get("name").toString().equalsIgnoreCase(n))) throw error(HttpStatus.CONFLICT,"This product name is already used.");p.put("name",n);}
        if(b.containsKey("price")){p.put("price",positive(b.get("price")));csv.log("PRICE_UPDATED",old,"Price changed",0);}
        if(b.containsKey("stock")){p.put("stock",nonNegativeInt(b.get("stock")));csv.log("STOCK_UPDATED",old,"Stock changed",0);}
        if(b.containsKey("name") && !old.equals(p.get("name"))) csv.log("RENAMED",old,"New name "+p.get("name"),0);
        csv.saveProducts(rows); return p;
    }
    @DeleteMapping("/products/{id}") public Map<String,Object> deleteProduct(@PathVariable int id) { List<Map<String,Object>> rows=csv.products(); Map<String,Object> p=find(rows,id,"Product"); rows.remove(p);csv.saveProducts(rows);csv.log("PRODUCT_DELETED",p.get("name").toString(),"Deleted",0);return Map.of("message","Product deleted."); }
    @GetMapping("/products/low-stock") public List<Map<String,Object>> lowStock() { return csv.products().stream().filter(p -> integer(p.get("stock")) <= 5).toList(); }

    @GetMapping("/customers") public List<Map<String,Object>> customers() { return csv.customers(); }
    @PostMapping("/customers") public Map<String,Object> addCustomer(@RequestBody Map<String,Object> b) {
        String name=required(b,"name"); List<Map<String,Object>> rows=csv.customers();
        if(rows.size()>=500)throw error(HttpStatus.BAD_REQUEST,"Customer limit reached.");
        if(rows.stream().anyMatch(c->c.get("name").toString().equalsIgnoreCase(name)))throw error(HttpStatus.CONFLICT,"Customer already exists.");
        int id=rows.stream().mapToInt(c->integer(c.get("id"))).max().orElse(0)+1;
        Map<String,Object> c=map("id",id,"name",name,"products","","total",0.0,"paid",0.0,"balance",0.0);rows.add(c);csv.saveCustomers(rows);csv.log("CUSTOMER_ADDED",name,"Account created",0);return c;
    }
    @GetMapping("/customers/{id}") public Map<String,Object> customer(@PathVariable int id) { return find(csv.customers(),id,"Customer"); }
    @PostMapping("/customers/{id}/purchase") public Map<String,Object> purchase(@PathVariable int id,@RequestBody Map<String,Object> b) {
        List<Map<String,Object>> customers=csv.customers(), products=csv.products();Map<String,Object> c=find(customers,id,"Customer");int productId=nonNegativeInt(b.get("productId"));int qty=nonNegativeInt(b.get("quantity"));if(qty<1)throw error(HttpStatus.BAD_REQUEST,"Quantity must be at least 1.");
        Map<String,Object> p=find(products,productId,"Product");int stock=integer(p.get("stock"));if(qty>stock)throw error(HttpStatus.BAD_REQUEST,"Only "+stock+" available.");
        double amount=decimal(p.get("price"))*qty;p.put("stock",stock-qty);double total=decimal(c.get("total"))+amount;c.put("total",total);c.put("balance",total-decimal(c.get("paid")));
        String item=p.get("name")+" x "+qty+" (Rs. "+amount+"); ";c.put("products",c.get("products").toString()+item);csv.saveProducts(products);csv.saveCustomers(customers);csv.log("PURCHASE",c.get("name").toString(),p.get("name")+" x "+qty,amount);
        return map("message","Purchase recorded.","amount",amount,"customer",c,"product",p);
    }
    @PostMapping("/customers/{id}/payment") public Map<String,Object> payment(@PathVariable int id,@RequestBody Map<String,Object> b) {
        List<Map<String,Object>> customers=csv.customers();Map<String,Object> c=find(customers,id,"Customer");double amount=positive(b.get("amount"));double balance=decimal(c.get("balance"));if(balance<=0)throw error(HttpStatus.BAD_REQUEST,"No balance due.");if(amount>balance)throw error(HttpStatus.BAD_REQUEST,"Payment cannot be more than the balance.");
        c.put("paid",decimal(c.get("paid"))+amount);c.put("balance",balance-amount);csv.saveCustomers(customers);csv.log("PAYMENT",c.get("name").toString(),"Payment received",amount);return map("message","Payment received.","customer",c);
    }
    @GetMapping("/history") public List<Map<String,Object>> history() { return csv.history(); }

    private Map<String,Object> find(List<Map<String,Object>> rows,int id,String label){return rows.stream().filter(x->integer(x.get("id"))==id).findFirst().orElseThrow(()->error(HttpStatus.NOT_FOUND,label+" not found."));}
    private String required(Map<String,?> b,String key){Object v=b.get(key);String s=v==null?"":v.toString().trim();if(s.isEmpty()||s.contains(","))throw error(HttpStatus.BAD_REQUEST,"Please enter a valid "+key+" without commas.");return s;}
    private double positive(Object v){double n=decimal(v);if(n<=0)throw error(HttpStatus.BAD_REQUEST,"Amount must be greater than zero.");return n;}
    private int nonNegativeInt(Object v){try{int n=(int)Double.parseDouble(String.valueOf(v));if(n<0||Double.parseDouble(String.valueOf(v))!=n)throw new Exception();return n;}catch(Exception e){throw error(HttpStatus.BAD_REQUEST,"Enter a valid whole number (zero or greater).");}}
    private int integer(Object v){return (int)decimal(v);} private double decimal(Object v){try{return Double.parseDouble(String.valueOf(v));}catch(Exception e){return 0;}}
    private ResponseStatusException error(HttpStatus s,String m){return new ResponseStatusException(s,m);}
    private Map<String,Object> map(Object... v){Map<String,Object> m=new LinkedHashMap<>();for(int i=0;i<v.length;i+=2)m.put((String)v[i],v[i+1]);return m;}
}
