# SecureLife Claims Management

Needs Java 17+, Maven, PostgreSQL 12+.

## Setup
    createdb securelife
    psql -d securelife -f sql/schema.sql
    psql -d securelife -f sql/seed.sql
    export DB_USER=postgres DB_PASSWORD=yourpassword
    mvn test
    mvn compile exec:java

## Design decisions
- EnumMap of allowed transitions: one place for the lifecycle rules.
- ArrayList with Predicate and Comparator: simple filtering and sorting.
- EnumMap for status counts; TreeMap for per-policy counts, so ties list in policy-number order.
- BigDecimal for money; PreparedStatement for parameters.
- Status update and history insert share one transaction.
- Claims are filtered in memory, including lookup by reference. Fine for small data; move to SQL WHERE clauses as it grows.

## Assumptions
- Policy start and end dates are inclusive.
- Incident date cannot be in the future.

## Git workflow
    git init -b main
    git add . && git commit -m "Initial project"
    git switch -c feature/status-workflow
    # edit, then park unfinished work
    git stash push -m "wip"
    git switch main
    git switch feature/status-workflow && git stash pop
    git commit -am "Describe change"
    git switch main && git merge --no-ff feature/status-workflow
    git tag -a v1.0.0 -m "First release"

For a merge conflict, change the same README line on two branches and merge both.
"Run tests with: mvn test" 
