package simulator.factories;

import org.json.JSONObject;
import simulator.model.SelectClosest;
import simulator.model.SelectionStrategy;

public class SelectClosestBuilder extends Builder<SelectionStrategy> {

	public SelectClosestBuilder() {
		super("closest", "Builds a SelectClosest strategy");
	}

	@Override
	protected SelectionStrategy create_instance(JSONObject data) {
		if (data != null)
			throw new IllegalArgumentException("Unrecognized 'data': " + data.toString());
		return new SelectClosest();
	}

}
