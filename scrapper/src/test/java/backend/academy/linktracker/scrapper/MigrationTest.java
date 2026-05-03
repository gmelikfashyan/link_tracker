package backend.academy.linktracker.scrapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import javax.sql.DataSource;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@TestPropertySource(properties = {"spring.jpa.hibernate.ddl-auto=none"})
public class MigrationTest {
    private final DataSource dataSource;

    @Test
    void whenAppStarts_thenAllTablesExists() throws Exception {
        try (var connection = dataSource.getConnection()) {
            var meta = connection.getMetaData();
            assertThat(isTableExists(meta, "chats")).isTrue();
            assertThat(isTableExists(meta, "links")).isTrue();
            assertThat(isTableExists(meta, "subscriptions")).isTrue();
        }
    }

    private boolean isTableExists(DatabaseMetaData meta, String tableName) throws SQLException {
        try (var rs = meta.getTables(null, null, tableName, new String[] {"TABLE"})) {
            return rs.next();
        }
    }
}
