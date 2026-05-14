package com.asset.enums;

public enum RepairStatus {
    PENDING("待维修"),
    REPAIRING("维修中"),
    COMPLETED("已完成");

    private String description;

    RepairStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}