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
        // asks continuously until valid input is given
        String location;
        String[] locationData;
        try {
            while (true) {
                location = IO.readln("Enter location (City):\n");
                locationData = getCoordinates(location);
                if (!locationData[0].equals("-1")) {    // able to send api call and get coordinates back
                    break;
                } else {
                    IO.println("Invalid city");
                }
            }
        } catch (RuntimeException e) {      // api call failed for some reason outside of invalid input
            IO.println("Could not get location data.");
            return;
        }
        double[] coordinates = new double[] {Double.parseDouble(locationData[0]), Double.parseDouble(locationData[1])};
        String country = locationData[2];
        location = locationData[3];

        // take in time period
        // asks continuously until valid input is given
        String timePeriod;
        int startTime;
        int endTime;
        while (true) {
            try {       // makes sure numbers were given
                timePeriod = IO.readln("Enter time period (hours 00-23):\n");
                String[] hours = timePeriod.split("-");
                startTime = Integer.parseInt((hours[0].trim()));
                endTime = Integer.parseInt((hours[1].trim()));
                if (endTime >= startTime && startTime >= 0 && startTime <= 23 && endTime <= 23) {   // make sure numbers are in given range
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
        } catch (RuntimeException e) {      // api call failed for some reason outside of invalid input
            IO.println("Could not get weather data.");
            return;
        }

        // output average temperature
        IO.println(String.format("%s, %s: Average Temperature over %d-%d: %.2f Fahrenheit", location, country, startTime, endTime, averageTemperature));

        // output recommended clothing level for given average temperature
        if (averageTemperature >= 80) {
            IO.println("Very warm. Recommended to wear breathable clothing such as a t-shirt and shorts.");
        } else if (averageTemperature >= 65) {
            IO.println("Pretty chilly. Recommended to wear long sleeves and pants, but not too warm.");
        } else if (averageTemperature >= 50) {
            IO.println("Getting cold. Recommended to wear warm clothes such as hoodies or heavy sweaters with thicker pants.");
        } else if (averageTemperature > 32) {
            IO.println("Very cold but not freezing. Recommended to start layering or wear very thick clothes.");
        } else {
            IO.println("Officially freezing. Recommended to layer warm clothes. A beanie and gloves are also appropriate.");
        }

        // get highest chance of rain
        double highestRainChance;
        try {
            highestRainChance = getRainChance(coordinates, startTime, endTime);
        } catch (RuntimeException e) {      // api call failed for some reason outside of invalid input
            IO.println("Could not get rain data.");
            return;
        }

        // output the highest chance of rain
        IO.println(String.format("Highest Chance of Rain: %.0f%%", (highestRainChance)));
        // if there is at least a 40% chance that it will rain in a given hour, it would be wise to bring an umbrella
        if (highestRainChance >= 40) {
            IO.println("You should probably bring an umbrella");
        } else {
            IO.println("An umbrella is probably not needed");
        }
    }

    // takes in the city and outputs the json representation of the data
    // send to extractCoordinates to get [latitude, longitude, country, city]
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

    // takes in the json representation of a location and extracts the [latitude, longitude, country, city]
    // returns [-1] if the input was invalid
    public static String[] extractCoordinates(String text) {
        try {
            JsonObject json = JsonParser.parseString(text).getAsJsonObject();

            if (!json.has("results")) {
                return new String[] {"-1"};
            }

            JsonArray results = json.getAsJsonArray("results");
            String latitude = results.get(0).getAsJsonObject().get("latitude").getAsString();
            String longitude = results.get(0).getAsJsonObject().get("longitude").getAsString();
            String country = results.get(0).getAsJsonObject().get("country").getAsString();
            String city = results.get(0).getAsJsonObject().get("name").getAsString();

            return new String[]{latitude, longitude, country, city};
        } catch (Exception e) {
            throw new RuntimeException();
        }
    }

    // returns the latitude, longitude, and country of the given city
    public static String[] getCoordinates(String city) throws Exception {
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

    // returns the highest chance of rain at the given coordinates and in the given time period
    public static double getRainChance(double[] coordinates, int start, int end) throws Exception {
        try {
            String url = "https://api.open-meteo.com/v1/forecast?latitude=" + coordinates[0] + "&longitude=" + coordinates[1] + "&hourly=precipitation_probability&forecast_days=1&timezone=auto";

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder(URI.create(url)).build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            String text = response.body();

            JsonObject json = JsonParser.parseString(text).getAsJsonObject();
            JsonArray tempArray = json.getAsJsonObject("hourly").getAsJsonArray("precipitation_probability");

            double[] rainChances = new double[tempArray.size()];
            for (int i = 0; i < tempArray.size(); i++) {
                rainChances[i] = tempArray.get(i).getAsDouble();
            }

            double highest = 0;
            for (int i = start; i <= end; i++) {
                if (rainChances[i] > highest) {
                    highest = rainChances[i];
                }
            }
            return highest;
        } catch (Exception e) {
            throw new RuntimeException();
        }
    }

}

