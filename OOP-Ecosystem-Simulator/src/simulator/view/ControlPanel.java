package simulator.view;
import java.awt.BorderLayout;

import java.awt.Dimension;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;

import javax.swing.*;

import org.json.JSONObject;
import org.json.JSONTokener;

import simulator.control.Controller;
import simulator.launcher.Main;

@SuppressWarnings("serial")
public class ControlPanel extends JPanel{

	private Controller _ctrl;
	private ChangeRegionsDialog _changeRegionsDialog;
	private JToolBar _toolaBar;
	private JFileChooser _fc;
	private boolean _stopped = true; // used in the run/stop buttons
	private JButton _quitButton;
	
	// Add more attributes here...
	
	private JButton _visorButton;
	private JButton _openFileButton;
	private MapWindow _visor;
	private JButton _changeRegionButton;
	private JButton _playButton;
	private JButton _pauseButton;
	private JSpinner _stepsSpinner;
	private JTextField _dtTextField;
	
	public ControlPanel(Controller ctrl) {
		_ctrl = ctrl;
		initGUI();
	}
	private void initGUI() {
		setLayout(new BorderLayout());
		_toolaBar = new JToolBar();
		add(_toolaBar, BorderLayout.PAGE_START);
		
	// Create the different buttons/attributes and add them to _toolaBar.
	// Every one of them has to have their corresponding tooltip. You can use
	// _toolaBar.addSeparator() to add the vertical separation line
	// between the components that need it.
		
		// File button
		
		_openFileButton = createButton("Load an input file into the simulator", "resources/icons/open.png");
		_openFileButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) { // TODO Exception in File button
				int ret = _fc.showOpenDialog(ViewUtils.getWindow(ControlPanel.this));

				if (ret == JFileChooser.APPROVE_OPTION) {
					File file = _fc.getSelectedFile();
					InputStream is;
					try {
						is = new FileInputStream(file);
						JSONObject jo = new JSONObject(new JSONTokener(is));
						_ctrl.reset(jo.getInt("cols"), jo.getInt("rows"), jo.getInt("width"), jo.getInt("height"));
						_ctrl.load_data(jo);
					} catch (FileNotFoundException e) {
						ViewUtils.showErrorMsg("Error when opening the file.");
					}
				} else {
					System.out.println("load cancelled by user.");
				}
			}
		});
		_toolaBar.add(_openFileButton);
		_toolaBar.addSeparator();
		
		// Visor button
		
		_visorButton = createButton("Map Viewer", "resources/icons/viewer.png");
		_visorButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
				_visor = new MapWindow(new Frame(), _ctrl);
			}
				
		});
		_toolaBar.add(_visorButton);
		
		// Change Regions Button
		
		_changeRegionButton = createButton("Change Regions", "resources/icons/regions.png");
		_changeRegionButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
				_changeRegionsDialog.open(ViewUtils.getWindow(ControlPanel.this));
			}
		});
		_toolaBar.add(_changeRegionButton); // TODO Remember that the instance is only created once in the constructor?
		_toolaBar.addSeparator();
	
		// Play Button
		
		_playButton = createButton("Run the simulator", "resources/icons/run.png");
		_playButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
				_stopped = false;
				switchAllButtons(false);
				try {
					double dt = Double.valueOf(_dtTextField.getText());
					int steps = (Integer)_stepsSpinner.getValue();
					run_sim(steps, dt);
				} catch (IllegalArgumentException e){ 
					ViewUtils.showErrorMsg("Illegal argument in steps/delta time.");
				}
				
			}
		});
		_toolaBar.add(_playButton);
		
		// Pause Button
		
		_pauseButton = createButton("Stop the simulator", "resources/icons/stop.png");
		_pauseButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) { 
				_stopped = true;
				switchAllButtons(true);
			}
		});
		_toolaBar.add(_pauseButton);
		
		// Steps JSpinner
		
		_toolaBar.add(new JLabel(" Steps:"));
		
		_stepsSpinner = new JSpinner(new SpinnerNumberModel(10000, 1, 10000, 100));
		_stepsSpinner.setToolTipText("Simulation steps to run: 1-10000");
		_stepsSpinner.setMaximumSize(new Dimension(80, 40));
		_stepsSpinner.setMinimumSize(new Dimension(80, 40));
		_stepsSpinner.setPreferredSize(new Dimension(80, 40));
		_toolaBar.add(_stepsSpinner);
		
		// Delta Time JTextField
		_toolaBar.add(new JLabel(" Delta-Time:"));
		_dtTextField = new JTextField(Main._delta_time.toString()); 
		_dtTextField.setEditable(true);
		
		_toolaBar.add(_dtTextField);
		
	// Quit Button
		_toolaBar.add(Box.createGlue()); // this aligns the button to the right
		_toolaBar.addSeparator();
		_quitButton = new JButton();
		_quitButton.setToolTipText("Quit");
		_quitButton.setIcon(new ImageIcon("resources/icons/exit.png"));
		_quitButton.addActionListener((e) -> ViewUtils.quit(this));
		_toolaBar.add(_quitButton);
		
	// Inicializar _fc con una instancia de JFileChooser. Para que siempre
	// abre en la carpeta de ejemplos puedes usar:
	//
	// _fc.setCurrentDirectory(new File(System.getProperty("user.dir") + "/resources/examples"));
		
		_fc = new JFileChooser();
		_fc.setCurrentDirectory(new File(System.getProperty("user.dir") + "/resources/examples"));
		
	// Inicializar _changeRegionsDialog con instancias del diálogo de cambio
	// de regiones
		
		_changeRegionsDialog = new ChangeRegionsDialog(_ctrl);
	}
	// el resto de métodos van aquí…
	
	private JButton createButton(String text, String iconPath) {
		JButton button = new JButton();
		button.setToolTipText(text);
		button.setIcon(new ImageIcon(iconPath));
		return button;
	}
	
	private void switchAllButtons(Boolean mode) {
		_visorButton.setEnabled(mode);
		_openFileButton.setEnabled(mode);
		_quitButton.setEnabled(mode);
		_changeRegionButton.setEnabled(mode);
		_playButton.setEnabled(mode);
	}

	private void run_sim(int n, double dt) {
		if (n > 0 && !_stopped) {
			try {
				_ctrl.advance(dt);
				SwingUtilities.invokeLater(() -> run_sim(n - 1, dt));
			} catch (Exception e) {
				// llamar a ViewUtils.showErrorMsg con el mensaje de error
				// que corresponda
				ViewUtils.showErrorMsg("Error durante la ejecución del simulador.");
				// activar todos los botones
				switchAllButtons(true);
				_stopped = true;
			}
		} else {
			// activar todos los botones
			switchAllButtons(true);
			_stopped = true;
		}
	}

}
