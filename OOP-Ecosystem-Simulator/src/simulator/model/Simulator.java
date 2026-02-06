package simulator.model;

import java.util.Collections;
import java.util.ArrayList;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import simulator.factories.*;
import org.json.JSONObject;
import java.util.LinkedList;

public class Simulator implements JSONable, Observable<EcoSysObserver>{

	private int _cols;
	private int _rows;
	private int _width;
	private int _height;
	private Factory<Animal> _animal_fact;
	private Factory<Region> _region_fact;
	private RegionManager _reg_mngr;
	private List<Animal> _animals;
	private double _time;
	// Observer list
	private List<EcoSysObserver> _observers;

	public Simulator(int cols, int rows, int width, int height, Factory<Animal> animal_factory,
			Factory<Region> region_factory) {
		_cols = cols;
		_rows = rows;
		_width = width;
		_height = height;
		_animal_fact = animal_factory;
		_region_fact = region_factory;
		_reg_mngr = new RegionManager(_cols, _rows, _width, _height);
		_animals = new LinkedList<>();
		_time = 0.0;
		// Observer list
		_observers = new LinkedList<>();
	}

	public void set_region(int row, int col, Region r) { 
		_reg_mngr.set_region(row, col, r);
		notify_on_region_set(r, row, col);
	}

	public void set_region(int row, int col, JSONObject r_json) {
		Region r = _region_fact.create_instance(r_json);
		set_region(row, col, r);
	}

	public void add_animal(Animal a) {
		_animals.add(a);
		_reg_mngr.register_animal(a);
		notify_on_animal_added(a);
	}

	public void add_animal(JSONObject a_json) {
		Animal a = _animal_fact.create_instance(a_json);
		add_animal(a);
	}

	public MapInfo get_map_info() {
		return _reg_mngr;
	}

	public List<? extends AnimalInfo> get_animals() {
		return Collections.unmodifiableList(_animals);
	}

	public double get_time() {
		return _time;
	}
	
	public void advance(double dt) { 
		_time += dt;
		List<Animal> deadAnimals = new ArrayList<>();
		
		for(Animal a : _animals) {
			if (a.get_state() == State.DEAD) {
				_reg_mngr.unregister_animal(a);
				deadAnimals.add(a);
				
			}
		}
		_animals.removeAll(deadAnimals);
		
		for (Animal a : _animals) {
			a.update(dt);
			_reg_mngr.update_animal_region(a);
		}
		_reg_mngr.update_all_regions(dt);
		
		List<Animal> pregnantAnimals = new LinkedList<>();
		for (Animal a : _animals) {
			if (a.is_pregnant()) 
				pregnantAnimals.add(a);
		}
		Animal baby;
		for (Animal a : pregnantAnimals) {
			baby = a.deliver_baby();
			this.add_animal(baby);
		}
		notify_on_advance(dt);
	}
	
	public void reset(int cols, int rows, int width, int height) {
		_animals = new LinkedList<>();
		_reg_mngr = new RegionManager(_cols, _rows, _width, _height);
		_time = 0.0;
		notify_on_reset();
	}

	public JSONObject as_JSON() {
		JSONObject jo = new JSONObject();
		jo.put("time", _time);
		JSONObject reg = _reg_mngr.as_JSON();
		jo.put("state", reg);
		return jo;
	}

	@Override
	public void addObserver(EcoSysObserver o) {
		if (!_observers.contains(o))
			_observers.add(o);
		notify_on_register(o);
	}

	@Override
	public void removeObserver(EcoSysObserver o) {
		_observers.remove(o);
	}
	
	private void notify_on_advance(double dt) { 
		List<AnimalInfo> animals = new ArrayList<>(_animals);
		for (EcoSysObserver o : _observers) {
			o.onAdvance(_time, _reg_mngr, animals, dt);
		}
	}
	
	private void notify_on_register(EcoSysObserver o) { 
		List<AnimalInfo> animals = new ArrayList<>(_animals);
		o.onRegister(_time, _reg_mngr, animals);
	}
	
	private void notify_on_reset() {
		List<AnimalInfo> animals = new ArrayList<>(_animals);
		for (EcoSysObserver o : _observers) {
			o.onReset(_time, _reg_mngr, animals);
		}
	}
	
	private void notify_on_animal_added(Animal a) { 
		List<AnimalInfo> animals = new ArrayList<>(_animals);
		for (EcoSysObserver o : _observers) {
			o.onAnimalAdded(_time, _reg_mngr, animals, a);
		}
	}
	
	private void notify_on_region_set(Region r, int row, int col) { 
		for (EcoSysObserver o : _observers) {
			o.onRegionSet(row, col, _reg_mngr, r);		
		}
	}
}
