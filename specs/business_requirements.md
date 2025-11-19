

# 📄 **Document Renderer Service – Business Specification**

## **1. Overview**

The **Document Renderer Service** is a lightweight Spring Boot + MySQL microservice designed to store, manage, and render text-based templates such as:

* Email messages
* SMS bodies
* System notifications
* Generic text documents

Templates contain dynamic placeholders (e.g., `<receiverName>`) that can be replaced at runtime with user-provided values.

The service provides:

1. Retrieval of a template by **template ID** with extracted variables
2. Rendering of a template using **template ID + provided variables**

This service is simple, reusable, and suitable for any application that needs dynamic content generation.

---

## **2. Business Goals**

* Centralize template management in one service
* Enable dynamic text rendering based on runtime variables
* Reduce duplicated template logic across systems
* Support multi-channel messaging (email, SMS, WhatsApp, etc.)
* Provide a reliable API for other microservices

---

## **3. Key Features**

### ✔ Store Templates

Each template includes an ID, name/type, and body text with placeholders.

### ✔ Auto-Extract Variables

The system automatically reads placeholders formatted as:

```
<variableName>
```

### ✔ Render Templates

Given a template ID and a JSON map of variables, the service renders final output text.

### ✔ Validation

* Missing required variables → 400 error
* Template not found → 404 error

---

## **4. Business Requirements**

### **4.1 Retrieve Template by ID**

The system must provide an API that returns:

* The template **matching the given template ID**
* The template **name/type**
* The extracted list of **placeholders/variables** contained inside the template body

Placeholders follow the format:

```
<variableName>
```

#### Example Response:

```json
{
  "id": 1,
  "name": "email",
  "variables": {
    "receiverName": "",
    "senderName": ""
  }
}
```

---

### **4.2 Render Template by ID**

The system must provide an API that:

* Accepts a **template ID**
* Accepts a JSON body containing **key-value pairs** to fill the template
* Returns the fully **rendered output**

#### Sample Request:

```
POST /templates/1/render
```

Body:

```json
{
  "receiverName": "Mohamed",
  "senderName": "Osama"
}
```

#### Sample Response:

```json
{
  "templateId": 1,
  "output": "hello Mohamed, thanks Osama"
}
```

---

### **4.3 Validation Rules**

* If a required variable is missing → return **400 Bad Request**
* If the template ID does not exist → return **404 Not Found**
* If input JSON is malformed → return **422 Unprocessable Entity**

---

### **4.4 Summary of Requirements**

| Function                     | Description                                                  |
| ---------------------------- | ------------------------------------------------------------ |
| **Get Template by ID**       | Returns template details + extracted variables               |
| **Render Template by ID**    | Injects variables into the template and returns final output |
| **Auto Variable Extraction** | System scans template for placeholders like `<name>`         |
| **Error Handling**           | Missing variables, missing template, invalid input           |

---

## **5. Template Structure**

### Table: **templates**

| Field      | Type      | Description                        |
| ---------- | --------- | ---------------------------------- |
| id         | BIGINT    | Primary key                        |
| name       | VARCHAR   | Template type / name               |
| body       | TEXT      | Template content with placeholders |
| created_at | TIMESTAMP | Created timestamp                  |
| updated_at | TIMESTAMP | Auto-updated timestamp             |

### Example entry:

```
id: 1  
name: email  
body: "hello <receiverName>, thanks <senderName>"
```

---

## **6. Rendering Logic**

### Steps:

1. Load template from DB by template ID
2. Extract placeholders using regex `<variable>`
3. Validate provided variables
4. Replace placeholders with actual values
5. Return final rendered text

### Example:

Template:

```
hello <receiverName>, thanks <senderName>
```

Variables:

```
receiverName=Ali
senderName=Khaled
```

Output:

```
hello Ali, thanks Khaled
```

---

## **7. Technology Stack**

* **Spring Boot (JDK 11)**
* **MySQL 8.x**
* **Spring Data JPA**
* **REST APIs**
* **Docker / Docker Compose** (optional)
* **Maven Build**

---

## **8. Non-Functional Requirements**

### **Performance**

* Rendering must be near-real-time (< 10 ms on average)
* Support 50–500 requests/sec depending on deployment

### **Scalability**

* Stateless service → can scale horizontally
* Database can be partitioned by template type if needed

### **Security**

* Validate all inputs
* Prevent template injection
* Sanitize output if used in HTML contexts

### **Reliability**

* Must return consistent output for identical inputs
* Database must not corrupt template bodies

---

## **9. Future Enhancements**

* Template versioning
* Support for HTML templates (Thymeleaf, Freemarker)
* PDF rendering engine
* Template categories (email, SMS, WhatsApp, push)
* Preview mode
* RBAC access to update templates
* Multi-language templates

---

If you want, I can now **create a full ready-to-run Spring Boot + MySQL project folder** with this spec implemented, including:

* Entity / Repository / Service / Controller
* Dockerfile + docker-compose.yml
* Unit tests
* Swagger API documentation
