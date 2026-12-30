# Project Overview

## Product
Green SM is a ride-hailing platform with passenger, driver, and operations experiences.

## Platform shape
- Passenger: web application.
- Admin: web application.
- Driver: React Native mobile application with native Android and iOS background-location integration.
- Backend: Java 21 / Spring Boot 3.x candidate, initially a modular monolith.

## Core domains
Identity, Passenger, Driver, Device, Geolocation, Discovery, Dispatch, Booking, Trip, Pricing, Payment, Notification, and Administration.

## Scale objective
The project has a 1,000,000 concurrent-connection capacity objective. This is not a 1,000,000 requests-per-second requirement. Workload profiles and measurable service-level targets must be approved before capacity claims.

## Engineering principles
Security and privacy by design; explicit domain boundaries; idempotent distributed workflows; observability; automated verification; reproducible builds; and evidence-based performance claims.

## Out of scope for the foundation
Production payment-provider selection, weather-provider selection, final routing engine selection, and production SLA commitments remain open.
