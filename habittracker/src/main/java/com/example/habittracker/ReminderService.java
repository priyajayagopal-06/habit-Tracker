package com.example.habittracker;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Comparator;

@Service
public class ReminderService {

    private static final Logger logger = LoggerFactory.getLogger(ReminderService.class);

    @Autowired
    private HabitRepository habitRepository;

    @Autowired
    private HabitLogRepository habitLogRepository;

    @Scheduled(cron = "0 0 18 * * ?")
    public void sendReminder() {
        List<Habit> habits = habitRepository.findAll();

        for (Habit habit : habits) {
            if (!habit.isCompletedToday()) {
                logger.info("🔔 Reminder: You haven't completed your habit '{}' yet. Stay on track!", habit.getName());
            }
        }

        logger.info("✅ Reminder check completed at 6:00 PM");
    }

    @Scheduled(cron = "0 0 0 * * ?")
    public void createDailyHabitLogs() {
        List<Habit> habits = habitRepository.findAll();
        LocalDate today = LocalDate.now();

        for (Habit habit : habits) {
            createLogIfMissing(habit, today);
        }

        logger.info("📅 Daily habit logs created for {}", today);
    }

    private void createLogIfMissing(Habit habit, LocalDate date) {
        boolean alreadyLogged = !habitLogRepository
                .findByHabitIdAndDate(habit.getId(), date)
                .isEmpty();

        if (!alreadyLogged) {
            HabitLog log = new HabitLog();
            log.setHabit(habit);
            log.setDate(date);
            log.setCompleted(false);
            habitLogRepository.save(log);
        }
    }

    public void markHabitAsCompleted(Long habitId) {
        LocalDate today = LocalDate.now();

        HabitLog log = habitLogRepository
                .findByHabitIdAndDate(habitId, today)
                .stream()
                .findFirst()
                .orElse(null);

        if (log != null) {
            log.setCompleted(true);
            habitLogRepository.save(log);
            logger.info("✅ Habit {} marked as completed for {}", habitId, today);
        } else {
            logger.warn("⚠️ No log found for habit {} on {}", habitId, today);
        }
    }

    public List<HabitLog> getHabitHistory(Long habitId) {
        return habitLogRepository.findByHabitId(habitId);
    }
    public Map<String, Integer> calculateStreaks(Long habitId) {
        List<HabitLog> logs = habitLogRepository.findByHabitId(habitId);

        // Sort logs by date ascending
        logs.sort(Comparator.comparing(HabitLog::getDate));

        int currentStreak = 0;
        int longestStreak = 0;
        LocalDate expectedDate = null;

        for (HabitLog log : logs) {
            if (!log.isCompleted()) {
                expectedDate = null; // reset streak
                currentStreak = 0;
                continue;
            }

            if (expectedDate == null || log.getDate().equals(expectedDate)) {
                currentStreak++;
            } else {
                currentStreak = 1;
            }

            longestStreak = Math.max(longestStreak, currentStreak);
            expectedDate = log.getDate().plusDays(1); // set next expected date
        }

        Map<String, Integer> result = new HashMap<>();
        result.put("currentStreak", currentStreak);
        result.put("longestStreak", longestStreak);
        return result;
    }
}
