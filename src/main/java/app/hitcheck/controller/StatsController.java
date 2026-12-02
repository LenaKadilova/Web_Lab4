package app.hitcheck.controller;

import app.hitcheck.service.ResultStorage;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class StatsController {

    private final ResultStorage storage;

    public StatsController(ResultStorage storage) {
        this.storage = storage;
    }

    @GetMapping("/")
    public String stats(Model model) {
        model.addAttribute("total", storage.getTotal());
        model.addAttribute("hits", storage.getHits());
        model.addAttribute("misses", storage.getMisses());
        model.addAttribute("lastCleared", storage.getLastCleared());
        return "stats";
    }

    @PostMapping("/clear")
    public String clear() {
        storage.clear();
        return "redirect:/";
    }
}
