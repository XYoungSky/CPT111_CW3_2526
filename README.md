# CPT111_Coursework3: Movie Recommendation and Tracker

This repository contains the command-line Movie Recommendation and Tracker System developed for CPT111 Coursework 3. The application uses object-oriented Java, CSV file processing, collections, and exception handling to let users manage personal movie data and receive recommendations.

## Coursework Requirements Covered

- User login and logout
- Browse the movie catalogue
- Add movies to and remove movies from a personal watchlist
- View the current watchlist
- Mark movies as watched and automatically remove them from the watchlist
- View and remove entries from viewing history
- Generate a configurable number of movie recommendations
- Load movie and user data from CSV files and save user changes
- Handle invalid menu choices and movie IDs without terminating the program

## Advanced Features

- New user account registration
- Password changes with validation and confirmation
- Four recommendation strategies selectable at runtime:
  1. Preferred genre based on viewing history, ordered by rating
  2. Highest-rated unwatched movies
  3. Most recent unwatched movies, with rating as a tie-breaker
  4. Unwatched movies filtered by a selected genre

Movies already present in the user's watchlist or viewing history are excluded from recommendations.

## Project Structure

```text
.
|-- README.md
|-- .gitignore
|-- src/
|   |-- Main.java
|   |-- Movie.java
|   |-- User.java
|   |-- Watchlist.java
|   |-- History.java
|   |-- RecommendationEngine.java
|   |-- NewUser.java
|   `-- ChangePassword.java
|-- data/
|   |-- movies.csv
|   `-- users.csv
`-- docs/
    `-- CPT111-CW3-2526.pdf
```

## Requirements

- JDK 17 or later
- A terminal or Java-compatible IDE

The application uses only standard Java libraries and does not require an external build tool or third-party dependency.

## Compile and Run

Run all commands from the project root because the application loads its CSV files using paths relative to that directory.

```bash
mkdir -p out
javac -d out src/*.java
java -cp out Main
```

## Example Account

The provided data includes the following account for a quick demonstration:

```text
Username: alice
Password: alice123
```

Additional sample accounts are available in `data/users.csv`. A new account can also be created from the login menu.

## Source Classes

| Class | Responsibility |
| --- | --- |
| `Main` | Starts the application and coordinates menus and user actions. |
| `Movie` | Loads and represents movie records and displays the catalogue. |
| `User` | Authenticates users and loads their stored watchlist and history. |
| `Watchlist` | Manages and persists a user's watchlist. |
| `History` | Manages viewing history, watch dates, and related persistence. |
| `RecommendationEngine` | Filters and orders movies using the selected recommendation strategy. |
| `NewUser` | Validates registration details and creates user accounts. |
| `ChangePassword` | Validates and persists password changes. |

## Data Files

`data/movies.csv` contains the movie catalogue with the following columns:

```text
id,title,genre,year,rating
```

`data/users.csv` contains user credentials and personal movie data:

```text
username,password,watchlist,history
```

Watchlist entries are separated by semicolons. History entries use the format `movieId@date` and are also separated by semicolons.

The application updates `data/users.csv` when a user registers, changes a password, edits a watchlist, or edits viewing history. Keep a backup if the original sample data must be preserved.

## Coursework Document

The original assignment specification is stored in `docs/CPT111-CW3-2526.pdf`. The separate coursework report should follow the submission and academic-integrity requirements stated in that document.
