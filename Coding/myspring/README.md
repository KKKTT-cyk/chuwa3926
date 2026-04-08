# myspring

`myspring` is the final standalone homework submission directory for hw8.

## Scope

This module is independent from sibling folders such as:

- `HW5`
- `Q11`
- `Q12`
- `springboot-redbook`

There is no code dependency from `myspring` to `springboot-redbook`.

## Compile

From the `Coding` directory:

```bash
javac -encoding UTF-8 -d /tmp/myspring-classes $(find myspring -name '*.java' | sort)
```

## Run

From the `Coding` directory:

```bash
java -cp /tmp/myspring-classes myspring.test.main
```

## What This Module Demonstrates

- custom annotations
- bean registration
- dependency injection
- singleton scope
- prototype scope

