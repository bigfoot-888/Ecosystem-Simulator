package simulator.factories;

import org.json.JSONArray;
import org.json.JSONObject;

import simulator.misc.Utils;
import simulator.misc.Vector2D;
import simulator.model.Animal;
import simulator.model.SelectFirst;
import simulator.model.SelectionStrategy;
import simulator.model.Sheep;
import simulator.model.Wolf;

public class WolfBuilder extends Builder<Animal> {

	Factory<SelectionStrategy> _strategies;

	public WolfBuilder(Factory<SelectionStrategy> strategies) {
		super("wolf", "Builds a 'Wolf' type animal.");
		_strategies = strategies;
	}

	@Override
	protected Animal create_instance(JSONObject data) {
		if (data.length() > 3)
			throw new IllegalArgumentException("Unrecognized 'data': " + data.toString());

		Vector2D position;
		SelectionStrategy mate_strategy, hunting_strategy;
		if (data.has("mate_strategy"))
			mate_strategy = _strategies.create_instance(data.getJSONObject("mate_strategy"));
		else
			mate_strategy = new SelectFirst();

		if (data.has("hunting_strategy"))
			hunting_strategy = _strategies.create_instance(data.getJSONObject("hunting_strategy"));
		else
			hunting_strategy = new SelectFirst();

		JSONObject pos = data.has("pos") ? data.getJSONObject("pos") : new JSONObject();

		if (data.has("pos")) {
			if (!pos.has("x_range") || !pos.has("y_range") || pos.length() > 2)
				throw new IllegalArgumentException("Unrecognized 'pos': " + pos.toString());

			JSONArray x = pos.getJSONArray("x_range");
			JSONArray y = pos.getJSONArray("y_range");
			double x_1 = x.getDouble(0), x_2 = x.getDouble(1);
			double y_1 = y.getDouble(0), y_2 = y.getDouble(1);

			double x_pos = Utils._rand.nextDouble(x_1, x_2);
			double y_pos = Utils._rand.nextDouble(y_1, y_2);
			position = new Vector2D(x_pos, y_pos);
		} else
			position = null;

		return new Wolf(mate_strategy, hunting_strategy, position);
	}

	@Override
	protected void fill_in_data(JSONObject o) {
		o.put("mate_strategy", new JSONObject());
		o.put("hunting_strategy", new JSONObject());
		JSONObject pos = new JSONObject();
		pos.put("x_range", "[ 100.0, 200.0 ]");
		pos.put("y_range", "[ 100.0, 200.0 ");
		o.put("pos", pos);
	}

}
