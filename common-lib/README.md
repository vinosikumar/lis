# EMLIS Common Library

This library contains common code shared across multiple EMLIS (Enterprise Medical Laboratory Information System) microservices.

## Purpose

The main purpose of this library is to eliminate code duplication across microservices by providing shared models, repositories, and utilities that are used by multiple services.

## Current Components

### Models
- `SmMessage`: Entity class for system messages, used for storing and managing system-wide messages and notifications.

### Repositories
- `SmMessageRepository`: Repository interface for SM_MESSAGE table operations, providing common database access methods for system messages.

## Usage

To use this library in your service, add the following dependency to your `pom.xml`:

```xml
<dependency>
    <groupId>com.lis</groupId>
    <artifactId>emlis-common-lib</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

## Requirements

- Java 17 or higher
- Spring Boot 3.2.0 or higher
- Maven 3.6.3 or higher

## Building

To build the library:

```bash
mvn clean install
```

## Contributing

When adding new shared components to this library:
1. Ensure the component is truly common and used by multiple services
2. Add appropriate documentation
3. Follow the existing code style and patterns
4. Update this README with any new components 