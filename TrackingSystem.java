import java.util.HashMap;
import java.util.LinkedList;
import java.util.Queue;

/**
 * Mengelola seluruh operasi pelacakan pengiriman.
 *
 * Pemilihan struktur data:
 *
 *  1. HashMap<Integer, Shipment>  — registry pengiriman
 *     HashMap menyimpan pasangan (id -> Shipment). Lookup berdasarkan kunci
 *     (id) bekerja dalam O(1) rata-rata menggunakan hashing, jauh lebih cepat
 *     dibanding iterasi linear O(n) pada array/list. Ini menjawab syarat
 *     "pencarian harus optimal" untuk searchShipment(int id).
 *
 *  2. Queue<Shipment> (implementasi LinkedList)  — antrian proses
 *     Queue bersifat FIFO (First-In, First-Out): paket yang lebih dulu
 *     didaftarkan akan lebih dulu diproses. LinkedList dipilih karena
 *     enqueue (offer) dan dequeue (poll) keduanya O(1); tidak perlu
 *     menggeser elemen seperti pada array.
 *
 *  3. Stack di dalam Shipment  — history & rollback (lihat Shipment.java)
 */
public class TrackingSystem {

    // --- struktur data utama ---
    private final HashMap<Integer, Shipment> registry;       // O(1) search
    private final Queue<Shipment>            processingQueue; // FIFO process
    private       Shipment                   lastModified;    // target rollback() tanpa parameter

    public TrackingSystem() {
        registry        = new HashMap<>();
        processingQueue = new LinkedList<>();
        lastModified    = null;
    }

    // -----------------------------------------------------------------
    // Menambah pengiriman baru
    // -----------------------------------------------------------------

    /**
     * Mendaftarkan paket ke registry (HashMap) dan antrian pemrosesan (Queue).
     * Duplikasi id ditolak.
     */
    public void addShipment(Shipment shipment) {
        if (registry.containsKey(shipment.getId())) {
            System.out.println("[TrackingSystem] ID " + shipment.getId() + " sudah terdaftar.");
            return;
        }
        registry.put(shipment.getId(), shipment);
        processingQueue.offer(shipment);
        System.out.println("[TrackingSystem] Ditambahkan: " + shipment);
    }

    // -----------------------------------------------------------------
    // Method wajib
    // -----------------------------------------------------------------

    /**
     * Memperbarui status paket berdasarkan id.
     * Menyimpan status ke history Stack milik Shipment — O(1).
     */
    public void updateStatus(int id, String status) {
        Shipment shipment = searchShipment(id);
        if (shipment == null) return;

        shipment.updateStatus(status);
        lastModified = shipment;
        System.out.println("[TrackingSystem] Update #" + id + " -> '" + status + "'");
    }

    /**
     * Mengembalikan status aktif ke status sebelumnya (undo satu langkah).
     * Beroperasi pada paket yang terakhir kali diubah (lastModified).
     *
     * Menggunakan Stack.pop() di dalam Shipment — O(1).
     */
    public void rollbackStatus() {
        if (lastModified == null) {
            System.out.println("[TrackingSystem] Belum ada perubahan status untuk di-rollback.");
            return;
        }
        lastModified.rollbackStatus();
    }

    /**
     * Mengambil satu paket dari ujung depan Queue (FIFO) dan memindahkannya
     * ke status IN_PROCESS. Kompleksitas: O(1) — Queue.poll() pada LinkedList.
     *
     * @return Shipment yang sedang diproses, atau null jika antrian kosong.
     */
    public Shipment processShipment() {
        Shipment shipment = processingQueue.poll();
        if (shipment == null) {
            System.out.println("[TrackingSystem] Antrian pemrosesan kosong.");
            return null;
        }
        shipment.updateStatus("IN_PROCESS");
        lastModified = shipment;
        System.out.println("[TrackingSystem] Memproses: " + shipment);
        return shipment;
    }

    /**
     * Mencari paket berdasarkan id menggunakan HashMap.
     * Kompleksitas: O(1) rata-rata — hashing langsung ke bucket.
     *
     * @return Shipment jika ditemukan, null jika tidak ada.
     */
    public Shipment searchShipment(int id) {
        Shipment shipment = registry.get(id);
        if (shipment == null) {
            System.out.println("[TrackingSystem] Paket #" + id + " tidak ditemukan.");
        }
        return shipment;
    }

    // -----------------------------------------------------------------
    // Utilitas tampilan
    // -----------------------------------------------------------------

    /** Menampilkan semua paket beserta status aktifnya. */
    public void printAllShipments() {
        System.out.println("\n=== Semua Pengiriman (" + registry.size() + " paket) ===");
        if (registry.isEmpty()) {
            System.out.println("  (tidak ada data)");
            return;
        }
        registry.values().forEach(s -> System.out.println("  " + s));
    }

    /** Menampilkan jumlah paket yang masih dalam antrian pemrosesan. */
    public void printQueueStatus() {
        System.out.println("[Queue] Paket menunggu diproses: " + processingQueue.size());
    }
}
