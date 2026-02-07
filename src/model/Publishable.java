package model;

import java.time.LocalDateTime;

public interface Publishable {

    // Set a scheduled date for publishing
    void schedule(LocalDateTime dateTime);

    // Publish immediately
    void publish();

    // Check if the object can be published at the given time
    boolean canPublish(LocalDateTime dateTime);

    // Get the scheduled publish date
    LocalDateTime getScheduledDate();
}

