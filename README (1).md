# Olist Delivery Insights Dashboard

A Spring Boot dashboard for analyzing delivery delays and customer satisfaction in the Brazilian Olist marketplace. The application combines Olist e-commerce CSV data and presents KPIs and charts for logistics and product teams.

## Features

- Filter delivered orders by customer state, product category, and purchase month
- View late-delivery share, average delay, average review score, and order count
- Compare late deliveries across states and product categories
- Explore review scores by delivery-delay band
- Track monthly late-delivery trends
- Rank sellers with at least 20 delivered orders

## Technology

- Java 21
- Spring Boot 4.2
- Spring MVC and Thymeleaf
- Spring Data JPA
- H2 database
- OpenCSV
- Chart.js
- Maven

## Dataset

The dashboard uses the **Brazilian E-Commerce Public Dataset by Olist**, available on Kaggle:

- https://www.kaggle.com/datasets/olistbr/brazilian-ecommerce

Download the dataset and place the required CSV files in `src/main/resources/data/`. This directory is ignored by Git.

The dashboard requires:

- `olist_customers_dataset.csv`
- `olist_orders_dataset.csv`
- `olist_order_items_dataset.csv`
- `olist_products_dataset.csv`
- `product_category_name_translation.csv`
- `olist_order_reviews_dataset.csv`

The optional startup importer also reads:

- `olist_order_payments_dataset.csv`

Only orders with status `delivered` and with both delivery and estimated-delivery dates are included in dashboard calculations.

> The Olist dataset is licensed under CC BY-NC-SA 4.0.

## Prerequisites

- JDK 21 or newer
- Internet access for the first Maven dependency download

No separate database installation is required. The application uses a file-based H2 database stored at `./data/olist_db`.

## Getting Started

Clone the repository and enter the project directory:

```bash
git clone https://github.com/Iris-Torres/AI-Project.git
cd AI-Project
```

Add the CSV files listed above to `src/main/resources/data/`, then start the application:

```bash
./mvnw spring-boot:run
```

On Windows:

```powershell
mvnw.cmd spring-boot:run
```

Open <http://localhost:8080/>.

## Dashboard Filters

Use the filter form to narrow the analysis:

- **State:** Customer state
- **Product category:** English product category
- **From:** Earliest purchase month
- **To:** Latest purchase month

Example URL:

```text
http://localhost:8080/?state=SP&category=electronics&from=2017-01&to=2017-12
```

The result page is recalculated for every filter combination.

## Calculation Rules

- An order is **late** when its delivery date is after the estimated-delivery date.
- Delay is calculated using calendar days, without delivery time.
- Category and seller are taken from the first item in an order.
- If an order has several reviews, the average review score is used.
- Categories require at least 30 orders before appearing in the category ranking.
- Sellers require at least 20 orders before appearing in the seller ranking.
- Months with fewer than 30 orders are hidden from the monthly trend.

## Running Tests

```bash
./mvnw test
```

On Windows:

```powershell
mvnw.cmd test
```

The Spring context test uses `OlistCsvImporter`, so its CSV files must be available in `src/main/resources/data/` for the full suite to start. The dashboard statistics tests run independently without the dataset:

```bash
./mvnw -Dtest=DeliveryStatsTest test
```

## Project Structure

```text
src/
  main/
    java/com/seuprojeto/project/
      dashboard/       Dashboard, filtering, CSV aggregation, and statistics
      model/           JPA entities
      repository/      Spring Data repositories
      service/         Olist CSV database importer
    resources/
      application.properties
      templates/dashboard.html
  test/
    java/com/seuprojeto/project/
      dashboard/       Statistics and CSV join tests
```

## Configuration

The default application settings are in `src/main/resources/application.properties`:

```properties
spring.application.name=Project
spring.datasource.url=jdbc:h2:file:./data/olist_db
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
```
