package BTVN;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.lang.management.*;

public class Bai5 {

    static class TicketPool {
        private String roomName;
        private int totalTickets;
        private int soldCount = 0;
        private final long price = 50000;

        public TicketPool(String name, int tickets) {
            this.roomName = name;
            this.totalTickets = tickets;
        }

        public synchronized boolean hasTicket() { return totalTickets > 0; }

        public synchronized void sell() {
            if (totalTickets > 0) {
                totalTickets--;
                soldCount++;
            }
        }

        public synchronized void add(int count) {
            totalTickets += count;
            notifyAll();
        }

        public String getRoomName() { return roomName; }
        public int getSoldCount() { return soldCount; }
        public int getRemaining() { return totalTickets; }
        public long getRevenue() { return soldCount * price; }
    }

    static class BookingCounter implements Runnable {
        private String name;
        private List<TicketPool> pools;
        private AtomicBoolean running;
        private AtomicBoolean paused;

        public BookingCounter(String name, List<TicketPool> pools, AtomicBoolean running, AtomicBoolean paused) {
            this.name = name;
            this.pools = pools;
            this.running = running;
            this.paused = paused;
        }

        @Override
        public void run() {
            Random rand = new Random();
            while (running.get()) {
                try {
                    if (paused.get()) {
                        Thread.sleep(500);
                        continue;
                    }

                    TicketPool p1 = pools.get(rand.nextInt(pools.size()));
                    TicketPool p2 = pools.get(rand.nextInt(pools.size()));

                    TicketPool first = p1.getRoomName().compareTo(p2.getRoomName()) < 0 ? p1 : p2;
                    TicketPool second = (first == p1) ? p2 : p1;

                    synchronized (first) {
                        synchronized (second) {
                            if (first.hasTicket() && (first == second || second.hasTicket())) {
                                first.sell();
                                if (first != second) second.sell();
                                System.out.println(name + " đã bán vé tại " + first.getRoomName()
                                        + (first != second ? " & " + second.getRoomName() : ""));
                            } else {
                                first.wait(100);
                            }
                        }
                    }
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    private static List<TicketPool> pools = new ArrayList<>();
    private static ExecutorService executor;
    private static AtomicBoolean running = new AtomicBoolean(false);
    private static AtomicBoolean paused = new AtomicBoolean(false);

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n--- MENU RẠP CHIẾU PHIM ---");
            System.out.println("1. Bắt đầu mô phỏng\n2. Tạm dừng\n3. Tiếp tục\n4. Thêm vé\n5. Thống kê\n6. Quét Deadlock\n7. Thoát");
            System.out.print("Chọn: ");
            int choice = sc.nextInt();

            switch (choice) {
                case 1:
                    startSimulation(sc);
                    break;
                case 2:
                    paused.set(true);
                    System.out.println("Đã tạm dừng.");
                    break;
                case 3:
                    paused.set(false);
                    System.out.println("Đã tiếp tục.");
                    break;
                case 4:
                    System.out.print("Nhập mã phòng (0, 1...): ");
                    int pIdx = sc.nextInt();
                    System.out.print("Số lượng thêm: ");
                    pools.get(pIdx).add(sc.nextInt());
                    break;
                case 5:
                    showStats();
                    break;
                case 6:
                    detectDeadlock();
                    break;
                case 7:
                    running.set(false);
                    if (executor != null) executor.shutdownNow();
                    System.out.println("Kết thúc.");
                    return;
            }
        }
    }

    private static void startSimulation(Scanner sc) {
        System.out.print("Số phòng: "); int p = sc.nextInt();
        System.out.print("Số vé/phòng: "); int v = sc.nextInt();
        System.out.print("Số quầy: "); int q = sc.nextInt();

        pools.clear();
        for (int i = 0; i < p; i++) pools.add(new TicketPool("Phòng " + (char)('A' + i), v));

        running.set(true);
        paused.set(false);
        executor = Executors.newFixedThreadPool(q);
        for (int i = 1; i <= q; i++) {
            executor.execute(new BookingCounter("Quầy " + i, pools, running, paused));
        }
        System.out.println("Hệ thống bắt đầu chạy...");
    }

    private static void showStats() {
        System.out.println("\n=== THỐNG KÊ HIỆN TẠI ===");
        long totalRev = 0;
        for (TicketPool p : pools) {
            System.out.println(p.getRoomName() + ": Đã bán " + p.getSoldCount() + " - Còn lại: " + p.getRemaining());
            totalRev += p.getRevenue();
        }
        System.out.println("Tổng doanh thu: " + totalRev + " VNĐ");
    }

    private static void detectDeadlock() {
        System.out.println("Đang quét deadlock...");
        ThreadMXBean bean = ManagementFactory.getThreadMXBean();
        long[] threadIds = bean.findDeadlockedThreads();
        if (threadIds != null) {
            System.err.println("NGUY HIỂM: Phát hiện Deadlock tại các Thread ID:");
            for (long id : threadIds) System.err.println("- ID: " + id);
        } else {
            System.out.println("Không phát hiện deadlock.");
        }
    }
}