package com.java.io;

import java.io.*;

/**
 * ============================================
 * JAVA IO STREAMS - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. Stream Hierarchy:
 *    
 *    BYTE STREAMS (binary data):
 *    InputStream (abstract)
 *    ├── FileInputStream
 *    ├── ByteArrayInputStream
 *    ├── BufferedInputStream (decorator)
 *    ├── DataInputStream (decorator)
 *    └── ObjectInputStream (serialization)
 * 
 *    OutputStream (abstract)
 *    ├── FileOutputStream
 *    ├── ByteArrayOutputStream
 *    ├── BufferedOutputStream (decorator)
 *    ├── DataOutputStream (decorator)
 *    └── ObjectOutputStream (serialization)
 * 
 *    CHARACTER STREAMS (text data):
 *    Reader (abstract)
 *    ├── FileReader
 *    ├── InputStreamReader (bridge: byte→char)
 *    ├── BufferedReader (decorator)
 *    └── StringReader
 * 
 *    Writer (abstract)
 *    ├── FileWriter
 *    ├── OutputStreamWriter (bridge: char→byte)
 *    ├── BufferedWriter (decorator)
 *    └── PrintWriter
 * 
 * 2. Decorator Pattern:
 *    - Wrap streams to add functionality
 *    - BufferedInputStream wraps FileInputStream
 *    - Can chain multiple decorators
 * 
 * 3. ALWAYS close streams (try-with-resources)
 */
public class F01_IOStreams {

    public static void main(String[] args) throws IOException {
        System.out.println("=== Java IO Streams ===\n");

        byteStreamsDemo();
        characterStreamsDemo();
        bufferedStreamsDemo();
        dataStreamsDemo();
    }

    static void byteStreamsDemo() throws IOException {
        System.out.println("--- Byte Streams (Binary Data) ---");
        
        String filename = "test_bytes.bin";
        
        // Writing bytes
        try (FileOutputStream fos = new FileOutputStream(filename)) {
            byte[] data = {72, 101, 108, 108, 111};  // "Hello" in ASCII
            fos.write(data);
            fos.write(33);  // Single byte: "!"
            System.out.println("Written bytes to " + filename);
        }
        
        // Reading bytes
        try (FileInputStream fis = new FileInputStream(filename)) {
            System.out.print("Read bytes: ");
            int b;
            while ((b = fis.read()) != -1) {  // -1 indicates EOF
                System.out.print((char) b);
            }
            System.out.println();
        }
        
        // Reading into byte array
        try (FileInputStream fis = new FileInputStream(filename)) {
            byte[] buffer = new byte[1024];
            int bytesRead = fis.read(buffer);  // Returns number of bytes read
            System.out.println("Read " + bytesRead + " bytes into buffer");
        }
        
        // ByteArrayOutputStream - in-memory byte stream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        baos.write("In-memory stream".getBytes());
        byte[] result = baos.toByteArray();
        System.out.println("ByteArrayOutputStream: " + new String(result));
        
        // Cleanup
        new File(filename).delete();
        System.out.println();
    }

    static void characterStreamsDemo() throws IOException {
        System.out.println("--- Character Streams (Text Data) ---");
        
        String filename = "test_chars.txt";
        
        // Writing characters
        try (FileWriter fw = new FileWriter(filename)) {
            fw.write("Hello, World!\n");
            fw.write("Line 2\n");
            fw.write('A');  // Single character
            System.out.println("Written text to " + filename);
        }
        
        // Appending to file
        try (FileWriter fw = new FileWriter(filename, true)) {  // true = append
            fw.write("\nAppended line");
        }
        
        // Reading characters
        try (FileReader fr = new FileReader(filename)) {
            System.out.print("Read text: ");
            int c;
            while ((c = fr.read()) != -1) {
                System.out.print((char) c);
            }
            System.out.println();
        }
        
        // InputStreamReader - bridge from byte to character stream
        // Allows specifying character encoding
        try (InputStreamReader isr = new InputStreamReader(
                new FileInputStream(filename), "UTF-8")) {
            System.out.println("Encoding: " + isr.getEncoding());
        }
        
        // Cleanup
        new File(filename).delete();
        System.out.println();
    }

    static void bufferedStreamsDemo() throws IOException {
        System.out.println("--- Buffered Streams (Performance) ---");
        
        String filename = "test_buffered.txt";
        
        // BufferedWriter - wraps Writer
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename))) {
            bw.write("Line 1");
            bw.newLine();  // Platform-independent line separator
            bw.write("Line 2");
            bw.newLine();
            bw.write("Line 3");
            System.out.println("Written with BufferedWriter");
        }
        
        // BufferedReader - wraps Reader
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {  // Reads whole line
                System.out.println("Read line: " + line);
            }
        }
        
        // Java 8+: BufferedReader.lines() returns Stream<String>
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            br.lines().forEach(line -> System.out.println("Stream: " + line));
        }
        
        // Performance comparison (conceptual)
        System.out.println("""
        
        Why use Buffered streams?
        - Unbuffered: each read() = system call (slow)
        - Buffered: reads chunk into memory buffer, 
          subsequent reads from buffer (fast)
        - Default buffer size: 8KB
        - Custom: new BufferedReader(reader, 16384); // 16KB
        """);
        
        // Cleanup
        new File(filename).delete();
        System.out.println();
    }

    static void dataStreamsDemo() throws IOException {
        System.out.println("--- Data Streams (Primitive Types) ---");
        
        String filename = "test_data.bin";
        
        // DataOutputStream - write primitives in portable format
        try (DataOutputStream dos = new DataOutputStream(
                new BufferedOutputStream(new FileOutputStream(filename)))) {
            dos.writeInt(42);
            dos.writeDouble(3.14159);
            dos.writeBoolean(true);
            dos.writeUTF("Hello, Data!");  // Modified UTF-8
            System.out.println("Written primitive types");
        }
        
        // DataInputStream - read primitives back
        try (DataInputStream dis = new DataInputStream(
                new BufferedInputStream(new FileInputStream(filename)))) {
            int i = dis.readInt();
            double d = dis.readDouble();
            boolean b = dis.readBoolean();
            String s = dis.readUTF();
            
            System.out.println("Read: int=" + i + ", double=" + d + 
                             ", boolean=" + b + ", string=" + s);
        }
        
        // Must read in same order as written!
        
        // Cleanup
        new File(filename).delete();
    }
}
