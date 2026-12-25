
# Mini BookMyShow - Kafka Topics

## Kafka Configuration

- Kafka Version: 4.1.1
- Architecture: KRaft (No Zookeeper)
- Bootstrap Server: localhost:9092
- Partitions: 3
- Replication Factor: 1

## Topic Details

| Topic | Producer | Consumer | Purpose |
|---|---|---|---|
| booking-created | Booking Service | Payment Service | New booking created |
| payment-success | Payment Service | Booking Service | Payment successful |
| payment-failed | Payment Service | Booking Service | Payment failed |
| booking-confirmed | Booking Service | Notification Service | Booking confirmed |
| booking-cancelled | Booking Service | Notification Service | Booking cancelled |
| refund-completed | Payment Service | Notification Service | Refund completed |

## Create Topics

```bash
docker exec -it bookmyshow-kafka /opt/kafka/bin/kafka-topics.sh --create --topic booking-created --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1

docker exec -it bookmybookshow-kafka /opt/kafka/bin/kafka-topics.sh --create --topic payment-success --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
```

Repeat the command pattern for the remaining topics.

## List Topics

```bash
docker exec -it bookmyshow-kafka /opt/kafka/bin/kafka-topics.sh --list --bootstrap-server localhost:9092
```

## Describe a Topic

```bash
docker exec -it bookmyshow-kafka /opt/kafka/bin/kafka-topics.sh --describe --topic booking-created --bootstrap-server localhost:9092
```
## Dead Letter Topics (DLT)

The following Dead Letter Topics are used to store Kafka messages that fail processing after the configured retry attempts.

| DLT Topic | Original Topic | Purpose |
|---|---|---|
| `payment-success-dlt` | `payment-success` | Stores payment success events that repeatedly fail in Booking Service |
| `payment-failed-dlt` | `payment-failed` | Stores payment failure events that repeatedly fail in Booking Service |
| `refund-completed-dlt` | `refund-completed` | Stores refund completion events that repeatedly fail in Booking Service |

### Configuration

- Partitions: 3 per topic
- Replication factor: 1 (local development)
- Consumer: Booking Service
- Retry policy: 3 retry attempts (to be configured)
- Failed messages are routed to the corresponding DLT after retries are exhausted.

### Purpose

DLTs help with:
- Investigating messages that repeatedly fail.
- Preventing poison messages from repeatedly blocking normal processing.
- Supporting manual inspection and controlled message replay.
- Improving reliability and troubleshooting of asynchronous communication.

**Note:** DLT topics are created. Retry and DLT routing configuration will be implemented in Booking Service.
