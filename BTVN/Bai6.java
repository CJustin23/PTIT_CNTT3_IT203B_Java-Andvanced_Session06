package BTVN;

import java.util.*;

public class Bai6 {

    static class Ticket {
        private String ticketId;
        private String roomName;
        private boolean isSold;

        public Ticket(String ticketId, String roomName) {
            this.ticketId = ticketId;
            this.roomName = roomName;
            this.isSold = false;
        }

        public String getTicketId() { return ticketId; }
        public String getRoomName() { return roomName; }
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
                tickets.add(new Ticket(id, roomName));
            }
            System.out.println("\n[HỆ THỐNG] " + roomName + " vừa nạp thêm " + count + " vé mới.");
            notifyAll();
        }

        public synchronized Ticket sellTicket() {
            if (tickets.isEmpty()) return null;
            return tickets.remove(0);
        }

        public synchronized int getAvailableCount() {
            return tickets.size();
        }

        public String getRoomName() { return roomName; }
    }

    static class BookingCounter implements Runnable {
        private String counterName;
        private TicketPool roomA;
        private TicketPool roomB;
        private int totalSold = 0;
        private static final Random rand = new Random();

        public BookingCounter(String name, TicketPool a, TicketPool b) {
            this.counterName = name;
            this.roomA = a;
            this.roomB = b;
        }

        @Override
        public void run() {
            while (true) {
                try {
                    int mode = rand.nextInt(3);

                    if (mode == 0) {
                        sellSingle(roomA);
                    } else if (mode == 1) {
                        sellSingle(roomB);
                    } else {
                        sellCombo();
                    }

                    if (roomA.getAvailableCount() == 0 && roomB.getAvailableCount() == 0) {
                        Thread.sleep(2000);
                        if (roomA.getAvailableCount() == 0 && roomB.getAvailableCount() == 0) break;
                    }

                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            System.out.println("===> " + counterName + " ĐÃ DỪNG CÔNG VIỆC.");
        }

        private void sellSingle(TicketPool pool) {
            synchronized (pool) {
                Ticket t = pool.sellTicket();
                if (t != null) {
                    totalSold++;
                    System.out.println(counterName + " bán vé LẺ: " + t.getTicketId());
                }
            }
        }

        private void sellCombo() {
            TicketPool firstLock = (roomA.getRoomName().compareTo(roomB.getRoomName()) < 0) ? roomA : roomB;
            TicketPool secondLock = (firstLock == roomA) ? roomB : roomA;

            synchronized (firstLock) {
                synchronized (secondLock) {
                    if (roomA.getAvailableCount() > 0 && roomB.getAvailableCount() > 0) {
                        Ticket tA = roomA.sellTicket();
                        Ticket tB = roomB.sellTicket();
                        totalSold += 2;
                        System.out.println(counterName + " bán vé COMBO: " + tA.getTicketId() + " & " + tB.getTicketId());
                    }
                }
            }
        }

        public int getTotalSold() { return totalSold; }
    }

    static class TicketSupplier implements Runnable {
        private TicketPool roomA;
        private TicketPool roomB;
        private int supplyCount;
        private int interval;

        public TicketSupplier(TicketPool a, TicketPool b, int count, int ms) {
            this.roomA = a;
            this.roomB = b;
            this.supplyCount = count;
            this.interval = ms;
        }

        @Override
        public void run() {
            try {
                for (int i = 0; i < 2; i++) {
                    Thread.sleep(interval);
                    roomA.addTickets(supplyCount);
                    roomB.addTickets(supplyCount);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        TicketPool roomA = new TicketPool("Room A", 10);
        TicketPool roomB = new TicketPool("Room B", 10);

        BookingCounter q1 = new BookingCounter("Quầy 1", roomA, roomB);
        BookingCounter q2 = new BookingCounter("Quầy 2", roomA, roomB);
        BookingCounter q3 = new BookingCounter("Quầy 3", roomA, roomB);

        TicketSupplier supplier = new TicketSupplier(roomA, roomB, 5, 5000);

        Thread t1 = new Thread(q1);
        Thread t2 = new Thread(q2);
        Thread t3 = new Thread(q3);
        Thread ts = new Thread(supplier);

        t1.start(); t2.start(); t3.start(); ts.start();

        t1.join(); t2.join(); t3.join();

        System.out.println("\n---------- TỔNG KẾT TẠI RẠP ----------");
        System.out.println("Quầy 1 bán được: " + q1.getTotalSold() + " vé");
        System.out.println("Quầy 2 bán được: " + q2.getTotalSold() + " vé");
        System.out.println("Quầy 3 bán được: " + q3.getTotalSold() + " vé");
        System.out.println("Số vé còn lại Room A: " + roomA.getAvailableCount());
        System.out.println("Số vé còn lại Room B: " + roomB.getAvailableCount());
        System.out.println("--------------------------------------");
    }
}