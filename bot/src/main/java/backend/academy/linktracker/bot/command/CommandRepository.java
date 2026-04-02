package backend.academy.linktracker.bot.command;

import static net.logstash.logback.argument.StructuredArguments.kv;

import backend.academy.linktracker.bot.command.annotation.Command;
import backend.academy.linktracker.bot.command.exception.CommandDuplicateException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;
import org.springframework.stereotype.Component;

@Slf4j
@SuppressFBWarnings("SLF4J_PLACE_HOLDER_MISMATCH")
@Component
public class CommandRepository {
    private final Map<String, CommandData> commands = new HashMap<>();

    public void registerCommand(String commandName, CommandData commandData) {
        CommandData existing = commands.putIfAbsent(commandName, commandData);
        if (existing != null) {
            log.error(
                    "Can not register command with duplicate",
                    kv("command_name", commandName),
                    kv("existing", existing.getClass().getSimpleName()),
                    kv("duplicate", commandData.handler().getClass().getSimpleName()));
            throw new CommandDuplicateException(
                    commandName, existing.getClass(), commandData.handler().getClass());
        }
        log.info("Command registered", kv("command_name", commandName));
    }

    public Optional<CommandHandler> getHandlerByCommandName(String commandName) {
        return Optional.ofNullable(commands.get(commandName)).map(CommandData::handler);
    }

    public List<Command> getCommandsMeta() {
        return commands.values().stream().map(CommandData::metaData).toList();
    }
}
