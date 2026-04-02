package backend.academy.linktracker.bot.controllers;

import backend.academy.linktracker.bot.DTO.LinkUpdateDTO;
import backend.academy.linktracker.bot.services.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static net.logstash.logback.argument.StructuredArguments.kv;

@Slf4j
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
