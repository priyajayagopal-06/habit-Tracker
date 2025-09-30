package com.example.habittracker;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("api/habitlogs")
public class HabitLogController {
    @Autowired
    private ReminderService reminderService;

    @GetMapping("/{habitId}/history")
    public List<HabitLog> getHabitHistory(@PathVariable Long habitId){
        return reminderService.getHabitHistory(habitId);
    }
}
