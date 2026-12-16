import java.util.*;

public class DataParser {
	private ArrayList<String> list = new ArrayList<String>();
	
	public DataParser(String fileName) {
		// read from the classpath so it also works from inside a jar
		Scanner scan = new Scanner(DataParser.class.getResourceAsStream("/" + fileName));
		while(scan.hasNextLine()) {
			list.add(scan.nextLine());
		}
		scan.close();
	}

	public ArrayList<String> GetList() {
		return list;
	}
}

