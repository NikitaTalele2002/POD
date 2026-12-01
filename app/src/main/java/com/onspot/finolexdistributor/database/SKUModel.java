package com.onspot.finolexdistributor.database;

public class SKUModel {
    private String skuName;
    private String skuDesc;
    private int skuPieces;
    private String length;
    private String scannedCode;
    private String uom;
    private String uniqTxnId;
    private String uniqTxn;

    public String getUniqTxnId() {
        return uniqTxnId;
    }

    public void setUniqTxnId(String uniqTxnId) {
        this.uniqTxnId = uniqTxnId;
    }

    public String getUniqTxn() {
        return uniqTxn;
    }

    public void setUniqTxn(String uniqTxn) {
        this.uniqTxn = uniqTxn;
    }

    public String getUom() {
        return uom;
    }

    public void setUom(String uom) {
        this.uom = uom;
    }

    public String getSkuName() {
        return skuName;
    }

    public void setSkuName(String skuName) {
        this.skuName = skuName;
    }

    public String getSkuDesc() {
        return skuDesc;
    }

    public void setSkuDesc(String skuDesc) {
        this.skuDesc = skuDesc;
    }

    public int getSkuPieces() {
        return skuPieces;
    }

    public void setSkuPieces(int skuPieces) {
        this.skuPieces = skuPieces;
    }

    public String getLength() {
        return length;
    }

    public void setLength(String length) {
        this.length = length;
    }

    public String getScannedCode() {
        return scannedCode;
    }

    public void setScannedCode(String scannedCode) {
        this.scannedCode = scannedCode;
    }
}
