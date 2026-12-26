# Blossom E-commerce Backend

The API of an online shop. It manages products, users and orders.

It uses Java 25, Spring Boot 4, Spring Security with JWT, Spring Data JPA (Hibernate) and PostgreSQL 18.

The web application is in another repository: [blossom-ecommerce-frontend](https://github.com/whymvm/blossom-ecommerce-frontend).

## Contents

- [What it does](#what-it-does)
- [Run it on your computer](#run-it-on-your-computer)
- [Create the first admin](#create-the-first-admin)
- [Try the API with Swagger](#try-the-api-with-swagger)
- [Endpoints](#endpoints)
- [Errors](#errors)
- [Tests](#tests)
- [Project structure](#project-structure)
- [Design decisions](#design-decisions)
- [Challenges](#challenges)
- [Known limits](#known-limits)

## What it does

- Everyone can see the products and search them by name, category and price.
- A new user can sign up and sign in.
- A signed-in user can create orders and see their own orders.
- An admin can add, change and delete products.

## Run it on your computer

You need:

- Java 25
- Docker, and it must be running. The API uses it to start PostgreSQL.
- Ports 8080 and 5432 must be free.

You do not need to install Maven. The project has its own copy, `./mvnw`.

**1. Get the code**

```bash
git clone https://github.com/whymvm/blossom-ecommerce-backend.git
cd blossom-ecommerce-backend
```

**2. Create your settings file**

```bash
cp .env.example .env
```

Open `.env` and fill in the values:

| Name | What it is |
| --- | --- |
| `JWT_SECRET` | Signs the tokens. It needs 32 characters or more. The API does not start without it. |
| `ADMIN_EMAIL` | The email of the first admin. |
| `ADMIN_PASSWORD` | The password of the first admin. It needs 8 characters or more. |

This command creates a good value for `JWT_SECRET`:

```bash
openssl rand -base64 32
```

Git ignores the `.env` file, so your secrets stay on your computer.

**3. Start the API**

```bash
./mvnw spring-boot:run
```

This command starts PostgreSQL first, and then the API. The API creates the tables. It is ready at `http://localhost:8080`.

**4. Check that it works**

```bash
curl http://localhost:8080/api/v1/products
```

The answer is a list of products. The first time, the list is empty: `[]`.

## Create the first admin

Sign up creates only customers. To create the first admin, start the API one time, so that the tables exist. Then run this command in another terminal:

```bash
docker compose run --rm seed-admin
```

It uses `ADMIN_EMAIL` and `ADMIN_PASSWORD` from your `.env` file. At the end, it shows the email and the role of the admin. If it shows no rows, check these two values.

## Try the API with Swagger

Start the API and open [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html). Swagger shows all the endpoints, and you can try them there.

Some endpoints have a lock. They need a token:

1. Create a user with `POST /api/v1/auth/sign-up`, or use the admin.
2. Send the email and the password to `POST /api/v1/auth/sign-in`.
3. Copy the `accessToken` from the answer.
4. Click **Authorize**, paste the token and confirm.

The token works for 1 hour.

## Endpoints

| Method | Path | What it does | Who can use it |
| --- | --- | --- | --- |
| `POST` | `/api/v1/auth/sign-up` | Create a customer | Everyone |
| `POST` | `/api/v1/auth/sign-in` | Get a token | Everyone |
| `GET` | `/api/v1/products` | List and search products | Everyone |
| `GET` | `/api/v1/products/{id}` | See one product | Everyone |
| `POST` | `/api/v1/products` | Add a product | Admin |
| `PUT` | `/api/v1/products/{id}` | Change a product | Admin |
| `DELETE` | `/api/v1/products/{id}` | Delete a product | Admin |
| `POST` | `/api/v1/orders` | Create an order | Signed-in user |
| `GET` | `/api/v1/orders` | See your own orders, the newest first | Signed-in user |

**Search products.** The filters are `name`, `category`, `minPrice` and `maxPrice`. You can use all of them, some of them or none.

```bash
curl "http://localhost:8080/api/v1/products?name=lamp&category=HOME&maxPrice=50"
```

The categories are `ELECTRONICS`, `CLOTHING`, `HOME`, `BOOKS` and `SPORTS`.

**Send an order safely.** `POST /api/v1/orders` accepts an optional header, `Idempotency-Key`, with a UUID. If you send the same order again with the same key, the API returns the first order. It does not create a second one.

## Errors

All errors have the same JSON format. The `code` does not change, so a client can use it.

```json
{
  "title": "Not Found",
  "status": 404,
  "detail": "Product 00000000-0000-4000-8000-00000000ffff does not exist",
  "code": "PRODUCT_NOT_FOUND"
}
```

| Status | When |
| --- | --- |
| `400` | The data is not correct. For wrong fields, `errors` has one message for each field. |
| `401` | The email or the password is wrong, or the token is missing or not valid. |
| `403` | The user does not have permission. |
| `404` | The product does not exist. |
| `409` | There is a conflict. For example: not enough stock, or the email is already in use. |
| `422` | The `Idempotency-Key` was used for a different order. |

## Tests

Docker must be running, because the tests use a real PostgreSQL database in a container.

```bash
./mvnw verify
```

This command runs the unit tests and the integration tests. The endpoint tests use MockMvc. The build fails if the tests cover less than 80% of the lines.

The coverage report is in `target/site/jacoco/index.html`.

## Project structure

The code is in `src/main/java/com/blossom/ecommerce`. It has three layers:

| Folder | What is inside |
| --- | --- |
| `domain` | The business rules: users, products, orders and errors. Only plain Java. |
| `application` | The use cases. Each class does one action, for example `CreateOrderUseCase`. |
| `infrastructure` | The code that uses Spring: controllers, database, security and configuration. |

`infrastructure` uses the other two layers. The domain does not know about Spring or the database.

## Design decisions

**The business rules are in the domain.** For example, `Product` checks its own stock and price. We can test these rules without Spring and without a database.

**The repositories are interfaces in the domain.** The classes that use JPA are in `infrastructure`. If we change the database, the business rules stay the same.

**Users have inheritance, in one table.** `Customer` and `Admin` extend `User`. The JPA entities do the same, with `SINGLE_TABLE`. The `role` column says the type of each row. The two types have the same fields, so one table is simple and needs no joins.

**An order item keeps the name and the price of the product.** If the price changes tomorrow, old orders stay the same. For the same reason, you cannot delete a product that is in an order.

**The API is closed by default.** A path with no access rule answers with an error. If someone adds an endpoint and forgets its rule, nobody can use it.

**The user of an order comes from the token.** The request does not have a user id, so a user cannot see or create the orders of another person.

**The first admin comes from Docker, not from the API.** No endpoint can create an admin.

**Passwords are saved with BCrypt.** A wrong email and a wrong password give the same error, so nobody can use sign in to find the emails of other users.

## Challenges

**Two people buy the last unit at the same time.** Each product has a version number (`@Version`). The first order saves the new stock. The second one finds a different version and gets a `409`. The stock and the order are saved in one transaction, so the API saves both or nothing.

**The same order arrives two times.** This can happen when the connection fails and the user tries again. The `Idempotency-Key` header solves it. The database also has a unique rule for the customer and the key, so two equal requests at the same moment create only one order.

**Many orders at the same time blocked each other.** Two orders with the same products could update them in a different sequence, and each one waited for the other (a deadlock). Now Hibernate always updates the products in the same sequence, with `hibernate.order_updates=true`.

**Transactions without Spring in the use cases.** The use cases do not know Spring, but an order needs one transaction. The solution is to put `@Transactional` on the controller method, in the `infrastructure` layer.

## Known limits

- When an admin saves a product, the API replaces all its data, also the stock. If a customer buys the product while the admin has the form open, the admin can save an old stock number. To fix this, the API must also check the version that the admin saw.
- There is no payment. A new order has the status `PENDING`, and no endpoint changes it.
- The product list has no pages. It returns all the products that match the search.
- Hibernate creates and updates the tables (`ddl-auto=update`). This is good for development. For production, a migration tool like Flyway is better.
