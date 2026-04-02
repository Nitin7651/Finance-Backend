# Finance Dashboard - API Flow & Testing Guide

This guide walks you through the exact end-to-end flow to test the backend API. Since we removed strict Authentication/Headers, you can hit these endpoints directly via HTTP clients like Postman or the built-in Swagger UI (`http://localhost:8080/swagger-ui.html`).

---

## Step 1: Create a User
*Create the primary user under whose account we will log financial activity.*

**Endpoint**: `POST /api/v1/users`

**Request JSON**:
```json
{
  "name": "Nitin Sharma",
  "email": "nitin@example.com",
  "role": "ADMIN"
}
```

**Expected Response (201 Created)**:
```json
{
  "id": "123e4567-e89b-12d3-a456-426614174000",
  "name": "Nitin Sharma",
  "email": "nitin@example.com",
  "role": "ADMIN",
  "status": "ACTIVE",
  "createdAt": "2026-04-02T10:00:00Z"
}
```

---

## Step 2: Create a Financial Record (Income)
*Add a new income record to the system.*

**Endpoint**: `POST /api/v1/records`

**Request JSON**:
```json
{
  "amount": 5000.00,
  "type": "INCOME",
  "category": "Salary",
  "date": "2026-04-01",
  "notes": "April monthly salary"
}
```

**Expected Response (201 Created)**:
```json
{
  "id": "abcd1234-e89b-12d3-a456-426614174001",
  "amount": 5000.00,
  "type": "INCOME",
  "category": "Salary",
  "date": "2026-04-01",
  "notes": "April monthly salary",
  "createdAt": "2026-04-02T10:05:00Z",
  "updatedAt": "2026-04-02T10:05:00Z"
}
```

---

## Step 3: Create a Financial Record (Expense)
*Add a new expense record.*

**Endpoint**: `POST /api/v1/records`

**Request JSON**:
```json
{
  "amount": 120.50,
  "type": "EXPENSE",
  "category": "Groceries",
  "date": "2026-04-02",
  "notes": "Weekly supermarket run"
}
```

---

## Step 4: Fetch Paginated Record Listing
*Retrieve all records. This will showcase our newly added `PagedResponse` structure!*

**Endpoint**: `GET /api/v1/records?page=0&size=10`

**Expected Response (200 OK)**:
```json
{
  "content": [
    {
      "id": "abcd1234-e89b-12d3-a456-426614174002",
      "amount": 120.50,
      "type": "EXPENSE",
      "category": "Groceries",
      "date": "2026-04-02",
      "notes": "Weekly supermarket run",
      "createdAt": "2026-04-02T10:06:00Z",
      "updatedAt": "2026-04-02T10:06:00Z"
    },
    {
      "id": "abcd1234-e89b-12d3-a456-426614174001",
      "amount": 5000.00,
      "type": "INCOME",
      ...
    }
  ],
  "pageNo": 0,
  "pageSize": 10,
  "totalElements": 2,
  "totalPages": 1,
  "last": true
}
```

---

## Step 5: Soft-Delete a Record
*Test the custom manual soft-delete logic we just built.*

**Endpoint**: `DELETE /api/v1/records/{id}` *(Replace `{id}` with the ID from Step 3)*

**Expected Response**: `204 No Content` (Empty Body)

*Note: If you run **Step 4** (GET Records) again after this, the Grocery record will vanish from the paginated list because of the `@SQLRestriction("deleted = false")`.*

---

## Step 6: View the Analytics Dashboard (Summary)
*Generate the high-level metrics.*

**Endpoint**: `GET /api/v1/dashboard/summary`

**Expected Response (200 OK)**:
```json
{
  "totalIncome": 5000.00,
  "totalExpenses": 120.50,
  "netBalance": 4879.50,
  "totalRecords": 2
}
```

---

## Step 7: View Dashboard Category Totals
*Get the breakdown of income and expense per category.*

**Endpoint**: `GET /api/v1/dashboard/categories`

**Expected Response (200 OK)**:
```json
[
  {
    "category": "Salary",
    "totalIncome": 5000.00,
    "totalExpense": 0.00
  },
  {
    "category": "Groceries",
    "totalIncome": 0.00,
    "totalExpense": 120.50
  }
]
```

---

## Step 8: View Recent Dashboard Transactions
*Get the latest transactions specifically for the dashboard feed.*

**Endpoint**: `GET /api/v1/dashboard/recent?limit=5`

**Expected Response (200 OK)**:
```json
[
  {
    "id": "abcd1234-...",
    "amount": 120.50,
    "type": "EXPENSE",
    "category": "Groceries",
    "date": "2026-04-02",
    "notes": "Weekly supermarket run"
  }
]
```

---

## Step 9: Test the Global Exception Handler
*Try looking up a record that doesn't exist to see our clean error structure.*

**Endpoint**: `GET /api/v1/records/00000000-0000-0000-0000-000000000000`

**Expected Response (404 Not Found)**:
```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Financial record not found with ID: 00000000-0000-0000-0000-000000000000",
  "path": "/api/v1/records/00000000-0000-0000-0000-000000000000"
}
```

## Step 8: Test API Rate Limiting (Bonus)
*Rapidly spam the `GET /api/v1/users` endpoint more than 30 times in 1 minute using Postman.*

**Expected Response (429 Too Many Requests)**:
```json
{
  "status": 429,
  "error": "Too Many Requests",
  "message": "You have exhausted your API Request Quota (30 reqs / min).",
  "path": "/api/v1/users"
}
```
