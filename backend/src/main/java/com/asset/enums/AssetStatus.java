package com.asset.enums;

public enum AssetStatus {
    IDLE("空闲"),
    APPROVING("审批中"),
    BORROWED("借出"),
    REPAIRING("维修中"),
    SCRAPPED("报废");

    private String description;

    AssetStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}