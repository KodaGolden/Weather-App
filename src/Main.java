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

        // take in location and convert it to latitude and longitude coordinates
        String location;
        double[] coordinates;
        try {
            while (true) {
                location = IO.readln("Enter location (City):\n");
                coordinates = getCoordinates(location);
                if (coordinates[0] != -1) {
                    break;
                } else {
                    IO.println("Invalid city");
                }
            }
        } catch (RuntimeException e) {
            IO.println("Could not get location data.");
            return;
        }

        // take in time period
        String timePeriod;
        int startTime;
        int endTime;
        while (true) {
            try {
                timePeriod = IO.readln("Enter time period (hours 00-23):\n");
                String[] hours = timePeriod.split("-");
                startTime = Integer.parseInt((hours[0].trim()));
                endTime = Integer.parseInt((hours[1].trim()));
                if (endTime >= startTime && startTime >= 0 && startTime <= 23 && endTime <= 23) {
                    break;
                } else {
                    IO.println("Invalid time period");
                }
            } catch (Exception e) {
                IO.println("Invalid time period");
            }
        }


        // make api calls and calculate the average temperature
        double averageTemperature;
        try {
            averageTemperature = getAverageTemperature(coordinates, startTime, endTime);
        } catch (RuntimeException e) {
            IO.println("Could not get weather data.");
            return;
        }

        // output average temperature
        IO.println(String.format("%.2f", averageTemperature));


    }

    // takes in the city and outputs the json representation of the data
    // send to extractCoordinates to get [latitude, longitude]
    public static String getLocationJSON(String city) throws Exception {
        try {
            city = city.replace(" ", "+");
            String url = "https://geocoding-api.open-meteo.com/v1/search?name=" + city + "&count=10&language=en&format=json";

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder(URI.create(url)).build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            return response.body();
        } catch (Exception e) {
            throw new RuntimeException();
        }
    }

    // takes in the json representation of a location and extracts the [latitude, longitude]
    public static double[] extractCoordinates(String text) {
        try {
            JsonObject json = JsonParser.parseString(text).getAsJsonObject();

            if (!json.has("results")) {
                return new double[] {-1};
            }

            JsonArray results = json.getAsJsonArray("results");
            double latitude = results.get(0).getAsJsonObject().get("latitude").getAsDouble();
            double longitude = results.get(0).getAsJsonObject().get("longitude").getAsDouble();

            return new double[]{latitude, longitude};
        } catch (Exception e) {
            throw new RuntimeException();
        }
    }

    // outputs the latitude and longitude coordinates of the given city
    public static double[] getCoordinates(String city) throws Exception {
        return extractCoordinates(getLocationJSON(city));
    }

    // takes in coordinates and outputs the json representation of the location's weather over the 24 hour time period
    // send to extractTemperatures to extract the hourly temperatures into an array
    public static String getTemperatureJSON(double[] coordinates) throws Exception {
        try {
            String url = "https://api.open-meteo.com/v1/forecast?latitude=" + coordinates[0] + "&longitude=" + coordinates[1] + "&hourly=temperature_2m&temperature_unit=fahrenheit&forecast_days=1&timezone=auto";

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder(URI.create(url)).build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            return response.body();
        } catch (Exception e) {
            throw new RuntimeException();
        }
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

