package me.whereareiam.commandant.adapter;

import me.whereareiam.semantica.Message;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

/**
 * Reads a plugin's definitions for Commandant, which applies them to the commands they belong to.
 * <p>
 * A definition overrides what a command declared in code. A description, permission or cooldown it leaves out stays
 * the command's own, and so do the command's sender type and metadata, which a definition cannot name.
 *
 * @param <T> definition type
 */
public interface DefinitionAdapter<T> {
	boolean isEnabled(@NotNull T definition);

	@Nullable List<String> getAliases(@NotNull T definition);

	/**
	 * Returns the permission a sender needs to run the command.
	 *
	 * @param definition the definition
	 * @return the permission, which replaces the command's own; {@code null} or a blank one keeps the command's own,
	 *         such as that of {@code @Permission}, and leaves a command that declared none open to everyone
	 */
	@Nullable String getPermission(@NotNull T definition);

	/**
	 * Returns what the command does, as the help says it: plain words, or a reference to a declared text alone,
	 * <code>{&#64;shop.commands.buy}</code>, which the help shows in each reader's language.
	 *
	 * @param definition the definition
	 * @return the description; {@code null} or a blank one keeps the command's own, such as a
	 *         {@code TranslatableDescription} or the text of {@code @CommandDescription}
	 */
	@Nullable String getDescription(@NotNull T definition);

	@Nullable String getUsage(@NotNull T definition);

	/**
	 * Returns the command's cooldown.
	 *
	 * @param definition the definition
	 * @return the cooldown, which replaces the command's own; {@code null} or one that does not apply keeps the
	 *         cooldown the command declared in its metadata, if any
	 */
	@Nullable Cooldown getCooldown(@NotNull T definition);

	/**
	 * Returns what the command's arguments are described with.
	 *
	 * @param definition the definition
	 * @return the description by the argument's name, written as {@link #getDescription} is; an argument that is missing
	 *         keeps its own
	 */
	@Nullable Map<String, String> getArguments(@NotNull T definition);

	/**
	 * Words a declared text a definition refers to in one language, for what shows descriptions without a reader, such as
	 * Bukkit's own help. Commandant's help words it in each reader's language.
	 *
	 * @param text the text
	 * @return its words, by default its key
	 */
	default @NotNull String getPlainText(@NotNull Message text) {
		return text.getKey();
	}

	/**
	 * Cooldown of a definition's command.
	 * <p>
	 * A command on cooldown refuses a sender who ran it less than {@link #getDuration()} seconds ago. Commands
	 * whose definitions name the same {@link #getGroup() group} share one cooldown: running any of them puts all
	 * of them on cooldown for that sender. Cooldowns take effect once {@code CommandCooldowns} is registered on
	 * the command manager, which also tells a refused sender how long to wait.
	 */
	interface Cooldown {
		/**
		 * Returns whether this cooldown applies to the command.
		 *
		 * @return {@code true} if the cooldown applies; a cooldown with a duration of zero or less never applies
		 */
		boolean isEnabled();

		/**
		 * Returns how long the command stays on cooldown after a sender ran it.
		 *
		 * @return the duration in seconds
		 */
		int getDuration();

		/**
		 * Returns the group whose commands share this cooldown.
		 *
		 * @return the group name; a blank name gives the definition a cooldown of its own, shared only by its aliases
		 */
		@NotNull String getGroup();
	}
}
