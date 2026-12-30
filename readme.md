# Consortium

A turn based game where players control a consortium of retail corporations to compete for market share.

## Play

Install Java 21 or later:  
https://learn.microsoft.com/en-us/java/openjdk/download#openjdk-2103-lts--see-previous-releases  
Download Latest Jar:  
https://github.com/cliserkad/consortium/releases/latest/download/consortium.jar  
Run the jar from a terminal:

```
java -jar consortium.jar
```

To run the server:

```
java -jar consortium.jar server
```

## Build

Build from source:

```
git clone https://github.com/cliserkad/consortium
cd consortium
mvn clean package
cd target
java -jar consortium.jar
```

`mvn clean package` runs the test suite; see [testing](docs/testing.md).

## Docs

- [Dice](docs/dice.md): how rolls are made, and the range each die covers
- [House rules](docs/house-rules.md): optional rule variations in `game-config.json`, and how to add one
- [Mortgage](docs/mortgage.md): mortgaging and lifting mortgages on streets, railroads and utilities
- [Testing](docs/testing.md): running the suite and writing cases
- [Version info](docs/version-info.md): git and build details compiled into `Version`, and how commit messages are escaped
- [Issues](docs/issues/): known defects, one per file
