package simulator.view;

import simulator.control.Controller;
import simulator.model.AnimalInfo;
import simulator.model.EcoSysObserver;
import simulator.model.MapInfo;
import simulator.model.RegionInfo;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.*;

@SuppressWarnings("serial")
public class StatusBar extends JPanel implements EcoSysObserver{

	private double _simTime;
	private int _animalCount;
	private String _simDim;
	
	private JLabel _timeLabel;
	private JLabel _animalCountLabel;
	private JLabel _dimLabel;
	
	public StatusBar(Controller ctrl) {
		initGUI();
		ctrl.addObserver(this);
	}
	private void initGUI() {
		this.setLayout(new FlowLayout(FlowLayout.LEFT));
		this.setBorder(BorderFactory.createBevelBorder(1));
		// Crear varios JLabel para el tiempo, el número de animales, y la
		// dimensión y añadirlos al panel. Puedes utilizar el siguiente código
		// para añadir un separador vertical:
		//
		// JSeparator s = new JSeparator(JSeparator.VERTICAL);
		// s.setPreferredSize(new Dimension(10, 20));
		// this.add(s);
		
		_timeLabel = new JLabel("Time: 0.000");
		this.add(_timeLabel);
		
		JSeparator s = new JSeparator(JSeparator.VERTICAL);
		s.setPreferredSize(new Dimension(10, 20));
		this.add(s);
		
		_animalCountLabel = new JLabel("Total Animals: 0");
		this.add(_animalCountLabel);
		
		JSeparator s2 = new JSeparator(JSeparator.VERTICAL);
		s2.setPreferredSize(new Dimension(10, 20));
		this.add(s2);
		
		_dimLabel = new JLabel("Dimension: " );
		this.add(_dimLabel);
	}
	// TODO el resto de métodos van aquí…
	
	@Override
	public void onRegister(double time, MapInfo map, List<AnimalInfo> animals) {
		String dim = map.get_width() + "x" + map.get_height() + " " + map.get_cols() + "x" + map.get_rows();
		updateLabels(time, animals.size(), dim);
	}
	@Override
	public void onReset(double time, MapInfo map, List<AnimalInfo> animals) {
		String dim = map.get_width() + "x" + map.get_height() + " " + map.get_cols() + "x" + map.get_rows();
		updateLabels(time, animals.size(), dim);
		
	} 
	@Override
	public void onAnimalAdded(double time, MapInfo map, List<AnimalInfo> animals, AnimalInfo a) {
		String dim = map.get_width() + "x" + map.get_height() + " " + map.get_cols() + "x" + map.get_rows();
		updateLabels(time, animals.size(), dim);
	}
	@Override
	public void onRegionSet(int row, int col, MapInfo map, RegionInfo r) {
		String dim = map.get_width() + "x" + map.get_height() + " " + map.get_cols() + "x" + map.get_rows();
		updateLabels(_simTime, _animalCount, dim);
	}
	@Override
	public void onAdvance(double time, MapInfo map, List<AnimalInfo> animals, double dt) {
		String dim = map.get_width() + "x" + map.get_height() + " " + map.get_cols() + "x" + map.get_rows();
		updateLabels(time, animals.size(), dim);

	}
	
	private void updateLabels(double time, int animals, String dim) {
		_simTime = time;
		_animalCount = animals;
		_simDim = dim;
		String t = String.format("Time: %.3f", _simTime);
		_timeLabel.setText(t);
		_dimLabel.setText("Dimension: " + _simDim);
		_animalCountLabel.setText("Total Animals: " + _animalCount);
	}
}
