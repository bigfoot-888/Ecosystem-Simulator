package simulator.factories;

import org.json.JSONObject;
import simulator.model.DefaultRegion;

import simulator.model.Region;

public class DefaultRegionBuilder extends Builder<Region> {

	public DefaultRegionBuilder() {
		super("default", "Builds a 'Default' type region.");
	}

	@Override
	protected Region create_instance(JSONObject data) {
		if (data.length() != 0)
			throw new IllegalArgumentException("Unrecognized 'data': " + data.toString());
		return new DefaultRegion();
	}

}
