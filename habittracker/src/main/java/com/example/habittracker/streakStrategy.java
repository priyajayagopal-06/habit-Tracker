package com.example.habittracker;

import java.util.List;
import java.util.Map;

public interface streakStrategy {
    Map<String, Integer> calculate(List<HabitLog> Logs);
}
