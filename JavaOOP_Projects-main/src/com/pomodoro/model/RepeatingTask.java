//ทับทิม
package com.pomodoro.model;

import java.util.Calendar;
import java.util.Date;

// คลาสงานที่เกิดซ้ำ สืบทอดจาก Task
public class RepeatingTask extends Task {
    // จำนวนวันเว้นระหว่างแต่ละรอบ
    private int intervalDays;
    // วันที่จะเกิดงานครั้งถัดไป
    private Date nextOccurrence;

    // Constructor สำหรับสร้างงานซ้ำ
    public RepeatingTask(String title, Priority priority, Category category, int intervalDays, Date firstOccurrence) {
        super(title, priority, category); // เรียก constructor ของ Task
        this.intervalDays = intervalDays;
        this.nextOccurrence = firstOccurrence;
    }

    // Getter/Setter สำหรับ intervalDays
    public int getIntervalDays() {
        return intervalDays;
    }

    public void setIntervalDays(int intervalDays) {
        this.intervalDays = intervalDays;
    }

    // Getter/Setter สำหรับ nextOccurrence
    public Date getNextOccurrence() {
        return nextOccurrence;
    }

    public void setNextOccurrence(Date nextOccurrence) {
        this.nextOccurrence = nextOccurrence;
    }

    // Logic สำหรับคำนวณวันที่จะเกิดงานครั้งถัดไป
    public void calculateNextOccurrence() {
        if (nextOccurrence != null && intervalDays > 0) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(nextOccurrence);
            cal.add(Calendar.DATE, intervalDays); // เพิ่มจำนวนวันตาม intervalDays
            this.nextOccurrence = cal.getTime();
        }
    }

    // Override เมธอด abstract จาก Task
    @Override
    public String getSummary() {
        return "งานซ้ำ: " + getTitle() + " (ครั้งถัดไป: " + nextOccurrence + ")";
    }

    @Override
    public String getTaskType() {
        return "งานซ้ำ";
    }

    @Override
    public String exportToText() {
        return "[งานซ้ำ]" +
               "\nชื่องาน: " + getTitle() +
               "\nสถานะ: " + getStatus() +
               "\nความสำคัญ: " + getPriority() +
               "\nหมวดหมู่: " + (getCategory() != null ? getCategory() : "-") +
               "\nทำซ้ำทุก: " + intervalDays + " วัน" +
               "\nครั้งถัดไป: " + (nextOccurrence != null ? nextOccurrence : "-") +
               "\nเวลาโฟกัสรวม: " + getTotalFocusMinutes() + " นาที";
    }
}