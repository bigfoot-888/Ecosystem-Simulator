package simulator.launcher;

import java.io.File;

import java.util.ArrayList;
import java.util.List;

import javax.swing.SwingUtilities;

import simulator.model.*;
import simulator.view.MainWindow;
import simulator.factories.*;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import simulator.control.Controller;
import simulator.misc.Utils;

public class Main {

	private enum ExecMode {
		BATCH("batch", "Batch mode"), GUI("gui", "Graphical User Interface mode");

		private String _tag;
		private String _desc;

		private ExecMode(String modeTag, String modeDesc) {
			_tag = modeTag;
			_desc = modeDesc;
		}

		public String get_tag() {
			return _tag;
		}

		public String get_desc() {
			return _desc;
		}
	}

	// default values for some parameters
	//
	private final static Double _default_time = 10.0; // in seconds
	private final static Double _default_delta_time = 0.03;

	// some attributes to stores values corresponding to command-line parameters
	//
	private static Double _time = null;
	public static Double _delta_time = null;
	private static String _in_file = null;
	private static String _out_file = null;
	private static ExecMode _mode = ExecMode.GUI;
	private static Boolean _sv = false;

	private static void parse_args(String[] args) {

		// define the valid command line options
		//
		Options cmdLineOptions = build_options();

		// parse the command line as provided in args
		//
		CommandLineParser parser = new DefaultParser();
		try {
			CommandLine line = parser.parse(cmdLineOptions, args);
			parse_help_option(line, cmdLineOptions);
			parse_mode_option(line);
			parse_in_file_option(line);
			parse_time_option(line);
			parse_delta_time_option(line);
			parse_sv_option(line);
			parse_out_file_option(line);

			// if there are some remaining arguments, then something wrong is
			// provided in the command line!
			//
			String[] remaining = line.getArgs();
			if (remaining.length > 0) {
				String error = "Illegal arguments:";
				for (String o : remaining)
					error += (" " + o);
				throw new ParseException(error);
			}

		} catch (ParseException e) {
			System.err.println(e.getLocalizedMessage());
			System.exit(1);
		}

	}

	private static Options build_options() {
		Options cmdLineOptions = new Options();

		// help
		cmdLineOptions.addOption(Option.builder("h").longOpt("help").desc("Print this message.").build());

		// input file
		cmdLineOptions
				.addOption(Option.builder("i").longOpt("input").hasArg().desc("Initial configuration file.").build());

		// steps
		cmdLineOptions.addOption(Option.builder("t").longOpt("time").hasArg()
				.desc("An real number representing the total simulation time in seconds. Default value: "
						+ _default_time + ".")
				.build());

		// delta time
		cmdLineOptions.addOption(Option.builder("dt").longOpt("delta-time").hasArg()
				.desc("A double representing actual time, in seconds, per simulationstep. Default value: "
						+ _default_delta_time + ".")
				.build());

		// output file
		cmdLineOptions.addOption(
				Option.builder("o").longOpt("output").hasArg().desc("Output file, where output is written").build());

		// simple viewer
		cmdLineOptions.addOption(
				Option.builder("sv").longOpt("simple-viewer").desc("Show the viewer window in console mode.").build());
		
		// mode
		
		cmdLineOptions.addOption(
				Option.builder("m").longOpt("mode").hasArg().desc("Execution Mode. Possible values: '" + ExecMode.BATCH._tag +
						"' (" + ExecMode.BATCH._desc + ", '" + ExecMode.GUI._tag + "' (" + ExecMode.GUI._desc + ").").build());

		return cmdLineOptions;
	}
	
	private static void parse_mode_option(CommandLine line) throws ParseException {
		if (line.hasOption("m")) {
			String mode = line.getOptionValue("m");
			if (mode.equals("batch")) {
				_mode = ExecMode.BATCH;
			}
			else if (!mode.equals("gui")) {
				throw new ParseException("Unrecognized mode.");
			}
		}
	}

	private static void parse_help_option(CommandLine line, Options cmdLineOptions) {
		if (line.hasOption("h")) {
			HelpFormatter formatter = new HelpFormatter();
			formatter.printHelp(Main.class.getCanonicalName(), cmdLineOptions, true);
			System.exit(0);
		}
	}

	private static void parse_sv_option(CommandLine line) {
		if (line.hasOption("sv")) {
			_sv = true;
		}
	}

	private static void parse_in_file_option(CommandLine line) throws ParseException {
		_in_file = line.getOptionValue("i");
		if (_mode == ExecMode.BATCH && _in_file == null) {
			throw new ParseException("In batch mode an input configuration file is required");
		}
	}

	private static void parse_out_file_option(CommandLine line) throws ParseException {
		_out_file = line.getOptionValue("o");
		if (_mode == ExecMode.BATCH && _out_file == null) {
			throw new ParseException("In batch mode an output configuration file is required");
		}
	}

	private static void parse_time_option(CommandLine line) throws ParseException {
		String t = line.getOptionValue("t", _default_time.toString());
		try {
			_time = Double.parseDouble(t);
			assert (_time >= 0);
		} catch (Exception e) {
			throw new ParseException("Invalid value for time: " + t);
		}
	}

	private static void parse_delta_time_option(CommandLine line) throws ParseException {
		String dt = line.getOptionValue("dt", _default_delta_time.toString());
		try {
			_delta_time = Double.parseDouble(dt);
			assert (_delta_time >= 0);
		} catch (Exception e) {
			throw new ParseException("Invalid value for delta time: " + dt);
		}
	}

	public static Factory<Animal> _animal_factory;
	public static Factory<Region> _region_factory;

	private static void init_factories() {
		List<Builder<SelectionStrategy>> selection_strategy_builders = new ArrayList<>();
		selection_strategy_builders.add(new SelectFirstBuilder());
		selection_strategy_builders.add(new SelectClosestBuilder());
		selection_strategy_builders.add(new SelectYoungestBuilder());
		Factory<SelectionStrategy> selection_strategy_factory = new BuilderBasedFactory<SelectionStrategy>(
				selection_strategy_builders);

		List<Builder<Animal>> animal_builders = new ArrayList<>();
		animal_builders.add(new SheepBuilder(selection_strategy_factory));
		animal_builders.add(new WolfBuilder(selection_strategy_factory));
		Factory<Animal> animal_factory = new BuilderBasedFactory<Animal>(animal_builders);
		_animal_factory = animal_factory;

		List<Builder<Region>> region_builders = new ArrayList<>();
		region_builders.add(new DefaultRegionBuilder());
		region_builders.add(new DynamicSupplyRegionBuilder());
		Factory<Region> region_factory = new BuilderBasedFactory<Region>(region_builders);
		_region_factory = region_factory;
	}

	private static JSONObject load_JSON_file(InputStream in) {
		return new JSONObject(new JSONTokener(in));
	}

	private static void start_batch_mode() throws Exception { // start_batch_mode
		InputStream is = new FileInputStream(new File(_in_file));
		File output = new File(_out_file);
		OutputStream out = new FileOutputStream(output);
		JSONObject jo = new JSONObject(new JSONTokener(is));
		init_factories();
		Simulator sim = new Simulator(jo.getInt("cols"), jo.getInt("rows"), jo.getInt("width"), jo.getInt("height"),
				_animal_factory, _region_factory);
		Controller c = new Controller(sim);
		c.load_data(jo);
		c.run(_time, _delta_time, _sv, out);
		out.close();
	}

	private static void start_GUI_mode() throws Exception {
		Simulator sim;
		Controller c;
		init_factories();
		JSONObject jo;
		if (_in_file != null) {
			InputStream is = new FileInputStream(new File(_in_file));
			jo = load_JSON_file(is);
		}
		else {
			jo = new JSONObject();
			JSONObject s = new JSONObject(), w = new JSONObject(), s_spec = new JSONObject(),
					w_spec = new JSONObject(), s_data = new JSONObject(), w_data = new JSONObject(),
					s_ms = new JSONObject(), s_ds = new JSONObject(), w_ms = new JSONObject(), w_hs = new JSONObject();
			s.put("amount", 200);
			s_ms.put("type", "youngest");
			s_ds.put("type", "closest");
			s_data.put("mate_strategy", s_ms);
			s_data.put("danger_strategy", s_ds);
			s_spec.put("type", "sheep");
			s_spec.put("data", s_data);
			s.put("spec", s_spec);
			
			w.put("amount", 50);
			w_ms.put("type", "youngest");
			w_hs.put("type", "closest");
			w_data.put("mate_strategy", w_ms);
			w_data.put("hunt_strategy", w_hs);
			w_spec.put("type", "wolf");
			w_spec.put("data", w_data);
			w.put("spec", w_spec);

			JSONArray animals = new JSONArray();
			animals.put(s);
			animals.put(w);
			
			jo.put("width", 800);
			jo.put("height", 600);
			jo.put("cols", 20);
			jo.put("rows", 15);
			jo.put("animals", animals);
		}
		
		sim = new Simulator(jo.getInt("cols"), jo.getInt("rows"), jo.getInt("width"), jo.getInt("height"),
				_animal_factory, _region_factory);
		c = new Controller(sim);
		c.load_data(jo);
		SwingUtilities.invokeAndWait(() -> new MainWindow(c));
	}

	private static void start(String[] args) throws Exception {
		parse_args(args);
		switch (_mode) {
		case BATCH:
			start_batch_mode();
			break;
		case GUI:
			start_GUI_mode();
			break;
		}
	}

	public static void main(String[] args) {
		Utils._rand.setSeed(2147483647l);
		try {
			start(args);
		} catch (Exception e) {
			System.err.println("Something went wrong ...");
			System.err.println();
			e.printStackTrace();
		}
	}
}
