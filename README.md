# FualFit

FualFit is the second website I've built. It's a fitness tracker where you can log what you eat and see how many calories you've had so far today.

## Why I built it

It's pretty easy to remember what you had for breakfast, lunch and dinner. But what about the snack you had in between or the drink you picked up on the way home?

I wanted a place where I could quickly log what I ate throughout the day. That way, by the time I sat down for dinner, I wouldn't have to remember everything I ate and add up the calories in my head. I also wanted to better understand what I'm putting into my body, the nutritional value of the foods I eat, and how my eating habits might affect my health in the long run.
## What you can do so far

- Create a free account so you can come back to today's food log later.
- Enter a food and its calories to update your daily total.
- Delete an entry if you make a mistake, and your total updates automatically.
- See an estimate of how many calories you need each day to maintain your current weight.

## How I built it

After building my first website, Daydial, I wanted to try using Java for the backend of my next project. With the help of Claude AI, I built FualFit using Java and Spring Boot to manage user accounts and food entries, PostgreSQL to store the data, and HTML, CSS, and JavaScript for everything you see and interact with on the website.

## What's next

I'm still working on FualFit. I'd like to add workout tracking, sync step counts and show your progress over time with charts.

One feature I'd really like to try building is a way to take a picture of your meal and get a calorie estimate. Right now, you have to look up the calories yourself and enter them manually.

---

<details>
<summary>Run FualFit locally or deploy it on Render</summary>

### Run locally

Install JDK 25, Maven 3.9 and PostgreSQL. With PostgreSQL running and a local role that can create databases, run these commands from the project folder.

```sh
createdb fualfit
mvn spring-boot:run
```

Open [localhost:8080](http://localhost:8080). FualFit creates the tables on startup. It uses your operating system username and a blank database password by default. If needed, set `DB_USER` and `DB_PASSWORD` in your shell or IDE before starting the app.

### Deploy on Render

1. Check that `Dockerfile`, `render.yaml`, `pom.xml` and `src/` are at the top level of your GitHub repository.
2. Create a separate PostgreSQL database for FualFit. If you're using [Neon](https://console.neon.tech/), choose **Connect** and copy the full `postgresql://` connection string, including its SSL options.
3. In [Render](https://dashboard.render.com/), select **New → Blueprint** and connect the repository.
4. Paste the connection string into the value field for `DATABASE_URL`. Keep it private and out of GitHub.
5. Review the plan and deploy. Once the service is live, open its URL and add a sample food. Sign out and back in to check that the entry was saved.

</details>
