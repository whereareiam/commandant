package me.whereareiam.commandant.neoforge;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.CommandEvent;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.SenderMapper;
import org.incendo.cloud.exception.InvalidSyntaxException;
import org.incendo.cloud.exception.ArgumentParseException;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.internal.CommandRegistrationHandler;
import org.incendo.cloud.parser.standard.IntegerParser;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The game's tree mirrors the Cloud tree, as Cloud registers it on NeoForge: {@code /plugin area info},
 * {@code /plugin budget <amount>} and the alias {@code /pl}. The game's {@code /other} is no command of the manager's.
 */
class CommandHandOverTest {
	private static final CommandSourceStack SOURCE = new CommandSourceStack(
			CommandSource.NULL, Vec3.ZERO, Vec2.ZERO, null, 4, "test", Component.literal("test"), null, null
	);

	private final CommandDispatcher<CommandSourceStack> game = new CommandDispatcher<>();
	private final List<Class<?>> failures = new ArrayList<>();
	private final List<String> ran = new ArrayList<>();
	private CommandHandOver<CommandSourceStack> handOver;

	@BeforeEach
	void setUp() {
		CommandManager<CommandSourceStack> manager = new CommandManager<>(
				ExecutionCoordinator.simpleCoordinator(), CommandRegistrationHandler.nullCommandRegistrationHandler()
		) {
			@Override
			public boolean hasPermission(@NotNull CommandSourceStack sender, @NotNull String permission) {
				return true;
			}
		};
		manager.command(manager.commandBuilder("plugin", "pl").literal("area").literal("info")
				.handler(context -> ran.add("area info")));
		manager.command(manager.commandBuilder("plugin", "pl").literal("budget").required("amount", IntegerParser.integerParser())
				.handler(context -> ran.add("budget")));
		manager.exceptionController()
				.registerHandler(InvalidSyntaxException.class, context -> failures.add(InvalidSyntaxException.class))
				.registerHandler(ArgumentParseException.class, context -> failures.add(ArgumentParseException.class));
		handOver = new CommandHandOver<>(manager, SenderMapper.identity());

		for (String root : List.of("plugin", "pl"))
			game.register(Commands.literal(root)
					.then(Commands.literal("area").then(Commands.literal("info").executes(context -> 1)))
					.then(Commands.literal("budget").then(Commands.argument("amount", IntegerArgumentType.integer()).executes(context -> 1))));
		game.register(Commands.literal("other"));
	}

	@Test
	void anIncompleteCommandOfTheManagerIsHandedOver() {
		CommandEvent event = perform("plugin area");

		assertTrue(event.isCanceled());
		assertEquals(List.of(InvalidSyntaxException.class), failures);
	}

	@Test
	void anUnknownSubcommandIsHandedOver() {
		CommandEvent event = perform("plugin nope");

		assertTrue(event.isCanceled());
		assertEquals(List.of(InvalidSyntaxException.class), failures);
	}

	@Test
	void aValueTheGameCannotReadIsHandedOver() {
		CommandEvent event = perform("plugin budget lots");

		assertTrue(event.isCanceled());
		assertEquals(List.of(ArgumentParseException.class), failures);
	}

	@Test
	void anAliasIsTheManagersToo() {
		CommandEvent event = perform("PL area");

		assertTrue(event.isCanceled());
		assertEquals(List.of(InvalidSyntaxException.class), failures);
	}

	@Test
	void aCommandTheGameRunsStaysTheGames() {
		CommandEvent event = perform("plugin area info");

		assertFalse(event.isCanceled());
		assertTrue(failures.isEmpty());
		assertTrue(ran.isEmpty());
	}

	@Test
	void anotherCommandStaysTheGames() {
		assertFalse(perform("other").isCanceled());
		assertFalse(perform("unknown things").isCanceled());
		assertTrue(failures.isEmpty());
	}

	private @NotNull CommandEvent perform(@NotNull String input) {
		CommandEvent event = new CommandEvent(game.parse(input, SOURCE));
		handOver.perform(event);

		return event;
	}
}
