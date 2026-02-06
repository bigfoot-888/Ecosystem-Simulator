package simulator.model;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.function.Predicate;
import java.util.Iterator;
import java.util.LinkedList;

import org.json.JSONObject;
import org.json.JSONArray;

public class RegionManager implements AnimalMapView {

	private int _width;
	private int _height;
	private int _cols;
	private int _rows;
	private int _region_width;
	private int _region_height;
	private Region[][] _regions;
	private Map<Animal, Region> _animal_region;

	public RegionManager(int cols, int rows, int width, int height) {
		_width = width;
		_height = height;
		_cols = cols;
		_rows = rows;
		if (_width % _cols != 0 || _height % rows != 0)
			throw new IllegalArgumentException("The width/height is not divisible by the number of cols/rows.");
		_region_width = width / cols;
		_region_height = height / rows;

		_regions = new Region[rows][cols];
		for (int i = 0; i < rows; i++) {
			for (int j = 0; j < cols; j++) {
				_regions[i][j] = new DefaultRegion();
			}
		}
		_animal_region = new HashMap<Animal, Region>();
	}

	@Override
	public int get_cols() {
		return _cols;
	}

	@Override
	public int get_rows() {
		return _rows;
	}

	@Override
	public int get_width() {
		return _width;
	}

	@Override
	public int get_height() {
		return _height;
	}

	@Override
	public int get_region_width() {
		return _region_width;
	}

	@Override
	public int get_region_height() {
		return _region_height;
	}

	void set_region(int row, int col, Region r) {
		Region r1 = _regions[row][col];
		for (Animal a : r1.getAnimals()) {
			r.add_animal(a);
			_animal_region.put(a, r);
		}
		_regions[row][col] = r;
	}

	void register_animal(Animal a) {

		a.init(this);

		double a_y = a.get_position().getY();
		double a_x = a.get_position().getX();

		a_y = a_y / _region_height;
		a_x = a_x / _region_width;
		int col = (int) (a_x);
		int row = (int) (a_y);
		_regions[row][col].add_animal(a);
		_animal_region.put(a, _regions[row][col]);
	}

	void unregister_animal(Animal a) {
		_animal_region.get(a).remove_animal(a);
		_animal_region.remove(a);
	}

	void update_animal_region(Animal a) {
		double a_y = a.get_position().getY();
		double a_x = a.get_position().getX();

		a_y = a_y / _region_height;
		a_x = a_x / _region_width;
		int col = (int) (a_x);
		int row = (int) (a_y);

		if (!_animal_region.get(a).equals(_regions[row][col])) {
			_regions[row][col].add_animal(a);
			_animal_region.get(a).remove_animal(a);
			_animal_region.put(a, _regions[row][col]);
		}
	}

	@Override
	public double get_food(Animal a, double dt) {
		return _animal_region.get(a).get_food(a, dt);
	}

	void update_all_regions(double dt) {
		for (int r = 0; r < _rows; r++) {
			for (int c = 0; c < _cols; c++) {
				_regions[r][c].update(dt);
			}
		}
	}

	@Override
	public List<Animal> get_animals_in_range(Animal e, Predicate<Animal> filter) {
		List<Animal> list = new LinkedList<>();

		double a_y = e.get_position().getY() - e.get_sight_range();
		double a_x = e.get_position().getX() - e.get_sight_range();

		int col = (int) (a_x / _region_width);
		int row = (int) (a_y / _region_height);

		if (col >= _cols)
			col = _cols - 1;
		else if (col < 0)
			col = 0;
		if (row >= _rows)
			row = _rows - 1;
		else if (row < 0)
			row = 0;

		a_y = e.get_position().getY() + e.get_sight_range();
		a_x = e.get_position().getX() + e.get_sight_range();

		int col2 = (int) (a_x / _region_width);
		int row2 = (int) (a_y / _region_height);

		if (col2 >= _cols)
			col2 = _cols - 1;
		else if (col2 < 0)
			col2 = 0;
		if (row2 >= _rows)
			row2 = _rows - 1;
		else if (row2 < 0)
			row2 = 0;

		for (int i = row; i <= row2; i++) {
			for (int j = col; j <= col2; j++) {
				for (Animal a : _regions[i][j].getAnimals()) {
					if (filter.test(a) && a.get_position().distanceTo(e.get_position()) < e.get_sight_range()
							&& !a.equals(e)) { 
						list.add(a);
					}
				}
			}
		}
		return list;
	}

	public JSONObject as_JSON() {
		JSONObject manager = new JSONObject();
		JSONArray regions = new JSONArray();
		for (int r = 0; r < _rows; r++) {
			for (int c = 0; c < _cols; c++) {
				JSONObject region = new JSONObject();
				region.put("row", r);
				region.put("col", c);
				region.put("data", _regions[r][c].as_JSON());
				regions.put(region);
			}
		}
		manager.put("regiones", regions);
		return manager;
	}
	
	public class RegionIterator<T> implements Iterator<RegionData>{
		
		private int xPos;
		private int yPos;
		private Region[][] list;
		private int rows;
		private int cols;
		
		public RegionIterator(Region[][] rd, int r, int c) {
			this.list = rd;
			xPos = 0;
			yPos = 0;
			rows = r;
			cols = c;
		
		}

		@Override
		public boolean hasNext() {
			return ((xPos * yPos) + xPos + yPos + 1) < (rows * cols + 1);
		}

		@Override
		public RegionData next() {
			if (xPos < cols) 
				xPos++;
			else {
				yPos++;
				xPos = 1;
			}
			return new MapInfo.RegionData(xPos-1, yPos, list[yPos][xPos-1]);
		}
		
	}

	@Override 
	public Iterator<RegionData> iterator() {
		return new RegionIterator<RegionData>(_regions, _rows, _cols);
	}

}
