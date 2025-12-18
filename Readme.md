Full Flow: Real-Time Driver Location & Nearby Matching POC
1. High-Level Architecture

    Technologies involved

    Spring Boot – REST APIs, Kafka producer & consumer

    Kafka (KRaft mode) – Real-time event streaming

    Redis (GEO) – Fast in-memory geo-spatial queries

    MySQL – Persistent transactional data (not used for live location)

Core idea

    Location updates are events, not data to be queried from DB.
    Kafka streams them, Redis indexes them.


2. Step-by-Step Runtime Flow

Step 1: Driver sends location update

API call

POST /driver/location

    Payload:

    {
    "driverId": "D101",
    "latitude": 12.9716,
    "longitude": 77.5946
    }


What happens?

    Spring Boot controller receives the request

    Creates a DriverLocationEvent object

    Passes it to Kafka producer


Step 2: Kafka Producer publishes event

    kafkaTemplate.send(
    "driver-location-updates",
    driverId,
    locationEvent
    );


Why Kafka?

    Handles high-frequency updates

    Decouples producer from consumers

    Provides durability and replay

Result

    Event is written to Kafka topic driver-location-updates

    No Redis or DB dependency at this point

Step 3: Kafka stores the event

Kafka:

    Appends the event to the topic log

    Makes it available to consumers

    Guarantees ordering per key (driverId)

Step 4: Kafka Consumer receives the event
    @KafkaListener(topics = "driver-location-updates")
    public void consume(DriverLocationEvent event)


What happens?

    Spring Kafka listener picks up the message

    Deserializes JSON into DriverLocationEvent

    Executes consumer logic

Step 5: Consumer updates Redis GEO index

    redisTemplate.opsForGeo().add(
    "drivers:locations",
    new Point(longitude, latitude),
    driverId
    );


Why Redis GEO?

    Millisecond-level performance

    Built-in geo indexing

    Ideal for “nearby” queries

Important

    Only latest location is stored

    Old location is overwritten automatically


Step 6: Customer requests nearby drivers

    API call

    GET /customer/nearby?lat=12.9716&lon=77.5946


What happens?

    Spring Boot queries Redis using GEO radius

    Redis calculates distance internally

    Returns only drivers within configured radius (e.g., 5 km)

Step 7: Response sent to client

    Response:

    ["D101", "D102"]


Latency

    Redis query completes in milliseconds

    No Kafka involved here

    No DB involved here

- Where MySQL fits (and why not for location)

Used for

    Driver profile

    Orders

    Assignments

    Payments

Not used for

    Real-time location

Reason

    Frequent updates → DB bottleneck

    No need for historical precision

    Redis + Kafka handle this better


- Failure Handling (Important)
    If Redis goes down

    Kafka still receives location events

    Consumer fails temporarily

    Once Redis is back, events can be replayed

    If Kafka goes down

    Location update API fails fast

    Backpressure is applied

    System avoids inconsistent state