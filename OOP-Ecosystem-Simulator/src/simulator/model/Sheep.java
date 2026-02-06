package simulator.model;

import java.util.function.Predicate;

import simulator.misc.Utils;
import simulator.misc.Vector2D;

public class Sheep extends Animal {
	final static double SIGHT_RANGE = 40.0;
	final static double INI_SPEED = 35.0;
	final static double DEST_DIST = 8.0;
	final static double SPEED_INCR = 2.0;
	final static double MAX_AGE = 8.0;
	final static double NOR_ENERGY_USE = 20.0;
	final static double XTRA_ENERGY_USE = 1.2;
	final static double ENER_LIMIT = 50.0;
	final static double DESIRE_INCR = 40.0;
	final static double DESIRE_LIMIT = 65.0;
	final static double SPEED_ENERGY_MOD = 100.0;
	final static double SPEED_MOD = 0.007;
	final static double PREGNANT_FAIL_PROB = 0.1;
	private Animal _danger_source;
	private SelectionStrategy _danger_strategy;

	public Sheep(SelectionStrategy mate_strategy, SelectionStrategy danger_strategy, Vector2D pos) {
		super("Sheep", Diet.HERBIVORE, SIGHT_RANGE, INI_SPEED, mate_strategy, pos);
		_danger_strategy = danger_strategy;
		_danger_source = null;
	}

	protected Sheep(Sheep p1, Animal p2) {
		super(p1, p2);
		_danger_strategy = p1._danger_strategy;
		_danger_source = null;
	}

	@Override
	public void update(double dt) {
		if (_state != State.DEAD) {

			switch (_state) {
			case NORMAL: {
				normal_advance(dt);
				normal_state_change(dt);
				break;
			}
			case DANGER: {
				danger_advance(dt);
				break;
			}
			case MATE: {
				mate_advance(dt);
				break;
			}
			default:
				break;
			}
		}
		// If position is out of the map, adjust it and change its state to NORMAL
		Vector2D prev = new Vector2D(_pos);
		_pos = _pos.adjustPosition(_region_mngr);
		if (!prev.equals(_pos))
			switch_to_normal();

		if (_energy == 0.0 || _age > MAX_AGE)
			_state = State.DEAD;
		if (_state != State.DEAD) {
			change_energy(_region_mngr.get_food(this, dt));
		}
	}
	
	private void danger_advance(double dt) {
		if (_danger_source != null && _danger_source._state == State.DEAD)
			_danger_source = null;
		if (_danger_source == null)
			normal_advance(dt);
		else {
			_dest = _pos.plus(_pos.minus(_danger_source.get_position()).direction());
			this.move(SPEED_INCR * _speed * dt * Math.exp((_energy - SPEED_ENERGY_MOD) * SPEED_MOD));
			_age += dt;
			change_energy(-(NOR_ENERGY_USE * XTRA_ENERGY_USE * dt));
			change_desire(DESIRE_INCR * dt);
		}
		if (_danger_source == null || _danger_source.get_position().distanceTo(_pos) > _sight_range) {
			Predicate<Animal> p = (Animal a) -> a.get_diet() == Diet.CARNIVORE;
			_danger_source = _danger_strategy.select(this, _region_mngr.get_animals_in_range(this, p));
			if (_danger_source == null) {
				normal_advance(dt);
				if (_desire < DESIRE_LIMIT)
					switch_to_normal();
				else
					switch_to_mate();
			}
		}
	}
	
	private void mate_advance(double dt) {
		if (_mate_target != null
				&& (_state == State.DEAD || _mate_target.get_position().distanceTo(_pos) > _sight_range))
			_mate_target = null;
		if (_mate_target == null) {
			Predicate<Animal> p = (Animal a) -> a.get_genetic_code().equals("Sheep")
					&& a.get_mate_status() == false;
			_mate_target = _mate_strategy.select(this, _region_mngr.get_animals_in_range(this, p));
		}
		if (_mate_target == null)
			normal_advance(dt);
		else {
			_dest = _mate_target.get_position();
			move(SPEED_INCR * _speed * dt * Math.exp((_energy - SPEED_ENERGY_MOD) * SPEED_MOD));
			_age += dt;
			change_energy(-(NOR_ENERGY_USE * XTRA_ENERGY_USE * dt));
			change_desire(DESIRE_INCR * dt);
			if (_mate_target.get_position().distanceTo(_pos) < DEST_DIST) {
				_desire = 0.0;
				_mate_target.set_desire(0.0);
				if (!this.is_pregnant()) {
					if (Utils._rand.nextDouble() > PREGNANT_FAIL_PROB) {
						_baby = new Sheep(this, _mate_target);
					}
				}
				_mate_target = null;
			}
		}
		if (_danger_source == null) {
			Predicate<Animal> p = (Animal a) -> a.get_diet() == Diet.CARNIVORE;
			_danger_source = _danger_strategy.select(this, _region_mngr.get_animals_in_range(this, p));
		}
		if (_danger_source != null)
			switch_to_danger();
		else {
			if (_desire < 65.0)
				switch_to_normal();
		}
	}


	private void normal_advance(double dt) {
		if (_pos.distanceTo(_dest) < DEST_DIST) {
			double x = Utils._rand.nextDouble(_region_mngr.get_width() - 1);
			double y = Utils._rand.nextDouble(_region_mngr.get_height() - 1);
			_dest = new Vector2D(x, y);
			_dest = _dest.adjustPosition(_region_mngr);
		}
		move(_speed * dt * Math.exp((_energy - SPEED_ENERGY_MOD) * SPEED_MOD));
		_age += dt;
		change_energy(-(NOR_ENERGY_USE * dt));
		change_desire(DESIRE_INCR * dt);
	}

	private void normal_state_change(double dt) {
		if (_danger_source == null) {
			Predicate<Animal> p = (Animal a) -> a.get_diet() == Diet.CARNIVORE;
			_danger_source = _danger_strategy.select(this, _region_mngr.get_animals_in_range(this, p));
		}
		if (_danger_source != null) {
			switch_to_danger();
		} else if (_danger_source == null) {
			if (_desire > DESIRE_LIMIT)
				switch_to_mate();
		}
	}

	private void switch_to_normal() {
		_state = State.NORMAL;
		_danger_source = null;
		_mate_target = null;
	}

	private void switch_to_mate() {
		_state = State.MATE;
		_danger_source = null;
	}

	private void switch_to_danger() {
		_state = State.DANGER;
		_mate_target = null;
	}

	@Override
	public State get_state() {
		return _state;
	}

	@Override
	public String get_genetic_code() {
		return _genetic_code;
	}

	@Override
	public Diet get_diet() {
		return _diet;
	}

	@Override
	public double get_speed() {
		return _speed;
	}

	@Override
	public double get_sight_range() {
		return _sight_range;
	}

	@Override
	public double get_energy() {
		return _energy;
	}

	@Override
	public double get_age() {
		return _age;
	}

	@Override
	public Vector2D get_destination() {
		return _dest;
	}

	@Override
	public boolean is_pregnant() {
		return _baby != null;
	}

}
