package backend.academy.linktracker.scrapper.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.web.client.HttpClientErrorException;

@ExtendWith(MockitoExtension.class)
class APIServiceTest {
    @Mock
    private GitHubClient gitHubClient;

    @Mock
    private StackOverflowClient stackOverflowClient;

    @Mock
    private TelegramBotClient telegramBotClient;

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private LinkRepository linkRepository;

    @Mock
    private ApiProperties apiProperties;

    @Captor
    private ArgumentCaptor<LinkUpdateDTO> linkUpdateDTOArgumentCaptor;

    @InjectMocks
    private APIService apiService;

    @BeforeEach
    void setUp() {
        Mockito.when(apiProperties.getGithubPrefix()).thenReturn("https://github.com/");
        Mockito.when(apiProperties.getStackoverflowPrefix()).thenReturn("https://api.stackexchange.com");
    }

    @Test
    void scheduledUpdatesProcessing_whenChatsThatTracksSomeLinksExists_thenSendUpdatesOnlyToTheseChats() {
        OffsetDateTime oldTime = OffsetDateTime.now().minusHours(1);
        OffsetDateTime newTime = OffsetDateTime.now().plusSeconds(30);
        Link link1 = new Link(1L, "https://github.com/user/repo1", oldTime);
        Link link2 = new Link(1L, "https://github.com/user/repo2", oldTime);
        Link link3 = new Link(1L, "https://api.stackexchange.com/some/link", oldTime);

        Mockito.doReturn(List.of(link1, link2, link3)).when(linkRepository).findAll(eq(0), anyInt());
        Mockito.doReturn(List.of()).when(linkRepository).findAll(eq(1), anyInt());

        GitHubResponse githubResponse1 = new GitHubResponse(
                "user/repo1",
                "2026-04-03T12:00:00Z",
                newTime.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                "https://github.com/user/repo1");

        GitHubResponse githubResponse2 = new GitHubResponse(
                "user/repo2",
                "2026-04-03T12:00:00Z",
                newTime.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                "https://github.com/user/repo2");

        StackOverflowResponse stackOverflowResponse = new StackOverflowResponse(
                "https://api.stackexchange.com/some/link", "Some question title", oldTime.toEpochSecond() - 3600);

        when(gitHubClient.getLastChange("https://github.com/user/repo1")).thenReturn(githubResponse1);
        when(gitHubClient.getLastChange("https://github.com/user/repo2")).thenReturn(githubResponse2);
        when(stackOverflowClient.getLastChange("https://api.stackexchange.com/some/link"))
                .thenReturn(stackOverflowResponse);

        Mockito.doReturn(List.of(1L, 2L)).when(subscriptionRepository).findAllChatIdsByLink(link1);
        Mockito.doReturn(List.of(2L)).when(subscriptionRepository).findAllChatIdsByLink(link2);

        apiService.scheduledUpdatesProcessing();
        verify(telegramBotClient, times(2)).postLinkUpdate(linkUpdateDTOArgumentCaptor.capture());

        List<LinkUpdateDTO> linkUpdateDTOs = linkUpdateDTOArgumentCaptor.getAllValues();
        assertThat(linkUpdateDTOs.getFirst().tgChatIds()).containsExactlyInAnyOrder(1L, 2L);
        assertThat(linkUpdateDTOs.getLast().tgChatIds()).containsExactlyInAnyOrder(2L);
    }

    @Test
    void scheduledUpdatesProcessing_whenExternalApiReturnsErrorOrInvalidBody_thenGracefullySkipAndContinue() {
        OffsetDateTime oldTime = OffsetDateTime.now().minusHours(1);
        OffsetDateTime newTime = OffsetDateTime.now().plusSeconds(10);
        String GITHUB_UPDATE_DESCRIPTION = "GitHub repository has been updated";
        String goodGitHubLink = "https://github.com/user/good-repo";
        String badGitHubLink404 = "https://github.com/user/bad-repo-404";
        String badStackOverflowLink = "https://api.stackexchange.com/questions/bad";

        when(linkRepository.findAll(eq(0), anyInt()))
                .thenReturn(List.of(
                        new Link(1L, goodGitHubLink, oldTime),
                        new Link(2L, badGitHubLink404, oldTime),
                        new Link(3L, badStackOverflowLink, oldTime)));
        when(linkRepository.findAll(eq(1), anyInt())).thenReturn(List.of());

        GitHubResponse goodResponse = new GitHubResponse(
                "user/good-repo",
                "2026-04-03T10:00:00Z",
                newTime.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                goodGitHubLink);

        when(gitHubClient.getLastChange(goodGitHubLink)).thenReturn(goodResponse);
        when(gitHubClient.getLastChange(badGitHubLink404))
                .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND, "Not Found"));
        when(stackOverflowClient.getLastChange(badStackOverflowLink))
                .thenThrow(new HttpMessageNotReadableException(
                        "Could not read JSON", new MockHttpInputMessage(new byte[0])));

        when(subscriptionRepository.findAllChatIdsByLink(any(Link.class))).thenReturn(List.of(123L));

        apiService.scheduledUpdatesProcessing();

        ArgumentCaptor<LinkUpdateDTO> captor = ArgumentCaptor.forClass(LinkUpdateDTO.class);
        verify(telegramBotClient, times(1)).postLinkUpdate(captor.capture());
        LinkUpdateDTO sentUpdate = captor.getValue();
        assertThat(sentUpdate.url()).isEqualTo(goodGitHubLink);
        assertThat(sentUpdate.tgChatIds()).containsExactly(123L);
        assertThat(sentUpdate.description()).isEqualTo(GITHUB_UPDATE_DESCRIPTION);
    }
}
