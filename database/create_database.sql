-- Run this in pgAdmin 4's Query Tool while connected to the postgres maintenance database.
-- If you already created this database, do not run CREATE DATABASE again.
CREATE DATABASE public_transport;

-- Do not manually create the entity tables here. On application startup,
-- spring.jpa.hibernate.ddl-auto=update creates/updates them from the Java entities.
-- Expected main tables include route, bus, driver, passenger, trip, fare_receipt,
-- and the many-to-many join table driver_route.
