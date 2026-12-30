package fr.maxlego08.zvoteparty;

import java.util.UUID;
import java.util.function.Consumer;

import com.crescentkingdom.cksmpcore.API.CKSMPCoreAPI;
import com.tcoded.folialib.FoliaLib;
import com.tcoded.folialib.impl.PlatformScheduler;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.ServicePriority;

import fr.maxlego08.zvoteparty.api.PlayerManager;
import fr.maxlego08.zvoteparty.api.PlayerVote;
import fr.maxlego08.zvoteparty.api.VotePartyManager;
import fr.maxlego08.zvoteparty.api.enums.InventoryName;
import fr.maxlego08.zvoteparty.api.storage.IStorage;
import fr.maxlego08.zvoteparty.api.storage.StorageManager;
import fr.maxlego08.zvoteparty.command.CommandManager;
import fr.maxlego08.zvoteparty.command.commands.CommandIndex;
import fr.maxlego08.zvoteparty.command.commands.CommandVote;
import fr.maxlego08.zvoteparty.inventory.ZInventoryManager;
import fr.maxlego08.zvoteparty.inventory.inventories.InventoryConfig;
import fr.maxlego08.zvoteparty.listener.AdapterListener;
import fr.maxlego08.zvoteparty.listener.listeners.VoteListener;
import fr.maxlego08.zvoteparty.listener.listeners.VotifierListener;
import fr.maxlego08.zvoteparty.loader.ZMenuLoader;
import fr.maxlego08.zvoteparty.menu.VoteMenu;
import fr.maxlego08.zvoteparty.placeholder.VotePartyExpansion;
import fr.maxlego08.zvoteparty.placeholder.ZPlaceholderApi;
import fr.maxlego08.zvoteparty.save.Config;
import fr.maxlego08.zvoteparty.save.MessageLoader;
import fr.maxlego08.zvoteparty.save.RedisConfiguration;
import fr.maxlego08.zvoteparty.storage.ZStorageManager;
import fr.maxlego08.zvoteparty.zcore.ZPlugin;
import fr.maxlego08.zvoteparty.zcore.enums.EnumInventory;
import fr.maxlego08.zvoteparty.zcore.logger.Logger;
import fr.maxlego08.zvoteparty.zcore.logger.Logger.LogType;
import fr.maxlego08.zvoteparty.zcore.utils.plugins.Metrics;
import fr.maxlego08.zvoteparty.zcore.utils.plugins.Plugins;
import fr.maxlego08.zvoteparty.zcore.utils.plugins.VersionChecker;

/**
 * System to create your plugins very simply Projet:
 * https://github.com/Maxlego08/TemplatePlugin
 * 
 * @author Maxlego08
 *
 */
public class ZVotePartyPlugin extends ZPlugin {

	private ZMenuLoader loader;
	private final VotePartyManager manager = new ZVotePartyManager(this);
	private StorageManager storageManager;
	private VoteMenu voteMenu;
	private static PlatformScheduler scheduler;

	@Override
	public void onEnable() {

		ZPlaceholderApi.getInstance().setPlugin(this);

		scheduler = new FoliaLib(this).getScheduler();

		/* Register inventories */

		for (InventoryName inventoryName : InventoryName.values())
			this.registerFile(inventoryName);

		this.preEnable();

		this.saveDefaultConfig();
		this.reloadConfig();

		this.commandManager = new CommandManager(this);
		this.zInventoryManager = new ZInventoryManager(this);

		this.getServer().getServicesManager().register(VotePartyManager.class, this.manager, this,
				ServicePriority.High);

		/* Commands */

		this.registerCommand("zvoteparty", new CommandIndex(this), "voteparty", "vp");

		/* Inventories */

		this.registerInventory(EnumInventory.INVENTORY_CONFIG, new InventoryConfig());

		/* Add Listener */

		this.addListener(new AdapterListener(this));
		this.addListener(this.zInventoryManager);
		this.addListener(new VoteListener(this));

		/* Add Saver */
		this.addSave(Config.getInstance());
		this.addSave(new MessageLoader(this));
		this.addSave(this.manager);

		this.getSavers().forEach(saver -> saver.load(this.getPersist()));

		try {
			this.syncRedisFromCKSMPCore();
		} catch (Exception e) {
			Logger.info("Could not load Redis settings from CKSMPCore, disabling.", LogType.ERROR);
			e.printStackTrace();
			this.getServer().getPluginManager().disablePlugin(this);
			return;
		}

		// Load storage

		this.storageManager = new ZStorageManager(Config.storage, this);
		this.storageManager.load(this.getPersist());

		if (Config.enableVoteCommand) {
			this.registerCommand("vote", new CommandVote(this));
		}

		this.manager.loadConfiguration();
		this.voteMenu = new VoteMenu(this);

		if (Config.enableAutoUpdate) {
			// Timer timer = new Timer();
			// timer.schedule(new UpdateTimer(), Config.autoSaveSecond);
		}

		if (this.isEnable(Plugins.PLACEHOLDER)) {
			VotePartyExpansion expansion = new VotePartyExpansion(this);
			expansion.register();
		}

		if (this.isEnable(Plugins.VOTIFIER)) {
			this.getLog().log("Hook NuVotifier");
			this.addListener(new VotifierListener(this));
		}

		if (this.isEnable(Plugins.ZMENU)) {
			this.loader = new ZMenuLoader(this);
			this.loader.load();
		}

		reloadInventories();

		VersionChecker checker = new VersionChecker(this, 124);
		checker.useLastVersion();

		new Metrics(this, 12543);

		this.postEnable();
	}

	/**
	 * Points zVoteParty's Redis connection (host/port/password/database index)
	 * and pub/sub channel at CKSMPCore's own Redis setup, so every server in the
	 * network agrees on one Redis instance/namespace instead of each server
	 * carrying its own (possibly mismatched) redis settings.
	 */
	private void syncRedisFromCKSMPCore() {
		CKSMPCoreAPI api = CKSMPCoreAPI.getInstance();
		FileConfiguration database = api.getConfigManager().getDatabase();

		String host = database.getString("database.redis.host");
		int port = database.getInt("database.redis.port");
		String password = database.getString("database.redis.password");
		int databaseIndex = database.getInt("database.redis.database", 0);
		String channelPrefix = database.getString("database.redis.channel-prefix", "");

		Config.redis = new RedisConfiguration(host, port, password, databaseIndex, Config.redis.getPoolConfig());
		Config.redisChannel = channelPrefix + "zvoteparty";

		Logger.info("Using CKSMPCore's Redis connection (" + host + ":" + port + ")", LogType.SUCCESS);
	}

	@Override
	public void onDisable() {
		this.preDisable();

		this.getSavers().forEach(saver -> saver.save(this.getPersist()));
		this.storageManager.save(this.getPersist());

		this.postDisable();
	}

	/**
	 * Return the manager for the voteparty
	 * 
	 * @return {@link VotePartyManager}
	 */
	public VotePartyManager getManager() {
		return manager;
	}

	public VoteMenu getVoteMenu() {
		return this.voteMenu;
	}

	public PlayerManager getPlayerManager() {
		return this.storageManager.getIStorage();
	}

	public IStorage getIStorage() {
		return this.storageManager.getIStorage();
	}

	/**
	 * Get player vote
	 * 
	 * @param offlinePlayer
	 * @return {@link PlayerVote}
	 */
	public void get(OfflinePlayer offlinePlayer, Consumer<PlayerVote> consumer, boolean forceDatabaseUpdate) {
		this.get(offlinePlayer.getUniqueId(), consumer, forceDatabaseUpdate);
	}

	/**
	 * Get player vote
	 * 
	 * @param offlinePlayer
	 * @return {@link PlayerVote}
	 */
	public void get(UUID uuid, Consumer<PlayerVote> consumer, boolean forceDatabaseUpdate) {
		PlayerManager manager = this.getPlayerManager();
		manager.getPlayer(uuid, optional -> {
			consumer.accept(optional.isPresent() ? optional.get() : manager.createPlayer(uuid));
		}, true);
	}

	public void reloadInventories() {
		if (this.isEnable(Plugins.ZMENU)) {
			this.loader.reload();
		}
	}

    public static PlatformScheduler getScheduler() {
        return scheduler;
    }

	public ZMenuLoader getLoader() {
		return loader;
	}

}
