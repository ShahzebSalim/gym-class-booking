# Gym Class Booking

[![Java CI with Maven in Linux](https://github.com/ShahzebSalim/gym-class-booking/actions/workflows/maven.yml/badge.svg)](https://github.com/ShahzebSalim/gym-class-booking/actions/workflows/maven.yml)
[![Coverage Status](https://coveralls.io/repos/github/ShahzebSalim/gym-class-booking/badge.svg?branch=main)](https://coveralls.io/github/ShahzebSalim/gym-class-booking?branch=main)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=ShahzebSalim_gym-class-booking&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=ShahzebSalim_gym-class-booking)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=ShahzebSalim_gym-class-booking&metric=coverage)](https://sonarcloud.io/summary/new_code?id=ShahzebSalim_gym-class-booking)
[![Code Smells](https://sonarcloud.io/api/project_badges/measure?project=ShahzebSalim_gym-class-booking&metric=code_smells)](https://sonarcloud.io/summary/new_code?id=ShahzebSalim_gym-class-booking)
[![Duplicated Lines (%)](https://sonarcloud.io/api/project_badges/measure?project=ShahzebSalim_gym-class-booking&metric=duplicated_lines_density)](https://sonarcloud.io/summary/new_code?id=ShahzebSalim_gym-class-booking)
[![Technical Debt](https://sonarcloud.io/api/project_badges/measure?project=ShahzebSalim_gym-class-booking&metric=sqale_index)](https://sonarcloud.io/summary/new_code?id=ShahzebSalim_gym-class-booking)

Automated Software Testing project (Università degli Studi di Firenze): a Java Swing application to manage gym members and book them onto fitness classes, using MySQL with JPA/Hibernate.

## Building and testing

Requirements: Java 17, Docker and a graphical desktop (for the GUI tests).

    ./mvnw -f gym-aggregator/pom.xml clean verify

## Importing into Eclipse

Use File > Import > Maven > Existing Maven Projects, select the folder of the cloned repository and import all the projects. Avoid "Existing Projects into Workspace": in a new workspace it can report errors in `gym-app` until the projects are rebuilt.

## Running the application

Choose a database password and set it in the terminal that you use for the following commands:

    export DB_PASSWORD=choose-a-password

Then build, start the database and run the application:

    ./mvnw -f gym-aggregator/pom.xml clean package -DskipTests
    docker compose up -d
    java -jar gym-app/target/gym-app-0.0.1-SNAPSHOT-jar-with-dependencies.jar --db-password="$DB_PASSWORD"

Options (all but the password have defaults): `--mysql-host` (localhost), `--mysql-port` (3306), `--db-name` (gym), `--db-user` (gym), `--db-password`. Run with `--help` to list them.

Stop the database with `docker compose down` (data is kept in the `gym-data` volume; `docker compose down -v` deletes it). Docker Compose needs `DB_PASSWORD` to be set for these commands too. The password is stored in the volume when it is first created, so changing it later requires `docker compose down -v`.
