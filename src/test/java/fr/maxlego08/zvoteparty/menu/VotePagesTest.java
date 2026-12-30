package fr.maxlego08.zvoteparty.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.File;
import java.util.List;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.crescentkingdom.cksmpcore.DialogUI.Canvas;
import com.crescentkingdom.cksmpcore.DialogUI.Dialogs;
import com.crescentkingdom.cksmpcore.DialogUI.Tooltips;

import fr.maxlego08.zvoteparty.menu.VotePages.Texts;

/** Draws the page from the file in the jar and saves it for preview.py. */
class VotePagesTest {

	@BeforeAll
	static void framedTooltips() {
		Tooltips.use(new FakeItemTooltips(), null);
	}

	private static void save(String name, Texts texts, long votes) {
		PageDump.write("vote_" + name, Dialogs.titleRow(new Canvas.Title().sprite("title_vote", -4, 0)),
				VotePages.page(texts, votes, 100, (action, args) -> Dialogs.send("vote_" + action, args)).canvas().build());
	}

	private static Texts texts(String... commands) {
		return VoteMenu.texts(YamlConfiguration.loadConfiguration(new File("src/main/resources/vote-menu.yml")), List.of(commands));
	}

	@Test
	void everyStateDraws() {
		Texts now = texts("eventpoints:eventtickets give %player% 25");
		assertEquals(8, now.sites().size());
		save("now", now, 49);
		save("after_festival", texts("money give %player% 200"), 49);
		save("full", now, 250);
		save("bare", new Texts(List.of(), List.of(), "", "", ""), 1);
	}

	@Test
	void theLimitedRewardGoesWithItsCommand() {
		assertEquals("25 Winter Tickets", texts("eventpoints:eventtickets give %player% 25").limited());
		assertEquals("", texts("money give %player% 200").limited());
	}

	@Test
	void rewardCommandsAreRead() throws Exception {
		YamlConfiguration config = new YamlConfiguration();
		config.loadFromString("rewards: {1: {commands: [a, b]}, 2: {commands: [c]}}");
		assertEquals(List.of("a", "b", "c"), VoteMenu.rewardCommands(config));
	}
}
