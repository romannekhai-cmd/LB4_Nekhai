package tcpWork;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClientHandler extends Thread {
    private ObjectInputStream is = null;
    private ObjectOutputStream os = null;
    private boolean work = true;
    private MetroCardBank bnk = null;
    private Socket s = null;

    public ClientHandler(MetroCardBank bnk, Socket s) {
        this.bnk = bnk;
        this.s = s;
        this.work = true;
        try {
            // НЮАНС 1: Порядок створення потоків є критичним!
            // Спочатку створюємо вихідний потік (OutputStream)
            this.os = new ObjectOutputStream(s.getOutputStream());
            // І тільки ПОТІМ вхідний потік (InputStream)
            this.is = new ObjectInputStream(s.getInputStream());
        } catch (IOException e) {
            System.out.println("Error: " + e);
        }
    }

    @Override
    public void run() {
        // НЮАНС 2: Синхронізація (Thread Safety)
        synchronized (bnk) {
            System.out.println("Client Handler Started for: " + s);
            while (work) {
                Object obj;
                try {
                    obj = is.readObject(); // Читаємо об'єкт з мережі
                    processOperation(obj); // Визначаємо, що з ним робити
                } catch (IOException | ClassNotFoundException e) {
                    System.out.println("Error: " + e);
                    work = false; // Якщо помилка - припиняємо роботу з клієнтом
                }
            }
            try {
                System.out.println("Client Handler Stopped for: " + s);
                s.close(); // Закриваємо з'єднання
            } catch (IOException ex) {
                System.out.println("Error: " + ex);
            }
        }
    }

    // НЮАНС 3: Розпізнавання типів (instanceof)
    private void processOperation(Object obj) throws IOException, ClassNotFoundException {
        if (obj instanceof StopOperation) {
            finish();
        } else if (obj instanceof AddMetroCardOperation) {
            addCard(obj);
        } else if (obj instanceof AddMoneyOperation) {
            addMoney(obj);
        } else if (obj instanceof PayMoneyOperation) {
            payMoney(obj);
        } else if (obj instanceof RemoveCardOperation) {
            removeCard(obj);
        } else if (obj instanceof ShowBalanceOperation) {
            showBalance(obj);
        } else {
            error();
        }
    }

    // --- Блок методів виконання операцій ---

    private void finish() throws IOException {
        work = false;
        os.writeObject("Finish Work " + s);
        os.flush(); // НЮАНС 4: Примусова відправка буфера
    }

    private void addCard(Object obj) throws IOException, ClassNotFoundException {
        bnk.addCard(((AddMetroCardOperation) obj).getCrd());
        os.writeObject("Card Added");
        os.flush();
    }

    private void addMoney(Object obj) throws IOException, ClassNotFoundException {
        AddMoneyOperation op = (AddMoneyOperation) obj;
        boolean res = bnk.addMoney(op.getSerNum(), op.getMoney());
        if (res) {
            os.writeObject("Balance Added");
        } else {
            os.writeObject("Cannot Add Balance");
        }
        os.flush();
    }

    private void payMoney(Object obj) throws IOException, ClassNotFoundException {
        PayMoneyOperation op = (PayMoneyOperation) obj;
        boolean res = bnk.getMoney(op.getSerNum(), op.getMoney());
        if (res) {
            os.writeObject("Money Payed");
        } else {
            os.writeObject("Cannot Pay Money (Insufficient funds or wrong card)");
        }
        os.flush();
    }

    private void removeCard(Object obj) throws IOException, ClassNotFoundException {
        RemoveCardOperation op = (RemoveCardOperation) obj;
        boolean res = bnk.removeCard(op.getSerNum());
        if (res) {
            os.writeObject("Metro Card Successfully Removed: " + op.getSerNum());
        } else {
            os.writeObject("Cannot Remove Card " + op.getSerNum());
        }
        os.flush();
    }

    private void showBalance(Object obj) throws IOException, ClassNotFoundException {
        ShowBalanceOperation op = (ShowBalanceOperation) obj;
        int ind = bnk.findMetroCard(op.getSerNum());
        if (ind >= 0) {
            os.writeObject("Card: " + op.getSerNum() + " balance: " + bnk.getStore().get(ind).getBalance());
        } else {
            os.writeObject("Cannot Show Balance for Card: " + op.getSerNum());
        }
        os.flush();
    }

    private void error() throws IOException {
        os.writeObject("Bad Operation");
        os.flush();
    }
}