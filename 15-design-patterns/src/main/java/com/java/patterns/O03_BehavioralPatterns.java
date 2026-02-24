package com.java.patterns;

import java.util.*;

/**
 * ============================================
 * BEHAVIORAL PATTERNS - Behind The Scenes
 * ============================================
 * 
 * Patterns for object communication.
 * 
 * Covered:
 * 1. Observer - Event notification
 * 2. Strategy - Interchangeable algorithms
 * 3. Command - Encapsulate requests
 * 4. Template Method - Algorithm skeleton
 * 5. State - State-dependent behavior
 */
public class O03_BehavioralPatterns {

    public static void main(String[] args) {
        System.out.println("=== Behavioral Design Patterns ===\n");

        observerDemo();
        strategyDemo();
        commandDemo();
        templateMethodDemo();
        stateDemo();
    }

    static void observerDemo() {
        System.out.println("--- Observer Pattern ---");
        
        NewsAgency agency = new NewsAgency();
        
        EmailSubscriber email = new EmailSubscriber("john@example.com");
        AppSubscriber app = new AppSubscriber("MobileApp");
        
        agency.subscribe(email);
        agency.subscribe(app);
        
        agency.publishNews("Breaking: Java 21 Released!");
        
        agency.unsubscribe(email);
        agency.publishNews("Update: Java 22 in development");
        
        System.out.println("""
        
        Observer: One-to-many dependency, notify on change.
        Use when: Event systems, MVC, pub-sub patterns.
        """);
    }

    static void strategyDemo() {
        System.out.println("--- Strategy Pattern ---");
        
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Item1", 100);
        cart.addItem("Item2", 50);
        
        // Pay with different strategies
        cart.pay(new CreditCardPayment("1234-5678-9012-3456"));
        cart.pay(new PayPalPayment("user@email.com"));
        
        // Can also use lambda for simple strategies
        cart.pay(amount -> System.out.println("Bitcoin payment of $" + amount));
        
        System.out.println("""
        
        Strategy: Define family of algorithms, make interchangeable.
        Use when: Multiple algorithms for same task.
        Modern: Often replaced by lambdas/method references.
        """);
    }

    static void commandDemo() {
        System.out.println("--- Command Pattern ---");
        
        // Receiver
        Light light = new Light();
        
        // Commands
        Command lightOn = new LightOnCommand(light);
        Command lightOff = new LightOffCommand(light);
        
        // Invoker
        RemoteControl remote = new RemoteControl();
        
        remote.setCommand(lightOn);
        remote.pressButton();
        
        remote.setCommand(lightOff);
        remote.pressButton();
        
        // Undo
        remote.pressUndo();
        
        // Macro command
        Command macro = new MacroCommand(List.of(lightOn, lightOff, lightOn));
        remote.setCommand(macro);
        System.out.println("Executing macro:");
        remote.pressButton();
        
        System.out.println("""
        
        Command: Encapsulate request as object.
        Use when: Undo/redo, queuing, logging operations.
        """);
    }

    static void templateMethodDemo() {
        System.out.println("--- Template Method Pattern ---");
        
        DataMiner csvMiner = new CSVDataMiner();
        DataMiner jsonMiner = new JSONDataMiner();
        
        System.out.println("CSV Mining:");
        csvMiner.mine("data.csv");
        
        System.out.println("\nJSON Mining:");
        jsonMiner.mine("data.json");
        
        System.out.println("""
        
        Template Method: Define algorithm skeleton, subclasses fill steps.
        Use when: Common algorithm with varying steps.
        """);
    }

    static void stateDemo() {
        System.out.println("--- State Pattern ---");
        
        VendingMachine machine = new VendingMachine();
        
        machine.selectProduct();  // No money
        machine.insertMoney();    // Now has money
        machine.selectProduct();  // Dispensing
        machine.selectProduct();  // Already dispensed
        
        System.out.println("""
        
        State: Object behavior changes based on internal state.
        Use when: State-dependent behavior, state machines.
        """);
    }
}

// ========== Observer ==========

interface Subscriber {
    void update(String news);
}

class EmailSubscriber implements Subscriber {
    private String email;
    public EmailSubscriber(String email) { this.email = email; }
    public void update(String news) {
        System.out.println("  Email to " + email + ": " + news);
    }
}

class AppSubscriber implements Subscriber {
    private String appName;
    public AppSubscriber(String appName) { this.appName = appName; }
    public void update(String news) {
        System.out.println("  Push to " + appName + ": " + news);
    }
}

class NewsAgency {
    private List<Subscriber> subscribers = new ArrayList<>();
    
    public void subscribe(Subscriber s) { subscribers.add(s); }
    public void unsubscribe(Subscriber s) { subscribers.remove(s); }
    
    public void publishNews(String news) {
        System.out.println("Publishing: " + news);
        subscribers.forEach(s -> s.update(news));
    }
}

// ========== Strategy ==========

@FunctionalInterface
interface PaymentStrategy {
    void pay(double amount);
}

class CreditCardPayment implements PaymentStrategy {
    private String cardNumber;
    public CreditCardPayment(String cardNumber) { this.cardNumber = cardNumber; }
    public void pay(double amount) {
        System.out.println("Paid $" + amount + " with card " + 
            cardNumber.substring(cardNumber.length() - 4));
    }
}

class PayPalPayment implements PaymentStrategy {
    private String email;
    public PayPalPayment(String email) { this.email = email; }
    public void pay(double amount) {
        System.out.println("Paid $" + amount + " via PayPal (" + email + ")");
    }
}

class ShoppingCart {
    private List<Map.Entry<String, Double>> items = new ArrayList<>();
    
    public void addItem(String name, double price) {
        items.add(Map.entry(name, price));
    }
    
    public double getTotal() {
        return items.stream().mapToDouble(Map.Entry::getValue).sum();
    }
    
    public void pay(PaymentStrategy strategy) {
        strategy.pay(getTotal());
    }
}

// ========== Command ==========

interface Command {
    void execute();
    void undo();
}

// Receiver
class Light {
    private boolean on = false;
    public void turnOn() { on = true; System.out.println("  Light is ON"); }
    public void turnOff() { on = false; System.out.println("  Light is OFF"); }
    public boolean isOn() { return on; }
}

class LightOnCommand implements Command {
    private Light light;
    public LightOnCommand(Light light) { this.light = light; }
    public void execute() { light.turnOn(); }
    public void undo() { light.turnOff(); }
}

class LightOffCommand implements Command {
    private Light light;
    public LightOffCommand(Light light) { this.light = light; }
    public void execute() { light.turnOff(); }
    public void undo() { light.turnOn(); }
}

class MacroCommand implements Command {
    private List<Command> commands;
    public MacroCommand(List<Command> commands) { this.commands = commands; }
    public void execute() { commands.forEach(Command::execute); }
    public void undo() { 
        for (int i = commands.size() - 1; i >= 0; i--) {
            commands.get(i).undo();
        }
    }
}

// Invoker
class RemoteControl {
    private Command command;
    private Command lastCommand;
    
    public void setCommand(Command command) { this.command = command; }
    
    public void pressButton() { 
        command.execute();
        lastCommand = command;
    }
    
    public void pressUndo() { 
        if (lastCommand != null) {
            System.out.println("Undoing...");
            lastCommand.undo();
        }
    }
}

// ========== Template Method ==========

abstract class DataMiner {
    // Template method
    public final void mine(String path) {
        openFile(path);
        String data = extractData();
        parseData(data);
        analyzeData();
        sendReport();
        closeFile();
    }
    
    // Common implementations
    private void openFile(String path) {
        System.out.println("  Opening: " + path);
    }
    
    private void closeFile() {
        System.out.println("  Closing file");
    }
    
    private void sendReport() {
        System.out.println("  Sending report");
    }
    
    // Abstract - subclasses implement
    protected abstract String extractData();
    protected abstract void parseData(String data);
    
    // Hook - optional override
    protected void analyzeData() {
        System.out.println("  Default analysis");
    }
}

class CSVDataMiner extends DataMiner {
    protected String extractData() {
        System.out.println("  Extracting CSV data");
        return "csv,data";
    }
    protected void parseData(String data) {
        System.out.println("  Parsing CSV: " + data);
    }
}

class JSONDataMiner extends DataMiner {
    protected String extractData() {
        System.out.println("  Extracting JSON data");
        return "{\"json\":\"data\"}";
    }
    protected void parseData(String data) {
        System.out.println("  Parsing JSON: " + data);
    }
    @Override
    protected void analyzeData() {
        System.out.println("  JSON-specific analysis");
    }
}

// ========== State ==========

interface VendingState {
    void insertMoney(VendingMachine machine);
    void selectProduct(VendingMachine machine);
    void dispense(VendingMachine machine);
}

class NoMoneyState implements VendingState {
    public void insertMoney(VendingMachine machine) {
        System.out.println("  Money inserted");
        machine.setState(new HasMoneyState());
    }
    public void selectProduct(VendingMachine machine) {
        System.out.println("  Insert money first!");
    }
    public void dispense(VendingMachine machine) {
        System.out.println("  Pay first!");
    }
}

class HasMoneyState implements VendingState {
    public void insertMoney(VendingMachine machine) {
        System.out.println("  Already has money");
    }
    public void selectProduct(VendingMachine machine) {
        System.out.println("  Product selected, dispensing...");
        machine.setState(new DispensingState());
        machine.dispense();
    }
    public void dispense(VendingMachine machine) {
        System.out.println("  Select product first!");
    }
}

class DispensingState implements VendingState {
    public void insertMoney(VendingMachine machine) {
        System.out.println("  Wait for dispensing");
    }
    public void selectProduct(VendingMachine machine) {
        System.out.println("  Already dispensing");
    }
    public void dispense(VendingMachine machine) {
        System.out.println("  Product dispensed!");
        machine.setState(new NoMoneyState());
    }
}

class VendingMachine {
    private VendingState state = new NoMoneyState();
    
    public void setState(VendingState state) { this.state = state; }
    public void insertMoney() { state.insertMoney(this); }
    public void selectProduct() { state.selectProduct(this); }
    public void dispense() { state.dispense(this); }
}
