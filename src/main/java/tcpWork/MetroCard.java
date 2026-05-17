package tcpWork;

public class MetroCard implements java.io.Serializable {
    private String serNum;
    private User usr;
    private String colledge;
    private double balance;

    // Конструктор за замовчуванням
    public MetroCard() {
    }

    // Гетери та сетери
    public String getSerNum() { return serNum; }
    public void setSerNum(String serNum) { this.serNum = serNum; }

    public User getUsr() { return usr; }
    public void setUsr(User usr) { this.usr = usr; }

    public String getColledge() { return colledge; }
    public void setColledge(String colledge) { this.colledge = colledge; }

    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }

    // Перевизначений метод для зручного виводу
    @Override
    public String toString() {
        return "№: " + serNum + "\nUser: " + usr + "\nColledge: " + colledge + "\nBalance: " + balance;
    }
}