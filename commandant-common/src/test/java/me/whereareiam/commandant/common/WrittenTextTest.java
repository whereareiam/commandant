package me.whereareiam.commandant.common;

import me.whereareiam.commandant.model.TranslatableDescription;
import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import org.incendo.cloud.description.Description;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WrittenTextTest {
	@Test
	void aReferenceAloneIsTheDeclaredText() {
		Message buy = Message.of("shop.commands.buy");

		assertEquals(TranslatableDescription.of(buy, "Buy something"), WrittenText.description("{@shop.commands.buy}", text -> "Buy something"));
		assertEquals(Value.nested(Message.of("shop.commands.item-name")), WrittenText.value(" {@shop.commands.item-name} "));
	}

	@Test
	void everythingElseIsShownAsItIsWritten() {
		assertEquals(Description.of("Buy {@shop.item} now"), WrittenText.description("Buy {@shop.item} now", Message::getKey));
		assertEquals(Value.text("Item"), WrittenText.value("Item"));
	}
}
