package com.example.habittracker;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/habits")
public class HabitController {

    @Autowired
    private HabitRepository habitRepository;
    @Autowired
    private ReminderService reminderService;

    @GetMapping
    public List<Habit> getAllHabits() {
        return habitRepository.findAll();
    }

    @PostMapping
    public Habit createHabit(@RequestBody Habit habit) {
        return habitRepository.save(habit);
    }

    @DeleteMapping("/{id}")
    public void deleteHabit(@PathVariable Long id) {
        habitRepository.deleteById(id);
    }

    @PutMapping("/{id}")
    public Habit updateHabit(@PathVariable Long id, @RequestBody Habit updatedHabit) {
        return habitRepository.findById(id)
                .map(existingHabit -> {
                    existingHabit.setName(updatedHabit.getName());
                    existingHabit.setCategory(updatedHabit.getCategory());
                    existingHabit.setFrequency(updatedHabit.getFrequency());
                    existingHabit.setReminderTime(updatedHabit.getReminderTime());
                    existingHabit.setFocusMinutes(updatedHabit.getFocusMinutes());
                    existingHabit.setCompletedToday(updatedHabit.isCompletedToday());
                    existingHabit.setStreakCount(updatedHabit.getStreakCount());
                    return habitRepository.save(existingHabit);
                })
                .orElseThrow(() -> new RuntimeException("Habit not found with id " + id));
    }
    @GetMapping("/{habitId}/streak")
    public Map<String, Integer> getStreaks(@PathVariable Long habitId){
        return reminderService.calculateStreaks(habitId);
    }
}
