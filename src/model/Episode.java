package model;

import java.time.LocalDateTime;

public abstract class Episode implements Publishable {

    // ----------------------
    // Fields
    // ----------------------
    private String id;
    private String title;
    private int durationMinutes;
    private EpisodeStatus status;
    private LocalDateTime scheduledDateTime;

    // ----------------------
    // Constructor
    // ----------------------
    public Episode(String id, String title, int durationMinutes) {
        this.id = id;
        this.title = title;
        this.durationMinutes = durationMinutes;
        this.status = EpisodeStatus.DRAFT; // default
        this.scheduledDateTime = null;     // not scheduled yet
    }

    // ----------------------
    // Getters
    // ----------------------
    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public EpisodeStatus getStatus() {
        return status;
    }

    public LocalDateTime getScheduledDateTime() {
        return scheduledDateTime;
    }

    // ----------------------
    // Protected setters
    // ----------------------
    protected void setTitle(String title) {
        this.title = title;
    }

    protected void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    protected void setStatus(EpisodeStatus status) {
        this.status = status;
    }

    protected void setScheduledDateTime(LocalDateTime dateTime) {
        this.scheduledDateTime = dateTime;
    }

    // ----------------------
    // Publishable interface methods
    // ----------------------

    @Override
    public void schedule(LocalDateTime dateTime) {
        this.scheduledDateTime = dateTime;
        this.status = EpisodeStatus.SCHEDULED;
    }

    @Override
    public void publish() {
        this.status = EpisodeStatus.PUBLISHED;
        this.scheduledDateTime = null; // clear scheduling
    }

    @Override
    public boolean canPublish(LocalDateTime dateTime) {
        // Default rule: Can be published at or after the scheduled date
        if (scheduledDateTime == null) {
            return false; // not scheduled
        }
        return !dateTime.isBefore(scheduledDateTime);
    }

    // ----------------------
    // Abstract method
    // ----------------------
    public abstract String getTypeLabel();

    @Override
    public String toString() {
        String scheduled = (scheduledDateTime == null)
                ? "Not scheduled"
                : scheduledDateTime.toString();

        return String.format(
                "[%s] %s (%d min) - %s | %s",
                getTypeLabel(),
                title,
                durationMinutes,
                status,
                scheduled
        );
    }

}
