# OOP Assignment 1 — Wikipedia Console Search (Java 17 + Gson)

A small console app that reads a search term, queries the MediaWiki (Wikipedia) API, prints a numbered list of results, and opens the selected article in the default web browser.

## Requirements
- JDK 17+
- Windows console in UTF-8 (see Run)

## Project Structure

The repository is organized as follows:
src/App.java
libs/gson-2.11.0.jar
docs/oop.png                 # UML class diagram
docs/4351БайрамЭ_Л1.pdf        # Report (PDF)
compile.bat
run.bat
README.md

Note: `out/` contains build outputs and is ignored by Git.

#Build
**Option A — script**
bat
compile.bat

**Option B — manual**
javac -encoding UTF-8 -cp "libs\gson-2.11.0.jar" -d out src\App.java

#Run
**Option A — script**
run.bat

**Option B — manual**
chcp 65001
java -Dfile.encoding=UTF-8 -cp "out;libs\gson-2.11.0.jar" App
