# Weather-App

An app that prompts the user for a city anywhere in the world and a time period and outputs the average temperature, a clothing level recommendation, and the highest chance of rain during that time period.

## The Problem
Looking at hourly temperatures through Google can be helpful but confusing. You have to look at each individual temperature for every hour that you will be outside and decide how you should dress. This project aims to simplify this process by averaging the temperature and telling you what type of clothes to wear.

## How It Works
The program prompts the user for any city in the world along with an hourly time period. The program then gathers the forecasted weather data in the city over the time period for the current day in the city's time zone. Then, it outputs the average temperature over the given time period, a recommendation of the clothing level to wear, the highest chance that it will rain, and a recommendation for if you should bring an umbrella or not.
\
\
![System diagram](docs/FlowChart.png)
Editable source: [FlowChart.drawio](docs/FlowChart.drawio.xml)

## Tech Stack
Language: Java\
Tools: Open-Meteo (Weather API), HttpClient (Library), Gson (JSON parser)\
Data Storage: No persistent data storage.\
Output: Plain text

# Instructions to Run Program

## Requirements
1. Meant to be run on Windows

2. JDK 25 
    - Download - https://www.oracle.com/java/technologies/downloads/
   
3. Git
    - Download - https://git-scm.com/install/

## Steps
1. Clone repository and cd into it
    ```
    git clone https://github.com/KodaGolden/Weather-App
   ```
   ```
   cd Weather-App
   ```

2. Compile code
    ```
    javac -cp lib/gson-2.13.2.jar -d out src/Main.java
   ```

3. Run
    ```
   java -cp "out;lib/gson-2.13.2.jar" Main
   ```

4. Follow prompts
\
\
   Enter location (City):\
   West Lafayette\
   Enter time period (hours 00-23):\
   9-17\
   West Lafayette, United States: Average Temperature over 9-17: 43.83 Fahrenheit\
   Very cold but not freezing. Recommended to start layering or wear very thick clothes.\
   Highest Chance of Rain: 97%\
   You should probably bring an umbrella
\
\
![docs/img.png](docs/img.png)

# Roadmap
- [x] Retrieve user input
- [x] Call API to gather weather data
- [x] Output the average temperature
- [x] Give clothing level recommendation
- [x] Give chance of rain
- [ ] Implement a feedback system for clothing level recommendations
- [ ] Let the user set a default location
- [ ] Retrieve humidity to affect the clothing recommendation

# Demo
https://youtu.be/kdNpo5ppyto