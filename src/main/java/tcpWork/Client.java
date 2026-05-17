package tcpWork;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;

public class Client {
    private int port = -1;
    private String server = null;
    private Socket socket = null;
    private ObjectInputStream is = null;
    private ObjectOutputStream os = null;

    public Client(String server, int port) {
        this.port = port;
        this.server = server;
        try {
            socket = new Socket();
            // Встановлюємо з'єднання з таймаутом 1000 мс [cite: 387, 398]
            socket.connect(new InetSocketAddress(server, port), 1000);

            // НЮАНС: Як і на сервері, спочатку створюємо Output, потім Input [cite: 449-451]
            os = new ObjectOutputStream(socket.getOutputStream());
            is = new ObjectInputStream(socket.getInputStream());
        } catch (InterruptedIOException e) {
            System.out.println("Error: Timeout connecting to server " + e);
        } catch (IOException e) {
            System.out.println("Error: " + e);
        }
    }

    // Метод для завершення роботи з сервером [cite: 408-418]
    public void finish() {
        try {
            os.writeObject(new StopOperation());
            os.flush(); // Виштовхуємо дані з буфера [cite: 446, 447]
            System.out.println("Server response: " + is.readObject());
        } catch (IOException | ClassNotFoundException ex) {
            System.out.println("Error: " + ex);
        }
    }

    // Метод для відправки будь-якої операції на сервер [cite: 419-429]
    public void applyOperation(CardOperation op) {
        try {
            os.writeObject(op);
            os.flush();
            // Читаємо текстову відповідь від сервера
            System.out.println("Server response: " + is.readObject());
        } catch (IOException | ClassNotFoundException ex) {
            System.out.println("Error: " + ex);
        }
    }

    public static void main(String[] args) {
        // Створюємо клієнта, який підключається до локального сервера [cite: 430, 431]
        Client cl = new Client("localhost", 7891);

        System.out.println("--- Registering new card ---");
        AddMetroCardOperation op = new AddMetroCardOperation();
        op.getCrd().setUsr(new User("Petr", "Petrov", "M", "25.12.1968"));
        op.getCrd().setSerNum("00001");
        op.getCrd().setColledge("KhNU");
        op.getCrd().setBalance(25);
        cl.applyOperation(op); // Відправляємо запит на створення [cite: 432-437]
        cl.finish(); // Закриваємо поточну сесію [cite: 438]

        System.out.println("\n--- Performing transactions ---");
        // Створюємо нову сесію (нове з'єднання) для подальших дій [cite: 440]
        cl = new Client("localhost", 7891);
        cl.applyOperation(new AddMoneyOperation("00001", 100)); // Поповнюємо баланс [cite: 441]
        cl.applyOperation(new ShowBalanceOperation("00001"));   // Перевіряємо баланс [cite: 441]
        cl.applyOperation(new PayMoneyOperation("00001", 40));  // Знімаємо гроші за проїзд
        cl.applyOperation(new ShowBalanceOperation("00001"));   // Знову перевіряємо баланс
        cl.finish(); // Завершуємо роботу
    }
}