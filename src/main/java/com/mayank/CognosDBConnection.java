package com.mayank;

import org.neo4j.driver.*;

public class CognosDBConnection {

    public static void main(String[] args) {

        String uri = "bolt+s://db-7606fc97.bravo.databases.cognodb.com";
        String username = "cognodb";
        String password = "83c2dfa3250abcda6d6d3b725573db50";

        try (Driver driver = GraphDatabase.driver(
                uri,
                AuthTokens.basic(username, password))) {

            driver.verifyConnectivity();

            System.out.println("Connected to CognosDB successfully!");

            try (Session session = driver.session()) {

                Result result = session.run(
                    "MATCH (d:Developer) RETURN d.id AS id, d.name AS name, d.role AS role"
                );

                while (result.hasNext()) {

                    org.neo4j.driver.Record record = result.next();

                    System.out.println(
                        "ID: " + record.get("id").asString()
                        + ", Name: " + record.get("name").asString()
                        + ", Role: " + record.get("role").asString()
                    );
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}