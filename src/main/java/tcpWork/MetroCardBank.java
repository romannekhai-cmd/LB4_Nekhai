package tcpWork;

import java.util.ArrayList;

public class MetroCardBank {
    // Структура даних для зберігання інформації [cite: 92]
    private ArrayList<MetroCard> store;

    // Конструктор за замовчуванням, який створює порожнє сховище [cite: 93]
    public MetroCardBank() {
        this.store = new ArrayList<>();
    }

    // Гетер та сетер для масиву карток [cite: 93]
    public ArrayList<MetroCard> getStore() {
        return store;
    }

    public void setStore(ArrayList<MetroCard> store) {
        this.store = store;
    }

    // Пошук пластикової картки у сховищі за її серійним номером [cite: 95]
    public int findMetroCard(String serNum) {
        for (int i = 0; i < store.size(); i++) {
            if (store.get(i).getSerNum().equals(serNum)) {
                return i; // повертає індекс у масиві-списку [cite: 95]
            }
        }
        return -1; // якщо картки немає [cite: 95]
    }

    // Повертає кількість зареєстрованих пластикових карток [cite: 96]
    public int numCards() {
        return store.size();
    }

    // Додає пластикову картку у сховище [cite: 97]
    public void addCard(MetroCard newCard) {
        store.add(newCard);
    }

    // Видаляє картку із заданим серійним номером зі сховища [cite: 98]
    public boolean removeCard(String serNum) {
        int index = findMetroCard(serNum);
        if (index != -1) {
            store.remove(index);
            return true; // картка була видалена [cite: 99]
        }
        return false; // у протилежному випадку [cite: 99]
    }

    // Поповнення рахунку [cite: 101]
    public boolean addMoney(String serNum, double money) {
        int index = findMetroCard(serNum);
        if (index != -1) {
            MetroCard card = store.get(index);
            card.setBalance(card.getBalance() + money);
            return true; // поповнення було успішним [cite: 102]
        }
        return false;
    }

    // Оплата поїздки (зняття коштів) [cite: 103]
    public boolean getMoney(String serNum, double money) {
        int index = findMetroCard(serNum);
        if (index != -1) {
            MetroCard card = store.get(index);
            if (card.getBalance() >= money) {
                card.setBalance(card.getBalance() - money);
                return true; // оплата була успішна [cite: 104]
            }
        }
        return false;
    }

    // Перетворення списку карток у зручний рядок символів [cite: 105, 107-114]
    @Override
    public String toString() {
        StringBuilder buf = new StringBuilder("List of MetroCards:");
        for (MetroCard c : store) {
            buf.append("\n\n").append(c);
        }
        return buf.toString();
    }
}