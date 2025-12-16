package be.kdg.team22.checkersservice.application;

import be.kdg.team22.checkersservice.config.GameInfoProperties;
import be.kdg.team22.checkersservice.domain.register.exceptions.GameNotRegisteredException;
import be.kdg.team22.checkersservice.infrastructure.register.ExternalRegisterRepository;
import be.kdg.team22.checkersservice.infrastructure.register.RegisterAchievementRequest;
import be.kdg.team22.checkersservice.infrastructure.register.RegisterGameRequest;
import be.kdg.team22.checkersservice.infrastructure.register.RegisterSettingDefinition;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GameRegistrationStartup {
    private final ExternalRegisterRepository externalRegisterRepository;
    private final GameInfoProperties gameInfo;

    public GameRegistrationStartup(final ExternalRegisterRepository externalRegisterRepository,
                                   final GameInfoProperties gameInfoProperties) {
        this.externalRegisterRepository = externalRegisterRepository;
        this.gameInfo = gameInfoProperties;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void registerGameOnStartup() {
        try {
            Thread.sleep(3000);
        } catch (InterruptedException ignored) {
        }

        List<RegisterAchievementRequest> achievementRequests =
                gameInfo.achievements().stream()
                        .map(a -> new RegisterAchievementRequest(a.key(), a.name(), a.description(), a.levels()))
                        .toList();

        RegisterGameRequest.GameSettingsDefinition settingsDefinition = null;
        if (gameInfo.settingsDefinition() != null && gameInfo.settingsDefinition().settings() != null) {
            List<RegisterSettingDefinition> defs = gameInfo.settingsDefinition().settings().stream()
                    .map(setting -> new RegisterSettingDefinition(
                            setting.name(),
                            setting.type(),
                            setting.required(),
                            setting.min(),
                            setting.max(),
                            setting.allowedValues(),
                            setting.defaultValue()
                    ))
                    .toList();

            settingsDefinition = new RegisterGameRequest.GameSettingsDefinition(defs);
        }

        RegisterGameRequest request = new RegisterGameRequest(
                gameInfo.name(),
                gameInfo.backendUrl(),
                gameInfo.frontendUrl(),
                gameInfo.startEndpoint(),
                gameInfo.healthEndpoint(),
                gameInfo.title(),
                gameInfo.description(),
                gameInfo.image(),
                gameInfo.price(),
                gameInfo.category(),
                settingsDefinition,
                achievementRequests
        );

        boolean created = externalRegisterRepository.registerGame(request);
        if (!created) throw new GameNotRegisteredException();
    }
}