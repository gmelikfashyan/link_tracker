package backend.academy.linktracker.bot.controllers;

import static net.logstash.logback.argument.StructuredArguments.kv;

import backend.academy.linktracker.bot.DTO.LinkUpdateDTO;
import backend.academy.linktracker.bot.services.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@SuppressFBWarnings("SLF4J_PLACE_HOLDER_MISMATCH")
@RestController
@RequestMapping("/updates")
@RequiredArgsConstructor
public class LinkUpdateController {
    private final NotificationService notificationService;

    @PostMapping
    public ResponseEntity<Void> sendUpdatesToUsers(@Valid @RequestBody LinkUpdateDTO linkUpdateDTO) {
        log.info("Sending link update to users", kv("linkUpdateDTO", linkUpdateDTO));
        notificationService.sendNotificationToAllChats(linkUpdateDTO);
        return ResponseEntity.ok().build();
    }
}
