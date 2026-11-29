import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;

public class Main {
    public static void main(String[] args) throws Exception {

        IO.println("Welcome to the average temperature calculator!");

        // take in location
        // need to verify location
        String location = IO.readln("Enter location (City):\n");

        // convert location to latitude and longitude coordinates
        double[] coordinates = getCoordinates(location);

        // take in time period
        // need to make sure given in proper format
        String timePeriod = IO.readln("Enter time period (hours 00-24):\n");

        // extract time period
        // need to make sure times are valid numbers and time period is valid
        String[] hours = timePeriod.split("-");
        int startTime = Integer.parseInt((hours[0]));
        int endTime = Integer.parseInt((hours[1]));

        // make api calls and calculate the average temperature
        double averageTemperature = getAverageTemperature(coordinates, startTime, endTime);

        // output average temperature
        IO.println(String.format("%.2f", averageTemperature));


    }

    // takes in the city and outputs the json representation of the data
    // send to extractCoordinates to get [latitude, longitude]
    public static String getLocationJSON(String city) throws Exception {
        city  = city.replace(" ", "+");
        String url = "https://geocoding-api.open-meteo.com/v1/search?name=" + city + "&count=10&language=en&format=json";

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        return response.body();
    }

    // takes in the json representation of a location and extracts the [latitude, longitude]
    public static double[] extractCoordinates(String text) {
        JsonObject json = JsonParser.parseString(text).getAsJsonObject();
        JsonArray results = json.getAsJsonArray("results");
        double latitude = results.get(0).getAsJsonObject().get("latitude").getAsDouble();
        double longitude = results.get(0).getAsJsonObject().get("longitude").getAsDouble();

        return new double[] {latitude, longitude};
    }

    // outputs the latitude and longitude coordinates of the given city
    public static double[] getCoordinates(String city) throws Exception {
        return extractCoordinates(getLocationJSON(city));
    }

    // takes in coordinates and outputs the json representation of the location's weather over the 24 hour time period
    // send to extractTemperatures to extract the hourly temperatures into an array
    public static String getTemperatureJSON(double[] coordinates) throws Exception {
        String url = "https://api.open-meteo.com/v1/forecast?latitude=" + coordinates[0] + "&longitude=" + coordinates[1] + "&hourly=temperature_2m&temperature_unit=fahrenheit&forecast_days=1&timezone=auto";

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        return response.body();
    }

    // takes in the json representation of weather data and extracts the hourly temperature readings into an array
    // send to getAverageTemperature to calculate the average temperature over a given time period
    public static double[] extractTemperatures(String text) {
        JsonObject json = JsonParser.parseString(text).getAsJsonObject();
        JsonArray tempArray = json.getAsJsonObject("hourly").getAsJsonArray("temperature_2m");

        double[] temperatures = new double[tempArray.size()];
        for (int i = 0; i < tempArray.size(); i++) {
            temperatures[i] = tempArray.get(i).getAsDouble();
        }


        return temperatures;
    }

    // outputs the average temperature over a given time period in the given location
    public static double getAverageTemperature(double[] coordinates, int start, int end) throws Exception {
        double[] temperatures = extractTemperatures(getTemperatureJSON(coordinates));
        double sum = 0;
        for (int i = start; i <= end; i++) {
            sum += temperatures[i];
        }
        return sum / (end - start + 1);
    }
}

