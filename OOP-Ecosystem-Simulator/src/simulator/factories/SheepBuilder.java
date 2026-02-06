package simulator.factories;

import simulator.model.Animal;
import simulator.model.Sheep;
import simulator.misc.Utils;
import simulator.misc.Vector2D;
import simulator.model.SelectionStrategy;

import org.json.JSONArray;
import org.json.JSONObject;
import simulator.model.SelectFirst;

public class SheepBuilder extends Builder<Animal> {

	Factory<SelectionStrategy> _strategy;

	public SheepBuilder(Factory<SelectionStrategy> strategy) {
		super("sheep", "Builds a 'Sheep' type animal.");
		_strategy = strategy;
	}

	@Override
	protected Animal create_instance(JSONObject data) {
		if (data.length() > 3)
			throw new IllegalArgumentException("Unrecognized 'data': " + data.toString());

		Vector2D position;
		SelectionStrategy mate_strategy, danger_strategy;
		if (data.has("mate_strategy"))
			mate_strategy = _strategy.create_instance(data.getJSONObject("mate_strategy"));
		else
			mate_strategy = new SelectFirst();

		if (data.has("danger_strategy"))
			danger_strategy = _strategy.create_instance(data.getJSONObject("danger_strategy"));
		else
			danger_strategy = new SelectFirst();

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

		return new Sheep(mate_strategy, danger_strategy, position);
	}

	@Override
	protected void fill_in_data(JSONObject o) {
		o.put("mate_strategy", new JSONObject());
		o.put("danger_strategy", new JSONObject());
		JSONObject pos = new JSONObject();
		pos.put("x_range", "[ 100.0, 200.0 ]");
		pos.put("y_range", "[ 100.0, 200.0 ]");
		o.put("pos", pos);
	}

}
