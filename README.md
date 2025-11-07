# Notes App - QoQ Test Project

A RESTful API application for managing everyday notes, built with Spring Boot and MongoDB.

## Technology Stack

- **Backend**: Spring Boot 3.5.7
- **Database**: MongoDB 7.0
- **Build Tool**: Maven
- **Containerization**: Docker & Docker Compose
- **Testing**: JUnit 5, Mockito, Testcontainers
- **Java Version**: 21

## Project Structure

```
notes-app/
├── src/
│   ├── main/
│   │   ├── java/com/qoq/notesapp/
│   │   │   ├── controller/         
│   │   │   ├── dto/            
│   │   │   ├── exception/         
│   │   │   ├── model/              
│   │   │   ├── repository/                
│   │   │   └── service/         
│   │   └── resources/
│   │       └── application.yml    
│   └── test/
│       └── java/com/qoq/notesapp/     # Test Cases
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

## Prerequisites

- Docker Desktop installed
- Docker Compose installed
- Git (to clone the repository)

## How to Run the Application

### Option 1: Using Docker Compose

1. **Clone or navigate to the project directory**
   ```bash
   cd notes-app
   ```

2. **Build and start the application**
   ```bash
   docker-compose up --build
   ```

3. **Wait for the application to start**

   You should see logs indicating:
   ```
   Started NotesApplication in X seconds
   ```

4. **Access the API**

   The application will be available at: `http://localhost:8080`

5. **Stop the application**
   ```bash
   docker-compose down
   ```

   To also remove volumes (database data):
   ```bash
   docker-compose down -v
   ```

### Option 2: Using Maven

1. **Start MongoDB**
   ```bash
   docker run -d -p 27017:27017 --name mongodb mongo:7.0
   ```

2. **Build the application**
   ```bash
   mvn clean package
   ```

3. **Run the application**
   ```bash
   java -jar target/notes-app-1.0.0.jar
   ```

## Testing with cURL

### Create a note

```bash
curl -X POST http://localhost:8080/api/notes \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Shopping List",
    "text": "Buy groceries: milk, eggs, bread",
    "tags": ["PERSONAL"]
  }'
```

### List all notes

```bash
curl http://localhost:8080/api/notes
```

### Get note by ID

```bash
curl http://localhost:8080/api/notes/{note-id}
```

### Get word statistics

```bash
curl http://localhost:8080/api/notes/{note-id}/stats
```

### Update note

```bash
curl -X PUT http://localhost:8080/api/notes/{note-id} \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Updated Shopping List",
    "text": "Buy groceries: milk, eggs, bread, butter",
    "tags": ["PERSONAL", "IMPORTANT"]
  }'
```

### Delete note

```bash
curl -X DELETE http://localhost:8080/api/notes/{note-id}
```

### Filter by tag

```bash
curl "http://localhost:8080/api/notes?tag=BUSINESS&page=0&size=10"
```

## Running Tests

### Run all tests

```bash
mvn test
```

### Run specific test class

```bash
mvn test -Dtest=NoteServiceTest
```

### Run with coverage

```bash
mvn clean test jacoco:report
```

## Test Coverage

The project includes comprehensive tests:

- **Unit Tests**: `NoteServiceTest` - Tests business logic in isolation
- **Integration Tests**: `NoteControllerTest` - Tests full API flow with real MongoDB (Testcontainers)

## Environment Variables

| Variable       | Default   | Description   |
|----------------|-----------|---------------|
| MONGO_HOST     | localhost | MongoDB host  |
| MONGO_PORT     | 27017     | MongoDB port  |
| MONGO_DATABASE | notesdb   | Database name |

## Troubleshooting

### Port Already in Use

If port 8080 or 27017 is already in use:

```bash
# Change ports in docker-compose.yml
ports:
  - "8081:8080"  # Map to different host port
```

### MongoDB Connection Issues

```bash
# Check MongoDB container logs
docker-compose logs mongodb

# Restart services
docker-compose restart
```

### Application Not Starting

```bash
# Check application logs
docker-compose logs notes-app

# Rebuild containers
docker-compose up --build --force-recreate
```