package me.whereareiam.commandant.common;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.commandant.model.TranslatableDescription;
import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import org.incendo.cloud.description.Description;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A text of a definition, as it is written in a plugin's file: plain words, shown as they are, or a reference to a
 * declared text alone, <code>{&#64;shop.commands.buy}</code>, shown in each reader's language.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class WrittenText {
	private static final Pattern REFERENCE = Pattern.compile("\\s*\\{@([^{}@\\s]+)}\\s*");

	/**
	 * Reads what a command or an argument is described with.
	 *
	 * @param written the text of the definition
	 * @param plain   words a declared text in one language, for consumers that only read text
	 * @return the description, a {@link TranslatableDescription} for a reference
	 */
	public static @NotNull Description description(@NotNull String written, @NotNull Function<Message, String> plain) {
		return referred(written)
				.<Description>map(text -> TranslatableDescription.of(text, plain.apply(text)))
				.orElseGet(() -> Description.of(written));
	}

	/**
	 * Reads a text the help shows, such as an argument's name.
	 *
	 * @param written the text of the definition
	 * @return the value, the declared text for a reference
	 */
	public static @NotNull Value value(@NotNull String written) {
		return referred(written).<Value>map(Value::nested).orElseGet(() -> Value.text(written));
	}

	private static Optional<Message> referred(String written) {
		Matcher reference = REFERENCE.matcher(written);

		return reference.matches() ? Optional.of(Message.of(reference.group(1))) : Optional.empty();
	}
}
