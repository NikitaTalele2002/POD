package com.onspot.finolexdistributor.ui.distributor;

public class DistModel {
    private String materialCode;
    private String materialDesc;
    private String skuId;
    private String qty;
    private String unit;
    private String masterCount;

    public String getMaterialCode() {
        return materialCode;
    }

    public void setMaterialCode(String materialCode) {
        this.materialCode = materialCode;
    }

    public String getMaterialDesc() {
        return materialDesc;
    }

    public void setMaterialDesc(String materialDesc) {
        this.materialDesc = materialDesc;
    }

    public String getSkuId() {
        return skuId;
    }

    public void setSkuId(String skuId) {
        this.skuId = skuId;
    }

    public String getQty() {
        return qty;
    }

    public void setQty(String qty) {
        this.qty = qty;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getMasterCount() {
        return masterCount;
    }

    public void setMasterCount(String masterCount) {
        this.masterCount = masterCount;
    }
}
