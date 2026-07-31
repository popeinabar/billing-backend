# API Contract

Base URL

```
http://localhost:8080/api
```

---

# Customer APIs

## Create Customer

POST

```
/customers
```

Request

```json
{
  "name": "Rahul Kumar",
  "phoneNumber": "9876543210",
  "address": "Bangalore",
  "connectionId": "NSPL1001",
  "internetSpeed": "100 Mbps",
  "defaultAmount": 799,
  "status": "ACTIVE"
}
```

---

## Get Customer

GET

```
/customers/{customerId}
```

---

## Update Customer

PUT

```
/customers/{customerId}
```

---

## Search Customers

GET

```
/customers/search?query=rahul
```

---

## Customer Profile

GET

```
/customers/{customerId}/profile
```

Returns

- Customer
- Invoice History

---

# Company APIs

## Create Company

POST

```
/company
```

Request

```json
{
  "companyName": "Net Speed Pvt Ltd",
  "gstNumber": "29ABCDE1234F1Z5",
  "panNumber": "ABCDE1234F",
  "address": "123 MG Road",
  "phoneNumber": "9876543210",
  "email": "support@netspeed.com",
  "website": "www.netspeed.com",
  "upiId": "netspeed@upi",
  "bankName": "State Bank of India",
  "accountHolderName": "Net Speed Pvt Ltd",
  "accountNumber": "123456789012",
  "ifscCode": "SBIN0001234",
  "invoicePrefix": "NSPL",
  "gstPercentage": 18,
  "logoPath": "logo.png",
  "qrCodePath": "qr.png"
}
```

---

GET

```
/company
```

---

PUT

```
/company
```

---

# Invoice APIs

## Create Invoice

POST

```
/invoices
```

Request

```json
{
  "customerId": "CUS-000001",
  "billingStartDate": "2026-07-01",
  "billingEndDate": "2026-07-31",
  "dueDate": "2026-08-05",
  "amountType": "BEFORE_GST",
  "amount": 799,
  "paymentMode": "UPI"
}
```

---

## Get Invoice

GET

```
/invoices/{invoiceNumber}
```

---

## Invoice Preview

GET

```
/invoices/{invoiceNumber}/preview
```

Returns

HTML

---

## Customer Invoice History

GET

```
/invoices/customer/{customerId}
```

---

# Common Error Response

```json
{
  "timestamp": "...",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/customers",
  "validationErrors": {}
}
```