package com.asset.scheduler;

import com.asset.entity.BorrowRecord;
import com.asset.entity.Reminder;
import com.asset.enums.ApprovalStatus;
import com.asset.storage.InMemoryStorage;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class OverdueScheduler {

    @Scheduled(fixedRate = 60000)
    public void checkOverdue() {
        LocalDateTime now = LocalDateTime.now();

        for (BorrowRecord record : InMemoryStorage.BORROW_RECORDS.values()) {
            if (record.getApprovalStatus() == ApprovalStatus.APPROVED
                    && record.getActualReturnTime() == null
                    && record.getExpectedReturnTime() != null
                    && now.isAfter(record.getExpectedReturnTime())
                    && !record.getIsOverdue()) {

                record.setIsOverdue(true);

                Reminder reminder = new Reminder();
                reminder.setId(InMemoryStorage.REMINDER_ID_GENERATOR.getAndIncrement());
                reminder.setBorrowRecordId(record.getId());
                reminder.setAssetId(record.getAssetId());
                reminder.setAssetName(record.getAssetName());
                reminder.setEmployeeId(record.getEmployeeId());
                reminder.setEmployeeName(record.getEmployeeName());
                reminder.setMessage("您借用的资产【" + record.getAssetName() + "】已逾期，请尽快归还！");
                reminder.setRemindTime(now);
                InMemoryStorage.REMINDERS.put(reminder.getId(), reminder);
            }
        }
    }
}