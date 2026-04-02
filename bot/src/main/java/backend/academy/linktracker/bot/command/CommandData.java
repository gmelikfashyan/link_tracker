package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.command.annotation.Command;

public record CommandData(Command metaData, CommandHandler handler) {}
