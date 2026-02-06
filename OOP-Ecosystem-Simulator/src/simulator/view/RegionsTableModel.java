package simulator.view;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;

import simulator.control.Controller;
import simulator.model.AnimalInfo;
import simulator.model.Diet;
import simulator.model.EcoSysObserver;
import simulator.model.MapInfo;
import simulator.model.RegionInfo;

public class RegionsTableModel extends AbstractTableModel implements EcoSysObserver{

	// definir atributos necesarios
	
	private String[] columnNames;
	private List<ArrayList<Object>> rowData;
	
	
	public RegionsTableModel(Controller ctrl) {
	// inicializar estructuras de datos correspondientes
		columnNames = new String[3 + Diet.values().length];
		columnNames[0] = "Row";
		columnNames[1] = "Col";
		columnNames[2] = "Desc.";
		for (int i = 3; i < columnNames.length; i++) {
			columnNames[i] = Diet.values()[i-3].toString();
		}
		rowData = new LinkedList<>();
	// registrar this como observador
		ctrl.addObserver(this);
	}
	// el resto de métodos van aquí…

	@Override
	public int getRowCount() {
		return rowData.size();
	}
	
	@Override
	public String getColumnName(int col){
		if (this.columnNames == null) return "";
		else return this.columnNames[col];
	}

	@Override
	public int getColumnCount() {
		return columnNames.length;
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
		return rowData.get(rowIndex).get(columnIndex);
	}

	@Override
	public void onRegister(double time, MapInfo map, List<AnimalInfo> animals) {
		updateRegions(map);
	}

	@Override
	public void onReset(double time, MapInfo map, List<AnimalInfo> animals) {
		updateRegions(map);
	}

	@Override
	public void onAnimalAdded(double time, MapInfo map, List<AnimalInfo> animals, AnimalInfo a) {}

	@Override
	public void onRegionSet(int row, int col, MapInfo map, RegionInfo r) {
		updateRegions(map);
	}

	@Override
	public void onAdvance(double time, MapInfo map, List<AnimalInfo> animals, double dt) {
		updateRegions(map);
	}
	
	private void updateRegions(MapInfo map) {
		rowData = new LinkedList<>();
		Iterator<MapInfo.RegionData> it = map.iterator();
		while (it.hasNext()) {
			MapInfo.RegionData rd = it.next(); 
			ArrayList<Object> a = new ArrayList<>(columnNames.length);
			a.add(rd.row());
			a.add(rd.col());
			a.add(rd.r().toString());
			
			List<AnimalInfo> ai = rd.r().getAnimalsInfo();
			ArrayList<Integer> numForDiet = new ArrayList<>(columnNames.length - 3);
			for (int q = 0; q < columnNames.length-3; q++) {
				numForDiet.add(q, 0);
			}
			Diet[] diets = Diet.values();
			for (int i = 0; i < ai.size(); i++) {
				int j = 0;
				Diet diet = ai.get(i).get_diet();
				while (j < diets.length && diet != diets[j]) {
					j++;
				}
				int plus = numForDiet.get(j)+1;
				numForDiet.set(j, plus);
			}
			for (int p = 0; p < columnNames.length-3; p++) {
				a.add(numForDiet.get(p));
			}
			rowData.add(new ArrayList<>(a));
			this.fireTableDataChanged();
		}
	}

}
