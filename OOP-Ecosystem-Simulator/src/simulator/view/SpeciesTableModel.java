package simulator.view;

import simulator.model.State;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.swing.table.AbstractTableModel;

import simulator.control.Controller;
import simulator.model.AnimalInfo;
import simulator.model.EcoSysObserver;
import simulator.model.MapInfo;
import simulator.model.RegionInfo;

public class SpeciesTableModel extends AbstractTableModel implements EcoSysObserver {

	// definir atributos necesarios
	
	private String[] columnNames;
	private Map<String, HashMap<String, Integer>> rowData;

	
	public SpeciesTableModel(Controller ctrl) {
	// inicializar estructuras de datos correspondientes
		rowData = new HashMap<>();
		columnNames = new String[State.values().length + 1];
		int i = 1;
		columnNames[0] = "Species";
		for (State s : State.values()) {
			columnNames[i] = String.valueOf(s);
			i++;
		}
		this.fireTableStructureChanged();
	// registrar this como observador
		ctrl.addObserver(this);
	}
	// el resto de métodos van aquí …
	
	@Override
	public String getColumnName(int col){
		if (this.columnNames == null) return "";
		else return this.columnNames[col];
	}

	@Override
	public int getRowCount() {
		if (this.rowData == null) return 0;
		else return this.rowData.size();
	}

	@Override
	public int getColumnCount() {
		return columnNames.length;
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
		Iterator<String> it = rowData.keySet().iterator();
		String species;
		int i = 1;
		while (it.hasNext() && i != rowIndex + 1) {
			i++;
			it.next();
		}
		species = it.next();
		if (columnIndex == 0)
			return species;
		else {
			return rowData.get(species).get(State.values()[columnIndex-1].toString());
		}
	}

	@Override
	public void onRegister(double time, MapInfo map, List<AnimalInfo> animals) {
		for (AnimalInfo a : animals) {
			if (!rowData.containsKey(a.get_genetic_code())) {
				HashMap<String, Integer> states = new HashMap<String, Integer>();
				for (int i = 0; i < State.values().length; i++) {
					states.put(State.values()[i].toString(), 0);
				}
				rowData.put(a.get_genetic_code(), states);
			}
			updateStates(a);
		}
	}

	@Override
	public void onReset(double time, MapInfo map, List<AnimalInfo> animals) {
		updateAnimals(animals);
	}

	@Override
	public void onAnimalAdded(double time, MapInfo map, List<AnimalInfo> animals, AnimalInfo a) {
		if (!rowData.containsKey(a.get_genetic_code())) {
			HashMap<String, Integer> states = new HashMap<String, Integer>();
			for (int i = 0; i < State.values().length; i++) {
				states.put(State.values()[i].toString(), 0);
			}
			rowData.put(a.get_genetic_code(), states);
		}
		updateStates(a);
	}

	@Override
	public void onRegionSet(int row, int col, MapInfo map, RegionInfo r) {}

	@Override
	public void onAdvance(double time, MapInfo map, List<AnimalInfo> animals, double dt) {
		updateAnimals(animals);
	}
	
	private void updateAnimals(List<AnimalInfo> animals) {
		for(String key : rowData.keySet()) {
			HashMap<String, Integer> states = new HashMap<String, Integer>();
			for (int i = 0; i < State.values().length; i++) {
				states.put(State.values()[i].toString(), 0);
			}
			rowData.put(key, states);
		}
		for (AnimalInfo a : animals) {
			updateStates(a);
		}
	}
	
	private void updateStates(AnimalInfo a) {
		HashMap<String, Integer> states = rowData.get(a.get_genetic_code());
		int abc = states.get(a.get_state().toString()) + 1;
		states.put(a.get_state().toString(), abc);
		rowData.put(a.get_genetic_code(), states);
		this.fireTableDataChanged();
	}

}
