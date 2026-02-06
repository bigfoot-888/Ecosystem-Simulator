package simulator.factories;

import org.json.JSONObject;
import simulator.model.DynamicSupplyRegion;
import simulator.model.Region;

public class DynamicSupplyRegionBuilder extends Builder<Region> {

	public DynamicSupplyRegionBuilder() {
		super("dynamic", "Builds a 'Dynamic' type region.");
	}

	@Override
	protected Region create_instance(JSONObject data) {
		if (data.length() > 2)
			throw new IllegalArgumentException("Unrecognized 'data': " + data.toString());

		return new DynamicSupplyRegion(data.has("food") ? data.getDouble("food") : 1000.0,
				data.has("factor") ? data.getDouble("factor") : 2.0);
	}

	@Override
	protected void fill_in_data(JSONObject o) {
		o.put("factor", "food increase factor (optional, default 2.0)");
		o.put("food", "initial amount of food (optional, default 100.0)");
	}

}
