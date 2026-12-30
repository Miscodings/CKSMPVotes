package fr.maxlego08.zvoteparty.menu;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import com.crescentkingdom.cksmpcore.DialogUI.DialogMenu;

import fr.maxlego08.zvoteparty.ZVotePartyPlugin;
import fr.maxlego08.zvoteparty.menu.VotePages.Site;
import fr.maxlego08.zvoteparty.menu.VotePages.Texts;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;

/** /vote as a drawn page: the sites, what a vote gives and how far the vote party is. */
public final class VoteMenu extends DialogMenu<Boolean> {

	private static final String FILE = "vote-menu.yml";

	private final ZVotePartyPlugin votes;
	private Texts texts;
	private boolean enabled;

	public VoteMenu(ZVotePartyPlugin plugin) {
		super(plugin, "vote_", "title_vote");
		this.votes = plugin;
		if (!new File(plugin.getDataFolder(), FILE).isFile()) plugin.saveResource(FILE, false);
		YamlConfiguration file = reload();
		on("links", (p, args) -> {
			close(p);
			p.sendMessage(links(texts.sites()));
		});
		commands(file.getStringList("commands"), p -> true);
	}

	/** The commands are only read at startup. */
	public YamlConfiguration reload() {
		YamlConfiguration file = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), FILE));
		texts = texts(file, rewardCommands(plugin.getConfig()));
		enabled = file.getBoolean("enabled", false);
		return file;
	}

	/** @param commands what a vote runs: a limited reward is only shown while it is really given */
	static Texts texts(YamlConfiguration file, List<String> commands) {
		List<Site> sites = new ArrayList<>();
		for (Map<?, ?> site : file.getMapList("sites")) {
			String url = String.valueOf(site.get("url"));
			if (url.startsWith("https://")) sites.add(new Site(String.valueOf(site.get("name")), url));
		}
		String sign = file.getString("limited.while", "");
		boolean given = !sign.isEmpty() && commands.stream().anyMatch(c -> c.contains(sign));
		return new Texts(List.copyOf(sites), file.getStringList("rewards"), given ? file.getString("limited.text", "") : "",
				file.getString("party-reward", ""), file.getString("party-note", ""));
	}

	static List<String> rewardCommands(ConfigurationSection config) {
		List<String> commands = new ArrayList<>();
		ConfigurationSection rewards = config.getConfigurationSection("rewards");
		if (rewards != null) for (String id : rewards.getKeys(false)) commands.addAll(rewards.getStringList(id + ".commands"));
		return commands;
	}

	@Override
	protected boolean enabled() {
		return enabled;
	}

	@Override
	protected void opened(Player player) {
		show(player, VotePages.page(texts, votes.getIStorage().getVoteCount(), votes.getManager().getNeedVotes(), this::send));
	}

	/** One clickable line for each site, in the colours the old menu used. */
	static Component links(List<Site> sites) {
		TextComponent.Builder out = Component.text();
		for (int i = 0; i < sites.size(); i++) {
			if (i > 0) out.appendNewline();
			out.append(Component.text("◆ ", TextColor.color(0x9A01FF)))
					.append(Component.text(sites.get(i).name(), TextColor.color(0xD074FB), TextDecoration.UNDERLINED).clickEvent(ClickEvent.openUrl(sites.get(i).url())));
		}
		return out.build();
	}
}
