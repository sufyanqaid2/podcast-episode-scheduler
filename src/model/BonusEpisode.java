package model;

import java.time.LocalDateTime;


public class BonusEpisode extends Episode {

    public BonusEpisode(String id, String title, int durationMinutes) {
        super(id, title, durationMinutes);
    }

    @Override
    public String getTypeLabel() {
        return "Bonus";
    }

    @Override
    public LocalDateTime getScheduledDate() {
        return super.getScheduledDateTime();
    }
}

