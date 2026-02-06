package simulator.model;

import java.util.function.Predicate;

import simulator.misc.Utils;
import simulator.misc.Vector2D;

public class Wolf extends Animal {

	final static double SIGHT_RANGE = 50.0;
	final static double INI_SPEED = 60.0;
	final static double DEST_DIST = 8.0;
	final static double SPEED_INCR = 3.0;
	final static double MAX_AGE = 14.0;
	final static double NOR_ENERGY_USE = 18.0;
	final static double XTRA_ENERGY_USE = 1.2;
	final static double FOOD_ENER = 50.0;
	final static double ENER_LIMIT = 50.0;
	final static double DESIRE_INCR = 30.0;
	final static double DESIRE_LIMIT = 65.0;
	final static double SPEED_ENERGY_MOD = 100.0;
	final static double SPEED_MOD = 0.007;
	final static double PREGNANT_FAIL_PROB = 0.1;
	final static double REPROD_ENERGY = 10.0;
	protected Animal _hunt_target;
	protected SelectionStrategy _hunting_strategy;

	public Wolf(SelectionStrategy mate_strategy, SelectionStrategy hunting_strategy, Vector2D pos) {
		super("Wolf", Diet.CARNIVORE, SIGHT_RANGE, INI_SPEED, mate_strategy, pos);
		_hunting_strategy = hunting_strategy;
		_hunt_target = null;
	}

	protected Wolf(Wolf p1, Animal p2) {
		super(p1, p2);
		_hunting_strategy = p1._hunting_strategy;
		_hunt_target = null;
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
			case HUNGER: {
				hunger_advance(dt);
				break;
			}
			case MATE: {
				mate_advance(dt);
			}
				break;
			default:
				break;

			}
		}

		Vector2D prev = new Vector2D(_pos);
		_pos = _pos.adjustPosition(_region_mngr);
		if (!prev.equals(_pos))
			normal_state();

		if (_energy == 0.0 || _age > MAX_AGE)
			_state = State.DEAD;
		if (_state != State.DEAD) {
			change_energy(_region_mngr.get_food(this, dt));
		}
	}
	
	private void hunger_advance(double dt) {
		if (_hunt_target == null || (_hunt_target.get_state() == State.DEAD
				|| _hunt_target.get_position().distanceTo(_pos) > _sight_range)) {

			Predicate<Animal> p = (Animal a) -> a.get_diet() == Diet.HERBIVORE;
			_hunt_target = _hunting_strategy.select(this, _region_mngr.get_animals_in_range(this, p));
		}
		if (_hunt_target == null) {
			normal_advance(dt);
		} else {
			_dest = _hunt_target.get_position();
			this.move(SPEED_INCR * _speed * dt * Math.exp((_energy - SPEED_ENERGY_MOD) * SPEED_MOD));
			_age += dt;

			this.change_energy(-(NOR_ENERGY_USE * XTRA_ENERGY_USE * dt));
			this.change_desire(DESIRE_INCR * dt);

			if (_hunt_target.get_position().distanceTo(_pos) < DEST_DIST) {
				_hunt_target.set_state(State.DEAD);
				_hunt_target = null;
				this.change_energy(FOOD_ENER);
			}
		}
		if (_energy > ENER_LIMIT) {
			if (_desire < DESIRE_LIMIT)
				normal_state();
			else
				mate_state();
		}
	}
	private void mate_advance(double dt) {
		if (_mate_target != null && (_mate_target.get_state() == State.DEAD
				|| _mate_target.get_position().distanceTo(_pos) > _sight_range)) {
			_mate_target = null;
		}
		if (_mate_target == null) {
			Predicate<Animal> p = (Animal a) -> a.get_genetic_code().equals("Wolf")
					&& a.get_mate_status() == false;
			_mate_target = _mate_strategy.select(this, _region_mngr.get_animals_in_range(this, p));
			if (_mate_target == null)
				normal_advance(dt);
		} else {
			_dest = _mate_target.get_position();
			this.move(SPEED_INCR * _speed * dt * Math.exp((_energy - SPEED_ENERGY_MOD) * SPEED_MOD));
			_age += dt;

			change_energy(-(NOR_ENERGY_USE * XTRA_ENERGY_USE * dt));
			change_desire(DESIRE_INCR * dt);

			if (_mate_target.get_position().distanceTo(_pos) < DEST_DIST) {
				_mate_target.set_desire(0.0);
				_desire = 0.0;
				if (!this.is_pregnant()) {
					if (Utils._rand.nextDouble() > PREGNANT_FAIL_PROB) {
						_baby = new Wolf(this, _mate_target);
					}
				}
				change_energy(-(REPROD_ENERGY));
				_mate_target = null;
			}
		}
		if (_energy < ENER_LIMIT)
			hunger_state();
		else if (_desire < DESIRE_LIMIT)
			normal_state();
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
		if (_energy < ENER_LIMIT)
			hunger_state();
		else if (_desire > DESIRE_LIMIT)
			mate_state();
	}

	private void normal_state() {
		_state = State.NORMAL;
		_hunt_target = null;
		_mate_target = null;
	}

	private void mate_state() {
		_state = State.MATE;
		_hunt_target = null;
	}

	private void hunger_state() {
		_state = State.HUNGER;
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
