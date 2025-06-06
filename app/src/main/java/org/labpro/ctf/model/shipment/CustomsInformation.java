package org.labpro.ctf.model.shipment;

public class CustomsInformation {
    private String taxCode;
    private String taxDocumentPath;

    // Default const untuk deserialisasi
    public CustomsInformation() {
        this.taxCode = "";
        this.taxDocumentPath = "";
    }

    /**
     * @param taxCode Kode pajak (misalnya, “PPN2025-CTF”)
     * @param taxDocumentPath Path ke file PDF dokumen pajak (contoh: "/data/pajak/inv123.pdf")
     */
    public CustomsInformation(String taxCode, String taxDocumentPath) {
        this.taxCode = taxCode;
        this.taxDocumentPath = taxDocumentPath;
    }

    public String getTaxCode() {
        return taxCode;
    }

    public void setTaxCode(String taxCode) {
        this.taxCode = taxCode;
    }

    public String getTaxDocumentPath() {
        return taxDocumentPath;
    }

    public void setTaxDocumentPath(String taxDocumentPath) {
        this.taxDocumentPath = taxDocumentPath;
    }
}
