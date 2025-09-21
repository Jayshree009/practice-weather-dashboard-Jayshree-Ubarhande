package org.example;

import java.util.Scanner;

public class Main {
    private static String capitalize(String s) {
        if (s == null || s.isBlank()) return s;
        return s.substring(0,1).toUpperCase() + s.substring(1);
    }

    public static void main(String[] args) {
        String apiKey = System.getenv("OWM_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            System.err.println("Missing API key. Set env var OWM_API_KEY.");
            return;
        }

        WeatherClient client = new WeatherClient(apiKey);
        Scanner in = new Scanner(System.in);

        String[] cities = {"St. Louis", "New York", "San Francisco"};
        String units = "metric"; // toggle between "metric" (°C) and "imperial" (°F)

        while (true) {
            System.out.println("\n==== Morning Weather Dashboard ====");
            for (int i = 0; i < cities.length; i++) {
                System.out.printf("%d) %s%n", i + 1, cities[i]);
            }
            System.out.printf("%d) Enter a different city%n", cities.length + 1);
            System.out.printf("%d) Toggle units (current: %s)%n", cities.length + 2, units);
            System.out.printf("%d) Quit%n", cities.length + 3);
            System.out.print("Choose an option: ");

            String choiceStr = in.nextLine().trim();
            int choice;
            try {
                choice = Integer.parseInt(choiceStr);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                continue;
            }

            if (choice == cities.length + 3) {
                System.out.println("Goodbye!");
                break;
            } else if (choice == cities.length + 2) {
                units = units.equals("metric") ? "imperial" : "metric";
                System.out.println("Units set to: " + units);
                continue;
            }

            String city;
            if (choice == cities.length + 1) {
                System.out.print("Enter city name: ");
                city = in.nextLine().trim();
                if (city.isBlank()) {
                    System.out.println("City cannot be blank.");
                    continue;
                }
            } else if (choice >= 1 && choice <= cities.length) {
                city = cities[choice - 1];
            } else {
                System.out.println("Invalid choice.");
                continue;
            }

            var result = client.getCurrentWeather(city, units);
            if (result.isEmpty()) {
                System.out.println("Could not fetch weather (check city name or API key).");
                continue;
            }

            Weather w = result.get();
            System.out.printf("%n-- %s, %s --%n", w.city(), w.country());
            System.out.printf("Temperature: %s%n", w.tempWithUnit());
            System.out.printf("Conditions : %s%n", capitalize(w.description()));
            System.out.printf("Humidity   : %d%%%n", w.humidity());
        }
    }
}
