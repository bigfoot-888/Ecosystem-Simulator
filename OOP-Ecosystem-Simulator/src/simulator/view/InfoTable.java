package simulator.view;

import java.awt.BorderLayout;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.table.TableModel;

@SuppressWarnings("serial")
public class InfoTable extends JPanel{

	String _title;
	TableModel _tableModel;
	public InfoTable(String title, TableModel tableModel) {
		_title = title;
		_tableModel = tableModel;
		initGUI();
	}
	private void initGUI() {
	// cambiar el layout del panel a BorderLayout()
		this.setLayout(new BorderLayout());
		
	// añadir un borde con título al JPanel, con el texto _title
		Border paneEdge = BorderFactory.createEmptyBorder(0, 10, 10, 10);
		this.setBorder(paneEdge);
		TitledBorder titled;
		titled = BorderFactory.createTitledBorder(_title);
		this.setBorder(titled);

	// añadir un JTable (con barra de desplazamiento vertical) que use
	// _tableModel
		
		JTable table = new JTable(_tableModel);

		this.add(new JScrollPane(table));
		table.setFillsViewportHeight(true);
	}
}
