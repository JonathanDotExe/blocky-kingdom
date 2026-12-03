package at.jojokobi.blockykingdom.items;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.util.Vector;

import at.jojokobi.blockykingdom.BlockyKingdomPlugin;
import at.jojokobi.blockykingdom.dimensions.HeavenDimension;
import at.jojokobi.blockykingdom.players.CharacterStats;
import at.jojokobi.blockykingdom.players.StatHandler;
import at.jojokobi.mcutil.item.CustomItem;
import at.jojokobi.mcutil.item.CustomTool;
import at.jojokobi.mcutil.item.ItemHandler;

public class FloatingWand extends CustomTool {

	private final BlockyKingdomPlugin plugin;

	public static final String NAME = "Floating Wand";
	public static final String IDENTIFIER = "floating_wand";
	public static final short META = 13;
	public static final Material ITEM = Material.IRON_SHOVEL;
	
	private final Map<UUID, FlyingInformation> players = new HashMap <>();

	public FloatingWand(BlockyKingdomPlugin plugin) {
		super(BlockyKingdomPlugin.BLOCKY_KINGDOM_NAMESPACE, IDENTIFIER);
		this.plugin = plugin;
		setName(NAME);
		setMeta(META);
		setMaterial(ITEM);
		setMaxDurability(321);
		setRepairMaterial(Material.IRON_BLOCK);
		ItemHandler.addCustomItem(this);
		Bukkit.getScheduler().runTask(plugin, () -> registerRecipe());
	}

	@Override
	public Recipe getRecipe() {
		ShapedRecipe recipe = new ShapedRecipe(new NamespacedKey(plugin, getIdentifier()), createItem());
		recipe.shape("CLC", "CSC", "CSC");
		recipe.setIngredient('C', Cloud.ITEM);
		recipe.setIngredient('L', FrozenLightning.ITEM);
		recipe.setIngredient('S', Material.STICK);
		return recipe;
	}

	@EventHandler
	public void onPrepareItemCraft(PrepareItemCraftEvent event) {
		CraftingInventory inv = event.getInventory();
		CustomItem item = ItemHandler.getCustomItem(BlockyKingdomPlugin.BLOCKY_KINGDOM_NAMESPACE,
				Cloud.IDENTIFIER);
		CustomItem lightning = ItemHandler.getCustomItem(FrozenLightning.class);
		if (isItem(inv.getResult()) && !(item.isItem(inv.getMatrix()[0]) && lightning.isItem(inv.getMatrix()[1])
				&& item.isItem(inv.getMatrix()[2]) && item.isItem(inv.getMatrix()[3])
				&& item.isItem(inv.getMatrix()[5]) && item.isItem(inv.getMatrix()[6])
				&& item.isItem(inv.getMatrix()[8]))) {
			inv.setResult(null);
		}
	}

	@Override
	public boolean useItem(ItemStack item, Player player) {
		if (player.getCooldown(item.getType()) <= 0) {
			CharacterStats stats = StatHandler.getInstance().getStats(player).getCharacterStats();
				FlyingInformation state = players.get(player.getUniqueId());
				if (state == null) {
					players.put(player.getUniqueId(), new FlyingInformation(System.currentTimeMillis() + 500 * stats.getMagic()));
				}
				else {
					players.remove(player.getUniqueId());
				}
			return true;
		}
		return false;
	}
	
	@EventHandler
	public void onPlayerMove (PlayerMoveEvent event) {
		Player player = event.getPlayer();
		FlyingInformation state = players.get(player.getUniqueId());
		if (state != null) {
			if (state.expired()) {
				players.remove(player.getUniqueId());
			}
			else {
				Vector velocity = null;
				if (player.isSprinting()) {
					velocity = player.getLocation().getDirection().multiply (0.8);
				}
				else {
					velocity = player.getVelocity().multiply(0.99);
					velocity.setY(0);
				}

				player.setVelocity(velocity);
				if (event.getTo().getY() > 256) {
					World dimWorld = plugin.getDimensionHandler().getDimensionWorld(event.getPlayer().getWorld(), HeavenDimension.getInstance());
					if (dimWorld != null) {
						event.setTo(new Location(dimWorld, event.getTo().getX(), 150, event.getTo().getZ()));
					}
				}
			}
		}
	}
	
	@EventHandler
	public void onEntityDamage (EntityDamageEvent event) {
		if (event.getCause() == DamageCause.FALL && event.getEntity() instanceof Player && isItem(((Player) event.getEntity()).getInventory().getItemInMainHand())) {
			event.setCancelled(true);
		}
	}
	
	@EventHandler
	public void onPlayerQuit (PlayerQuitEvent event) {
		players.remove(event.getPlayer().getUniqueId());
	}

	@Override
	public boolean hit(ItemStack item, Entity damager, Entity defender) {
		return false;
	}

}

class FlyingInformation {
	
	private final long expirationTimestamp;
	
	public FlyingInformation (long timestamp) {
		this.expirationTimestamp = timestamp;
	}
	
	public long getExpirationTimestamp () {
		return expirationTimestamp;
	}
	
	public boolean expired () {
		return System.currentTimeMillis() >= getExpirationTimestamp();
	}
	
}

