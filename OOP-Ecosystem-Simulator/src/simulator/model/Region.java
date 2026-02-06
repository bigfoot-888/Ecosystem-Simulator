package simulator.model;

import java.util.List;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Collections;

import org.json.JSONArray;
import org.json.JSONObject;

public abstract class Region implements Entity, FoodSupplier, RegionInfo {

	protected List<Animal> _animals;

	public Region() {
		_animals = new LinkedList<>();
	}

	@Override
	public double get_food(Animal a, double dt) {
		return 0;
	}

	@Override
	public void update(double dt) {
	}

	public int get_herbivores(int n) {
		n = 0;
		for (int i = 0; i < _animals.size(); i++) {
			if (_animals.get(i).get_diet() == Diet.HERBIVORE)
				n++;
		}
		return n;
	}

	final void add_animal(Animal a) {
		_animals.add(a);
	}

	final void remove_animal(Animal a) {
		_animals.remove(a);
	}

	final List<Animal> getAnimals() {
		return Collections.unmodifiableList(_animals);
	}

	public JSONObject as_JSON() {
		JSONObject JSONAnimalCollection = new JSONObject();
		JSONArray JSONAnimals = new JSONArray();
		for (Animal animal : _animals) {
			JSONAnimals.put(animal.as_JSON());
		}
		JSONAnimalCollection.put("Animals", JSONAnimals);

		return JSONAnimalCollection;
	}
	
	public List<AnimalInfo> getAnimalsInfo(){
		return new ArrayList<>(_animals);
	}

}
