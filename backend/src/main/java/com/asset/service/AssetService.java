package com.asset.service;

import com.asset.dto.*;
import com.asset.entity.*;
import com.asset.enums.ApprovalStatus;
import com.asset.enums.AssetStatus;
import com.asset.enums.RepairStatus;
import com.asset.storage.InMemoryStorage;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AssetService {

    public Asset createAsset(AssetDTO dto) {
        Asset asset = new Asset();
        asset.setId(InMemoryStorage.ASSET_ID_GENERATOR.getAndIncrement());
        asset.setName(dto.getName());
        asset.setCategory(dto.getCategory());
        asset.setSpecification(dto.getSpecification());
        asset.setStatus(AssetStatus.IDLE);
        asset.setCreateTime(LocalDateTime.now());
        asset.setUpdateTime(LocalDateTime.now());
        InMemoryStorage.ASSETS.put(asset.getId(), asset);
        return asset;
    }

    public List<Asset> getAllAssets() {
        return InMemoryStorage.getAllAssets();
    }

    public Asset getAssetById(Long id) {
        return InMemoryStorage.ASSETS.get(id);
    }

    public BorrowRecord borrowAsset(BorrowRequestDTO dto) {
        Asset asset = InMemoryStorage.ASSETS.get(dto.getAssetId());
        if (asset == null) {
            throw new RuntimeException("资产不存在");
        }
        if (asset.getStatus() != AssetStatus.IDLE) {
            throw new RuntimeException("资产状态不允许借用，当前状态：" + asset.getStatus().getDescription());
        }

        asset.setStatus(AssetStatus.APPROVING);
        asset.setUpdateTime(LocalDateTime.now());
        InMemoryStorage.ASSETS.put(asset.getId(), asset);

        BorrowRecord record = new BorrowRecord();
        record.setId(InMemoryStorage.BORROW_RECORD_ID_GENERATOR.getAndIncrement());
        record.setAssetId(asset.getId());
        record.setAssetName(asset.getName());
        record.setEmployeeId(dto.getEmployeeId());
        record.setEmployeeName(dto.getEmployeeName());
        record.setExpectedReturnTime(dto.getExpectedReturnTime());
        record.setApprovalStatus(ApprovalStatus.PENDING);
        record.setCreateTime(LocalDateTime.now());
        InMemoryStorage.BORROW_RECORDS.put(record.getId(), record);

        return record;
    }

    public BorrowRecord approveBorrow(ApprovalDTO dto) {
        BorrowRecord record = InMemoryStorage.BORROW_RECORDS.get(dto.getBorrowRecordId());
        if (record == null) {
            throw new RuntimeException("借用记录不存在");
        }
        if (record.getApprovalStatus() != ApprovalStatus.PENDING) {
            throw new RuntimeException("该借用记录已被审批");
        }

        Asset asset = InMemoryStorage.ASSETS.get(record.getAssetId());

        if (dto.getApproved()) {
            record.setApprovalStatus(ApprovalStatus.APPROVED);
            record.setApprovalTime(LocalDateTime.now());
            record.setApprovalRemark(dto.getRemark());
            record.setBorrowTime(LocalDateTime.now());

            if (asset != null) {
                asset.setStatus(AssetStatus.BORROWED);
                asset.setBorrowCount(asset.getBorrowCount() + 1);
                asset.setUpdateTime(LocalDateTime.now());
                InMemoryStorage.ASSETS.put(asset.getId(), asset);
            }
        } else {
            record.setApprovalStatus(ApprovalStatus.REJECTED);
            record.setApprovalTime(LocalDateTime.now());
            record.setApprovalRemark(dto.getRemark());

            if (asset != null) {
                asset.setStatus(AssetStatus.IDLE);
                asset.setUpdateTime(LocalDateTime.now());
                InMemoryStorage.ASSETS.put(asset.getId(), asset);
            }
        }

        InMemoryStorage.BORROW_RECORDS.put(record.getId(), record);
        return record;
    }

    public BorrowRecord returnAsset(ReturnDTO dto) {
        BorrowRecord record = InMemoryStorage.BORROW_RECORDS.get(dto.getBorrowRecordId());
        if (record == null) {
            throw new RuntimeException("借用记录不存在");
        }
        if (record.getApprovalStatus() != ApprovalStatus.APPROVED) {
            throw new RuntimeException("该借用记录未审批通过");
        }
        if (record.getActualReturnTime() != null) {
            throw new RuntimeException("该资产已归还");
        }

        record.setActualReturnTime(LocalDateTime.now());
        record.setReturnRemark(dto.getRemark());
        record.setHasDamage(dto.getHasDamage());

        Asset asset = InMemoryStorage.ASSETS.get(record.getAssetId());

        if (dto.getHasDamage()) {
            if (dto.getCompensationAmount() != null && dto.getCompensationAmount().compareTo(BigDecimal.ZERO) > 0) {
                Compensation compensation = new Compensation();
                compensation.setId(InMemoryStorage.COMPENSATION_ID_GENERATOR.getAndIncrement());
                compensation.setBorrowRecordId(record.getId());
                compensation.setAssetId(record.getAssetId());
                compensation.setAssetName(record.getAssetName());
                compensation.setEmployeeId(record.getEmployeeId());
                compensation.setEmployeeName(record.getEmployeeName());
                compensation.setDamageDescription(dto.getDamageDescription());
                compensation.setAmount(dto.getCompensationAmount());
                compensation.setCreateTime(LocalDateTime.now());
                InMemoryStorage.COMPENSATIONS.put(compensation.getId(), compensation);

                if (asset != null) {
                    asset.setStatus(AssetStatus.IDLE);
                    asset.setUpdateTime(LocalDateTime.now());
                    InMemoryStorage.ASSETS.put(asset.getId(), asset);
                }
            } else {
                RepairTask repairTask = new RepairTask();
                repairTask.setId(InMemoryStorage.REPAIR_TASK_ID_GENERATOR.getAndIncrement());
                repairTask.setAssetId(record.getAssetId());
                repairTask.setAssetName(record.getAssetName());
                repairTask.setDescription(dto.getDamageDescription());
                repairTask.setStatus(RepairStatus.PENDING);
                repairTask.setCreateTime(LocalDateTime.now());
                InMemoryStorage.REPAIR_TASKS.put(repairTask.getId(), repairTask);

                if (asset != null) {
                    asset.setStatus(AssetStatus.REPAIRING);
                    asset.setUpdateTime(LocalDateTime.now());
                    InMemoryStorage.ASSETS.put(asset.getId(), asset);
                }
            }
        } else {
            if (asset != null) {
                asset.setStatus(AssetStatus.IDLE);
                asset.setUpdateTime(LocalDateTime.now());
                InMemoryStorage.ASSETS.put(asset.getId(), asset);
            }
        }

        InMemoryStorage.BORROW_RECORDS.put(record.getId(), record);
        return record;
    }

    public RepairTask completeRepair(Long repairTaskId) {
        RepairTask task = InMemoryStorage.REPAIR_TASKS.get(repairTaskId);
        if (task == null) {
            throw new RuntimeException("维修任务不存在");
        }

        task.setStatus(RepairStatus.COMPLETED);
        task.setCompleteTime(LocalDateTime.now());
        InMemoryStorage.REPAIR_TASKS.put(task.getId(), task);

        Asset asset = InMemoryStorage.ASSETS.get(task.getAssetId());
        if (asset != null) {
            asset.setStatus(AssetStatus.IDLE);
            asset.setUpdateTime(LocalDateTime.now());
            InMemoryStorage.ASSETS.put(asset.getId(), asset);
        }

        return task;
    }

    public Asset scrapAsset(Long assetId) {
        Asset asset = InMemoryStorage.ASSETS.get(assetId);
        if (asset == null) {
            throw new RuntimeException("资产不存在");
        }
        if (asset.getStatus() != AssetStatus.IDLE) {
            throw new RuntimeException("只有空闲状态的资产可以报废，当前状态：" + asset.getStatus().getDescription());
        }

        asset.setStatus(AssetStatus.SCRAPPED);
        asset.setUpdateTime(LocalDateTime.now());
        InMemoryStorage.ASSETS.put(asset.getId(), asset);
        return asset;
    }

    public List<BorrowRecord> getAllBorrowRecords() {
        return InMemoryStorage.getAllBorrowRecords();
    }

    public List<RepairTask> getAllRepairTasks() {
        return InMemoryStorage.getAllRepairTasks();
    }

    public List<Compensation> getAllCompensations() {
        return InMemoryStorage.getAllCompensations();
    }

    public List<Reminder> getAllReminders() {
        return InMemoryStorage.getAllReminders();
    }

    public StatisticsDTO getStatistics() {
        List<Asset> assets = InMemoryStorage.getAllAssets();
        List<BorrowRecord> records = InMemoryStorage.getAllBorrowRecords();

        StatisticsDTO stats = new StatisticsDTO();
        stats.setTotalAssets((long) assets.size());
        stats.setIdleAssets(assets.stream().filter(a -> a.getStatus() == AssetStatus.IDLE).count());
        stats.setBorrowedAssets(assets.stream().filter(a -> a.getStatus() == AssetStatus.BORROWED).count());
        stats.setRepairingAssets(assets.stream().filter(a -> a.getStatus() == AssetStatus.REPAIRING).count());
        stats.setScrappedAssets(assets.stream().filter(a -> a.getStatus() == AssetStatus.SCRAPPED).count());

        int totalBorrowCount = assets.stream().mapToInt(Asset::getBorrowCount).sum();
        stats.setTotalBorrowCount(totalBorrowCount);

        if (assets.size() > 0) {
            stats.setUsageRate(BigDecimal.valueOf(totalBorrowCount).multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(assets.size()), 2, RoundingMode.HALF_UP));
        } else {
            stats.setUsageRate(BigDecimal.ZERO);
        }

        long approvedCount = records.stream().filter(r -> r.getApprovalStatus() == ApprovalStatus.APPROVED).count();
        long overdueCount = records.stream().filter(r -> r.getIsOverdue()).count();
        if (approvedCount > 0) {
            stats.setOverdueRate(BigDecimal.valueOf(overdueCount).multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(approvedCount), 2, RoundingMode.HALF_UP));
        } else {
            stats.setOverdueRate(BigDecimal.ZERO);
        }

        long damageCount = records.stream().filter(r -> r.getHasDamage()).count();
        if (approvedCount > 0) {
            stats.setDamageRate(BigDecimal.valueOf(damageCount).multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(approvedCount), 2, RoundingMode.HALF_UP));
        } else {
            stats.setDamageRate(BigDecimal.ZERO);
        }

        return stats;
    }
}