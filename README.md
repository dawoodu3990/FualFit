# FualFit

FualFit is a daily food log for adults. Enter a food and its calories to update today's total. The app also estimates maintenance calories from age, weight, height, sex and activity level.

## What works

- Create an account, log in and log out.
- Add or delete foods and see the daily total change.
- Keep each account's entries separate in PostgreSQL.
- See a maintenance estimate based on the Mifflin–St Jeor equation and an activity multiplier.

The calculator gives a rough estimate. It does not prescribe a calorie target. This project is a demo. Use fictional profile details and sample foods when trying it out.

## How it works

The browser runs plain HTML, CSS and JavaScript. A Java 25 server built with Spring Boot serves both the website and its API. Spring Security handles login sessions, CSRF protection and password hashing with BCrypt. PostgreSQL stores the account details and food entries. The server creates the tables on startup.

## Deploy to Render

1. Put this folder's contents in a GitHub repository. Check that `Dockerfile`, `render.yaml`, `pom.xml` and `src/` appear on its front page.
2. Create a separate PostgreSQL database for FualFit. For example, create a [Neon](https://console.neon.tech/) project and choose **Connect**. Copy the PostgreSQL connection string starting with `postgresql://`, including its SSL options. Keep the string private.
3. On the [Render dashboard](https://dashboard.render.com/), choose **New → Blueprint**, connect this repository and select the branch containing the files. For a private repository, grant Render access to it first.
4. Paste the connection string into the **Value** field for `DATABASE_URL`. Leave out shell commands, quotes and the variable name. Review the free web service configuration before deploying.
5. When Render shows **Live**, open the service's public URL. Create a test account, add a food, sign out and sign back in to verify the saved entry.

If you prefer the manual route, choose **New → Web Service** instead of creating a Blueprint. Select the same repository, Docker, the free instance, an empty root directory and the same `DATABASE_URL` variable. Choose one deployment method.

Never commit a database URL, account password or API key. The example configuration contains no live credentials.

## Run locally

Install JDK 25, Maven 3.9 and PostgreSQL. With a local PostgreSQL role that can create databases, run the following from the project directory.

```sh
createdb fualfit
mvn spring-boot:run
```

Open [localhost:8080](http://localhost:8080). The default database is `fualfit` on localhost port 5432. By default the app uses your operating system username and a blank database password. If your local server requires a password, provide the database credentials through your shell or IDE before starting the app.

| Variable | Purpose |
| --- | --- |
| `DATABASE_URL` | Full PostgreSQL connection string supplied by a database provider |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Alternative local configuration using a JDBC URL and separate credentials |
| `PORT` | HTTP port, defaulting to 8080 |
| `RENDER` | Render sets this to true, enabling secure session cookies |

Use only one database configuration at a time. Supply the variables directly through your shell or hosting dashboard.

## Ideas for later

Workout and step tracking, progress charts, photo-based calorie estimates, step syncing and a test-mode paid plan.
