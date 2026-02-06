package simulator.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;

import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import simulator.control.Controller;

@SuppressWarnings("serial")
public class MainWindow extends JFrame {

	private Controller _ctrl;
	
	public MainWindow (Controller ctrl){
		super("[ECOSYSTEM SIMULATOR]");
		_ctrl = ctrl;
		initGUI();
	}
	private void initGUI() {
		JPanel mainPanel = new JPanel(new BorderLayout());
		setContentPane(mainPanel);
	
	// Create ControlPanel and add it in PAGE_START of mainPanel
		ControlPanel controlPanel = new ControlPanel(_ctrl);
		mainPanel.add(controlPanel, BorderLayout.PAGE_START);
		
	// Create StatusBar and add it to PAGE_END of mainPanel	
		StatusBar statusBar = new StatusBar(_ctrl);
		mainPanel.add(statusBar, BorderLayout.PAGE_END);
		
	// Definition of the table panel (uses a vertical BoxLayout)
		JPanel contentPanel = new JPanel();
		contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
		mainPanel.add(contentPanel, BorderLayout.CENTER);
	
	// Create the species table and add it to contentPanel
		InfoTable species_table = new InfoTable("Species", new SpeciesTableModel(_ctrl));
		species_table.setPreferredSize(new Dimension(500, 250));
		contentPanel.add(species_table);
		
	// Use setPreferredSize(new Dimension(500, 250)) to set its size
		
	// Create the region table
		InfoTable regions_table = new InfoTable("Regions", new RegionsTableModel(_ctrl));
		regions_table.setPreferredSize(new Dimension(500, 250));
		contentPanel.add(regions_table);
		
	// Use setPreferredSize(new Dimension(500, 250)) to set its size
		
	// Call ViewUtils.quit(MainWindow.this) in the method windowClosing
	// addWindowListener(...);
		addWindowListener(new WindowListener() {
			@Override
			public void windowClosing(WindowEvent e) {
				ViewUtils.quit(MainWindow.this);
			}
			@Override
			public void windowOpened(WindowEvent e) {}
			@Override
			public void windowClosed(WindowEvent e) {}
			@Override
			public void windowIconified(WindowEvent e) {}
			@Override
			public void windowDeiconified(WindowEvent e) {}
			@Override
			public void windowActivated(WindowEvent e) {}
			@Override
			public void windowDeactivated(WindowEvent e) {}
		});

		setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
		pack();
		setVisible(true);
	}
}
