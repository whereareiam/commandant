package me.whereareiam.commandant.neoforge;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.BusBuilder;
import net.neoforged.bus.api.IEventBus;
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
 * {@code /plugin budget <amount>} and the alias {@code /pl}, and {@code /hidden area}, which only a sender of permission
 * level 4 may use. The game's {@code /other} is no command of the manager's.
 */
class CommandHandOverTest {
	private static final CommandSourceStack SOURCE = source(4);

	private final CommandDispatcher<CommandSourceStack> game = new CommandDispatcher<>();
	private final List<Class<?>> failures = new ArrayList<>();
	private final List<String> ran = new ArrayList<>();
	private CommandManager<CommandSourceStack> manager;
	private CommandHandOver<CommandSourceStack> handOver;

	@BeforeEach
	void setUp() {
		manager = new CommandManager<>(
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
		manager.command(manager.commandBuilder("hidden").literal("area").handler(context -> ran.add("hidden area")));
		manager.exceptionController()
				.registerHandler(InvalidSyntaxException.class, context -> failures.add(InvalidSyntaxException.class))
				.registerHandler(ArgumentParseException.class, context -> failures.add(ArgumentParseException.class));
		handOver = new CommandHandOver<>(manager, SenderMapper.identity());

		for (String root : List.of("plugin", "pl"))
			game.register(Commands.literal(root)
					.then(Commands.literal("area").then(Commands.literal("info").executes(context -> 1)))
					.then(Commands.literal("budget").then(Commands.argument("amount", IntegerArgumentType.integer()).executes(context -> 1))));
		game.register(Commands.literal("hidden").requires(source -> source.hasPermission(4))
				.then(Commands.literal("area").executes(context -> 1)));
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

	@Test
	void aRootTheSenderMayNotSeeStaysHidden() {
		CommandEvent refused = perform("hidden area", source(0));
		CommandEvent allowed = perform("hidden", SOURCE);

		assertFalse(refused.isCanceled());
		assertTrue(allowed.isCanceled());
		assertEquals(List.of(InvalidSyntaxException.class), failures);
	}

	@Test
	void anyManagerIsHandedItsCommandsUntilItIsClosed() throws Exception {
		IEventBus bus = BusBuilder.builder().build();
		AutoCloseable registration = CommandHandOver.register(manager, SenderMapper.identity(), bus);
		CommandEvent registered = bus.post(new CommandEvent(game.parse("plugin nope", SOURCE)));
		registration.close();
		CommandEvent closed = bus.post(new CommandEvent(game.parse("plugin nope", SOURCE)));

		assertTrue(registered.isCanceled());
		assertFalse(closed.isCanceled());
		assertEquals(List.of(InvalidSyntaxException.class), failures);
	}

	private @NotNull CommandEvent perform(@NotNull String input) {
		return perform(input, SOURCE);
	}

	private @NotNull CommandEvent perform(@NotNull String input, @NotNull CommandSourceStack source) {
		CommandEvent event = new CommandEvent(game.parse(input, source));
		handOver.perform(event);

		return event;
	}

	private static @NotNull CommandSourceStack source(int level) {
		return new CommandSourceStack(CommandSource.NULL, Vec3.ZERO, Vec2.ZERO, null, level, "test", Component.literal("test"), null, null);
	}
}
