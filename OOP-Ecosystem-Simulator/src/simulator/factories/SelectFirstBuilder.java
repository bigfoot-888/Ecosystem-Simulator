package simulator.factories;

import org.json.JSONObject;

import simulator.model.SelectFirst;
import simulator.model.SelectionStrategy;

public class SelectFirstBuilder extends Builder<SelectionStrategy> {

	public SelectFirstBuilder() {
		super("first", "Builds a SelectFirst strategy.");
	}

	@Override
	protected SelectionStrategy create_instance(JSONObject data) {
		if (data != null)
			throw new IllegalArgumentException("Unrecognized 'data': " + data.toString());
		return new SelectFirst();
	}

}
