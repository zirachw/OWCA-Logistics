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

    // Inggris ato Indonesia? Gampang sih, nanti tinggal diubah
    private String id;
    private String noResi;
    private String tujuan;
    private ShipmentStatus status;
    private Date tanggalDibuat; // Placeholder
    private Date tanggalDiperbarui; // Placeholder
    private String namaPengirim;
    private String noTelpPengirim;
    private String namaPenerima;
    private String noTelpPenerima;
    
    public Shipment(String id, String noResi, String tujuan, ShipmentStatus status,
                    Date tanggalDibuat, Date tanggalDiperbarui,
                    String namaPengirim, String noTelpPengirim,
                    String namaPenerima, String noTelpPenerima) {
        this.id = id;
        this.noResi = noResi;
        this.tujuan = tujuan;
        this.status = status;
        this.tanggalDibuat = tanggalDibuat;
        this.tanggalDiperbarui = tanggalDiperbarui;
        this.namaPengirim = namaPengirim;
        this.noTelpPengirim = noTelpPengirim;
        this.namaPenerima = namaPenerima;
        this.noTelpPenerima = noTelpPenerima;
    }

    public void setId(String id) {this.id = id;}
    public void setNoResi(String noResi) {this.noResi = noResi;}
    public void setTujuan(String tujuan) {this.tujuan = tujuan;}
    public void setStatus(ShipmentStatus status) {this.status = status;}
    public void setTanggalDibuat(Date tanggalDibuat) {this.tanggalDibuat = tanggalDibuat;}
    public void setTanggalDiperbarui(Date tanggalDiperbarui) {this.tanggalDiperbarui = tanggalDiperbarui;}
    public void setNamaPengirim(String namaPengirim) {this.namaPengirim = namaPengirim;}
    public void setNoTelpPengirim(String noTelpPengirim) {this.noTelpPengirim = noTelpPengirim;}
    public void setNamaPenerima(String namaPenerima) {this.namaPenerima = namaPenerima;}
    public void setNoTelpPenerima(String noTelpPenerima) {this.noTelpPenerima = noTelpPenerima;}
    
    public String getId() {return id;}
    public String getNoResi() {return noResi;}
    public String getTujuan() {return tujuan;}
    public ShipmentStatus getStatus() {return status;}
    public Date getTanggalDibuat() {return tanggalDibuat;}
    public Date getTanggalDiperbarui() {return tanggalDiperbarui;}
    public String getNamaPengirim() {return namaPengirim;}
    public String getNoTelpPengirim() {return noTelpPengirim;}
    public String getNamaPenerima() {return namaPenerima;}
    public String getNoTelpPenerima() {return noTelpPenerima;}

};