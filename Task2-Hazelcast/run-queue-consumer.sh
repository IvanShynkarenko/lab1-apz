#!/usr/bin/env bash
CONSUMER_ID=${1:-1}
cd "$(dirname "$0")"
MVN_CMD="${MVN_CMD:-mvn}"
command -v mvn &>/dev/null || MVN_CMD="./mvnw"
$MVN_CMD -q compile exec:java -Dexec.mainClass="ucu.apz.hazelcast.BoundedQueueConsumer" -Dexec.args="$CONSUMER_ID"
