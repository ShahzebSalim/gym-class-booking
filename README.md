# Gym Class Booking

[![Java CI with Maven in Linux](https://github.com/ShahzebSalim/gym-class-booking/actions/workflows/maven.yml/badge.svg)](https://github.com/ShahzebSalim/gym-class-booking/actions/workflows/maven.yml)
[![Coverage Status](https://coveralls.io/repos/github/ShahzebSalim/gym-class-booking/badge.svg?branch=main)](https://coveralls.io/github/ShahzebSalim/gym-class-booking?branch=main)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=ShahzebSalim_gym-class-booking&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=ShahzebSalim_gym-class-booking)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=ShahzebSalim_gym-class-booking&metric=coverage)](https://sonarcloud.io/summary/new_code?id=ShahzebSalim_gym-class-booking)
[![Code Smells](https://sonarcloud.io/api/project_badges/measure?project=ShahzebSalim_gym-class-booking&metric=code_smells)](https://sonarcloud.io/summary/new_code?id=ShahzebSalim_gym-class-booking)
[![Duplicated Lines (%)](https://sonarcloud.io/api/project_badges/measure?project=ShahzebSalim_gym-class-booking&metric=duplicated_lines_density)](https://sonarcloud.io/summary/new_code?id=ShahzebSalim_gym-class-booking)
[![Technical Debt](https://sonarcloud.io/api/project_badges/measure?project=ShahzebSalim_gym-class-booking&metric=sqale_index)](https://sonarcloud.io/summary/new_code?id=ShahzebSalim_gym-class-booking)

Automated Software Testing project (Università degli Studi di Firenze): a Java Swing application to manage gym members and book them onto fitness classes, using MySQL with JPA/Hibernate.

## Running the application

Requirements: Java 17 and Docker.

    ./mvnw -f gym-aggregator/pom.xml clean package -DskipTests
    docker compose up -d
    java -jar gym-app/target/gym-app-0.0.1-SNAPSHOT-jar-with-dependencies.jar --db-password=gym

Options (all but the password have defaults): `--mysql-host` (localhost), `--mysql-port` (3306), `--db-name` (gym), `--db-user` (gym), `--db-password`. Run with `--help` to list them.

Stop the database with `docker compose down` (data is kept in the `gym-data` volume; `docker compose down -v` deletes it).
