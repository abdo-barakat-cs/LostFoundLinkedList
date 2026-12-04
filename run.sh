#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
mvn clean package
java -jar target/campus-lost-found-1.0.0.jar
