package me.whereareiam.commandant.message;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * What a sender is told when a command fails, {@code command.error.*}.
 */
@Messages("command.error")
public interface ExceptionMessages {
	/**
	 * The sender lacks the command's permission.
	 *
	 * @param permission the permission, as the exception formatting writes it
	 * @return the message
	 */
	@Default("<text>You <bad>don't have</bad> the permission <name>{permission}</name> to use this command.</text>")
	Message noPermission(String permission);

	/**
	 * The command's handler failed.
	 *
	 * @param error what went wrong
	 * @return the message
	 */
	@Default("<text>An <bad>error occurred</bad> while executing the command: <soft>{error}</soft></text>")
	Message executionError(String error);

	/**
	 * The command was written wrongly.
	 *
	 * @param syntax the command as it should be written, as Cloud writes it, such as {@code warp <name> [page]}
	 * @return the message
	 */
	@Default("<text>That is <bad>invalid syntax</bad>, please use: <command>/{syntax}</command></text>")
	Message invalidSyntax(String syntax);

	/**
	 * An argument is no boolean.
	 *
	 * @param input what the sender wrote
	 * @return the message
	 */
	@Default("<text>You tried to use <name>{input}</name> as a boolean, but it's <bad>not a valid</bad> value, please use <command>true</command> or <command>false</command>.</text>")
	Message invalidBoolean(String input);

	/**
	 * An argument is no number, or a number out of range.
	 *
	 * @param input what the sender wrote
	 * @return the message
	 */
	@Default("<text>You tried to use <name>{input}</name> as a number, but it's <bad>not a valid</bad> value, please use a valid number.</text>")
	Message invalidNumber(String input);

	/**
	 * An argument is no valid text.
	 *
	 * @param input what the sender wrote
	 * @return the message
	 */
	@Default("<text>You tried to use <name>{input}</name> as a string, but it's <bad>not a valid</bad> value, please use a valid string.</text>")
	Message invalidString(String input);

	/**
	 * Another argument could not be read.
	 *
	 * @param error what the argument's parser says
	 * @return the message
	 */
	@Default("<text>An argument is <bad>not valid</bad>: <soft>{error}</soft></text>")
	Message invalidArgument(String error);

	/**
	 * The command is not for this kind of sender, such as a player's command run from the console.
	 *
	 * @return the message
	 */
	@Default("<text>You <bad>cannot use</bad> this command.</text>")
	Message invalidSender();

	/**
	 * The sender ran the command again before its cooldown was over.
	 *
	 * @param seconds the seconds left, rounded up
	 * @return the message
	 */
	@Default("<text>You <bad>must</bad> wait <number>{seconds, plural, one {# second} other {# seconds}}</number> before using this command again.</text>")
	Message cooldown(long seconds);
}
