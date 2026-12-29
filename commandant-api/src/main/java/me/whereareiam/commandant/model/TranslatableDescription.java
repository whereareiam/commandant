package me.whereareiam.commandant.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import me.whereareiam.semantica.Message;
import org.incendo.cloud.description.Description;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * A command description that is a translated message, so the help shows it in each reader's language. Cloud's text
 * consumers, such as a platform's command tree, see the text it was given, or the message's key.
 *
 * <pre>{@code
 * manager.commandBuilder("arbor")
 *         .literal("status")
 *         .commandDescription(TranslatableDescription.of(messages.statusDescription()))
 *         .handler(...);
 * }</pre>
 */
@Getter
@ToString
@EqualsAndHashCode
public final class TranslatableDescription implements Description {
	private final Message message;
	/**
	 * What consumers that only read text see.
	 */
	private final String text;

	private TranslatableDescription(@NotNull Message message, @NotNull String text) {
		this.message = Objects.requireNonNull(message, "message");
		this.text = Objects.requireNonNull(text, "text");
	}

	/**
	 * Creates a description of a translated message.
	 *
	 * @param message the message, such as one of the plugin's declared messages
	 * @return the description
	 */
	@NotNull
	public static TranslatableDescription of(@NotNull Message message) {
		return new TranslatableDescription(message, message.getKey());
	}

	/**
	 * Creates a description of a translated message for a platform that also shows descriptions itself, such as
	 * Bukkit's own help.
	 *
	 * @param message the message, such as one of the plugin's declared messages
	 * @param text    the message in one language, for consumers that only read text
	 * @return the description
	 */
	@NotNull
	public static TranslatableDescription of(@NotNull Message message, @NotNull String text) {
		return new TranslatableDescription(message, text);
	}

	/**
	 * Returns the description for consumers that only read text.
	 *
	 * @return the message in one language, or its key when it was given none
	 */
	@Override
	@NotNull
	public String textDescription() {
		return text;
	}

	/**
	 * A translated description is never empty.
	 *
	 * @return {@code false}
	 */
	@Override
	public boolean isEmpty() {
		return false;
	}
}
