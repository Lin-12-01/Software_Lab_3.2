package com.example.soft_l32;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Controller
@RequestMapping("/tasks")
public class TaskController {

    private final List<Task> tasks = new ArrayList<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    @GetMapping
    public String getAllTasks(Model model) {
        model.addAttribute("tasks", tasks);
        model.addAttribute("task", new Task());
        return "tasks";
    }

    @PostMapping("/create")
    public String createTask(@ModelAttribute Task task, RedirectAttributes redirectAttributes) {
        try {
            task.setId(idCounter.getAndIncrement());
            tasks.add(task);
            redirectAttributes.addFlashAttribute("successMessage", "Задача успешно создана!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при создании задачи");
        }
        return "redirect:/tasks";
    }

    @PostMapping("/update")
    public String updateTask(@ModelAttribute Task task, RedirectAttributes redirectAttributes) {
        try {
            for (Task t : tasks) {
                if (t.getId().equals(task.getId())) {
                    t.setName(task.getName());
                    t.setDeadlineDate(task.getDeadlineDate());
                    t.setCompleted(task.isCompleted());
                    redirectAttributes.addFlashAttribute("successMessage", "Задача успешно обновлена!");
                    return "redirect:/tasks";
                }
            }
            redirectAttributes.addFlashAttribute("errorMessage", "Задача не найдена!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при обновлении задачи");
        }
        return "redirect:/tasks";
    }

    @GetMapping("/delete/{id}")
    public String deleteTask(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            boolean removed = tasks.removeIf(task -> task.getId().equals(id));
            if (removed) {
                redirectAttributes.addFlashAttribute("successMessage", "Задача успешно удалена!");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Задача не найдена!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при удалении задачи");
        }
        return "redirect:/tasks";
    }

    @GetMapping("/toggle/{id}")
    public String toggleTaskStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            for (Task task : tasks) {
                if (task.getId().equals(id)) {
                    task.setCompleted(!task.isCompleted());
                    redirectAttributes.addFlashAttribute("successMessage",
                            "Статус задачи изменен на " + (task.isCompleted() ? "выполнена" : "в процессе"));
                    return "redirect:/tasks";
                }
            }
            redirectAttributes.addFlashAttribute("errorMessage", "Задача не найдена!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при изменении статуса задачи");
        }
        return "redirect:/tasks";
    }
}