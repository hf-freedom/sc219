package com.asset.storage;

import com.asset.entity.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryStorage {
    public static final Map<Long, Asset> ASSETS = new ConcurrentHashMap<>();
    public static final Map<Long, BorrowRecord> BORROW_RECORDS = new ConcurrentHashMap<>();
    public static final Map<Long, Compensation> COMPENSATIONS = new ConcurrentHashMap<>();
    public static final Map<Long, RepairTask> REPAIR_TASKS = new ConcurrentHashMap<>();
    public static final Map<Long, Reminder> REMINDERS = new ConcurrentHashMap<>();

    public static final AtomicLong ASSET_ID_GENERATOR = new AtomicLong(1);
    public static final AtomicLong BORROW_RECORD_ID_GENERATOR = new AtomicLong(1);
    public static final AtomicLong COMPENSATION_ID_GENERATOR = new AtomicLong(1);
    public static final AtomicLong REPAIR_TASK_ID_GENERATOR = new AtomicLong(1);
    public static final AtomicLong REMINDER_ID_GENERATOR = new AtomicLong(1);

    public static List<Asset> getAllAssets() {
        return new ArrayList<>(ASSETS.values());
    }

    public static List<BorrowRecord> getAllBorrowRecords() {
        return new ArrayList<>(BORROW_RECORDS.values());
    }

    public static List<Compensation> getAllCompensations() {
        return new ArrayList<>(COMPENSATIONS.values());
    }

    public static List<RepairTask> getAllRepairTasks() {
        return new ArrayList<>(REPAIR_TASKS.values());
    }

    public static List<Reminder> getAllReminders() {
        return new ArrayList<>(REMINDERS.values());
    }
}