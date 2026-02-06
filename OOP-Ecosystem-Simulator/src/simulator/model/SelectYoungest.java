package simulator.model;

import java.util.List;

public class SelectYoungest implements SelectionStrategy {

	public SelectYoungest() {
	}

	@Override
	public Animal select(Animal a, List<Animal> as) {
		if (as.isEmpty())
			return null;
		Animal c = as.get(0);
		for (int i = 1; i < as.size() - 1; i++) {
			if (c.get_age() > as.get(i).get_age())
				c = as.get(i);
		}
		return c;
	}
}
