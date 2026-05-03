package backend.academy.linktracker.scrapper.config;

import backend.academy.linktracker.scrapper.properties.GithubProperties;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import backend.academy.linktracker.scrapper.properties.TelegramBotProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties({GithubProperties.class, StackoverflowProperties.class, TelegramBotProperties.class})
public class RestClientConfiguration {

    @Bean
    public RestClient gitHubRestClient(GithubProperties githubProperties) {
        return RestClient.builder()
                .baseUrl(githubProperties.getBaseUrl())
                .defaultHeader("Authorization", "Bearer " + githubProperties.getToken())
                .defaultHeader("Accept", "application/vnd.github+json")
                .build();
    }

    @Bean
    public RestClient stackoverflowRestClient(StackoverflowProperties stackoverflowProperties) {
        return RestClient.builder()
                .defaultHeader("Authorization", "Bearer " + stackoverflowProperties.getAccessToken())
                .build();
    }

    @Bean
    public RestClient telegramBotRestClient(TelegramBotProperties botProperties) {
        return RestClient.builder().baseUrl(botProperties.getBaseUrl()).build();
    }
}
