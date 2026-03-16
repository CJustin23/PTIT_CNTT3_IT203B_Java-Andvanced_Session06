package BTVN;


import java.util.concurrent.TimeUnit;

class TicketPool {
    private String roomName;
    private int tickets;

    public TicketPool(String roomName, int initialTickets) {
        this.roomName = roomName;
        this.tickets = initialTickets;
    }

    public String getRoomName() { return roomName; }
    public synchronized int getTickets() { return tickets; }

    public synchronized void addTickets(int amount) {
        this.tickets += amount;
        System.out.println("\n[HỆ THỐNG] Đã nhập thêm " + amount + " vé cho " + roomName);
        notifyAll();
    }

    public void takeTicket() {
        this.tickets--;
    }
}

class BookingCounter implements Runnable {
    private String counterName;
    private TicketPool poolA;
    private TicketPool poolB;

    public BookingCounter(String name, TicketPool p1, TicketPool p2) {
        this.counterName = name;
        this.poolA = p1;
        this.poolB = p2;
    }

    @Override
    public void run() {
        for (int i = 0; i < 3; i++) {
            sellCombo();
        }
    }

    private void sellCombo() {
        TicketPool firstLock = (poolA.getRoomName().compareTo(poolB.getRoomName()) < 0) ? poolA : poolB;
        TicketPool secondLock = (firstLock == poolA) ? poolB : poolA;

        synchronized (firstLock) {
            synchronized (secondLock) {
                try {
                    while (poolA.getTickets() <= 0 || poolB.getTickets() <= 0) {
                        String missingRoom = (poolA.getTickets() <= 0) ? poolA.getRoomName() : poolB.getRoomName();
                        System.out.println("   [!] " + counterName + ": " + missingRoom + " hết vé. Đang chờ nhập hàng...");

                        secondLock.wait(1000);

                        if (poolA.getTickets() <= 0 || poolB.getTickets() <= 0) return;
                    }

                    poolA.takeTicket();
                    poolB.takeTicket();
                    System.out.println(">>> " + counterName + " bán COMBO thành công! (Còn A:"
                            + poolA.getTickets() + ", B:" + poolB.getTickets() + ")");

                    Thread.sleep(500);

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }
}

public class Bai1_2 {
    public static void main(String[] args) throws InterruptedException {
        TicketPool roomA = new TicketPool("Phòng A", 1);
        TicketPool roomB = new TicketPool("Phòng B", 5);

        System.out.println("=== KHỞI CHẠY HỆ THỐNG BÁN COMBO TỐI ƯU ===");

        Thread q1 = new Thread(new BookingCounter("Quầy 1", roomA, roomB));
        Thread q2 = new Thread(new BookingCounter("Quầy 2", roomB, roomA));

        q1.start();
        q2.start();

        Thread.sleep(2000);

        roomA.addTickets(5);

        q1.join();
        q2.join();
        System.out.println("\n=== TẤT CẢ GIAO DỊCH KẾT THÚC BÌNH THƯỜNG ===");
    }
}