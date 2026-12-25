# InterviewPrep

Review the NeetCode 150 with spaced repetition. Runs only on your computer.

## What it does

- **Today:** overdue reviews, today's reviews and one new problem, in priority order. Once you've finished them all, it suggests the next one.
- **Problem:** first you guess the pattern and complexity, then you log how it went. The correct answers appear only after saving. You can undo the last attempt.
- **Problems:** all 150 in their original order, with search, filters, and links to LeetCode and the NeetCode video. The pattern isn't shown.
- **Patterns:** 18 cards with signals, the core idea, a template and tips in Java.
- **Interview:** Spring Boot applications with a web interface, each with a ticket, a difficulty level and an AI assistant. Code, terminals, preview and tests on a single page, with a timer.
- **Progress:** problems done and solid, correct guesses, most frequent mistakes, results by pattern.
- **Backup:** export and import all your progress, including interview submissions.

## Getting started

You need Node.js 20.19 or later.

For the interviews you also need:

- a JDK 21 or later (`java -version`);
- Claude Code, signed in with your subscription (`claude auth status --text`).

```
npm install     # the first time and after every update
npm run dev     # every time you use it
```

It opens at http://localhost:5173.

## Your data

Your progress is stored in `dati/progressi.json`. The file is created on the first save.

To make a backup, just copy that file, or use the Backup page.

The `dati` folder and the copies exported from the Backup page are excluded from Git.

## Interview

1. Open Interview from the menu and press Start. The app copies the project into `interview/lavoro` and starts the timer.
2. Read the README.
3. Start the backend and frontend in the two terminals, using the commands in the README, and look at the problem in Preview.
4. Fix the code, ask the assistant, run the tests.
5. Press Submit. If all the original tests pass, your time is saved in `dati/interview.json`.

- The assistant knows which files and functions exist and who calls whom. It reads the code only of files you've opened (the last 7) and files you mention with @ (up to 3). It doesn't modify anything.
- If you ask which files an action goes through, it answers only with files and functions. To learn how a part works, open or mention its file.
- File and function names, the code it reads and the last 200 lines of the terminal are sent to the chatbot.

## Rules

| How you solved it | Next time |
| --- | --- |
| New, on your own | in 3 days |
| Review, on your own | next interval: 1, 3, 7, 21, 45 days, then always 45 |
| With help or after reading the solution | the next day, starting over |
| On your own, before it was due | nothing changes |

Pattern and complexity guesses, right or wrong, never change the date.

## Where to make changes

```
src/data/        problemi.json   the 150 problems, with the answers: beware of spoilers
                 pattern.ts      the 18 cards in Java
                 etichette.ts    error categories and list of complexities
src/logica/      the rules, with no UI: applicaEsito, listaDiOggi, confrontaIpotesi
src/db/          in-memory progress, undo, backup
server/          reads and writes dati/progressi.json
server/interview/  files, terminals, tests, submission and assistant (its rules are in assistente.ts)
interview/sfide/   the starter projects for the interviews
src/schermate/   the pages
src/stile.css    colors and fonts
tests/           npm test
```