/**
 * Demonstrasi end-to-end sistem TrackingSystem.
 *
 * Skenario yang diuji:
 *   1. Penambahan beberapa paket
 *   2. updateStatus() — status tersimpan di Stack history
 *   3. rollbackStatus() — kembali ke status sebelumnya via Stack.pop()
 *   4. processShipment() — ambil paket paling awal dari Queue (FIFO)
 *   5. searchShipment() — pencarian O(1) via HashMap
 */
public class Main {

    public static void main(String[] args) {

        TrackingSystem system = new TrackingSystem();

        // -------------------------------------------------------
        // 1. Tambah paket ke sistem
        // -------------------------------------------------------
        System.out.println("========== [1] PENAMBAHAN PAKET ==========");
        system.addShipment(new Shipment(101, "Jakarta"));
        system.addShipment(new Shipment(102, "Surabaya"));
        system.addShipment(new Shipment(103, "Bandung"));
        system.printAllShipments();
        system.printQueueStatus();

        // -------------------------------------------------------
        // 2. Update status — Stack menyimpan history
        // -------------------------------------------------------
        System.out.println("\n========== [2] UPDATE STATUS ==========");
        system.updateStatus(101, "PICKED_UP");
        system.updateStatus(101, "IN_TRANSIT");
        system.updateStatus(102, "PICKED_UP");

        Shipment s101 = system.searchShipment(101);
        if (s101 != null) s101.printHistory();

        // -------------------------------------------------------
        // 3. Rollback — Stack.pop() mengembalikan status terakhir
        // -------------------------------------------------------
        System.out.println("\n========== [3] ROLLBACK STATUS ==========");
        // rollbackStatus() tanpa parameter → paket yang terakhir diubah (102)
        system.rollbackStatus();

        Shipment s102 = system.searchShipment(102);
        if (s102 != null) s102.printHistory();

        // rollback langsung pada instance Shipment
        System.out.println("-- Rollback manual pada Shipment #101 --");
        if (s101 != null) {
            s101.rollbackStatus();   // IN_TRANSIT -> PICKED_UP
            s101.printHistory();
        }

        // -------------------------------------------------------
        // 4. Process shipment — Queue FIFO: 101 masuk duluan, keluar duluan
        // -------------------------------------------------------
        System.out.println("\n========== [4] PROCESS SHIPMENT (FIFO) ==========");
        system.printQueueStatus();
        system.processShipment(); // harus proses #101 terlebih dahulu
        system.processShipment(); // lalu #102
        system.printQueueStatus();

        // -------------------------------------------------------
        // 5. Search — HashMap O(1)
        // -------------------------------------------------------
        System.out.println("\n========== [5] SEARCH SHIPMENT ==========");
        Shipment found = system.searchShipment(103);
        if (found != null) System.out.println("Ditemukan: " + found);

        system.searchShipment(999); // id tidak ada → pesan not found

        // -------------------------------------------------------
        // 6. Ringkasan akhir
        // -------------------------------------------------------
        System.out.println("\n========== [6] STATUS AKHIR SEMUA PAKET ==========");
        system.printAllShipments();
    }
}
