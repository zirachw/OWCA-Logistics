package org.labpro.ctf.model;

public abstract class Shipment {
    public enum ShipmentStatus { // Sementara di dalam class dulu, kalalu ada kebutuhan sama file lain kita pisah ke file baru
        MENUNGGU_KONFIRMASI,
        DIPROSES,
        MENUNGGU_KURIR,
        DIKIRIM,
        TIBA_DI_TUJUAN,
        GAGAL
    }
    private String id;
    private String noResi;
    private String tujuan;
    private ShipmentStatus status;
    private String tanggalDibuat; // Plaaceholder
    private String tanggalDiperbarui; // Plaaceholder
    private String namaPengirim;
    private String noTelpPengirim;
    private String namaPenerima;
    private String noTelpPenerima;
    // List<Parsel> daftarParsel; // Nanti 
};