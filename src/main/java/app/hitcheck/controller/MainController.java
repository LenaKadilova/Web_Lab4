package app.hitcheck.controller;

import app.hitcheck.model.AreaChecker;
import app.hitcheck.model.Result;
import app.hitcheck.model.Validator;
import app.hitcheck.service.ResultStorage;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.WebUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Controller
public class MainController {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
    private static final String LAST_R_ATTR = "lastR";
    private static final String RESULTS_ATTR = "results";
    private static final String EPOCH_ATTR = "resultsEpoch";

    private final ResultStorage storage;

    public MainController(ResultStorage storage) {
        this.storage = storage;
    }

    @GetMapping("/main")
    public String page(Model model, HttpSession session) {
        model.addAttribute("yValues", Validator.Y_VALUES);
        model.addAttribute("results", sessionResults(session));
        model.addAttribute("lastR", session.getAttribute(LAST_R_ATTR));
        return "main";
    }

    @PostMapping("/main")
    public String check(@RequestParam(name = "x", required = false) String[] x,
                        @RequestParam(name = "y", required = false) String[] y,
                        @RequestParam(name = "r", required = false) String[] r,
                        @RequestParam(name = "source", required = false) String source,
                        HttpSession session,
                        RedirectAttributes redirect) {
        long start = System.nanoTime();

        Validator.Point point;
        try {
            point = Validator.validate(x, y, r, source);
        } catch (Validator.ValidationException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            if (!"canvas".equals(source)) {
                redirect.addFlashAttribute("formX", first(x));
                redirect.addFlashAttribute("formY", first(y));
            }
            return "redirect:/main";
        }

        boolean hit = AreaChecker.isHit(point.x(), point.y(), point.r());
        String now = LocalDateTime.now().format(TIME_FORMAT);
        long execNanos = System.nanoTime() - start;

        Result result = new Result(
                point.x().toPlainString(),
                Validator.format(point.y()),
                Validator.format(point.r()),
                hit, point.fromCanvas(), now, execNanos);
        storage.add(result);
        sessionResults(session).add(0, result);

        session.setAttribute(LAST_R_ATTR, result.getR());
        if (!point.fromCanvas()) {
            redirect.addFlashAttribute("formX", result.getX());
            redirect.addFlashAttribute("formY", result.getY());
        }
        return "redirect:/main";
    }

    @SuppressWarnings("unchecked")
    private List<Result> sessionResults(HttpSession session) {
        synchronized (WebUtils.getSessionMutex(session)) {
            List<Result> results = (List<Result>) session.getAttribute(RESULTS_ATTR);
            Long epoch = (Long) session.getAttribute(EPOCH_ATTR);
            if (results == null || epoch == null || epoch != storage.getEpoch()) {
                results = new CopyOnWriteArrayList<>();
                session.setAttribute(RESULTS_ATTR, results);
                session.setAttribute(EPOCH_ATTR, storage.getEpoch());
            }
            return results;
        }
    }

    private static String first(String[] values) {
        return values == null || values.length == 0 ? null : values[0];
    }
}