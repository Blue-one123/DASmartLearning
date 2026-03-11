# Backend Validation Implementation

## Overview
This package contains custom validation annotations and validators for the Smart Learning System.

## Custom Validators

### 1. @SchoolYear
**Purpose**: Validates school year format and logic

**Rules**:
- Format must be YYYY-YYYY (e.g., 2024-2025)
- Second year must be exactly one year after the first year
- Year must be between 2000 and 2100

**Usage**:
```java
@SchoolYear
private String schoolYear;
```

**Error Message**: "Năm học không hợp lệ. Định dạng phải là YYYY-YYYY và năm thứ hai phải lớn hơn năm thứ nhất đúng 1 năm"

### 2. @ValidGrade
**Purpose**: Validates grade level for elementary school

**Rules**:
- Grade must be one of: 1, 2, 3, 4, 5

**Usage**:
```java
@ValidGrade
private String grade;
```

**Error Message**: "Khối học không hợp lệ. Khối phải từ 1 đến 5"

### 3. @ValidPeriod
**Purpose**: Validates period parameter for leaderboard and statistics

**Rules**:
- Period must be one of: week, month, all (case-insensitive)

**Usage**:
```java
@ValidPeriod
private String period;
```

**Error Message**: "Khoảng thời gian không hợp lệ. Chỉ chấp nhận: week, month, all"

### 4. @ValidDifficulty
**Purpose**: Validates difficulty level for questions

**Rules**:
- Difficulty must be one of: EASY, MEDIUM, HARD (case-insensitive)

**Usage**:
```java
@ValidDifficulty
private String difficulty;
```

**Error Message**: "Độ khó không hợp lệ. Độ khó phải là EASY, MEDIUM hoặc HARD"

### 5. @ValidCognitiveLevel
**Purpose**: Validates cognitive level based on Bloom's Taxonomy

**Rules**:
- Cognitive level must be one of: REMEMBER, UNDERSTAND, APPLY, ANALYZE (case-insensitive)

**Usage**:
```java
@ValidCognitiveLevel
private String cognitiveLevel;
```

**Error Message**: "Mức độ tư duy không hợp lệ. Mức độ phải là REMEMBER, UNDERSTAND, APPLY hoặc ANALYZE"

### 6. @ValidQuestionType
**Purpose**: Validates question type

**Rules**:
- Question type must be one of: MULTIPLE_CHOICE, TRUE_FALSE, SHORT_ANSWER, FILL_BLANK, MATCHING, DRAG_DROP (case-insensitive)

**Usage**:
```java
@ValidQuestionType
private String questionType;
```

**Error Message**: "Loại câu hỏi không hợp lệ. Loại phải là MULTIPLE_CHOICE, TRUE_FALSE, SHORT_ANSWER, FILL_BLANK, MATCHING hoặc DRAG_DROP"

## Standard Validation Annotations Used

### DTOs with Validation

#### CreateClassroomRequest
- `@NotBlank` - Name, grade, schoolYear cannot be empty
- `@Size(min=3, max=50)` - Name must be 3-50 characters
- `@ValidGrade` - Grade must be 1-5
- `@SchoolYear` - School year must follow YYYY-YYYY format

#### UpdateClassroomRequest
- Same validation as CreateClassroomRequest

#### LoginRequest
- `@NotBlank` - Username and password cannot be empty
- `@Size(min=3, max=50)` - Username must be 3-50 characters
- `@Size(min=6)` - Password must be at least 6 characters

### Controller Parameter Validation

All controllers are annotated with `@Validated` to enable method-level validation.

#### TeacherController
- Path variables validated with `@NotNull` and `@Positive`
- Request parameters validated with `@NotNull` where required
- Period parameter validated with `@ValidPeriod`

#### PublicController
- Path variables validated with `@NotNull` and `@Positive`

#### AuthController
- Request body validated with `@Valid`

## Error Handling

### GlobalExceptionHandler

The `GlobalExceptionHandler` provides centralized error handling for validation errors:

1. **MethodArgumentNotValidException**: Handles `@Valid` validation errors on request bodies
   - Returns HTTP 400 with field-level error messages
   
2. **ConstraintViolationException**: Handles validation errors on method parameters
   - Returns HTTP 400 with parameter-level error messages

### Error Response Format

```json
{
  "success": false,
  "message": "Dữ liệu không hợp lệ. Vui lòng kiểm tra lại các trường thông tin.",
  "timestamp": "2024-11-25T22:30:00",
  "path": "/teacher/classrooms",
  "errors": {
    "name": "Tên lớp phải có từ 3 đến 50 ký tự",
    "grade": "Khối học không hợp lệ. Khối phải từ 1 đến 5",
    "schoolYear": "Năm học không hợp lệ. Định dạng phải là YYYY-YYYY và năm thứ hai phải lớn hơn năm thứ nhất đúng 1 năm"
  }
}
```

## Testing Validation

### Example Valid Requests

**Create Classroom**:
```json
{
  "name": "Lớp 5A",
  "grade": "5",
  "schoolYear": "2024-2025"
}
```

**Login**:
```json
{
  "username": "teacher1",
  "password": "password123"
}
```

### Example Invalid Requests

**Create Classroom - Invalid Grade**:
```json
{
  "name": "Lớp 6A",
  "grade": "6",
  "schoolYear": "2024-2025"
}
```
Response: 400 Bad Request with error message about invalid grade

**Create Classroom - Invalid School Year**:
```json
{
  "name": "Lớp 5A",
  "grade": "5",
  "schoolYear": "2024-2026"
}
```
Response: 400 Bad Request with error message about school year logic

**Login - Short Password**:
```json
{
  "username": "user",
  "password": "123"
}
```
Response: 400 Bad Request with error message about password length

## Benefits

1. **Consistent Validation**: All validation logic is centralized and reusable
2. **Clear Error Messages**: Vietnamese error messages that are user-friendly
3. **Type Safety**: Compile-time checking of validation annotations
4. **Maintainability**: Easy to add new validators or modify existing ones
5. **Security**: Prevents invalid data from reaching business logic
6. **API Documentation**: Validation annotations serve as documentation

## Future Enhancements

Consider adding validators for:
- Email format validation
- Phone number format validation
- Date range validation
- File upload validation
- Custom business rule validation
