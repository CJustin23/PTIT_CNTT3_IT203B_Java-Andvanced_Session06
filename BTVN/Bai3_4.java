package BTVN;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Bai3_4 {

    static class Ticket {
        private String ticketId;
        public Ticket(String ticketId) { this.ticketId = ticketId; }
        public String getTicketId() { return ticketId; }
    }

    static class TicketPool {
        private String roomName;
        private List<Ticket> tickets = new ArrayList<>();
        private int ticketCounter = 1;

        public TicketPool(String roomName, int initialCount) {
            this.roomName = roomName;
            addTickets(initialCount);
        }

        public synchronized void addTickets(int count) {
            for (int i = 0; i < count; i++) {
                String id = roomName.substring(roomName.length() - 1) + "-" + String.format("%03d", ticketCounter++);
                tickets.add(new Ticket(id));
            }
            System.out.println("[HỆ THỐNG] Nhà cung cấp đã thêm " + count + " vé vào " + roomName);
            notifyAll();
        }

        public synchronized Ticket sellTicket() {
            if (tickets.isEmpty()) return null;
            return tickets.remove(0);
        }

        public synchronized boolean hasTickets() {
            return !tickets.isEmpty();
        }

        public synchronized int getRemainingCount() {
            return tickets.size();
        }

        public String getRoomName() { return roomName; }
    }

    static class TicketSupplier implements Runnable {
        private TicketPool roomA;
        private TicketPool roomB;
        private int supplyCount;
        private int interval;
        private int rounds;

        public TicketSupplier(TicketPool a, TicketPool b, int count, int ms, int rounds) {
            this.roomA = a;
            this.roomB = b;
            this.supplyCount = count;
            this.interval = ms;
            this.rounds = rounds;
        }

        @Override
        public void run() {
            try {
                for (int i = 0; i < rounds; i++) {
                    Thread.sleep(interval);
                    roomA.addTickets(supplyCount);
                    roomB.addTickets(supplyCount);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    static class BookingCounter implements Runnable {
        private String counterName;
        private TicketPool roomA;
        private TicketPool roomB;
        private int totalSold = 0;
        private Random random = new Random();

        public BookingCounter(String name, TicketPool a, TicketPool b) {
            this.counterName = name;
            this.roomA = a;
            this.roomB = b;
        }

        @Override
        public void run() {
            for (int i = 0; i < 15; i++) {
                TicketPool target = random.nextBoolean() ? roomA : roomB;
                if (!target.hasTickets()) {
                    target = (target == roomA) ? roomB : roomA;
                }

                Ticket t = target.sellTicket();
                if (t != null) {
                    totalSold++;
                    System.out.println(counterName + " đã bán vé " + t.getTicketId());
                } else {
                    System.out.println(counterName + ": Hết vé toàn hệ thống, đang đợi...");
                }

                try { Thread.sleep(400); } catch (InterruptedException e) {}
            }
        }

        public int getTotalSold() { return totalSold; }
    }

    public static void main(String[] args) throws InterruptedException {
        TicketPool roomA = new TicketPool("Phòng A", 5);
        TicketPool roomB = new TicketPool("Phòng B", 5);

        BookingCounter q1 = new BookingCounter("Quầy 1", roomA, roomB);
        BookingCounter q2 = new BookingCounter("Quầy 2", roomA, roomB);
        TicketSupplier supplier = new TicketSupplier(roomA, roomB, 3, 3000, 2);

        Thread t1 = new Thread(q1);
        Thread t2 = new Thread(q2);
        Thread ts = new Thread(supplier);

        t1.start();
        t2.start();
        ts.start();

        t1.join();
        t2.join();
        ts.join();

        System.out.println("\n--- TỔNG KẾT ---");
        System.out.println("Quầy 1 bán được: " + q1.getTotalSold() + " vé");
        System.out.println("Quầy 2 bán được: " + q2.getTotalSold() + " vé");
        System.out.println("Vé còn lại phòng A: " + roomA.getRemainingCount());
        System.out.println("Vé còn lại phòng B: " + roomB.getRemainingCount());
    }
}