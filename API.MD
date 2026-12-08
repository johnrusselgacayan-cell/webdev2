
# Week 11 - Task Tracker REST API

## Base URL
http://localhost:8082/api/tasks

## 1. Get All Tasks
GET /api/tasks

Query Parameters:
- page: Default 0
- size: Default 20, maximum 100
- sort: Default id
- direction: asc or desc
- completed: true or false

Success: 200 OK

## 2. Get Task by ID
GET /api/tasks/{id}

Success: 200 OK
Not Found: 404

## 3. Create Task
POST /api/tasks

Request Body:
{
  "title": "Study Java",
  "description": "Review Java lessons",
  "completed": false
}

Success: 201 Created
Validation Error: 400 Bad Request

## 4. Update Task
PUT /api/tasks/{id}

Request Body:
{
  "title": "Study Spring Boot",
  "description": "Complete Lab 11",
  "completed": true
}

Success: 200 OK
Not Found: 404
Validation Error: 400

## 5. Delete Task
DELETE /api/tasks/{id}

Success: 204 No Content
Not Found: 404

## Error Response
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-12-08T10:00:00",
  "errors": [
    {
      "field": "title",
      "message": "Title is required"
    }
  ]
}
