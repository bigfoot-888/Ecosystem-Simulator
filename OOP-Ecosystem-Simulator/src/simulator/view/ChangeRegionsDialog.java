package simulator.view;

import javax.swing.table.DefaultTableModel;

import org.json.JSONArray;
import org.json.JSONObject;

import simulator.control.Controller;
import simulator.launcher.Main;
import simulator.model.AnimalInfo;
import simulator.model.EcoSysObserver;
import simulator.model.MapInfo;
import simulator.model.RegionInfo;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.*;

public class ChangeRegionsDialog extends JDialog implements EcoSysObserver{

	private DefaultComboBoxModel<String> _regionsModel;
	private DefaultComboBoxModel<String> _fromRowModel;
	private DefaultComboBoxModel<String> _toRowModel;
	private DefaultComboBoxModel<String> _fromColModel;
	private DefaultComboBoxModel<String> _toColModel;
	private DefaultTableModel _dataTableModel;
	private Controller _ctrl;
	private List<JSONObject> _regionsInfo;
	private String[] _headers = { "Key", "Value", "Description" };
	
	private int _status;
	
	public ChangeRegionsDialog(Controller ctrl) {
		super((Frame)null, true);
		_ctrl = ctrl;
		initGUI();
		ctrl.addObserver(this);
	}
	
	private void initGUI() {
		setTitle("Change Regions");
		JPanel mainPanel = new JPanel();
		mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
		setContentPane(mainPanel);
		
		// crea varios paneles para organizar los componentes visuales en el
		// dialogo, y añadelos al mainpanel. P.ej., uno para el texto de ayuda,
		// uno para la tabla, uno para los combobox, y uno para los botones.
		
		JPanel helpPanel = new JPanel(new BorderLayout()),
			   tablePanel = new JPanel(new BorderLayout()),
			   comboBoxPanel = new JPanel(),
			   buttonsPanel = new JPanel();

		mainPanel.add(helpPanel);
		mainPanel.add(tablePanel);
		mainPanel.add(comboBoxPanel);
		mainPanel.add(buttonsPanel);

		// crear el texto de ayuda que aparece en la parte superior del diálogo y
		// añadirlo al panel correspondiente diálogo (Ver el apartado Figuras)
		
		JLabel helpLabel = new JLabel("<html><p>Select a region type, the rows/cols "
				+ "interval, and provide values for the paramteres"
				+ " in the <b>Value column</b> (default values are used for "
				+ "parameteres with no value).</p></html>");
		helpPanel.add(helpLabel);
		
		// _regionsInfo se usará para establecer la información en la tabla
		
		_regionsInfo = Main._region_factory.get_info(); 
		
		// _dataTableModel es un modelo de tabla que incluye todos los parámetros de la region
		
		_dataTableModel = new DefaultTableModel() {
			@Override
			public boolean isCellEditable(int row, int column) {
				// hacer editable solo la columna 1
				if (column == 1)
					return true;
				return false;
			}
		};
		_dataTableModel.setColumnIdentifiers(_headers);
		
		// crear un JTable que use _dataTableModel, y añadirlo al diálogo
		// _regionsModel es un modelo de combobox que incluye los tipos de regiones
		
		JTable table = new JTable(_dataTableModel);
		tablePanel.add(table);
		tablePanel.add(new JScrollPane(table));
		table.setFillsViewportHeight(true);
		
		_regionsModel = new DefaultComboBoxModel<>();
		
		// añadir la descripción de todas las regiones a _regionsModel, para eso
		// usa la clave “desc” o “type” de los JSONObject en _regionsInfo,
		// ya que estos nos dan información sobre lo que puede crear la factoría.
		
		for (JSONObject o : _regionsInfo) {
			_regionsModel.addElement(o.getString("type"));
		}
		
		// crear un combobox que use _regionsModel y añadirlo al diálogo.
		
		JComboBox<String> box = new JComboBox<String>(_regionsModel);

		JLabel regionType = new JLabel("Region type:");
		comboBoxPanel.add(regionType);
		comboBoxPanel.add(box);
		
		box.addActionListener(new ActionListener() { 
			@Override
			public void actionPerformed(ActionEvent e) {
				_dataTableModel.setRowCount(0);
				JSONObject info = _regionsInfo.get(box.getSelectedIndex());
				JSONObject data = info.getJSONObject("data");
				for (String key : data.keySet()) {
					Object[] r = {key, "", data.get(key)};
					_dataTableModel.addRow(r);
				}
			}
		});
		
		_dataTableModel.setRowCount(0);
		JSONObject info = _regionsInfo.get(box.getSelectedIndex());
		JSONObject data = info.getJSONObject("data");
		for (String key : data.keySet()) {
			Object[] r = {key, "", data.get(key)};
			_dataTableModel.addRow(r);
		}
		
		// crear 4 modelos de combobox para _fromRowModel, _toRowModel,
		// _fromColModel y _toColModel.
		
		_fromRowModel = new DefaultComboBoxModel<>();
		_toRowModel = new DefaultComboBoxModel<>();
		_fromColModel = new DefaultComboBoxModel<>();
		_toColModel = new DefaultComboBoxModel<>();
		
		// crear 4 combobox que usen estos modelos y añadirlos al diálogo.
		
		JComboBox<String> fromRow = new JComboBox<String>(_fromRowModel);
		JComboBox<String> toRow = new JComboBox<String>(_toRowModel);
		JComboBox<String> fromCol = new JComboBox<String>(_fromColModel);
		JComboBox<String> toCol = new JComboBox<String>(_toColModel);
		
		comboBoxPanel.add(new JLabel("Row from/to:"));
		comboBoxPanel.add(fromRow);
		comboBoxPanel.add(toRow);
		
		comboBoxPanel.add(new JLabel("Column from/to:"));
		comboBoxPanel.add(fromCol);
		comboBoxPanel.add(toCol);
		
		// crear los botones OK y Cancel y añadirlos al diálogo.
		
		JButton cancel = new JButton("cancel");
		cancel.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
				_status = 0;
				setVisible(false);
			}
		});
		
		JButton ok = new JButton("ok");
		ok.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
				JSONObject region_data = new JSONObject(getJSON());
				

				String region_type = _regionsInfo.get(box.getSelectedIndex()).getString("type");
				Object row_from = fromRow.getSelectedItem(),
						row_to = toRow.getSelectedItem(),
						col_from = fromCol.getSelectedItem(),
						col_to = toCol.getSelectedItem();
				
				JSONArray row = new JSONArray(), col = new JSONArray();
				
				row.put(row_from);
				row.put(row_to);
				col.put(col_from);
				col.put(col_to);
				
				JSONObject spec = new JSONObject(), region = new JSONObject();
				JSONArray regions = new JSONArray();
				
				spec.put("type", region_type);
				spec.put("data", region_data);
				region.put("row", row);
				region.put("col", col);
				region.put("spec", spec);
				
				regions.put(region);
				JSONObject abc = new JSONObject();
				abc.put("regions", regions);
				try {
					_ctrl.set_regions(abc); 
				}
				catch(Exception e) {
					ViewUtils.showErrorMsg("Error con los datos introducidos.");
				}

				setVisible(false);
				_status = 1;
			}
		});
		
		buttonsPanel.add(cancel);
		buttonsPanel.add(ok);
		
		setPreferredSize(new Dimension(800, 400)); // puedes usar otro tamaño
		pack();
		setResizable(false);
		setVisible(false);
	}
	
	public void open(Frame parent) {
		setLocation(//
				parent.getLocation().x + parent.getWidth() / 2 - getWidth() / 2, //
				parent.getLocation().y + parent.getHeight() / 2 - getHeight() / 2);
		pack();
		setVisible(true);
	}
	// el resto de métodos van aquí…
	
	private String getJSON() {
		StringBuilder s = new StringBuilder();
		s.append('{');
		for (int i = 0; i < _dataTableModel.getRowCount(); i++) {
			String k = _dataTableModel.getValueAt(i, 0).toString();
			String v = _dataTableModel.getValueAt(i, 1).toString();
			if (!v.isEmpty()) {
				s.append('"');
				s.append(k);
				s.append('"');
				s.append(':');
				s.append(v);
				s.append(',');
			}
		}

		if (s.length() > 1)
			s.deleteCharAt(s.length() - 1);
		s.append('}');

		return s.toString();
	}
	
	@Override
	public void onRegister(double time, MapInfo map, List<AnimalInfo> animals) {
		addElements(map);
		
	}
	@Override
	public void onReset(double time, MapInfo map, List<AnimalInfo> animals) {
		_fromRowModel.removeAllElements();
		_toRowModel.removeAllElements();
		_fromColModel.removeAllElements();
		_fromColModel.removeAllElements();
		
		addElements(map);
	}
	
	private void addElements(MapInfo map) {
		for (int i = 0; i < map.get_rows(); i++) {
			_fromRowModel.addElement(String.valueOf(i));
			_toRowModel.addElement(String.valueOf(i));
		}
		for (int i = 0; i < map.get_cols(); i++) {
			_fromColModel.addElement(String.valueOf(i));
			_toColModel.addElement(String.valueOf(i));
		}
	}
	
	@Override
	public void onAnimalAdded(double time, MapInfo map, List<AnimalInfo> animals, AnimalInfo a) {}
	@Override
	public void onRegionSet(int row, int col, MapInfo map, RegionInfo r) {}
	@Override
	public void onAdvance(double time, MapInfo map, List<AnimalInfo> animals, double dt) {}

}
