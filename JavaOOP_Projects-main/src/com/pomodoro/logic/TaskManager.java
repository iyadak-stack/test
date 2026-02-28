package com.pomodoro.logic;

import com.pomodoro.model.Task;
import com.pomodoro.model.Category;
import java.util.Comparator;
import java.util.List;

public class TaskManager {
    private List<Task> tasks;
    private List<Category> categories;
    private DatabaseManager db; // ทับทิมเพิ่ม DatabaseManager

    public TaskManager() {
        // ทับทิมเพิ่มการเชื่อม DB และโหลดข้อมูลจาก DB แทนที่จะสร้าง list เปล่า
        this.db = new DatabaseManager();
        this.categories = db.loadAllCategories();

        // ทับทิมถ้ายังไม่มี category ใน DB ให้ใส่ default แล้ว save ลง DB
        if (categories.isEmpty()) {
            Category general = new Category("General", "#000000");
            Category work = new Category("Work", "#0000FF");
            categories.add(general);
            categories.add(work);
            db.saveCategory(general);
            db.saveCategory(work);
        }

        // ทับทิมโหลด task ทั้งหมดจาก DB
        this.tasks = db.loadAllTasks(categories);
    }

    public void addTask(Task t) {
        tasks.add(t);
        db.saveTask(t); // ทับทิมเพิ่ม save ลง DB
    }

    public void removeTask(Task t) {
        tasks.remove(t);
        db.deleteTask(t.getId()); // ทับทิมเพิ่มลบออกจาก DB ด้วย
    }

    // ทับทิมเพิ่ม updateTask สำหรับบันทึกการแก้ไข task ลง DB
    public void updateTask(Task t) {
        db.saveTask(t);
    }

    public List<Task> getAllTasks() {
        return tasks;
    }

    public List<Category> getCategories() {
        return categories;
    }

    public Category getCategoryByName(String name) {
        return categories.stream()
                .filter(c -> c.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public void addCategory(Category c) {
        categories.add(c);
        db.saveCategory(c); // ทับทิมเพิ่ม save category ลง DB ด้วย
    }

    // ทับทิมเพิ่ม logic จริงให้ sortByName
    public void sortByName() {
        tasks.sort(Comparator.comparing(Task::getTitle));
    }

    // ทับทิมเพิ่ม logic จริงให้ sortByPriority
    public void sortByPriority() {
        tasks.sort(Comparator.comparing(t -> t.getPriority().name()));
    }

    // ทับทิมเพิ่ม logic จริงให้ sortByDueDate (task ที่ไม่มีวันจะอยู่ท้ายสุด)
    public void sortByDueDate() {
        tasks.sort(Comparator.comparing(t -> (t.getDueDate() != null ? t.getDueDate().getTime() : Long.MAX_VALUE)));
    }

    public boolean exportAllToFile(String filepath) {
        System.out.println("Exporting to: " + filepath);
        return true;
    }

    // ทับทิมเพิ่ม close สำหรับปิด DB connection ตอนปิดโปรแกรม
    public void close() {
        db.close();
    }
}