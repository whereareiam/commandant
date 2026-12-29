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
	 * @param host what the help is of: a translated message or a name
	 * @return the message
	 */
	@Default("\n <heading>{host}</heading> <bar>[Commands]</bar>\n")
	Message title(Value host);

	/**
	 * One command's line.
	 *
	 * @param command     the root command's name
	 * @param arguments   the command's arguments, each after a space and each as {@link #argument} or
	 *                    {@link #optionalArgument} says; empty for none
	 * @param description the command's description: a translated message or the text the command was given
	 * @return the message
	 */
	@Default("  <command>/{command}{arguments}</command> <bar>-</bar> <text>{description}</text>")
	Message command(String command, Value arguments, Value description);

	/**
	 * A required argument inside a command's arguments.
	 *
	 * @param name the argument's name: a translated message or its plain name
	 * @return the message
	 */
	@Default("<soft>[{name}]</soft>")
	Message argument(Value name);

	/**
	 * An optional argument inside a command's arguments.
	 *
	 * @param name the argument's name: a translated message or its plain name
	 * @return the message
	 */
	@Default("<soft>({name})</soft>")
	Message optionalArgument(Value name);

	/**
	 * The line shown instead of commands when a page has none.
	 *
	 * @return the message
	 */
	@Default("  There were <bad>no commands found</bad>")
	Message empty();

	/**
	 * Returns the texts of a page line, which any paginated list may show.
	 *
	 * @return the texts, {@code command.help.pagination.*}
	 */
	PaginationMessages pagination();
}
