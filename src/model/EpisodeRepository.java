package model;


import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EpisodeRepository {

    private final List<Episode> episodes = new ArrayList<>();
    private final File file = new File("episodes.txt");


    // -------------------------------
    // CREATE EPISODE
    // -------------------------------
    public Episode createEpisode(String type, String id,String title, int durationMinutes) {
        Episode ep;

        if (type.equalsIgnoreCase("regular")) {
            ep = new RegularEpisode(id,title, durationMinutes);
        } else if (type.equalsIgnoreCase("bonus")) {
            ep = new BonusEpisode(id,title, durationMinutes);
        } else {
            throw new IllegalArgumentException("Unknown episode type: " + type);
        }

        episodes.add(ep);
        return ep;
    }


    // -------------------------------
    // SCHEDULE EPISODE WITH CONFLICT CHECK
    // -------------------------------
    public void scheduleEpisode(Episode episode, LocalDateTime dateTime)
            throws ScheduleConflictException {

        for (Episode ep : episodes) {
            if (ep == episode) continue;
            if (ep.getScheduledDateTime() != null &&
                    ep.getScheduledDateTime().equals(dateTime)) {

                throw new ScheduleConflictException(
                        "Conflict: another episode is already scheduled at " + dateTime
                );
            }
        }

        episode.schedule(dateTime);
    }


    // -------------------------------
    // SAVE TO FILE
    // Format:
    // type|id|title|duration|min|status|scheduledDateTime
    // Example:
    // Regular|REG-001|My Title|30|SCHEDULED|2025-01-01T10:00
    // -------------------------------
    public void saveToFile() throws EpisodePersistenceException {

        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {

            for (Episode ep : episodes) {
                pw.println(serialize(ep));
            }

        } catch (IOException e) {
            throw new EpisodePersistenceException("Failed to save file", e);
        }
    }


    // -------------------------------
    // LOAD FROM FILE
    // -------------------------------
    public void loadFromFile() throws EpisodePersistenceException {

        episodes.clear();

        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {

            String line;
            while ((line = br.readLine()) != null) {
                Episode ep = deserialize(line);
                episodes.add(ep);
            }

        } catch (IOException e) {
            throw new EpisodePersistenceException("Failed to load file", e);
        }
    }


    // -------------------------------
    // SERIALIZATION
    // -------------------------------
    private String serialize(Episode ep) {
        return String.join("|",
                ep.getTypeLabel(),
                ep.getId(),
                ep.getTitle(),
                String.valueOf(ep.getDurationMinutes()),
                ep.getStatus().name(),
                ep.getScheduledDateTime() == null ? "null" : ep.getScheduledDateTime().toString()
        );
    }


    // -------------------------------
    // DESERIALIZATION
    // -------------------------------
    private Episode deserialize(String line) {

        String[] parts = line.split("\\|");

        String type = parts[0];
        String id = parts[1];
        String title = parts[2];
        int duration = Integer.parseInt(parts[3]);
        EpisodeStatus status = EpisodeStatus.valueOf(parts[4]);
        String dateStr = parts[5];

        Episode ep;

        if (type.equalsIgnoreCase("Regular")) {
            ep = new RegularEpisode(id, title, duration);
        } else {
            ep = new BonusEpisode(id, title, duration);
        }

        ep.setStatus(status);

        if (!dateStr.equals("null")) {
            ep.setScheduledDateTime(LocalDateTime.parse(dateStr));
        }

        return ep;
    }


    public List<Episode> getAllEpisodes() {
        return episodes;
    }
}

