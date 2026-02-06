package simulator.control;

import java.io.OutputStream;
import java.io.PrintStream;

import simulator.misc.Utils;
import simulator.misc.Vector2D;
import simulator.model.*;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import simulator.view.SimpleObjectViewer;
import simulator.view.SimpleObjectViewer.ObjInfo;

public class Controller {

	Simulator _sim;

	public Controller(Simulator sim) {
		_sim = sim;
	}

	public void load_data(JSONObject data) {
		set_regions(data);
		JSONArray animals = data.getJSONArray("animals");
		JSONObject animal = new JSONObject();
		
		for (int i = 0; i < animals.length(); i++) {
			animal = animals.getJSONObject(i);
			for (int c = 0; c < animal.getInt("amount"); c++) {
				_sim.add_animal(animal.getJSONObject("spec"));
			}
		}
	}

	public void run(double t, double dt, boolean sv, OutputStream out) {

		MapInfo m = _sim.get_map_info();
		
		SimpleObjectViewer view = null;
		if (sv) {
			view = new SimpleObjectViewer("[ECOSYSTEM]", m.get_width(), m.get_height(), m.get_cols(), m.get_rows());
			view.update(to_animals_info(_sim.get_animals()), _sim.get_time(), dt);
		}
		JSONObject init_state = new JSONObject();
		init_state = _sim.as_JSON();
		while (_sim.get_time() < t) {
			_sim.advance(dt);
			if (sv)
				view.update(to_animals_info(_sim.get_animals()), _sim.get_time(), dt);
		}
		if (sv)
			view.close();

		JSONObject final_state = new JSONObject();
		final_state = _sim.as_JSON();

		JSONObject state = new JSONObject();
		state.put("in", init_state);
		state.put("out", final_state);
		PrintStream p = new PrintStream(out);
		p.println(state.toString(2));
	}

	private List<ObjInfo> to_animals_info(List<? extends AnimalInfo> animals) {
		List<ObjInfo> ol = new ArrayList<>(animals.size());
		for (AnimalInfo a : animals)
			ol.add(new ObjInfo(a.get_genetic_code(), (int) a.get_position().getX(), (int) a.get_position().getY(),
					(int) Math.round(a.get_age()) + 2));
		return ol;
	}
	
	
	public void reset(int cols, int rows, int width, int height) {
		_sim.reset(cols, rows, width, height);
	}
	
	public void set_regions(JSONObject rs) {
		JSONArray regions = rs.has("regions") ? rs.getJSONArray("regions") : null,
				  row = new JSONArray(),
				  col = new JSONArray();
		JSONObject region = new JSONObject();
		if (regions != null) {
			for (int i = 0; i < regions.length(); i++) {
				region = regions.getJSONObject(i);
				row = region.getJSONArray("row");
				col = region.getJSONArray("col");
				for (int r_i = row.getInt(0); r_i <= row.getInt(1); r_i++) {
					for (int c_i = col.getInt(0); c_i <= col.getInt(1); c_i++) {
						_sim.set_region(r_i, c_i, region.getJSONObject("spec"));
					}
				}
			}
		}
	}
	
	public void advance(double dt) {
		_sim.advance(dt);
	}
	
	public void addObserver(EcoSysObserver o) {
		_sim.addObserver(o);
	}
	
	public void removeObserver(EcoSysObserver o) {
		_sim.removeObserver(o);
	}

}
