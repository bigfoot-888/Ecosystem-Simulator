package simulator.model;

import org.json.JSONObject;

import simulator.misc.Utils;
import simulator.misc.Vector2D;

public abstract class Animal implements Entity, AnimalInfo {
	final static double INI_SPEED = 0.1;
	final static double INI_ENERGY = 100.0;
	final static double POS_MOD = 60.0;
	final static double SIGHT_RANGE_MOD = 0.2;
	final static double SPEED_MOD = 0.2;
	final static double MAX_ENERGY = 100.0;
	final static double MIN_ENERGY = 0.0;
	final static double MAX_DESIRE = 100.0;
	final static double MIN_DESIRE = 0.0;
	protected String _genetic_code;
	protected Diet _diet;
	protected State _state;
	protected Vector2D _pos;
	protected Vector2D _dest;
	protected double _energy;
	protected double _speed;
	protected double _age;
	protected double _desire;
	protected double _sight_range;
	protected Animal _mate_target;
	protected Animal _baby;
	protected AnimalMapView _region_mngr;
	protected SelectionStrategy _mate_strategy;

	protected Animal(String genetic_code, Diet diet, double sight_range, double init_speed,
			SelectionStrategy mate_strategy, Vector2D pos) {
		if (genetic_code.length() == 0 || sight_range <= 0 || init_speed <= 0 || mate_strategy == null)
			throw new IllegalArgumentException("Invalid animal parameter.");

		_genetic_code = genetic_code;
		_diet = diet;
		_sight_range = sight_range;
		_mate_strategy = mate_strategy;
		_pos = pos;
		_speed = Utils.get_randomized_parameter(init_speed, INI_SPEED);
		
		_state = State.NORMAL;
		_energy = INI_ENERGY;
		_desire = 0.0;

		_dest = null;
		_mate_target = null;
		_baby = null;
		_region_mngr = null;
	}

	protected Animal(Animal p1, Animal p2) {

		_genetic_code = p1.get_genetic_code();
		_diet = p1.get_diet();

		_pos = p1.get_position()
				.plus(Vector2D.get_random_vector(-1, 1).scale(POS_MOD * (Utils._rand.nextGaussian() + 1)));

		_sight_range = Utils.get_randomized_parameter((p1.get_sight_range() + p2.get_sight_range()) / 2,
				SIGHT_RANGE_MOD);
		_speed = Utils.get_randomized_parameter((p1.get_speed() + p2.get_speed()) / 2, SPEED_MOD);

		_mate_strategy = p2._mate_strategy;

		_state = State.NORMAL;
		_energy = (p1.get_energy() + p2.get_energy()) / 2;
		_energy = Utils.constrain_value_in_range(_energy, MIN_ENERGY, MAX_ENERGY);
		_desire = 0.0;

		_dest = null;
		_mate_target = null;
		_baby = null;
		_region_mngr = null;
	}

	public void init(AnimalMapView reg_mngr) {
		_region_mngr = reg_mngr;
		if (_pos == null) {
			double x = Utils._rand.nextDouble(_region_mngr.get_width() - 1);
			double y = Utils._rand.nextDouble(_region_mngr.get_height() - 1);
			_pos = new Vector2D(x, y);
			_pos = _pos.adjustPosition(_region_mngr);
		} else {
			_pos = _pos.adjustPosition(_region_mngr);
		}
		double x = Utils._rand.nextDouble(_region_mngr.get_width() - 1);
		double y = Utils._rand.nextDouble(_region_mngr.get_height() - 1);
		_dest = new Vector2D(x, y);
		_dest = _dest.adjustPosition(_region_mngr);
	}

	public Animal deliver_baby() {
		Animal baby = _baby;
		_baby = null;
		return baby;
	}

	protected void move(double speed) {
		_pos = _pos.plus(_dest.minus(_pos).direction().scale(speed));
	}

	public JSONObject as_JSON() {
		JSONObject animal = new JSONObject();
		animal.put("pos", _pos.asJSONArray());
		animal.put("gcode", _genetic_code);
		animal.put("diet", _diet.name());
		animal.put("state", _state.name());
		return animal;
	}

	@Override
	public Vector2D get_position() {
		return _pos;
	}

	@Override
	public double get_energy() {
		return _energy;
	}

	public void set_state(State state) {
		this._state = state;
	}

	public void set_desire(double value) {
		this._desire = value;
	}

	public void change_desire(double value) {
		_desire += value;
		_desire = Utils.constrain_value_in_range(_desire, MIN_DESIRE, MAX_DESIRE);
	}

	public void change_energy(double value) {
		_energy += value;
		_energy = Utils.constrain_value_in_range(_energy, MIN_ENERGY, MAX_ENERGY);
	}

	public boolean get_mate_status() {
		if (_mate_target == null)
			return false;
		else
			return true;
	}

}
