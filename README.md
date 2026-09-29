# Spring-API

A REST API for managing customers, service addresses, and house-cleaning requests. 
The project is built with Spring Boot and Spring Data JPA, with PostgreSQL configured for the `prod` profile.

## Features

- Create, find, and update customer accounts.
- Add, list, update, and delete customer addresses.
- Create cleaning requests for a customer's address.
- List requests by customer or list all requests.
- Update a request's status or cancel it.
- Check that an address belongs to the selected customer when creating a request.

## Technologies

- Java 21.
- Spring Boot 4.1.1.
- Spring Web MVC.
- Spring Data JPA.
- PostgreSQL.
- H2 (included as a runtime dependency; its sample configuration is currently commented out).
- Maven.

## Requirements

- JDK 21 or higher.
- PostgreSQL for the `prod` profile.

## Configure the database

The production profile reads its database settings from environment variables. 
Create the PostgreSQL database first, then set the variables below. Do not commit database passwords to the repository.

### Windows PowerShell

$env:SPRING_PROFILES_ACTIVE = "prod"
$env:PGHOST = "localhost:5432"
$env:PGDATABASE = "cleaning_service"
$env:PGUSER = "postgres"
$env:PGPASSWORD = "your_local_password"

`application-prod.yml` builds the JDBC URL from `PGHOST` and `PGDATABASE`, and uses `PGUSER` and `PGPASSWORD` for authentication.

## Run the application

From the project directory, run:

### Windows PowerShell

.\mvnw.cmd spring-boot:run

The API uses Spring Boot's default port, `8080`.

## API endpoints

### Users

| Method |           Endpoint           |          Purpose        |
| ------ | ---------------------------- | ----------------------- |
| `POST` | `/users`                     | Create a user           |
| `GET`  | `/users/{id}`                | Find a user by ID       |
| `GET`  | `/users/username/{username}` | Find a user by username |
| `PUT`  | `/users/{id}`                | Update a user           |

### Addresses

|  Method  |               Endpoint             |             Purpose          |
| -------- | ---------------------------------- | ---------------------------- |
| `POST`   | `/addresses/customer/{customerId}` | Add an address to a customer |
| `GET`    | `/addresses/customer/{customerId}` | List a customer's addresses  |
| `PUT`    | `/addresses/{addressId}`           | Update an address            |
| `DELETE` | `/addresses/{addressId}`           | Delete an address            |

### Cleaning requests

|  Method |                          Endpoint                              |                   Purpose                   |
| ------- | -------------------------------------------------------------- | ------------------------------------------- |
| `POST`  | `/cleaning-requests/customer/{customerId}/address/{addressId}` | Create a request for a customer and address |
| `GET`   | `/cleaning-requests/customer/{customerId}`                     | List a customer's requests                  |
| `GET`   | `/cleaning-requests`                                           | List all requests                           |
| `PATCH` | `/cleaning-requests/{requestId}/status/{status}`               | Change a request's status                   |
| `PATCH` | `/cleaning-requests/{requestId}/cancel`                        | Cancel a request                            |

The available request statuses are `PENDING`, `CONFIRMED`, `COMPLETED`, and `CANCELLED`. 
The available frequencies are `WEEKLY`, `BI_WEEKLY`, `MONTHLY`, and `ONE_TIME`.

## Example request bodies

### Create a user — `POST /users`

{
  "username": "jane_doe",
  "password": "YOUR-PASSWORD",
  "firstName": "Jane",
  "lastName": "Doe",
  "email": "jane@example.com",
  "phoneNumber": "555-0100",
  "role": "CUSTOMER",
  "hasPet": false
}

### Create an address — `POST /addresses/customer/{customerId}`

{
  "street": "123 Main Street",
  "city": "Boston",
  "state": "MA",
  "zipCode": "02108"
}

### Create a cleaning request — `POST /cleaning-requests/customer/{customerId}/address/{addressId}`

{
  "frequency": "ONE_TIME",
  "numberOfRooms": 3,
  "numberOfBathrooms": 2,
  "customerMessage": "Please focus on the kitchen.",
  "preferredDate": "2026-10-15"
}

`preferredDate` uses the `YYYY-MM-DD` format. 
The application assigns the customer and address from the URL and defaults a new request to `PENDING`.

## Error responses

The global exception handler returns:

- `404 Not Found` when a requested record does not exist.
- `422 Unprocessable Content` for invalid input or a business-rule violation.
- `500 Internal Server Error` for unexpected errors.

## Project structure

```text
src/main/java/SpringDB/Project/
├── Application.java
├── Controller/       # REST endpoints and exception handling
├── Repository/       # Spring Data JPA database access
├── Service/          # Application operations and business rules
└── model/            # JPA entities and enums

src/main/resources/
├── application.properties
├── application.yml
└── application-prod.yml
```
