package simulator.factories;

import org.json.JSONObject;

import simulator.model.SelectYoungest;
import simulator.model.SelectionStrategy;

public class SelectYoungestBuilder extends Builder<SelectionStrategy> {

	public SelectYoungestBuilder() {
		super("youngest", "Builds a SelectYoungest strategy");
	}

	@Override
	protected SelectionStrategy create_instance(JSONObject data) {
		if (data != null)
			throw new IllegalArgumentException("Unrecognized 'data': " + data.toString());
		return new SelectYoungest();
	}

}
