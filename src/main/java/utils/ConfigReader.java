package utils;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
public class ConfigReader {
	private static Properties properties;
	static {
		try {
			FileInputStream file=new FileInputStream(
					System.getProperty("src/test/resources/config.properties");
			properties=new Properties();
			InputStream input=ConfigReader.class.getClassLoader().getResourceAsStream("config.properties");
			properties.load(input);
		}
		catch(IOException e) {
			e.printStackTrace();
		}
	}
	public static String getProperty(String key) {
		return properties.getProperty(key);
	}
}
