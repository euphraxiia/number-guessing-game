## Number Guessing Game

An interactive console number guessing game that shows off Java basics like loops, conditional logic, random numbers, collections and simple algorithms

### How the game works

- **Goal**: guess the hidden number before you run out of attempts  
- **Range**: the range depends on the difficulty you choose  
- **Hints**: after each guess you are told if you are too high or too low and how close you are  
- **Attempts**: each difficulty has a fixed number of attempts  
- **Play again**: you can keep playing new rounds in one session  

### Difficulty levels

- **EASY**: 1–50, 10 attempts  
- **MEDIUM**: 1–100, 7 attempts  
- **HARD**: 1–500, 10 attempts  
- **EXPERT**: 1–1000, 12 attempts  

Each difficulty is an enum value in `Difficulty` and includes the range and attempt limit in one place which keeps the logic tidy

### Features

- **Multiple difficulties** with fixed ranges and attempt limits  
- **Hint system** with a limited number of hints per game  
- **Proximity feedback** (very close, close, far, very far) that scales with the range  
- **Give up option** that reveals the answer  
- **Session statistics** like games played, wins, losses, win rate, average attempts and median attempts  
- **Leaderboard** with the top 10 fastest wins per difficulty, stored on disk  
- **ASCII art** for wins and losses with ANSI colours for feedback  
- **CSV export** of game history for later analysis  

### Loop and logic examples

- **Main menu loop** uses a `while` loop because the menu repeats until you choose to quit  
- **Game attempts** use a `for` loop because the number of attempts is fixed by difficulty  
- **Input validation** uses `do while` so that the player is always asked at least once and re‑asked on invalid input  
- **Nested loops** appear when you move from the main menu into a game and then back to the menu  
- **Loop control** with `break` and `continue` is used when showing the leaderboard and when skipping invalid guesses  

Conditional logic is shown with `if/else` for guess evaluation, `switch` expressions for menu handling and a ternary operator in the hint system

### Random number generation

Random numbers are wrapped in `RandomNumberGenerator` so the game logic can be tested easily

- Uses `java.util.Random` under the hood  
- Produces numbers in an inclusive range `[min, max]`  
- A seeded version is used in tests so the behaviour is repeatable  

### Data structures and algorithms

- **ArrayList** stores the full game history in `StatisticsService`  
- **Arrays** store fixed size leaderboard slots in `LeaderboardService`  
- **Insertion sort** is used to sort the leaderboard by attempts and then by time  
- **Median** is calculated by copying attempts for wins into an array, sorting it and applying standard median logic  
- **Binary search idea** is used to show how many guesses you need in the worst case if you always guess in the middle of the remaining range  

### OOP design

- **`Game`**: core game rules like guess checking, hint limits and proximity  
- **`GameSession`**: one play session including guesses, time taken, hints and achievements  
- **`Player`**: player name and streak tracking  
- **`StatisticsService`**: calculates statistics over all sessions and can export CSV  
- **`LeaderboardService`**: loads, saves and sorts leaderboard entries  
- **`RandomNumberGenerator`**: hides `Random` behind an interface so you can mock it in tests  
- **`InputValidator`** and **`MenuDisplay`**: keep console input and menus separate from the game rules  

Encapsulation is used so fields stay private and public getters are provided where the rest of the code needs to read values

### Setup and running the game

#### Requirements

- Java 17 or newer  
- Maven 3.x  

#### Build and run

From the project root:

```bash
mvn clean package
java -jar target/number-guessing-game-1.0.0.jar
```

Or run the main class directly:

```bash
mvn clean compile exec:java -Dexec.mainClass="com.guessinggame.Main"
```

### Running the tests

The project uses **JUnit 5** and **Mockito** for testing

Run the tests with:

```bash
mvn test
```

This will also create a JaCoCo coverage report under `target/site/jacoco` which you can open in a browser

### Testing highlights

- **Random number tests** check that numbers stay in range and that seeded generators give repeatable results  
- **Input validation tests** cover invalid input, out of range input and command inputs like `h` and `g`  
- **Game logic tests** cover correct guesses, out of range guesses and proximity logic  
- **Statistics tests** cover win rate, average attempts and median attempts for wins  
- **Leaderboard tests** check ordering by attempts and time and that saving to a file works  
- **Game engine tests** drive a whole mini game using a mocked random generator and scripted console input  

These tests exercise the main loop exit conditions, boundary values and key branches so that behaviour is well defined

### Algorithms and strategies

- **Binary search strategy**: the game prints how many guesses you would need in the worst case if you always split the range in half which helps explain why middle guesses are efficient  
- **Mean and median**: statistics use both average attempts and median attempts so you can see how often your games are close to each other  
- **Sorting**: the leaderboard uses insertion sort which is easy to follow and good for small fixed arrays  

### Future ideas

- Add a real multiplayer mode where players take turns guessing  
- Add more detailed achievements and badges  
- Add a config file so you can tune ranges and attempts without changing code  
- Add a simple GUI front end while reusing the same core classes  

