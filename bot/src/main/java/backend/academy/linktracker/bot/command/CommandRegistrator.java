package backend.academy.linktracker.bot.command;

import static net.logstash.logback.argument.StructuredArguments.kv;

import backend.academy.linktracker.bot.command.annotation.Command;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;

@Slf4j
@SuppressFBWarnings("SLF4J_PLACE_HOLDER_MISMATCH")
@Component
public class CommandRegistrator {
    private final CommandRepository commandRepository;

    @Autowired
    public CommandRegistrator(List<CommandHandler> handlers, CommandRepository commandRepository) {
        this.commandRepository = commandRepository;
        registerAll(handlers);
    }

    private void registerAll(List<CommandHandler> handlers) {
        for (CommandHandler handler : handlers) {
            Command meta = AnnotationUtils.findAnnotation(handler.getClass(), Command.class);
            if (meta == null) {
                log.warn(
                        "Handler skipped: missed annotation @Command",
                        kv("handler", handler.getClass().getSimpleName()));
                continue;
            }
            String commandName = meta.name();
            CommandData commandData = new CommandData(meta, handler);
            commandRepository.registerCommand(commandName, commandData);
        }
    }
}
