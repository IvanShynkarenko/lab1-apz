#!/usr/bin/env bash
MODE=${1:-NO_LOCK}
CLIENT_ID=${2:-0}
cd "$(dirname "$0")"
MVN_CMD="${MVN_CMD:-mvn}"
command -v mvn &>/dev/null || MVN_CMD="./mvnw"
$MVN_CMD -q compile exec:java -Dexec.mainClass="ucu.apz.hazelcast.MapIncrementDemo" -Dexec.args="$MODE $CLIENT_ID"
