# API Endpoint Tests – Devices API

## 1. POST /devices – Create Device

### Test 1.1: Create a Valid Device
```bash
curl -X POST http://localhost:8080/devices \
  -H "Content-Type: application/json" \
  -d '{
    "name": "iPhone 15",
    "brand": "Apple",
    "state": "available"
  }'
```

### Test 1.2: Create other Valid Device for tests
```bash
curl -X POST http://localhost:8080/devices \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Galaxy S24",
    "brand": "Samsung", 
    "state": "in-use"
  }'
```

### Test 1.3: Create a "maintenance" state Valid Device
```bash
curl -X POST http://localhost:8080/devices \
  -H "Content-Type: application/json" \
  -d '{
    "name": "MacBook Pro",
    "brand": "Apple",
    "state": "maintenance"
  }'
```

---

## 2. GET /devices - List all

```bash
curl http://localhost:8080/devices
```

---

## 3. GET /devices/{id} - Get by ID

**Note:** Replace `{DEVICE_ID}`by POST request ID returned.

```bash
curl http://localhost:8080/devices/{DEVICE_ID}
```

---

## 4. GET /devices?brand={brand} - Get by brand

### Test 4.1: Get by Apple
```bash
curl "http://localhost:8080/devices?brand=Apple"
```

### Test 4.2: Get by Samsung
```bash
curl "http://localhost:8080/devices?brand=Samsung"
```

---

## 5. GET /devices?state={state} - Get by state

### Test 5.1: Get by "available"
```bash
curl "http://localhost:8080/devices?state=available"
```

### Test 5.2: Get by "in-use"
```bash
curl "http://localhost:8080/devices?state=in-use"
```

### Test 5.3: Get by "maintenance"
```bash
curl "http://localhost:8080/devices?state=maintenance"
```

---

## 6. PUT /devices/{id} - Update

### Test 6.1: Valid update (device "available")
```bash
curl -X PUT http://localhost:8080/devices/{DEVICE_ID} \
  -H "Content-Type: application/json" \
  -d '{
    "name": "iPhone 15 Pro",
    "brand": "Apple",
    "state": "available"
  }'
```

### Test 6.2: ❌ Attempt to update creation time (should fail)
```bash
curl -X PUT http://localhost:8080/devices/{DEVICE_ID} \
  -H "Content-Type: application/json" \
  -d '{
    "name": "iPhone 15 Pro",
    "brand": "Apple", 
    "state": "available",
    "creationTime": "2025-01-01T00:00:00Z"
  }'
```

### Test 6.3: ❌ Attempt to update by name/brand in "in-use" device (should fail)
**Use Samsung ID device created with state="in-use"**
```bash
curl -X PUT http://localhost:8080/devices/{IN_USE_DEVICE_ID} \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Galaxy S24 Ultra",
    "brand": "Samsung",
    "state": "in-use"
  }'
```

---

## 7. PATCH /devices/{id} - Partial update

### Test 7.1: Update state
```bash
curl -X PATCH http://localhost:8080/devices/{DEVICE_ID} \
  -H "Content-Type: application/json" \
  -d '{
    "state": "maintenance"
  }'
```

### Test 7.2: ❌ Update "in-use" device name (should fail)
```bash
curl -X PATCH http://localhost:8080/devices/{IN_USE_DEVICE_ID} \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Galaxy S25"
  }'
```

---

## 8. DELETE /devices/{id} - Delete device

### Test 8.1: ❌ Try delete "in-use" device (should fail)
```bash
curl -X DELETE http://localhost:8080/devices/{IN_USE_DEVICE_ID}
```

### Test 8.2: Delete device with "available" or "maintenance" state (should succeed)
```bash
curl -X DELETE http://localhost:8080/devices/{AVAILABLE_DEVICE_ID}
```

---

## Validation Checklist

### ✅ Basic Functionality:
- POST creates device successfully
- GET lists all devices
- GET by ID returns specific device
- PUT updates entire device
- PATCH updates partial device
- DELETE removes device

### ✅ Filters:
- GET ?brand=Apple works
- GET ?state=available works

### ❌ Mandatory Validations:
- Creation time cannot be updated
- Name cannot be updated if state="in-use"
- Brand cannot be updated if state="in-use"
- Devices with state "in-use" cannot be deleted

---

## Expected Response Codes

- **200** - Successful GET, PUT, PATCH
- **201** - Successful POST
- **204** - Successful DELETE
- **400** - Validation failed (creation time, name/brand in-use)
- **403** - Forbidden operation (delete in-use device)
- **404** - Device not found

---

## Execution Notes

1. **Run POST requests first** to create test devices
2. **Save returned IDs** to use in other tests
3. **Replace {DEVICE_ID}** with the actual IDs
4. **Test the ❌ validations** to confirm fail as expected