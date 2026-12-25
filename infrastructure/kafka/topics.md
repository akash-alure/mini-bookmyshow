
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
