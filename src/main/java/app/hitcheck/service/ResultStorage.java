package app.hitcheck.service;

import app.hitcheck.model.Result;
import jakarta.servlet.ServletContext;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class ResultStorage {

    public static final String RESULTS_ATTR = "results";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    private final ServletContext servletContext;
    private volatile LocalDateTime lastCleared;
    private volatile long epoch;

    public ResultStorage(ServletContext servletContext) {
        this.servletContext = servletContext;
        servletContext.setAttribute(RESULTS_ATTR, new CopyOnWriteArrayList<Result>());
    }

    @SuppressWarnings("unchecked")
    public List<Result> getResults() {
        return (List<Result>) servletContext.getAttribute(RESULTS_ATTR);
    }

    public void add(Result result) {
        getResults().add(0, result);
    }

    public int getTotal() {
        return getResults().size();
    }

    public long getHits() {
        return getResults().stream().filter(Result::isHit).count();
    }

    public long getMisses() {
        return getTotal() - getHits();
    }

    public synchronized void clear() {
        getResults().clear();
        lastCleared = LocalDateTime.now();
        epoch++;
    }

    public long getEpoch() {
        return epoch;
    }

    public String getLastCleared() {
        LocalDateTime value = lastCleared;
        return value == null ? null : value.format(DATE_FORMAT);
    }
}