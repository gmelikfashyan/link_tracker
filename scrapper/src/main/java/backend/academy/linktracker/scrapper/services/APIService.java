package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.scrapper.DTO.GitHubResponse;
import backend.academy.linktracker.scrapper.DTO.LinkUpdateDTO;
import backend.academy.linktracker.scrapper.DTO.StackOverflowResponse;
import backend.academy.linktracker.scrapper.clients.GitHubClient;
import backend.academy.linktracker.scrapper.clients.StackOverflowClient;
import backend.academy.linktracker.scrapper.clients.TelegramBotClient;
import backend.academy.linktracker.scrapper.models.Link;
import backend.academy.linktracker.scrapper.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.repositories.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class APIService {
    private static final String  GITHUB_UPDATE_DESCRIPTION = "GitHub repository has been updated";
    private static final String STACKOVERFLOW_UPDATE_DESCRIPTION = "StackOverflow issue has been updated";

    private final GitHubClient gitHubClient;
    private final StackOverflowClient stackOverflowClient;
    private final TelegramBotClient telegramBotClient;
    private final SubscriptionRepository subscriptionRepository;
    private final LinkRepository linkRepository;

    private final List<LinkUpdateDTO> linkUpdates = new ArrayList<>();

    @Scheduled(fixedRate = 60000)
    public void scheduledUpdatesProcessing() {
        getAllUpdates();
        sendAllUpdates();
    }

    private void getAllUpdates() {
        linkUpdates.clear();
        List<Link> links = List.copyOf(linkRepository.findAll());
        for (Link link : links) {
            log.info("link: {}", link.getUrl());
            getUpdate(link).ifPresent(linkUpdates::add);
        }
        log.info("Links updated");
    }

    private void sendAllUpdates() {
        for (LinkUpdateDTO linkUpdateDTO : linkUpdates) {
            telegramBotClient.postLinkUpdate(linkUpdateDTO);
            log.info("sending link update {}", linkUpdateDTO);
        }
    }

    private Optional<LinkUpdateDTO> getUpdate(Link link) {
        String url = link.getUrl();
        if (url.contains("https://github.com/")) {
            GitHubResponse response = gitHubClient.getLastChange(url);
            OffsetDateTime lastUpdatedAt = response.getLastUpdatedAt();
            if (lastUpdatedAt.isAfter(link.getLastUpdatedAt())) {
                updateLastUpdatedTime(lastUpdatedAt, link);
                return Optional.of(toLinkUpdateWithDescription(link, GITHUB_UPDATE_DESCRIPTION));
            }
        }
        else if (url.contains("https://api.stackexchange.com")) {
            StackOverflowResponse response = stackOverflowClient.getLastChange(url);
            OffsetDateTime lastUpdatedAt = response.getLastUpdatedAt();
            if (lastUpdatedAt.isAfter(link.getLastUpdatedAt())) {
                updateLastUpdatedTime(lastUpdatedAt,  link);
                return Optional.of(toLinkUpdateWithDescription(link, STACKOVERFLOW_UPDATE_DESCRIPTION));
            }
        }
        return Optional.empty();
    }

    private LinkUpdateDTO toLinkUpdateWithDescription(Link link, String description) {
        List<Long> tgChatIds = subscriptionRepository.findAllChatIdsByLink(link);
        return new LinkUpdateDTO(link.getId(), link.getUrl(), description, tgChatIds);
    }

    private void updateLastUpdatedTime(OffsetDateTime lastUpdatedAt, Link link) {
        link.setLastUpdatedAt(lastUpdatedAt);
        linkRepository.save(link);
    }
}
