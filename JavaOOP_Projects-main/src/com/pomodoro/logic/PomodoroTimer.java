package com.pomodoro.logic;
import com.pomodoro.model.Task;
import com.pomodoro.model.TaskStatus;
import javax.swing.Timer;
import java.util.function.Consumer;
public class PomodoroTimer {
    private int durationMinutes = 25;
    private int secondsLeft;
    private boolean isRunning = false;
    private boolean isPaused = false;
    private Task activeTask;
    private Timer timer;
    private Consumer<String> onTick;
    private Runnable onFinish;
    private Runnable onStatusChange;
    private int sessionSeconds = 0;
    // คน 3: เก็บเวลาที่เหลือไว้ตอน pause/stop เพื่อ resume ต่อได้
    private int savedSecondsLeft = -1;

    // คน 3: เพิ่ม callback สำหรับ save focus time ลง DB ทุกครั้งที่สะสมครบ 1 นาที
    private Runnable onFocusMinuteAdded;

    public PomodoroTimer(Consumer<String> onTick, Runnable onFinish, Runnable onStatusChange) {
        this.onTick = onTick;
        this.onFinish = onFinish;
        this.onStatusChange = onStatusChange;
        this.secondsLeft = durationMinutes * 60;
        timer = new Timer(1000, e -> tick());
        updateTime();
    }

    // คน 3: setter สำหรับ callback save focus time
    public void setOnFocusMinuteAdded(Runnable onFocusMinuteAdded) {
        this.onFocusMinuteAdded = onFocusMinuteAdded;
    }

    private void tick() {
        if (secondsLeft > 0) {
            secondsLeft--;
            updateTime();
            if (activeTask != null) {
                sessionSeconds++;
                if (sessionSeconds >= 60) {
                    activeTask.addFocusMinutes(1);
                    sessionSeconds = 0;
                    // คน 3: save ลง DB ทุกครั้งที่สะสมครบ 1 นาที
                    if (onFocusMinuteAdded != null) onFocusMinuteAdded.run();
                }
            }
        } else {
            completeSession();
        }
    }

    private void completeSession() {
        stopTimerInternal();
        if (activeTask != null) {
            activeTask.setStatus(TaskStatus.DONE);
        }
        if (onFinish != null) onFinish.run();
        notifyStatusChange();
    }

    private void stopTimerInternal() {
        isRunning = false;
        isPaused = false;
        timer.stop();
    }

    private void updateTime() {
        int m = secondsLeft / 60;
        int s = secondsLeft % 60;
        if (onTick != null) {
            onTick.accept(String.format("%02d:%02d", m, s));
        }
    }

    public void start(Task task) {
        if (task == null) return;
        // คน 3: ถ้า pause อยู่และเป็น task เดิม ให้ resume ต่อจากเวลาที่เหลือ
        if (isPaused && this.activeTask == task) {
            resume();
            return;
        }
        stopTimerInternal();
        sessionSeconds = 0;
        this.activeTask = task;
        this.activeTask.setStatus(TaskStatus.IN_PROGRESS);
        // คน 3: ถ้า task มีเวลาที่เหลือค้างไว้ ให้เริ่มจากตรงนั้น ไม่ reset ใหม่
        if (task.getRemainingSeconds() > 0) {
            secondsLeft = task.getRemainingSeconds();
        } else {
            secondsLeft = durationMinutes * 60;
        }
        updateTime();
        isRunning = true;
        isPaused = false;
        timer.start();
        notifyStatusChange();
    }

    public void pause() {
        if (isRunning) {
            isRunning = false;
            isPaused = true;
            timer.stop();
            // คน 3: save เวลาที่สะสมไว้ตอน pause ด้วย (ส่วนที่ยังไม่ครบ 1 นาที)
            if (onFocusMinuteAdded != null) onFocusMinuteAdded.run();
            notifyStatusChange();
        }
    }

    public void resume() {
        // คน 3: resume ต่อจาก secondsLeft ที่เหลืออยู่ ไม่ reset ใหม่
        if (isPaused && activeTask != null) {
            isRunning = true;
            isPaused = false;
            timer.start();
            notifyStatusChange();
        }
    }

    public void stop() {
        // คน 3: เก็บเวลาที่เหลือไว้ใน task เพื่อให้ resume ต่อได้ครั้งหน้า
        if (activeTask != null) {
            activeTask.setRemainingSeconds(secondsLeft);
            activeTask.setStatus(TaskStatus.TODO);
            if (onFocusMinuteAdded != null) onFocusMinuteAdded.run();
        }
        stopTimerInternal();
        resetTime();
        sessionSeconds = 0;
        activeTask = null;
        notifyStatusChange();
    }

    private void notifyStatusChange() {
        if (onStatusChange != null) onStatusChange.run();
    }

    public void setDuration(int minutes) {
        this.durationMinutes = minutes;
        if (!isRunning && !isPaused) {
            resetTime();
        }
    }

    private void resetTime() {
        this.secondsLeft = durationMinutes * 60;
        updateTime();
    }

    public boolean isRunning() { return isRunning; }
    public boolean isPaused() { return isPaused; }
    public Task getActiveTask() { return activeTask; }
}