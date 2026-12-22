package me.whereareiam.commandant.message;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * The help, {@code command.help.*}: a heading, a line for each command and the page line of
 * {@link PaginationMessages}.
 */
@Messages("command.help")
public interface HelpMessages {
	/**
	 * The heading above the commands, with a blank line above and below it.
	 *
	 * @param host the name of the plugin whose help it is
	 * @return the message
	 */
	@Default("\n <gold><bold>{host}</bold> <white>Command help\n")
	Message title(String host);

	/**
	 * One command's line.
	 *
	 * @param command     the root command's name
	 * @param arguments   the command's arguments, each after a space and each as {@link #argument} or
	 *                    {@link #optionalArgument} says; empty for none
	 * @param description the command's description: a translated message or the text the command was given
	 * @return the message
	 */
	@Default("  <yellow>/{command}{arguments}</yellow> <dark_gray>- <white>{description}")
	Message command(String command, Value arguments, Value description);

	/**
	 * A required argument inside a command's arguments.
	 *
	 * @param name the argument's name
	 * @return the message
	 */
	@Default("<gray>[{name}]</gray>")
	Message argument(String name);

	/**
	 * An optional argument inside a command's arguments.
	 *
	 * @param name the argument's name
	 * @return the message
	 */
	@Default("<gray>({name})</gray>")
	Message optionalArgument(String name);

	/**
	 * The line shown instead of commands when a page has none.
	 *
	 * @return the message
	 */
	@Default("  <red>No commands found")
	Message empty();

	/**
	 * Returns the texts of a page line, which any paginated list may show.
	 *
	 * @return the texts, {@code command.help.pagination.*}
	 */
	PaginationMessages pagination();
}
