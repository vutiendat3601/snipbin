#!/bin/bash

docker compose -f compose.local.yaml up -d
SPRING_PROFILES_ACTIVE=local ./gradlew bootRun
