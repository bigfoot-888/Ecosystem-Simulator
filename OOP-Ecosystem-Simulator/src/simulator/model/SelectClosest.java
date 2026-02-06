package simulator.model;

import java.util.List;

public class SelectClosest implements SelectionStrategy {

	public SelectClosest() {
	}

	@Override
	public Animal select(Animal a, List<Animal> as) {
		if (as.isEmpty())
			return null;
		Animal cur = as.get(0);
		for (int i = 1; i < as.size(); i++) {
			if (cur.get_position().distanceTo(a.get_position()) > as.get(i).get_position().distanceTo(a.get_position()))
				cur = as.get(i);
		}
		return cur;
	}

}
