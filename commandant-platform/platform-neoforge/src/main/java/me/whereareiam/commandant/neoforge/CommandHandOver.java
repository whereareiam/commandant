package me.whereareiam.commandant.neoforge;

import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.context.ContextChain;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.CommandEvent;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.SenderMapper;
import org.incendo.cloud.component.CommandComponent;
import org.incendo.cloud.internal.CommandNode;
import org.incendo.cloud.neoforge.NeoForgeCommandManager;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Hands a command the game cannot run to Cloud, when its root is one of the manager's, so that the sender is told what
 * is wrong by the manager's exception handlers (such as Commandant's {@code ExceptionHandlerRegistrar}) instead of by
 * the game.
 *
 * <p>On NeoForge, Cloud registers its commands into the game's Brigadier tree, and the game reads a command before Cloud
 * sees it: a command that is incomplete ({@code /plugin area}), names an unknown subcommand ({@code /plugin nope}),
 * holds a value Brigadier cannot read, or is refused by a node's requirement, is answered by the game ("Unknown or
 * incomplete command") and never reaches Cloud. This listens to NeoForge's {@link CommandEvent}, which comes before the
 * game reports such a failure: when the game could not read a command whose root is the manager's and which the sender
 * may see, it cancels the game's run and gives the whole input to Cloud, which reads it with its own tree and fails as
 * it does where it reads every command itself. A command the game reads in full runs as before, through the game, and
 * Brigadier still completes and highlights commands as the player types.</p>
 *
 * <p>A root the sender may use none of stays hidden, as the game hides it: the game's node for it refuses the sender,
 * and the game answers as for a command that does not exist, never naming the permissions of the commands below.</p>
 *
 * <pre>{@code
 * NeoForgeServerCommandManager<S> manager = new NeoForgeServerCommandManager<>(coordinator, senders);
 * ExceptionHandlerRegistrar.register(manager, messenger::send);
 * CommandHandOver.register(manager, NeoForge.EVENT_BUS);
 * }</pre>
 *
 * @param <C> the manager's sender type
 */
public final class CommandHandOver<C> {
	private final CommandManager<C> manager;
	private final SenderMapper<CommandSourceStack, C> senders;

	CommandHandOver(@NotNull CommandManager<C> manager, @NotNull SenderMapper<CommandSourceStack, C> senders) {
		this.manager = Objects.requireNonNull(manager, "manager");
		this.senders = Objects.requireNonNull(senders, "senders");
	}

	/**
	 * Hands the commands of Cloud's manager for NeoForge the game cannot run to that manager.
	 *
	 * @param manager the mod's Cloud command manager
	 * @param gameBus the game's event bus, {@code NeoForge.EVENT_BUS}
	 * @param <C>     the manager's sender type
	 * @return closes to hand nothing over any more; a mod whose commands stay as long as it runs keeps it open
	 */
	public static <C> @NotNull AutoCloseable register(@NotNull NeoForgeCommandManager<C> manager, @NotNull IEventBus gameBus) {
		return register(manager, manager.senderMapper(), gameBus);
	}

	/**
	 * Hands the commands of any Cloud manager the game cannot run to that manager, such as one a mod shows in the
	 * game's tree itself, for as long as a part of the mod runs.
	 *
	 * @param manager the Cloud command manager, whose roots are in the game's tree
	 * @param senders makes the manager's sender of the game's
	 * @param gameBus the game's event bus, {@code NeoForge.EVENT_BUS}
	 * @param <C>     the manager's sender type
	 * @return closes to hand nothing over any more
	 */
	public static <C> @NotNull AutoCloseable register(
			@NotNull CommandManager<C> manager,
			@NotNull SenderMapper<CommandSourceStack, C> senders,
			@NotNull IEventBus gameBus
	) {
		Consumer<CommandEvent> listener = new CommandHandOver<>(manager, senders)::perform;
		gameBus.addListener(CommandEvent.class, listener);

		return () -> gameBus.unregister(listener);
	}

	/**
	 * Gives the event's command to the manager, cancelling the game's run, when the game cannot run it and its root is
	 * one of the manager's.
	 *
	 * @param event the command the game is about to run
	 */
	void perform(@NotNull CommandEvent event) {
		ParseResults<CommandSourceStack> parse = event.getParseResults();
		String input = parse.getReader().getString();
		if (!owns(input) || !visible(parse, input) || runnable(parse, input)) return;

		event.setCanceled(true);
		manager.commandExecutor().executeCommand(senders.map(parse.getContext().getSource()), input);
	}

	// Whether the game runs the command: it read all of it, and it ends at a node that runs something. The game asks the
	// same before it runs a command (Commands.finishParsing).
	private static boolean runnable(@NotNull ParseResults<CommandSourceStack> parse, @NotNull String input) {
		return Commands.getParseException(parse) == null
				&& ContextChain.tryFlatten(parse.getContext().build(input)).isPresent();
	}

	// Whether the game shows the input's root to the sender: its node for the root lets the sender use it. Cloud gives
	// that node the permission of every command below it, so a sender who may use one of them sees the root.
	private static boolean visible(@NotNull ParseResults<CommandSourceStack> parse, @NotNull String input) {
		com.mojang.brigadier.tree.CommandNode<CommandSourceStack> root = parse.getContext().getRootNode().getChild(rootWord(input));
		return root != null && root.canUse(parse.getContext().getSource());
	}

	// Whether the input's root, its first word, is the name or an alias of one of the manager's root commands.
	private boolean owns(@NotNull String input) {
		String root = rootWord(input);
		if (root.isEmpty()) return false;

		for (CommandNode<C> node : manager.commandTree().rootNodes()) {
			CommandComponent<C> component = node.component();
			if (component == null) continue;
			for (String alias : component.aliases())
				if (alias.equalsIgnoreCase(root)) return true;
		}

		return false;
	}

	// The input's first word, lower-cased as the manager's and the game's roots are.
	private static @NotNull String rootWord(@NotNull String input) {
		String trimmed = input.strip();
		int space = trimmed.indexOf(' ');
		return (space < 0 ? trimmed : trimmed.substring(0, space)).toLowerCase(Locale.ROOT);
	}
}
