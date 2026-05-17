package tcpWork;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class MetroServer extends Thread {
    MetroCardBank bnk = null;
    private ServerSocket servSock = null;
    private int serverPort = -1;

    public MetroServer(int port) {
        this.bnk = new MetroCardBank();
        this.serverPort = port;
    }

    public MetroCardBank getBnk() {
        return bnk;
    }

    @Override
    public void run() {
        try {
            // Створюємо серверний сокет, який прослуховує заданий порт
            this.servSock = new ServerSocket(serverPort);
            System.out.println("Metro Server started on port: " + serverPort);

            // Безкінечний цикл очікування клієнтів
            while (true) {
                System.out.println("New Client Waiting...");
                // Метод accept() блокує виконання, поки хтось не підключиться
                Socket sock = servSock.accept();
                System.out.println("New client connected: " + sock);

                // Створюємо обробник для цього конкретного клієнта і запускаємо його в новому потоці
                ClientHandler ch = new ClientHandler(this.getBnk(), sock);
                ch.start();
            }
        } catch (IOException e) {
            System.out.println("Error: " + e);
        } finally {
            try {
                if (servSock != null) {
                    servSock.close();
                }
                System.out.println("Metro Server stopped");
            } catch (IOException ex) {
                System.out.println("Error closing socket: " + ex);
            }
        }
    }

    public static void main(String[] args) {
        // Створюємо об'єкт сервера на порту 7891
        MetroServer srv = new MetroServer(7891);
        // Запускаємо його в окремому потоці (викличеться метод run)
        srv.start();
    }
}