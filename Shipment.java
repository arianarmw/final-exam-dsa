import java.util.Stack;

/**
 * Merepresentasikan satu paket pengiriman beserta riwayat statusnya.
 *
 * Alasan penggunaan Stack untuk statusHistory:
 *   Stack bersifat LIFO (Last-In, First-Out), sehingga status terakhir
 *   yang dimasukkan (push) selalu berada di atas dan dapat diambil kembali
 *   dengan pop() dalam O(1). Ini persis yang dibutuhkan untuk rollback:
 *   cukup pop status terkini, lalu peek() menunjuk status sebelumnya.
 */
public class Shipment {

    private final int    id;
    private final String destination;
    private       String currentStatus;

    // Stack menyimpan SELURUH riwayat; peek() = status aktif
    private final Stack<String> statusHistory;

    public Shipment(int id, String destination) {
        this.id            = id;
        this.destination   = destination;
        this.statusHistory = new Stack<>();
        this.currentStatus = "PENDING";
        statusHistory.push("PENDING");          // status awal masuk history
    }

    // -----------------------------------------------------------------
    // Operasi status
    // -----------------------------------------------------------------

    /**
     * Menyimpan status baru ke history lalu mengubah status aktif.
     * Kompleksitas: O(1) — Stack.push() adalah operasi konstan.
     */
    public void updateStatus(String newStatus) {
        statusHistory.push(newStatus);
        this.currentStatus = newStatus;
    }

    /**
     * Mengembalikan status ke kondisi sebelumnya.
     * Kompleksitas: O(1) — Stack.pop() + peek() masing-masing O(1).
     *
     * @return true jika rollback berhasil; false jika sudah di status awal.
     */
    public boolean rollbackStatus() {
        if (statusHistory.size() <= 1) {
            System.out.println("[Shipment #" + id + "] Tidak ada status sebelumnya untuk di-rollback.");
            return false;
        }
        String removed = statusHistory.pop();
        this.currentStatus = statusHistory.peek();
        System.out.println("[Shipment #" + id + "] Rollback: '" + removed
                + "' -> '" + currentStatus + "'");
        return true;
    }

    // -----------------------------------------------------------------
    // Getters
    // -----------------------------------------------------------------

    public int    getId()            { return id; }
    public String getDestination()   { return destination; }
    public String getCurrentStatus() { return currentStatus; }

    /** Mengembalikan salinan history agar tidak dimodifikasi dari luar. */
    public Stack<String> getStatusHistory() {
        Stack<String> copy = new Stack<>();
        copy.addAll(statusHistory);
        return copy;
    }

    // -----------------------------------------------------------------
    // Display
    // -----------------------------------------------------------------

    public void printHistory() {
        System.out.println("  History Shipment #" + id + " (" + destination + "):");
        Object[] arr = statusHistory.toArray();
        for (int i = arr.length - 1; i >= 0; i--) {
            String marker = (i == arr.length - 1) ? " <-- aktif" : "";
            System.out.println("    [" + i + "] " + arr[i] + marker);
        }
    }

    @Override
    public String toString() {
        return "Shipment { id=" + id
                + ", destination='" + destination + "'"
                + ", status='" + currentStatus + "' }";
    }
}
