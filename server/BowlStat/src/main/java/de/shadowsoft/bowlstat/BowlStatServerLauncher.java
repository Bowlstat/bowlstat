package de.shadowsoft.bowlstat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BowlStatServerLauncher {

    private static final Logger LOGGER = LoggerFactory.getLogger(BowlStatServerLauncher.class);

    public static void main(String[] args) {
        try {
            new BowlStatServer().start();
        } catch (Exception e) {
            LOGGER.error(String.format("Error while running BowlStat server: %s", e.getMessage()));
            LOGGER.debug("", e);
        }
    }
}
