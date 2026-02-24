package com.java.patterns;

import java.util.*;

/**
 * ============================================
 * STRUCTURAL PATTERNS - Behind The Scenes
 * ============================================
 * 
 * Patterns for composing classes and objects.
 * 
 * Covered:
 * 1. Adapter - Convert interface
 * 2. Decorator - Add behavior dynamically
 * 3. Proxy - Control access
 * 4. Facade - Simplified interface
 * 5. Composite - Tree structures
 */
public class O02_StructuralPatterns {

    public static void main(String[] args) {
        System.out.println("=== Structural Design Patterns ===\n");

        adapterDemo();
        decoratorDemo();
        proxyDemo();
        facadeDemo();
        compositeDemo();
    }

    static void adapterDemo() {
        System.out.println("--- Adapter Pattern ---");
        
        // Old interface (what we have)
        XMLData xmlData = new XMLData("<data>value</data>");
        
        // New interface (what we need)
        JsonAnalyzer analyzer = new JsonAnalyzer();
        
        // Adapter converts XML to JSON interface
        JsonData adapted = new XmlToJsonAdapter(xmlData);
        analyzer.analyze(adapted);
        
        System.out.println("""
        
        Adapter: Converts interface A to interface B.
        Use when: integrating incompatible interfaces.
        """);
    }

    static void decoratorDemo() {
        System.out.println("--- Decorator Pattern ---");
        
        // Base component
        Coffee coffee = new SimpleCoffee();
        System.out.println(coffee.getDescription() + " - $" + coffee.getCost());
        
        // Decorated
        coffee = new MilkDecorator(coffee);
        System.out.println(coffee.getDescription() + " - $" + coffee.getCost());
        
        coffee = new SugarDecorator(coffee);
        System.out.println(coffee.getDescription() + " - $" + coffee.getCost());
        
        // Chain decorators
        Coffee fancy = new SugarDecorator(new MilkDecorator(new MilkDecorator(new SimpleCoffee())));
        System.out.println(fancy.getDescription() + " - $" + fancy.getCost());
        
        System.out.println("""
        
        Decorator: Adds behavior without modifying class.
        Use when: need to add features dynamically.
        Real example: Java I/O streams (BufferedInputStream, etc.)
        """);
    }

    static void proxyDemo() {
        System.out.println("--- Proxy Pattern ---");
        
        // Virtual proxy (lazy loading)
        System.out.println("Creating proxy (image not loaded yet):");
        Image image = new ImageProxy("photo.jpg");
        
        System.out.println("First display (triggers loading):");
        image.display();
        
        System.out.println("Second display (uses cached):");
        image.display();
        
        // Protection proxy
        Document doc = new DocumentProxy(new RealDocument("Secret.txt"), false);
        doc.read();   // Allowed
        doc.write("new content");  // Blocked!
        
        System.out.println("""
        
        Proxy Types:
        - Virtual: Lazy loading, caching
        - Protection: Access control
        - Remote: Network calls (RMI)
        - Logging: Add logging to calls
        """);
    }

    static void facadeDemo() {
        System.out.println("--- Facade Pattern ---");
        
        // Complex subsystems
        // CPU cpu = new CPU();
        // Memory memory = new Memory();
        // HardDrive hd = new HardDrive();
        // ... complex boot sequence
        
        // Facade simplifies
        ComputerFacade computer = new ComputerFacade();
        computer.start();
        
        System.out.println("""
        
        Facade: Provides simple interface to complex subsystem.
        Use when: simplifying library or framework usage.
        """);
    }

    static void compositeDemo() {
        System.out.println("--- Composite Pattern ---");
        
        // Leaf nodes
        FileComponent file1 = new FileLeaf("file1.txt", 100);
        FileComponent file2 = new FileLeaf("file2.txt", 200);
        FileComponent file3 = new FileLeaf("file3.txt", 300);
        
        // Composite nodes (folders)
        FolderComposite folder1 = new FolderComposite("Folder1");
        folder1.add(file1);
        folder1.add(file2);
        
        FolderComposite root = new FolderComposite("Root");
        root.add(folder1);
        root.add(file3);
        
        // Uniform operation on tree
        System.out.println("Total size: " + root.getSize() + " bytes");
        root.display("");
        
        System.out.println("""
        
        Composite: Tree structures, treat leaf/composite uniformly.
        Use when: recursive hierarchies (files, org charts, menus).
        """);
    }
}

// ========== Adapter ==========

// What we have
class XMLData {
    private String data;
    public XMLData(String data) { this.data = data; }
    public String getXml() { return data; }
}

// What we need
interface JsonData {
    String getJson();
}

// Adapter
class XmlToJsonAdapter implements JsonData {
    private XMLData xmlData;
    
    public XmlToJsonAdapter(XMLData xmlData) {
        this.xmlData = xmlData;
    }
    
    @Override
    public String getJson() {
        // Convert XML to JSON (simplified)
        return "{\"converted\": \"" + xmlData.getXml() + "\"}";
    }
}

class JsonAnalyzer {
    public void analyze(JsonData data) {
        System.out.println("Analyzing: " + data.getJson());
    }
}

// ========== Decorator ==========

interface Coffee {
    String getDescription();
    double getCost();
}

class SimpleCoffee implements Coffee {
    public String getDescription() { return "Simple Coffee"; }
    public double getCost() { return 1.0; }
}

abstract class CoffeeDecorator implements Coffee {
    protected Coffee decorated;
    public CoffeeDecorator(Coffee coffee) { this.decorated = coffee; }
}

class MilkDecorator extends CoffeeDecorator {
    public MilkDecorator(Coffee coffee) { super(coffee); }
    public String getDescription() { return decorated.getDescription() + " + Milk"; }
    public double getCost() { return decorated.getCost() + 0.5; }
}

class SugarDecorator extends CoffeeDecorator {
    public SugarDecorator(Coffee coffee) { super(coffee); }
    public String getDescription() { return decorated.getDescription() + " + Sugar"; }
    public double getCost() { return decorated.getCost() + 0.2; }
}

// ========== Proxy ==========

// Virtual Proxy
interface Image {
    void display();
}

class RealImage implements Image {
    private String filename;
    
    public RealImage(String filename) {
        this.filename = filename;
        loadFromDisk();
    }
    
    private void loadFromDisk() {
        System.out.println("  Loading " + filename + " from disk...");
    }
    
    public void display() {
        System.out.println("  Displaying " + filename);
    }
}

class ImageProxy implements Image {
    private RealImage realImage;
    private String filename;
    
    public ImageProxy(String filename) {
        this.filename = filename;
    }
    
    public void display() {
        if (realImage == null) {
            realImage = new RealImage(filename);  // Lazy load
        }
        realImage.display();
    }
}

// Protection Proxy
interface Document {
    void read();
    void write(String content);
}

class RealDocument implements Document {
    private String name;
    public RealDocument(String name) { this.name = name; }
    public void read() { System.out.println("Reading " + name); }
    public void write(String content) { System.out.println("Writing to " + name); }
}

class DocumentProxy implements Document {
    private Document document;
    private boolean hasWriteAccess;
    
    public DocumentProxy(Document doc, boolean writeAccess) {
        this.document = doc;
        this.hasWriteAccess = writeAccess;
    }
    
    public void read() { document.read(); }
    
    public void write(String content) {
        if (hasWriteAccess) {
            document.write(content);
        } else {
            System.out.println("Access denied: No write permission!");
        }
    }
}

// ========== Facade ==========

class CPU {
    public void freeze() { System.out.println("  CPU freeze"); }
    public void jump(long position) { System.out.println("  CPU jump to " + position); }
    public void execute() { System.out.println("  CPU execute"); }
}

class Memory {
    public void load(long position, byte[] data) {
        System.out.println("  Memory load at " + position);
    }
}

class HardDrive {
    public byte[] read(long lba, int size) {
        System.out.println("  HardDrive read from " + lba);
        return new byte[size];
    }
}

class ComputerFacade {
    private CPU cpu = new CPU();
    private Memory memory = new Memory();
    private HardDrive hardDrive = new HardDrive();
    
    public void start() {
        System.out.println("Starting computer...");
        cpu.freeze();
        memory.load(0, hardDrive.read(0, 1024));
        cpu.jump(0);
        cpu.execute();
        System.out.println("Computer started!");
    }
}

// ========== Composite ==========

interface FileComponent {
    String getName();
    int getSize();
    void display(String indent);
}

class FileLeaf implements FileComponent {
    private String name;
    private int size;
    
    public FileLeaf(String name, int size) {
        this.name = name;
        this.size = size;
    }
    
    public String getName() { return name; }
    public int getSize() { return size; }
    public void display(String indent) {
        System.out.println(indent + "📄 " + name + " (" + size + " bytes)");
    }
}

class FolderComposite implements FileComponent {
    private String name;
    private List<FileComponent> children = new ArrayList<>();
    
    public FolderComposite(String name) { this.name = name; }
    
    public void add(FileComponent component) { children.add(component); }
    public void remove(FileComponent component) { children.remove(component); }
    
    public String getName() { return name; }
    
    public int getSize() {
        return children.stream().mapToInt(FileComponent::getSize).sum();
    }
    
    public void display(String indent) {
        System.out.println(indent + "📁 " + name + "/");
        for (FileComponent child : children) {
            child.display(indent + "  ");
        }
    }
}
