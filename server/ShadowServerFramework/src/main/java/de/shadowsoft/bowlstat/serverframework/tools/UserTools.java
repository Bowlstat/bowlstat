package de.shadowsoft.bowlstat.serverframework.tools;


import company.fss.utils.crypto.password.PasswordGenerator;
import company.fss.utils.crypto.password.PasswordIterator;
import company.fss.utils.crypto.password.impl.PasswordAlgorithmIterator;
import company.fss.utils.crypto.password.impl.PasswordGeneratorAlpha;
import de.shadowsoft.bowlstat.serverframework.config.ConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

public class UserTools {
    private static final Logger LOGGER = LoggerFactory.getLogger(UserTools.class);

    public static String hashPassword(final String login, final String plainPassword) {
        Path p = FileSystems.getDefault().getPath("", ConfigService.getInstance().getBasePath() + ConfigService.getInstance().getAppSaltFile());
        try {
            byte[] fileData = Files.readAllBytes(p);
            String salt = new String(Base64.getEncoder().encode(fileData));
            PasswordGenerator generator = new PasswordGeneratorAlpha(salt, login);
            PasswordIterator iterator = new PasswordAlgorithmIterator(16, generator);
            return iterator.getPasswordHash(plainPassword);
        } catch (Exception e) {
            LOGGER.error("Unable to hash password for user", e);
        }
        return "";
    }
}
    
    