package com.asset.controller;

import com.asset.common.Result;
import com.asset.dto.*;
import com.asset.entity.*;
import com.asset.service.AssetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assets")
public class AssetController {

    @Autowired
    private AssetService assetService;

    @PostMapping
    public Result<Asset> createAsset(@RequestBody AssetDTO dto) {
        return Result.success(assetService.createAsset(dto));
    }

    @GetMapping
    public Result<List<Asset>> getAllAssets() {
        return Result.success(assetService.getAllAssets());
    }

    @GetMapping("/{id}")
    public Result<Asset> getAssetById(@PathVariable Long id) {
        return Result.success(assetService.getAssetById(id));
    }

    @PostMapping("/borrow")
    public Result<BorrowRecord> borrowAsset(@RequestBody BorrowRequestDTO dto) {
        try {
            return Result.success(assetService.borrowAsset(dto));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/approve")
    public Result<BorrowRecord> approveBorrow(@RequestBody ApprovalDTO dto) {
        try {
            return Result.success(assetService.approveBorrow(dto));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/return")
    public Result<BorrowRecord> returnAsset(@RequestBody ReturnDTO dto) {
        try {
            return Result.success(assetService.returnAsset(dto));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/repair/{id}/complete")
    public Result<RepairTask> completeRepair(@PathVariable Long id) {
        try {
            return Result.success(assetService.completeRepair(id));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/scrap")
    public Result<Asset> scrapAsset(@PathVariable Long id) {
        try {
            return Result.success(assetService.scrapAsset(id));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/borrow-records")
    public Result<List<BorrowRecord>> getAllBorrowRecords() {
        return Result.success(assetService.getAllBorrowRecords());
    }

    @GetMapping("/repair-tasks")
    public Result<List<RepairTask>> getAllRepairTasks() {
        return Result.success(assetService.getAllRepairTasks());
    }

    @GetMapping("/compensations")
    public Result<List<Compensation>> getAllCompensations() {
        return Result.success(assetService.getAllCompensations());
    }

    @GetMapping("/reminders")
    public Result<List<Reminder>> getAllReminders() {
        return Result.success(assetService.getAllReminders());
    }

    @GetMapping("/statistics")
    public Result<StatisticsDTO> getStatistics() {
        return Result.success(assetService.getStatistics());
    }
}