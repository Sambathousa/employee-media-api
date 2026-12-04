# Employee REST API - Media Management

Spring Boot 3.5, Java 17+, Spring Data JPA, H2.

## Run
    mvn spring-boot:run
    mvn test

## Endpoints
| Method | URL | Purpose | Success |
|---|---|---|---|
| POST | /api/v1/media | Create record (JSON) | 201 |
| GET | /api/v1/media?page=0&size=10&sort=createdAt,desc | List with pagination | 200 |
| GET | /api/v1/media?fileName=photo&contentType=image/png | Search and filter (extra) | 200 |
| GET | /api/v1/media/{id} | Get by ID | 200 |
| PUT | /api/v1/media/{id} | Update | 200 |
| DELETE | /api/v1/media/{id} | Delete | 204 |
| POST | /api/v1/media/upload | Upload a real file (extra) | 201 |
| GET | /api/v1/media/files/{storedName} | Download it (extra) | 200 |

Example body:

    {"fileName":"photo.png","contentType":"image/png","size":1024,"url":"https://example.com/photo.png"}

For uploaded files, update only changes fileName.

## Add to your existing Employee API
1. Copy the folder `src/main/java/com/example/employee/media` into your project.
2. Change `com.example.employee` to your base package in the package and import lines.
3. Add `spring-boot-starter-validation` to your pom.xml (plus web and data-jpa if missing).
4. Copy the "Uploads" and "max-page-size" settings into application.properties. Keep your own database settings.

## Test with Postman
1. Start the app.
2. In Postman: Import -> postman/Media_API.postman_collection.json
3. Run requests 01 to 08 in order.
4. In request 09, open Body and choose a file, then run 09 to 11.

## Note
There is no login or permission check. Add security before putting this online.
