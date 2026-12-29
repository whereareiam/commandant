---
version: 2.0.0
---

# Commandant 2.0.0 - Keystone 2 and every reader's language

Commandant 2.0.0 is built on Keystone 2: the help, its page line, the reasons a command failed and the cooldown message are Commandant's own Semantica messages, shipped in English in its jar, which the plugin's Keystone messenger shows to each sender in their language and which a plugin words anew in its own files. It needs Java 21.

## Highlights

* `CommandantMessages` declares every text of Commandant (`command.error.*`, `command.help.*`, `command.help.pagination.*`) with its English default; a plugin adds them as Semantica's lowest layer with `ClasspathSource.of(CommandantMessages.class, configura)` and overrides any of them in any language.
* `ExceptionHandlerRegistrar.register(manager, messenger::send)` tells a missing permission by its nodes, each once (`CloudPermissionFormatters.minimal()`, which `ExceptionFormatting` replaces), a wrong syntax, an argument that cannot be read, the wrong sender and a failing handler as the plugin replies to its senders, on Cloud's own exception controller; a plugin whose senders wrap the messenger's passes their own reply, such as `PluginSender::send`.
* On NeoForge, `CommandHandOver.register(manager, NeoForge.EVENT_BUS)` (`commandant-neoforge`) hands a command of the plugin's the game cannot run to Cloud, so that the sender hears Commandant's reason instead of the game's "Unknown or incomplete command".
* `HelpBuilder.build` returns the page's lines as messages: the heading, a line per command with each argument its own text, a translated description for a `TranslatableDescription`, translated descriptions and argument names where a definition refers to a declared text (`{@shop.commands.buy}`), and a page line whose arrows run the page command when clicked.
* `AnnotatedCommands.of(manager, senderType).parse(containers)` reads commands written with Cloud's annotations and Commandant's `@Definition` without registering them, so each is registered by `Commandant.process(...)` once its definition is applied; a container's `@Parser` methods reach the plugin's manager.
* `DefinitionAdapter.Cooldown` gives a definition's command a cooldown in seconds; definitions naming the same group share one, and a blank group gives a definition a cooldown of its own. `CommandCooldowns.register(manager, messenger, messenger::send)` enforces them per sender and tells them to wait as the plugin replies to its senders; the console and senders without an id never wait.

## Upgrading

* Build a Keystone 2 messenger over the senders of the command manager and pass `messenger::send` to `ExceptionHandlerRegistrar.register` and the messenger and `messenger::send` to `CommandCooldowns.register`; a plugin that gives its answers a kind and a topic frames both the same way, `(sender, text) -> messenger.send(sender, text.as(MessageKind.REFUSAL, "shop.topic.order"))`; `SerializerEngine`, `AudienceProvider`, `ExceptionMessages`, `ExceptionMessageKeys`, `MessageResolver`, `Console` and cloud-minecraft-extras are no longer used.
* Add Commandant's defaults to the plugin's Semantica: `.layer(Layer.of(ClasspathSource.of(CommandantMessages.class, configura), Layer.DEFAULTS))`. Texts written for 1.x move to the plugin's language files under their new keys, such as `command.error.no-permission` with `{permission}` instead of `{content}`.
* Build help with `Help.<S>builder().host(message).pageCommand(page -> "/<command> help " + page).build()` and send each line: `help.build(commands, page).forEach(line -> messenger.send(sender, line))`. The heading names a translated message, or a name that is the same in every language. `Pagination.builder()` takes no prefix; its texts are `command.help.pagination.*`.
* `TranslatableDescription.of(message)` takes a declared Semantica message instead of a key.
* `CommandantSyntaxFormatter` is removed: the syntax in `command.error.invalid-syntax` is Cloud's own, as text.
* Commandant now brings `cloud-core` and `cloud-annotations` along as dependencies. A plugin that shades Commandant excludes them where its platform provides Cloud; a plugin's own parser over a copy of Cloud's annotations is replaced by `AnnotatedCommands`.
* A definition whose permission is blank or missing keeps the permission its command declares, such as `@Permission`; before, it opened the command to everyone. A command meant for everyone declares no permission in code. The command's sender type and metadata are kept too.
* A definition with a cooldown needs `org.incendo:cloud-processors-cooldown` at runtime.
* Java 21 is required.
* `CommandantKeys` moved to `me.whereareiam.commandant.key` and `CloudPermissionFormatters` to `me.whereareiam.commandant.exception`, so that each of Commandant's jars ships packages of its own and loads as a Java module of its own, as NeoForge needs; update their imports.
