# TEVTA Skill-to-Industry Demand Matching System

To run the project, open a terminal in the project directory and execute `mvn clean compile exec:java`. The project will compile and launch automatically. Ignore the `.bat` file; use the Maven command instead.

## Design Patterns

- **Strategy Pattern:** Used for interchangeable skill extraction and recommendation strategies.
- **Factory Method Pattern:** Used to create the selected extraction and recommendation strategies.
- **Repository Pattern:** Used to separate database operations from business logic.
- **Observer Pattern:** Used to notify the interface and CSV exporter when a gap analysis is completed.
---
- **if you want to see the code open `src/main/java`.**
- **the demo video is available in the folder `DEMO_VIDEO`**