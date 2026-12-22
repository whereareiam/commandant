package me.whereareiam.commandant.message;

import org.jetbrains.annotations.NotNull;

/**
 * Commandant's own texts: what a sender is told when a command fails, and the help with its page line. Their English
 * defaults ship in Commandant's jar; a plugin adds them as Semantica's lowest layer and overrides any of them, in any
 * language, in its own files.
 * <pre>{@code
 * Semantica semantica = Semantica.builder()
 *         .syntax(new IcuSyntax())
 *         .layer(Layer.of(ClasspathSource.of(CommandantMessages.class, configura), Layer.DEFAULTS))
 *         .layer(Layer.of(FileSource.of(dataFolder.resolve("languages"), configura), Layer.OVERRIDES))
 *         .build();
 * }</pre>
 * Their keys name what they are about instead of the library, because an administrator reads them as file names:
 * {@code command.error.*} is {@code command/error.yml} and {@code command.help.*} is {@code command/help.yml} in a
 * languages folder. A plugin's own texts may stand beside them, under any other name below {@code command}.
 */
public final class CommandantMessages {
	private final ExceptionMessages exception = new GeneratedExceptionMessages();
	private final HelpMessages help = new GeneratedHelpMessages();

	/**
	 * Returns the texts of a command that fails.
	 *
	 * @return the texts, {@code command.error.*}
	 */
	@NotNull
	public ExceptionMessages exception() {
		return exception;
	}

	/**
	 * Returns the texts of the help.
	 *
	 * @return the texts, {@code command.help.*}
	 */
	@NotNull
	public HelpMessages help() {
		return help;
	}
}
