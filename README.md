# Wiki Application - BIT235 Assessment 2 Part B

**Student:** Wu Kailong (S1580792), Class IT1
**Web master:** Wu Kailong (S1580792)

A Spring Boot MVC wiki built on the Part A login. Visitors can read articles and
categories; a signed-in administrator can create, edit and delete articles and
create categories.

## Running the project

Requirements: JDK 11 or newer and Maven (or the Maven wrapper of your IDE).

```bash
mvn spring-boot:run
```

or build the jar once and run it:

```bash
mvn package
java -jar target/wiki-application-1.0.0.jar
```

Then open <http://localhost:8080>.

If port 8080 is already taken on your machine, pick another free port, for
example `java -jar target/wiki-application-1.0.0.jar --server.port=8099`, and open
<http://localhost:8099> instead.

## Administrator accounts

| Username    | Password | Note                                            |
|-------------|----------|-------------------------------------------------|
| `1`         | `1`      | Test account required by the brief              |
| `wukailong` | `123`    | Personal account carried over from Part A        |

Passwords are stored as BCrypt hashes in the `admins` table; the plain text is
never saved and never compared directly.

## Database

The application uses the H2 in-memory database (`jdbc:h2:mem:wikidb`), so it runs
immediately after extraction with no installation, no credentials and no SQL
script. `DataInitializer` creates the tables' rows on start-up: three categories,
three articles and the two administrator accounts, which makes the application
ready to mark straight away. Because the database lives in memory, every start
returns to this same sample data.

## Project structure

```
src/main/java/com/bit235/wiki
├── WikiApplication.java              entry point
├── config
│   ├── AdminAuthInterceptor.java     session check for /admin/**
│   ├── WebConfig.java                registers the interceptor
│   └── DataInitializer.java          sample data on first start
├── controller
│   ├── HomeController.java           "/" recent articles
│   ├── LoginController.java          /login, /logout
│   ├── ArticleController.java        /articles, /articles/{id}
│   ├── CategoryController.java       /categories, /categories/{id}
│   ├── AdminArticleController.java   article CRUD under /admin
│   └── AdminCategoryController.java  new category under /admin
├── model
│   ├── Admin.java                    account with a hashed password
│   ├── Category.java                 one category, many articles
│   ├── Article.java                  article with preview and date
│   └── CategorySummary.java          category plus its article count
├── repository
│   ├── AdminRepository.java
│   ├── ArticleRepository.java
│   └── CategoryRepository.java
└── service
    ├── AdminService.java             BCrypt hashing and login check
    ├── ArticleService.java           validation and article CRUD
    └── CategoryService.java          validation and category creation

src/main/resources
├── templates
│   ├── fragments/layout.html         header, navigation pane and footer
│   ├── login.html, home.html, articles.html, article.html
│   ├── categories.html, category.html
│   └── admin/articles.html, admin/article-form.html,
│       admin/article-delete.html, admin/category-form.html
└── static
    ├── css/style.css                 one external stylesheet
    ├── js/validation.js              client side form checks
    └── images/wiki-logo.png          logo used in the header
```

## Features against the brief

* Navigation pane with Home, Articles, Categories and Admin on every page, plus
  Log out once a user is signed in.
* Home page previews the five newest articles (140 characters) with Read more.
* Single article page with the creation date and a category link.
* Admin area behind a session check; visitors without a session are redirected to
  the login page.
* Complete article CRUD: list, create, edit, delete with a confirmation page.
* Category creation from the admin console.
* BCrypt password hashing and server side validation mirrored by HTML and
  JavaScript validation.
* Thymeleaf fragments for the header, the navigation and the footer.
* Fifteen JUnit tests covering login, hashing, article and category validation.

## Tests

```bash
mvn test
```

`AdminServiceTest` covers hashing and the login check, `ArticleServiceTest` covers
article validation, creation, update and the preview, and `CategoryServiceTest`
covers name validation and duplicate detection.
