package fr.maxlego08.zvoteparty.menu;

import com.crescentkingdom.cksmpcore.DialogUI.Align;
import com.crescentkingdom.cksmpcore.DialogUI.Sheet;
import com.crescentkingdom.cksmpcore.DialogUI.TextMetrics;
import net.kyori.adventure.text.event.ClickEvent;

import java.util.List;
import java.util.Map;

/** The vote menu's one screen. Knows nothing about players or the server, so tests can draw it. */
final class VotePages {

	static final int SITES = 8, REWARDS = 2;

	record Site(String name, String url) {}

	/**
	 * What vote-menu.yml says.
	 *
	 * @param limited a reward that is only there for a while, or empty
	 */
	record Texts(List<Site> sites, List<String> rewards, String limited, String partyReward, String partyNote) {}

	interface Links {
		ClickEvent<?> send(String action, Map<String, String> args);
	}

	private VotePages() {}

	/**
	 * @param votes how many votes the party of this server has
	 * @param need  how many it takes
	 */
	static Sheet page(Texts t, long votes, long need, Links links) {
		Sheet c = new Sheet();
		c.panels();
		c.sprite("wiki_stage", 6, 6);
		c.sprite("shop_art_vote_key", 6, 6);
		c.bold("Vote party", 7, 121, Sheet.HEADING, Align.LEFT, true);
		c.bold(Math.min(votes, need) + "/" + need, 121, 121, Sheet.PRIMARY, Align.RIGHT, true);
		c.sprite("menu_meter", 5, 131);
		int filled = need <= 0 ? 0 : (int) Math.clamp(votes * 114 / need, votes > 0 ? 1 : 0, 114);
		for (int w = 64, x = 7; w > 0; w /= 2) {
			if ((filled & w) == 0) continue;
			c.sprite("menu_meter_" + w, x, 133);
			x += w;
		}
		c.text(TextMetrics.fit(t.partyReward(), 114), 64, 143, Sheet.SECONDARY, Align.CENTER, true);

		c.heading("Vote for us", Sheet.HEADING, t.sites().size() + " sites", Sheet.SECONDARY);
		for (int i = 0; i < Math.min(SITES, t.sites().size()); i++) {
			Site site = t.sites().get(i);
			c.button(Sheet.X + i % 2 * 122, 26 + i / 2 * 20, 118, site.name(), Sheet.tip(ClickEvent.openUrl(site.url()), site.name(), Sheet.HEADING,
					Sheet.PURPLE, List.of("Click to vote in your browser")));
		}
		c.bold("Each vote gives you", Sheet.X, 108, Sheet.HEADING, Align.LEFT, true);
		for (int i = 0; i < Math.min(REWARDS, t.rewards().size()); i++) {
			c.sprite("menu_line_118", Sheet.X + i * 122, 118);
			c.text(t.rewards().get(i), Sheet.X + i * 122 + 59, 122, Sheet.PRIMARY, Align.CENTER, true);
		}
		if (!t.limited().isEmpty()) c.row(136, t.limited(), Sheet.PRIMARY, "Limited time", Sheet.HEADING, null);

		c.button(1, Sheet.FOOT, 80, "All links", Sheet.tip(links.send("links", Map.of()), "Put every link in your chat", Sheet.PURPLE));
		c.foot(t.partyNote().replace("{need}", String.valueOf(need)), 88, 278);
		c.close(links.send("close", Map.of()));
		return c;
	}
}
