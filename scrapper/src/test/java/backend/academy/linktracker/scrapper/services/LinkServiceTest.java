package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.scrapper.DTO.AddLinkRequest;
import backend.academy.linktracker.scrapper.DTO.LinkResponse;
import backend.academy.linktracker.scrapper.mappers.SubscriptionMapper;
import backend.academy.linktracker.scrapper.models.Chat;
import backend.academy.linktracker.scrapper.models.Link;
import backend.academy.linktracker.scrapper.models.Subscription;
import backend.academy.linktracker.scrapper.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.repositories.SubscriptionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;


@ExtendWith(MockitoExtension.class)
class LinkServiceTest {
    @Mock
    private ChatService chatService;
    @Mock
    private SubscriptionCleanupService subscriptionCleanupService;
    @Mock
    private LinkRepository linkRepository;
    @Mock
    private SubscriptionRepository subscriptionRepository;
    @Mock
    private SubscriptionMapper subscriptionMapper;

    @InjectMocks
    private LinkService linkService;



    @Test
    void getAllLinks_whenRequestWithTagsAndLinksExist_thenReturnOnlyLinksWithTags() {
        List<String> tags = List.of("работа", "реакт");
        Long chatId = 1L;
        Mockito.doReturn(true).when(chatService).isChatExists(chatId);

        linkService.getAllLinks(chatId, tags);

        Mockito.verify(subscriptionRepository, Mockito.times(1)).findAllByChatIdAndTagsIn(chatId, tags);
    }

    @Test
    void addLinkTracking_whenChatExistsAndLinkNotTracks_thenSaveInRepository() {
        Long chatId = 1L;
        String correctUrl = "https://github.com/user/repo";
        List<String> tags = List.of("Гит", "работа");
        AddLinkRequest addLinkRequest = new AddLinkRequest(correctUrl, tags);
        Chat chat = new Chat(chatId, "John");
        Link link = new Link(correctUrl);
        Mockito.doReturn(chat).when(chatService).getChatOrThrow(chatId);
        Mockito.doReturn(false).when(subscriptionRepository).existsByChatIdAndLinkUrl(chatId, correctUrl);
        Mockito.doReturn(false).when(linkRepository).existsByUrl(correctUrl);
        Subscription subscription = new Subscription(chat, link, tags);

        linkService.addLinkTracking(chatId, addLinkRequest);

        Mockito.verify(subscriptionRepository, Mockito.times(1)).save(subscription);
    }
}
