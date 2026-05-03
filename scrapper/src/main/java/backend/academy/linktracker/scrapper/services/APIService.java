package backend.academy.linktracker.scrapper.services;

import static net.logstash.logback.argument.StructuredArguments.kv;

import backend.academy.linktracker.scrapper.DTO.GitHubResponse;
import backend.academy.linktracker.scrapper.DTO.LinkUpdateDTO;
import backend.academy.linktracker.scrapper.DTO.StackOverflowResponse;
import backend.academy.linktracker.scrapper.clients.GitHubClient;
import backend.academy.linktracker.scrapper.clients.StackOverflowClient;
import backend.academy.linktracker.scrapper.clients.TelegramBotClient;
import backend.academy.linktracker.scrapper.models.Link;
import backend.academy.linktracker.scrapper.properties.ApiProperties;
import backend.academy.linktracker.scrapper.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.repositories.SubscriptionRepository;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Slf4j
@SuppressFBWarnings("SLF4J_PLACE_HOLDER_MISMATCH")
@Service
@RequiredArgsConstructor
@EnableConfigurationProperties({ApiProperties.class})
public class APIService {
    private static final String GITHUB_UPDATE_DESCRIPTION = "GitHub repository has been updated";
    private static final String STACKOVERFLOW_UPDATE_DESCRIPTION = "StackOverflow issue has been updated";

    private final GitHubClient gitHubClient;
    private final StackOverflowClient stackOverflowClient;
    private final TelegramBotClient telegramBotClient;
    private final SubscriptionRepository subscriptionRepository;
    private final LinkRepository linkRepository;
    private final ApiProperties apiProperties;

    private final List<LinkUpdateDTO> linkUpdates = new ArrayList<>();

    @Scheduled(fixedRateString = "${app.api.fixed-rate}")
    public void scheduledUpdatesProcessing() {
        getAllUpdates();
        sendAllUpdates();
    }

    private void getAllUpdates() {
        linkUpdates.clear();
        var page = apiProperties.getStartPage();
        while (true) {
            List<Link> links = List.copyOf(linkRepository.findAll(page, apiProperties.getPageSize()));
            if (links.isEmpty()) return;
            for (Link link : links) {
                try {
                    log.info("Processing link", kv("url", link.getUrl()));
                    getUpdate(link).ifPresent(linkUpdates::add);
                } catch (Exception ex) {
                    log.error("Failed to process link: {}. Skipping it.", link.getUrl(), ex);
                }
            }
            page++;
            log.info("Links updated");
        }
    }

    private void sendAllUpdates() {
        for (LinkUpdateDTO linkUpdateDTO : linkUpdates) {
            telegramBotClient.postLinkUpdate(linkUpdateDTO);
        }
    }

    private Optional<LinkUpdateDTO> getUpdate(Link link) {
        String url = link.getUrl();
        if (url.contains(apiProperties.getGithubPrefix())) {
            GitHubResponse response = gitHubClient.getLastChange(url);
            OffsetDateTime lastUpdatedAt = response.getLastUpdatedAt();
            if (lastUpdatedAt.isAfter(link.getLastUpdatedAt())) {
                updateLastUpdatedTime(lastUpdatedAt, link);
                return Optional.of(toLinkUpdateWithDescription(link, GITHUB_UPDATE_DESCRIPTION));
            }
        } else if (url.contains(apiProperties.getStackoverflowPrefix())) {
            StackOverflowResponse response = stackOverflowClient.getLastChange(url);
            OffsetDateTime lastUpdatedAt = response.getLastUpdatedAt();
            if (lastUpdatedAt.isAfter(link.getLastUpdatedAt())) {
                updateLastUpdatedTime(lastUpdatedAt, link);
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
        linkRepository.updateLastUpdatedTime(link);
    }
}
