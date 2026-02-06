package simulator.model;

import simulator.misc.Utils;
import simulator.misc.Vector2D;

public class DynamicSupplyRegion extends Region {

	static final double FOOD = 60.0;
	static final double EXP_INCR = 2.0;
	static final double N_MOD = 5.0;
	private double _food;
	private double _factor;
	private int n;
	private double _used_food;

	public DynamicSupplyRegion(double ini_food, double growth_factor) {
		_food = ini_food;
		_factor = growth_factor;
	}

	@Override
	public double get_food(Animal e, double dt) {
		if (e.get_diet() == Diet.CARNIVORE)
			return 0.0;
		else
			_used_food = Math.min(_food, FOOD * Math.exp(-Math.max(0, get_herbivores(n) - N_MOD) * EXP_INCR) * dt);
		_food -= _used_food;
		return _used_food;
	}

	@Override
	public void update(double dt) {
		if (Utils._rand.nextDouble() > 0.5)
			_food += dt * _factor;
	}
	
	public String toString() {
		return "Dynamic region";
	}
	
	
}