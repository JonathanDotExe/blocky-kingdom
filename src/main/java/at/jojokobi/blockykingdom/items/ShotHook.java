package at.jojokobi.blockykingdom.items;


import org.bukkit.Location;
import org.bukkit.entity.Snowball;
import org.bukkit.util.Vector;

public class ShotHook {

	private final Location startLocation;
	private final Vector velocity;
	private final Snowball snowball;
	
	public ShotHook(Location startLocation, Vector velocity, Snowball snowball) {
		super();
		this.startLocation = startLocation;
		this.velocity = velocity;
		this.snowball = snowball;
	}

	public Location getStartLocation() {
		return startLocation;
	}

	public Vector getVelocity() {
		return velocity;
	}

	public Snowball getSnowball() {
		return snowball;
	}

}
