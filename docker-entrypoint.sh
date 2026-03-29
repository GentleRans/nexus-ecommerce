#!/bin/sh
set -eu

db_uri="${DATABASE_URL:-${DB_URL:-}}"

if [ -n "$db_uri" ] && [ -z "${SPRING_DATASOURCE_URL:-}" ]; then
  case "$db_uri" in
    postgresql://*|postgres://*)
      db_no_scheme="${db_uri#postgresql://}"
      db_no_scheme="${db_no_scheme#postgres://}"
      db_host_and_name="${db_no_scheme#*@}"
      export SPRING_DATASOURCE_URL="jdbc:postgresql://$db_host_and_name"
      ;;
  esac
fi

if [ -n "${DB_USERNAME:-}" ] && [ -z "${SPRING_DATASOURCE_USERNAME:-}" ]; then
  export SPRING_DATASOURCE_USERNAME="$DB_USERNAME"
fi

if [ -n "${DB_PASSWORD:-}" ] && [ -z "${SPRING_DATASOURCE_PASSWORD:-}" ]; then
  export SPRING_DATASOURCE_PASSWORD="$DB_PASSWORD"
fi

if [ -n "${DB_DRIVER:-}" ] && [ -z "${SPRING_DATASOURCE_DRIVER_CLASS_NAME:-}" ]; then
  export SPRING_DATASOURCE_DRIVER_CLASS_NAME="$DB_DRIVER"
fi

exec java -jar app.jar
