# OTO API Reference

_Generated from real requests by `test_ride_flow.py --record`. Re-run it after any API change._

## How this API works

**Base URL** Django API `http://<host>:8000`, all paths start with `/api/v1/`. The tourism service (Go) is a separate server on port 8080 with its own paths (`/home/`, `/places/`...); it uses the same JWT and the same error shape. Bodies are JSON unless noted (registration uses multipart for photos).

**Auth** `Authorization: Bearer <access token>` from login. Passenger and driver logins are separate endpoints. Access tokens are short-lived: on `401 TOKEN_EXPIRED` call `POST /users/token/refresh/` once and retry; on `401 TOKEN_INVALID` sign out.

**Errors** every failure has one shape. The HTTP status says what kind of handling is needed; the app branches on `code`, never on `message` (message is a safe fallback to show); `details` carries extra data for that code.

```json
{ "error": { "code": "ACTIVE_RIDE_EXISTS", "message": "You already have an active ride.", "details": { "ride_id": 42 } } }
```

**Status meaning** 400 bad input, 401 not signed in, 403 not allowed, 404 not found, 409 conflict with current state (refresh and re-render), 429 slow down, 503 a backend dependency is down (retry later).

**Money** fares are strings (`"85.00"`). **Time** ISO 8601 UTC. **Coordinates** `lat`/`lng` floats; polylines are GeoJSON `[lng, lat]` pairs.

**Idempotency** `POST /rides/request/` requires an `Idempotency-Key` header (a UUID generated once per Book tap and reused on retries). A repeated key returns `200` with the original ride instead of creating another.

**Pagination** list endpoints take `?page=N`, 10 per page, and return `{<items>, total, page, total_pages, page_size}`. `total_pages` is 0 when empty.

**Ride lifecycle**

| Status | Meaning | Active |
|---|---|---|
| REQUESTED | dispatching, one driver at a time (30 s each) | yes |
| ACCEPTED | driver on the way, OTP issued | yes |
| COMPLETED | driver verified the OTP: the ride happened | no |
| CANCELLED | `cancelled_by` is PASSENGER or DRIVER | no |
| TIMED_OUT | nobody accepted | no |

**Push messages (FCM, data-only).** FCM only says "something changed". On any message, call `GET /rides/{id}/` and draw the status it returns.

| type | to | fields |
|---|---|---|
| RIDE_REQUEST | driver being asked | ride_id, pickup_distance_km, dropoff_name, total_distance_km, expires_in_s |
| RIDE_UPDATE | passenger or driver | ride_id, status, by (only on cancel: passenger or driver) |

## Error codes

Status is the HTTP status. Codes are append-only: never renamed, never reused.

| Status | Code | Meaning |
|---|---|---|
| 409 | `ACTIVE_RIDE_EXISTS` | You already have an active ride. |
| 409 | `ALREADY_RATED` | You have already rated this. |
| 401 | `AUTHENTICATION_REQUIRED` | No access token was sent. |
| 503 | `DISPATCH_UNAVAILABLE` | Dispatch is unavailable right now. |
| 404 | `DISTRICT_NOT_FOUND` | District not found. |
| 404 | `DRIVER_PROFILE_NOT_FOUND` | Driver profile not found. |
| 400 | `ESTIMATE_EXPIRED` | The price estimate has expired. Please get a new one. |
| 503 | `FARE_CONFIG_UNAVAILABLE` | Fares are unavailable right now. |
| 404 | `GEOMETRY_UNAVAILABLE` | Route data is no longer available. |
| 400 | `IDEMPOTENCY_KEY_REQUIRED` | Idempotency-Key header is required. |
| 500 | `INTERNAL_ERROR` | Unexpected server error. Safe to show a generic message. |
| 401 | `INVALID_CREDENTIALS` | Invalid phone number or password. |
| 409 | `INVALID_STATE` | This ride can no longer be changed that way. |
| 400 | `MALFORMED_REQUEST` | Request body could not be parsed. |
| 405 | `METHOD_NOT_ALLOWED` | Wrong HTTP method. |
| 404 | `NOT_FOUND` | Unknown URL or object. |
| 403 | `NOT_INSIDE_STAND` | You must be inside your stand to join the queue. |
| 409 | `NOT_IN_QUEUE` | You are not in the queue. |
| 403 | `NOT_YOUR_RATING` | You can only edit your own rating. |
| 403 | `NOT_YOUR_RIDE` | You are not part of this ride. |
| 503 | `NO_DRIVERS_AVAILABLE` | No active drivers nearby. Try again later. |
| 403 | `NO_DRIVER_ACCOUNT` | No driver account found for this phone number. |
| 403 | `NO_PASSENGER_ACCOUNT` | No passenger account found for this phone number. |
| 429 | `OTP_LOCKED` | Too many wrong attempts. Cancel the ride and start again. |
| 403 | `PERMISSION_DENIED` | Signed in, but this account type may not call this endpoint. |
| 404 | `PLACE_NOT_FOUND` | Place not found. |
| 503 | `QUEUE_UNAVAILABLE` | Queue service is unavailable. |
| 429 | `RATE_LIMITED` | Too many requests. details.retry_after = seconds. |
| 404 | `RATING_NOT_FOUND` | Rating not found. |
| 400 | `REFRESH_TOKEN_INVALID` | Invalid or already used refresh token. |
| 409 | `REQUEST_EXPIRED` | This request has expired. |
| 404 | `RIDE_NOT_FOUND` | Ride not found. |
| 503 | `RIDE_SERVICE_UNAVAILABLE` | Ride service is unavailable right now. |
| 503 | `ROUTING_UNAVAILABLE` | Routing is unavailable right now. |
| 404 | `STATE_NOT_FOUND` | State not found. |
| 401 | `TOKEN_EXPIRED` | Access token expired: refresh it once, then retry the call. |
| 401 | `TOKEN_INVALID` | Access token is not valid: sign the user out. |
| 415 | `UNSUPPORTED_MEDIA_TYPE` | Unsupported Content-Type. |
| 400 | `VALIDATION_ERROR` | Input failed validation. details.fields = {field: [messages]}. |
| 400 | `WRONG_OTP` | The code entered is incorrect. |

## Endpoints

### drivers

#### `POST /api/v1/drivers/login/`

Auth: none

Request body
```json
{
  "phone_number": "9400123456",
  "password": "pass"
}
```

**200**

```json
{
  "refresh": "<jwt>",
  "access": "<jwt>",
  "user": {
    "id": 11,
    "phone_number": "9400123456",
    "first_name": "John",
    "last_name": "Doe"
  }
}
```

**403 `NO_DRIVER_ACCOUNT`**

```json
{
  "error": {
    "code": "NO_DRIVER_ACCOUNT",
    "message": "No driver account found for this phone number.",
    "details": {}
  }
}
```

### users

#### `POST /api/v1/users/login/`

Auth: none

Request body
```json
{
  "phone_number": "9400223456",
  "password": "pass"
}
```

**200**

```json
{
  "refresh": "<jwt>",
  "access": "<jwt>",
  "user": {
    "id": 12,
    "phone_number": "9400223456",
    "first_name": "Test",
    "last_name": "Passenger"
  }
}
```

**400 `VALIDATION_ERROR`**

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Please check the highlighted fields.",
    "details": {
      "fields": {
        "password": [
          "This field is required."
        ]
      }
    }
  }
}
```

**401 `INVALID_CREDENTIALS`**

```json
{
  "error": {
    "code": "INVALID_CREDENTIALS",
    "message": "Invalid phone number or password.",
    "details": {}
  }
}
```

### rides

#### `GET /api/v1/rides/active/`

Auth: driver, none, passenger

**200 (passenger)**

`/api/v1/rides/active/?role=passenger`

```json
{
  "ride": null
}
```

**200 (driver)**

`/api/v1/rides/active/?role=driver`

```json
{
  "ride": null
}
```

**401 `AUTHENTICATION_REQUIRED`**

```json
{
  "error": {
    "code": "AUTHENTICATION_REQUIRED",
    "message": "Please sign in to continue.",
    "details": {}
  }
}
```

**401 `TOKEN_INVALID`**

```json
{
  "error": {
    "code": "TOKEN_INVALID",
    "message": "Your session is not valid. Please sign in again.",
    "details": {}
  }
}
```

### stands

#### `POST /api/v1/stands/leave/`

Auth: driver

**200 (driver)**

```json
{
  "message": "Exited the stand successfully"
}
```

**409 `NOT_IN_QUEUE`**

```json
{
  "error": {
    "code": "NOT_IN_QUEUE",
    "message": "You are not in the queue.",
    "details": {}
  }
}
```

#### `POST /api/v1/stands/enter/`

Auth: driver

Request body
```json
{
  "lat": 12.096138,
  "lng": 75.562899
}
```

**200 (driver)**

```json
{
  "message": "Added to queue successfully"
}
```

**400 `VALIDATION_ERROR`**

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Please check the highlighted fields.",
    "details": {
      "fields": {
        "lat": [
          "This field is required."
        ],
        "lng": [
          "This field is required."
        ]
      }
    }
  }
}
```

**403 `NOT_INSIDE_STAND`**

```json
{
  "error": {
    "code": "NOT_INSIDE_STAND",
    "message": "You must be inside your stand to join the queue.",
    "details": {}
  }
}
```

#### `POST /api/v1/stands/heartbeat/`

Auth: driver

**200 (driver)**

```json
{
  "message": "Heartbeat restored"
}
```

### rides

#### `POST /api/v1/rides/estimate/`

Auth: passenger

Request body
```json
{
  "pickup_lat": 12.10452736204723,
  "pickup_lng": 75.56475326713453,
  "destination_lat": 12.112437867772924,
  "destination_lng": 75.56625997698305
}
```

**200 (passenger)**

```json
{
  "fare": "50.06",
  "total_distance_km": 2.01,
  "pickup_distance_km": 1.0,
  "stand": {
    "id": 1,
    "name": "Chelimparamba Stand",
    "lat": 12.096181674962377,
    "lng": 75.5629257092115
  },
  "geometry": {
    "to_pickup": [
      [
        75.562927,
        12.096202
      ],
      [
        75.563023,
        12.096197
      ],
      "... 21 more"
    ],
    "to_destination": [
      [
        75.564801,
        12.104535
      ],
      [
        75.564709,
        12.10507
      ],
      "... 24 more"
    ]
  }
}
```

**400 `VALIDATION_ERROR`**

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Please check the highlighted fields.",
    "details": {
      "fields": {
        "pickup_lat": [
          "This field is required."
        ],
        "pickup_lng": [
          "This field is required."
        ],
        "destination_lat": [
          "This field is required."
        ],
        "destination_lng": [
          "This field is required."
        ]
      }
    }
  }
}
```

**503 `NO_DRIVERS_AVAILABLE`**

```json
{
  "error": {
    "code": "NO_DRIVERS_AVAILABLE",
    "message": "No nearby stands with active drivers.",
    "details": {}
  }
}
```

#### `POST /api/v1/rides/request/`

Auth: passenger

Request body
```json
{
  "pickup_lat": 12.10452736204723,
  "pickup_lng": 75.56475326713453,
  "destination_lat": 12.112437867772924,
  "destination_lng": 75.56625997698305,
  "dropoff_address": "Test Destination"
}
```

**200 (passenger)**

```json
{
  "ride_id": 53,
  "status": "REQUESTED"
}
```

**201 (passenger)**

```json
{
  "ride_id": 53,
  "status": "REQUESTED"
}
```

**400 `IDEMPOTENCY_KEY_REQUIRED`**

```json
{
  "error": {
    "code": "IDEMPOTENCY_KEY_REQUIRED",
    "message": "Idempotency-Key header is required.",
    "details": {}
  }
}
```

**409 `ACTIVE_RIDE_EXISTS`**

```json
{
  "error": {
    "code": "ACTIVE_RIDE_EXISTS",
    "message": "You already have an active ride.",
    "details": {
      "ride_id": 53
    }
  }
}
```

#### `GET /api/v1/rides/{id}/geometry/`

Auth: driver

**200 (driver)**

```json
{
  "geometry": {
    "to_pickup": [
      [
        75.562927,
        12.096202
      ],
      [
        75.563023,
        12.096197
      ],
      "... 21 more"
    ],
    "to_destination": [
      [
        75.564801,
        12.104535
      ],
      [
        75.564709,
        12.10507
      ],
      "... 24 more"
    ]
  }
}
```

**403 `NOT_YOUR_RIDE`**

```json
{
  "error": {
    "code": "NOT_YOUR_RIDE",
    "message": "You are not part of this ride.",
    "details": {}
  }
}
```

#### `POST /api/v1/rides/{id}/accept/`

Auth: driver

**200 (driver)**

```json
{
  "ride_id": 53,
  "status": "ACCEPTED",
  "cancelled_by": null,
  "passenger_first_name": "Test",
  "passenger_phone": "9400223456",
  "pickup": {
    "lat": 12.10452736204723,
    "lng": 75.56475326713453
  },
  "dropoff": {
    "lat": 12.112437867772924,
    "lng": 75.56625997698305
  },
  "pickup_distance_km": 1.0,
  "dropoff_name": "Test Destination",
  "total_distance_km": 2.01,
  "est_fare": "50.06"
}
```

**403 `NOT_YOUR_RIDE`**

```json
{
  "error": {
    "code": "NOT_YOUR_RIDE",
    "message": "You are not part of this ride.",
    "details": {}
  }
}
```

**409 `INVALID_STATE`**

```json
{
  "error": {
    "code": "INVALID_STATE",
    "message": "This ride can no longer be changed that way.",
    "details": {
      "current_status": "CANCELLED"
    }
  }
}
```

**409 `REQUEST_EXPIRED`**

```json
{
  "error": {
    "code": "REQUEST_EXPIRED",
    "message": "This request has expired.",
    "details": {}
  }
}
```

#### `GET /api/v1/rides/{id}/`

Auth: driver, passenger

**200 (passenger)**

```json
{
  "ride_id": 53,
  "status": "ACCEPTED",
  "cancelled_by": null,
  "dropoff_name": "Test Destination",
  "est_fare": "50.06",
  "total_distance_km": 2.01,
  "pickup_distance_km": 1.0,
  "pickup": {
    "lat": 12.10452736204723,
    "lng": 75.56475326713453
  },
  "dropoff": {
    "lat": 12.112437867772924,
    "lng": 75.56625997698305
  },
  "driver": {
    "first_name": "John",
    "phone": "9400123456",
    "photo_url": "http://172.20.184.12:9000/public-media/drivers/profiles/9400123456_fb4b59b3.jpg",
    "vehicle_number": "VL02",
    "capacity": 3,
    "average_rating": 4.0,
    "total_ratings": 7
  },
  "created_at": "2026-12-06T04:53:19.130069+00:00",
  "otp": "2875"
}
```

**200 (driver)**

```json
{
  "ride_id": 57,
  "status": "REQUESTED",
  "cancelled_by": null,
  "my_request": {
    "state": "EXPIRED",
    "expires_in_s": 0
  },
  "pickup_distance_km": 1.0,
  "dropoff_name": "Test Destination",
  "total_distance_km": 2.01
}
```

**404 `RIDE_NOT_FOUND`**

```json
{
  "error": {
    "code": "RIDE_NOT_FOUND",
    "message": "Ride not found.",
    "details": {}
  }
}
```

#### `POST /api/v1/rides/{id}/verify-otp/`

Auth: driver, passenger

Request body
```json
{
  "otp": "0000"
}
```

**200 (driver)**

```json
{
  "ride_id": 53,
  "status": "COMPLETED"
}
```

**400 `WRONG_OTP`**

```json
{
  "error": {
    "code": "WRONG_OTP",
    "message": "The code entered is incorrect.",
    "details": {
      "attempts_left": 4
    }
  }
}
```

**400 `VALIDATION_ERROR`**

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Please check the highlighted fields.",
    "details": {
      "fields": {
        "otp": [
          "Ensure this field has at least 4 characters."
        ]
      }
    }
  }
}
```

**403 `NOT_YOUR_RIDE`**

```json
{
  "error": {
    "code": "NOT_YOUR_RIDE",
    "message": "You are not part of this ride.",
    "details": {}
  }
}
```

**403 `PERMISSION_DENIED`**

```json
{
  "error": {
    "code": "PERMISSION_DENIED",
    "message": "You do not have permission to do that.",
    "details": {}
  }
}
```

#### `POST /api/v1/rides/{id}/cancel/`

Auth: driver, passenger

**200 (passenger)**

```json
{
  "ride_id": 54,
  "status": "CANCELLED",
  "cancelled_by": "PASSENGER"
}
```

**200 (driver)**

```json
{
  "ride_id": 55,
  "status": "CANCELLED",
  "cancelled_by": "DRIVER"
}
```

**409 `INVALID_STATE`**

```json
{
  "error": {
    "code": "INVALID_STATE",
    "message": "This ride can no longer be changed that way.",
    "details": {
      "current_status": "COMPLETED"
    }
  }
}
```

#### `GET /api/v1/rides/history/`

Auth: driver, passenger

**200 (passenger)**

```json
{
  "rides": [
    {
      "ride_id": 53,
      "status": "COMPLETED",
      "dropoff_name": "Test Destination",
      "est_fare": "50.06",
      "created_at": "2026-12-06T04:53:19.130069+00:00",
      "counterpart_first_name": "John",
      "my_rating": null,
      "can_rate": true
    },
    {
      "ride_id": 52,
      "status": "CANCELLED",
      "dropoff_name": "Test Destination",
      "est_fare": "50.06",
      "created_at": "2026-12-06T04:30:35.146777+00:00",
      "counterpart_first_name": null,
      "my_rating": null,
      "can_rate": false
    },
    "... 8 more"
  ],
  "total": 43,
  "page": 1,
  "total_pages": 5,
  "page_size": 10
}
```

**200 (driver)**

`/api/v1/rides/history/?role=driver`

```json
{
  "rides": [
    {
      "ride_id": 53,
      "status": "COMPLETED",
      "dropoff_name": "Test Destination",
      "est_fare": "50.06",
      "created_at": "2026-12-06T04:53:19.130069+00:00",
      "counterpart_first_name": "Test"
    },
    {
      "ride_id": 51,
      "status": "CANCELLED",
      "dropoff_name": "Test Destination",
      "est_fare": "50.06",
      "created_at": "2026-12-06T04:30:30.783831+00:00",
      "counterpart_first_name": "Test"
    },
    "... 8 more"
  ],
  "total": 22,
  "page": 1,
  "total_pages": 3,
  "page_size": 10
}
```

### drivers

#### `POST /api/v1/drivers/ratings/`

Auth: passenger

Request body
```json
{
  "ride_id": 53,
  "rating": 5,
  "review": "Smooth ride"
}
```

**201 (passenger)**

```json
{
  "id": 8,
  "ride_id": 53,
  "rating": 5,
  "review": "Smooth ride",
  "created_at": "2026-12-06T04:53:23.007660Z",
  "updated_at": "2026-12-06T04:53:23.007676Z"
}
```

**400 `VALIDATION_ERROR`**

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Please check the highlighted fields.",
    "details": {
      "fields": {
        "rating": [
          "Ensure this value is less than or equal to 5."
        ]
      }
    }
  }
}
```

**404 `RIDE_NOT_FOUND`**

```json
{
  "error": {
    "code": "RIDE_NOT_FOUND",
    "message": "Ride not found.",
    "details": {}
  }
}
```

**409 `ALREADY_RATED`**

```json
{
  "error": {
    "code": "ALREADY_RATED",
    "message": "You have already rated this ride.",
    "details": {}
  }
}
```

#### `PUT /api/v1/drivers/ratings/{id}/`

Auth: passenger

Request body
```json
{
  "rating": 4
}
```

**200 (passenger)**

```json
{
  "id": 8,
  "ride_id": 53,
  "rating": 4,
  "review": "Smooth ride",
  "created_at": "2026-12-06T04:53:23.007660Z",
  "updated_at": "2026-12-06T04:53:23.347595Z"
}
```

**404 `RATING_NOT_FOUND`**

```json
{
  "error": {
    "code": "RATING_NOT_FOUND",
    "message": "Rating not found.",
    "details": {}
  }
}
```

#### `GET /api/v1/drivers/ratings/`

Auth: driver

**200 (driver)**

```json
{
  "ratings": [
    {
      "id": 8,
      "rating": 4,
      "review": "Smooth ride",
      "reviewer": "Test P.",
      "created_at": "2026-12-06T04:53:23.007660Z",
      "updated_at": "2026-12-06T04:53:23.347595Z"
    },
    {
      "id": 7,
      "rating": 4,
      "review": "Smooth ride",
      "reviewer": "Test P.",
      "created_at": "2026-12-06T04:30:26.356275Z",
      "updated_at": "2026-12-06T04:30:26.603339Z"
    },
    "... 6 more"
  ],
  "total": 8,
  "page": 1,
  "total_pages": 1,
  "page_size": 10
}
```

#### `GET /api/v1/drivers/details/`

Auth: driver, none, passenger

**200 (driver)**

```json
{
  "home_stand": 1,
  "home_stand_name": "Chelimparamba Stand",
  "driver_name": "John Doe",
  "is_approved": true,
  "vehicle_number": "VL02",
  "driver_photo": "http://172.20.184.12:9000/public-media/drivers/profiles/9400123456_fb4b59b3.jpg",
  "average_rating": 4.0,
  "total_ratings": 8
}
```

**401 `AUTHENTICATION_REQUIRED`**

```json
{
  "error": {
    "code": "AUTHENTICATION_REQUIRED",
    "message": "Please sign in to continue.",
    "details": {}
  }
}
```

**403 `PERMISSION_DENIED`**

```json
{
  "error": {
    "code": "PERMISSION_DENIED",
    "message": "You do not have permission to do that.",
    "details": {}
  }
}
```

### stands

#### `GET /api/v1/stands/driver-status/`

Auth: driver

**200 (driver)**

```json
{
  "status": true
}
```

### rides

#### `POST /api/v1/rides/{id}/decline/`

Auth: driver

**200 (driver)**

```json
{
  "ride_id": 56,
  "queue": "back"
}
```

### users

#### `POST /api/v1/users/register/passenger/`

Auth: none

Request body
```json
{
  "first_name": "Test",
  "last_name": "User",
  "phone_number": "9796532850",
  "password": "pass1234",
  "age": 25,
  "sex": "M"
}
```

**201**

```json
{
  "message": "Passenger registered successfully",
  "phone_number": "9796532850"
}
```

**400 `VALIDATION_ERROR`**

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Please check the highlighted fields.",
    "details": {
      "fields": {
        "phone_number": [
          "A user with this phone number already exists."
        ]
      }
    }
  }
}
```

#### `GET /api/v1/users/profile/`

Auth: none, passenger (new account)

**200 (passenger (new account))**

```json
{
  "first_name": "Test",
  "last_name": "User",
  "phone_number": "9796532850",
  "age": 25,
  "sex": "M",
  "profile_photo": null
}
```

**401 `AUTHENTICATION_REQUIRED`**

```json
{
  "error": {
    "code": "AUTHENTICATION_REQUIRED",
    "message": "Please sign in to continue.",
    "details": {}
  }
}
```

#### `POST /api/v1/users/update-fcm/`

Auth: passenger (new account)

Request body
```json
{
  "fcm_token": "test-token-123"
}
```

**200 (passenger (new account))**

```json
{
  "message": "FCM token updated successfully"
}
```

**400 `VALIDATION_ERROR`**

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Please check the highlighted fields.",
    "details": {
      "fields": {
        "fcm_token": [
          "This field is required."
        ]
      }
    }
  }
}
```

#### `POST /api/v1/users/token/refresh/`

Auth: none

Request body
```json
{
  "refresh": "<jwt>"
}
```

**200**

```json
{
  "access": "<jwt>"
}
```

### auth

#### `POST /api/v1/auth/logout/`

Auth: passenger (new account)

Request body
```json
{
  "refresh": "<jwt>"
}
```

**205 (passenger (new account))**

**400 `VALIDATION_ERROR`**

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Please check the highlighted fields.",
    "details": {
      "fields": {
        "refresh": [
          "This field is required."
        ]
      }
    }
  }
}
```

**400 `REFRESH_TOKEN_INVALID`**

```json
{
  "error": {
    "code": "REFRESH_TOKEN_INVALID",
    "message": "Invalid or already used refresh token.",
    "details": {}
  }
}
```

### drivers

#### `POST /api/v1/drivers/register/`

Auth: none

**400 `VALIDATION_ERROR`**

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Please check the highlighted fields.",
    "details": {
      "fields": {
        "phone_number": [
          "This field is required."
        ],
        "password": [
          "This field is required."
        ],
        "first_name": [
          "This field is required."
        ],
        "home_stand": [
          "This field is required."
        ],
        "vehicle_number": [
          "This field is required."
        ],
        "license_number": [
          "This field is required."
        ],
        "capacity": [
          "This field is required."
        ],
        "driver_photo": [
          "No file was submitted."
        ],
        "license_photo": [
          "No file was submitted."
        ],
        "vehicle_photo": [
          "No file was submitted."
        ]
      }
    }
  }
}
```

### stands

#### `GET /api/v1/stands/nearby/`

Auth: passenger

**200 (passenger)**

`/api/v1/stands/nearby/?lat=12.10452736204723&lng=75.56475326713453`

```json
{
  "stand_code": "KLCN0001",
  "name": "Chelimparamba Stand",
  "place": "Chelimparamba",
  "district": "Kannur",
  "distance_meters": 944,
  "lat": 12.096181674962377,
  "lng": 75.5629257092115,
  "available_drivers": 2
}
```

**400 `VALIDATION_ERROR`**

`/api/v1/stands/nearby/?lat=12.10452736204723`

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Please check the highlighted fields.",
    "details": {
      "fields": {
        "lng": [
          "This field is required."
        ]
      }
    }
  }
}
```

#### `GET /api/v1/stands/states/`

Auth: none

**200**

```json
{
  "states": [
    {
      "id": 1,
      "name": "Kerala"
    },
    {
      "id": 3,
      "name": "Tamil Nadu"
    },
    {
      "id": 2,
      "name": "Karnataka"
    }
  ]
}
```

#### `GET /api/v1/stands/districts/`

Auth: none

**200**

`/api/v1/stands/districts/?state_id=1`

```json
{
  "districts": [
    {
      "id": 1,
      "name": "Kannur"
    },
    {
      "id": 2,
      "name": "Kollam"
    },
    "... 3 more"
  ]
}
```

**400 `VALIDATION_ERROR`**

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Please check the highlighted fields.",
    "details": {
      "fields": {
        "state_id": [
          "This field is required."
        ]
      }
    }
  }
}
```

**404 `STATE_NOT_FOUND`**

`/api/v1/stands/districts/?state_id=999999`

```json
{
  "error": {
    "code": "STATE_NOT_FOUND",
    "message": "State not found.",
    "details": {}
  }
}
```

#### `GET /api/v1/stands/stands/`

Auth: none

**200**

`/api/v1/stands/stands/?district_id=1`

```json
{
  "stands": [
    {
      "id": 1,
      "name": "Chelimparamba Stand",
      "lat": 12.096181674962377,
      "lng": 75.5629257092115
    },
    {
      "id": 2,
      "name": "Edathotty",
      "lat": 11.92829165296385,
      "lng": 75.70774088448644
    }
  ]
}
```

**404 `DISTRICT_NOT_FOUND`**

`/api/v1/stands/stands/?district_id=999999`

```json
{
  "error": {
    "code": "DISTRICT_NOT_FOUND",
    "message": "District not found.",
    "details": {}
  }
}
```

### rides

#### `GET /api/v1/rides/fare-config/`

Auth: passenger

**200 (passenger)**

```json
{
  "base_fare": "30.00",
  "price_per_km": "10.00"
}
```

### tourism

#### `GET /api/v1/tourism/ratings/`

Auth: passenger

**200 (passenger)**

`/api/v1/tourism/ratings/?place=723be61c-a030-4e4b-9ba2-24d8d10da43e`

```json
{
  "ratings": [
    {
      "id": 2,
      "rating": 5,
      "review": "Lovely",
      "reviewer": "Test P.",
      "is_mine": true,
      "created_at": "2026-12-05T19:09:17.609678Z",
      "updated_at": "2026-12-05T19:09:17.609698Z"
    },
    {
      "id": 1,
      "rating": 4,
      "review": "Nice",
      "reviewer": "John D.",
      "is_mine": false,
      "created_at": "2026-12-04T07:30:58.832145Z",
      "updated_at": "2026-12-04T07:30:58.832164Z"
    }
  ],
  "total": 2,
  "page": 1,
  "total_pages": 1,
  "page_size": 10
}
```

**400 `VALIDATION_ERROR`**

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Please check the highlighted fields.",
    "details": {
      "fields": {
        "place": [
          "This field is required."
        ]
      }
    }
  }
}
```

**404 `PLACE_NOT_FOUND`**

`/api/v1/tourism/ratings/?place=75c4e0aa-fde4-4182-8ae4-78a59a83a279`

```json
{
  "error": {
    "code": "PLACE_NOT_FOUND",
    "message": "Place not found.",
    "details": {}
  }
}
```

#### `POST /api/v1/tourism/ratings/`

Auth: passenger

Request body
```json
{
  "place": "75c4e0aa-fde4-4182-8ae4-78a59a83a279",
  "rating": 5
}
```

**404 `PLACE_NOT_FOUND`**

```json
{
  "error": {
    "code": "PLACE_NOT_FOUND",
    "message": "Place not found.",
    "details": {}
  }
}
```

**409 `ALREADY_RATED`**

```json
{
  "error": {
    "code": "ALREADY_RATED",
    "message": "You have already rated this place.",
    "details": {}
  }
}
```

#### `POST /api/v1/tourism/places/{uuid}/save/`

Auth: passenger

**201 (passenger)**

```json
{
  "message": "Place saved successfully!"
}
```

**404 `PLACE_NOT_FOUND`**

```json
{
  "error": {
    "code": "PLACE_NOT_FOUND",
    "message": "Place not found.",
    "details": {}
  }
}
```

#### `DELETE /api/v1/tourism/places/{uuid}/save/`

Auth: passenger

**204 (passenger)**

### tourism-service (Go, port 8080)

#### `GET /home/`

Auth: none

**200**

`/home/?lat=12.10452736204723&lng=75.56475326713453`

```json
{
  "panels": [
    {
      "category": "RESTAURANT",
      "places": [
        {
          "uuid": "33c7bb4e-6294-49ed-ad60-aa64119c2675",
          "name": "VIBE NEST",
          "category": "RESTAURANT",
          "thumbnail": "http://172.20.184.12:9000tourism/thumbnails/33c7bb4e-6294-49ed-ad60-aa64119c2675/Screenshot_from_2026-09-10_10-20-51.png",
          "average_rating": 0,
          "distance": 986.3332812
        },
        {
          "uuid": "d4b86dbf-9a38-408a-a804-6b1450a87b38",
          "name": "CODE N CURRY",
          "category": "RESTAURANT",
          "thumbnail": "http://172.20.184.12:9000tourism/thumbnails/d4b86dbf-9a38-408a-a804-6b1450a87b38/Screenshot_from_2026-09-10_10-26-57.png",
          "average_rating": 0,
          "distance": 993.45552434
        },
        "... 4 more"
      ]
    },
    {
      "category": "CAFE",
      "places": [
        {
          "uuid": "3faabf6f-8f78-4248-be4a-6062833c0f18",
          "name": "FRYDAY",
          "category": "CAFE",
          "thumbnail": "http://172.20.184.12:9000tourism/thumbnails/3faabf6f-8f78-4248-be4a-6062833c0f18/Screenshot_from_2026-09-10_13-05-17.png",
          "average_rating": 0,
          "distance": 8348.7753415
        },
        {
          "uuid": "0b0b8aee-c008-4a95-b9a2-e9ce6e25305e",
          "name": "CAFE HUB",
          "category": "CAFE",
          "thumbnail": "http://172.20.184.12:9000tourism/thumbnails/0b0b8aee-c008-4a95-b9a2-e9ce6e25305e/Screenshot_from_2026-09-10_11-51-17.png",
          "average_rating": 0,
          "distance": 12823.93089487
        },
        "... 2 more"
      ]
    },
    "... 4 more"
  ]
}
```

**400 `VALIDATION_ERROR`**

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Please check the highlighted fields.",
    "details": {
      "fields": {
        "lat": [
          "This field is required."
        ],
        "lng": [
          "This field is required."
        ]
      }
    }
  }
}
```

#### `GET /places/`

Auth: none

**200**

`/places/?lat=12.10452736204723&lng=75.56475326713453&filter=ALL`

```json
{
  "places": [
    {
      "uuid": "33c7bb4e-6294-49ed-ad60-aa64119c2675",
      "name": "VIBE NEST",
      "category": "RESTAURANT",
      "thumbnail": "http://172.20.184.12:9000tourism/thumbnails/33c7bb4e-6294-49ed-ad60-aa64119c2675/Screenshot_from_2026-09-10_10-20-51.png",
      "average_rating": 0,
      "distance": 986.3332812
    },
    {
      "uuid": "d4b86dbf-9a38-408a-a804-6b1450a87b38",
      "name": "CODE N CURRY",
      "category": "RESTAURANT",
      "thumbnail": "http://172.20.184.12:9000tourism/thumbnails/d4b86dbf-9a38-408a-a804-6b1450a87b38/Screenshot_from_2026-09-10_10-26-57.png",
      "average_rating": 0,
      "distance": 993.45552434
    },
    "... 8 more"
  ],
  "total": 27,
  "page": 1,
  "total_pages": 3,
  "page_size": 10
}
```

**400 `VALIDATION_ERROR`**

`/places/?lat=12.10452736204723&lng=75.56475326713453&filter=BOGUS`

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Please check the highlighted fields.",
    "details": {
      "fields": {
        "filter": [
          "Must be one of: ALL, FOOD, STAY, HOTELS, SPOTS, ACTIVITY."
        ]
      }
    }
  }
}
```

#### `GET /categories/counts`

Auth: none

**200**

`/categories/counts?lat=12.10452736204723&lng=75.56475326713453`

```json
{
  "categories": [
    {
      "category": "PLACES_TO_SEE",
      "total": 7
    },
    {
      "category": "EAT_DRINK",
      "total": 10
    },
    "... 2 more"
  ]
}
```

#### `GET /places/search`

Auth: none

**200**

`/places/search?q=paith&lat=12.10452736204723&lng=75.56475326713453`

```json
{
  "places": [
    {
      "uuid": "a3481b2c-cfdf-4832-8cb3-3727a4454d20",
      "name": "Moois Paithal Resort",
      "category": "RESORT",
      "thumbnail": "http://172.20.184.12:9000tourism/thumbnails/a3481b2c-cfdf-4832-8cb3-3727a4454d20/moois_paithal_resort.jpg",
      "average_rating": 0,
      "distance": 7399.7397975
    },
    {
      "uuid": "06ab6ead-cacb-49eb-938a-8148a5f9125d",
      "name": "Paithalmala View Point",
      "category": "TOURIST_SPOT",
      "thumbnail": "http://172.20.184.12:9000tourism/thumbnails/06ab6ead-cacb-49eb-938a-8148a5f9125d/Screenshot_2026-09-10_102320.png",
      "average_rating": 0,
      "distance": 8700.14978882
    },
    {
      "uuid": "723be61c-a030-4e4b-9ba2-24d8d10da43e",
      "name": "Paithal Peak Paradise, Paithalmala",
      "category": "RESORT",
      "thumbnail": "http://172.20.184.12:9000tourism/thumbnails/723be61c-a030-4e4b-9ba2-24d8d10da43e/paithal_peak.jpg",
      "average_rating": 4.5,
      "distance": 5728.10436118
    }
  ]
}
```

**400 `VALIDATION_ERROR`**

`/places/search?q=beach`

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Please check the highlighted fields.",
    "details": {
      "fields": {
        "lat": [
          "This field is required."
        ],
        "lng": [
          "This field is required."
        ]
      }
    }
  }
}
```

#### `GET /geo/suggest`

Auth: none

**200**

`/geo/suggest?q=kan&lat=12.10452736204723&lng=75.56475326713453`

```json
{
  "results": [
    {
      "name": "kanam",
      "label": "kanam, Perinthalmanna, Malappuram",
      "lat": 10.960402,
      "lng": 76.312184
    },
    {
      "name": "Kanam",
      "label": "Kanam, Changanassery, Kottayam",
      "lat": 9.541015,
      "lng": 76.692789
    },
    "... 3 more"
  ]
}
```

#### `GET /place/{uuid}`

Auth: none, passenger

**200**

```json
{
  "uuid": "33c7bb4e-6294-49ed-ad60-aa64119c2675",
  "name": "VIBE NEST",
  "category": "RESTAURANT",
  "description": "Very nice place, very polite staff and good atmosphere",
  "address": "3HW6+F98, Chemperi, Kerala 670632",
  "lat": 12.096589,
  "lng": 75.560628,
  "contact_number": "9656768850",
  "thumbnail": "http://172.20.184.12:9000tourism/thumbnails/33c7bb4e-6294-49ed-ad60-aa64119c2675/Screenshot_from_2026-09-10_10-20-51.png",
  "metadata": {
    "price": 0
  },
  "average_rating": 0,
  "total_ratings": 0,
  "images": [],
  "is_saved": false
}
```

**200 (passenger)**

```json
{
  "uuid": "33c7bb4e-6294-49ed-ad60-aa64119c2675",
  "name": "VIBE NEST",
  "category": "RESTAURANT",
  "description": "Very nice place, very polite staff and good atmosphere",
  "address": "3HW6+F98, Chemperi, Kerala 670632",
  "lat": 12.096589,
  "lng": 75.560628,
  "contact_number": "9656768850",
  "thumbnail": "http://172.20.184.12:9000tourism/thumbnails/33c7bb4e-6294-49ed-ad60-aa64119c2675/Screenshot_from_2026-09-10_10-20-51.png",
  "metadata": {
    "price": 0
  },
  "average_rating": 0,
  "total_ratings": 0,
  "images": [],
  "is_saved": false
}
```

**401 `TOKEN_INVALID`**

```json
{
  "error": {
    "code": "TOKEN_INVALID",
    "message": "Your session is not valid. Please sign in again.",
    "details": {}
  }
}
```

**404 `PLACE_NOT_FOUND`**

```json
{
  "error": {
    "code": "PLACE_NOT_FOUND",
    "message": "Place not found.",
    "details": {}
  }
}
```

#### `GET /saved`

Auth: none, passenger

**200 (passenger)**

```json
{
  "places": []
}
```

**401 `AUTHENTICATION_REQUIRED`**

```json
{
  "error": {
    "code": "AUTHENTICATION_REQUIRED",
    "message": "Please sign in to continue.",
    "details": {}
  }
}
```
