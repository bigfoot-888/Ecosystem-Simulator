package simulator.model;

public class DefaultRegion extends Region {

	static final double FOOD = 60.0;
	static final double EXP_INCR = 2.0;
	static final double N_MOD = 5.0;
	private int n;

	@Override
	public double get_food(Animal e, double dt) {
		if (e.get_diet() == Diet.CARNIVORE)
			return 0.0;
		else
			return 60.0 * Math.exp(-Math.max(0, get_herbivores(n) - N_MOD) * EXP_INCR) * dt;
	}
	
	
	// toString method in region classes
	public String toString() {
		return "Default region";
	}
}
