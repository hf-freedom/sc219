package com.asset.dto;

import java.math.BigDecimal;

public class StatisticsDTO {
    private Long totalAssets;
    private Long idleAssets;
    private Long borrowedAssets;
    private Long repairingAssets;
    private Long scrappedAssets;
    private Integer totalBorrowCount;
    private BigDecimal usageRate;
    private BigDecimal overdueRate;
    private BigDecimal damageRate;

    public Long getTotalAssets() { return totalAssets; }
    public void setTotalAssets(Long totalAssets) { this.totalAssets = totalAssets; }
    public Long getIdleAssets() { return idleAssets; }
    public void setIdleAssets(Long idleAssets) { this.idleAssets = idleAssets; }
    public Long getBorrowedAssets() { return borrowedAssets; }
    public void setBorrowedAssets(Long borrowedAssets) { this.borrowedAssets = borrowedAssets; }
    public Long getRepairingAssets() { return repairingAssets; }
    public void setRepairingAssets(Long repairingAssets) { this.repairingAssets = repairingAssets; }
    public Long getScrappedAssets() { return scrappedAssets; }
    public void setScrappedAssets(Long scrappedAssets) { this.scrappedAssets = scrappedAssets; }
    public Integer getTotalBorrowCount() { return totalBorrowCount; }
    public void setTotalBorrowCount(Integer totalBorrowCount) { this.totalBorrowCount = totalBorrowCount; }
    public BigDecimal getUsageRate() { return usageRate; }
    public void setUsageRate(BigDecimal usageRate) { this.usageRate = usageRate; }
    public BigDecimal getOverdueRate() { return overdueRate; }
    public void setOverdueRate(BigDecimal overdueRate) { this.overdueRate = overdueRate; }
    public BigDecimal getDamageRate() { return damageRate; }
    public void setDamageRate(BigDecimal damageRate) { this.damageRate = damageRate; }
}