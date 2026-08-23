package com.mayank;

import org.neo4j.driver.AuthTokens;
import org.neo4j.driver.Driver;
import org.neo4j.driver.GraphDatabase;
import org.neo4j.driver.Session;
import org.neo4j.driver.Record;

public class App {

    public static void main(String[] args) {

        String uri = System.getenv("COGNODB_URI");
        String username = System.getenv("COGNODB_USERNAME");
        String password = System.getenv("COGNODB_PASSWORD");

        if (uri == null || username == null || password == null) {
            System.out.println("Database environment variables are missing.");
            return;
        }

        try (Driver driver = GraphDatabase.driver(
                uri,
                AuthTokens.basic(username, password))) {

            driver.verifyConnectivity();

            System.out.println("Connected to CognosDB!");

            try (Session session = driver.session()) {

                String cypher = """
                    MATCH (d:Developer)-[:WORKED_ON]->(p:Project)
                    WHERE d.name = $developerName
                    RETURN d.name AS developer,
                           p.name AS project
                    ORDER BY project
                    """;

                var result = session.run(
                        cypher,
                        java.util.Map.of("developerName", "Mayank")
                );

                while (result.hasNext()) {
                    Record record = result.next();

                    System.out.println(
                            record.get("developer").asString()
                            + " -> "
                            + record.get("project").asString()
                    );
                }
            }

        } catch (Exception e) {
            System.out.println("Database connection failed.");
            e.printStackTrace();
        }
    }
}