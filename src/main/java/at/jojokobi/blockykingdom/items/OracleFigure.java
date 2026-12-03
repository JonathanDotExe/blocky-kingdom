package at.jojokobi.blockykingdom.items;

import at.jojokobi.blockykingdom.kingdoms.KingdomHandler;
import at.jojokobi.blockykingdom.kingdoms.KingdomPoint;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapedRecipe;

import at.jojokobi.blockykingdom.BlockyKingdomPlugin;
import at.jojokobi.mcutil.item.ItemHandler;
import at.jojokobi.mcutil.item.PlaceableItem;
import at.jojokobi.mcutil.item.Rotation;

public class OracleFigure extends PlaceableItem{
	
	private BlockyKingdomPlugin plugin;
	
	public static final String NAME = "Oracle Figure";
	public static final String IDENTIFIER = "oracle_figure";
	public static final short META = 5;
	public static final Material ITEM = Material.IRON_SHOVEL;

	public OracleFigure(BlockyKingdomPlugin plugin) {
		super(BlockyKingdomPlugin.BLOCKY_KINGDOM_NAMESPACE, IDENTIFIER);
		this.plugin = plugin;
		setName(NAME);
		setMeta(META);
		setMaterial(ITEM);
		setRotation(Rotation.CARDINAL);
		ItemHandler.addCustomItem(this);
		Bukkit.getScheduler().runTask(plugin, this::registerRecipe);
	}
	
	@Override
	public Recipe getRecipe() {
		ShapedRecipe recipe = new ShapedRecipe (new NamespacedKey(plugin, getIdentifier()), createItem());
		recipe.shape("WBL", "SBS", "SZS");
		recipe.setIngredient('S', Material.STONE);
		recipe.setIngredient('W', Material.WATER_BUCKET);
		recipe.setIngredient('L', Material.LAVA_BUCKET);
		recipe.setIngredient('B', Material.SNOW_BLOCK);
		recipe.setIngredient('Z', Material.ZOMBIE_HEAD);
		
		
		return recipe;
	}
	
	@Override
	public void spawnDrops(Location place) {
		place.getWorld().dropItemNaturally(place, createItem());
	}
	
	@EventHandler
	public void onPlayerInteractAtEntity (PlayerInteractAtEntityEvent event) {
		if (isItemEntity(event.getRightClicked())) {
			Material block = event.getRightClicked().getLocation().add(0, -1, 0).getBlock().getType();
			if (block.equals(Material.NETHERRACK)) {
				KingdomPoint point = new KingdomPoint(event.getRightClicked().getLocation());
				if (plugin.getSiegeHandler().isSiegeAtPoint(point)) {
					event.getPlayer().sendMessage("[Oracle Figure] Why are you even asking me? You can see that " + KingdomHandler.getInstance().getKingdom(point).getName() + " is getting invaded!");
				}
				else if (event.getRightClicked().getWorld().getTime() < 12000) {
					event.getPlayer().sendMessage("[Oracle Figure] The sun is shining. Why would anyone invade you?");
				}
				else if (KingdomHandler.getInstance().getKingdom(point).isOwner(event.getPlayer().getUniqueId())) {
					event.getPlayer().sendMessage("[Oracle Figure] I will only tell the owner about the fate of their kingdom.");
				}
				else {
					event.getPlayer().sendMessage("[Oracle Figure] The darkness is rising over " + KingdomHandler.getInstance().getKingdom(point).getName() + "!");
					plugin.getSiegeHandler().startSiege(point);
				}

			}
			else {
				event.getPlayer().getWorld().setStorm(!event.getPlayer().getWorld().hasStorm());
				event.getPlayer().sendMessage("[Oracle Figure] I feel that the weather will change very soon!");
			}
		}
	}

	@Override
	protected void onPlaceItem(Player player, ArmorStand entity) {
		super.onPlaceItem(player, entity);
		Material block = entity.getLocation().add(0, -1, 0).getBlock().getType();
		if (block == Material.NETHERRACK) {
			player.sendMessage("[Oracle Figure] People say I can predict monster invasions.");
		}
		else {
			player.sendMessage("[Oracle Figure] It ain't much, but I'm pretty good at telling the weather.");
		}
	}

	@Override
	public boolean onUse(ItemStack item, Player player) {
		return false;
	}

	@Override
	public void onHit(ItemStack item, Entity damager, Entity defender) {
		
	}

}
